package com.example.data

import android.content.Context
import com.example.R
import com.example.model.StudentRecord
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

interface StudentRepository {
    fun getStudentsFlow(): Flow<List<StudentRecord>>
    suspend fun addStudent(student: StudentRecord): Result<Unit>
    suspend fun updateStudent(student: StudentRecord): Result<Unit>
    suspend fun promoteStudents(studentIds: List<String>, nextClass: String, nextSection: String): Result<Unit>
    suspend fun archiveStudent(studentId: String): Result<Unit>
}

class FirebaseStudentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : StudentRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val studentsCollection = db.collection("students")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to manage student records.")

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

    override fun getStudentsFlow(): Flow<List<StudentRecord>> =
        studentsCollection
            .orderBy("admissionNumber", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StudentRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "students", OperationType.LIST)
            }

    override suspend fun addStudent(student: StudentRecord): Result<Unit> {
        val docRef = if (student.id.isNotBlank()) {
            studentsCollection.document(student.id)
        } else {
            studentsCollection.document()
        }
        return try {
            requireSignedInUid()
            docRef.set(student.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.CREATE)
            Result.failure(root)
        }
    }

    override suspend fun updateStudent(student: StudentRecord): Result<Unit> {
        if (student.id.isBlank()) {
            return Result.failure(IllegalArgumentException("Student document ID is required for update."))
        }
        val docRef = studentsCollection.document(student.id)
        return try {
            requireSignedInUid()
            docRef.set(student.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }

    override suspend fun promoteStudents(
        studentIds: List<String>,
        nextClass: String,
        nextSection: String
    ): Result<Unit> {
        if (studentIds.isEmpty()) return Result.success(Unit)
        return try {
            requireSignedInUid()
            val batch = db.batch()
            for (id in studentIds) {
                val docRef = studentsCollection.document(id)
                batch.update(
                    docRef,
                    mapOf(
                        "className" to nextClass.trim(),
                        "section" to nextSection.trim(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, "students", OperationType.UPDATE)
            Result.failure(root)
        }
    }

    override suspend fun archiveStudent(studentId: String): Result<Unit> {
        if (studentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Student ID is required."))
        }
        val docRef = studentsCollection.document(studentId)
        return try {
            requireSignedInUid()
            docRef.update(
                mapOf(
                    "status" to "ARCHIVED",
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

class UnconfiguredStudentRepository : StudentRepository {
    private val store = MutableStateFlow(
        listOf(
            StudentRecord(
                id = "stu_01",
                studentId = "STU-2026-001",
                admissionNumber = "ADM-8542",
                fullName = "সাদিয়া জাহান",
                dateOfBirth = "15-05-2010",
                gender = "ছাত্রী",
                bloodGroup = "A+",
                address = "ধানমন্ডি, ঢাকা",
                admissionDate = "01-01-2026",
                academicYear = "2026",
                className = "শ্রেণি ১০",
                section = "শাখা ক",
                rollNumber = 1,
                guardianName = "মোঃ রফিকুল ইসলাম",
                guardianMobile = "01711223344",
                previousSchool = "ধানমন্ডি সরকারি বালিকা উচ্চ বিদ্যালয়",
                status = "ACTIVE",
                attendanceRate = "98%",
                gpa = "4.92"
            )
        )
    )

    override fun getStudentsFlow(): Flow<List<StudentRecord>> = store.asStateFlow()

    override suspend fun addStudent(student: StudentRecord): Result<Unit> {
        val docId = student.id.ifBlank { "stu_${System.currentTimeMillis()}" }
        store.value = store.value + student.copy(id = docId)
        return Result.success(Unit)
    }

    override suspend fun updateStudent(student: StudentRecord): Result<Unit> {
        store.value = store.value.map { if (it.id == student.id) student else it }
        return Result.success(Unit)
    }

    override suspend fun promoteStudents(
        studentIds: List<String>,
        nextClass: String,
        nextSection: String
    ): Result<Unit> {
        store.value = store.value.map {
            if (it.id in studentIds) it.copy(className = nextClass, section = nextSection) else it
        }
        return Result.success(Unit)
    }

    override suspend fun archiveStudent(studentId: String): Result<Unit> {
        store.value = store.value.map { if (it.id == studentId) it.copy(status = "ARCHIVED") else it }
        return Result.success(Unit)
    }
}
