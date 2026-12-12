package com.example.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AttendanceRepository
import com.example.data.FirebaseAttendanceRepository
import com.example.model.AttendanceDateUtils
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.auth.BannerTone
import com.example.ui.auth.UdbhashStatusBanner
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.google.firebase.FirebaseApp

@Composable
fun AttendanceDashboardScreen(
    userRole: UserRole,
    profile: SchoolUserProfile,
    viewModel: AttendanceViewModel? = null,
    repository: AttendanceRepository? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedViewModel: AttendanceViewModel = viewModel ?: run {
        val resolvedRepo = remember(context, repository) {
            repository ?: if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
                FirebaseAttendanceRepository(context.applicationContext)
            } else {
                UnconfiguredAttendanceRepository()
            }
        }
        androidx.lifecycle.viewmodel.compose.viewModel(
            key = "attendance_vm_${profile.userId}_${userRole.name}",
            factory = AttendanceViewModel.Factory(resolvedRepo, userRole, profile)
        )
    }

    val uiState by resolvedViewModel.uiState.collectAsStateWithLifecycle()

    val availableTabs = remember(userRole) {
        when (userRole) {
            UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> listOf(
                AttendanceModuleTab.ADMIN_OVERVIEW,
                AttendanceModuleTab.STUDENT_ATTENDANCE,
                AttendanceModuleTab.TEACHER_ATTENDANCE,
                AttendanceModuleTab.STAFF_ATTENDANCE,
                AttendanceModuleTab.REPORTS_AUDIT
            )
            UserRole.TEACHER -> listOf(
                AttendanceModuleTab.STUDENT_ATTENDANCE,
                AttendanceModuleTab.MY_ATTENDANCE,
                AttendanceModuleTab.REPORTS_AUDIT
            )
            UserRole.STUDENT, UserRole.GUARDIAN, UserRole.STAFF -> listOf(
                AttendanceModuleTab.MY_ATTENDANCE
            )
        }
    }

    val isBn = isBengali()

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("attendance_dashboard_root_${userRole.name}")
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr("স্মার্ট উপস্থিতি ব্যবস্থাপনা", "Smart Attendance Management"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "${userRole.titleBn} পোর্টাল • শিক্ষাবর্ষ ${uiState.selectedAcademicYear}",
                        "${userRole.titleEn} Portal • Academic Year ${uiState.selectedAcademicYear}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )

                if (availableTabs.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (tab in availableTabs) {
                            FilterChip(
                                selected = uiState.activeTab == tab,
                                onClick = { resolvedViewModel.selectTab(tab) },
                                label = {
                                    Text(
                                        text = if (isBn) tab.titleBn else tab.titleEn,
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = if (uiState.activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag("attendance_tab_${tab.name}")
                            )
                        }
                    }
                }
            }
        }

        if (uiState.hasPendingLocalSync) {
            AttendanceOfflineSyncBanner(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        uiState.feedbackMessage?.let { msg ->
            UdbhashStatusBanner(
                message = msg,
                tone = if (uiState.isErrorFeedback) BannerTone.ERROR else BannerTone.SUCCESS,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("attendance_feedback_banner")
            )
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("attendance_loading"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = UdbhashRoyalBlue)
            }
        } else {
            when (uiState.activeTab) {
                AttendanceModuleTab.ADMIN_OVERVIEW -> AdminAttendanceOverviewTab(
                    uiState = uiState,
                    onPreviousDay = { resolvedViewModel.shiftSelectedDate(-1) },
                    onNextDay = { resolvedViewModel.shiftSelectedDate(1) },
                    onTodayClick = { resolvedViewModel.selectDate(AttendanceDateUtils.todayDateStr()) },
                    onNavigateTab = resolvedViewModel::selectTab
                )

                AttendanceModuleTab.STUDENT_ATTENDANCE -> StudentAttendanceTab(
                    uiState = uiState,
                    onSelectAcademicYear = resolvedViewModel::selectAcademicYear,
                    onSelectClass = resolvedViewModel::selectClassName,
                    onSelectSection = resolvedViewModel::selectSectionName,
                    onPreviousDay = { resolvedViewModel.shiftSelectedDate(-1) },
                    onNextDay = { resolvedViewModel.shiftSelectedDate(1) },
                    onTodayClick = { resolvedViewModel.selectDate(AttendanceDateUtils.todayDateStr()) },
                    onBulkStatus = resolvedViewModel::applyBulkStudentStatus,
                    onStudentStatusChange = resolvedViewModel::setDraftStudentStatus,
                    onSaveDraft = { resolvedViewModel.saveStudentAttendance(finalize = false) },
                    onFinalizeAndNotify = { resolvedViewModel.saveStudentAttendance(finalize = true) },
                    onCorrectStudent = resolvedViewModel::correctStudentAttendance
                )

                AttendanceModuleTab.TEACHER_ATTENDANCE -> TeacherAttendanceTab(
                    uiState = uiState,
                    onPreviousDay = { resolvedViewModel.shiftSelectedDate(-1) },
                    onNextDay = { resolvedViewModel.shiftSelectedDate(1) },
                    onTodayClick = { resolvedViewModel.selectDate(AttendanceDateUtils.todayDateStr()) },
                    onRecordTeacherAttendance = { teacher, status, time, remarks, reason ->
                        resolvedViewModel.recordTeacherAttendance(
                            teacher = teacher,
                            status = status,
                            attendanceTime = time,
                            remarks = remarks,
                            correctionReason = reason
                        )
                    }
                )

                AttendanceModuleTab.STAFF_ATTENDANCE -> StaffAttendanceTab(
                    uiState = uiState,
                    onSelectCategory = resolvedViewModel::selectStaffCategoryFilter,
                    onPreviousDay = { resolvedViewModel.shiftSelectedDate(-1) },
                    onNextDay = { resolvedViewModel.shiftSelectedDate(1) },
                    onTodayClick = { resolvedViewModel.selectDate(AttendanceDateUtils.todayDateStr()) },
                    onRecordStaffAttendance = { staff, status, time, remarks, reason ->
                        resolvedViewModel.recordStaffAttendance(
                            staff = staff,
                            status = status,
                            attendanceTime = time,
                            remarks = remarks,
                            correctionReason = reason
                        )
                    }
                )

                AttendanceModuleTab.REPORTS_AUDIT -> ReportsAndAuditTab(
                    uiState = uiState,
                    onSelectPeriod = resolvedViewModel::selectReportPeriod
                )

                AttendanceModuleTab.MY_ATTENDANCE -> PersonalAttendanceViewer(
                    uiState = uiState,
                    onSelectGuardianChild = resolvedViewModel::selectGuardianChild,
                    onSelectPeriod = resolvedViewModel::selectReportPeriod
                )
            }
        }
    }
}

