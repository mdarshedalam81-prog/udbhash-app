package com.example.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AttendanceDateUtils
import com.example.model.MonthlyAttendanceTrendPoint
import com.example.model.PersonnelAttendanceStatus
import com.example.model.StudentAttendanceStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import java.util.Locale

object AttendanceStatusPalette {
    fun colorsForStudent(status: StudentAttendanceStatus): Pair<Color, Color> = when (status) {
        StudentAttendanceStatus.PRESENT -> UdbhashSuccessGreen to UdbhashSuccessBg
        StudentAttendanceStatus.ABSENT -> UdbhashDangerRed to UdbhashDangerBg
        StudentAttendanceStatus.LATE -> UdbhashWarningAmber to UdbhashWarningBg
        StudentAttendanceStatus.EXCUSED -> UdbhashAccentInk to UdbhashSoftSurface
    }

    fun colorsForPersonnel(status: PersonnelAttendanceStatus): Pair<Color, Color> = when (status) {
        PersonnelAttendanceStatus.PRESENT -> UdbhashSuccessGreen to UdbhashSuccessBg
        PersonnelAttendanceStatus.ABSENT -> UdbhashDangerRed to UdbhashDangerBg
        PersonnelAttendanceStatus.LATE -> UdbhashWarningAmber to UdbhashWarningBg
        PersonnelAttendanceStatus.LEAVE -> UdbhashAccentInk to UdbhashSoftSurface
    }
}

@Composable
fun AttendanceStatusPill(
    labelBn: String,
    fgColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = labelBn,
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SelectableStatusChip(
    label: String,
    selected: Boolean,
    fgColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) fgColor else bgColor,
        border = BorderStroke(1.dp, if (selected) fgColor else UdbhashCardBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (selected) UdbhashWhiteText else fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AttendanceDateNavigator(
    selectedDate: String,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousDay,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("attendance_prev_date_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = tr("আগের দিন", "Previous Day"),
                    tint = UdbhashNavy
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = tr("নির্বাচিত তারিখ", "Selected Date"),
                    tint = UdbhashAccentInk,
                    modifier = Modifier.size(16.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedDate,
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.testTag("attendance_selected_date_label")
                    )
                    Text(
                        text = AttendanceDateUtils.monthDisplay(
                            AttendanceDateUtils.currentMonthKey(selectedDate),
                            isBengali()
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onTodayClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("attendance_today_btn")
                ) {
                    Text(
                        text = tr("আজ", "Today"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = UdbhashAccentInk
                    )
                }
                IconButton(
                    onClick = onNextDay,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("attendance_next_date_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = tr("পরের দিন", "Next Day"),
                        tint = UdbhashNavy
                    )
                }
            }
        }
    }
}

@Composable
fun AttendanceOfflineSyncBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("attendance_offline_sync_banner"),
        shape = RoundedCornerShape(12.dp),
        color = UdbhashWarningBg,
        border = BorderStroke(1.dp, UdbhashWarningAmber.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = tr("অফলাইন সিঙ্ক বাকি", "Offline sync pending"),
                tint = UdbhashWarningAmber,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = tr(
                    "অফলাইন মোডে সংরক্ষিত — ইন্টারনেট সংযোগ পেলে স্বয়ংক্রিয়ভাবে সিঙ্ক হবে।",
                    "Saved offline — will sync automatically when internet connection returns."
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashNavy
            )
        }
    }
}

@Composable
fun AttendancePercentageBar(
    title: String,
    subtitle: String,
    percentage: Double,
    accentColor: Color = UdbhashAccentInk,
    modifier: Modifier = Modifier
) {
    val progress = (percentage / 100.0).toFloat().coerceIn(0f, 1f)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = title,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = subtitle,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
            Text(
                text = String.format(Locale.US, "%.1f%%", percentage),
                fontFamily = BrandDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = accentColor
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = UdbhashSoftSurface
        )
    }
}

