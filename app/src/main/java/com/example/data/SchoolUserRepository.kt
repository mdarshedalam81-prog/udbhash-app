package com.example.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.R
import com.example.model.AccountStatus
import com.example.model.PublicAccountRole
import com.example.model.RegistrationRequest
import com.example.model.SchoolUserProfile
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class DuplicateRegistrationException(message: String) : Exception(message)

interface SchoolUserRepository {
    fun authStateFlow(): Flow<FirebaseUser?>
    fun currentFirebaseUser(): FirebaseUser?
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

    suspend fun updateRegistrationStatus(targetUserId: String, newStatus: AccountStatus): Result<Unit> =
        Result.failure(UnsupportedOperationException("Not supported"))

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

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> =
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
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
    ): Result<Unit> {
        var activePath = "users"
        return try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            val requestDocRef = db.collection("registrationRequests").document(uid)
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
                userId = uid,
                fullName = fullName.trim(),
                schoolCode = schoolCode.trim(),
                mobileNumber = mobileNumber.trim(),
                role = role.name,
                accountStatus = AccountStatus.PENDING.name
            ).toCreateMap(authenticatedUid = uid, publicRole = role)

            val requestPayload = RegistrationRequest(
                userId = uid,
                fullName = fullName.trim(),
                schoolCode = schoolCode.trim(),
                mobileNumber = mobileNumber.trim(),
                role = role.name,
                status = AccountStatus.PENDING.name
            ).toCreateMap(authenticatedUid = uid, publicRole = role)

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
                "role" to "SCHOOL_ADMIN",
                "accountStatus" to AccountStatus.APPROVED.name,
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
        const val ADMIN_BOOTSTRAP_EMAIL = "buddhirbari.7@gmail.com"
    }
}
