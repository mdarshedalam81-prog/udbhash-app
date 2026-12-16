package com.example.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceDateUtils
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun AdminAttendanceOverviewTab(
    uiState: AttendanceUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    onNavigateTab: (AttendanceModuleTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val overview = uiState.adminOverview

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_attendance_overview_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
            Text(
                text = tr("শিক্ষার্থী উপস্থিতি সারসংক্ষেপ", "Student Attendance Summary"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OverviewMetricCard(
                    title = tr("মোট শিক্ষার্থী", "Total Enrolled"),
                    value = overview.totalEnrolledStudents.toString(),
                    icon = Icons.Rounded.School,
                    accentColor = UdbhashAccentInk,
                    testTag = "overview_total_students",
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCard(
                    title = tr("আজ উপস্থিত", "Present Today"),
                    value = overview.studentsPresentToday.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = UdbhashSuccessGreen,
                    testTag = "overview_students_present",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OverviewMetricCard(
                    title = tr("আজ অনুপস্থিত", "Absent Today"),
                    value = overview.studentsAbsentToday.toString(),
                    icon = Icons.Rounded.Cancel,
                    accentColor = UdbhashDangerRed,
                    testTag = "overview_students_absent",
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCard(
                    title = tr("বিলম্বে উপস্থিত", "Late Arrivals"),
                    value = overview.studentsLateToday.toString(),
                    icon = Icons.Rounded.Schedule,
                    accentColor = UdbhashWarningAmber,
                    testTag = "overview_students_late",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            PersonnelSummaryCard(
                title = tr("শিক্ষক উপস্থিতি সারসংক্ষেপ", "Teacher Attendance Summary"),
                icon = Icons.Rounded.Badge,
                accentColor = UdbhashAccentInk,
                enrolled = overview.teacherSummary.totalEnrolled,
                present = overview.teacherSummary.presentCount,
                absent = overview.teacherSummary.absentCount,
                late = overview.teacherSummary.lateCount,
                leave = overview.teacherSummary.leaveCount,
                percentage = overview.teacherSummary.attendancePercentage,
                actionLabel = tr("শিক্ষক হাজিরা দেখুন", "View Teachers"),
                onActionClick = { onNavigateTab(AttendanceModuleTab.TEACHER_ATTENDANCE) },
                testTag = "overview_teacher_summary_card"
            )
        }

        item {
            PersonnelSummaryCard(
                title = tr("স্টাফ উপস্থিতি সারসংক্ষেপ", "Staff Attendance Summary"),
                icon = Icons.Rounded.Groups,
                accentColor = UdbhashCyan,
                enrolled = overview.staffSummary.totalEnrolled,
                present = overview.staffSummary.presentCount,
                absent = overview.staffSummary.absentCount,
                late = overview.staffSummary.lateCount,
                leave = overview.staffSummary.leaveCount,
                percentage = overview.staffSummary.attendancePercentage,
                actionLabel = tr("স্টাফ হাজিরা দেখুন", "View Staff"),
                onActionClick = { onNavigateTab(AttendanceModuleTab.STAFF_ATTENDANCE) },
                testTag = "overview_staff_summary_card"
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("overview_classwise_card"),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("শ্রেণিভিত্তিক উপস্থিতি হার", "Class-wise Attendance Rate"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = UdbhashNavy,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        TextButton(
                            onClick = { onNavigateTab(AttendanceModuleTab.STUDENT_ATTENDANCE) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                tr("হাজিরা নিন", "Take Roll"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }

                    if (overview.classSummaries.isEmpty()) {
                        Text(
                            text = tr(
                                "এখনও কোনো শ্রেণির উপস্থিতি ডেটা নেই।",
                                "No class attendance data recorded yet."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    } else {
                        for (cls in overview.classSummaries) {
                            AttendancePercentageBar(
                                title = localizeClass(cls.className),
                                subtitle = tr(
                                    "মোট: ${cls.enrolledCount} | উপস্থিত: ${cls.presentCount} | অনুপস্থিত: ${cls.absentCount} | বিলম্ব: ${cls.lateCount}",
                                    "Total: ${cls.enrolledCount} | Present: ${cls.presentCount} | Absent: ${cls.absentCount} | Late: ${cls.lateCount}"
                                ),
                                percentage = cls.attendancePercentage,
                                accentColor = if (cls.attendancePercentage >= 75.0) UdbhashSuccessGreen else UdbhashAccentInk
                            )
                        }
                    }
                }
            }
        }

        item {
            MonthlyAttendanceTrendCard(trends = overview.monthlyTrends)
        }
    }
}

@Composable
private fun OverviewMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                fontFamily = BrandDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = UdbhashNavy
            )
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = UdbhashSlateText
            )
        }
    }
}

@Composable
private fun PersonnelSummaryCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    enrolled: Int,
    present: Int,
    absent: Int,
    late: Int,
    leave: Int,
    percentage: Double,
    actionLabel: String,
    onActionClick: () -> Unit,
    testTag: String
) {
    val pctFormatted = String.format(Locale.US, "%.1f%%", percentage)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Icon(icon, contentDescription = title, tint = accentColor)
                        Column {
                            Text(
                                text = title,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "তালিকাভুক্ত: $enrolled জন • আজকের হার: $pctFormatted",
                                    "Enrolled: $enrolled • Today's Rate: $pctFormatted"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                    TextButton(
                        onClick = onActionClick,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = UdbhashAccentInk
                        )
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniStatChip(tr("উপস্থিত: $present", "Present: $present"), UdbhashSuccessGreen, Modifier.weight(1f))
                MiniStatChip(tr("অনুপস্থিত: $absent", "Absent: $absent"), UdbhashDangerRed, Modifier.weight(1f))
                MiniStatChip(tr("বিলম্ব: $late", "Late: $late"), UdbhashWarningAmber, Modifier.weight(1f))
                MiniStatChip(tr("ছুটি: $leave", "Leave: $leave"), UdbhashAccentInk, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        )
    }
}
