package com.example.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import com.example.model.StudentAttendanceStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashAccentInk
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
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr

@Composable
fun StudentAttendanceTab(
    uiState: AttendanceUiState,
    onSelectAcademicYear: (String) -> Unit,
    onSelectClass: (String) -> Unit,
    onSelectSection: (String) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    onBulkStatus: (StudentAttendanceStatus) -> Unit,
    onStudentStatusChange: (String, StudentAttendanceStatus) -> Unit,
    onSaveDraft: () -> Unit,
    onFinalizeAndNotify: () -> Unit,
    onCorrectStudent: (StudentRosterAttendanceRow, StudentAttendanceStatus, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var correctingRow by remember { mutableStateOf<StudentRosterAttendanceRow?>(null) }

    val yearOptions = remember(uiState.academicYears) {
        uiState.academicYears.map { it.yearName }.filter { it.isNotBlank() }.distinct().ifEmpty { listOf("2026") }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_attendance_tab"),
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

        // Academic Year, Class & Section Selectors
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(
                            "শিক্ষাবর্ষ, শ্রেণি ও শাখা নির্বাচন করুন",
                            "Select Academic Year, Class & Section"
                        ),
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
                        for (yr in yearOptions) {
                            FilterChip(
                                selected = uiState.selectedAcademicYear == yr,
                                onClick = { onSelectAcademicYear(yr) },
                                label = { Text(yr, fontFamily = BrandDisplayFontFamily, fontSize = 12.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                                    selectedLabelColor = UdbhashAccentInk
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("student_year_chip_$yr")
                            )
                        }
                    }

                    if (uiState.availableClassOptions.isEmpty()) {
                        Text(
                            text = if (uiState.isTeacher) {
                                tr(
                                    "আপনার প্রোফাইলে এখনও কোনো শ্রেণি বরাদ্দ করা হয়নি।",
                                    "No classes have been assigned to your profile yet."
                                )
                            } else {
                                tr("কোনো শ্রেণি পাওয়া যায়নি।", "No classes found.")
                            },
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashWarningAmber
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (cls in uiState.availableClassOptions) {
                                FilterChip(
                                    selected = uiState.selectedClassName == cls,
                                    onClick = { onSelectClass(cls) },
                                    label = { Text(localizeClass(cls), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = UdbhashCyan.copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("student_class_chip_$cls")
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (sec in uiState.availableSectionOptions) {
                            FilterChip(
                                selected = uiState.selectedSectionName == sec,
                                onClick = { onSelectSection(sec) },
                                label = { Text(localizeSection(sec), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                                    selectedLabelColor = UdbhashAccentInk
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("student_section_chip_$sec")
                            )
                        }
                    }
                }
            }
        }

        // Session Status & Bulk Actions
        if (uiState.studentRosterRows.isNotEmpty() && uiState.canMarkStudentAttendance) {
            item {
                val presentCnt = uiState.studentRosterRows.count { it.selectedStatus == StudentAttendanceStatus.PRESENT }
                val absentCnt = uiState.studentRosterRows.count { it.selectedStatus == StudentAttendanceStatus.ABSENT }
                val lateCnt = uiState.studentRosterRows.count { it.selectedStatus == StudentAttendanceStatus.LATE }
                val excusedCnt = uiState.studentRosterRows.count { it.selectedStatus == StudentAttendanceStatus.EXCUSED }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (uiState.isCurrentSessionFinalized) UdbhashSuccessBg else UdbhashSoftSurface,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.isCurrentSessionFinalized) UdbhashSuccessGreen.copy(alpha = 0.4f) else UdbhashCardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isCurrentSessionFinalized) Icons.Rounded.Lock else Icons.Rounded.DoneAll,
                                    contentDescription = null,
                                    tint = if (uiState.isCurrentSessionFinalized) UdbhashSuccessGreen else UdbhashAccentInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (uiState.isCurrentSessionFinalized) {
                                        tr(
                                            "হাজিরা চূড়ান্ত ও অভিভাবক অবহিত",
                                            "Finalized & Guardians Alerted"
                                        )
                                    } else {
                                        tr("বাল্ক মার্কিং ও খসড়া", "Bulk Marking & Draft Mode")
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = UdbhashNavy,
                                    modifier = Modifier.testTag("student_session_status_label")
                                )
                            }
                        }

                        Text(
                            text = tr(
                                "মোট: ${uiState.studentRosterRows.size} | উপস্থিত: $presentCnt | অনুপস্থিত: $absentCnt | বিলম্ব: $lateCnt | ছুটি: $excusedCnt",
                                "Total: ${uiState.studentRosterRows.size} | Present: $presentCnt | Absent: $absentCnt | Late: $lateCnt | Excused: $excusedCnt"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onBulkStatus(StudentAttendanceStatus.PRESENT) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bulk_mark_present_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(tr("সবাই উপস্থিত", "All Present"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp)
                            }
                            OutlinedButton(
                                onClick = { onBulkStatus(StudentAttendanceStatus.ABSENT) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bulk_mark_absent_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(tr("সবাই অনুপস্থিত", "All Absent"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp)
                            }
                            OutlinedButton(
                                onClick = { onBulkStatus(StudentAttendanceStatus.LATE) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bulk_mark_late_btn"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(tr("সবাই বিলম্ব", "All Late"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }

        if (uiState.studentRosterRows.isEmpty()) {
            item {
                AttendanceEmptyCard(
                    icon = Icons.Rounded.School,
                    title = tr(
                        "এই শ্রেণি/শাখায় কোনো শিক্ষার্থী পাওয়া যায়নি",
                        "No students found in this class/section"
                    ),
                    subtitle = tr(
                        "প্রথমে শিক্ষার্থী ব্যবস্থাপনা মডিউল থেকে শিক্ষার্থী যুক্ত করুন অথবা অন্য শ্রেণি নির্বাচন করুন।",
                        "Add students from Student Management first or select another class."
                    )
                )
            }
        } else {
            items(uiState.studentRosterRows, key = { it.student.studentId }) { row ->
                StudentRosterRowCard(
                    row = row,
                    canEdit = uiState.canMarkStudentAttendance,
                    onStatusSelect = { status -> onStudentStatusChange(row.student.studentId, status) },
                    onOpenCorrection = { correctingRow = row }
                )
            }

            if (uiState.canMarkStudentAttendance) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSaveDraft,
                            enabled = !uiState.isSaving,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("save_student_attendance_draft_btn")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "হাজিরা সংরক্ষণ করুন (অভিভাবক নোটিফিকেশন ছাড়া)",
                                    "Save Draft (Without Guardian Alert)"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                        }

                        Button(
                            onClick = onFinalizeAndNotify,
                            enabled = !uiState.isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("finalize_student_attendance_btn")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    "চূড়ান্ত করুন ও অনুপস্থিতির অভিভাবক নোটিফিকেশন পাঠান",
                                    "Finalize & Send Guardian Absence Alerts"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    }

    correctingRow?.let { row ->
        val current = row.persistedRecord?.resolvedStatus ?: row.selectedStatus
        StudentCorrectionDialog(
            studentName = row.student.fullName,
            currentStatus = current,
            onDismiss = { correctingRow = null },
            onConfirm = { newStatus, reason ->
                onCorrectStudent(row, newStatus, reason)
                correctingRow = null
            }
        )
    }
}

@Composable
private fun StudentRosterRowCard(
    row: StudentRosterAttendanceRow,
    canEdit: Boolean,
    onStatusSelect: (StudentAttendanceStatus) -> Unit,
    onOpenCorrection: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_attendance_row_${row.student.studentId}"),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (row.student.fullName.isNotBlank()) {
                                Text(
                                    text = row.student.fullName.take(1),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = UdbhashAccentInk
                                )
                            } else {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = UdbhashAccentInk)
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(
                                "রোল ${row.student.rollNumber} • ${row.student.fullName}",
                                "Roll ${row.student.rollNumber} • ${row.student.fullName}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = UdbhashNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr(
                                "আইডি: ${row.student.studentId} • অভিভাবক: ${row.student.guardianMobile}",
                                "ID: ${row.student.studentId} • Guardian: ${row.student.guardianMobile}"
                            ),
                            fontFamily = BrandDisplayFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (row.persistedRecord != null && canEdit) {
                    TextButton(
                        onClick = onOpenCorrection,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("correct_student_btn_${row.student.studentId}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = tr("হাজিরা সংশোধন", "Correct Attendance"),
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("সংশোধন", "Edit"), fontFamily = BengaliFontFamily, fontSize = 12.sp)
                    }
                }
            }

            val isBn = isBengali()
            if (canEdit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (status in StudentAttendanceStatus.entries) {
                        val (fg, bg) = AttendanceStatusPalette.colorsForStudent(status)
                        SelectableStatusChip(
                            label = status.localizedTitle(isBn),
                            selected = row.selectedStatus == status,
                            fgColor = fg,
                            bgColor = bg,
                            onClick = { onStatusSelect(status) },
                            testTag = "stu_status_${row.student.studentId}_${status.name}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                val (fg, bg) = AttendanceStatusPalette.colorsForStudent(row.selectedStatus)
                AttendanceStatusPill(labelBn = row.selectedStatus.localizedTitle(isBn), fgColor = fg, bgColor = bg)
            }

            if (row.persistedRecord?.correctionReason?.isNotBlank() == true) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UdbhashWarningBg
                ) {
                    Text(
                        text = tr(
                            "সংশোধন নোট: ${row.persistedRecord.correctionReason}",
                            "Correction Note: ${row.persistedRecord.correctionReason}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashWarningAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
