package com.example.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceAuditLog
import com.example.model.AttendanceDateUtils
import com.example.model.AttendanceEntityType
import com.example.model.AttendanceReportPeriod
import com.example.model.PersonnelAttendanceStatus
import com.example.model.StaffCategory
import com.example.model.StaffRecord
import com.example.model.StudentAttendanceStatus
import com.example.model.TeacherRecord
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun TeacherAttendanceTab(
    uiState: AttendanceUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    onRecordTeacherAttendance: (TeacherRecord, PersonnelAttendanceStatus, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dialogTarget by remember { mutableStateOf<Pair<TeacherRecord, TeacherMonthlySummaryRow>?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("teacher_attendance_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AttendanceDateNavigator(
                selectedDate = uiState.selectedDate,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                onTodayClick = onTodayClick
            )
        }

        item {
            val summary = uiState.adminOverview.teacherSummary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val monthDisp = AttendanceDateUtils.monthDisplay(uiState.selectedMonthKey, isBengali())
                    Text(
                        text = tr(
                            "দৈনিক ও মাসিক শিক্ষক উপস্থিতি ($monthDisp)",
                            "Daily & Monthly Teacher Attendance ($monthDisp)"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "মোট শিক্ষক: ${summary.totalEnrolled} • আজ উপস্থিত: ${summary.presentCount} • অনুপস্থিত: ${summary.absentCount} • বিলম্ব: ${summary.lateCount} • ছুটি: ${summary.leaveCount}",
                            "Total Teachers: ${summary.totalEnrolled} • Present: ${summary.presentCount} • Absent: ${summary.absentCount} • Late: ${summary.lateCount} • Leave: ${summary.leaveCount}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }

        if (uiState.teacherSummaryRows.isEmpty()) {
            item {
                AttendanceEmptyCard(
                    icon = Icons.Rounded.Badge,
                    title = tr("কোনো সক্রিয় শিক্ষক পাওয়া যায়নি", "No active teachers found"),
                    subtitle = tr(
                        "শিক্ষক ব্যবস্থাপনা মডিউল থেকে শিক্ষক নিবন্ধন করুন।",
                        "Register teachers from the Teacher Management module."
                    )
                )
            }
        } else {
            items(uiState.teacherSummaryRows, key = { it.teacherId }) { row ->
                val teacherRecord = uiState.teachers.firstOrNull { it.teacherId == row.teacherId }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_attendance_row_${row.teacherId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = row.teacherName,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = UdbhashNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${row.teacherId} • ${row.designation}",
                                    fontFamily = BrandDisplayFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }

                            val isBn = isBengali()
                            row.todayRecord?.let { todayRec ->
                                val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(todayRec.resolvedStatus)
                                AttendanceStatusPill(
                                    labelBn = "${todayRec.resolvedStatus.localizedTitle(isBn)} (${todayRec.attendanceTime})",
                                    fgColor = fg,
                                    bgColor = bg
                                )
                            } ?: AttendanceStatusPill(
                                labelBn = tr("চিহ্নিত নয়", "Not Marked"),
                                fgColor = UdbhashWarningAmber,
                                bgColor = UdbhashSoftSurface
                            )
                        }

                        AttendancePercentageBar(
                            title = tr("মাসিক সারসংক্ষেপ", "Monthly Summary"),
                            subtitle = tr(
                                "উপস্থিত: ${row.presentDays} | অনুপস্থিত: ${row.absentDays} | বিলম্ব: ${row.lateDays} | ছুটি: ${row.leaveDays}",
                                "Present: ${row.presentDays} | Absent: ${row.absentDays} | Late: ${row.lateDays} | Leave: ${row.leaveDays}"
                            ),
                            percentage = row.percentage,
                            accentColor = UdbhashAccentInk
                        )

                        if (uiState.canManageTeacherAttendance && teacherRecord != null) {
                            val isBn = isBengali()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (status in PersonnelAttendanceStatus.entries) {
                                    val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(status)
                                    val isCurrent = row.todayRecord?.resolvedStatus == status
                                    SelectableStatusChip(
                                        label = status.localizedTitle(isBn),
                                        selected = isCurrent,
                                        fgColor = fg,
                                        bgColor = bg,
                                        onClick = {
                                            if (row.todayRecord != null && !isCurrent) {
                                                dialogTarget = teacherRecord to row
                                            } else {
                                                onRecordTeacherAttendance(
                                                    teacherRecord,
                                                    status,
                                                    AttendanceDateUtils.currentTimeStr(),
                                                    "",
                                                    ""
                                                )
                                            }
                                        },
                                        testTag = "tea_status_${row.teacherId}_${status.name}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            TextButton(
                                onClick = { dialogTarget = teacherRecord to row },
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .heightIn(min = 48.dp)
                                    .testTag("tea_time_edit_${row.teacherId}")
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    tr("সময় ও সংশোধন নোট লিখুন", "Edit Time & Reason"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    dialogTarget?.let { (teacher, summaryRow) ->
        PersonnelCorrectionDialog(
            personName = teacher.fullName,
            currentStatus = summaryRow.todayRecord?.resolvedStatus,
            currentTime = summaryRow.todayRecord?.attendanceTime.orEmpty(),
            onDismiss = { dialogTarget = null },
            onConfirm = { newStatus, timeStr, remarks, reason ->
                onRecordTeacherAttendance(teacher, newStatus, timeStr, remarks, reason)
                dialogTarget = null
            }
        )
    }
}

@Composable
fun StaffAttendanceTab(
    uiState: AttendanceUiState,
    onSelectCategory: (StaffCategory?) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    onRecordStaffAttendance: (StaffRecord, PersonnelAttendanceStatus, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dialogTarget by remember { mutableStateOf<Pair<StaffRecord, StaffMonthlySummaryRow>?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("staff_attendance_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AttendanceDateNavigator(
                selectedDate = uiState.selectedDate,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                onTodayClick = onTodayClick
            )
        }

        // All 7 Staff Categories Filter
        item {
            val isBn = isBengali()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("স্টাফ ক্যাটাগরি অনুযায়ী ফিল্টার", "Filter by Staff Category"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedStaffCategoryFilter == null,
                        onClick = { onSelectCategory(null) },
                        label = {
                            Text(
                                tr("সকল স্টাফ", "All Staff"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashCyan.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("staff_cat_filter_ALL")
                    )
                    for (cat in StaffCategory.entries) {
                        FilterChip(
                            selected = uiState.selectedStaffCategoryFilter == cat,
                            onClick = { onSelectCategory(cat) },
                            label = {
                                Text(
                                    if (isBn) cat.titleBn else cat.titleEn,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                                selectedLabelColor = UdbhashAccentInk
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("staff_cat_filter_${cat.name}")
                        )
                    }
                }
            }
        }

        item {
            val summary = uiState.adminOverview.staffSummary
            val monthDisp = AttendanceDateUtils.monthDisplay(uiState.selectedMonthKey, isBengali())
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr(
                            "দৈনিক ও মাসিক স্টাফ রিপোর্ট ($monthDisp)",
                            "Daily & Monthly Staff Report ($monthDisp)"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "মোট স্টাফ: ${summary.totalEnrolled} • আজ উপস্থিত: ${summary.presentCount} • অনুপস্থিত: ${summary.absentCount} • বিলম্ব: ${summary.lateCount} • ছুটি: ${summary.leaveCount}",
                            "Total Staff: ${summary.totalEnrolled} • Present: ${summary.presentCount} • Absent: ${summary.absentCount} • Late: ${summary.lateCount} • Leave: ${summary.leaveCount}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }

        if (uiState.staffSummaryRows.isEmpty()) {
            item {
                AttendanceEmptyCard(
                    icon = Icons.Rounded.Groups,
                    title = tr("এই ক্যাটাগরিতে কোনো স্টাফ পাওয়া যায়নি", "No staff found in this category"),
                    subtitle = tr(
                        "স্টাফ ব্যবস্থাপনা মডিউল থেকে স্টাফ সদস্য যোগ করুন।",
                        "Add staff members from the Staff Management module."
                    )
                )
            }
        } else {
            items(uiState.staffSummaryRows, key = { it.staffId }) { row ->
                val staffRecord = uiState.staffMembers.firstOrNull { it.staffId == row.staffId }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_attendance_row_${row.staffId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isBn = isBengali()
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = row.staffName,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = UdbhashNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${row.staffId} • ${if (isBn) row.category.titleBn else row.category.titleEn} • ${row.department}",
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }

                            row.todayRecord?.let { todayRec ->
                                val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(todayRec.resolvedStatus)
                                AttendanceStatusPill(
                                    labelBn = "${todayRec.resolvedStatus.localizedTitle(isBn)} (${todayRec.attendanceTime})",
                                    fgColor = fg,
                                    bgColor = bg
                                )
                            } ?: AttendanceStatusPill(
                                labelBn = tr("চিহ্নিত নয়", "Not Marked"),
                                fgColor = UdbhashWarningAmber,
                                bgColor = UdbhashSoftSurface
                            )
                        }

                        AttendancePercentageBar(
                            title = tr("মাসিক উপস্থিতি হার", "Monthly Attendance Rate"),
                            subtitle = tr(
                                "উপস্থিত: ${row.presentDays} | অনুপস্থিত: ${row.absentDays} | বিলম্ব: ${row.lateDays} | ছুটি: ${row.leaveDays}",
                                "Present: ${row.presentDays} | Absent: ${row.absentDays} | Late: ${row.lateDays} | Leave: ${row.leaveDays}"
                            ),
                            percentage = row.percentage,
                            accentColor = UdbhashCyan
                        )

                        if (uiState.canManageStaffAttendance && staffRecord != null) {
                            val isBn = isBengali()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (status in PersonnelAttendanceStatus.entries) {
                                    val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(status)
                                    val isCurrent = row.todayRecord?.resolvedStatus == status
                                    SelectableStatusChip(
                                        label = status.localizedTitle(isBn),
                                        selected = isCurrent,
                                        fgColor = fg,
                                        bgColor = bg,
                                        onClick = {
                                            if (row.todayRecord != null && !isCurrent) {
                                                dialogTarget = staffRecord to row
                                            } else {
                                                onRecordStaffAttendance(
                                                    staffRecord,
                                                    status,
                                                    AttendanceDateUtils.currentTimeStr(),
                                                    "",
                                                    ""
                                                )
                                            }
                                        },
                                        testTag = "stf_status_${row.staffId}_${status.name}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            TextButton(
                                onClick = { dialogTarget = staffRecord to row },
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .heightIn(min = 48.dp)
                                    .testTag("stf_time_edit_${row.staffId}")
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    tr("সময় ও সংশোধন নোট লিখুন", "Edit Time & Reason"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    dialogTarget?.let { (staff, summaryRow) ->
        PersonnelCorrectionDialog(
            personName = staff.fullName,
            currentStatus = summaryRow.todayRecord?.resolvedStatus,
            currentTime = summaryRow.todayRecord?.attendanceTime.orEmpty(),
            onDismiss = { dialogTarget = null },
            onConfirm = { newStatus, timeStr, remarks, reason ->
                onRecordStaffAttendance(staff, newStatus, timeStr, remarks, reason)
                dialogTarget = null
            }
        )
    }
}

@Composable
fun ReportsAndAuditTab(
    uiState: AttendanceUiState,
    onSelectPeriod: (AttendanceReportPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reports_audit_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr(
                    "উপস্থিতি প্রতিবেদন ও সংশোধন অডিট লগ",
                    "Attendance Reports & Correction Audit Log"
                ),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = UdbhashNavy
            )
        }

        item {
            val isBn = isBengali()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (period in AttendanceReportPeriod.entries) {
                    FilterChip(
                        selected = uiState.selectedReportPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        label = {
                            Text(
                                text = period.localizedTitle(isBn),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                            selectedLabelColor = UdbhashAccentInk
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("report_period_${period.name}")
                    )
                }
            }
        }

        item {
            val clsDisp = localizeClass(uiState.selectedClassName)
            val secDisp = localizeSection(uiState.selectedSectionName)
            Text(
                text = tr(
                    "শিক্ষার্থীভিত্তিক রিপোর্ট ($clsDisp - $secDisp)",
                    "Student-wise Report ($clsDisp - $secDisp)"
                ),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UdbhashNavy
            )
        }

        if (uiState.studentSummaries.isEmpty()) {
            item {
                AttendanceEmptyCard(
                    icon = Icons.Rounded.History,
                    title = tr("রিপোর্টের জন্য শিক্ষার্থী রেকর্ড নেই", "No student records for reports"),
                    subtitle = tr(
                        "উপস্থিতি সংরক্ষণের পর এখানে শ্রেণি ও শিক্ষার্থীভিত্তিক শতকরা হার প্রদর্শিত হবে।",
                        "Class and student attendance percentages will appear here once attendance is saved."
                    )
                )
            }
        } else {
            items(uiState.studentSummaries, key = { it.studentId }) { stu ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_report_card_${stu.studentId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AttendancePercentageBar(
                            title = tr(
                                "রোল ${stu.rollNumber} • ${stu.studentName}",
                                "Roll ${stu.rollNumber} • ${stu.studentName}"
                            ),
                            subtitle = tr(
                                "মোট দিন: ${stu.totalDays} | উপস্থিত: ${stu.presentDays} | অনুপস্থিত: ${stu.absentDays} | বিলম্ব: ${stu.lateDays} | ছুটি: ${stu.excusedDays}",
                                "Total Days: ${stu.totalDays} | Present: ${stu.presentDays} | Absent: ${stu.absentDays} | Late: ${stu.lateDays} | Excused: ${stu.excusedDays}"
                            ),
                            percentage = stu.attendancePercentage,
                            accentColor = if (stu.attendancePercentage >= 75.0) UdbhashSuccessGreen else UdbhashWarningAmber
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = tr(
                    "সংশোধন অডিট ইতিহাস (${uiState.auditLogs.size})",
                    "Correction Audit History (${uiState.auditLogs.size})"
                ),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UdbhashNavy,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (uiState.auditLogs.isEmpty()) {
            item {
                AttendanceEmptyCard(
                    icon = Icons.Rounded.History,
                    title = tr("কোনো সংশোধন অডিট লগ নেই", "No correction audit logs"),
                    subtitle = tr(
                        "সংরক্ষিত উপস্থিতি সংশোধন করলে তা স্বয়ংক্রিয়ভাবে এখানে অডিট ট্রেইল হিসেবে যুক্ত হবে।",
                        "Edits to saved attendance automatically appear here as an audit trail."
                    )
                )
            }
        } else {
            items(uiState.auditLogs, key = { it.id.ifBlank { "${it.recordId}_${it.newStatus}_${it.reason}" } }) { log ->
                AuditLogCard(log = log)
            }
        }
    }
}

private fun localizeAuditStatus(entityType: AttendanceEntityType, raw: String, isBn: Boolean): String {
    return when (entityType) {
        AttendanceEntityType.STUDENT -> StudentAttendanceStatus.entries
            .firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
            ?.localizedTitle(isBn) ?: raw
        else -> PersonnelAttendanceStatus.entries
            .firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
            ?.localizedTitle(isBn) ?: raw
    }
}

@Composable
private fun AuditLogCard(log: AttendanceAuditLog) {
    val isBn = isBengali()
    val prevDisp = localizeAuditStatus(log.resolvedEntityType, log.previousStatus, isBn)
    val newDisp = localizeAuditStatus(log.resolvedEntityType, log.newStatus, isBn)
    val actorRole = UserRole.fromRaw(log.changedByRole)
    val roleLabel = if (isBn) actorRole.titleBn else actorRole.titleEn

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_log_card_${log.id.ifBlank { log.targetPersonId }}"),
        shape = RoundedCornerShape(12.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${log.resolvedEntityType.localizedTitle(isBn)}: ${log.targetPersonName}",
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = UdbhashNavy,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = log.date,
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashAccentInk
                )
            }
            Text(
                text = tr("পরিবর্তন: $prevDisp → $newDisp", "Changed: $prevDisp → $newDisp"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = UdbhashWarningAmber
            )
            Text(
                text = tr("কারণ: ${log.reason}", "Reason: ${log.reason}"),
                fontFamily = BengaliFontFamily,
                fontSize = 12.5.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr(
                    "সংশোধনকারী: ${log.changedByName} ($roleLabel)",
                    "Updated by: ${log.changedByName} ($roleLabel)"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashSlateText
            )
        }
    }
}
