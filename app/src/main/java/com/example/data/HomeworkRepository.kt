package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.DigitalLearningMaterialRecord
import com.example.model.HomeworkAssignmentRecord
import com.example.model.HomeworkAssignmentStatus
import com.example.model.HomeworkAttachmentValidator
import com.example.model.HomeworkIdFactory
import com.example.model.HomeworkNotificationRecord
import com.example.model.HomeworkNotificationType
import com.example.model.HomeworkSubmissionRecord
import com.example.model.HomeworkSubmissionStatus
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.SubmissionHistoryEntry
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeSectionStatic
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface HomeworkRepository {
    fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>>
    fun getClassesFlow(): Flow<List<ClassRecord>>
    fun getSectionsFlow(): Flow<List<SectionRecord>>
    fun getSubjectsFlow(): Flow<List<SubjectRecord>>
    fun getStudentsFlow(): Flow<List<StudentRecord>>
    fun getTeachersFlow(): Flow<List<TeacherRecord>>

    fun observeHomeworkAssignments(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String = ""
    ): Flow<List<HomeworkAssignmentRecord>>

    fun observeHomeworkSubmissions(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String = ""
    ): Flow<List<HomeworkSubmissionRecord>>

    fun observeLearningMaterials(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String = ""
    ): Flow<List<DigitalLearningMaterialRecord>>

    fun observeHomeworkNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<HomeworkNotificationRecord>>

    suspend fun saveHomeworkAssignment(
        assignment: HomeworkAssignmentRecord,
        actorUid: String
    ): Result<String>

    suspend fun cancelHomeworkAssignment(
        homeworkId: String,
        reason: String,
        actorUid: String
    ): Result<Unit>

    suspend fun saveOrSubmitStudentHomework(
        submission: HomeworkSubmissionRecord,
        submitNow: Boolean,
        assignmentAllowResubmission: Boolean,
        actorUid: String
    ): Result<HomeworkSubmissionRecord>

    suspend fun evaluateStudentSubmission(
        submission: HomeworkSubmissionRecord,
        newStatus: HomeworkSubmissionStatus,
        marksObtained: Double?,
        feedback: String,
        requestResubmission: Boolean,
        actorUid: String,
        evaluatorName: String
    ): Result<Unit>

    suspend fun sendDeadlineAndPendingReminders(
        assignment: HomeworkAssignmentRecord,
        enrolledStudents: List<StudentRecord>,
        existingSubmissions: List<HomeworkSubmissionRecord>,
        actorUid: String
    ): Result<Int>

    suspend fun saveLearningMaterial(
        material: DigitalLearningMaterialRecord,
        actorUid: String
    ): Result<String>

    suspend fun deleteLearningMaterial(
        materialId: String,
        actorUid: String
    ): Result<Unit>

    suspend fun incrementMaterialDownload(materialId: String): Result<Unit>
}

class FirebaseHomeworkRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : HomeworkRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val assignmentsCol = db.collection("homework_assignments")
    private val submissionsCol = db.collection("homework_submissions")
    private val materialsCol = db.collection("digital_learning_materials")
    private val notificationsCol = db.collection("homework_notifications")

    private fun requireActorUid(fallbackUid: String): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: fallbackUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                trStatic(
                    "হোমওয়ার্ক ও পাঠ উপকরণ ব্যবহারের জন্য অনুমোদিত লগইন প্রয়োজন।",
                    "Authorized sign-in is required to access homework and learning materials."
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

    private fun nowDisplayText(): String =
        SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())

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

    private fun <T> teacherScopedFlow(
        collection: com.google.firebase.firestore.CollectionReference,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherId: String,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<List<T>> where T : Any {
        val safeClasses = assignedClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
        val safeSubjects = assignedSubjects.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
        val tid = teacherId.trim()

        val classFlow = if (safeClasses.isNotEmpty()) {
            collection.whereIn("className", safeClasses).snapshots(MetadataChanges.INCLUDE).map { snap ->
                snap.documents.mapNotNull(mapper)
            }.catch { emit(emptyList()) }
        } else {
            flowOf(emptyList())
        }

        val subjectFlow = if (safeSubjects.isNotEmpty()) {
            collection.whereIn("subjectCode", safeSubjects).snapshots(MetadataChanges.INCLUDE).map { snap ->
                snap.documents.mapNotNull(mapper)
            }.catch { emit(emptyList()) }
        } else {
            flowOf(emptyList())
        }

        val fallbackTeacherFlow = if (safeClasses.isEmpty() && safeSubjects.isEmpty() && tid.isNotEmpty()) {
            collection.whereEqualTo("teacherId", tid).snapshots(MetadataChanges.INCLUDE).map { snap ->
                snap.documents.mapNotNull(mapper)
            }.catch { emit(emptyList()) }
        } else {
            flowOf(emptyList())
        }

        return combine(classFlow, subjectFlow, fallbackTeacherFlow) { a, b, c ->
            (a + b + c)
        }
    }

    override fun observeHomeworkAssignments(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String
    ): Flow<List<HomeworkAssignmentRecord>> {
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                assignmentsCol.snapshots().map { snap ->
                    snap.toObjects(HomeworkAssignmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            UserRole.TEACHER -> {
                val tid = teacherRecordId.ifBlank { profile.studentOrStaffId.orEmpty() }
                teacherScopedFlow(
                    collection = assignmentsCol,
                    assignedClasses = assignedClasses,
                    assignedSubjects = assignedSubjects,
                    teacherId = tid
                ) { doc ->
                    doc.toObject(HomeworkAssignmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id)
                }.map { it.distinctBy { rec -> rec.id } }
            }
            UserRole.STUDENT, UserRole.GUARDIAN -> {
                assignmentsCol.whereEqualTo("isVisibleToStudents", true).snapshots().map { snap ->
                    snap.toObjects(HomeworkAssignmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { err ->
                unwrapFailure(err, "homework_assignments")
                emit(emptyList())
            }
    }

    override fun observeHomeworkSubmissions(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String
    ): Flow<List<HomeworkSubmissionRecord>> {
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                submissionsCol.snapshots(MetadataChanges.INCLUDE).map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(HomeworkSubmissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                    }
                }
            }
            UserRole.TEACHER -> {
                val tid = teacherRecordId.ifBlank { profile.studentOrStaffId.orEmpty() }
                teacherScopedFlow(
                    collection = submissionsCol,
                    assignedClasses = assignedClasses,
                    assignedSubjects = assignedSubjects,
                    teacherId = tid
                ) { doc ->
                    doc.toObject(HomeworkSubmissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                }.map { it.distinctBy { rec -> rec.id } }
            }
            UserRole.STUDENT -> {
                val stuId = profile.studentOrStaffId?.trim().orEmpty()
                val uid = auth.currentUser?.uid ?: profile.userId
                val byStudentIdFlow = if (stuId.isNotEmpty()) {
                    submissionsCol.whereEqualTo("studentId", stuId).snapshots(MetadataChanges.INCLUDE).map { snap ->
                        snap.documents.mapNotNull { doc ->
                            doc.toObject(HomeworkSubmissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                        }
                    }.catch { emit(emptyList()) }
                } else flowOf(emptyList())

                val byUidFlow = if (uid.isNotBlank()) {
                    submissionsCol.whereEqualTo("studentUid", uid).snapshots(MetadataChanges.INCLUDE).map { snap ->
                        snap.documents.mapNotNull { doc ->
                            doc.toObject(HomeworkSubmissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                        }
                    }.catch { emit(emptyList()) }
                } else flowOf(emptyList())

                combine(byStudentIdFlow, byUidFlow) { a, b ->
                    (a + b).distinctBy { it.id }
                }
            }
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                if (mobile.isEmpty()) return flowOf(emptyList())
                submissionsCol.whereEqualTo("guardianMobile", mobile).snapshots(MetadataChanges.INCLUDE).map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(HomeworkSubmissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                    }
                }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedWith(compareBy<HomeworkSubmissionRecord> { it.rollNumber }.thenByDescending { it.updatedAt?.seconds ?: 0L }) }
            .catch { err ->
                unwrapFailure(err, "homework_submissions")
                emit(emptyList())
            }
    }

    override fun observeLearningMaterials(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedClasses: List<String>,
        assignedSubjects: List<String>,
        teacherRecordId: String
    ): Flow<List<DigitalLearningMaterialRecord>> {
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                materialsCol.snapshots().map { snap ->
                    snap.toObjects(DigitalLearningMaterialRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            UserRole.TEACHER -> {
                val tid = teacherRecordId.ifBlank { profile.studentOrStaffId.orEmpty() }
                teacherScopedFlow(
                    collection = materialsCol,
                    assignedClasses = assignedClasses,
                    assignedSubjects = assignedSubjects,
                    teacherId = tid
                ) { doc ->
                    doc.toObject(DigitalLearningMaterialRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id)
                }.map { it.distinctBy { rec -> rec.id } }
            }
            UserRole.STUDENT, UserRole.GUARDIAN -> {
                materialsCol.whereEqualTo("isPublished", true).snapshots().map { snap ->
                    snap.toObjects(DigitalLearningMaterialRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedWith(compareBy<DigitalLearningMaterialRecord> { it.chapterName }.thenByDescending { it.createdAt?.seconds ?: 0L }) }
            .catch { err ->
                unwrapFailure(err, "digital_learning_materials")
                emit(emptyList())
            }
    }

    override fun observeHomeworkNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<HomeworkNotificationRecord>> {
        val uid = auth.currentUser?.uid ?: profile.userId
        val flow = when (role) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> {
                notificationsCol.snapshots()
                    .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            }
            UserRole.TEACHER -> {
                val subFlow = if (uid.isNotBlank()) {
                    notificationsCol
                        .whereArrayContains("targetRoles", "TEACHER")
                        .whereEqualTo("targetTeacherUid", uid)
                        .snapshots()
                        .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                        .catch { emit(emptyList()) }
                } else flowOf(emptyList())

                val hwFlow = notificationsCol
                    .whereArrayContains("targetRoles", "TEACHER")
                    .whereEqualTo("notificationType", HomeworkNotificationType.NEW_HOMEWORK.name)
                    .snapshots()
                    .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }

                combine(subFlow, hwFlow) { a, b -> (a + b).distinctBy { it.id.ifBlank { it.dedupeKey } } }
            }
            UserRole.STUDENT -> {
                val stuId = profile.studentOrStaffId?.trim().orEmpty()
                val personalFlow = if (stuId.isNotEmpty()) {
                    notificationsCol
                        .whereArrayContains("targetRoles", "STUDENT")
                        .whereEqualTo("targetStudentId", stuId)
                        .snapshots()
                        .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                        .catch { emit(emptyList()) }
                } else flowOf(emptyList())

                val newHwFlow = notificationsCol
                    .whereArrayContains("targetRoles", "STUDENT")
                    .whereEqualTo("notificationType", HomeworkNotificationType.NEW_HOMEWORK.name)
                    .snapshots()
                    .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }

                combine(personalFlow, newHwFlow) { a, b -> (a + b).distinctBy { it.id.ifBlank { it.dedupeKey } } }
            }
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                val personalFlow = if (mobile.isNotEmpty()) {
                    notificationsCol
                        .whereArrayContains("targetRoles", "GUARDIAN")
                        .whereEqualTo("guardianMobile", mobile)
                        .snapshots()
                        .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                        .catch { emit(emptyList()) }
                } else flowOf(emptyList())

                val newHwFlow = notificationsCol
                    .whereArrayContains("targetRoles", "GUARDIAN")
                    .whereEqualTo("notificationType", HomeworkNotificationType.NEW_HOMEWORK.name)
                    .snapshots()
                    .map { it.toObjects(HomeworkNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { emit(emptyList()) }

                combine(personalFlow, newHwFlow) { a, b -> (a + b).distinctBy { it.id.ifBlank { it.dedupeKey } } }
            }
            UserRole.STAFF -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { err ->
                unwrapFailure(err, "homework_notifications")
                emit(emptyList())
            }
    }

    override suspend fun saveHomeworkAssignment(
        assignment: HomeworkAssignmentRecord,
        actorUid: String
    ): Result<String> {
        if (assignment.className.isBlank() || assignment.sectionName.isBlank() || assignment.subjectCode.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("শ্রেণি, শাখা এবং বিষয় নির্বাচন করুন।", "Please select class, section, and subject.")))
        }
        if (assignment.chapterName.isBlank() || assignment.title.isBlank() || assignment.instructions.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("অধ্যায়, শিরোনাম এবং নির্দেশনা পূরণ করুন।", "Please enter chapter, title, and instructions.")))
        }
        if (assignment.dueDate.isBlank() || assignment.maxMarks < 1.0) {
            return Result.failure(IllegalArgumentException(trStatic("জমাদানের শেষ তারিখ এবং সঠিক মোট নম্বর দিন।", "Please provide a valid due date and total marks.")))
        }

        return try {
            val uid = requireActorUid(actorUid)
            val isNew = assignment.id.isBlank()
            val docId = assignment.id.ifBlank {
                HomeworkIdFactory.assignmentId(
                    schoolCode = assignment.schoolCode,
                    academicYear = assignment.academicYear,
                    className = assignment.className,
                    sectionName = assignment.sectionName,
                    subjectCode = assignment.subjectCode,
                    title = assignment.title,
                    dueDate = assignment.dueDate
                )
            }
            val docRef = assignmentsCol.document(docId)
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            if (isNew && existingSnap?.exists() == true) {
                return Result.failure(
                    IllegalStateException(
                        trStatic(
                            "এই শ্রেণি, বিষয় ও তারিখে একই শিরোনামের হোমওয়ার্ক ইতিমধ্যে বিদ্যমান।",
                            "A homework assignment with this title already exists for this class, subject, and due date."
                        )
                    )
                )
            }

            val batch = db.batch()
            if (existingSnap?.exists() == true) {
                batch.update(docRef, assignment.toWriteMap(uid, isCreate = false))
            } else {
                batch.set(docRef, assignment.toWriteMap(uid, isCreate = true))
            }

            if (assignment.resolvedStatus == HomeworkAssignmentStatus.PUBLISHED) {
                val notifId = HomeworkIdFactory.notificationId(
                    type = HomeworkNotificationType.NEW_HOMEWORK,
                    homeworkId = docId,
                    recipientKey = "${assignment.className}_${assignment.sectionName}"
                )
                val notifRef = notificationsCol.document(notifId)
                val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
                if (!notifExists) {
                    val targetRoles = buildList {
                        add("STUDENT")
                        if (assignment.notifyGuardians) add("GUARDIAN")
                    }
                    val subjDisplay = assignment.localizedSubjectName()
                    val clsDisplay = localizeClassStatic(assignment.className)
                    val secDisplay = localizeSectionStatic(assignment.sectionName)
                    val notif = HomeworkNotificationRecord(
                        id = notifId,
                        dedupeKey = notifId,
                        homeworkId = docId,
                        homeworkTitle = assignment.title.trim(),
                        notificationType = HomeworkNotificationType.NEW_HOMEWORK.name,
                        title = trStatic(
                            "নতুন বাড়ির কাজ ($subjDisplay): ${assignment.title.trim()}",
                            "New Homework ($subjDisplay): ${assignment.title.trim()}"
                        ),
                        message = trStatic(
                            "$clsDisplay ($secDisplay) • অধ্যায়: ${assignment.chapterName} • জমা দেওয়ার শেষ সময়: ${assignment.dueDate} (${assignment.dueTime})।",
                            "$clsDisplay ($secDisplay) • Chapter: ${assignment.chapterName} • Due: ${assignment.dueDate} (${assignment.dueTime})."
                        ),
                        targetRoles = targetRoles,
                        className = assignment.className,
                        subjectCode = assignment.subjectCode,
                        dueDate = assignment.dueDate
                    )
                    batch.set(notifRef, notif.toCreateMap(uid))
                }
            }

            batch.commit().await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "homework_assignments")
            Result.failure(e)
        }
    }

    override suspend fun cancelHomeworkAssignment(
        homeworkId: String,
        reason: String,
        actorUid: String
    ): Result<Unit> {
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("বাতিল করার কারণ উল্লেখ করুন।", "Please provide a reason for cancellation.")))
        }
        return try {
            val uid = requireActorUid(actorUid)
            assignmentsCol.document(homeworkId).update(
                mapOf(
                    "status" to HomeworkAssignmentStatus.CANCELLED.name,
                    "isVisibleToStudents" to false,
                    "cancelReason" to reason.trim(),
                    "modifiedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "homework_assignments")
            Result.failure(e)
        }
    }

    override suspend fun saveOrSubmitStudentHomework(
        submission: HomeworkSubmissionRecord,
        submitNow: Boolean,
        assignmentAllowResubmission: Boolean,
        actorUid: String
    ): Result<HomeworkSubmissionRecord> {
        if (submission.homeworkId.isBlank() || submission.studentId.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("হোমওয়ার্ক বা শিক্ষার্থীর আইডি পাওয়া যায়নি।", "Homework or student ID was not found.")))
        }
        if (submitNow && submission.answerText.isBlank() && submission.attachments.isEmpty()) {
            return Result.failure(IllegalArgumentException(trStatic("জমা দেওয়ার জন্য লিখিত উত্তর অথবা ছবি বা PDF ফাইল যুক্ত করুন।", "Please enter a written answer or attach an image/PDF file to submit.")))
        }

        return try {
            val uid = requireActorUid(actorUid)
            val docId = submission.id.ifBlank {
                HomeworkIdFactory.submissionId(submission.homeworkId, submission.studentId)
            }
            val docRef = submissionsCol.document(docId)
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            val exists = existingSnap?.exists() == true

            if (exists && !submission.canStudentEditOrResubmit(assignmentAllowResubmission)) {
                return Result.failure(
                    IllegalStateException(
                        trStatic(
                            "এই কাজটি মূল্যায়িত ও চূড়ান্ত হয়েছে; পুনরায় জমা দেওয়ার অনুমতি নেই।",
                            "This submission has been evaluated and finalized; resubmission is not allowed."
                        )
                    )
                )
            }

            val nextAttempt = if (submitNow) {
                (submission.attemptNumber.coerceAtLeast(0)) + 1
            } else {
                submission.attemptNumber.coerceAtLeast(1)
            }
            val nowText = nowDisplayText()
            val eventType = if (submitNow) {
                if (nextAttempt > 1) "RESUBMITTED" else "SUBMITTED"
            } else {
                "DRAFT_SAVED"
            }
            val historyEntry = SubmissionHistoryEntry(
                attemptNumber = nextAttempt,
                eventType = eventType,
                note = if (submitNow) {
                    trStatic(
                        "শিক্ষার্থী উত্তরপত্র জমা দিয়েছেন (প্রচেষ্টা #$nextAttempt)",
                        "Student submitted work (Attempt #$nextAttempt)"
                    )
                } else {
                    trStatic("খসড়া সংরক্ষণ করা হয়েছে", "Draft saved")
                },
                timestampText = nowText,
                actorName = submission.studentName
            )
            val nextStatus = if (submitNow) HomeworkSubmissionStatus.SUBMITTED else HomeworkSubmissionStatus.DRAFT

            val prepared = submission.copy(
                id = docId,
                studentUid = submission.studentUid.ifBlank { uid },
                submissionStatus = nextStatus.name,
                attemptNumber = nextAttempt,
                submittedAtText = if (submitNow) nowText else submission.submittedAtText,
                resubmissionRequested = if (submitNow) false else submission.resubmissionRequested,
                allowStudentResubmit = assignmentAllowResubmission,
                submissionHistory = (submission.submissionHistory + historyEntry).takeLast(30)
            )

            val batch = db.batch()
            if (exists) {
                batch.update(
                    docRef,
                    prepared.toStudentWriteMap(
                        actorUid = uid,
                        isCreate = false,
                        preserveExistingEvaluation = true
                    )
                )
            } else {
                batch.set(
                    docRef,
                    prepared.toStudentWriteMap(
                        actorUid = uid,
                        isCreate = true,
                        preserveExistingEvaluation = false
                    )
                )
            }

            if (submitNow && submission.teacherUid.isNotBlank()) {
                val notifId = HomeworkIdFactory.notificationId(
                    type = HomeworkNotificationType.NEW_SUBMISSION,
                    homeworkId = submission.homeworkId,
                    recipientKey = submission.studentId,
                    attemptNumber = nextAttempt
                )
                val notifRef = notificationsCol.document(notifId)
                val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
                if (!notifExists) {
                    val clsDisplay = localizeClassStatic(submission.className)
                    val notif = HomeworkNotificationRecord(
                        id = notifId,
                        dedupeKey = notifId,
                        homeworkId = submission.homeworkId,
                        homeworkTitle = submission.homeworkTitle,
                        notificationType = HomeworkNotificationType.NEW_SUBMISSION.name,
                        title = trStatic(
                            "নতুন উত্তরপত্র জমা: ${submission.studentName}",
                            "New Submission: ${submission.studentName}"
                        ),
                        message = trStatic(
                            "${submission.studentName} ($clsDisplay - রোল ${submission.rollNumber}) '${submission.homeworkTitle}' জমা দিয়েছেন (প্রচেষ্টা #$nextAttempt)।",
                            "${submission.studentName} ($clsDisplay - Roll ${submission.rollNumber}) submitted '${submission.homeworkTitle}' (Attempt #$nextAttempt)."
                        ),
                        targetRoles = listOf("TEACHER", "SCHOOL_ADMIN"),
                        targetStudentId = submission.studentId,
                        targetTeacherUid = submission.teacherUid,
                        className = submission.className,
                        subjectCode = submission.subjectCode
                    )
                    batch.set(notifRef, notif.toCreateMap(uid))
                }
            }

            batch.commit().await()
            Result.success(prepared)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "homework_submissions")
            Result.failure(e)
        }
    }

    override suspend fun evaluateStudentSubmission(
        submission: HomeworkSubmissionRecord,
        newStatus: HomeworkSubmissionStatus,
        marksObtained: Double?,
        feedback: String,
        requestResubmission: Boolean,
        actorUid: String,
        evaluatorName: String
    ): Result<Unit> {
        if (marksObtained != null && (marksObtained < 0.0 || marksObtained > submission.maxMarks)) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic(
                        "প্রাপ্ত নম্বর অবশ্যই ০ থেকে ${submission.maxMarks}-এর মধ্যে হতে হবে।",
                        "Marks obtained must be between 0 and ${submission.maxMarks}."
                    )
                )
            )
        }
        val effectiveStatus = when {
            requestResubmission -> HomeworkSubmissionStatus.NEEDS_IMPROVEMENT
            newStatus == HomeworkSubmissionStatus.DRAFT || newStatus == HomeworkSubmissionStatus.SUBMITTED ->
                HomeworkSubmissionStatus.REVIEWED
            else -> newStatus
        }

        return try {
            val uid = requireActorUid(actorUid)
            val docId = submission.id.ifBlank {
                HomeworkIdFactory.submissionId(submission.homeworkId, submission.studentId)
            }
            val nowText = nowDisplayText()
            val evalHistory = SubmissionHistoryEntry(
                attemptNumber = submission.attemptNumber.coerceAtLeast(1),
                eventType = effectiveStatus.name,
                note = feedback.trim().ifBlank { effectiveStatus.localizedTitle() },
                timestampText = nowText,
                actorName = evaluatorName,
                marksSnapshot = marksObtained
            )

            val updated = submission.copy(
                id = docId,
                submissionStatus = effectiveStatus.name,
                marksObtained = marksObtained,
                teacherFeedback = feedback.trim(),
                resubmissionRequested = requestResubmission,
                allowStudentResubmit = if (effectiveStatus == HomeworkSubmissionStatus.COMPLETED && !requestResubmission) false else true,
                evaluatedByUid = uid,
                evaluatedByName = evaluatorName.trim(),
                evaluatedAtText = nowText,
                submissionHistory = (submission.submissionHistory + evalHistory).takeLast(30)
            )

            val docRef = submissionsCol.document(docId)
            val exists = runCatching { docRef.get().await().exists() }.getOrDefault(false)
            val batch = db.batch()
            if (exists) {
                batch.update(docRef, updated.toTeacherEvaluationMap(uid, isCreate = false))
            } else {
                batch.set(docRef, updated.toTeacherEvaluationMap(uid, isCreate = true))
            }

            val notifAttempt = submission.submissionHistory.size + 1
            val notifId = HomeworkIdFactory.notificationId(
                type = HomeworkNotificationType.SUBMISSION_EVALUATED,
                homeworkId = submission.homeworkId,
                recipientKey = submission.studentId,
                attemptNumber = notifAttempt
            )
            val notifRef = notificationsCol.document(notifId)
            val marksPart = marksObtained?.let {
                trStatic(" • নম্বর: $it/${submission.maxMarks}", " • Marks: $it/${submission.maxMarks}")
            }.orEmpty()
            val resubPart = if (requestResubmission) {
                trStatic(" (পুনরায় জমা দেওয়ার অনুরোধ করা হয়েছে)", " (resubmission requested)")
            } else ""
            val notif = HomeworkNotificationRecord(
                id = notifId,
                dedupeKey = notifId,
                homeworkId = submission.homeworkId,
                homeworkTitle = submission.homeworkTitle,
                notificationType = HomeworkNotificationType.SUBMISSION_EVALUATED.name,
                title = trStatic(
                    "হোমওয়ার্ক মূল্যায়ন: ${effectiveStatus.titleBn}",
                    "Homework Evaluated: ${effectiveStatus.titleEn}"
                ),
                message = trStatic(
                    "${submission.studentName}-এর '${submission.homeworkTitle}' মূল্যায়িত হয়েছে$marksPart$resubPart।",
                    "${submission.studentName}'s '${submission.homeworkTitle}' has been evaluated$marksPart$resubPart."
                ),
                targetRoles = buildList {
                    add("STUDENT")
                    if (submission.guardianMobile.isNotBlank()) add("GUARDIAN")
                },
                targetStudentId = submission.studentId,
                guardianMobile = submission.guardianMobile,
                className = submission.className,
                subjectCode = submission.subjectCode
            )
            batch.set(notifRef, notif.toCreateMap(uid))

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "homework_submissions")
            Result.failure(e)
        }
    }

    override suspend fun sendDeadlineAndPendingReminders(
        assignment: HomeworkAssignmentRecord,
        enrolledStudents: List<StudentRecord>,
        existingSubmissions: List<HomeworkSubmissionRecord>,
        actorUid: String
    ): Result<Int> {
        return try {
            val uid = requireActorUid(actorUid)
            val submittedStudentIds = existingSubmissions
                .filter { it.homeworkId == assignment.id && it.resolvedStatus != HomeworkSubmissionStatus.DRAFT }
                .map { it.studentId }
                .toSet()

            val pendingStudents = enrolledStudents.filter {
                it.className == assignment.className &&
                    it.section == assignment.sectionName &&
                    it.studentId !in submittedStudentIds
            }

            val batch = db.batch()
            var createdCount = 0

            val reminderId = HomeworkIdFactory.notificationId(
                type = HomeworkNotificationType.DEADLINE_REMINDER,
                homeworkId = assignment.id,
                recipientKey = "${assignment.className}_${assignment.dueDate}"
            )
            val reminderRef = notificationsCol.document(reminderId)
            val clsDisplay = localizeClassStatic(assignment.className)
            val subjDisplay = assignment.localizedSubjectName()
            if (!runCatching { reminderRef.get().await().exists() }.getOrDefault(false)) {
                val reminder = HomeworkNotificationRecord(
                    id = reminderId,
                    dedupeKey = reminderId,
                    homeworkId = assignment.id,
                    homeworkTitle = assignment.title,
                    notificationType = HomeworkNotificationType.DEADLINE_REMINDER.name,
                    title = trStatic("সময়সীমা স্মারক: ${assignment.title}", "Deadline Reminder: ${assignment.title}"),
                    message = trStatic(
                        "$subjDisplay ($clsDisplay) বাড়ির কাজটি ${assignment.dueDate} (${assignment.dueTime}) এর মধ্যে জমা দিন।",
                        "Please submit the $subjDisplay ($clsDisplay) homework by ${assignment.dueDate} (${assignment.dueTime})."
                    ),
                    targetRoles = listOf("STUDENT", "GUARDIAN"),
                    className = assignment.className,
                    subjectCode = assignment.subjectCode,
                    dueDate = assignment.dueDate
                )
                batch.set(reminderRef, reminder.toCreateMap(uid))
                createdCount++
            }

            if (assignment.notifyGuardians) {
                for (stu in pendingStudents.take(40)) {
                    if (stu.guardianMobile.isBlank()) continue
                    val alertId = HomeworkIdFactory.notificationId(
                        type = HomeworkNotificationType.GUARDIAN_PENDING_ALERT,
                        homeworkId = assignment.id,
                        recipientKey = stu.studentId
                    )
                    val alertRef = notificationsCol.document(alertId)
                    if (!runCatching { alertRef.get().await().exists() }.getOrDefault(false)) {
                        val stuClassDisplay = localizeClassStatic(stu.className)
                        val alert = HomeworkNotificationRecord(
                            id = alertId,
                            dedupeKey = alertId,
                            homeworkId = assignment.id,
                            homeworkTitle = assignment.title,
                            notificationType = HomeworkNotificationType.GUARDIAN_PENDING_ALERT.name,
                            title = trStatic(
                                "বকেয়া বাড়ির কাজ সতর্কতা: ${stu.fullName}",
                                "Pending Homework Alert: ${stu.fullName}"
                            ),
                            message = trStatic(
                                "${stu.fullName} ($stuClassDisplay, রোল ${stu.rollNumber}) এখনো '${assignment.title}' জমা দেয়নি। শেষ তারিখ: ${assignment.dueDate}।",
                                "${stu.fullName} ($stuClassDisplay, Roll ${stu.rollNumber}) has not submitted '${assignment.title}' yet. Due date: ${assignment.dueDate}."
                            ),
                            targetRoles = listOf("GUARDIAN", "STUDENT"),
                            targetStudentId = stu.studentId,
                            guardianMobile = stu.guardianMobile,
                            className = assignment.className,
                            subjectCode = assignment.subjectCode,
                            dueDate = assignment.dueDate
                        )
                        batch.set(alertRef, alert.toCreateMap(uid))
                        createdCount++
                    }
                }
            }

            if (createdCount > 0) {
                batch.commit().await()
            }
            Result.success(createdCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "homework_notifications")
            Result.failure(e)
        }
    }

    override suspend fun saveLearningMaterial(
        material: DigitalLearningMaterialRecord,
        actorUid: String
    ): Result<String> {
        if (material.className.isBlank() || material.subjectCode.isBlank() || material.chapterName.isBlank() || material.title.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("শ্রেণি, বিষয়, অধ্যায় এবং উপকরণের শিরোনাম দিন।", "Please enter class, subject, chapter, and material title.")))
        }
        HomeworkAttachmentValidator.validateHttpsResourceUrl(material.externalResourceUrl)?.let { err ->
            return Result.failure(IllegalArgumentException(err))
        }
        if (material.attachments.isEmpty() && material.externalResourceUrl.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("অন্তত একটি ফাইল আপলোড করুন অথবা https:// রিসোর্স লিংক যুক্ত করুন।", "Please upload at least one file or add an https:// resource link.")))
        }

        return try {
            val uid = requireActorUid(actorUid)
            val isNew = material.id.isBlank()
            val docId = material.id.ifBlank {
                HomeworkIdFactory.materialId(
                    schoolCode = material.schoolCode,
                    academicYear = material.academicYear,
                    className = material.className,
                    subjectCode = material.subjectCode,
                    chapterName = material.chapterName,
                    title = material.title
                )
            }
            val docRef = materialsCol.document(docId)
            val exists = runCatching { docRef.get().await().exists() }.getOrDefault(false)
            if (isNew && exists) {
                return Result.failure(IllegalStateException(trStatic("এই অধ্যায়ে একই শিরোনামের পাঠ উপকরণ ইতিমধ্যে যুক্ত আছে।", "A learning material with this title already exists in this chapter.")))
            }
            if (exists) {
                docRef.update(material.toWriteMap(uid, isCreate = false)).await()
            } else {
                docRef.set(material.toWriteMap(uid, isCreate = true)).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "digital_learning_materials")
            Result.failure(e)
        }
    }

    override suspend fun deleteLearningMaterial(
        materialId: String,
        actorUid: String
    ): Result<Unit> {
        return try {
            requireActorUid(actorUid)
            materialsCol.document(materialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "digital_learning_materials")
            Result.failure(e)
        }
    }

    override suspend fun incrementMaterialDownload(materialId: String): Result<Unit> {
        return try {
            materialsCol.document(materialId).update(
                mapOf(
                    "downloadCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
