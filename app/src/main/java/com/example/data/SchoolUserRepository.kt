package com.example.data

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.R
import com.example.model.AccountStatus
import com.example.model.PublicAccountRole
import com.example.model.RegistrationRequest
import com.example.model.SchoolUserProfile
import com.example.model.SystemAuditLogRecord
import com.example.model.UserRole
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class DuplicateRegistrationException(message: String) : Exception(message)

data class EmailRegistrationOutcome(
    val userId: String,
    val verificationEmailSent: Boolean,
    val profilePersisted: Boolean,
    val profilePersistenceError: Throwable? = null
)

interface SchoolUserRepository {
    fun authStateFlow(): Flow<FirebaseUser?>
    fun currentFirebaseUser(): FirebaseUser?
    val isEmailRegistrationInFlight: StateFlow<Boolean>
        get() = MutableStateFlow(false)

    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Email/password sign-in not supported"))

    suspend fun registerWithEmailAndPassword(
        email: String,
        password: String,
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        role: PublicAccountRole
    ): Result<EmailRegistrationOutcome> =
        Result.failure(UnsupportedOperationException("Email/password registration not supported"))

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Password reset not supported"))

    suspend fun sendCurrentUserEmailVerification(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Email verification not supported"))

    suspend fun reloadCurrentUser(): Result<Boolean> =
        Result.success(false)

    suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit>
    suspend fun signInWithCustomToken(customToken: String): Result<Unit>
    fun observeUserProfile(userId: String): Flow<SchoolUserProfile?>
    suspend fun submitPendingRegistration(
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        role: PublicAccountRole
    ): Result<Unit>

    fun isBootstrapAdminEligible(): Boolean = false

    suspend fun ensureAdminBootstrapIfEligible(): Boolean = false

    fun observeRegistrationRequests(): Flow<List<RegistrationRequest>> = flowOf(emptyList())

    fun observeAllUsers(): Flow<List<SchoolUserProfile>> = flowOf(emptyList())

    suspend fun updateRegistrationStatus(targetUserId: String, newStatus: AccountStatus): Result<Unit> =
        Result.failure(UnsupportedOperationException("Not supported"))

    suspend fun updateUserAccountAdmin(
        targetUserId: String,
        newRole: UserRole,
        newStatus: AccountStatus,
        isActive: Boolean,
        assignedClassesList: List<String>,
        assignedSubjectsList: List<String>,
        designation: String?,
        actorProfile: SchoolUserProfile
    ): Result<Unit> = Result.failure(UnsupportedOperationException("Not supported"))

    suspend fun signOut(credentialManager: CredentialManager)
}

class FirebaseSchoolUserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : SchoolUserRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val _isEmailRegistrationInFlight = MutableStateFlow(false)
    override val isEmailRegistrationInFlight: StateFlow<Boolean> = _isEmailRegistrationInFlight.asStateFlow()

    override fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override fun currentFirebaseUser(): FirebaseUser? = auth.currentUser

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException(
                trStatic("সেশনের মেয়াদ শেষ হয়েছে। অনুগ্রহ করে আবার সাইন-ইন করুন।", "Session expired. Please sign in again.")
            )

    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<Unit> =
        try {
            auth.signInWithEmailAndPassword(email.trim(), password).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firebase email sign-in failed: ${e::class.java.simpleName}")
            Result.failure(e)
        }