@Composable
fun MonthlyAttendanceTrendCard(
    trends: List<MonthlyAttendanceTrendPoint>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("attendance_monthly_trends_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tr("মাসিক উপস্থিতি প্রবণতা", "Monthly Attendance Trends"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
            if (trends.isEmpty()) {
                Text(
                    text = tr(
                        "মাসিক ট্রেন্ড দেখানোর জন্য পর্যাপ্ত উপস্থিতি রেকর্ড এখনও সংরক্ষিত হয়নি।",
                        "Not enough attendance records saved yet to display monthly trends."
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashSlateText
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    for (point in trends) {
                        val heightFraction = (point.percentage / 100.0).toFloat().coerceIn(0.08f, 1f)
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = "${point.percentage.toInt()}%",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = UdbhashAccentInk,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height((76f * heightFraction).dp)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(UdbhashAccentInk)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = point.monthKey.takeLast(2),
                                fontFamily = BrandDisplayFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceEmptyCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = UdbhashAccentInk.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UdbhashNavy,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashMutedText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StudentCorrectionDialog(
    studentName: String,
    currentStatus: StudentAttendanceStatus,
    onDismiss: () -> Unit,
    onConfirm: (StudentAttendanceStatus, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(currentStatus) }
    var reason by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val isBn = isBengali()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("student_correction_dialog"),
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = UdbhashAccentInk)
                Text(
                    text = tr("হাজিরা সংশোধন ও অডিট লগ", "Attendance Correction & Audit Log"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = UdbhashNavy
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr(
                        "শিক্ষার্থী: $studentName (পূর্ববর্তী: ${currentStatus.titleBn})",
                        "Student: $studentName (Previous: ${currentStatus.titleEn})"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.5.sp,
                    color = UdbhashSlateText
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (status in StudentAttendanceStatus.entries) {
                        val (fg, bg) = AttendanceStatusPalette.colorsForStudent(status)
                        SelectableStatusChip(
                            label = status.localizedTitle(isBn),
                            selected = selectedStatus == status,
                            fgColor = fg,
                            bgColor = bg,
                            onClick = { selectedStatus = status },
                            testTag = "correction_status_${status.name}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        showError = false
                    },
                    label = {
                        Text(
                            tr("সংশোধনের কারণ (বাধ্যতামূলক)", "Correction Reason (Required)"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.5.sp
                        )
                    },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    isError = showError,
                    singleLine = false,
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("correction_reason_input")
                )
                if (showError) {
                    Text(
                        text = tr(
                            "অডিট লগের জন্য সংশোধনের কারণ লিখুন।",
                            "Please enter a correction reason for the audit log."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashDangerRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (reason.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(selectedStatus, reason.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("correction_confirm_btn")
            ) {
                Text(
                    tr("সংশোধন সংরক্ষণ করুন", "Save Correction"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    tr("বাতিল", "Cancel"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                )
            }
        }
    )
}

@Composable
fun PersonnelCorrectionDialog(
    personName: String,
    currentStatus: PersonnelAttendanceStatus?,
    currentTime: String,
    onDismiss: () -> Unit,
    onConfirm: (PersonnelAttendanceStatus, String, String, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(currentStatus ?: PersonnelAttendanceStatus.PRESENT) }
    var timeInput by remember { mutableStateOf(currentTime.ifBlank { AttendanceDateUtils.currentTimeStr() }) }
    var remarks by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val isBn = isBengali()

    val requiresReason = currentStatus != null && selectedStatus != currentStatus

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("personnel_attendance_dialog"),
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = tr("$personName — উপস্থিতি তথ্য", "$personName — Attendance Info"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (status in PersonnelAttendanceStatus.entries) {
                        val (fg, bg) = AttendanceStatusPalette.colorsForPersonnel(status)
                        SelectableStatusChip(
                            label = status.localizedTitle(isBn),
                            selected = selectedStatus == status,
                            fgColor = fg,
                            bgColor = bg,
                            onClick = { selectedStatus = status },
                            testTag = "personnel_status_${status.name}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = timeInput,
                    onValueChange = { timeInput = it },
                    label = {
                        Text(tr("উপস্থিতির সময়", "Attendance Time"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
                    },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("personnel_time_input")
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = {
                        Text(tr("মন্তব্য (ঐচ্ছিক)", "Remarks (Optional)"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
                    },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )
                if (requiresReason) {
                    OutlinedTextField(
                        value = reason,
                        onValueChange = {
                            reason = it
                            showError = false
                        },
                        label = {
                            Text(
                                tr("সংশোধনের কারণ (বাধ্যতামূলক)", "Correction Reason (Required)"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 13.5.sp
                            )
                        },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        isError = showError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("personnel_correction_reason_input")
                    )
                    if (showError) {
                        Text(
                            text = tr(
                                "অবস্থা পরিবর্তনের কারণ উল্লেখ করুন।",
                                "Please specify the reason for changing status."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashDangerRed
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (requiresReason && reason.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(selectedStatus, timeInput.trim(), remarks.trim(), reason.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("personnel_confirm_btn")
            ) {
                Text(
                    tr("সংরক্ষণ করুন", "Save"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    tr("বাতিল", "Cancel"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp
                )
            }
        }
    )
}
