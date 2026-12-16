package com.example.ui.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRepository
import com.example.model.AcademicYearRecord
import com.example.model.AdminAttendanceOverview
import com.example.model.AttendanceAnalyticsCalculator
import com.example.model.AttendanceAuditLog
import com.example.model.AttendanceDateUtils
import com.example.model.AttendanceEntityType
import com.example.model.AttendanceNotificationRecord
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
import com.example.model.StudentAttendanceSummary
import com.example.model.StudentRecord
import com.example.model.TeacherDailyAttendanceRecord
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.trStatic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AttendanceModuleTab(val titleBn: String, val titleEn: String) {
    ADMIN_OVERVIEW("ড্যাশবোর্ড", "Overview"),
    STUDENT_ATTENDANCE("শিক্ষার্থী", "Students"),
    TEACHER_ATTENDANCE("শিক্ষক", "Teachers"),
    STAFF_ATTENDANCE("স্টাফ", "Staff"),
    REPORTS_AUDIT("রিপোর্ট ও অডিট", "Reports & Audit"),
    MY_ATTENDANCE("আমার উপস্থিতি", "My Attendance")
}

data class TeacherMonthlySummaryRow(
    val teacherId: String,
    val teacherName: String,
    val designation: String,
    val totalDays: Int,
    val presentDays: Int,
    val absentDays: Int,
    val lateDays: Int,
    val leaveDays: Int,
    val percentage: Double,
    val todayRecord: TeacherDailyAttendanceRecord?
)

data class StaffMonthlySummaryRow(
    val staffId: String,
    val staffName: String,
    val category: StaffCategory,
    val designation: String,
    val department: String,
    val totalDays: Int,
    val presentDays: Int,
    val absentDays: Int,
    val lateDays: Int,
    val leaveDays: Int,
    val percentage: Double,
    val todayRecord: InstitutionalStaffAttendanceRecord?
)

data class StudentRosterAttendanceRow(
    val student: StudentRecord,
    val persistedRecord: StudentAttendanceRecord?,
    val selectedStatus: StudentAttendanceStatus,
    val remarks: String
)