    override suspend fun registerWithEmailAndPassword(
        email: String,
        password: String,
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        role: PublicAccountRole
    ): Result<EmailRegistrationOutcome> {
        val cleanEmail = email.trim()
        val cleanName = fullName.trim()
        val cleanSchoolCode = schoolCode.trim()
        val cleanMobile = mobileNumber.trim()
        _isEmailRegistrationInFlight.value = true
        return try {
            val authResult = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = authResult.user
                ?: throw IllegalStateException(
                    trStatic("অ্যাকাউন্ট তৈরি করা যায়নি। আবার চেষ্টা করুন।", "Could not create user account. Please try again.")
                )

            try {
                user.updateProfile(
                    userProfileChangeRequest {
                        displayName = cleanName
                    }
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Display name update skipped: ${e::class.java.simpleName}")
            }

            val verificationSent = try {
                user.sendEmailVerification().await()
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Verification email send failed: ${e::class.java.simpleName}")
                false
            }

            val profileResult = writePendingProfileBatch(
                uid = user.uid,
                fullName = cleanName,
                schoolCode = cleanSchoolCode,
                mobileNumber = cleanMobile,
                role = role
            )

            Result.success(
                EmailRegistrationOutcome(
                    userId = user.uid,
                    verificationEmailSent = verificationSent,
                    profilePersisted = profileResult.isSuccess,
                    profilePersistenceError = profileResult.exceptionOrNull()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firebase email registration failed: ${e::class.java.simpleName}")
            Result.failure(e)
        } finally {
            _isEmailRegistrationInFlight.value = false
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> =
        try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firebase password reset failed: ${e::class.java.simpleName}")
            Result.failure(e)
        }

    override suspend fun sendCurrentUserEmailVerification(): Result<Unit> =
        try {
            val user = auth.currentUser ?: throw IllegalStateException("No signed-in user.")
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Resend verification email failed: ${e::class.java.simpleName}")
            Result.failure(e)
        }

    override suspend fun reloadCurrentUser(): Result<Boolean> =
        try {
            val user = auth.currentUser ?: return Result.success(false)
            user.reload().await()
            Result.success(auth.currentUser?.isEmailVerified == true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Reload current user failed: ${e::class.java.simpleName}")
            Result.failure(e)
        }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> =
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Google credential sign-in failed: ${e::class.java.simpleName}")
            Result.failure(e)
        }

    override suspend fun signInWithCustomToken(customToken: String): Result<Unit> =
        try {
            auth.signInWithCustomToken(customToken).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    override fun observeUserProfile(userId: String): Flow<SchoolUserProfile?> {
        val path = "users/$userId"
        return db.collection("users")
            .document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    null
                } else {
                    snapshot.toObject(
                        SchoolUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    override suspend fun submitPendingRegistration(
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        role: PublicAccountRole
    ): Result<Unit> = writePendingProfileBatch(
        uid = null,
        fullName = fullName,
        schoolCode = schoolCode,
        mobileNumber = mobileNumber,
        role = role
    )

    private suspend fun writePendingProfileBatch(
        uid: String?,
        fullName: String,
        schoolCode: String,
        mobileNumber: String,
        role: PublicAccountRole
    ): Result<Unit> {
        var activePath = "users"
        return try {
            val resolvedUid = uid ?: requireUserId()
            val userDocRef = db.collection("users").document(resolvedUid)
            val requestDocRef = db.collection("registrationRequests").document(resolvedUid)
            activePath = userDocRef.path

            val existingUser = userDocRef.get().await()
            val existingRequest = requestDocRef.get().await()
            if (existingUser.exists() || existingRequest.exists()) {
                return Result.failure(
                    DuplicateRegistrationException(
                        trStatic(
                            "এই অ্যাকাউন্টের জন্য ইতিমধ্যে একটি নিবন্ধন অনুরোধ জমা রয়েছে।",
                            "A registration request has already been submitted for this account."
                        )
                    )
                )
            }

            val profilePayload = SchoolUserProfile(
                userId = resolvedUid,
                fullName = fullName.trim(),
                schoolCode = schoolCode.trim(),
                mobileNumber = mobileNumber.trim(),
                role = role.name,
                accountStatus = AccountStatus.PENDING.name
            ).toCreateMap(authenticatedUid = resolvedUid, publicRole = role)

            val requestPayload = RegistrationRequest(
                userId = resolvedUid,
                fullName = fullName.trim(),
                schoolCode = schoolCode.trim(),
                mobileNumber = mobileNumber.trim(),
                role = role.name,
                status = AccountStatus.PENDING.name
            ).toCreateMap(authenticatedUid = resolvedUid, publicRole = role)

            db.runBatch { batch ->
                batch.set(userDocRef, profilePayload)
                batch.set(requestDocRef, requestPayload)
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }

    override fun isBootstrapAdminEligible(): Boolean {
        val currentUser = auth.currentUser ?: return false
        val email = currentUser.email?.trim() ?: return false
        return currentUser.isEmailVerified && email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)
    }

    override suspend fun ensureAdminBootstrapIfEligible(): Boolean {
        val currentUser = auth.currentUser ?: return false
        if (!isBootstrapAdminEligible()) {
            return false
        }
        val uid = currentUser.uid
        val docRef = db.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            if (snap.exists()) return false
            val payload = mapOf(
                "userId" to uid,
                "fullName" to (currentUser.displayName?.trim()?.takeIf { it.length >= 2 }?.take(100) ?: "School Administrator"),
                "schoolCode" to "SCH-DHK-001",
                "mobileNumber" to "01700000000",
                "role" to UserRole.ADMIN.name,
                "accountStatus" to AccountStatus.APPROVED.name,
                "isActive" to true,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            false
        }
    }

    override fun observeRegistrationRequests(): Flow<List<RegistrationRequest>> {
        val path = "registrationRequests"
        return db.collection(path)
            .snapshots()
            .map { querySnapshot ->
                querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        RegistrationRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.let { req ->
                        if (req.userId.isBlank()) req.copy(userId = doc.id) else req
                    }
                }.sortedWith(
                    compareBy<RegistrationRequest> {
                        when (AccountStatus.fromRaw(it.status)) {
                            AccountStatus.PENDING -> 0
                            AccountStatus.APPROVED -> 1
                            else -> 2
                        }
                    }.thenByDescending { it.createdAt?.seconds ?: 0L }
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser != null) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                emit(emptyList())
            }
    }

    override suspend fun updateRegistrationStatus(
        targetUserId: String,
        newStatus: AccountStatus
    ): Result<Unit> {
        val cleanUid = targetUserId.trim()
        if (cleanUid.isEmpty()) {
            return Result.failure(IllegalArgumentException("User ID is required"))
        }
        val statusValue = when (newStatus) {
            AccountStatus.APPROVED -> AccountStatus.APPROVED.name
            AccountStatus.REJECTED -> AccountStatus.REJECTED.name
            else -> AccountStatus.PENDING.name
        }
        val userDocRef = db.collection("users").document(cleanUid)
        val requestDocRef = db.collection("registrationRequests").document(cleanUid)
        return try {
            requireUserId()
            val userSnap = userDocRef.get().await()
            val reqSnap = requestDocRef.get().await()
            db.runBatch { batch ->
                val now = com.google.firebase.firestore.FieldValue.serverTimestamp()
                if (userSnap.exists()) {
                    batch.update(
                        userDocRef,
                        mapOf(
                            "accountStatus" to statusValue,
                            "updatedAt" to now
                        )
                    )
                }
                if (reqSnap.exists()) {
                    batch.update(
                        requestDocRef,
                        mapOf(
                            "status" to statusValue,
                            "updatedAt" to now
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, requestDocRef.path)
            Result.failure(e)
        }
    }

    override fun observeAllUsers(): Flow<List<SchoolUserProfile>> {
        val path = "users"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        SchoolUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.let { user ->
                        if (user.userId.isBlank()) user.copy(userId = doc.id) else user
                    }
                }.sortedWith(
                    compareBy<SchoolUserProfile> { it.resolvedRole.ordinal }
                        .thenBy { it.fullName.lowercase() }
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser != null) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                emit(emptyList())
            }
    }

    override suspend fun updateUserAccountAdmin(
        targetUserId: String,
        newRole: UserRole,
        newStatus: AccountStatus,
        isActive: Boolean,
        assignedClassesList: List<String>,
        assignedSubjectsList: List<String>,
        designation: String?,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        val cleanUid = targetUserId.trim()
        if (cleanUid.isEmpty()) {
            return Result.failure(IllegalArgumentException("User ID is required"))
        }
        if (actorProfile.resolvedRole != UserRole.ADMIN) {
            return Result.failure(
                SecurityException(
                    trStatic("শুধুমাত্র অ্যাডমিন ব্যবহারকারীর ভূমিকা ও অ্যাকাউন্ট নিয়ন্ত্রণ করতে পারেন।", "Only Admin can manage user roles and accounts.")
                )
            )
        }
        if (cleanUid == actorProfile.userId && (!isActive || newStatus != AccountStatus.APPROVED || newRole != UserRole.ADMIN)) {
            return Result.failure(
                IllegalStateException(
                    trStatic("নিজের অ্যাডমিন অ্যাকাউন্টের ভূমিকা বা সক্রিয় অবস্থা পরিবর্তন করা যাবে না।", "Cannot demote or deactivate your own Admin account.")
                )
            )
        }
        val cleanClasses = assignedClassesList.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val cleanSubjects = assignedSubjectsList.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val userDocRef = db.collection("users").document(cleanUid)
        val requestDocRef = db.collection("registrationRequests").document(cleanUid)
        val auditRef = db.collection("audit_logs").document()
        return try {
            val actorUid = requireUserId()
            val reqSnap = requestDocRef.get().await()
            val now = com.google.firebase.firestore.FieldValue.serverTimestamp()
            db.runBatch { batch ->
                val updates = mutableMapOf<String, Any>(
                    "role" to newRole.name,
                    "accountStatus" to newStatus.name,
                    "isActive" to isActive,
                    "assignedClassesList" to cleanClasses,
                    "assignedClasses" to cleanClasses.joinToString(", "),
                    "assignedSubjectsList" to cleanSubjects,
                    "assignedSubjects" to cleanSubjects.joinToString(", "),
                    "updatedAt" to now
                )
                designation?.trim()?.takeIf { it.isNotBlank() }?.let { updates["designation"] = it }
                batch.update(userDocRef, updates)
                if (reqSnap.exists()) {
                    batch.update(
                        requestDocRef,
                        mapOf(
                            "role" to newRole.name,
                            "status" to newStatus.name,
                            "updatedAt" to now
                        )
                    )
                }
                val audit = SystemAuditLogRecord(
                    actionType = "USER_ACCOUNT_UPDATED",
                    targetCollection = "users",
                    targetEntityId = cleanUid,
                    summary = "Role=${newRole.name}, Status=${newStatus.name}, Active=$isActive, Classes=${cleanClasses.joinToString()}",
                    actorUid = actorUid,
                    actorName = actorProfile.fullName,
                    actorRole = actorProfile.resolvedRole.name,
                    schoolCode = actorProfile.schoolCode
                )
                batch.set(auditRef, audit.toCreateMap(actorUid))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userDocRef.path)
            Result.failure(e)
        }
    }

    override suspend fun signOut(credentialManager: CredentialManager) {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
                // Safe best-effort credential clearing before Firebase signOut
            } finally {
                auth.signOut()
            }
        }
    }

    private companion object {
        const val TAG = "SchoolUserRepo"
        const val ADMIN_BOOTSTRAP_EMAIL = "buddhirbari.7@gmail.com"
    }
}
