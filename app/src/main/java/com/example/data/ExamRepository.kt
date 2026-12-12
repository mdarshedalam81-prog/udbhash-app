package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.ExamAuditLog
import com.example.model.ExamIdFactory
import com.example.model.ExamLifecycleStatus
import com.example.model.ExamNotificationRecord
import com.example.model.ExamNotificationType
import com.example.model.ExamResultCalculator
import com.example.model.ExamSubjectSchedule
import com.example.model.ExaminationRecord
import com.example.model.GradingPolicyRecord
import com.example.model.MarksSubmissionStatus
import com.example.model.ResultApprovalStatus
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentExamMarkRecord
import com.example.model.StudentExamResultRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface ExamRepository {
    fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>>
    fun getClassesFlow(): Flow<List<ClassRecord>>
    fun getSectionsFlow(): Flow<List<SectionRecord>>
    fun getSubjectsFlow(): Flow<List<SubjectRecord>>
    fun getStudentsFlow(): Flow<List<StudentRecord>>
    fun getTeachersFlow(): Flow<List<TeacherRecord>>

    fun observeGradingPolicies(): Flow<List<GradingPolicyRecord>>
    fun observeExaminations(role: UserRole): Flow<List<ExaminationRecord>>
    fun observeExamSchedules(role: UserRole): Flow<List<ExamSubjectSchedule>>
    fun observeStudentMarks(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>,
        teacherRecordId: String = ""
    ): Flow<List<StudentExamMarkRecord>>

    fun observeStudentResults(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>
    ): Flow<List<StudentExamResultRecord>>

    fun observeExamAuditLogs(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ): Flow<List<ExamAuditLog>>

    fun observeExamNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<ExamNotificationRecord>>

    suspend fun saveGradingPolicy(
        policy: GradingPolicyRecord,
        actorUid: String
    ): Result<String>

    suspend fun saveExamination(
        exam: ExaminationRecord,
        actorUid: String
    ): Result<String>

    suspend fun cancelExamination(
        examId: String,
        reason: String,
        actorUid: String
    ): Result<Unit>

    suspend fun saveSubjectSchedule(
        schedule: ExamSubjectSchedule,
        actorUid: String
    ): Result<String>

    suspend fun publishExamRoutine(
        exam: ExaminationRecord,
        schedules: List<ExamSubjectSchedule>,
        actorUid: String
    ): Result<Unit>

    suspend fun saveBulkSubjectMarks(
        exam: ExaminationRecord,
        schedule: ExamSubjectSchedule,
        policy: GradingPolicyRecord,
        marks: List<StudentExamMarkRecord>,
        submitForApproval: Boolean,
        actorUid: String,
        actorName: String,
        actorRole: String,
        correctionReason: String = ""
    ): Result<Int>

    suspend fun processAndSaveResults(
        exam: ExaminationRecord,
        allExamMarks: List<StudentExamMarkRecord>,
        policy: GradingPolicyRecord,
        approveResults: Boolean,
        actorUid: String
    ): Result<List<StudentExamResultRecord>>

    suspend fun publishExamResults(
        exam: ExaminationRecord,
        processedResults: List<StudentExamResultRecord>,
        examMarks: List<StudentExamMarkRecord>,
        examSchedules: List<ExamSubjectSchedule>,
        actorUid: String
    ): Result<Int>

    suspend fun correctPublishedMark(
        exam: ExaminationRecord,
        schedule: ExamSubjectSchedule,
        existingMark: StudentExamMarkRecord,
        newWritten: Double,
        newMcq: Double,
        newPractical: Double,
        newOther: Double,
        reason: String,
        policy: GradingPolicyRecord,
        allExamMarks: List<StudentExamMarkRecord>,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit>
}

class FirebaseExamRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : ExamRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val policiesCol = db.collection("grading_policies")
    private val examsCol = db.collection("examinations")
    private val schedulesCol = db.collection("exam_subject_schedules")
    private val marksCol = db.collection("student_exam_marks")
    private val resultsCol = db.collection("student_exam_results")
    private val auditCol = db.collection("exam_audit_logs")
    private val notificationsCol = db.collection("exam_notifications")

    private fun requireActorUid(fallbackUid: String): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: fallbackUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                com.example.ui.theme.trStatic(
                    "পরীক্ষা ব্যবস্থাপনার জন্য লগইন প্রয়োজন।",
                    "Authentication required to manage examinations."
                )
            )

    private fun unwrapFailure(error: Throwable, path: String): Throwable {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) {
            throw error
        }
        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
        return fsError ?: error
    }

    override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> =
        db.collection("academic_years").snapshots()
            .map { it.toObjects(AcademicYearRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "academic_years")
                emit(emptyList())
            }

    override fun getClassesFlow(): Flow<List<ClassRecord>> =
        db.collection("classes").snapshots()
            .map { it.toObjects(ClassRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "classes")
                emit(emptyList())
            }

    override fun getSectionsFlow(): Flow<List<SectionRecord>> =
        db.collection("sections").snapshots()
            .map { it.toObjects(SectionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "sections")
                emit(emptyList())
            }

    override fun getSubjectsFlow(): Flow<List<SubjectRecord>> =
        db.collection("subjects").snapshots()
            .map { it.toObjects(SubjectRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "subjects")
                emit(emptyList())
            }

    override fun getStudentsFlow(): Flow<List<StudentRecord>> =
        db.collection("students").snapshots()
            .map { it.toObjects(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "students")
                emit(emptyList())
            }

    override fun getTeachersFlow(): Flow<List<TeacherRecord>> =
        db.collection("teachers").snapshots()
            .map { it.toObjects(TeacherRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "teachers")
                emit(emptyList())
            }

    override fun observeGradingPolicies(): Flow<List<GradingPolicyRecord>> =
        policiesCol.snapshots()
            .map { snap ->
                snap.toObjects(GradingPolicyRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.isDefault }
            }
            .catch { err ->
                unwrapFailure(err, "grading_policies")
                emit(emptyList())
            }

    override fun observeExaminations(role: UserRole): Flow<List<ExaminationRecord>> {
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN, UserRole.TEACHER -> {
                examsCol.snapshots().map { snap ->
                    snap.toObjects(ExaminationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            UserRole.STUDENT, UserRole.GUARDIAN -> {
                val routineFlow = examsCol.whereEqualTo("routinePublished", true).snapshots()
                    .map { it.toObjects(ExaminationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }
                val resultFlow = examsCol.whereEqualTo("resultsPublished", true).snapshots()
                    .map { it.toObjects(ExaminationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }
                combine(routineFlow, resultFlow) { a, b ->
                    (a + b).distinctBy { it.id }
                }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { err ->
                unwrapFailure(err, "examinations")
                emit(emptyList())
            }
    }

    override fun observeExamSchedules(role: UserRole): Flow<List<ExamSubjectSchedule>> {
        val query = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN, UserRole.TEACHER -> schedulesCol
            UserRole.STUDENT, UserRole.GUARDIAN -> schedulesCol.whereEqualTo("routinePublished", true)
            UserRole.STAFF -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(ExamSubjectSchedule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<ExamSubjectSchedule> { it.examDate }.thenBy { it.subjectCode })
            }
            .catch { err ->
                unwrapFailure(err, "exam_subject_schedules")
                emit(emptyList())
            }
    }

    override fun observeStudentMarks(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>,
        teacherRecordId: String
    ): Flow<List<StudentExamMarkRecord>> {
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                marksCol.snapshots(MetadataChanges.INCLUDE).map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(StudentExamMarkRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                    }
                }
            }
            UserRole.TEACHER -> {
                val safeClasses = assignedTeacherClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
                val byClassFlow = if (safeClasses.isNotEmpty()) {
                    marksCol.whereIn("className", safeClasses).snapshots(MetadataChanges.INCLUDE).map { snap ->
                        snap.documents.mapNotNull { doc ->
                            doc.toObject(StudentExamMarkRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                        }
                    }.catch { emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }

                val tId = teacherRecordId.ifBlank { profile.studentOrStaffId.orEmpty() }.trim()
                val byTeacherFlow = if (tId.isNotBlank()) {
                    marksCol.whereEqualTo("assignedTeacherId", tId).snapshots(MetadataChanges.INCLUDE).map { snap ->
                        snap.documents.mapNotNull { doc ->
                            doc.toObject(StudentExamMarkRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                        }
                    }.catch { emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }

                combine(byClassFlow, byTeacherFlow) { a, b ->
                    (a + b).distinctBy { it.id }
                }
            }
            UserRole.STUDENT -> {
                val stuId = profile.studentOrStaffId?.trim().orEmpty()
                if (stuId.isEmpty()) return flowOf(emptyList())
                marksCol
                    .whereEqualTo("studentId", stuId)
                    .whereEqualTo("submissionStatus", MarksSubmissionStatus.PUBLISHED.name)
                    .snapshots(MetadataChanges.INCLUDE)
                    .map { snap ->
                        snap.documents.mapNotNull { doc ->
                            doc.toObject(StudentExamMarkRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                        }
                    }
            }
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                if (mobile.isEmpty()) return flowOf(emptyList())
                marksCol
                    .whereEqualTo("guardianMobile", mobile)
                    .whereEqualTo("submissionStatus", MarksSubmissionStatus.PUBLISHED.name)
                    .snapshots(MetadataChanges.INCLUDE)
                    .map { snap ->
                        snap.documents.mapNotNull { doc ->
                            doc.toObject(StudentExamMarkRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                        }
                    }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedWith(compareBy<StudentExamMarkRecord> { it.rollNumber }.thenBy { it.subjectCode }) }
            .catch { err ->
                unwrapFailure(err, "student_exam_marks")
                emit(emptyList())
            }
    }

    override fun observeStudentResults(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>
    ): Flow<List<StudentExamResultRecord>> {
        val query = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> resultsCol
            UserRole.TEACHER -> {
                val safeClasses = assignedTeacherClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
                if (safeClasses.isEmpty()) return flowOf(emptyList())
                resultsCol.whereIn("className", safeClasses)
            }
            UserRole.STUDENT -> {
                val stuId = profile.studentOrStaffId?.trim().orEmpty()
                if (stuId.isEmpty()) return flowOf(emptyList())
                resultsCol
                    .whereEqualTo("studentId", stuId)
                    .whereEqualTo("approvalStatus", ResultApprovalStatus.PUBLISHED.name)
            }
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                if (mobile.isEmpty()) return flowOf(emptyList())
                resultsCol
                    .whereEqualTo("guardianMobile", mobile)
                    .whereEqualTo("approvalStatus", ResultApprovalStatus.PUBLISHED.name)
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return query.snapshots()
            .map { snap ->
                snap.toObjects(StudentExamResultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<StudentExamResultRecord> { if (it.meritRank > 0) it.meritRank else Int.MAX_VALUE }.thenBy { it.rollNumber })
            }
            .catch { err ->
                unwrapFailure(err, "student_exam_results")
                emit(emptyList())
            }
    }

    override fun observeExamAuditLogs(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ): Flow<List<ExamAuditLog>> {
        val query = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> auditCol
            UserRole.TEACHER -> {
                val safeClasses = assignedTeacherClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
                if (safeClasses.isEmpty()) return flowOf(emptyList())
                auditCol.whereIn("className", safeClasses)
            }
            else -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(ExamAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                unwrapFailure(err, "exam_audit_logs")
                emit(emptyList())
            }
    }

    override fun observeExamNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<ExamNotificationRecord>> {
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                notificationsCol.snapshots()
                    .map { it.toObjects(ExamNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }
            UserRole.STUDENT -> {
                val stuId = profile.studentOrStaffId?.trim().orEmpty()
                val personalFlow = if (stuId.isNotEmpty()) {
                    notificationsCol
                        .whereArrayContains("targetRoles", "STUDENT")
                        .whereEqualTo("targetStudentId", stuId)
                        .snapshots()
                        .map { it.toObjects(ExamNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                        .catch { emit(emptyList()) }
                } else flowOf(emptyList())

                val routineFlow = notificationsCol
                    .whereArrayContains("targetRoles", "STUDENT")
                    .whereEqualTo("notificationType", ExamNotificationType.EXAM_ROUTINE.name)
                    .snapshots()
                    .map { it.toObjects(ExamNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }

                combine(personalFlow, routineFlow) { a, b -> (a + b).distinctBy { it.id.ifBlank { it.dedupeKey } } }
            }
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                val personalFlow = if (mobile.isNotEmpty()) {
                    notificationsCol
                        .whereArrayContains("targetRoles", "GUARDIAN")
                        .whereEqualTo("guardianMobile", mobile)
                        .snapshots()
                        .map { it.toObjects(ExamNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                        .catch { emit(emptyList()) }
                } else flowOf(emptyList())

                val routineFlow = notificationsCol
                    .whereArrayContains("targetRoles", "GUARDIAN")
                    .whereEqualTo("notificationType", ExamNotificationType.EXAM_ROUTINE.name)
                    .snapshots()
                    .map { it.toObjects(ExamNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }

                combine(personalFlow, routineFlow) { a, b -> (a + b).distinctBy { it.id.ifBlank { it.dedupeKey } } }
            }
            UserRole.TEACHER -> {
                notificationsCol
                    .whereArrayContains("targetRoles", "TEACHER")
                    .snapshots()
                    .map { it.toObjects(ExamNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { err ->
                unwrapFailure(err, "exam_notifications")
                emit(emptyList())
            }
    }

    override suspend fun saveGradingPolicy(
        policy: GradingPolicyRecord,
        actorUid: String
    ): Result<String> {
        if (policy.policyName.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("গ্রেডিং নীতিমালার নাম লিখুন।", "Please enter a grading policy name.")
                )
            )
        }
        if (policy.gradeRules.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("কমপক্ষে একটি গ্রেড ব্র্যাকেট যোগ করুন।", "Add at least one grade bracket.")
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            val docId = policy.id.ifBlank { policiesCol.document().id }
            val docRef = policiesCol.document(docId)
            val exists = runCatching { docRef.get().await().exists() }.getOrDefault(false)

            val batch = db.batch()
            if (policy.isDefault) {
                val existingDefaults = runCatching {
                    policiesCol.whereEqualTo("isDefault", true).get().await()
                }.getOrNull()
                existingDefaults?.documents?.forEach { other ->
                    if (other.id != docId) {
                        batch.update(other.reference, "isDefault", false)
                    }
                }
            }
            if (exists) {
                batch.update(docRef, policy.toWriteMap(uid, isCreate = false))
            } else {
                batch.set(docRef, policy.toWriteMap(uid, isCreate = true))
            }
            batch.commit().await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "grading_policies")
            Result.failure(e)
        }
    }

    override suspend fun saveExamination(
        exam: ExaminationRecord,
        actorUid: String
    ): Result<String> {
        if (exam.examName.isBlank() || exam.className.isBlank() || exam.startDate.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "পরীক্ষার নাম, শ্রেণি এবং শুরুর তারিখ প্রদান করুন।",
                        "Provide exam name, class, and start date."
                    )
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            val isNew = exam.id.isBlank()
            val docId = exam.id.ifBlank {
                ExamIdFactory.examId(exam.schoolCode, exam.academicYear, exam.className, exam.examName)
            }
            val docRef = examsCol.document(docId)
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            if (isNew && existingSnap?.exists() == true) {
                return Result.failure(
                    IllegalStateException(
                        trStatic(
                            "এই শ্রেণি ও শিক্ষাবর্ষে একই নামে পরীক্ষা ইতিমধ্যে তৈরি আছে।",
                            "An examination with the same name already exists for this class and academic year."
                        )
                    )
                )
            }
            if (existingSnap?.exists() == true) {
                docRef.update(exam.toWriteMap(uid, isCreate = false)).await()
            } else {
                docRef.set(exam.toWriteMap(uid, isCreate = true)).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "examinations")
            Result.failure(e)
        }
    }

    override suspend fun cancelExamination(
        examId: String,
        reason: String,
        actorUid: String
    ): Result<Unit> {
        if (reason.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("পরীক্ষা বাতিলের কারণ লিখুন।", "Please provide a reason for cancelling the exam.")
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            examsCol.document(examId).update(
                mapOf(
                    "status" to ExamLifecycleStatus.CANCELLED.name,
                    "cancelReason" to reason.trim(),
                    "modifiedBy" to uid,
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "examinations")
            Result.failure(e)
        }
    }

    override suspend fun saveSubjectSchedule(
        schedule: ExamSubjectSchedule,
        actorUid: String
    ): Result<String> {
        if (schedule.examId.isBlank() || schedule.subjectCode.isBlank() || schedule.subjectNameBn.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("পরীক্ষা ও বিষয় নির্বাচন করুন।", "Please select an examination and subject.")
                )
            )
        }
        val computedTotal = schedule.computedTotalMax
        if (computedTotal <= 0.0 || schedule.passMarks < 0.0 || schedule.passMarks > computedTotal) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "সর্বোচ্চ নম্বর ও পাস নম্বর সঠিকভাবে নির্ধারণ করুন।",
                        "Set valid maximum marks and pass marks."
                    )
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            val docId = schedule.id.ifBlank { ExamIdFactory.scheduleId(schedule.examId, schedule.subjectCode) }
            val docRef = schedulesCol.document(docId)
            val exists = runCatching { docRef.get().await().exists() }.getOrDefault(false)
            if (exists) {
                docRef.update(schedule.toWriteMap(uid, isCreate = false)).await()
            } else {
                docRef.set(schedule.toWriteMap(uid, isCreate = true)).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "exam_subject_schedules")
            Result.failure(e)
        }
    }

    override suspend fun publishExamRoutine(
        exam: ExaminationRecord,
        schedules: List<ExamSubjectSchedule>,
        actorUid: String
    ): Result<Unit> {
        if (schedules.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "রুটিন প্রকাশের আগে অন্তত একটি বিষয়ের সময়সূচি যোগ করুন।",
                        "Add at least one subject schedule before publishing the routine."
                    )
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            val batch = db.batch()
            val updatedStatus = if (exam.resolvedStatus == ExamLifecycleStatus.DRAFT) {
                ExamLifecycleStatus.ROUTINE_PUBLISHED.name
            } else {
                exam.status
            }
            val updatedExam = exam.copy(routinePublished = true, status = updatedStatus)
            batch.update(examsCol.document(exam.id), updatedExam.toWriteMap(uid, isCreate = false))

            schedules.forEach { sch ->
                val schId = sch.id.ifBlank { ExamIdFactory.scheduleId(exam.id, sch.subjectCode) }
                batch.update(
                    schedulesCol.document(schId),
                    sch.copy(routinePublished = true).toWriteMap(uid, isCreate = false)
                )
            }

            val notifId = ExamIdFactory.notificationId(exam.id, exam.className, ExamNotificationType.EXAM_ROUTINE)
            val notifRef = notificationsCol.document(notifId)
            val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
            if (!notifExists) {
                val notif = ExamNotificationRecord(
                    id = notifId,
                    dedupeKey = notifId,
                    examId = exam.id,
                    examName = exam.examName,
                    notificationType = ExamNotificationType.EXAM_ROUTINE.name,
                    title = trStatic(
                        "পরীক্ষার রুটিন প্রকাশিত: ${exam.examName}",
                        "Exam Routine Published: ${exam.examName}"
                    ),
                    message = trStatic(
                        "${exam.className} (${exam.academicYear}) — ${exam.examName}-এর সময়সূচি প্রকাশিত হয়েছে। শুরুর তারিখ: ${exam.startDate}।",
                        "${localizeClassStatic(exam.className)} (${exam.academicYear}) — ${exam.examName} routine published. Starts: ${exam.startDate}."
                    ),
                    targetRoles = listOf("STUDENT", "GUARDIAN", "TEACHER", "SCHOOL_ADMIN"),
                    className = exam.className,
                    academicYear = exam.academicYear
                )
                batch.set(notifRef, notif.toCreateMap(uid))
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "examinations")
            Result.failure(e)
        }
    }

    override suspend fun saveBulkSubjectMarks(
        exam: ExaminationRecord,
        schedule: ExamSubjectSchedule,
        policy: GradingPolicyRecord,
        marks: List<StudentExamMarkRecord>,
        submitForApproval: Boolean,
        actorUid: String,
        actorName: String,
        actorRole: String,
        correctionReason: String
    ): Result<Int> {
        if (marks.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "কোনো শিক্ষার্থীর নম্বর তালিকা পাওয়া যায়নি।",
                        "No student marks list provided."
                    )
                )
            )
        }
        marks.forEach { m ->
            val validation = ExamResultCalculator.validateMarkInput(
                written = m.writtenMarks,
                mcq = m.mcqMarks,
                practical = m.practicalMarks,
                other = m.otherMarks,
                schedule = schedule
            )
            if (validation != null) {
                return Result.failure(IllegalArgumentException("${m.studentName}: $validation"))
            }
        }
        return try {
            val uid = requireActorUid(actorUid)
            val targetStatus = if (submitForApproval) MarksSubmissionStatus.SUBMITTED else MarksSubmissionStatus.DRAFT
            val batch = db.batch()
            var savedCount = 0

            for (item in marks) {
                val docId = ExamIdFactory.studentMarkId(exam.id, item.studentId, schedule.subjectCode)
                val docRef = marksCol.document(docId)
                val existingSnap = runCatching { docRef.get().await() }.getOrNull()
                val exists = existingSnap?.exists() == true
                val prevTotal = existingSnap?.getDouble("totalMarks")
                val prevStatus = existingSnap?.getString("submissionStatus")

                if (exists && prevStatus == MarksSubmissionStatus.PUBLISHED.name) {
                    return Result.failure(
                        IllegalStateException(
                            trStatic(
                                "প্রকাশিত নম্বর (${item.studentName}) পরিবর্তন করতে অনুমোদিত সংশোধন ডায়ালগ ব্যবহার করুন।",
                                "Use the authorized correction dialog to edit published marks for ${item.studentName}."
                            )
                        )
                    )
                }

                val evaluated = ExamResultCalculator.evaluateSubjectMark(
                    written = item.writtenMarks,
                    mcq = item.mcqMarks,
                    practical = item.practicalMarks,
                    other = item.otherMarks,
                    schedule = schedule,
                    policy = policy
                )

                val prepared = item.copy(
                    id = docId,
                    examId = exam.id,
                    examName = exam.examName,
                    schoolCode = exam.schoolCode,
                    academicYear = exam.academicYear,
                    subjectCode = schedule.subjectCode,
                    subjectNameBn = schedule.subjectNameBn,
                    subjectNameEn = schedule.subjectNameEn,
                    isOptional = schedule.isOptional,
                    maxWritten = schedule.maxWritten,
                    maxMcq = schedule.maxMcq,
                    maxPractical = schedule.maxPractical,
                    maxOther = schedule.maxOther,
                    totalMarks = evaluated.totalMarks,
                    maxMarks = evaluated.maxMarks,
                    passMarks = schedule.passMarks,
                    percentage = evaluated.percentage,
                    letterGrade = evaluated.letterGrade,
                    gradePoint = evaluated.gradePoint,
                    isPassed = evaluated.isPassed,
                    submissionStatus = targetStatus.name,
                    assignedTeacherId = schedule.assignedTeacherId,
                    correctionReason = if (exists && prevTotal != null && prevTotal != evaluated.totalMarks) {
                        correctionReason.ifBlank { trStatic("নম্বর হালনাগাদ", "Marks updated") }
                    } else {
                        item.correctionReason
                    }
                )

                if (exists) {
                    batch.update(docRef, prepared.toWriteMap(uid, isCreate = false))
                    if (prevTotal != null && prevTotal != evaluated.totalMarks) {
                        val log = ExamAuditLog(
                            examId = exam.id,
                            examName = exam.examName,
                            studentId = prepared.studentId,
                            studentName = prepared.studentName,
                            className = prepared.className,
                            subjectCode = prepared.subjectCode,
                            previousMarks = prevTotal,
                            newMarks = evaluated.totalMarks,
                            previousStatus = prevStatus ?: "",
                            newStatus = targetStatus.name,
                            reason = correctionReason.ifBlank {
                                trStatic("শিক্ষক/অ্যাডমিন কর্তৃক নম্বর সংশোধন", "Marks corrected by Teacher/Admin")
                            },
                            changedByUid = uid,
                            changedByName = actorName,
                            changedByRole = actorRole
                        )
                        batch.set(auditCol.document(), log.toCreateMap())
                    }
                } else {
                    batch.set(docRef, prepared.toWriteMap(uid, isCreate = true))
                }
                savedCount++
            }

            val schId = schedule.id.ifBlank { ExamIdFactory.scheduleId(exam.id, schedule.subjectCode) }
            batch.update(
                schedulesCol.document(schId),
                schedule.copy(marksStatus = targetStatus.name).toWriteMap(uid, isCreate = false)
            )

            val nextExamStatus = when {
                exam.resolvedStatus == ExamLifecycleStatus.PUBLISHED -> ExamLifecycleStatus.PUBLISHED.name
                submitForApproval -> ExamLifecycleStatus.UNDER_REVIEW.name
                else -> ExamLifecycleStatus.MARKS_ENTRY.name
            }
            if (exam.status != nextExamStatus && exam.resolvedStatus != ExamLifecycleStatus.PUBLISHED) {
                batch.update(
                    examsCol.document(exam.id),
                    exam.copy(status = nextExamStatus).toWriteMap(uid, isCreate = false)
                )
            }

            batch.commit().await()
            Result.success(savedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "student_exam_marks")
            Result.failure(e)
        }
    }

    override suspend fun processAndSaveResults(
        exam: ExaminationRecord,
        allExamMarks: List<StudentExamMarkRecord>,
        policy: GradingPolicyRecord,
        approveResults: Boolean,
        actorUid: String
    ): Result<List<StudentExamResultRecord>> {
        val grouped = allExamMarks.filter { it.examId == exam.id }.groupBy { it.studentId }
        if (grouped.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "ফলাফল প্রক্রিয়াকরণের জন্য কোনো বিষয়ের নম্বর পাওয়া যায়নি।",
                        "No subject marks found to process results."
                    )
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            val targetApproval = if (approveResults) ResultApprovalStatus.APPROVED else ResultApprovalStatus.PENDING_REVIEW
            val rawResults = grouped.values.mapNotNull { stuMarks ->
                ExamResultCalculator.computeStudentResult(
                    exam = exam,
                    studentMarks = stuMarks,
                    policy = policy,
                    approvalStatus = targetApproval
                )
            }
            val ranked = ExamResultCalculator.assignMeritRanks(rawResults)
            val batch = db.batch()

            for (res in ranked) {
                val resRef = resultsCol.document(res.id)
                val exists = runCatching { resRef.get().await().exists() }.getOrDefault(false)
                if (exists) {
                    batch.update(resRef, res.toWriteMap(uid, isCreate = false, stampPublished = false))
                } else {
                    batch.set(resRef, res.toWriteMap(uid, isCreate = true, stampPublished = false))
                }
            }

            if (approveResults) {
                allExamMarks.filter { it.examId == exam.id }.forEach { mark ->
                    val markId = mark.id.ifBlank { ExamIdFactory.studentMarkId(exam.id, mark.studentId, mark.subjectCode) }
                    batch.update(
                        marksCol.document(markId),
                        mark.copy(submissionStatus = MarksSubmissionStatus.APPROVED.name).toWriteMap(uid, isCreate = false)
                    )
                }
                batch.update(
                    examsCol.document(exam.id),
                    exam.copy(status = ExamLifecycleStatus.APPROVED.name).toWriteMap(uid, isCreate = false)
                )
            } else if (exam.resolvedStatus != ExamLifecycleStatus.APPROVED && exam.resolvedStatus != ExamLifecycleStatus.PUBLISHED) {
                batch.update(
                    examsCol.document(exam.id),
                    exam.copy(status = ExamLifecycleStatus.UNDER_REVIEW.name).toWriteMap(uid, isCreate = false)
                )
            }

            batch.commit().await()
            Result.success(ranked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "student_exam_results")
            Result.failure(e)
        }
    }

    override suspend fun publishExamResults(
        exam: ExaminationRecord,
        processedResults: List<StudentExamResultRecord>,
        examMarks: List<StudentExamMarkRecord>,
        examSchedules: List<ExamSubjectSchedule>,
        actorUid: String
    ): Result<Int> {
        if (processedResults.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "প্রকাশ করার আগে ফলাফল প্রক্রিয়াকরণ ও অনুমোদন সম্পন্ন করুন।",
                        "Process and approve results before publishing."
                    )
                )
            )
        }
        return try {
            val uid = requireActorUid(actorUid)
            val batch = db.batch()

            // 1. Update Exam header -> PUBLISHED
            batch.update(
                examsCol.document(exam.id),
                exam.copy(
                    status = ExamLifecycleStatus.PUBLISHED.name,
                    resultsPublished = true,
                    routinePublished = true
                ).toWriteMap(uid, isCreate = false)
            )

            // 2. Update schedules -> PUBLISHED
            examSchedules.filter { it.examId == exam.id }.forEach { sch ->
                val schId = sch.id.ifBlank { ExamIdFactory.scheduleId(exam.id, sch.subjectCode) }
                batch.update(
                    schedulesCol.document(schId),
                    sch.copy(
                        marksStatus = MarksSubmissionStatus.PUBLISHED.name,
                        routinePublished = true
                    ).toWriteMap(uid, isCreate = false)
                )
            }

            // 3. Update marks -> PUBLISHED
            examMarks.filter { it.examId == exam.id }.forEach { mark ->
                val markId = mark.id.ifBlank { ExamIdFactory.studentMarkId(exam.id, mark.studentId, mark.subjectCode) }
                batch.update(
                    marksCol.document(markId),
                    mark.copy(submissionStatus = MarksSubmissionStatus.PUBLISHED.name).toWriteMap(uid, isCreate = false)
                )
            }

            // 4. Update results -> PUBLISHED + send deduplicated student/guardian notifications
            var sentNotifs = 0
            for (res in processedResults) {
                val resId = res.id.ifBlank { ExamIdFactory.studentResultId(exam.id, res.studentId) }
                val resRef = resultsCol.document(resId)
                val exists = runCatching { resRef.get().await().exists() }.getOrDefault(false)
                val publishedRes = res.copy(
                    id = resId,
                    approvalStatus = ResultApprovalStatus.PUBLISHED.name
                )
                if (exists) {
                    batch.update(resRef, publishedRes.toWriteMap(uid, isCreate = false, stampPublished = true))
                } else {
                    batch.set(resRef, publishedRes.toWriteMap(uid, isCreate = true, stampPublished = true))
                }

                val notifId = ExamIdFactory.notificationId(exam.id, res.studentId, ExamNotificationType.RESULT_PUBLISHED)
                val notifRef = notificationsCol.document(notifId)
                val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
                if (!notifExists) {
                    val outcomeLocalized = res.resolvedOutcome.localizedTitle()
                    val notif = ExamNotificationRecord(
                        id = notifId,
                        dedupeKey = notifId,
                        examId = exam.id,
                        examName = exam.examName,
                        notificationType = ExamNotificationType.RESULT_PUBLISHED.name,
                        title = trStatic(
                            "পরীক্ষার ফলাফল প্রকাশিত: ${exam.examName}",
                            "Exam Result Published: ${exam.examName}"
                        ),
                        message = trStatic(
                            "${res.studentName} (${res.className} - ${res.sectionName}, রোল ${res.rollNumber})-এর ফলাফল প্রকাশিত হয়েছে। গ্রেড: ${res.finalGrade}, GPA: ${res.gpa} ($outcomeLocalized)।",
                            "${res.studentName} (${localizeClassStatic(res.className)} - ${localizeSectionStatic(res.sectionName)}, Roll ${res.rollNumber}) result published. Grade: ${res.finalGrade}, GPA: ${res.gpa} ($outcomeLocalized)."
                        ),
                        targetRoles = buildList {
                            add("STUDENT")
                            if (res.guardianMobile.isNotBlank()) add("GUARDIAN")
                            add("SCHOOL_ADMIN")
                        },
                        targetStudentId = res.studentId,
                        guardianMobile = res.guardianMobile,
                        className = res.className,
                        academicYear = res.academicYear
                    )
                    batch.set(notifRef, notif.toCreateMap(uid))
                    sentNotifs++
                }
            }

            batch.commit().await()
            Result.success(sentNotifs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "student_exam_results")
            Result.failure(e)
        }
    }

    override suspend fun correctPublishedMark(
        exam: ExaminationRecord,
        schedule: ExamSubjectSchedule,
        existingMark: StudentExamMarkRecord,
        newWritten: Double,
        newMcq: Double,
        newPractical: Double,
        newOther: Double,
        reason: String,
        policy: GradingPolicyRecord,
        allExamMarks: List<StudentExamMarkRecord>,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> {
        if (reason.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "প্রকাশিত নম্বর সংশোধনের জন্য কারণ উল্লেখ করা বাধ্যতামূলক।",
                        "Reason is mandatory to correct published marks."
                    )
                )
            )
        }
        val validation = ExamResultCalculator.validateMarkInput(
            written = newWritten,
            mcq = newMcq,
            practical = newPractical,
            other = newOther,
            schedule = schedule
        )
        if (validation != null) {
            return Result.failure(IllegalArgumentException(validation))
        }
        return try {
            val uid = requireActorUid(actorUid)
            val evaluated = ExamResultCalculator.evaluateSubjectMark(
                written = newWritten,
                mcq = newMcq,
                practical = newPractical,
                other = newOther,
                schedule = schedule,
                policy = policy
            )

            val markId = existingMark.id.ifBlank {
                ExamIdFactory.studentMarkId(exam.id, existingMark.studentId, schedule.subjectCode)
            }
            val updatedMark = existingMark.copy(
                id = markId,
                writtenMarks = newWritten,
                mcqMarks = newMcq,
                practicalMarks = newPractical,
                otherMarks = newOther,
                totalMarks = evaluated.totalMarks,
                maxMarks = evaluated.maxMarks,
                percentage = evaluated.percentage,
                letterGrade = evaluated.letterGrade,
                gradePoint = evaluated.gradePoint,
                isPassed = evaluated.isPassed,
                submissionStatus = existingMark.submissionStatus,
                correctionReason = reason.trim()
            )

            val batch = db.batch()
            batch.update(marksCol.document(markId), updatedMark.toWriteMap(uid, isCreate = false))

            val log = ExamAuditLog(
                examId = exam.id,
                examName = exam.examName,
                studentId = existingMark.studentId,
                studentName = existingMark.studentName,
                className = existingMark.className,
                subjectCode = existingMark.subjectCode,
                previousMarks = existingMark.totalMarks,
                newMarks = evaluated.totalMarks,
                previousStatus = existingMark.submissionStatus,
                newStatus = existingMark.submissionStatus,
                reason = reason.trim(),
                changedByUid = uid,
                changedByName = actorName,
                changedByRole = actorRole
            )
            batch.set(auditCol.document(), log.toCreateMap())

            // Recompute exam results & merit ranks atomically
            val updatedMarksPool = allExamMarks
                .filter { it.examId == exam.id }
                .map { if (it.studentId == updatedMark.studentId && it.subjectCode == updatedMark.subjectCode) updatedMark else it }
            val targetApproval = if (exam.resultsPublished || exam.resolvedStatus == ExamLifecycleStatus.PUBLISHED) {
                ResultApprovalStatus.PUBLISHED
            } else {
                ResultApprovalStatus.APPROVED
            }
            val recomputed = ExamResultCalculator.assignMeritRanks(
                updatedMarksPool.groupBy { it.studentId }.values.mapNotNull { stuMarks ->
                    ExamResultCalculator.computeStudentResult(
                        exam = exam,
                        studentMarks = stuMarks,
                        policy = policy,
                        approvalStatus = targetApproval,
                        correctionReason = if (stuMarks.first().studentId == existingMark.studentId) reason.trim() else ""
                    )
                }
            )

            for (res in recomputed) {
                val resRef = resultsCol.document(res.id)
                val exists = runCatching { resRef.get().await().exists() }.getOrDefault(false)
                if (exists) {
                    batch.update(resRef, res.toWriteMap(uid, isCreate = false, stampPublished = targetApproval == ResultApprovalStatus.PUBLISHED))
                } else {
                    batch.set(resRef, res.toWriteMap(uid, isCreate = true, stampPublished = targetApproval == ResultApprovalStatus.PUBLISHED))
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "student_exam_marks")
            Result.failure(e)
        }
    }
}
