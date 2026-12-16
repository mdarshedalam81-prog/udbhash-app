package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AcademicYearRecord
import com.example.model.AttendanceAuditLog
import com.example.model.AttendanceEntityType
import com.example.model.AttendanceIdFactory
import com.example.model.AttendanceNotificationRecord
import com.example.model.AttendanceNotificationType
import com.example.model.ClassRecord
import com.example.model.InstitutionalStaffAttendanceRecord
import com.example.model.PersonnelAttendanceStatus
import com.example.model.RoutineSlotRecord
import com.example.model.RoutineStatus
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StaffRecord
import com.example.model.StudentAttendanceRecord
import com.example.model.StudentAttendanceSession
import com.example.model.StudentAttendanceStatus
import com.example.model.StudentRecord
import com.example.model.TeacherDailyAttendanceRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.isCurrentLocaleBengali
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

interface AttendanceRepository {
    fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>>
    fun getClassesFlow(): Flow<List<ClassRecord>>
    fun getSectionsFlow(): Flow<List<SectionRecord>>
    fun getStudentsFlow(): Flow<List<StudentRecord>>
    fun getStudentsForGuardianFlow(guardianMobile: String): Flow<List<StudentRecord>> = getStudentsFlow()
    fun getTeachersFlow(): Flow<List<TeacherRecord>>
    fun getStaffMembersFlow(): Flow<List<StaffRecord>>
    fun getRoutineSlotsFlow(includeDrafts: Boolean): Flow<List<RoutineSlotRecord>>

    fun observeStudentAttendance(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>
    ): Flow<List<StudentAttendanceRecord>>

    fun observeStudentAttendanceSessions(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ): Flow<List<StudentAttendanceSession>>

