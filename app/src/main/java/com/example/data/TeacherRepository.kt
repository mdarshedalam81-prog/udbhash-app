package com.example.data

import android.content.Context
import com.example.R
import com.example.model.TeacherRecord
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

interface TeacherRepository {
    fun getTeachersFlow(): Flow<List<TeacherRecord>>
    suspend fun addTeacher(teacher: TeacherRecord): Result<Unit>
    suspend fun updateTeacher(teacher: TeacherRecord): Result<Unit>
    suspend fun deactivateTeacher(teacherId: String): Result<Unit>
    suspend fun updateTeacherPhoto(teacherId: String, photoUrl: String?): Result<Unit>
}

class FirebaseTeacherRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : TeacherRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val collection = db.collection("teachers")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to manage teacher records.")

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

    override fun getTeachersFlow(): Flow<List<TeacherRecord>> =
        collection
            .orderBy("teacherId", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TeacherRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "teachers", OperationType.LIST)
            }

    override suspend fun addTeacher(teacher: TeacherRecord): Result<Unit> {
        val docRef = if (teacher.id.isNotBlank()) {
            collection.document(teacher.id)
        } else {
            collection.document()
        }
        return try {
            requireSignedInUid()
            docRef.set(teacher.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.CREATE)
            Result.failure(root)
        }
    }

    override suspend fun updateTeacher(teacher: TeacherRecord): Result<Unit> {
        if (teacher.id.isBlank()) {
            return Result.failure(IllegalArgumentException("Teacher document ID is required for update."))
        }
        val docRef = collection.document(teacher.id)
        return try {
            requireSignedInUid()
            docRef.set(teacher.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }

    override suspend fun deactivateTeacher(teacherId: String): Result<Unit> {
        if (teacherId.isBlank()) {
            return Result.failure(IllegalArgumentException("Teacher ID is required."))
        }
        val docRef = collection.document(teacherId)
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

    override suspend fun updateTeacherPhoto(teacherId: String, photoUrl: String?): Result<Unit> {
        if (teacherId.isBlank()) {
            return Result.failure(IllegalArgumentException("Teacher ID is required."))
        }
        val docRef = collection.document(teacherId)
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

class UnconfiguredTeacherRepository : TeacherRepository {
    private val store = MutableStateFlow(
        listOf(
            TeacherRecord(
                id = "tch_01",
                teacherId = "TCH-2026-001",
                fullName = "মোঃ আব্দুল্লাহ আল মামুন",
                designation = "সিনিয়র শিক্ষক",
                qualifications = "M.Sc in Physics, B.Ed",
                subjectSpecialization = "পদার্থবিজ্ঞান ও উচ্চতর গণিত",
                mobileNumber = "01711122233",
                joiningDate = "01-01-2020",
                employmentStatus = "ACTIVE",
                assignedClasses = "শ্রেণি ৯, ১০, ১১",
                attendanceRate = "98%",
                salaryAmount = 48000.0
            )
        )
    )

    override fun getTeachersFlow(): Flow<List<TeacherRecord>> = store.asStateFlow()

    override suspend fun addTeacher(teacher: TeacherRecord): Result<Unit> {
        val docId = teacher.id.ifBlank { "tch_${System.currentTimeMillis()}" }
        store.value = store.value + teacher.copy(id = docId)
        return Result.success(Unit)
    }

    override suspend fun updateTeacher(teacher: TeacherRecord): Result<Unit> {
        store.value = store.value.map { if (it.id == teacher.id) teacher else it }
        return Result.success(Unit)
    }

    override suspend fun deactivateTeacher(teacherId: String): Result<Unit> {
        store.value = store.value.map { if (it.id == teacherId) it.copy(employmentStatus = "DEACTIVATED") else it }
        return Result.success(Unit)
    }

    override suspend fun updateTeacherPhoto(teacherId: String, photoUrl: String?): Result<Unit> {
        store.value = store.value.map { if (it.id == teacherId) it.copy(photoUrl = photoUrl) else it }
        return Result.success(Unit)
    }
}
