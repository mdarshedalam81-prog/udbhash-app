package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AssignmentStatus
import com.example.model.ClassTeacherAssignment
import com.example.model.SchoolAcademicCatalog
import com.example.model.SubjectTeacherAssignment
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DuplicateClassTeacherException(message: String) : IllegalStateException(message)

interface TeacherAssignmentRepository {
    fun observeClassTeacherAssignments(): Flow<List<ClassTeacherAssignment>>
    fun observeSubjectTeacherAssignments(): Flow<List<SubjectTeacherAssignment>>

    suspend fun saveClassTeacherAssignment(
        assignment: ClassTeacherAssignment,
        allowMultipleActive: Boolean = false
    ): Result<Unit>

    suspend fun deleteClassTeacherAssignment(assignmentId: String): Result<Unit>

    suspend fun saveSubjectTeacherAssignment(assignment: SubjectTeacherAssignment): Result<Unit>
    suspend fun deleteSubjectTeacherAssignment(assignmentId: String): Result<Unit>
}

class FirebaseTeacherAssignmentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : TeacherAssignmentRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val classTeachersCol = db.collection("class_teacher_assignments")
    private val subjectTeachersCol = db.collection("subject_teacher_assignments")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException(
                trStatic(
                    "সেশনের মেয়াদ শেষ হয়েছে। অনুগ্রহ করে পুনরায় লগইন করুন।",
                    "Authentication required to manage teacher assignments."
                )
            )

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

    override fun observeClassTeacherAssignments(): Flow<List<ClassTeacherAssignment>> =
        classTeachersCol
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ClassTeacherAssignment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<ClassTeacherAssignment>(
                        { it.className },
                        { it.section },
                        { it.teacherName }
                    )
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "class_teacher_assignments", OperationType.LIST)
            }

    override fun observeSubjectTeacherAssignments(): Flow<List<SubjectTeacherAssignment>> =
        subjectTeachersCol
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SubjectTeacherAssignment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<SubjectTeacherAssignment>(
                        { it.subjectName },
                        { it.teacherName }
                    )
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "subject_teacher_assignments", OperationType.LIST)
            }

    override suspend fun saveClassTeacherAssignment(
        assignment: ClassTeacherAssignment,
        allowMultipleActive: Boolean
    ): Result<Unit> {
        val cleanTeacherId = assignment.teacherId.trim()
        val cleanTeacherName = assignment.teacherName.trim()
        val cleanClassId = assignment.classId.trim()
        val cleanClassName = assignment.className.trim()
        val cleanSection = assignment.section.trim()

        if (cleanTeacherId.isBlank() || cleanTeacherName.length < 2) {
            return Result.failure(
                IllegalArgumentException(trStatic("অনুগ্রহ করে একজন শিক্ষক নির্বাচন করুন।", "Please select a valid teacher."))
            )
        }
        if (cleanClassId.isBlank() || cleanClassName.isBlank() || cleanSection.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("শ্রেণি ও শাখা নির্বাচন আবশ্যক।", "Class and section are required."))
            )
        }

        val isUpdate = assignment.id.isNotBlank()
        val docRef = if (isUpdate) classTeachersCol.document(assignment.id) else classTeachersCol.document()
        val normalized = assignment.copy(
            id = docRef.id,
            teacherId = cleanTeacherId,
            teacherName = cleanTeacherName,
            classId = cleanClassId,
            className = cleanClassName,
            section = cleanSection,
            status = AssignmentStatus.fromRaw(assignment.status).name
        )

        return try {
            requireSignedInUid()
            if (normalized.resolvedStatus == AssignmentStatus.ACTIVE && !allowMultipleActive) {
                val existingActive = classTeachersCol
                    .whereEqualTo("status", AssignmentStatus.ACTIVE.name)
                    .get()
                    .await()
                    .toObjects(ClassTeacherAssignment::class.java)
                val targetCanonicalClass = SchoolAcademicCatalog.canonicalClassId(cleanClassId)
                val conflict = existingActive.firstOrNull { other ->
                    other.id != docRef.id &&
                        (other.classId.equals(cleanClassId, ignoreCase = true) ||
                            SchoolAcademicCatalog.canonicalClassId(other.classId) == targetCanonicalClass) &&
                        other.section.trim().equals(cleanSection, ignoreCase = true)
                }
                if (conflict != null) {
                    return Result.failure(
                        DuplicateClassTeacherException(
                            trStatic(
                                "${normalized.className} (${normalized.section}) এর জন্য ইতিমধ্যে ${conflict.teacherName} সক্রিয় শ্রেণি শিক্ষক হিসেবে নিযুক্ত আছেন।",
                                "${conflict.teacherName} is already the active class teacher for ${normalized.className} (${normalized.section})."
                            )
                        )
                    )
                }
            }

            if (isUpdate) {
                docRef.update(normalized.toUpdateMap()).await()
            } else {
                docRef.set(normalized.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, if (isUpdate) OperationType.UPDATE else OperationType.CREATE)
            Result.failure(root)
        }
    }

    override suspend fun deleteClassTeacherAssignment(assignmentId: String): Result<Unit> {
        if (assignmentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Assignment ID is required."))
        }
        val docRef = classTeachersCol.document(assignmentId)
        return try {
            requireSignedInUid()
            // Deletes ONLY the assignment record — never touches teachers/{id} profile
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.DELETE)
            Result.failure(root)
        }
    }

    override suspend fun saveSubjectTeacherAssignment(assignment: SubjectTeacherAssignment): Result<Unit> {
        val cleanTeacherId = assignment.teacherId.trim()
        val cleanTeacherName = assignment.teacherName.trim()
        val cleanSubjectId = assignment.subjectId.trim()
        val cleanSubjectName = assignment.subjectName.trim()
        val cleanClassIds = assignment.classIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val cleanSection = assignment.section.trim()

        if (cleanTeacherId.isBlank() || cleanTeacherName.length < 2) {
            return Result.failure(
                IllegalArgumentException(trStatic("অনুগ্রহ করে একজন শিক্ষক নির্বাচন করুন।", "Please select a valid teacher."))
            )
        }
        if (cleanSubjectId.isBlank() || cleanSubjectName.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("বিষয় নির্বাচন আবশ্যক।", "Subject selection is required."))
            )
        }
        if (cleanClassIds.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(trStatic("কমপক্ষে একটি শ্রেণি নির্বাচন করুন।", "Select at least one class."))
            )
        }

        val isUpdate = assignment.id.isNotBlank()
        val docRef = if (isUpdate) subjectTeachersCol.document(assignment.id) else subjectTeachersCol.document()
        val normalized = assignment.copy(
            id = docRef.id,
            teacherId = cleanTeacherId,
            teacherName = cleanTeacherName,
            subjectId = cleanSubjectId,
            subjectName = cleanSubjectName,
            classIds = cleanClassIds,
            section = cleanSection,
            status = AssignmentStatus.fromRaw(assignment.status).name
        )

        return try {
            requireSignedInUid()
            if (isUpdate) {
                docRef.update(normalized.toUpdateMap()).await()
            } else {
                docRef.set(normalized.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, if (isUpdate) OperationType.UPDATE else OperationType.CREATE)
            Result.failure(root)
        }
    }

    override suspend fun deleteSubjectTeacherAssignment(assignmentId: String): Result<Unit> {
        if (assignmentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Assignment ID is required."))
        }
        val docRef = subjectTeachersCol.document(assignmentId)
        return try {
            requireSignedInUid()
            // Deletes ONLY the assignment record — never touches teachers/{id} profile
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.DELETE)
            Result.failure(root)
        }
    }
}

