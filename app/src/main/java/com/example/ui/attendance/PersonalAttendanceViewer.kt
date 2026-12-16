package com.example.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceAnalyticsCalculator
import com.example.model.AttendanceReportPeriod
import com.example.model.PersonnelAttendanceStatus
import com.example.model.StudentAttendanceStatus
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr

@Composable
fun PersonalAttendanceViewer(
    uiState: AttendanceUiState,
    onSelectGuardianChild: (Int) -> Unit,
    onSelectPeriod: (AttendanceReportPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("personal_attendance_viewer_${uiState.userRole.name}"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (uiState.userRole) {
            UserRole.GUARDIAN -> {
                if (uiState.linkedChildren.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = tr("সন্তান নির্বাচন করুন", "Select Child"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.linkedChildren.forEachIndexed { idx, child ->
                                    FilterChip(
                                        selected = uiState.selectedChildIndex == idx,
                                        onClick = { onSelectGuardianChild(idx) },
                                        label = {
                                            Text(
                                                text = "${child.fullName} (${localizeClass(child.className)})",
                                                fontFamily = BengaliFontFamily,
                                                fontSize = 12.5.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                                            selectedLabelColor = UdbhashAccentInk
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("guardian_att_child_chip_$idx")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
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
                                    Text(period.localizedTitle(isBn), fontFamily = BengaliFontFamily, fontSize = 12.5.sp)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("personal_period_${period.name}")
                            )
                        }
                    }
                }

                val filtered = AttendanceAnalyticsCalculator.filterStudentRecordsByPeriod(
                    records = uiState.personalStudentHistory,
                    period = uiState.selectedReportPeriod,
                    anchorDate = uiState.selectedDate,
                    monthKey = uiState.selectedMonthKey
                )
                val present = filtered.count { it.resolvedStatus == StudentAttendanceStatus.PRESENT }
                val absent = filtered.count { it.resolvedStatus == StudentAttendanceStatus.ABSENT }
                val late = filtered.count { it.resolvedStatus == StudentAttendanceStatus.LATE }
                val excused = filtered.count { it.resolvedStatus == StudentAttendanceStatus.EXCUSED }
                val pct = AttendanceAnalyticsCalculator.studentPercentage(present, late, excused, filtered.size)

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val titleName = if (uiState.userRole == UserRole.GUARDIAN) {
                                uiState.selectedGuardianChild?.fullName ?: tr("সন্তানের উপস্থিতি", "Child Attendance")
                            } else {
                                uiState.enrolledStudent?.fullName ?: uiState.profile.fullName
                            }
                            AttendancePercentageBar(
                                title = titleName,
                                subtitle = tr(
                                    "মোট: ${filtered.size} দিন | উপস্থিত: $present | অনুপস্থিত: $absent | বিলম্ব: $late | ছুটি: $excused",
                                    "Total: ${filtered.size} days | Present: $present | Absent: $absent | Late: $late | Excused: $excused"
                                ),
                                percentage = pct,
                                accentColor = UdbhashSuccessGreen
                            )
                        }
                    }
                }

                if (uiState.attendanceNotifications.isNotEmpty()) {
                    item {
                        Text(
                            text = tr(
                                "অনুপস্থিতি ও উপস্থিতি বিজ্ঞপ্তি (${uiState.attendanceNotifications.size})",
                                "Attendance Alerts & Notifications (${uiState.attendanceNotifications.size})"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                    }
                    items(uiState.attendanceNotifications, key = { it.id.ifBlank { it.dedupeKey } }) { notif ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_attendance_notif_${notif.id.ifBlank { notif.dedupeKey }}"),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashDangerBg,
                            border = BorderStroke(1.dp, UdbhashDangerRed.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = UdbhashDangerRed)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(notif.title, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UdbhashNavy)
                                    Text(notif.message, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        AttendanceEmptyCard(
                            icon = Icons.Rounded.EventAvailable,
                            title = tr(
                                "এই সময়কালে কোনো উপস্থিতি রেকর্ড পাওয়া যায়নি",
                                "No attendance records found for this period"
                            ),
                            subtitle = tr(
                                "শ্রেণি শিক্ষক হাজিরা সংরক্ষণ করলে তা এখানে প্রদর্শিত হবে।",
                                "Records will appear here once the class teacher saves attendance."
                            )
                        )
                    }
                } else {
                    items(filtered, key = { it.id.ifBlank { "${it.studentId}_${it.date}" } }) { rec ->
                        val (fg, bg) = AttendanceStatusPalette.colorsForStudent(rec.resolvedStatus)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_stu_record_${rec.date}"),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashPureWhite,
                            border = BorderStroke(1.dp, UdbhashCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(rec.date, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashNavy)
                                    Text(
                                        "${localizeClass(rec.className)} • ${localizeSection(rec.sectionName)}",
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        color = UdbhashSlateText
                                    )
                                }
                                AttendanceStatusPill(
                                    labelBn = rec.resolvedStatus.localizedTitle(isBn),
                                    fgColor = fg,
                                    bgColor = bg
                                )
                            }
                        }
                    }
                }
            }

            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> {
                val recs = uiState.personalTeacherHistory
                val present = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.PRESENT }
                val absent = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.ABSENT }
                val late = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.LATE }
                val leave = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.LEAVE }
                val pct = AttendanceAnalyticsCalculator.personnelPercentage(present, late, recs.size)

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AttendancePercentageBar(
                                title = tr("আমার শিক্ষক উপস্থিতি বিবরণ", "My Teacher Attendance Summary"),
                                subtitle = tr(
                                    "মোট: ${recs.size} দিন | উপস্থিত: $present | অনুপস্থিত: $absent | বিলম্ব: $late | ছুটি: $leave",
                                    "Total: ${recs.size} days | Present: $present | Absent: $absent | Late: $late | Leave: $leave"
                                ),
                                percentage = pct,
                                accentColor = UdbhashAccentInk
                            )
                        }
                    }
                }

                if (recs.isEmpty()) {
                    item {
                        AttendanceEmptyCard(
                            icon = Icons.Rounded.EventAvailable,
                            title = tr("কোনো শিক্ষক উপস্থিতি রেকর্ড পাওয়া যায়নি", "No teacher attendance records found"),
                            subtitle = tr(
                                "প্রশাসন কর্তৃক দৈনিক শিক্ষক উপস্থিতি নথিভুক্ত হলে এখানে দেখতে পারবেন।",
                                "Once administration records daily teacher attendance, you can view it here."
                            )
                        )
                    }
                } else {
                    items(recs, key = { it.id.ifBlank { "${it.teacherId}_${it.date}" } }) { rec ->
                        val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(rec.resolvedStatus)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashPureWhite,
                            border = BorderStroke(1.dp, UdbhashCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(rec.date, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashNavy)
                                    Text(
                                        tr("সময়: ${rec.attendanceTime}", "Time: ${rec.attendanceTime}"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        color = UdbhashSlateText
                                    )
                                }
                                AttendanceStatusPill(
                                    labelBn = rec.resolvedStatus.localizedTitle(isBn),
                                    fgColor = fg,
                                    bgColor = bg
                                )
                            }
                        }
                    }
                }
            }

            UserRole.STAFF -> {
                val recs = uiState.personalStaffHistory
                val present = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.PRESENT }
                val absent = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.ABSENT }
                val late = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.LATE }
                val leave = recs.count { it.resolvedStatus == PersonnelAttendanceStatus.LEAVE }
                val pct = AttendanceAnalyticsCalculator.personnelPercentage(present, late, recs.size)

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AttendancePercentageBar(
                                title = tr("আমার প্রাতিষ্ঠানিক স্টাফ উপস্থিতি", "My Institutional Staff Attendance"),
                                subtitle = tr(
                                    "মোট: ${recs.size} দিন | উপস্থিত: $present | অনুপস্থিত: $absent | বিলম্ব: $late | ছুটি: $leave",
                                    "Total: ${recs.size} days | Present: $present | Absent: $absent | Late: $late | Leave: $leave"
                                ),
                                percentage = pct,
                                accentColor = UdbhashCyan
                            )
                        }
                    }
                }

                if (recs.isEmpty()) {
                    item {
                        AttendanceEmptyCard(
                            icon = Icons.Rounded.EventAvailable,
                            title = tr("প্রাতিষ্ঠানিক স্টাফ উপস্থিতি রেকর্ড নেই", "No institutional staff attendance records"),
                            subtitle = tr(
                                "দৈনিক স্টাফ হাজিরা নথিভুক্ত হলে আপনার মাসিক ইতিহাস এখানে প্রদর্শিত হবে।",
                                "Once daily staff attendance is recorded, your monthly history will appear here."
                            )
                        )
                    }
                } else {
                    items(recs, key = { it.id.ifBlank { "${it.staffId}_${it.date}" } }) { rec ->
                        val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(rec.resolvedStatus)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashPureWhite,
                            border = BorderStroke(1.dp, UdbhashCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(rec.date, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashNavy)
                                    val catTitle = if (isBn) rec.resolvedCategory.titleBn else rec.resolvedCategory.titleEn
                                    Text(
                                        tr("$catTitle • সময়: ${rec.attendanceTime}", "$catTitle • Time: ${rec.attendanceTime}"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        color = UdbhashSlateText
                                    )
                                }
                                AttendanceStatusPill(
                                    labelBn = rec.resolvedStatus.localizedTitle(isBn),
                                    fgColor = fg,
                                    bgColor = bg
                                )
                            }
                        }
                    }
                }
            }

            else -> Unit
        }
    }
}
