package com.example.data

import android.content.Context
import com.example.R
import com.example.model.StaffRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface StaffManagementRepository {
    fun getStaffFlow(): Flow<List<StaffRecord>>
    suspend fun addStaff(staff: StaffRecord): Result<Unit>
    suspend fun updateStaff(staff: StaffRecord): Result<Unit>
    suspend fun deactivateStaff(staffId: String): Result<Unit>
    suspend fun updateStaffPhoto(staffId: String, photoUrl: String?): Result<Unit>
}

class FirebaseStaffManagementRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : StaffManagementRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val collection = db.collection("staff_members")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to manage staff records.")

    private fun unwrapFailure(error: Throwable, path: String, op: OperationType): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val root = firestoreError ?: error
        handleFirestoreError(root, op, path)
        return root
    }

    override fun getStaffFlow(): Flow<List<StaffRecord>> =
        collection
            .orderBy("staffId", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "staff_members", OperationType.LIST)
            }

    override suspend fun addStaff(staff: StaffRecord): Result<Unit> {
        val docRef = if (staff.id.isNotBlank()) {
            collection.document(staff.id)
        } else {
            collection.document()
        }
        return try {
            requireSignedInUid()
            docRef.set(staff.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.CREATE)
            Result.failure(root)
        }
    }

    override suspend fun updateStaff(staff: StaffRecord): Result<Unit> {
        if (staff.id.isBlank()) {
            return Result.failure(IllegalArgumentException("Staff document ID is required for update."))
        }
        val docRef = collection.document(staff.id)
        return try {
            requireSignedInUid()
            docRef.set(staff.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }

    override suspend fun deactivateStaff(staffId: String): Result<Unit> {
        if (staffId.isBlank()) {
            return Result.failure(IllegalArgumentException("Staff ID is required."))
        }
        val docRef = collection.document(staffId)
        return try {
            requireSignedInUid()
            docRef.update(
                mapOf(
                    "employmentStatus" to "DEACTIVATED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }
    override suspend fun updateStaffPhoto(staffId: String, photoUrl: String?): Result<Unit> {
        if (staffId.isBlank()) {
            return Result.failure(IllegalArgumentException("Staff ID is required."))
        }
        val docRef = collection.document(staffId)
        return try {
            requireSignedInUid()
            docRef.update(
                mapOf(
                    "photoUrl" to (photoUrl ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }
}

class UnconfiguredStaffManagementRepository : StaffManagementRepository {
    private val store = MutableStateFlow(
        listOf(
            StaffRecord(
                id = "stf_01",
                staffId = "STF-2026-001",
                fullName = "ফারহানা বেগম",
                staffCategory = "OFFICE_ASSISTANT",
                designation = "অফিস সহকারী",
                department = "প্রশাসন শাখা",
                mobileNumber = "01755667788",
                joiningDate = "01-03-2021",
                employmentStatus = "ACTIVE",
                assignedDuty = "দাপ্তরিক নথি ও চিঠি প্রেরণ",
                attendanceRate = "97%",
                salaryAmount = 24000.0
            )
        )
    )

    override fun getStaffFlow(): Flow<List<StaffRecord>> = store.asStateFlow()

    override suspend fun addStaff(staff: StaffRecord): Result<Unit> {
        val docId = staff.id.ifBlank { "stf_${System.currentTimeMillis()}" }
        store.value = store.value + staff.copy(id = docId)
        return Result.success(Unit)
    }

    override suspend fun updateStaff(staff: StaffRecord): Result<Unit> {
        store.value = store.value.map { if (it.id == staff.id) staff else it }
        return Result.success(Unit)
    }

    override suspend fun deactivateStaff(staffId: String): Result<Unit> {
        store.value = store.value.map { if (it.id == staffId) it.copy(employmentStatus = "DEACTIVATED") else it }
        return Result.success(Unit)
    }

    override suspend fun updateStaffPhoto(staffId: String, photoUrl: String?): Result<Unit> {
        store.value = store.value.map { if (it.id == staffId) it.copy(photoUrl = photoUrl) else it }
        return Result.success(Unit)
    }
}