class UnconfiguredTeacherAssignmentRepository : TeacherAssignmentRepository {
    private val classTeacherStore = MutableStateFlow(
        listOf(
            ClassTeacherAssignment(
                id = "cta_09_sci",
                teacherId = "TCH-2026-001",
                teacherName = "মোঃ আব্দুল্লাহ আল মামুন",
                classId = "CLASS_9",
                className = "নবম শ্রেণি",
                section = "বিজ্ঞান",
                status = AssignmentStatus.ACTIVE.name
            )
        )
    )

    private val subjectTeacherStore = MutableStateFlow(
        listOf(
            SubjectTeacherAssignment(
                id = "sta_phy_9_10",
                teacherId = "TCH-2026-001",
                teacherName = "মোঃ আব্দুল্লাহ আল মামুন",
                subjectId = "SUB_PHY",
                subjectName = "পদার্থবিজ্ঞান",
                classIds = listOf("CLASS_9", "CLASS_10"),
                section = "বিজ্ঞান",
                status = AssignmentStatus.ACTIVE.name
            )
        )
    )

    override fun observeClassTeacherAssignments(): Flow<List<ClassTeacherAssignment>> =
        classTeacherStore.asStateFlow()

    override fun observeSubjectTeacherAssignments(): Flow<List<SubjectTeacherAssignment>> =
        subjectTeacherStore.asStateFlow()