internal class UnconfiguredAttendanceRepository : AttendanceRepository {
    override fun getAcademicYearsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.AcademicYearRecord>())
    override fun getClassesFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.ClassRecord>())
    override fun getSectionsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.SectionRecord>())
    override fun getStudentsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.StudentRecord>())
    override fun getTeachersFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.TeacherRecord>())
    override fun getStaffMembersFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.StaffRecord>())
    override fun getRoutineSlotsFlow(includeDrafts: Boolean) = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.RoutineSlotRecord>())
    override fun observeStudentAttendance(
        role: UserRole,
        profile: SchoolUserProfile,
        assignedTeacherClasses: List<String>
    ) = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.StudentAttendanceRecord>())
    override fun observeStudentAttendanceSessions(
        role: UserRole,
        assignedTeacherClasses: List<String>
    ) = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.StudentAttendanceSession>())
    override fun observeTeacherAttendance(role: UserRole, profile: SchoolUserProfile) =
        kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.TeacherDailyAttendanceRecord>())
    override fun observeStaffAttendance(role: UserRole, profile: SchoolUserProfile) =
        kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.InstitutionalStaffAttendanceRecord>())
    override fun observeAuditLogs(role: UserRole, assignedTeacherClasses: List<String>) =
        kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.AttendanceAuditLog>())
    override fun observeAttendanceNotifications(role: UserRole, profile: SchoolUserProfile) =
        kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.AttendanceNotificationRecord>())
    override suspend fun saveBulkStudentAttendance(
        session: com.example.model.StudentAttendanceSession,
        records: List<com.example.model.StudentAttendanceRecord>,
        finalize: Boolean,
        actorUid: String,
        actorName: String,
        actorRole: String,
        bulkCorrectionReason: String
    ) = Result.failure<Int>(IllegalStateException("Firebase not initialized"))
    override suspend fun correctStudentAttendance(
        record: com.example.model.StudentAttendanceRecord,
        previousStatus: com.example.model.StudentAttendanceStatus,
        newStatus: com.example.model.StudentAttendanceStatus,
        reason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun saveTeacherAttendance(
        record: com.example.model.TeacherDailyAttendanceRecord,
        previousStatus: com.example.model.PersonnelAttendanceStatus?,
        correctionReason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun saveStaffAttendance(
        record: com.example.model.InstitutionalStaffAttendanceRecord,
        previousStatus: com.example.model.PersonnelAttendanceStatus?,
        correctionReason: String,
        actorUid: String,
        actorName: String,
        actorRole: String
    ) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
}
