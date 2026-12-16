package com.example.ui.routine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CalendarEventCategory
import com.example.model.CalendarEventRecord
import com.example.model.RoutineConflictResult
import com.example.model.RoutineSlotRecord
import com.example.model.RoutineStatus
import com.example.model.UdbhashRoutineScheduleConstants
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun RoutineSlotEditorDialog(
    initialSlot: RoutineSlotRecord?,
    uiState: RoutineCalendarUiState,
    onCheckConflict: (RoutineSlotRecord) -> RoutineConflictResult,
    onDismiss: () -> Unit,
    onSave: (RoutineSlotRecord) -> Unit
) {
    val isBn = isBengali()
    val isEditing = initialSlot != null && initialSlot.id.isNotBlank()
    var academicYear by remember(initialSlot) {
        mutableStateOf(initialSlot?.academicYear ?: uiState.selectedAcademicYear)
    }
    var className by remember(initialSlot) {
        mutableStateOf(
            initialSlot?.className ?: uiState.selectedClassName.takeIf { it != "ALL" } ?: "শ্রেণি ১০"
        )
    }
    var sectionName by remember(initialSlot) {
        mutableStateOf(
            initialSlot?.sectionName ?: uiState.selectedSectionName.takeIf { it != "ALL" } ?: "শাখা ক"
        )
    }
    var weekday by remember(initialSlot) {
        mutableStateOf(initialSlot?.weekday ?: UdbhashRoutineScheduleConstants.WEEKDAYS_BN.first())
    }
    var periodName by remember(initialSlot) {
        mutableStateOf(
            initialSlot?.periodName ?: if (isBn) "১ম পিরিয়ড" else "1st Period"
        )
    }
    var periodOrder by remember(initialSlot) {
        mutableIntStateOf(initialSlot?.periodOrder ?: 1)
    }
    var isBreakPeriod by remember(initialSlot) {
        mutableStateOf(initialSlot?.isBreakPeriod ?: false)
    }
    var subjectName by remember(initialSlot) {
        mutableStateOf(initialSlot?.subjectName ?: "")
    }
    var teacherName by remember(initialSlot) {
        mutableStateOf(initialSlot?.teacherName ?: "")
    }
    var teacherId by remember(initialSlot) {
        mutableStateOf(initialSlot?.teacherId ?: "")
    }
    var startTime by remember(initialSlot) {
        mutableStateOf(initialSlot?.startTime ?: "09:00 AM")
    }
    var endTime by remember(initialSlot) {
        mutableStateOf(initialSlot?.endTime ?: "09:45 AM")
    }
    var roomNumber by remember(initialSlot) {
        mutableStateOf(initialSlot?.roomNumber ?: "")
    }
    var publishImmediately by remember(initialSlot) {
        mutableStateOf(initialSlot?.resolvedStatus != RoutineStatus.DRAFT)
    }

    val candidateSlot = RoutineSlotRecord(
        id = initialSlot?.id ?: "",
        schoolCode = uiState.profile.schoolCode.ifBlank { "UD-101" },
        academicYear = academicYear,
        className = className,
        sectionName = sectionName,
        weekday = weekday,
        periodOrder = periodOrder,
        periodName = periodName,
        subjectName = if (isBreakPeriod && subjectName.isBlank()) "টিফিন বিরতি" else subjectName,
        teacherId = teacherId,
        teacherName = if (isBreakPeriod) "" else teacherName,
        startTime = startTime,
        endTime = endTime,
        roomNumber = roomNumber,
        isBreakPeriod = isBreakPeriod,
        status = if (publishImmediately) RoutineStatus.PUBLISHED.name else RoutineStatus.DRAFT.name
    )

    var conflictResult by remember { mutableStateOf(RoutineConflictResult()) }
    LaunchedEffect(
        academicYear,
        className,
        sectionName,
        weekday,
        periodName,
        teacherId,
        teacherName,
        startTime,
        endTime,
        roomNumber,
        isBreakPeriod
    ) {
        conflictResult = onCheckConflict(candidateSlot)
    }

    val availableSubjects = remember(uiState.subjects, className) {
        uiState.subjects.filter { it.className.equals(className, ignoreCase = true) }
            .ifEmpty { uiState.subjects }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Rounded.Edit else Icons.Rounded.Add,
                    contentDescription = null,
                    tint = UdbhashAccentInk
                )
                Text(
                    text = if (isEditing) tr("রুটিন স্লট সম্পাদনা", "Edit Routine Slot") else tr("নতুন ক্লাস রুটিন স্লট", "New Class Routine Slot"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = UdbhashNavy
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .testTag("routine_slot_editor_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (conflictResult.hasConflict) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("routine_conflict_alert"),
                        shape = RoundedCornerShape(10.dp),
                        color = UdbhashDangerBg,
                        border = BorderStroke(1.dp, UdbhashDangerRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = "Schedule conflict warning",
                                tint = UdbhashDangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = conflictResult.allMessages.joinToString("\n"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashDangerRed
                            )
                        }
                    }
                }

                // Weekday selection chips
                Text(
                    text = tr("বার নির্বাচন করুন", "Select Weekday"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UdbhashRoutineScheduleConstants.WEEKDAYS_BN.forEach { day ->
                        FilterChip(
                            selected = weekday == day,
                            onClick = { weekday = day },
                            label = {
                                Text(
                                    UdbhashRoutineScheduleConstants.localizeWeekday(day, isBn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                                selectedLabelColor = UdbhashAccentInk
                            ),
                            modifier = Modifier.testTag("editor_weekday_$day")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        label = { Text(tr("শিক্ষাবর্ষ", "Academic Year"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(0.42f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_academic_year_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text(tr("শ্রেণি", "Class"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(0.58f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_class_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = sectionName,
                        onValueChange = { sectionName = it },
                        label = { Text(tr("শাখা", "Section"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_section_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = periodName,
                        onValueChange = { periodName = it },
                        label = { Text(tr("পিরিয়ড", "Period"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_period_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Period suggestions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UdbhashRoutineScheduleConstants.PERIOD_SUGGESTIONS_BN.forEachIndexed { idx, label ->
                        val displayPeriod = UdbhashRoutineScheduleConstants.localizePeriod(label, isBn)
                        FilterChip(
                            selected = periodName == label || periodName == displayPeriod,
                            onClick = {
                                periodName = label
                                periodOrder = idx + 1
                                if (label.contains("বিরতি")) {
                                    isBreakPeriod = true
                                    subjectName = if (isBn) "টিফিন বিরতি" else "Tiffin Break"
                                    startTime = "11:15 AM"
                                    endTime = "11:45 AM"
                                }
                            },
                            label = { Text(displayPeriod, fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                // Break Period Toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("বিরতি / টিফিন পিরিয়ড", "Break / Tiffin Period"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr("সক্রিয় করলে শিক্ষকের প্রয়োজন হবে না", "No teacher assignment needed when enabled"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                        Switch(
                            checked = isBreakPeriod,
                            onCheckedChange = { checked ->
                                isBreakPeriod = checked
                                if (checked && subjectName.isBlank()) {
                                    subjectName = if (isBn) "টিফিন বিরতি" else "Tiffin Break"
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = UdbhashPureWhite,
                                checkedTrackColor = UdbhashCyan
                            ),
                            modifier = Modifier.testTag("editor_break_switch")
                        )
                    }
                }

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = {
                        Text(
                            text = if (isBreakPeriod) tr("বিরতির নাম", "Break Label") else tr("বিষয়ের নাম", "Subject Name"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp
                        )
                    },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("editor_subject_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                if (!isBreakPeriod && availableSubjects.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableSubjects.forEach { subj ->
                            val subName = subj.localizedSubjectName(isBn)
                            FilterChip(
                                selected = subjectName.equals(subj.subjectNameBn, ignoreCase = true) ||
                                    subjectName.equals(subj.subjectNameEn, ignoreCase = true),
                                onClick = {
                                    subjectName = subName
                                    if (subj.assignedTeacherName.isNotBlank() && teacherName.isBlank()) {
                                        teacherName = subj.assignedTeacherName
                                    }
                                },
                                label = { Text(subName, fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                if (!isBreakPeriod) {
                    OutlinedTextField(
                        value = teacherName,
                        onValueChange = {
                            teacherName = it
                            teacherId = ""
                        },
                        label = { Text(tr("নির্ধারিত শিক্ষক", "Assigned Teacher"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_teacher_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (uiState.teachers.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            uiState.teachers.forEach { t ->
                                FilterChip(
                                    selected = teacherName.equals(t.fullName, ignoreCase = true),
                                    onClick = {
                                        teacherName = t.fullName
                                        teacherId = t.teacherId
                                    },
                                    label = { Text(t.fullName, fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text(tr("শুরু (09:00 AM)", "Start (09:00 AM)"), fontFamily = BrandDisplayFontFamily, fontSize = 12.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_start_time_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text(tr("শেষ (09:45 AM)", "End (09:45 AM)"), fontFamily = BrandDisplayFontFamily, fontSize = 12.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("editor_end_time_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text(tr("কক্ষ নম্বর (ঐচ্ছিক, যেমন: রুম ৩০২)", "Room Number (Optional, e.g., Room 302)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("editor_room_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (publishImmediately) {
                                    tr("সরাসরি প্রকাশ করুন", "Publish Immediately")
                                } else {
                                    tr("খসড়া হিসেবে রাখুন", "Save as Draft")
                                },
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "প্রকাশ করলে শিক্ষক, শিক্ষার্থী ও অভিভাবক দেখতে পারবেন",
                                    "Visible to teachers, students, and guardians once published"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                        Switch(
                            checked = publishImmediately,
                            onCheckedChange = { publishImmediately = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = UdbhashOnPrimary,
                                checkedTrackColor = UdbhashRoyalBlue
                            ),
                            modifier = Modifier.testTag("editor_publish_switch")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(candidateSlot) },
                enabled = !uiState.isSubmitting && !conflictResult.hasConflict,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("editor_save_routine_button")
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = UdbhashOnPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isEditing) tr("হালনাগাদ করুন", "Update") else tr("সংরক্ষণ করুন", "Save"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("editor_cancel_routine_button")
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun CalendarEventEditorDialog(
    initialEvent: CalendarEventRecord?,
    academicYearDefault: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (CalendarEventRecord) -> Unit
) {
    val isBn = isBengali()
    val isEditing = initialEvent != null && initialEvent.id.isNotBlank()
    var title by remember(initialEvent) { mutableStateOf(initialEvent?.title ?: "") }
    var eventDate by remember(initialEvent) { mutableStateOf(initialEvent?.eventDate ?: "16-12-2026") }
    var endDate by remember(initialEvent) { mutableStateOf(initialEvent?.endDate ?: "") }
    var academicYear by remember(initialEvent) {
        mutableStateOf(initialEvent?.academicYear?.ifBlank { academicYearDefault } ?: academicYearDefault)
    }
    var category by remember(initialEvent) {
        mutableStateOf(initialEvent?.resolvedCategory ?: CalendarEventCategory.HOLIDAY)
    }
    var isImportant by remember(initialEvent) { mutableStateOf(initialEvent?.isImportant ?: true) }
    var description by remember(initialEvent) { mutableStateOf(initialEvent?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isEditing) tr("ক্যালেন্ডার ইভেন্ট সম্পাদনা", "Edit Calendar Event") else tr("নতুন একাডেমিক ইভেন্ট", "New Academic Event"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .testTag("calendar_event_editor_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("ইভেন্টের ধরন নির্বাচন করুন", "Select Event Category"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalendarEventCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.localizedTitle(isBn), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                                selectedLabelColor = UdbhashAccentInk
                            ),
                            modifier = Modifier.testTag("calendar_editor_cat_${cat.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("ইভেন্ট শিরোনাম", "Event Title"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("calendar_editor_title_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = eventDate,
                        onValueChange = { eventDate = it },
                        label = { Text(tr("তারিখ (dd-MM-yyyy)", "Date (dd-MM-yyyy)"), fontFamily = BrandDisplayFontFamily, fontSize = 12.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("calendar_editor_date_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text(tr("শেষ তারিখ (ঐচ্ছিক)", "End Date (Optional)"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("calendar_editor_end_date_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = academicYear,
                    onValueChange = { academicYear = it },
                    label = { Text(tr("শিক্ষাবর্ষ", "Academic Year"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr("বিস্তারিত বিবরণ", "Event Description"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("calendar_editor_desc_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("গুরুত্বপূর্ণ ইভেন্ট ও নোটিফিকেশন", "Important Event & Notification"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr("সকল ব্যবহারকারীকে বিজ্ঞপ্তি পাঠানো হবে", "All users will be notified"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                        Switch(
                            checked = isImportant,
                            onCheckedChange = { isImportant = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = UdbhashOnPrimary,
                                checkedTrackColor = UdbhashRoyalBlue
                            ),
                            modifier = Modifier.testTag("calendar_editor_important_switch")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        CalendarEventRecord(
                            id = initialEvent?.id ?: "",
                            academicYear = academicYear,
                            title = title,
                            eventDate = eventDate,
                            endDate = endDate,
                            category = category.name,
                            isImportant = isImportant,
                            description = description
                        )
                    )
                },
                enabled = !isSubmitting && title.isNotBlank() && eventDate.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("calendar_editor_save_button")
            ) {
                Text(
                    text = if (isEditing) tr("হালনাগাদ করুন", "Update") else tr("ইভেন্ট যুক্ত করুন", "Add Event"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("calendar_editor_cancel_button")
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