    override suspend fun saveClassTeacherAssignment(
        assignment: ClassTeacherAssignment,
        allowMultipleActive: Boolean
    ): Result<Unit> {
        if (assignment.teacherId.isBlank() || assignment.teacherName.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Teacher selection is required."))
        }
        if (assignment.classId.isBlank() || assignment.className.isBlank() || assignment.section.isBlank()) {
            return Result.failure(IllegalArgumentException("Class and section are required."))
        }
        val docId = assignment.id.ifBlank { "cta_${System.currentTimeMillis()}" }
        val normalized = assignment.copy(id = docId)

        if (normalized.resolvedStatus == AssignmentStatus.ACTIVE && !allowMultipleActive) {
            val targetCanonical = SchoolAcademicCatalog.canonicalClassId(normalized.classId)
            val conflict = classTeacherStore.value.firstOrNull { other ->
                other.id != docId &&
                    other.resolvedStatus == AssignmentStatus.ACTIVE &&
                    SchoolAcademicCatalog.canonicalClassId(other.classId) == targetCanonical &&
                    other.section.trim().equals(normalized.section.trim(), ignoreCase = true)
            }
            if (conflict != null) {
                return Result.failure(
                    DuplicateClassTeacherException(
                        "${normalized.className} (${normalized.section}) already has active class teacher ${conflict.teacherName}."
                    )
                )
            }
        }

        classTeacherStore.value = if (assignment.id.isNotBlank() && classTeacherStore.value.any { it.id == docId }) {
            classTeacherStore.value.map { if (it.id == docId) normalized else it }
        } else {
            classTeacherStore.value + normalized
        }
        return Result.success(Unit)
    }

    override suspend fun deleteClassTeacherAssignment(assignmentId: String): Result<Unit> {
        classTeacherStore.value = classTeacherStore.value.filterNot { it.id == assignmentId }
        return Result.success(Unit)
    }

    override suspend fun saveSubjectTeacherAssignment(assignment: SubjectTeacherAssignment): Result<Unit> {
        if (assignment.teacherId.isBlank() || assignment.teacherName.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Teacher selection is required."))
        }
        if (assignment.subjectId.isBlank() || assignment.subjectName.isBlank()) {
            return Result.failure(IllegalArgumentException("Subject selection is required."))
        }
        if (assignment.classIds.isEmpty()) {
            return Result.failure(IllegalArgumentException("Select at least one class."))
        }
        val docId = assignment.id.ifBlank { "sta_${System.currentTimeMillis()}" }
        val normalized = assignment.copy(id = docId)
        subjectTeacherStore.value = if (assignment.id.isNotBlank() && subjectTeacherStore.value.any { it.id == docId }) {
            subjectTeacherStore.value.map { if (it.id == docId) normalized else it }
        } else {
            subjectTeacherStore.value + normalized
        }
        return Result.success(Unit)
    }

    override suspend fun deleteSubjectTeacherAssignment(assignmentId: String): Result<Unit> {
        subjectTeacherStore.value = subjectTeacherStore.value.filterNot { it.id == assignmentId }
        return Result.success(Unit)
    }
}
