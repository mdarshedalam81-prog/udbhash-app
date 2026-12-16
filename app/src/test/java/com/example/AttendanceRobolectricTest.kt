package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.AttendanceRepository
import com.example.model.AcademicYearRecord
import com.example.model.AttendanceAnalyticsCalculator
import com.example.model.AttendanceAuditLog
import com.example.model.AttendanceEntityType
import com.example.model.AttendanceIdFactory
import com.example.model.AttendanceNotificationRecord
import com.example.model.AttendanceNotificationType
import com.example.model.AttendanceReportPeriod
import com.example.model.ClassRecord
import com.example.model.InstitutionalStaffAttendanceRecord
import com.example.model.PersonnelAttendanceStatus
import com.example.model.RoutineSlotRecord
import com.example.model.SchoolUserProfile
import com.example.model.SectionRecord
import com.example.model.StaffCategory
import com.example.model.StaffRecord
import com.example.model.StudentAttendanceRecord
import com.example.model.StudentAttendanceSession
import com.example.model.StudentAttendanceStatus
import com.example.model.StudentRecord
import com.example.model.TeacherDailyAttendanceRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.attendance.AttendanceDashboardScreen
import com.example.ui.attendance.AttendanceModuleTab
import com.example.ui.attendance.AttendanceViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AttendanceRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeAttendanceRepository(
        initialYears: List<AcademicYearRecord> = listOf(AcademicYearRecord(id = "y1", yearName = "2026", isActive = true)),
        initialClasses: List<ClassRecord> = emptyList(),
        initialSections: List<SectionRecord> = emptyList(),
        initialStudents: List<StudentRecord> = emptyList(),
        initialTeachers: List<TeacherRecord> = emptyList(),
        initialStaff: List<StaffRecord> = emptyList(),
        initialRoutines: List<RoutineSlotRecord> = emptyList(),
        initialStudentAttendance: List<StudentAttendanceRecord> = emptyList(),
        initialSessions: List<StudentAttendanceSession> = emptyList(),
        initialTeacherAttendance: List<TeacherDailyAttendanceRecord> = emptyList(),
        initialStaffAttendance: List<InstitutionalStaffAttendanceRecord> = emptyList(),
        initialAuditLogs: List<AttendanceAuditLog> = emptyList(),
        initialNotifications: List<AttendanceNotificationRecord> = emptyList()
    ) : AttendanceRepository {

        val yearsFlow = MutableStateFlow(initialYears)
        val classesFlow = MutableStateFlow(initialClasses)
        val sectionsFlow = MutableStateFlow(initialSections)
        val studentsFlow = MutableStateFlow(initialStudents)
        val teachersFlow = MutableStateFlow(initialTeachers)
        val staffFlow = MutableStateFlow(initialStaff)
        val routinesFlow = MutableStateFlow(initialRoutines)

        val studentAttendanceFlow = MutableStateFlow(initialStudentAttendance)
        val sessionsFlow = MutableStateFlow(initialSessions)
        val teacherAttendanceFlow = MutableStateFlow(initialTeacherAttendance)
        val staffAttendanceFlow = MutableStateFlow(initialStaffAttendance)
        val auditLogsFlow = MutableStateFlow(initialAuditLogs)
        val notificationsFlow = MutableStateFlow(initialNotifications)

        override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = yearsFlow
        override fun getClassesFlow(): Flow<List<ClassRecord>> = classesFlow
        override fun getSectionsFlow(): Flow<List<SectionRecord>> = sectionsFlow
        override fun getStudentsFlow(): Flow<List<StudentRecord>> = studentsFlow
        override fun getTeachersFlow(): Flow<List<TeacherRecord>> = teachersFlow
        override fun getStaffMembersFlow(): Flow<List<StaffRecord>> = staffFlow
        override fun getRoutineSlotsFlow(includeDrafts: Boolean): Flow<List<RoutineSlotRecord>> = routinesFlow

        override fun observeStudentAttendance(
            role: UserRole,
            profile: SchoolUserProfile,
            assignedTeacherClasses: List<String>
        ): Flow<List<StudentAttendanceRecord>> = studentAttendanceFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { rec ->
                    assignedTeacherClasses.any { it.equals(rec.className, ignoreCase = true) }
                }
                UserRole.EDUCATION_ENTHUSIAST -> list.filter { it.studentId == profile.studentOrStaffId }
                UserRole.GUARDIAN -> list.filter { it.guardianMobile == profile.mobileNumber }
                UserRole.STAFF, UserRole.SMC_MEMBER -> emptyList()
            }
        }

        override fun observeStudentAttendanceSessions(
            role: UserRole,
            assignedTeacherClasses: List<String>
        ): Flow<List<StudentAttendanceSession>> = sessionsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { sess ->
                    assignedTeacherClasses.any { it.equals(sess.className, ignoreCase = true) }
                }
                UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.GUARDIAN, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
            }
        }

        override fun observeTeacherAttendance(
            role: UserRole,
            profile: SchoolUserProfile
        ): Flow<List<TeacherDailyAttendanceRecord>> = teacherAttendanceFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter {
                    it.teacherUserId == profile.userId ||
                        (!profile.studentOrStaffId.isNullOrBlank() && it.teacherId == profile.studentOrStaffId)
                }
                UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.GUARDIAN, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
            }
        }

        override fun observeStaffAttendance(
            role: UserRole,
            profile: SchoolUserProfile
        ): Flow<List<InstitutionalStaffAttendanceRecord>> = staffAttendanceFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.STAFF -> list.filter {
                    it.staffUserId == profile.userId ||
                        (!profile.studentOrStaffId.isNullOrBlank() && it.staffId == profile.studentOrStaffId)
                }
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER, UserRole.SMC_MEMBER, UserRole.GUARDIAN, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
            }
        }

        override fun observeAuditLogs(
            role: UserRole,
            assignedTeacherClasses: List<String>
        ): Flow<List<AttendanceAuditLog>> = auditLogsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter { log ->
                    log.entityType == AttendanceEntityType.STUDENT.name &&
                        assignedTeacherClasses.any { it.equals(log.className, ignoreCase = true) }
                }
                UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.GUARDIAN, UserRole.EDUCATION_ENTHUSIAST -> emptyList()
            }
        }

        override fun observeAttendanceNotifications(
            role: UserRole,
            profile: SchoolUserProfile
        ): Flow<List<AttendanceNotificationRecord>> = notificationsFlow.map { list ->
            when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> list
                UserRole.GUARDIAN -> list.filter {
                    "GUARDIAN" in it.targetRoles && it.guardianMobile == profile.mobileNumber
                }
                UserRole.EDUCATION_ENTHUSIAST -> list.filter {
                    ("STUDENT" in it.targetRoles || "EDUCATION_ENTHUSIAST" in it.targetRoles) &&
                        it.targetStudentId == profile.studentOrStaffId
                }
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> list.filter {
                    ("TEACHER" in it.targetRoles || "CLASS_TEACHER" in it.targetRoles || "SUBJECT_TEACHER" in it.targetRoles) &&
                        it.targetUserId == profile.userId
                }
                UserRole.STAFF -> list.filter {
                    "STAFF" in it.targetRoles && it.targetUserId == profile.userId
                }
                UserRole.SMC_MEMBER -> emptyList()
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
            val sessionId = AttendanceIdFactory.studentSessionId(
                session.schoolCode,
                session.academicYear,
                session.className,
                session.sectionName,
                session.date
            )
            val existingSess = sessionsFlow.value.firstOrNull { it.id == sessionId }
            val nextFinalized = finalize || (existingSess?.isFinalized == true)
            val newSess = session.copy(
                id = sessionId,
                isFinalized = nextFinalized,
                totalStudents = records.size,
                presentCount = records.count { it.resolvedStatus == StudentAttendanceStatus.PRESENT },
                absentCount = records.count { it.resolvedStatus == StudentAttendanceStatus.ABSENT },
                lateCount = records.count { it.resolvedStatus == StudentAttendanceStatus.LATE },
                excusedCount = records.count { it.resolvedStatus == StudentAttendanceStatus.EXCUSED },
                createdBy = existingSess?.createdBy ?: actorUid,
                modifiedBy = actorUid
            )
            sessionsFlow.value = (sessionsFlow.value.filterNot { it.id == sessionId }) + newSess

            var nextRecords = studentAttendanceFlow.value.toMutableList()
            val newLogs = mutableListOf<AttendanceAuditLog>()
            val newNotifs = mutableListOf<AttendanceNotificationRecord>()
            var sentCount = 0

            for (record in records) {
                val docId = AttendanceIdFactory.studentAttendanceId(
                    record.schoolCode,
                    record.academicYear,
                    record.studentId,
                    record.date
                )
                val existing = nextRecords.firstOrNull { it.id == docId }
                val updated = record.copy(
                    id = docId,
                    isFinalized = nextFinalized,
                    createdBy = existing?.createdBy ?: actorUid,
                    modifiedBy = actorUid
                )
                nextRecords.removeAll { it.id == docId }
                nextRecords.add(updated)

                if (existing != null && existing.resolvedStatus != updated.resolvedStatus) {
                    newLogs += AttendanceAuditLog(
                        id = "log_${auditLogsFlow.value.size + newLogs.size + 1}",
                        entityType = AttendanceEntityType.STUDENT.name,
                        recordId = docId,
                        targetPersonId = updated.studentId,
                        targetPersonName = updated.studentName,
                        date = updated.date,
                        academicYear = updated.academicYear,
                        className = updated.className,
                        sectionName = updated.sectionName,
                        previousStatus = existing.resolvedStatus.name,
                        newStatus = updated.resolvedStatus.name,
                        reason = bulkCorrectionReason.ifBlank { "বাল্ক হাজিরা সংশোধন" },
                        changedByUid = actorUid,
                        changedByName = actorName,
                        changedByRole = actorRole
                    )
                }

                if (nextFinalized && updated.resolvedStatus == StudentAttendanceStatus.ABSENT && updated.guardianMobile.isNotBlank()) {
                    val notifId = AttendanceIdFactory.guardianAbsenceNotificationId(updated.studentId, updated.date)
                    val alreadyExists = notificationsFlow.value.any { it.dedupeKey == notifId } ||
                        newNotifs.any { it.dedupeKey == notifId }
                    if (!alreadyExists) {
                        newNotifs += AttendanceNotificationRecord(
                            id = notifId,
                            dedupeKey = notifId,
                            title = "শিক্ষার্থী অনুপস্থিতি বিজ্ঞপ্তি",
                            message = "${updated.studentName} তারিখ ${updated.date}-এ অনুপস্থিত।",
                            notificationType = AttendanceNotificationType.GUARDIAN_ABSENCE.name,
                            targetRoles = listOf("GUARDIAN", "SCHOOL_ADMIN"),
                            targetStudentId = updated.studentId,
                            targetPersonId = updated.studentId,
                            guardianMobile = updated.guardianMobile,
                            className = updated.className,
                            sectionName = updated.sectionName,
                            date = updated.date,
                            createdBy = actorUid
                        )
                        sentCount++
                    }
                }
            }

            studentAttendanceFlow.value = nextRecords
            if (newLogs.isNotEmpty()) auditLogsFlow.value = newLogs + auditLogsFlow.value
            if (newNotifs.isNotEmpty()) notificationsFlow.value = newNotifs + notificationsFlow.value
            return Result.success(sentCount)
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
                return Result.failure(IllegalArgumentException("সংশোধনের কারণ উল্লেখ করা বাধ্যতামূলক।"))
            }
            val docId = record.id.ifBlank {
                AttendanceIdFactory.studentAttendanceId(record.schoolCode, record.academicYear, record.studentId, record.date)
            }
            val updated = record.copy(
                id = docId,
                status = newStatus.name,
                correctionReason = reason.trim(),
                modifiedBy = actorUid
            )
            studentAttendanceFlow.value = studentAttendanceFlow.value.filterNot { it.id == docId } + updated
            auditLogsFlow.value = listOf(
                AttendanceAuditLog(
                    id = "log_${auditLogsFlow.value.size + 1}",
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
                    changedByUid = actorUid,
                    changedByName = actorName,
                    changedByRole = actorRole
                )
            ) + auditLogsFlow.value
            return Result.success(Unit)
        }

        override suspend fun saveTeacherAttendance(
            record: TeacherDailyAttendanceRecord,
            previousStatus: PersonnelAttendanceStatus?,
            correctionReason: String,
            actorUid: String,
            actorName: String,
            actorRole: String
        ): Result<Unit> {
            val docId = record.id.ifBlank {
                AttendanceIdFactory.teacherAttendanceId(record.schoolCode, record.academicYear, record.teacherId, record.date)
            }
            val existing = teacherAttendanceFlow.value.firstOrNull { it.id == docId }
            val actualPrev = previousStatus?.name ?: existing?.status
            if (existing != null && actualPrev != null && actualPrev != record.resolvedStatus.name && correctionReason.isBlank()) {
                return Result.failure(IllegalArgumentException("শিক্ষক উপস্থিতি সংশোধনের কারণ উল্লেখ করুন।"))
            }
            val updated = record.copy(id = docId, correctionReason = correctionReason.trim(), modifiedBy = actorUid)
            teacherAttendanceFlow.value = teacherAttendanceFlow.value.filterNot { it.id == docId } + updated

            if (existing != null && actualPrev != null && actualPrev != updated.resolvedStatus.name) {
                auditLogsFlow.value = listOf(
                    AttendanceAuditLog(
                        id = "log_${auditLogsFlow.value.size + 1}",
                        entityType = AttendanceEntityType.TEACHER.name,
                        recordId = docId,
                        targetPersonId = updated.teacherId,
                        targetPersonName = updated.teacherName,
                        date = updated.date,
                        academicYear = updated.academicYear,
                        previousStatus = actualPrev,
                        newStatus = updated.resolvedStatus.name,
                        reason = correctionReason.trim(),
                        changedByUid = actorUid,
                        changedByName = actorName,
                        changedByRole = actorRole
                    )
                ) + auditLogsFlow.value
            }

            val notifId = AttendanceIdFactory.personnelUpdateNotificationId(
                AttendanceEntityType.TEACHER,
                updated.teacherId,
                updated.date,
                updated.resolvedStatus.name
            )
            if (notificationsFlow.value.none { it.dedupeKey == notifId }) {
                notificationsFlow.value = listOf(
                    AttendanceNotificationRecord(
                        id = notifId,
                        dedupeKey = notifId,
                        title = "শিক্ষক উপস্থিতি হালনাগাদ",
                        message = "${updated.teacherName}: ${updated.resolvedStatus.titleBn}",
                        notificationType = AttendanceNotificationType.TEACHER_UPDATE.name,
                        targetRoles = listOf("TEACHER", "SCHOOL_ADMIN"),
                        targetPersonId = updated.teacherId,
                        targetUserId = updated.teacherUserId,
                        date = updated.date,
                        createdBy = actorUid
                    )
                ) + notificationsFlow.value
            }
            return Result.success(Unit)
        }

        override suspend fun saveStaffAttendance(
            record: InstitutionalStaffAttendanceRecord,
            previousStatus: PersonnelAttendanceStatus?,
            correctionReason: String,
            actorUid: String,
            actorName: String,
            actorRole: String
        ): Result<Unit> {
            val docId = record.id.ifBlank {
                AttendanceIdFactory.staffAttendanceId(record.schoolCode, record.academicYear, record.staffId, record.date)
            }
            val existing = staffAttendanceFlow.value.firstOrNull { it.id == docId }
            val actualPrev = previousStatus?.name ?: existing?.status
            if (existing != null && actualPrev != null && actualPrev != record.resolvedStatus.name && correctionReason.isBlank()) {
                return Result.failure(IllegalArgumentException("স্টাফ উপস্থিতি সংশোধনের কারণ উল্লেখ করুন।"))
            }
            val updated = record.copy(id = docId, correctionReason = correctionReason.trim(), modifiedBy = actorUid)
            staffAttendanceFlow.value = staffAttendanceFlow.value.filterNot { it.id == docId } + updated

            if (existing != null && actualPrev != null && actualPrev != updated.resolvedStatus.name) {
                auditLogsFlow.value = listOf(
                    AttendanceAuditLog(
                        id = "log_${auditLogsFlow.value.size + 1}",
                        entityType = AttendanceEntityType.STAFF.name,
                        recordId = docId,
                        targetPersonId = updated.staffId,
                        targetPersonName = updated.staffName,
                        date = updated.date,
                        academicYear = updated.academicYear,
                        previousStatus = actualPrev,
                        newStatus = updated.resolvedStatus.name,
                        reason = correctionReason.trim(),
                        changedByUid = actorUid,
                        changedByName = actorName,
                        changedByRole = actorRole
                    )
                ) + auditLogsFlow.value
            }
            return Result.success(Unit)
        }
    }

    private fun sampleClasses() = listOf(
        ClassRecord(id = "c1", className = "শ্রেণি ১০", academicYear = "2026"),
        ClassRecord(id = "c2", className = "শ্রেণি ৯", academicYear = "2026")
    )

    private fun sampleSections() = listOf(
        SectionRecord(id = "s1", classId = "c1", sectionName = "শাখা ক", academicYear = "2026"),
        SectionRecord(id = "s2", classId = "c2", sectionName = "শাখা খ", academicYear = "2026")
    )

    private fun sampleStudents() = listOf(
        StudentRecord(
            id = "st1",
            studentId = "STU-101",
            fullName = "সাদিয়া জাহান",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            section = "শাখা ক",
            rollNumber = 1,
            guardianName = "মোঃ করিম",
            guardianMobile = "01711002233",
            status = "ACTIVE"
        ),
        StudentRecord(
            id = "st2",
            studentId = "STU-102",
            fullName = "নাফিস আহমেদ",
            academicYear = "2026",
            className = "শ্রেণি ১০",
            section = "শাখা ক",
            rollNumber = 2,
            guardianName = "মোঃ করিম",
            guardianMobile = "01711002233",
            status = "ACTIVE"
        ),
        StudentRecord(
            id = "st3",
            studentId = "STU-201",
            fullName = "রাফি ইসলাম",
            academicYear = "2026",
            className = "শ্রেণি ৯",
            section = "শাখা খ",
            rollNumber = 1,
            guardianName = "সেলিনা বেগম",
            guardianMobile = "01822334455",
            status = "ACTIVE"
        )
    )

    private fun sampleTeachers() = listOf(
        TeacherRecord(
            id = "t1",
            teacherId = "TEA-01",
            fullName = "আব্দুল্লাহ আল মামুন",
            designation = "সিনিয়র শিক্ষক",
            assignedClasses = "শ্রেণি ১০",
            employmentStatus = "ACTIVE"
        ),
        TeacherRecord(
            id = "t2",
            teacherId = "TEA-02",
            fullName = "ফারহানা আক্তার",
            designation = "সহকারী শিক্ষক",
            assignedClasses = "শ্রেণি ৯",
            employmentStatus = "ACTIVE"
        )
    )

    private fun sampleStaffAllCategories(): List<StaffRecord> = StaffCategory.entries.mapIndexed { idx, cat ->
        StaffRecord(
            id = "stf_${idx + 1}",
            staffId = "STF-0${idx + 1}",
            fullName = "স্টাফ সদস্য ${idx + 1}",
            staffCategory = cat.name,
            designation = cat.titleBn,
            department = "দপ্তর ${idx + 1}",
            employmentStatus = "ACTIVE"
        )
    }

    @Test
    fun `empty repository produces zero stats with no fake data on admin overview`() {
        val emptyRepo = FakeAttendanceRepository()
        val adminProfile = SchoolUserProfile(userId = "adm_1", fullName = "অ্যাডমিন", role = "SCHOOL_ADMIN")
        val vm = AttendanceViewModel(
            repository = emptyRepo,
            userRole = UserRole.SCHOOL_ADMIN,
            profile = adminProfile,
            todayProvider = { "2026-12-08" }
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                AttendanceDashboardScreen(
                    userRole = UserRole.SCHOOL_ADMIN,
                    profile = adminProfile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        val overview = vm.uiState.value.adminOverview
        assertEquals(0, overview.totalEnrolledStudents)
        assertEquals(0, overview.studentsPresentToday)
        assertEquals(0, overview.studentsAbsentToday)
        assertEquals(0, overview.studentsLateToday)
        assertEquals(0, overview.teacherSummary.totalEnrolled)
        assertEquals(0, overview.staffSummary.totalEnrolled)
        assertTrue(overview.classSummaries.isEmpty())
        assertTrue(overview.monthlyTrends.isEmpty())

        composeTestRule.onNodeWithTag("overview_total_students").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_attendance_overview_tab")
            .performScrollToNode(hasTestTag("overview_classwise_card"))
        composeTestRule.onNodeWithText("এখনও কোনো শ্রেণির উপস্থিতি ডেটা নেই।").assertIsDisplayed()
    }

    @Test
    fun `student bulk attendance draft vs finalize sends deduplicated guardian alerts, prevents duplicates, and logs corrections`() {
        val repo = FakeAttendanceRepository(
            initialClasses = sampleClasses(),
            initialSections = sampleSections(),
            initialStudents = sampleStudents()
        )
        val adminProfile = SchoolUserProfile(userId = "adm_1", fullName = "প্রধান অ্যাডমিন", role = "SCHOOL_ADMIN")
        val vm = AttendanceViewModel(
            repository = repo,
            userRole = UserRole.SCHOOL_ADMIN,
            profile = adminProfile,
            todayProvider = { "2026-12-08" }
        )
        composeTestRule.waitForIdle()

        // Mark student STU-102 absent while STU-101 remains present
        vm.setDraftStudentStatus("STU-102", StudentAttendanceStatus.ABSENT)
        composeTestRule.waitForIdle()

        // 1. Save as DRAFT -> records persisted, 0 guardian notifications sent
        vm.saveStudentAttendance(finalize = false)
        composeTestRule.waitForIdle()
        assertEquals(2, repo.studentAttendanceFlow.value.size)
        assertEquals(0, repo.notificationsFlow.value.size)
        assertFalse(vm.uiState.value.isCurrentSessionFinalized)

        // 2. Finalize -> sends exactly 1 absence alert for STU-102
        vm.saveStudentAttendance(finalize = true)
        composeTestRule.waitForIdle()
        assertTrue(vm.uiState.value.isCurrentSessionFinalized)
        assertEquals(1, repo.notificationsFlow.value.size)
        assertEquals("STU-102", repo.notificationsFlow.value.first().targetStudentId)

        // 3. Re-saving finalized session does NOT duplicate records or notifications
        vm.saveStudentAttendance(finalize = true)
        composeTestRule.waitForIdle()
        assertEquals(2, repo.studentAttendanceFlow.value.size)
        assertEquals(1, repo.notificationsFlow.value.size)

        // 4. Correct STU-102 from ABSENT -> LATE with mandatory reason logs audit entry
        val stu102Row = vm.uiState.value.studentRosterRows.first { it.student.studentId == "STU-102" }
        vm.correctStudentAttendance(stu102Row, StudentAttendanceStatus.LATE, "যানজটের কারণে বিলম্বে এসেছে")
        composeTestRule.waitForIdle()

        val updated102 = repo.studentAttendanceFlow.value.first { it.studentId == "STU-102" }
        assertEquals(StudentAttendanceStatus.LATE, updated102.resolvedStatus)
        assertEquals("যানজটের কারণে বিলম্বে এসেছে", updated102.correctionReason)
        assertEquals(1, repo.auditLogsFlow.value.size)
        assertEquals("ABSENT", repo.auditLogsFlow.value.first().previousStatus)
        assertEquals("LATE", repo.auditLogsFlow.value.first().newStatus)
    }

    @Test
    fun `daily weekly monthly percentages compute accurately from real records`() {
        val records = listOf(
            StudentAttendanceRecord(
                id = "r1",
                studentId = "STU-101",
                date = "2026-12-08",
                monthKey = "2026-12",
                status = StudentAttendanceStatus.PRESENT.name
            ),
            StudentAttendanceRecord(
                id = "r2",
                studentId = "STU-101",
                date = "2026-12-06",
                monthKey = "2026-12",
                status = StudentAttendanceStatus.LATE.name
            ),
            StudentAttendanceRecord(
                id = "r3",
                studentId = "STU-101",
                date = "2026-12-04",
                monthKey = "2026-12",
                status = StudentAttendanceStatus.ABSENT.name
            ),
            StudentAttendanceRecord(
                id = "r4",
                studentId = "STU-101",
                date = "2026-12-01",
                monthKey = "2026-12",
                status = StudentAttendanceStatus.EXCUSED.name
            )
        )
        val stu = sampleStudents().take(1)

        val daily = AttendanceAnalyticsCalculator.buildStudentSummaries(
            stu, records, AttendanceReportPeriod.DAILY, anchorDate = "2026-12-08", monthKey = "2026-12"
        ).first()
        assertEquals(1, daily.totalDays)
        assertEquals(100.0, daily.attendancePercentage, 0.01)

        val weekly = AttendanceAnalyticsCalculator.buildStudentSummaries(
            stu, records, AttendanceReportPeriod.WEEKLY, anchorDate = "2026-12-08", monthKey = "2026-12"
        ).first()
        assertEquals(3, weekly.totalDays) // 08, 06, 04 (01 is outside 7-day window ending 08)
        assertEquals(66.66, weekly.attendancePercentage, 0.1)

        val monthly = AttendanceAnalyticsCalculator.buildStudentSummaries(
            stu, records, AttendanceReportPeriod.MONTHLY, anchorDate = "2026-12-08", monthKey = "2026-12"
        ).first()
        assertEquals(4, monthly.totalDays) // present + late + excused = 3 / 4 = 75%
        assertEquals(75.0, monthly.attendancePercentage, 0.01)
    }

    @Test
    fun `teacher role isolation restricts student attendance to assigned classes and own teacher records`() {
        val repo = FakeAttendanceRepository(
            initialClasses = sampleClasses(),
            initialSections = sampleSections(),
            initialStudents = sampleStudents(),
            initialTeachers = sampleTeachers(),
            initialTeacherAttendance = listOf(
                TeacherDailyAttendanceRecord(
                    id = "ta1",
                    date = "2026-12-08",
                    monthKey = "2026-12",
                    teacherId = "TEA-01",
                    teacherUserId = "u_tea_1",
                    teacherName = "আব্দুল্লাহ আল মামুন",
                    status = PersonnelAttendanceStatus.PRESENT.name,
                    attendanceTime = "08:55 AM"
                ),
                TeacherDailyAttendanceRecord(
                    id = "ta2",
                    date = "2026-12-08",
                    monthKey = "2026-12",
                    teacherId = "TEA-02",
                    teacherUserId = "u_tea_2",
                    teacherName = "ফারহানা আক্তার",
                    status = PersonnelAttendanceStatus.ABSENT.name,
                    attendanceTime = "09:10 AM"
                )
            )
        )
        val teacherProfile = SchoolUserProfile(
            userId = "u_tea_1",
            fullName = "আব্দুল্লাহ আল মামুন",
            studentOrStaffId = "TEA-01",
            role = "TEACHER",
            assignedClasses = "শ্রেণি ১০",
            assignedClassesList = listOf("শ্রেণি ১০")
        )
        val vm = AttendanceViewModel(
            repository = repo,
            userRole = UserRole.TEACHER,
            profile = teacherProfile,
            todayProvider = { "2026-12-08" }
        )
        composeTestRule.waitForIdle()

        // Teacher can only view/mark "শ্রেণি ১০", never "শ্রেণি ৯"
        assertEquals(listOf("শ্রেণি ১০"), vm.uiState.value.availableClassOptions)
        assertTrue(vm.uiState.value.canMarkStudentAttendance)
        assertFalse(vm.uiState.value.canManageTeacherAttendance)
        assertFalse(vm.uiState.value.canManageStaffAttendance)

        // Attempting to switch to unassigned "শ্রেণি ৯" is blocked with error feedback
        vm.selectClassName("শ্রেণি ৯")
        composeTestRule.waitForIdle()
        assertEquals("শ্রেণি ১০", vm.uiState.value.selectedClassName)
        assertTrue(vm.uiState.value.isErrorFeedback)

        // Teacher personal attendance includes only TEA-01, never TEA-02
        assertEquals(listOf("TEA-01"), vm.uiState.value.personalTeacherHistory.map { it.teacherId })
    }

    @Test
    fun `teacher and staff attendance modules support marking, corrections with audit logs, and all 7 staff categories`() {
        val staffAll = sampleStaffAllCategories()
        val teachers = sampleTeachers()
        val repo = FakeAttendanceRepository(
            initialClasses = sampleClasses(),
            initialSections = sampleSections(),
            initialStudents = sampleStudents(),
            initialTeachers = teachers,
            initialStaff = staffAll
        )
        val adminProfile = SchoolUserProfile(userId = "adm_1", fullName = "অ্যাডমিন", role = "SCHOOL_ADMIN")
        val vm = AttendanceViewModel(
            repository = repo,
            userRole = UserRole.SCHOOL_ADMIN,
            profile = adminProfile,
            todayProvider = { "2026-12-08" },
            timeProvider = { "09:05 AM" }
        )
        composeTestRule.waitForIdle()

        // Mark Teacher 1 PRESENT then correct to LATE with reason
        vm.recordTeacherAttendance(teachers.first(), PersonnelAttendanceStatus.PRESENT, "08:50 AM")
        composeTestRule.waitForIdle()
        assertEquals(1, repo.teacherAttendanceFlow.value.size)

        vm.recordTeacherAttendance(
            teachers.first(),
            PersonnelAttendanceStatus.LATE,
            "09:15 AM",
            correctionReason = "প্রবেশ রেজিস্টার যাচাইয়ে বিলম্ব নিশ্চিত"
        )
        composeTestRule.waitForIdle()
        assertEquals(PersonnelAttendanceStatus.LATE, repo.teacherAttendanceFlow.value.first().resolvedStatus)
        assertTrue(repo.auditLogsFlow.value.any { it.entityType == AttendanceEntityType.TEACHER.name })

        // Verify all 7 StaffCategory filters work in ViewModel & UI
        assertEquals(7, vm.uiState.value.staffSummaryRows.size)
        vm.selectTab(AttendanceModuleTab.STAFF_ATTENDANCE)
        composeTestRule.setContent {
            MyApplicationTheme {
                AttendanceDashboardScreen(
                    userRole = UserRole.SCHOOL_ADMIN,
                    profile = adminProfile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("staff_attendance_tab").assertIsDisplayed()
        composeTestRule.onNodeWithTag("staff_cat_filter_LIBRARIAN").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, vm.uiState.value.staffSummaryRows.size)
        assertEquals(StaffCategory.LIBRARIAN, vm.uiState.value.staffSummaryRows.first().category)

        // Reset to ALL and mark Accountant attendance
        composeTestRule.onNodeWithTag("staff_cat_filter_ALL").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(7, vm.uiState.value.staffSummaryRows.size)

        val accountant = staffAll.first { it.staffCategory == StaffCategory.ACCOUNTANT.name }
        vm.recordStaffAttendance(accountant, PersonnelAttendanceStatus.LEAVE, "09:00 AM", remarks = "অসুস্থতাজনিত ছুটি")
        composeTestRule.waitForIdle()
        assertEquals(PersonnelAttendanceStatus.LEAVE, repo.staffAttendanceFlow.value.first().resolvedStatus)
        assertEquals(1, vm.uiState.value.adminOverview.staffSummary.leaveCount)
    }

    @Test
    fun `guardian dashboard switches between linked children and shows absence notifications`() {
        val repo = FakeAttendanceRepository(
            initialStudents = sampleStudents(),
            initialStudentAttendance = listOf(
                StudentAttendanceRecord(
                    id = "satt_1",
                    studentId = "STU-101",
                    studentName = "সাদিয়া জাহান",
                    className = "শ্রেণি ১০",
                    sectionName = "শাখা ক",
                    guardianMobile = "01711002233",
                    date = "2026-12-08",
                    monthKey = "2026-12",
                    status = StudentAttendanceStatus.ABSENT.name
                ),
                StudentAttendanceRecord(
                    id = "satt_2",
                    studentId = "STU-102",
                    studentName = "নাফিস আহমেদ",
                    className = "শ্রেণি ১০",
                    sectionName = "শাখা ক",
                    guardianMobile = "01711002233",
                    date = "2026-12-08",
                    monthKey = "2026-12",
                    status = StudentAttendanceStatus.PRESENT.name
                )
            ),
            initialNotifications = listOf(
                AttendanceNotificationRecord(
                    id = "n_abs_1",
                    dedupeKey = "n_abs_1",
                    title = "শিক্ষার্থী অনুপস্থিতি বিজ্ঞপ্তি",
                    message = "সাদিয়া জাহান আজ অনুপস্থিত।",
                    notificationType = AttendanceNotificationType.GUARDIAN_ABSENCE.name,
                    targetRoles = listOf("GUARDIAN"),
                    targetStudentId = "STU-101",
                    guardianMobile = "01711002233",
                    date = "2026-12-08"
                )
            )
        )
        val guardianProfile = SchoolUserProfile(
            userId = "gua_1",
            fullName = "মোঃ করিম",
            mobileNumber = "01711002233",
            role = "GUARDIAN"
        )
        val vm = AttendanceViewModel(
            repository = repo,
            userRole = UserRole.GUARDIAN,
            profile = guardianProfile,
            todayProvider = { "2026-12-08" }
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                AttendanceDashboardScreen(
                    userRole = UserRole.GUARDIAN,
                    profile = guardianProfile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("guardian_att_child_chip_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guardian_att_child_chip_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("personal_attendance_notif_n_abs_1").assertIsDisplayed()

        // Switch from child 0 (STU-101 ABSENT) to child 1 (STU-102 PRESENT)
        composeTestRule.onNodeWithTag("guardian_att_child_chip_1").performClick()
        composeTestRule.waitForIdle()
        assertEquals("STU-102", vm.uiState.value.selectedGuardianChild?.studentId)
        assertEquals(StudentAttendanceStatus.PRESENT, vm.uiState.value.personalStudentHistory.first().resolvedStatus)
    }

    @Test
    fun `student attendance UI bulk marking and correction dialog flow`() {
        val repo = FakeAttendanceRepository(
            initialClasses = sampleClasses(),
            initialSections = sampleSections(),
            initialStudents = sampleStudents()
        )
        val adminProfile = SchoolUserProfile(userId = "adm_ui", fullName = "অ্যাডমিন", role = "SCHOOL_ADMIN")
        val vm = AttendanceViewModel(
            repository = repo,
            userRole = UserRole.SCHOOL_ADMIN,
            profile = adminProfile,
            todayProvider = { "2026-12-08" }
        )
        vm.selectTab(AttendanceModuleTab.STUDENT_ATTENDANCE)

        composeTestRule.setContent {
            MyApplicationTheme {
                AttendanceDashboardScreen(
                    userRole = UserRole.SCHOOL_ADMIN,
                    profile = adminProfile,
                    viewModel = vm
                )
            }
        }
        composeTestRule.waitForIdle()

        // Bulk mark absent & finalize via UI buttons
        composeTestRule.onNodeWithTag("student_attendance_tab")
            .performScrollToNode(hasTestTag("bulk_mark_absent_btn"))
        composeTestRule.onNodeWithTag("bulk_mark_absent_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("student_attendance_tab")
            .performScrollToNode(hasTestTag("finalize_student_attendance_btn"))
        composeTestRule.onNodeWithTag("finalize_student_attendance_btn").performClick()
        composeTestRule.waitForIdle()

        assertEquals(2, repo.studentAttendanceFlow.value.size)
        assertEquals(2, repo.notificationsFlow.value.size)

        // Open correction dialog for STU-101, enter reason, save
        composeTestRule.onNodeWithTag("student_attendance_tab")
            .performScrollToNode(hasTestTag("correct_student_btn_STU-101"))
        composeTestRule.onNodeWithTag("correct_student_btn_STU-101").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("student_correction_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("correction_status_PRESENT").performClick()
        composeTestRule.onNodeWithTag("correction_reason_input").performTextReplacement("অভিভাবকের সাথে আসা")
        composeTestRule.onNodeWithTag("correction_confirm_btn").performClick()
        composeTestRule.waitForIdle()

        val corrected = repo.studentAttendanceFlow.value.first { it.studentId == "STU-101" }
        assertEquals(StudentAttendanceStatus.PRESENT, corrected.resolvedStatus)
        assertEquals(1, repo.auditLogsFlow.value.size)
    }
}