data class AttendanceUiState(
    val userRole: UserRole = UserRole.EDUCATION_ENTHUSIAST,
    val profile: SchoolUserProfile = SchoolUserProfile(),
    val activeTab: AttendanceModuleTab = AttendanceModuleTab.ADMIN_OVERVIEW,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val feedbackMessage: String? = null,
    val isErrorFeedback: Boolean = false,

    // Reference data
    val academicYears: List<AcademicYearRecord> = emptyList(),
    val classes: List<ClassRecord> = emptyList(),
    val sections: List<SectionRecord> = emptyList(),
    val students: List<StudentRecord> = emptyList(),
    val teachers: List<TeacherRecord> = emptyList(),
    val staffMembers: List<StaffRecord> = emptyList(),
    val routineSlots: List<RoutineSlotRecord> = emptyList(),

    // Selection filters
    val selectedAcademicYear: String = "2026",
    val selectedClassName: String = "শ্রেণি ১০",
    val selectedSectionName: String = "শাখা ক",
    val selectedDate: String = AttendanceDateUtils.todayDateStr(),
    val selectedMonthKey: String = AttendanceDateUtils.currentMonthKey(),
    val selectedReportPeriod: AttendanceReportPeriod = AttendanceReportPeriod.MONTHLY,
    val selectedStaffCategoryFilter: StaffCategory? = null,

    // Role authorization & scoping
    val assignedTeacherClasses: List<String> = emptyList(),
    val enrolledStudent: StudentRecord? = null,
    val linkedChildren: List<StudentRecord> = emptyList(),
    val selectedChildIndex: Int = 0,
    val currentTeacherRecord: TeacherRecord? = null,
    val currentStaffRecord: StaffRecord? = null,

    // Raw attendance streams
    val studentAttendanceRecords: List<StudentAttendanceRecord> = emptyList(),
    val studentAttendanceSessions: List<StudentAttendanceSession> = emptyList(),
    val teacherAttendanceRecords: List<TeacherDailyAttendanceRecord> = emptyList(),
    val staffAttendanceRecords: List<InstitutionalStaffAttendanceRecord> = emptyList(),
    val auditLogs: List<AttendanceAuditLog> = emptyList(),
    val attendanceNotifications: List<AttendanceNotificationRecord> = emptyList(),

    // Draft markings
    val draftStudentStatuses: Map<String, StudentAttendanceStatus> = emptyMap(),
    val draftStudentRemarks: Map<String, String> = emptyMap(),

    // Computed Views
    val availableClassOptions: List<String> = emptyList(),
    val availableSectionOptions: List<String> = emptyList(),
    val studentRosterRows: List<StudentRosterAttendanceRow> = emptyList(),
    val currentSession: StudentAttendanceSession? = null,
    val studentSummaries: List<StudentAttendanceSummary> = emptyList(),
    val teacherSummaryRows: List<TeacherMonthlySummaryRow> = emptyList(),
    val staffSummaryRows: List<StaffMonthlySummaryRow> = emptyList(),
    val adminOverview: AdminAttendanceOverview = AdminAttendanceOverview(),
    val personalStudentHistory: List<StudentAttendanceRecord> = emptyList(),
    val personalTeacherHistory: List<TeacherDailyAttendanceRecord> = emptyList(),
    val personalStaffHistory: List<InstitutionalStaffAttendanceRecord> = emptyList(),
    val hasPendingLocalSync: Boolean = false
) {
    val isAdmin: Boolean
        get() = userRole == UserRole.ADMIN || userRole == UserRole.HEAD_TEACHER

    val isTeacher: Boolean
        get() = userRole == UserRole.CLASS_TEACHER || userRole == UserRole.SUBJECT_TEACHER

    val canMarkStudentAttendance: Boolean
        get() = isAdmin || (isTeacher && isTeacherAuthorizedForClass(selectedClassName))

    val canManageTeacherAttendance: Boolean
        get() = isAdmin

    val canManageStaffAttendance: Boolean
        get() = isAdmin

    val isCurrentSessionFinalized: Boolean
        get() = currentSession?.isFinalized == true ||
            studentRosterRows.any { it.persistedRecord?.isFinalized == true }

    val selectedGuardianChild: StudentRecord?
        get() = linkedChildren.getOrNull(selectedChildIndex) ?: linkedChildren.firstOrNull()

    fun isTeacherAuthorizedForClass(className: String): Boolean {
        if (isAdmin) return true
        if (!isTeacher) return false
        return assignedTeacherClasses.any { it.equals(className.trim(), ignoreCase = true) }
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AttendanceViewModel(
    private val repository: AttendanceRepository,
    private val userRole: UserRole,
    private val profile: SchoolUserProfile,
    private val todayProvider: () -> String = { AttendanceDateUtils.todayDateStr() },
    private val timeProvider: () -> String = { AttendanceDateUtils.currentTimeStr() }
) : ViewModel() {

    private val isAdminViewer = userRole == UserRole.ADMIN || userRole == UserRole.HEAD_TEACHER
    private val isTeacherRole = userRole == UserRole.CLASS_TEACHER || userRole == UserRole.SUBJECT_TEACHER

    private val initialTab = when (userRole) {
        UserRole.ADMIN, UserRole.HEAD_TEACHER -> AttendanceModuleTab.ADMIN_OVERVIEW
        UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> AttendanceModuleTab.STUDENT_ATTENDANCE
        UserRole.GUARDIAN, UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> AttendanceModuleTab.MY_ATTENDANCE
    }

    private data class FilterSelection(
        val activeTab: AttendanceModuleTab,
        val academicYear: String,
        val className: String,
        val sectionName: String,
        val date: String,
        val monthKey: String,
        val reportPeriod: AttendanceReportPeriod,
        val staffCategory: StaffCategory?,
        val selectedChildIndex: Int
    )

    private val _filterState = MutableStateFlow(
        FilterSelection(
            activeTab = initialTab,
            academicYear = "2026",
            className = profile.resolvedAssignedClasses.firstOrNull() ?: "শ্রেণি ১০",
            sectionName = "শাখা ক",
            date = todayProvider(),
            monthKey = AttendanceDateUtils.currentMonthKey(todayProvider()),
            reportPeriod = AttendanceReportPeriod.MONTHLY,
            staffCategory = null,
            selectedChildIndex = 0
        )
    )

    private val _draftStatuses = MutableStateFlow<Map<String, StudentAttendanceStatus>>(emptyMap())
    private val _draftRemarks = MutableStateFlow<Map<String, String>>(emptyMap())

    private val _uiState = MutableStateFlow(
        AttendanceUiState(
            userRole = userRole,
            profile = profile,
            activeTab = initialTab,
            selectedDate = todayProvider(),
            selectedMonthKey = AttendanceDateUtils.currentMonthKey(todayProvider())
        )
    )
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    init {
        observeStreams()
    }

    private fun observeStreams() {
        val isEnthusiast = userRole == UserRole.EDUCATION_ENTHUSIAST
        val studentsFlow = when (userRole) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER ->
                repository.getStudentsFlow().catch { emit(emptyList()) }
            UserRole.GUARDIAN ->
                repository.getStudentsForGuardianFlow(profile.mobileNumber).catch { emit(emptyList()) }
            UserRole.STAFF, UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST ->
                flowOf(emptyList())
        }
        val teachersFlow = if (isAdminViewer || isTeacherRole) {
            repository.getTeachersFlow().catch { emit(emptyList()) }
        } else {
            flowOf(emptyList())
        }
        val staffFlow = if (isAdminViewer || userRole == UserRole.STAFF) {
            repository.getStaffMembersFlow().catch { emit(emptyList()) }
        } else {
            flowOf(emptyList())
        }

        val referenceFlow = combine(
            if (isEnthusiast) flowOf(emptyList()) else repository.getAcademicYearsFlow().catch { emit(emptyList()) },
            if (isEnthusiast) flowOf(emptyList()) else repository.getClassesFlow().catch { emit(emptyList()) },
            if (isEnthusiast) flowOf(emptyList()) else repository.getSectionsFlow().catch { emit(emptyList()) },
            studentsFlow,
            teachersFlow,
            staffFlow,
            if (isEnthusiast) flowOf(emptyList()) else repository.getRoutineSlotsFlow(includeDrafts = isAdminViewer).catch { emit(emptyList()) }
        ) { arr ->
            @Suppress("UNCHECKED_CAST")
            ReferenceBundle(
                years = arr[0] as List<AcademicYearRecord>,
                classes = arr[1] as List<ClassRecord>,
                sections = arr[2] as List<SectionRecord>,
                students = arr[3] as List<StudentRecord>,
                teachers = arr[4] as List<TeacherRecord>,
                staffMembers = arr[5] as List<StaffRecord>,
                routines = arr[6] as List<RoutineSlotRecord>
            )
        }

        val assignedClassesFlow = referenceFlow.mapClassesForTeacher()

        val attendanceDataFlow = assignedClassesFlow.flatMapLatest { assignedClasses ->
            combine(
                repository.observeStudentAttendance(userRole, profile, assignedClasses).catch { emit(emptyList()) },
                repository.observeStudentAttendanceSessions(userRole, assignedClasses).catch { emit(emptyList()) },
                repository.observeTeacherAttendance(userRole, profile).catch { emit(emptyList()) },
                repository.observeStaffAttendance(userRole, profile).catch { emit(emptyList()) },
                repository.observeAuditLogs(userRole, assignedClasses).catch { emit(emptyList()) },
                repository.observeAttendanceNotifications(userRole, profile).catch { emit(emptyList()) }
            ) { arr ->
                @Suppress("UNCHECKED_CAST")
                AttendanceBundle(
                    assignedClasses = assignedClasses,
                    studentRecords = arr[0] as List<StudentAttendanceRecord>,
                    sessions = arr[1] as List<StudentAttendanceSession>,
                    teacherRecords = arr[2] as List<TeacherDailyAttendanceRecord>,
                    staffRecords = arr[3] as List<InstitutionalStaffAttendanceRecord>,
                    auditLogs = arr[4] as List<AttendanceAuditLog>,
                    notifications = arr[5] as List<AttendanceNotificationRecord>
                )
            }
        }

        viewModelScope.launch {
            combine(
                referenceFlow,
                attendanceDataFlow,
                _filterState,
                _draftStatuses,
                _draftRemarks
            ) { ref, att, filter, drafts, remarks ->
                computeUiState(ref, att, filter, drafts, remarks)
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }
    }

    private fun kotlinx.coroutines.flow.Flow<ReferenceBundle>.mapClassesForTeacher(): kotlinx.coroutines.flow.Flow<List<String>> =
        kotlinx.coroutines.flow.flow {
            collect { ref ->
                emit(resolveAssignedTeacherClasses(ref))
            }
        }

    private fun resolveAssignedTeacherClasses(ref: ReferenceBundle): List<String> {
        if (isAdminViewer) {
            return ref.classes.map { it.className.trim() }
                .plus(ref.students.map { it.className.trim() })
                .filter { it.isNotBlank() }
                .distinct()
        }
        if (!isTeacherRole) return emptyList()

        val matchedTeacher = ref.teachers.firstOrNull {
            (!profile.studentOrStaffId.isNullOrBlank() &&
                it.teacherId.equals(profile.studentOrStaffId, ignoreCase = true)) ||
                it.fullName.equals(profile.fullName, ignoreCase = true)
        }

        val allKnownClasses = (ref.classes.map { it.className.trim() } + ref.students.map { it.className.trim() })
            .filter { it.isNotBlank() }
            .distinct()

        val rawAssignedTokens = buildList {
            addAll(profile.resolvedAssignedClasses)
            matchedTeacher?.assignedClasses?.split(",", ";", "|")?.forEach { token ->
                val clean = token.trim()
                if (clean.isNotBlank()) add(clean)
            }
            ref.routines.filter {
                (!profile.studentOrStaffId.isNullOrBlank() &&
                    it.teacherId.equals(profile.studentOrStaffId, ignoreCase = true)) ||
                    it.teacherName.equals(profile.fullName, ignoreCase = true)
            }.forEach { slot ->
                if (slot.className.isNotBlank()) add(slot.className.trim())
            }
        }

        val resolved = mutableListOf<String>()
        for (token in rawAssignedTokens) {
            val exact = allKnownClasses.firstOrNull { it.equals(token, ignoreCase = true) }
            if (exact != null) {
                resolved += exact
            } else {
                // Support shorthand tokens like "১০" when classes include "শ্রেণি ১০"
                val suffixMatch = allKnownClasses.filter { cls ->
                    cls.endsWith(" $token") || cls.equals("শ্রেণি $token", ignoreCase = true)
                }
                if (suffixMatch.isNotEmpty()) {
                    resolved.addAll(suffixMatch)
                } else {
                    resolved += token
                }
            }
        }
        return resolved.distinct()
    }

    private fun computeUiState(
        ref: ReferenceBundle,
        att: AttendanceBundle,
        filter: FilterSelection,
        drafts: Map<String, StudentAttendanceStatus>,
        remarks: Map<String, String>
    ): AttendanceUiState {
        val currentTeacher = if (isTeacherRole) {
            ref.teachers.firstOrNull {
                (!profile.studentOrStaffId.isNullOrBlank() &&
                    it.teacherId.equals(profile.studentOrStaffId, ignoreCase = true)) ||
                    it.fullName.equals(profile.fullName, ignoreCase = true)
            }
        } else {
            null
        }

        val currentStaff = if (userRole == UserRole.STAFF) {
            ref.staffMembers.firstOrNull {
                (!profile.studentOrStaffId.isNullOrBlank() &&
                    it.staffId.equals(profile.studentOrStaffId, ignoreCase = true)) ||
                    it.fullName.equals(profile.fullName, ignoreCase = true)
            }
        } else {
            null
        }

        val enrolledStudent: StudentRecord? = null

        val linkedChildren = if (userRole == UserRole.GUARDIAN) {
            ref.students.filter { student ->
                (profile.mobileNumber.isNotBlank() &&
                    student.guardianMobile.trim() == profile.mobileNumber.trim()) ||
                    (profile.mobileNumber.isBlank() &&
                        student.guardianName.equals(profile.fullName, ignoreCase = true))
            }
        } else {
            emptyList()
        }

        val allClassOptions = when {
            isTeacherRole -> att.assignedClasses
            else -> (ref.classes.map { it.className.trim() } + ref.students.map { it.className.trim() })
                .filter { it.isNotBlank() }
                .distinct()
                .ifEmpty { listOf("শ্রেণি ১০") }
        }

        val effectiveClass = when {
            isTeacherRole && allClassOptions.isNotEmpty() &&
                allClassOptions.none { it.equals(filter.className, ignoreCase = true) } -> allClassOptions.first()
            filter.className.isBlank() && allClassOptions.isNotEmpty() -> allClassOptions.first()
            else -> filter.className
        }

        val matchingClassId = ref.classes.firstOrNull { it.className.equals(effectiveClass, ignoreCase = true) }?.id
        val sectionOptions = (
            ref.sections.filter { matchingClassId == null || it.classId == matchingClassId }.map { it.sectionName.trim() } +
                ref.students.filter { it.className.equals(effectiveClass, ignoreCase = true) }.map { it.section.trim() }
            )
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty { listOf("শাখা ক") }

        val effectiveSection = if (sectionOptions.any { it.equals(filter.sectionName, ignoreCase = true) }) {
            filter.sectionName
        } else {
            sectionOptions.first()
        }

        val classStudents = ref.students.filter { stu ->
            stu.isActive &&
                (filter.academicYear.isBlank() || stu.academicYear == filter.academicYear) &&
                stu.className.equals(effectiveClass, ignoreCase = true) &&
                stu.section.equals(effectiveSection, ignoreCase = true)
        }.sortedBy { it.rollNumber }

        val todayClassRecords = att.studentRecords.filter { rec ->
            rec.date == filter.date &&
                (filter.academicYear.isBlank() || rec.academicYear == filter.academicYear) &&
                rec.className.equals(effectiveClass, ignoreCase = true) &&
                rec.sectionName.equals(effectiveSection, ignoreCase = true)
        }

        val rosterRows = classStudents.map { stu ->
            val persisted = todayClassRecords.firstOrNull { it.studentId == stu.studentId }
            val draftStatus = drafts[stu.studentId] ?: persisted?.resolvedStatus ?: StudentAttendanceStatus.PRESENT
            val draftRemark = remarks[stu.studentId] ?: persisted?.remarks.orEmpty()
            StudentRosterAttendanceRow(
                student = stu,
                persistedRecord = persisted,
                selectedStatus = draftStatus,
                remarks = draftRemark
            )
        }

        val currentSession = att.sessions.firstOrNull { s ->
            s.date == filter.date &&
                s.academicYear == filter.academicYear &&
                s.className.equals(effectiveClass, ignoreCase = true) &&
                s.sectionName.equals(effectiveSection, ignoreCase = true)
        }

        val classStudentRecords = att.studentRecords.filter { rec ->
            (filter.academicYear.isBlank() || rec.academicYear == filter.academicYear) &&
                rec.className.equals(effectiveClass, ignoreCase = true) &&
                rec.sectionName.equals(effectiveSection, ignoreCase = true)
        }

        val studentSummaries = AttendanceAnalyticsCalculator.buildStudentSummaries(
            students = classStudents,
            records = classStudentRecords,
            period = filter.reportPeriod,
            anchorDate = filter.date,
            monthKey = filter.monthKey
        )

        val teacherSummaryRows = ref.teachers.filter { it.isActive }.map { t ->
            val monthRecords = att.teacherRecords.filter { r ->
                r.teacherId == t.teacherId &&
                    (r.monthKey == filter.monthKey || r.date.startsWith(filter.monthKey))
            }
            val present = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.PRESENT }
            val absent = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.ABSENT }
            val late = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LATE }
            val leave = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LEAVE }
            val todayRec = att.teacherRecords.firstOrNull { it.teacherId == t.teacherId && it.date == filter.date }
            TeacherMonthlySummaryRow(
                teacherId = t.teacherId,
                teacherName = t.fullName,
                designation = t.designation,
                totalDays = monthRecords.size,
                presentDays = present,
                absentDays = absent,
                lateDays = late,
                leaveDays = leave,
                percentage = AttendanceAnalyticsCalculator.personnelPercentage(present, late, monthRecords.size),
                todayRecord = todayRec
            )
        }

        val staffSummaryRows = ref.staffMembers
            .filter { it.isActive }
            .filter { st ->
                filter.staffCategory == null ||
                    StaffCategory.fromRaw(st.staffCategory) == filter.staffCategory
            }
            .map { s ->
                val monthRecords = att.staffRecords.filter { r ->
                    r.staffId == s.staffId &&
                        (r.monthKey == filter.monthKey || r.date.startsWith(filter.monthKey))
                }
                val present = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.PRESENT }
                val absent = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.ABSENT }
                val late = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LATE }
                val leave = monthRecords.count { it.resolvedStatus == PersonnelAttendanceStatus.LEAVE }
                val todayRec = att.staffRecords.firstOrNull { it.staffId == s.staffId && it.date == filter.date }
                StaffMonthlySummaryRow(
                    staffId = s.staffId,
                    staffName = s.fullName,
                    category = StaffCategory.fromRaw(s.staffCategory),
                    designation = s.designation,
                    department = s.department,
                    totalDays = monthRecords.size,
                    presentDays = present,
                    absentDays = absent,
                    lateDays = late,
                    leaveDays = leave,
                    percentage = AttendanceAnalyticsCalculator.personnelPercentage(present, late, monthRecords.size),
                    todayRecord = todayRec
                )
            }

        val adminOverview = AttendanceAnalyticsCalculator.computeAdminOverview(
            date = filter.date,
            academicYear = filter.academicYear,
            enrolledStudents = ref.students,
            enrolledTeachers = ref.teachers,
            enrolledStaff = ref.staffMembers,
            studentRecords = att.studentRecords,
            teacherRecords = att.teacherRecords,
            staffRecords = att.staffRecords
        )

        val selectedChild = linkedChildren.getOrNull(filter.selectedChildIndex) ?: linkedChildren.firstOrNull()
        val personalStuHistory = when (userRole) {
            UserRole.GUARDIAN -> {
                val childId = selectedChild?.studentId.orEmpty()
                att.studentRecords.filter { childId.isNotBlank() && it.studentId == childId }
            }
            else -> emptyList()
        }

        val hasPendingWrites = att.studentRecords.any { it.isPendingLocalSync } ||
            att.teacherRecords.any { it.isPendingLocalSync } ||
            att.staffRecords.any { it.isPendingLocalSync }

        return _uiState.value.copy(
            userRole = userRole,
            profile = profile,
            activeTab = filter.activeTab,
            isLoading = false,
            academicYears = ref.years,
            classes = ref.classes,
            sections = ref.sections,
            students = ref.students,
            teachers = ref.teachers,
            staffMembers = ref.staffMembers,
            routineSlots = ref.routines,
            selectedAcademicYear = filter.academicYear,
            selectedClassName = effectiveClass,
            selectedSectionName = effectiveSection,
            selectedDate = filter.date,
            selectedMonthKey = filter.monthKey,
            selectedReportPeriod = filter.reportPeriod,
            selectedStaffCategoryFilter = filter.staffCategory,
            assignedTeacherClasses = att.assignedClasses,
            enrolledStudent = enrolledStudent,
            linkedChildren = linkedChildren,
            selectedChildIndex = filter.selectedChildIndex.coerceIn(0, (linkedChildren.size - 1).coerceAtLeast(0)),
            currentTeacherRecord = currentTeacher,
            currentStaffRecord = currentStaff,
            studentAttendanceRecords = att.studentRecords,
            studentAttendanceSessions = att.sessions,
            teacherAttendanceRecords = att.teacherRecords,
            staffAttendanceRecords = att.staffRecords,
            auditLogs = att.auditLogs,
            attendanceNotifications = att.notifications,
            draftStudentStatuses = drafts,
            draftStudentRemarks = remarks,
            availableClassOptions = allClassOptions,
            availableSectionOptions = sectionOptions,
            studentRosterRows = rosterRows,
            currentSession = currentSession,
            studentSummaries = studentSummaries,
            teacherSummaryRows = teacherSummaryRows,
            staffSummaryRows = staffSummaryRows,
            adminOverview = adminOverview,
            personalStudentHistory = personalStuHistory,
            personalTeacherHistory = att.teacherRecords,
            personalStaffHistory = att.staffRecords,
            hasPendingLocalSync = hasPendingWrites
        )
    }

    fun selectTab(tab: AttendanceModuleTab) {
        _filterState.update { it.copy(activeTab = tab) }
    }

    fun selectAcademicYear(year: String) {
        _draftStatuses.value = emptyMap()
        _filterState.update { it.copy(academicYear = year) }
    }

    fun selectClassName(className: String) {
        if (isTeacherRole && !_uiState.value.isTeacherAuthorizedForClass(className)) {
            postFeedback(
                trStatic(
                    "আপনি কেবল আপনার নির্ধারিত ক্লাসের উপস্থিতি পরিচালনা করতে পারবেন।",
                    "You can only manage attendance for your assigned classes."
                ),
                isError = true
            )
            return
        }
        _draftStatuses.value = emptyMap()
        _filterState.update { it.copy(className = className) }
    }

    fun selectSectionName(sectionName: String) {
        _draftStatuses.value = emptyMap()
        _filterState.update { it.copy(sectionName = sectionName) }
    }

    fun selectDate(dateStr: String) {
        _draftStatuses.value = emptyMap()
        _filterState.update {
            it.copy(
                date = dateStr,
                monthKey = AttendanceDateUtils.currentMonthKey(dateStr)
            )
        }
    }

    fun shiftSelectedDate(deltaDays: Int) {
        selectDate(AttendanceDateUtils.shiftDate(_filterState.value.date, deltaDays))
    }

    fun selectMonthKey(monthKey: String) {
        _filterState.update { it.copy(monthKey = monthKey) }
    }

    fun selectReportPeriod(period: AttendanceReportPeriod) {
        _filterState.update { it.copy(reportPeriod = period) }
    }

    fun selectStaffCategoryFilter(category: StaffCategory?) {
        _filterState.update { it.copy(staffCategory = category) }
    }

    fun selectGuardianChild(index: Int) {
        _filterState.update { it.copy(selectedChildIndex = index) }
    }

    fun setDraftStudentStatus(studentId: String, status: StudentAttendanceStatus) {
        _draftStatuses.update { it + (studentId to status) }
    }

    fun setDraftStudentRemark(studentId: String, remark: String) {
        _draftRemarks.update { it + (studentId to remark) }
    }

    fun applyBulkStudentStatus(status: StudentAttendanceStatus) {
        val currentRows = _uiState.value.studentRosterRows
        if (currentRows.isEmpty()) return
        val updated = currentRows.associate { it.student.studentId to status }
        _draftStatuses.value = updated
        postFeedback(
            trStatic(
                "সকল শিক্ষার্থী (${currentRows.size} জন) '${status.titleBn}' হিসেবে চিহ্নিত হয়েছে। সংরক্ষণ করতে নিচে সেভ করুন।",
                "All ${currentRows.size} students marked as '${status.titleEn}'. Save below to persist."
            ),
            isError = false
        )
    }

    fun saveStudentAttendance(finalize: Boolean, bulkCorrectionReason: String = "") {
        val state = _uiState.value
        if (!state.canMarkStudentAttendance) {
            postFeedback(
                trStatic(
                    "অননুমোদিত প্রবেশ: এই ক্লাসের উপস্থিতি সংরক্ষণের অনুমতি আপনার নেই।",
                    "Unauthorized access: you do not have permission to save attendance for this class."
                ),
                isError = true
            )
            return
        }
        val rows = state.studentRosterRows
        if (rows.isEmpty()) {
            postFeedback(
                trStatic(
                    "এই শ্রেণি ও শাখায় কোনো সক্রিয় শিক্ষার্থী নেই।",
                    "No active students found in this class and section."
                ),
                isError = true
            )
            return
        }

        val session = StudentAttendanceSession(
            schoolCode = profile.schoolCode.ifBlank { "UD-101" },
            academicYear = state.selectedAcademicYear,
            className = state.selectedClassName,
            sectionName = state.selectedSectionName,
            date = state.selectedDate,
            isFinalized = finalize
        )

        val records = rows.map { row ->
            StudentAttendanceRecord(
                id = row.persistedRecord?.id.orEmpty(),
                schoolCode = profile.schoolCode.ifBlank { "UD-101" },
                academicYear = state.selectedAcademicYear,
                className = row.student.className,
                sectionName = row.student.section,
                date = state.selectedDate,
                monthKey = AttendanceDateUtils.currentMonthKey(state.selectedDate),
                studentId = row.student.studentId,
                studentName = row.student.fullName,
                rollNumber = row.student.rollNumber,
                photoUrl = row.student.photoUrl,
                guardianName = row.student.guardianName,
                guardianMobile = row.student.guardianMobile,
                status = row.selectedStatus.name,
                remarks = row.remarks,
                isFinalized = finalize
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, feedbackMessage = null) }
            val result = repository.saveBulkStudentAttendance(
                session = session,
                records = records,
                finalize = finalize,
                actorUid = profile.userId.ifBlank { "actor_${userRole.name}" },
                actorName = profile.fullName.ifBlank { userRole.titleEn },
                actorRole = userRole.name,
                bulkCorrectionReason = bulkCorrectionReason
            )
            _uiState.update { it.copy(isSaving = false) }
            if (result.isSuccess) {
                _draftStatuses.value = emptyMap()
                val notifCount = result.getOrDefault(0)
                val msg = if (finalize) {
                    if (notifCount > 0) {
                        trStatic(
                            "হাজিরা চূড়ান্ত সংরক্ষিত হয়েছে ও $notifCount জন অভিভাবককে অনুপস্থিতি বিজ্ঞপ্তি পাঠানো হয়েছে।",
                            "Attendance finalized and $notifCount guardian absence notification(s) sent."
                        )
                    } else {
                        trStatic(
                            "শ্রেণির হাজিরা চূড়ান্ত হিসেবে সংরক্ষিত হয়েছে।",
                            "Class attendance finalized and saved."
                        )
                    }
                } else {
                    trStatic("শিক্ষার্থী উপস্থিতি সংরক্ষিত হয়েছে।", "Student attendance saved.")
                }
                postFeedback(msg, isError = false)
            } else {
                postFeedback(
                    result.exceptionOrNull()?.message ?: trStatic("উপস্থিতি সংরক্ষণ ব্যর্থ হয়েছে।", "Failed to save attendance."),
                    isError = true
                )
            }
        }
    }

    fun correctStudentAttendance(
        row: StudentRosterAttendanceRow,
        newStatus: StudentAttendanceStatus,
        reason: String
    ) {
        val state = _uiState.value
        if (!state.canMarkStudentAttendance) {
            postFeedback(trStatic("সংশোধনের অনুমতি নেই।", "You do not have permission to edit attendance."), isError = true)
            return
        }
        val persisted = row.persistedRecord ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = repository.correctStudentAttendance(
                record = persisted,
                previousStatus = persisted.resolvedStatus,
                newStatus = newStatus,
                reason = reason,
                actorUid = profile.userId.ifBlank { "actor_${userRole.name}" },
                actorName = profile.fullName.ifBlank { userRole.titleEn },
                actorRole = userRole.name
            )
            _uiState.update { it.copy(isSaving = false) }
            if (result.isSuccess) {
                _draftStatuses.update { it - row.student.studentId }
                postFeedback(
                    trStatic(
                        "${row.student.fullName}-এর হাজিরা সংশোধন ও অডিট লগে সংরক্ষিত হয়েছে।",
                        "${row.student.fullName}'s attendance updated and recorded in audit log."
                    ),
                    isError = false
                )
            } else {
                postFeedback(
                    result.exceptionOrNull()?.message ?: trStatic("সংশোধন ব্যর্থ হয়েছে।", "Failed to update attendance."),
                    isError = true
                )
            }
        }
    }

    fun recordTeacherAttendance(
        teacher: TeacherRecord,
        status: PersonnelAttendanceStatus,
        attendanceTime: String,
        checkOutTime: String = "",
        remarks: String = "",
        correctionReason: String = ""
    ) {
        val state = _uiState.value
        if (!state.canManageTeacherAttendance) {
            postFeedback(
                trStatic(
                    "কেবল স্কুল অ্যাডমিন শিক্ষকের উপস্থিতি পরিচালনা করতে পারবেন।",
                    "Only School Admin can manage teacher attendance."
                ),
                isError = true
            )
            return
        }
        val existing = state.teacherAttendanceRecords.firstOrNull {
            it.teacherId == teacher.teacherId && it.date == state.selectedDate
        }
        val record = TeacherDailyAttendanceRecord(
            id = existing?.id.orEmpty(),
            schoolCode = profile.schoolCode.ifBlank { "UD-101" },
            academicYear = state.selectedAcademicYear,
            date = state.selectedDate,
            monthKey = AttendanceDateUtils.currentMonthKey(state.selectedDate),
            teacherId = teacher.teacherId,
            teacherUserId = existing?.teacherUserId.orEmpty(),
            teacherName = teacher.fullName,
            designation = teacher.designation,
            status = status.name,
            attendanceTime = attendanceTime.ifBlank { timeProvider() },
            checkOutTime = checkOutTime,
            remarks = remarks
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = repository.saveTeacherAttendance(
                record = record,
                previousStatus = existing?.resolvedStatus,
                correctionReason = correctionReason,
                actorUid = profile.userId.ifBlank { "admin" },
                actorName = profile.fullName.ifBlank { "Admin" },
                actorRole = userRole.name
            )
            _uiState.update { it.copy(isSaving = false) }
            if (result.isSuccess) {
                postFeedback(
                    trStatic(
                        "${teacher.fullName}-এর উপস্থিতি (${status.titleBn}) সংরক্ষিত হয়েছে।",
                        "${teacher.fullName}'s attendance (${status.titleEn}) saved."
                    ),
                    isError = false
                )
            } else {
                postFeedback(
                    result.exceptionOrNull()?.message ?: trStatic("শিক্ষক উপস্থিতি সংরক্ষণ ব্যর্থ হয়েছে।", "Failed to save teacher attendance."),
                    isError = true
                )
            }
        }
    }

    fun recordStaffAttendance(
        staff: StaffRecord,
        status: PersonnelAttendanceStatus,
        attendanceTime: String,
        remarks: String = "",
        correctionReason: String = ""
    ) {
        val state = _uiState.value
        if (!state.canManageStaffAttendance) {
            postFeedback(
                trStatic(
                    "কেবল স্কুল অ্যাডমিন স্টাফ উপস্থিতি পরিচালনা করতে পারবেন।",
                    "Only School Admin can manage staff attendance."
                ),
                isError = true
            )
            return
        }
        val existing = state.staffAttendanceRecords.firstOrNull {
            it.staffId == staff.staffId && it.date == state.selectedDate
        }
        val record = InstitutionalStaffAttendanceRecord(
            id = existing?.id.orEmpty(),
            schoolCode = profile.schoolCode.ifBlank { "UD-101" },
            academicYear = state.selectedAcademicYear,
            date = state.selectedDate,
            monthKey = AttendanceDateUtils.currentMonthKey(state.selectedDate),
            staffId = staff.staffId,
            staffUserId = existing?.staffUserId.orEmpty(),
            staffName = staff.fullName,
            staffCategory = staff.staffCategory,
            designation = staff.designation,
            department = staff.department,
            status = status.name,
            attendanceTime = attendanceTime.ifBlank { timeProvider() },
            remarks = remarks
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = repository.saveStaffAttendance(
                record = record,
                previousStatus = existing?.resolvedStatus,
                correctionReason = correctionReason,
                actorUid = profile.userId.ifBlank { "admin" },
                actorName = profile.fullName.ifBlank { "Admin" },
                actorRole = userRole.name
            )
            _uiState.update { it.copy(isSaving = false) }
            if (result.isSuccess) {
                postFeedback(
                    trStatic(
                        "${staff.fullName}-এর স্টাফ উপস্থিতি (${status.titleBn}) সংরক্ষিত হয়েছে।",
                        "${staff.fullName}'s staff attendance (${status.titleEn}) saved."
                    ),
                    isError = false
                )
            } else {
                postFeedback(
                    result.exceptionOrNull()?.message ?: trStatic("স্টাফ উপস্থিতি সংরক্ষণ ব্যর্থ হয়েছে।", "Failed to save staff attendance."),
                    isError = true
                )
            }
        }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun postFeedback(message: String, isError: Boolean) {
        _uiState.update { it.copy(feedbackMessage = message, isErrorFeedback = isError) }
    }

    private data class ReferenceBundle(
        val years: List<AcademicYearRecord>,
        val classes: List<ClassRecord>,
        val sections: List<SectionRecord>,
        val students: List<StudentRecord>,
        val teachers: List<TeacherRecord>,
        val staffMembers: List<StaffRecord>,
        val routines: List<RoutineSlotRecord>
    )

    private data class AttendanceBundle(
        val assignedClasses: List<String>,
        val studentRecords: List<StudentAttendanceRecord>,
        val sessions: List<StudentAttendanceSession>,
        val teacherRecords: List<TeacherDailyAttendanceRecord>,
        val staffRecords: List<InstitutionalStaffAttendanceRecord>,
        val auditLogs: List<AttendanceAuditLog>,
        val notifications: List<AttendanceNotificationRecord>
    )

    class Factory(
        private val repository: AttendanceRepository,
        private val userRole: UserRole,
        private val profile: SchoolUserProfile
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AttendanceViewModel(repository, userRole, profile) as T
        }
    }
}