    fun observeTeacherAttendance(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<TeacherDailyAttendanceRecord>>

    fun observeStaffAttendance(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<InstitutionalStaffAttendanceRecord>>

    fun observeAuditLogs(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ): Flow<List<AttendanceAuditLog>>

    fun observeAttendanceNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<AttendanceNotificationRecord>>

    suspend fun saveBulkStudentAttendance(
        session: StudentAttendanceSession,
        records: List<StudentAttendanceRecord>,
        finalize: Boolean,
        actorUid: String,
        actorName: String,
        actorRole: String,
        bulkCorrectionReason: String = ""
    ): Result<Int>

    suspend fun correctStudentAttendance(
        record: StudentAttendanceRecord,
        previousStatus: StudentAttendanceStatus,
        newStatus: StudentAttendanceStatus,
        reason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit>

    suspend fun saveTeacherAttendance(
        record: TeacherDailyAttendanceRecord,
        previousStatus: PersonnelAttendanceStatus?,
        correctionReason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit>

    suspend fun saveStaffAttendance(
        record: InstitutionalStaffAttendanceRecord,
        previousStatus: PersonnelAttendanceStatus?,
        correctionReason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit>
}

class FirebaseAttendanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : AttendanceRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val studentAttCol = db.collection("student_attendance")
    private val sessionsCol = db.collection("student_attendance_sessions")
    private val teacherAttCol = db.collection("teacher_attendance")
    private val staffAttCol = db.collection("staff_attendance_records")
    private val auditLogsCol = db.collection("attendance_audit_logs")
    private val notificationsCol = db.collection("attendance_notifications")

    private fun requireActorUid(fallbackUid: String): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: fallbackUid.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                com.example.ui.theme.trStatic(
                    "উপস্থিতি সংরক্ষণের জন্য লগইন প্রয়োজন।",
                    "Authentication required to record attendance."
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
            .map { snap -> snap.toObjects(AcademicYearRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "academic_years")
                emit(emptyList())
            }

    override fun getClassesFlow(): Flow<List<ClassRecord>> =
        db.collection("classes").snapshots()
            .map { snap -> snap.toObjects(ClassRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "classes")
                emit(emptyList())
            }

    override fun getSectionsFlow(): Flow<List<SectionRecord>> =
        db.collection("sections").snapshots()
            .map { snap -> snap.toObjects(SectionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "sections")
                emit(emptyList())
            }

    override fun getStudentsFlow(): Flow<List<StudentRecord>> =
        db.collection("students").snapshots()
            .map { snap -> snap.toObjects(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "students")
                emit(emptyList())
            }

    override fun getStudentsForGuardianFlow(guardianMobile: String): Flow<List<StudentRecord>> {
        val cleanMobile = guardianMobile.trim()
        if (cleanMobile.length < 6) return flowOf(emptyList())
        return db.collection("students")
            .whereEqualTo("guardianMobile", cleanMobile)
            .snapshots()
            .map { snap -> snap.toObjects(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "students")
                emit(emptyList())
            }
    }

    override fun getTeachersFlow(): Flow<List<TeacherRecord>> =
        db.collection("teachers").snapshots()
            .map { snap -> snap.toObjects(TeacherRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "teachers")
                emit(emptyList())
            }

    override fun getStaffMembersFlow(): Flow<List<StaffRecord>> =
        db.collection("staff_members").snapshots()
            .map { snap -> snap.toObjects(StaffRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "staff_members")
                emit(emptyList())
            }

    override fun getRoutineSlotsFlow(includeDrafts: Boolean): Flow<List<RoutineSlotRecord>> {
        val query = if (includeDrafts) {
            db.collection("class_routines")
        } else {
            db.collection("class_routines").whereEqualTo("status", RoutineStatus.PUBLISHED.name)
        }
        return query.snapshots()
            .map { snap -> snap.toObjects(RoutineSlotRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { err ->
                unwrapFailure(err, "class_routines")
                emit(emptyList())
            }
    }

    override fun observeStudentAttendance(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>
    ): Flow<List<StudentAttendanceRecord>> {
        val query = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> studentAttCol
            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> {
                val safeClasses = assignedTeacherClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
                if (safeClasses.isEmpty()) return flowOf(emptyList())
                studentAttCol.whereIn("className", safeClasses)
            }
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                if (mobile.isEmpty()) return flowOf(emptyList())
                studentAttCol.whereEqualTo("guardianMobile", mobile)
            }
            UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> return flowOf(emptyList())
        }

        return query.snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(StudentAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                }.sortedWith(compareByDescending<StudentAttendanceRecord> { it.date }.thenBy { it.rollNumber })
            }
            .catch { err ->
                unwrapFailure(err, "student_attendance")
                emit(emptyList())
            }
    }

    override fun observeStudentAttendanceSessions(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ): Flow<List<StudentAttendanceSession>> {
        val query = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> sessionsCol
            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> {
                val safeClasses = assignedTeacherClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
                if (safeClasses.isEmpty()) return flowOf(emptyList())
                sessionsCol.whereIn("className", safeClasses)
            }
            else -> return flowOf(emptyList())
        }
        return query.snapshots()
            .map { snapshot ->
                snapshot.toObjects(StudentAttendanceSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.date }
            }
            .catch { err ->
                unwrapFailure(err, "student_attendance_sessions")
                emit(emptyList())
            }
    }

    override fun observeTeacherAttendance(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<TeacherDailyAttendanceRecord>> {
        val flow = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> {
                teacherAttCol.snapshots(MetadataChanges.INCLUDE).map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(TeacherDailyAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                    }
                }
            }
            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> {
                val uidFlow = if (profile.userId.isNotBlank()) {
                    teacherAttCol.whereEqualTo("teacherUserId", profile.userId)
                        .snapshots(MetadataChanges.INCLUDE)
                        .map { snap ->
                            snap.documents.mapNotNull { doc ->
                                doc.toObject(TeacherDailyAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                    ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                            }
                        }
                        .catch { emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }
                val tid = profile.studentOrStaffId?.trim().orEmpty()
                val tidFlow = if (tid.isNotBlank()) {
                    teacherAttCol.whereEqualTo("teacherId", tid)
                        .snapshots(MetadataChanges.INCLUDE)
                        .map { snap ->
                            snap.documents.mapNotNull { doc ->
                                doc.toObject(TeacherDailyAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                    ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                            }
                        }
                        .catch { emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }
                combine(uidFlow, tidFlow) { byUid, byId ->
                    (byUid + byId).distinctBy { it.id.ifBlank { "${it.teacherId}_${it.date}" } }
                }
            }
            else -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedByDescending { it.date } }
            .catch { err ->
                unwrapFailure(err, "teacher_attendance")
                emit(emptyList())
            }
    }

    override fun observeStaffAttendance(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<InstitutionalStaffAttendanceRecord>> {
        val flow = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> {
                staffAttCol.snapshots(MetadataChanges.INCLUDE).map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(InstitutionalStaffAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                    }
                }
            }
            UserRole.STAFF -> {
                val uidFlow = if (profile.userId.isNotBlank()) {
                    staffAttCol.whereEqualTo("staffUserId", profile.userId)
                        .snapshots(MetadataChanges.INCLUDE)
                        .map { snap ->
                            snap.documents.mapNotNull { doc ->
                                doc.toObject(InstitutionalStaffAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                    ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                            }
                        }
                        .catch { emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }
                val sid = profile.studentOrStaffId?.trim().orEmpty()
                val sidFlow = if (sid.isNotBlank()) {
                    staffAttCol.whereEqualTo("staffId", sid)
                        .snapshots(MetadataChanges.INCLUDE)
                        .map { snap ->
                            snap.documents.mapNotNull { doc ->
                                doc.toObject(InstitutionalStaffAttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                    ?.copy(id = doc.id, isPendingLocalSync = doc.metadata.hasPendingWrites())
                            }
                        }
                        .catch { emit(emptyList()) }
                } else {
                    flowOf(emptyList())
                }
                combine(uidFlow, sidFlow) { byUid, byId ->
                    (byUid + byId).distinctBy { it.id.ifBlank { "${it.staffId}_${it.date}" } }
                }
            }
            else -> return flowOf(emptyList())
        }

        return flow
            .map { list -> list.sortedByDescending { it.date } }
            .catch { err ->
                unwrapFailure(err, "staff_attendance_records")
                emit(emptyList())
            }
    }

    override fun observeAuditLogs(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ): Flow<List<AttendanceAuditLog>> {
        val query = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> auditLogsCol
            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> {
                val safeClasses = assignedTeacherClasses.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(10)
                if (safeClasses.isEmpty()) return flowOf(emptyList())
                auditLogsCol
                    .whereEqualTo("entityType", AttendanceEntityType.STUDENT.name)
                    .whereIn("className", safeClasses)
            }
            else -> return flowOf(emptyList())
        }

        return query.snapshots()
            .map { snap ->
                snap.toObjects(AttendanceAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                unwrapFailure(err, "attendance_audit_logs")
                emit(emptyList())
            }
    }

    override fun observeAttendanceNotifications(
        role: UserRole,
        profile: SchoolUserProfile
    ): Flow<List<AttendanceNotificationRecord>> {
        val query = when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER -> notificationsCol
            UserRole.GUARDIAN -> {
                val mobile = profile.mobileNumber.trim()
                if (mobile.isEmpty()) return flowOf(emptyList())
                notificationsCol
                    .whereArrayContains("targetRoles", "GUARDIAN")
                    .whereEqualTo("guardianMobile", mobile)
            }
            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER, UserRole.STAFF -> {
                val uid = profile.userId.trim()
                if (uid.isEmpty()) return flowOf(emptyList())
                notificationsCol
                    .whereArrayContains("targetRoles", role.name)
                    .whereEqualTo("targetUserId", uid)
            }
            UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> return flowOf(emptyList())
        }

        return query.snapshots()
            .map { snap ->
                snap.toObjects(AttendanceNotificationRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { err ->
                unwrapFailure(err, "attendance_notifications")
                emit(emptyList())
            }
    }

    override suspend fun saveBulkStudentAttendance(
        session: StudentAttendanceSession,
        records: List<StudentAttendanceRecord>,
        finalize: Boolean,
        actorUid: String,
        actorName: String,
        actorRole: String,
        bulkCorrectionReason: String
    ): Result<Int> {
        if (records.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("কোনো শিক্ষার্থী তালিকা পাওয়া যায়নি।", "No student list found.")
                )
            )
        }
        return try {
            val resolvedUid = requireActorUid(actorUid)
            val sessionId = AttendanceIdFactory.studentSessionId(
                schoolCode = session.schoolCode,
                academicYear = session.academicYear,
                className = session.className,
                sectionName = session.sectionName,
                date = session.date
            )
            val sessionRef = sessionsCol.document(sessionId)
            val existingSessionSnap = runCatching { sessionRef.get().await() }.getOrNull()
            val sessionExists = existingSessionSnap?.exists() == true

            val batch = db.batch()
            val finalizedSession = session.copy(
                id = sessionId,
                isFinalized = finalize || (existingSessionSnap?.getBoolean("isFinalized") == true),
                totalStudents = records.size,
                presentCount = records.count { it.resolvedStatus == StudentAttendanceStatus.PRESENT },
                absentCount = records.count { it.resolvedStatus == StudentAttendanceStatus.ABSENT },
                lateCount = records.count { it.resolvedStatus == StudentAttendanceStatus.LATE },
                excusedCount = records.count { it.resolvedStatus == StudentAttendanceStatus.EXCUSED }
            )

            if (sessionExists) {
                batch.update(sessionRef, finalizedSession.toWriteMap(resolvedUid, actorName, isCreate = false))
            } else {
                batch.set(sessionRef, finalizedSession.toWriteMap(resolvedUid, actorName, isCreate = true))
            }

            var notificationsSentCount = 0

            for (record in records) {
                val docId = AttendanceIdFactory.studentAttendanceId(
                    schoolCode = record.schoolCode,
                    academicYear = record.academicYear,
                    studentId = record.studentId,
                    date = record.date
                )
                val docRef = studentAttCol.document(docId)
                val existingSnap = runCatching { docRef.get().await() }.getOrNull()
                val docExists = existingSnap?.exists() == true
                val prevStatusRaw = existingSnap?.getString("status")

                val preparedRecord = record.copy(
                    id = docId,
                    isFinalized = finalizedSession.isFinalized,
                    correctionReason = if (docExists && prevStatusRaw != null && prevStatusRaw != record.resolvedStatus.name) {
                        bulkCorrectionReason.ifBlank { trStatic("হাজিরা সংশোধন", "Attendance correction") }
                    } else {
                        record.correctionReason
                    }
                )

                if (docExists) {
                    batch.update(docRef, preparedRecord.toWriteMap(resolvedUid, actorName, actorRole, isCreate = false))
                    if (prevStatusRaw != null && prevStatusRaw != preparedRecord.resolvedStatus.name) {
                        val auditRef = auditLogsCol.document()
                        val log = AttendanceAuditLog(
                            entityType = AttendanceEntityType.STUDENT.name,
                            recordId = docId,
                            targetPersonId = preparedRecord.studentId,
                            targetPersonName = preparedRecord.studentName,
                            date = preparedRecord.date,
                            academicYear = preparedRecord.academicYear,
                            className = preparedRecord.className,
                            sectionName = preparedRecord.sectionName,
                            previousStatus = prevStatusRaw,
                            newStatus = preparedRecord.resolvedStatus.name,
                            reason = bulkCorrectionReason.ifBlank { trStatic("বাল্ক হাজিরা সংশোধন", "Bulk attendance correction") },
                            changedByUid = resolvedUid,
                            changedByName = actorName,
                            changedByRole = actorRole
                        )
                        batch.set(auditRef, log.toCreateMap())
                    }
                } else {
                    batch.set(docRef, preparedRecord.toWriteMap(resolvedUid, actorName, actorRole, isCreate = true))
                }

                // Only notify guardians AFTER attendance session is finalized!
                if (finalizedSession.isFinalized &&
                    preparedRecord.resolvedStatus == StudentAttendanceStatus.ABSENT &&
                    preparedRecord.guardianMobile.isNotBlank()
                ) {
                    val notifId = AttendanceIdFactory.guardianAbsenceNotificationId(
                        studentId = preparedRecord.studentId,
                        date = preparedRecord.date
                    )
                    val notifRef = notificationsCol.document(notifId)
                    val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
                    if (!notifExists) {
                        val clsDisp = localizeClassStatic(preparedRecord.className)
                        val secDisp = localizeSectionStatic(preparedRecord.sectionName)
                        val notif = AttendanceNotificationRecord(
                            id = notifId,
                            dedupeKey = notifId,
                            title = trStatic("শিক্ষার্থী অনুপস্থিতি বিজ্ঞপ্তি", "Student Absence Notification"),
                            message = trStatic(
                                "${preparedRecord.studentName} ($clsDisp - $secDisp, রোল ${preparedRecord.rollNumber}) তারিখ ${preparedRecord.date}-এ শ্রেণিতে অনুপস্থিত রয়েছে।",
                                "${preparedRecord.studentName} ($clsDisp - $secDisp, Roll ${preparedRecord.rollNumber}) was marked absent on ${preparedRecord.date}."
                            ),
                            notificationType = AttendanceNotificationType.GUARDIAN_ABSENCE.name,
                            targetRoles = listOf("GUARDIAN", "HEAD_TEACHER", "ADMIN"),
                            targetStudentId = preparedRecord.studentId,
                            targetPersonId = preparedRecord.studentId,
                            guardianMobile = preparedRecord.guardianMobile,
                            className = preparedRecord.className,
                            sectionName = preparedRecord.sectionName,
                            date = preparedRecord.date
                        )
                        batch.set(notifRef, notif.toCreateMap(resolvedUid))
                        notificationsSentCount++
                    }
                }
            }

            batch.commit().await()
            Result.success(notificationsSentCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "student_attendance")
            Result.failure(e)
        }
    }

    override suspend fun correctStudentAttendance(
        record: StudentAttendanceRecord,
        previousStatus: StudentAttendanceStatus,
        newStatus: StudentAttendanceStatus,
        reason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> {
        if (reason.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("উপস্থিতি সংশোধনের কারণ উল্লেখ করা বাধ্যতামূলক।", "Correction reason is required.")
                )
            )
        }
        return try {
            val resolvedUid = requireActorUid(actorUid)
            val docId = record.id.ifBlank {
                AttendanceIdFactory.studentAttendanceId(
                    schoolCode = record.schoolCode,
                    academicYear = record.academicYear,
                    studentId = record.studentId,
                    date = record.date
                )
            }
            val docRef = studentAttCol.document(docId)
            val exists = runCatching { docRef.get().await().exists() }.getOrDefault(false)
            val updated = record.copy(
                id = docId,
                status = newStatus.name,
                correctionReason = reason.trim()
            )
            val batch = db.batch()
            if (exists) {
                batch.update(docRef, updated.toWriteMap(resolvedUid, actorName, actorRole, isCreate = false))
            } else {
                batch.set(docRef, updated.toWriteMap(resolvedUid, actorName, actorRole, isCreate = true))
            }

            val log = AttendanceAuditLog(
                entityType = AttendanceEntityType.STUDENT.name,
                recordId = docId,
                targetPersonId = record.studentId,
                targetPersonName = record.studentName,
                date = record.date,
                academicYear = record.academicYear,
                className = record.className,
                sectionName = record.sectionName,
                previousStatus = previousStatus.name,
                newStatus = newStatus.name,
                reason = reason.trim(),
                changedByUid = resolvedUid,
                changedByName = actorName,
                changedByRole = actorRole
            )
            batch.set(auditLogsCol.document(), log.toCreateMap())

            if (updated.isFinalized &&
                newStatus == StudentAttendanceStatus.ABSENT &&
                updated.guardianMobile.isNotBlank()
            ) {
                val notifId = AttendanceIdFactory.guardianAbsenceNotificationId(
                    studentId = updated.studentId,
                    date = updated.date
                )
                val notifRef = notificationsCol.document(notifId)
                val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
                if (!notifExists) {
                    val clsDisp = localizeClassStatic(updated.className)
                    val secDisp = localizeSectionStatic(updated.sectionName)
                    val notif = AttendanceNotificationRecord(
                        id = notifId,
                        dedupeKey = notifId,
                        title = trStatic("শিক্ষার্থী অনুপস্থিতি বিজ্ঞপ্তি", "Student Absence Notification"),
                        message = trStatic(
                            "${updated.studentName} ($clsDisp - $secDisp) তারিখ ${updated.date}-এ অনুপস্থিত হিসেবে হালনাগাদ হয়েছে।",
                            "${updated.studentName} ($clsDisp - $secDisp) attendance was updated to Absent for ${updated.date}."
                        ),
                        notificationType = AttendanceNotificationType.GUARDIAN_ABSENCE.name,
                        targetRoles = listOf("GUARDIAN", "HEAD_TEACHER", "ADMIN"),
                        targetStudentId = updated.studentId,
                        targetPersonId = updated.studentId,
                        guardianMobile = updated.guardianMobile,
                        className = updated.className,
                        sectionName = updated.sectionName,
                        date = updated.date
                    )
                    batch.set(notifRef, notif.toCreateMap(resolvedUid))
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "student_attendance")
            Result.failure(e)
        }
    }

    override suspend fun saveTeacherAttendance(
        record: TeacherDailyAttendanceRecord,
        previousStatus: PersonnelAttendanceStatus?,
        correctionReason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> {
        return try {
            val resolvedUid = requireActorUid(actorUid)
            val docId = record.id.ifBlank {
                AttendanceIdFactory.teacherAttendanceId(
                    schoolCode = record.schoolCode,
                    academicYear = record.academicYear,
                    teacherId = record.teacherId,
                    date = record.date
                )
            }
            val docRef = teacherAttCol.document(docId)
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            val exists = existingSnap?.exists() == true
            val actualPrev = previousStatus?.name ?: existingSnap?.getString("status")

            if (exists && actualPrev != null && actualPrev != record.resolvedStatus.name && correctionReason.isBlank()) {
                return Result.failure(
                    IllegalArgumentException(
                        trStatic("শিক্ষক উপস্থিতি সংশোধনের কারণ উল্লেখ করুন।", "Please enter a reason for modifying teacher attendance.")
                    )
                )
            }

            val updated = record.copy(id = docId, correctionReason = correctionReason.trim())
            val batch = db.batch()
            if (exists) {
                batch.update(docRef, updated.toWriteMap(resolvedUid, actorName, isCreate = false))
            } else {
                batch.set(docRef, updated.toWriteMap(resolvedUid, actorName, isCreate = true))
            }

            if (exists && actualPrev != null && actualPrev != updated.resolvedStatus.name) {
                val log = AttendanceAuditLog(
                    entityType = AttendanceEntityType.TEACHER.name,
                    recordId = docId,
                    targetPersonId = updated.teacherId,
                    targetPersonName = updated.teacherName,
                    date = updated.date,
                    academicYear = updated.academicYear,
                    previousStatus = actualPrev,
                    newStatus = updated.resolvedStatus.name,
                    reason = correctionReason.trim(),
                    changedByUid = resolvedUid,
                    changedByName = actorName,
                    changedByRole = actorRole
                )
                batch.set(auditLogsCol.document(), log.toCreateMap())
            }

            val notifId = AttendanceIdFactory.personnelUpdateNotificationId(
                entityType = AttendanceEntityType.TEACHER,
                personId = updated.teacherId,
                date = updated.date,
                status = updated.resolvedStatus.name
            )
            val notifRef = notificationsCol.document(notifId)
            val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
            if (!notifExists) {
                val notif = AttendanceNotificationRecord(
                    id = notifId,
                    dedupeKey = notifId,
                    title = trStatic("শিক্ষক উপস্থিতি হালনাগাদ", "Teacher Attendance Updated"),
                    message = trStatic(
                        "${updated.teacherName}: তারিখ ${updated.date} (${updated.attendanceTime}) — অবস্থা: ${updated.resolvedStatus.titleBn}।",
                        "${updated.teacherName}: Date ${updated.date} (${updated.attendanceTime}) — Status: ${updated.resolvedStatus.titleEn}."
                    ),
                    notificationType = AttendanceNotificationType.TEACHER_UPDATE.name,
                    targetRoles = listOf("CLASS_TEACHER", "SUBJECT_TEACHER", "HEAD_TEACHER", "ADMIN"),
                    targetPersonId = updated.teacherId,
                    targetUserId = updated.teacherUserId,
                    date = updated.date
                )
                batch.set(notifRef, notif.toCreateMap(resolvedUid))
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "teacher_attendance")
            Result.failure(e)
        }
    }

    override suspend fun saveStaffAttendance(
        record: InstitutionalStaffAttendanceRecord,
        previousStatus: PersonnelAttendanceStatus?,
        correctionReason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ): Result<Unit> {
        return try {
            val resolvedUid = requireActorUid(actorUid)
            val docId = record.id.ifBlank {
                AttendanceIdFactory.staffAttendanceId(
                    schoolCode = record.schoolCode,
                    academicYear = record.academicYear,
                    staffId = record.staffId,
                    date = record.date
                )
            }
            val docRef = staffAttCol.document(docId)
            val existingSnap = runCatching { docRef.get().await() }.getOrNull()
            val exists = existingSnap?.exists() == true
            val actualPrev = previousStatus?.name ?: existingSnap?.getString("status")

            if (exists && actualPrev != null && actualPrev != record.resolvedStatus.name && correctionReason.isBlank()) {
                return Result.failure(
                    IllegalArgumentException(
                        trStatic("স্টাফ উপস্থিতি সংশোধনের কারণ উল্লেখ করুন।", "Please enter a reason for modifying staff attendance.")
                    )
                )
            }

            val updated = record.copy(id = docId, correctionReason = correctionReason.trim())
            val batch = db.batch()
            if (exists) {
                batch.update(docRef, updated.toWriteMap(resolvedUid, actorName, isCreate = false))
            } else {
                batch.set(docRef, updated.toWriteMap(resolvedUid, actorName, isCreate = true))
            }

            if (exists && actualPrev != null && actualPrev != updated.resolvedStatus.name) {
                val log = AttendanceAuditLog(
                    entityType = AttendanceEntityType.STAFF.name,
                    recordId = docId,
                    targetPersonId = updated.staffId,
                    targetPersonName = updated.staffName,
                    date = updated.date,
                    academicYear = updated.academicYear,
                    previousStatus = actualPrev,
                    newStatus = updated.resolvedStatus.name,
                    reason = correctionReason.trim(),
                    changedByUid = resolvedUid,
                    changedByName = actorName,
                    changedByRole = actorRole
                )
                batch.set(auditLogsCol.document(), log.toCreateMap())
            }

            val notifId = AttendanceIdFactory.personnelUpdateNotificationId(
                entityType = AttendanceEntityType.STAFF,
                personId = updated.staffId,
                date = updated.date,
                status = updated.resolvedStatus.name
            )
            val notifRef = notificationsCol.document(notifId)
            val notifExists = runCatching { notifRef.get().await().exists() }.getOrDefault(false)
            if (!notifExists) {
                val catLabel = if (isCurrentLocaleBengali()) updated.resolvedCategory.titleBn else updated.resolvedCategory.titleEn
                val notif = AttendanceNotificationRecord(
                    id = notifId,
                    dedupeKey = notifId,
                    title = trStatic("স্টাফ উপস্থিতি হালনাগাদ", "Staff Attendance Updated"),
                    message = trStatic(
                        "${updated.staffName} ($catLabel): তারিখ ${updated.date} (${updated.attendanceTime}) — অবস্থা: ${updated.resolvedStatus.titleBn}।",
                        "${updated.staffName} ($catLabel): Date ${updated.date} (${updated.attendanceTime}) — Status: ${updated.resolvedStatus.titleEn}."
                    ),
                    notificationType = AttendanceNotificationType.STAFF_UPDATE.name,
                    targetRoles = listOf("STAFF", "HEAD_TEACHER", "ADMIN"),
                    targetPersonId = updated.staffId,
                    targetUserId = updated.staffUserId,
                    date = updated.date
                )
                batch.set(notifRef, notif.toCreateMap(resolvedUid))
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "staff_attendance_records")
            Result.failure(e)
        }
    }
}
