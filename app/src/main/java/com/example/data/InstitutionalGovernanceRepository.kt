package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BehaviourProgressRecord
import com.example.model.PublicAchievementRecord
import com.example.model.PublicFeedbackRecord
import com.example.model.PublicSchoolInfoRecord
import com.example.model.SchoolSettingsRecord
import com.example.model.SchoolUserProfile
import com.example.model.SmcMeetingRecord
import com.example.model.SmcReportRecord
import com.example.model.SmcSuggestionRecord
import com.example.model.StaffLeaveRequest
import com.example.model.StudentLeaveRequestRecord
import com.example.model.SystemAuditLogRecord
import com.example.model.TeacherSubmittedReport
import com.example.model.UserRole
import com.example.security.AppPermission
import com.example.security.UdbhashPermissionEvaluator
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface InstitutionalGovernanceRepository {
    fun observeSchoolSettings(profile: SchoolUserProfile?): Flow<SchoolSettingsRecord?>
    suspend fun saveSchoolSettings(settings: SchoolSettingsRecord, actorProfile: SchoolUserProfile): Result<Unit>

    fun observeSystemAuditLogs(profile: SchoolUserProfile?): Flow<List<SystemAuditLogRecord>>

    fun observeBehaviourProgressRecords(profile: SchoolUserProfile?): Flow<List<BehaviourProgressRecord>>
    suspend fun addBehaviourProgressRecord(record: BehaviourProgressRecord, actorProfile: SchoolUserProfile): Result<Unit>

    fun observeTeacherReports(profile: SchoolUserProfile?, reportType: String? = null): Flow<List<TeacherSubmittedReport>>
    suspend fun submitTeacherReport(report: TeacherSubmittedReport, actorProfile: SchoolUserProfile): Result<Unit>
    suspend fun reviewTeacherReport(
        report: TeacherSubmittedReport,
        newStatus: String,
        remarks: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit>

    fun observeStudentLeaveRequests(profile: SchoolUserProfile?): Flow<List<StudentLeaveRequestRecord>>
    suspend fun submitStudentLeaveRequest(request: StudentLeaveRequestRecord, actorProfile: SchoolUserProfile): Result<Unit>
    suspend fun forwardStudentLeaveRequest(
        request: StudentLeaveRequestRecord,
        note: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit>
    suspend fun decideStudentLeaveRequest(
        request: StudentLeaveRequestRecord,
        approved: Boolean,
        remarks: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit>

    fun observeAllStaffLeaveRequests(profile: SchoolUserProfile?): Flow<List<StaffLeaveRequest>>
    suspend fun decideStaffLeaveRequest(
        request: StaffLeaveRequest,
        approved: Boolean,
        remarks: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit>

    fun observeSmcReports(profile: SchoolUserProfile?): Flow<List<SmcReportRecord>>
    suspend fun saveSmcReport(report: SmcReportRecord, actorProfile: SchoolUserProfile): Result<Unit>

    fun observeSmcMeetings(profile: SchoolUserProfile?): Flow<List<SmcMeetingRecord>>
    suspend fun saveSmcMeeting(meeting: SmcMeetingRecord, actorProfile: SchoolUserProfile): Result<Unit>

    fun observeSmcSuggestions(profile: SchoolUserProfile?): Flow<List<SmcSuggestionRecord>>
    suspend fun submitSmcSuggestion(suggestion: SmcSuggestionRecord, actorProfile: SchoolUserProfile): Result<Unit>
    suspend fun respondSmcSuggestion(
        suggestion: SmcSuggestionRecord,
        status: String,
        responseNote: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit>

    fun observePublicSchoolInfo(): Flow<PublicSchoolInfoRecord?>
    suspend fun savePublicSchoolInfo(info: PublicSchoolInfoRecord, actorProfile: SchoolUserProfile): Result<Unit>

    fun observePublicAchievements(): Flow<List<PublicAchievementRecord>>
    suspend fun addPublicAchievement(achievement: PublicAchievementRecord, actorProfile: SchoolUserProfile): Result<Unit>

    fun observePublicFeedback(profile: SchoolUserProfile?): Flow<List<PublicFeedbackRecord>>
    suspend fun submitPublicFeedback(feedback: PublicFeedbackRecord, actorProfile: SchoolUserProfile): Result<Unit>
}

class FirebaseInstitutionalGovernanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : InstitutionalGovernanceRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val settingsCol = db.collection("settings")
    private val auditLogsCol = db.collection("audit_logs")
    private val behaviourCol = db.collection("behaviour_progress_records")
    private val classReportsCol = db.collection("class_reports")
    private val subjectReportsCol = db.collection("subject_reports")
    private val studentLeaveCol = db.collection("student_leave_requests")
    private val smcReportsCol = db.collection("smc_reports")
    private val smcMeetingsCol = db.collection("smc_meetings")
    private val smcSuggestionsCol = db.collection("smc_suggestions")
    private val publicInfoCol = db.collection("public_school_info")
    private val publicAchievementsCol = db.collection("public_achievements")
    private val publicFeedbackCol = db.collection("public_feedback")

    private fun requireActorUid(fallbackUid: String): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: fallbackUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                trStatic("সেশনের মেয়াদ শেষ হয়েছে। অনুগ্রহ করে পুনরায় লগইন করুন।", "Authentication required.")
            )

    private fun handleCatch(error: Throwable, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
    }

    private suspend fun appendAuditLog(
        actionType: String,
        targetCollection: String,
        targetEntityId: String,
        summary: String,
        actorProfile: SchoolUserProfile
    ) {
        val uid = auth.currentUser?.uid ?: actorProfile.userId
        val log = SystemAuditLogRecord(
            actionType = actionType,
            targetCollection = targetCollection,
            targetEntityId = targetEntityId,
            summary = summary,
            actorUid = uid,
            actorName = actorProfile.fullName,
            actorRole = actorProfile.resolvedRole.name,
            schoolCode = actorProfile.schoolCode
        )
        runCatching {
            auditLogsCol.document().set(log.toCreateMap(uid)).await()
        }
    }

    override fun observeSchoolSettings(profile: SchoolUserProfile?): Flow<SchoolSettingsRecord?> {
        if (profile == null || !profile.isAccountActive) return flowOf(null)
        return settingsCol.document("school_main")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null else snap.toObject(
                    SchoolSettingsRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { err ->
                handleCatch(err, "settings/school_main")
                emit(null)
            }
    }

    override suspend fun saveSchoolSettings(
        settings: SchoolSettingsRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.canManageAppSettings(actorProfile)) {
            return Result.failure(
                SecurityException(
                    trStatic("শুধুমাত্র অ্যাডমিন বিদ্যালয় ও অ্যাপ্লিকেশন সেটিংস পরিবর্তন করতে পারেন।", "Only Admin can modify application settings.")
                )
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            settingsCol.document("school_main").set(settings.toUpsertMap(uid)).await()
            appendAuditLog(
                actionType = "SETTINGS_UPDATED",
                targetCollection = "settings",
                targetEntityId = "school_main",
                summary = "Updated school settings (${settings.activeSession})",
                actorProfile = actorProfile
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "settings/school_main")
            Result.failure(e)
        }
    }

    override fun observeSystemAuditLogs(profile: SchoolUserProfile?): Flow<List<SystemAuditLogRecord>> {
        if (!UdbhashPermissionEvaluator.canViewAuditLogs(profile)) return flowOf(emptyList())
        return auditLogsCol.limit(100)
            .snapshots()
            .map { snap ->
                snap.toObjects(SystemAuditLogRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "audit_logs")
                emit(emptyList())
            }
    }

    override fun observeBehaviourProgressRecords(profile: SchoolUserProfile?): Flow<List<BehaviourProgressRecord>> {
        if (profile == null || !profile.isAccountActive) return flowOf(emptyList())
        val role = profile.resolvedRole
        val query = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> behaviourCol.limit(100)
            UserRole.CLASS_TEACHER -> {
                val classes = profile.resolvedAssignedClasses.take(10)
                if (classes.isEmpty()) behaviourCol.whereEqualTo("recordedByUid", profile.userId)
                else behaviourCol.whereIn("className", classes)
            }
            UserRole.SUBJECT_TEACHER -> behaviourCol.whereEqualTo("recordedByUid", profile.userId)
            else -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(BehaviourProgressRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "behaviour_progress_records")
                emit(emptyList())
            }
    }

    override suspend fun addBehaviourProgressRecord(
        record: BehaviourProgressRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.hasPermission(actorProfile, AppPermission.RECORD_STUDENT_BEHAVIOUR_PROGRESS)) {
            return Result.failure(
                SecurityException(trStatic("আচরণ ও অগ্রগতি নথিভুক্ত করার অনুমতি নেই।", "Not authorized to record behaviour/progress."))
            )
        }
        if (record.studentName.isBlank() || record.notes.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("শিক্ষার্থীর নাম এবং মন্তব্য লিখুন।", "Student name and notes are required."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            val docRef = behaviourCol.document()
            docRef.set(record.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "behaviour_progress_records")
            Result.failure(e)
        }
    }

    override fun observeTeacherReports(
        profile: SchoolUserProfile?,
        reportType: String?
    ): Flow<List<TeacherSubmittedReport>> {
        if (profile == null || !profile.isAccountActive) return flowOf(emptyList())
        val role = profile.resolvedRole
        val targetCollection = when {
            reportType == "SUBJECT_REPORT" || role == UserRole.SUBJECT_TEACHER -> subjectReportsCol
            else -> classReportsCol
        }
        val query = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> targetCollection.limit(100)
            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER ->
                targetCollection.whereEqualTo("authorUid", profile.userId)
            else -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(TeacherSubmittedReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, targetCollection.path)
                emit(emptyList())
            }
    }

    override suspend fun submitTeacherReport(
        report: TeacherSubmittedReport,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        val isSubject = report.reportType.equals("SUBJECT_REPORT", ignoreCase = true)
        val permitted = if (isSubject) {
            UdbhashPermissionEvaluator.canSubmitSubjectReport(actorProfile) ||
                UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)
        } else {
            UdbhashPermissionEvaluator.canSubmitClassReport(actorProfile) ||
                UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)
        }
        if (!permitted) {
            return Result.failure(
                SecurityException(trStatic("প্রতিবেদন জমা দেওয়ার অনুমতি নেই।", "Not authorized to submit this report."))
            )
        }
        if (report.title.isBlank() || report.summary.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("প্রতিবেদনের শিরোনাম এবং সারসংক্ষেপ লিখুন।", "Title and summary are required."))
            )
        }
        val col = if (isSubject) subjectReportsCol else classReportsCol
        return try {
            val uid = requireActorUid(actorProfile.userId)
            val docRef = col.document()
            docRef.set(
                report.copy(
                    authorUid = uid,
                    authorName = actorProfile.fullName,
                    authorRole = actorProfile.resolvedRole.name,
                    schoolCode = actorProfile.schoolCode
                ).toCreateMap(uid)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, col.path)
            Result.failure(e)
        }
    }

    override suspend fun reviewTeacherReport(
        report: TeacherSubmittedReport,
        newStatus: String,
        remarks: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.canReviewReports(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র প্রধান শিক্ষক বা অ্যাডমিন প্রতিবেদন পর্যালোচনা করতে পারেন।", "Only Head Teacher or Admin can review reports."))
            )
        }
        val col = if (report.reportType.equals("SUBJECT_REPORT", ignoreCase = true)) subjectReportsCol else classReportsCol
        return try {
            val uid = requireActorUid(actorProfile.userId)
            col.document(report.id).update(
                mapOf(
                    "status" to newStatus.trim().uppercase(),
                    "headTeacherRemarks" to remarks.trim(),
                    "reviewedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, col.path)
            Result.failure(e)
        }
    }

    override fun observeStudentLeaveRequests(profile: SchoolUserProfile?): Flow<List<StudentLeaveRequestRecord>> {
        if (profile == null || !profile.isAccountActive) return flowOf(emptyList())
        val query = when (profile.resolvedRole) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> studentLeaveCol.limit(100)
            UserRole.CLASS_TEACHER -> {
                val classes = profile.resolvedAssignedClasses.take(10)
                if (classes.isEmpty()) return flowOf(emptyList())
                studentLeaveCol.whereIn("className", classes)
            }
            UserRole.GUARDIAN -> studentLeaveCol.whereEqualTo("guardianUid", profile.userId)
            else -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(StudentLeaveRequestRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "student_leave_requests")
                emit(emptyList())
            }
    }

    override suspend fun submitStudentLeaveRequest(
        request: StudentLeaveRequestRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.hasPermission(actorProfile, AppPermission.SUBMIT_CHILD_LEAVE)) {
            return Result.failure(
                SecurityException(trStatic("শিক্ষার্থীর ছুটির আবেদন জমা দেওয়ার অনুমতি নেই।", "Only approved Guardians can submit child leave requests."))
            )
        }
        if (request.studentName.isBlank() || request.startDate.isBlank() || request.reason.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("শিক্ষার্থীর নাম, তারিখ ও কারণ পূরণ করুন।", "Student name, dates, and reason are required."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            val docRef = studentLeaveCol.document()
            docRef.set(
                request.copy(
                    guardianUid = uid,
                    guardianName = actorProfile.fullName,
                    guardianMobile = actorProfile.mobileNumber,
                    schoolCode = actorProfile.schoolCode
                ).toCreateMap(uid)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "student_leave_requests")
            Result.failure(e)
        }
    }

    override suspend fun forwardStudentLeaveRequest(
        request: StudentLeaveRequestRecord,
        note: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.canForwardStudentLeaves(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("ছুটির আবেদন ফরওয়ার্ড করার অনুমতি নেই।", "Not authorized to forward student leave requests."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            studentLeaveCol.document(request.id).update(
                mapOf(
                    "status" to "FORWARDED",
                    "forwardedByUid" to uid,
                    "forwardedNote" to note.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "student_leave_requests/${request.id}")
            Result.failure(e)
        }
    }

    override suspend fun decideStudentLeaveRequest(
        request: StudentLeaveRequestRecord,
        approved: Boolean,
        remarks: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.canApproveLeave(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র প্রধান শিক্ষক বা অ্যাডমিন ছুটি অনুমোদন/প্রত্যাখ্যান করতে পারেন।", "Only Head Teacher or Admin can approve or reject leaves."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            val status = if (approved) "APPROVED" else "REJECTED"
            studentLeaveCol.document(request.id).update(
                mapOf(
                    "status" to status,
                    "decisionByUid" to uid,
                    "decisionRemarks" to remarks.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendAuditLog(
                actionType = "STUDENT_LEAVE_$status",
                targetCollection = "student_leave_requests",
                targetEntityId = request.id,
                summary = "${request.studentName} ($status)",
                actorProfile = actorProfile
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "student_leave_requests/${request.id}")
            Result.failure(e)
        }
    }

    override fun observeAllStaffLeaveRequests(profile: SchoolUserProfile?): Flow<List<StaffLeaveRequest>> {
        if (!UdbhashPermissionEvaluator.canApproveLeave(profile)) return flowOf(emptyList())
        return db.collectionGroup("leaveRequests")
            .snapshots()
            .map { snap ->
                snap.toObjects(StaffLeaveRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "leaveRequests")
                emit(emptyList())
            }
    }

    override suspend fun decideStaffLeaveRequest(
        request: StaffLeaveRequest,
        approved: Boolean,
        remarks: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.canApproveLeave(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র প্রধান শিক্ষক বা অ্যাডমিন স্টাফ ছুটি অনুমোদন করতে পারেন।", "Only Head Teacher or Admin can decide staff leave."))
            )
        }
        if (request.userId.isBlank() || request.id.isBlank()) {
            return Result.failure(IllegalArgumentException("Leave request userId and id are required"))
        }
        return try {
            requireActorUid(actorProfile.userId)
            val newStatus = if (approved) "APPROVED" else "REJECTED"
            db.collection("users")
                .document(request.userId)
                .collection("leaveRequests")
                .document(request.id)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "adminRemarks" to remarks.trim(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            appendAuditLog(
                actionType = "STAFF_LEAVE_$newStatus",
                targetCollection = "users/${request.userId}/leaveRequests",
                targetEntityId = request.id,
                summary = "Staff leave ${request.id} -> $newStatus",
                actorProfile = actorProfile
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${request.userId}/leaveRequests/${request.id}")
            Result.failure(e)
        }
    }

    override fun observeSmcReports(profile: SchoolUserProfile?): Flow<List<SmcReportRecord>> {
        if (!UdbhashPermissionEvaluator.hasPermission(profile, AppPermission.VIEW_SMC_REPORTS)) {
            return flowOf(emptyList())
        }
        return smcReportsCol.limit(80)
            .snapshots()
            .map { snap ->
                snap.toObjects(SmcReportRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "smc_reports")
                emit(emptyList())
            }
    }

    override suspend fun saveSmcReport(
        report: SmcReportRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র প্রধান শিক্ষক বা অ্যাডমিন এসএমসি প্রতিবেদন প্রকাশ করতে পারেন।", "Only Head Teacher or Admin can publish SMC reports."))
            )
        }
        if (report.title.isBlank() || report.summary.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("প্রতিবেদনের শিরোনাম এবং বিবরণ লিখুন।", "Title and summary are required."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            val docRef = if (report.id.isNotBlank()) smcReportsCol.document(report.id) else smcReportsCol.document()
            docRef.set(
                report.copy(
                    authorUid = uid,
                    authorName = actorProfile.fullName,
                    schoolCode = actorProfile.schoolCode
                ).toCreateMap(uid)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "smc_reports")
            Result.failure(e)
        }
    }

    override fun observeSmcMeetings(profile: SchoolUserProfile?): Flow<List<SmcMeetingRecord>> {
        if (!UdbhashPermissionEvaluator.hasPermission(profile, AppPermission.VIEW_SMC_MEETINGS)) {
            return flowOf(emptyList())
        }
        return smcMeetingsCol.limit(80)
            .snapshots()
            .map { snap ->
                snap.toObjects(SmcMeetingRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.meetingDate }
            }
            .catch { err ->
                handleCatch(err, "smc_meetings")
                emit(emptyList())
            }
    }

    override suspend fun saveSmcMeeting(
        meeting: SmcMeetingRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র প্রধান শিক্ষক বা অ্যাডমিন এসএমসি সভা যুক্ত করতে পারেন।", "Only Head Teacher or Admin can manage SMC meetings."))
            )
        }
        if (meeting.title.isBlank() || meeting.meetingDate.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("সভার শিরোনাম ও তারিখ দিন।", "Meeting title and date are required."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            val docRef = if (meeting.id.isNotBlank()) smcMeetingsCol.document(meeting.id) else smcMeetingsCol.document()
            docRef.set(meeting.copy(schoolCode = actorProfile.schoolCode).toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "smc_meetings")
            Result.failure(e)
        }
    }

    override fun observeSmcSuggestions(profile: SchoolUserProfile?): Flow<List<SmcSuggestionRecord>> {
        if (profile == null || !profile.isAccountActive) return flowOf(emptyList())
        val query = when (profile.resolvedRole) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> smcSuggestionsCol.limit(80)
            UserRole.SMC_MEMBER -> smcSuggestionsCol.whereEqualTo("authorUid", profile.userId)
            else -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(SmcSuggestionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "smc_suggestions")
                emit(emptyList())
            }
    }

    override suspend fun submitSmcSuggestion(
        suggestion: SmcSuggestionRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.hasPermission(actorProfile, AppPermission.SUBMIT_SMC_SUGGESTIONS)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র এসএমসি সদস্য পরামর্শ জমা দিতে পারেন।", "Only approved SMC Members can submit suggestions."))
            )
        }
        if (suggestion.title.isBlank() || suggestion.suggestionText.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("পরামর্শের বিষয় ও বিস্তারিত লিখুন।", "Suggestion title and details are required."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            smcSuggestionsCol.document().set(
                suggestion.copy(
                    authorUid = uid,
                    authorName = actorProfile.fullName,
                    schoolCode = actorProfile.schoolCode
                ).toCreateMap(uid)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "smc_suggestions")
            Result.failure(e)
        }
    }

    override suspend fun respondSmcSuggestion(
        suggestion: SmcSuggestionRecord,
        status: String,
        responseNote: String,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র প্রধান শিক্ষক বা অ্যাডমিন পরামর্শের উত্তর দিতে পারেন।", "Only Head Teacher or Admin can respond to SMC suggestions."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            smcSuggestionsCol.document(suggestion.id).update(
                mapOf(
                    "status" to status.trim().uppercase(),
                    "responseNote" to responseNote.trim(),
                    "respondedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "smc_suggestions/${suggestion.id}")
            Result.failure(e)
        }
    }

    override fun observePublicSchoolInfo(): Flow<PublicSchoolInfoRecord?> {
        if (auth.currentUser == null) return flowOf(null)
        return publicInfoCol.document("main")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null else snap.toObject(
                    PublicSchoolInfoRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { err ->
                handleCatch(err, "public_school_info/main")
                emit(null)
            }
    }

    override suspend fun savePublicSchoolInfo(
        info: PublicSchoolInfoRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র অ্যাডমিন বা প্রধান শিক্ষক উন্মুক্ত বিদ্যালয় তথ্য হালনাগাদ করতে পারেন।", "Only Admin or Head Teacher can update public school info."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            publicInfoCol.document("main").set(info.toUpsertMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "public_school_info/main")
            Result.failure(e)
        }
    }

    override fun observePublicAchievements(): Flow<List<PublicAchievementRecord>> {
        if (auth.currentUser == null) return flowOf(emptyList())
        return publicAchievementsCol.limit(60)
            .snapshots()
            .map { snap ->
                snap.toObjects(PublicAchievementRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.year }
            }
            .catch { err ->
                handleCatch(err, "public_achievements")
                emit(emptyList())
            }
    }

    override suspend fun addPublicAchievement(
        achievement: PublicAchievementRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (!UdbhashPermissionEvaluator.isAdminOrHeadTeacher(actorProfile)) {
            return Result.failure(
                SecurityException(trStatic("শুধুমাত্র অ্যাডমিন বা প্রধান শিক্ষক অর্জন প্রকাশ করতে পারেন।", "Only Admin or Head Teacher can publish achievements."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            publicAchievementsCol.document().set(achievement.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "public_achievements")
            Result.failure(e)
        }
    }

    override fun observePublicFeedback(profile: SchoolUserProfile?): Flow<List<PublicFeedbackRecord>> {
        if (profile == null) return flowOf(emptyList())
        val query = when (profile.resolvedRole) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> publicFeedbackCol.limit(80)
            else -> publicFeedbackCol.whereEqualTo("authorUid", profile.userId)
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(PublicFeedbackRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                handleCatch(err, "public_feedback")
                emit(emptyList())
            }
    }

    override suspend fun submitPublicFeedback(
        feedback: PublicFeedbackRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> {
        if (feedback.topic.isBlank() || feedback.message.isBlank()) {
            return Result.failure(
                IllegalArgumentException(trStatic("বিষয় ও মতামত লিখুন।", "Topic and message are required."))
            )
        }
        return try {
            val uid = requireActorUid(actorProfile.userId)
            publicFeedbackCol.document().set(
                feedback.copy(
                    authorUid = uid,
                    authorName = actorProfile.fullName
                ).toCreateMap(uid)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "public_feedback")
            Result.failure(e)
        }
    }
}
