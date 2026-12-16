package com.example.ui.exam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExamLifecycleStatus
import com.example.model.ExamSubjectSchedule
import com.example.model.ExamType
import com.example.model.ExaminationRecord
import com.example.model.GradingPolicyRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun AdminExamManagementTab(
    uiState: ExamUiState,
    onSelectExam: (String) -> Unit,
    onSavePolicy: (GradingPolicyRecord) -> Unit,
    onSaveExam: (ExaminationRecord) -> Unit,
    onCancelExam: (String, String) -> Unit,
    onSaveSchedule: (ExamSubjectSchedule) -> Unit,
    onPublishRoutine: (ExaminationRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    var showCreateExamDialog by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<ExaminationRecord?>(null) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var editingPolicy by remember { mutableStateOf<GradingPolicyRecord?>(null) }
    var cancellingExam by remember { mutableStateOf<ExaminationRecord?>(null) }

    val overview = uiState.adminOverview
    val selectedExam = uiState.selectedExam
    val examSchedules = uiState.selectedExamSchedules

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_exam_management_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ExamHeaderBanner(
                title = tr("পরীক্ষা ও মূল্যায়ন ব্যবস্থাপনা", "Exam & Assessment Management"),
                subtitle = tr("পরীক্ষার রুটিন, গ্রেডিং নীতিমালা ও নম্বর বণ্টন", "Exam routines, grading policies & mark distribution"),
                badgeLabel = tr("অ্যাডমিন", "ADMIN")
            )
        }

        // Overview Metrics
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExamStatCard(
                    label = tr("মোট পরীক্ষা", "Total Exams"),
                    value = overview.totalExams.toString(),
                    icon = Icons.Rounded.Assignment,
                    tint = UdbhashAccentInk,
                    modifier = Modifier.weight(1f)
                )
                ExamStatCard(
                    label = tr("রুটিন প্রকাশিত", "Routines Live"),
                    value = overview.publishedRoutines.toString(),
                    icon = Icons.Rounded.EventNote,
                    tint = UdbhashCyan,
                    modifier = Modifier.weight(1f)
                )
                ExamStatCard(
                    label = tr("ফলাফল প্রকাশিত", "Published"),
                    value = overview.publishedExams.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    tint = UdbhashSuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Primary Actions Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        editingExam = null
                        showCreateExamDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_create_exam_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("নতুন পরীক্ষা", "New Exam"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                }

                OutlinedButton(
                    onClick = {
                        editingPolicy = uiState.defaultPolicy
                        showPolicyDialog = true
                    },
                    border = BorderStroke(1.dp, UdbhashAccentInk),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_config_policy_button")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("গ্রেডিং নীতিমালা", "Grading Policy"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = UdbhashAccentInk)
                }
            }
        }

        // Configured Policies strip
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Rule, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(18.dp))
                            Text(
                                tr("সক্রিয় গ্রেডিং স্কেল সমূহ (${uiState.gradingPolicies.size})", "Active Grading Scales (${uiState.gradingPolicies.size})"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                        }
                        TextButton(
                            onClick = {
                                editingPolicy = GradingPolicyRecord.nctbFivePointTemplate().copy(id = "")
                                showPolicyDialog = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(tr("+ নতুন স্কেল", "+ New Scale"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (uiState.gradingPolicies.isEmpty()) {
                        Text(
                            text = tr(
                                "কোনো কাস্টম নীতিমালা সংরক্ষিত নেই। ডিফল্ট টেমপ্লেট সেভ করতে 'গ্রেডিং নীতিমালা' বাটনে ট্যাপ করুন।",
                                "No custom policy saved yet. Tap 'Grading Policy' to configure and save a template."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = UdbhashSlateText
                        )
                    } else {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.gradingPolicies.forEach { policy ->
                                FilterChip(
                                    selected = policy.isDefault,
                                    onClick = {
                                        editingPolicy = policy
                                        showPolicyDialog = true
                                    },
                                    label = {
                                        Text(
                                            text = "${policy.localizedPolicyName(isBn)} (${policy.scaleMaxGpa})",
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Exams List
        if (uiState.visibleExams.isEmpty()) {
            item {
                ExamEmptyStateCard(
                    title = tr("কোনো পরীক্ষা তৈরি করা হয়নি", "No Examinations Created Yet"),
                    description = tr(
                        "নতুন পরীক্ষা তৈরি করতে উপরের 'নতুন পরীক্ষা' বাটনে ট্যাপ করুন এবং বিষয়ভিত্তিক সময়সূচি যুক্ত করুন।",
                        "Tap 'New Exam' above to create an examination and attach subject schedules."
                    )
                )
            }
        } else {
            item {
                Text(
                    tr("পরীক্ষাসমূহ (${uiState.visibleExams.size})", "Examinations (${uiState.visibleExams.size})"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
            }
            items(uiState.visibleExams, key = { it.id }) { exam ->
                val isSelected = selectedExam?.id == exam.id
                Surface(
                    onClick = { onSelectExam(exam.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_card_${exam.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) UdbhashSoftSurface else UdbhashPureWhite,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) UdbhashAccentInk else UdbhashCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exam.examName, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = UdbhashNavy)
                                Text(
                                    text = "${exam.localizedExamType(isBn)} • ${localizeClass(exam.className)} (${localizeSection(exam.sectionName)}) • ${exam.academicYear}",
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                            ExamLifecycleStatusChip(exam.resolvedStatus)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("তারিখ: ${exam.startDate} — ${exam.endDate.ifBlank { exam.startDate }}", "Dates: ${exam.startDate} — ${exam.endDate.ifBlank { exam.startDate }}"),
                                fontFamily = BrandDisplayFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (exam.resolvedStatus != ExamLifecycleStatus.CANCELLED) {
                                    TextButton(
                                        onClick = {
                                            editingExam = exam
                                            showCreateExamDialog = true
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(tr("সম্পাদনা", "Edit"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    TextButton(
                                        onClick = { cancellingExam = exam },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashDangerRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Subject Schedules for selected Exam
        if (selectedExam != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("${selectedExam.examName} — বিষয়সমূহ ও সময়সূচি", "${selectedExam.examName} — Subjects & Schedule"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr("মোট নির্ধারিত বিষয়: ${examSchedules.size} টি", "Assigned Subjects: ${examSchedules.size}"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                            if (selectedExam.resolvedStatus != ExamLifecycleStatus.CANCELLED) {
                                OutlinedButton(
                                    onClick = { showScheduleDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_add_subject_schedule_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(tr("বিষয় যোগ", "Add Subject"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        if (examSchedules.isEmpty()) {
                            Text(
                                text = tr(
                                    "এখনও কোনো বিষয়ের সময়সূচি ও নম্বর বণ্টন যোগ করা হয়নি।",
                                    "No subject schedules or mark distribution added yet."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        } else {
                            examSchedules.forEach { sch ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = UdbhashSoftSurface,
                                    border = BorderStroke(1.dp, UdbhashCardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${sch.localizedSubjectName(isBn)} (${sch.subjectCode})${if (sch.isOptional) tr(" [ঐচ্ছিক]", " [Optional]") else ""}",
                                                fontFamily = BengaliFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = UdbhashNavy
                                            )
                                            Text(
                                                text = tr(
                                                    "${sch.examDate} • ${sch.startTime} - ${sch.endTime} • কক্ষ: ${sch.roomNumber.ifBlank { "—" }}",
                                                    "${sch.examDate} • ${sch.startTime} - ${sch.endTime} • Room: ${sch.roomNumber.ifBlank { "—" }}"
                                                ),
                                                fontFamily = BengaliFontFamily,
                                                fontSize = 12.sp,
                                                color = UdbhashSlateText
                                            )
                                            Text(
                                                text = tr(
                                                    "লিখিত ${sch.maxWritten.toInt()} + নৈর্ব্যক্তিক ${sch.maxMcq.toInt()} + ব্যব. ${sch.maxPractical.toInt()} = ${sch.totalMaxMarks.toInt()} (পাস ${sch.passMarks.toInt()}) • শিক্ষক: ${sch.assignedTeacherName.ifBlank { "সকল শ্রেণি শিক্ষক" }}",
                                                    "Written ${sch.maxWritten.toInt()} + MCQ ${sch.maxMcq.toInt()} + Pract. ${sch.maxPractical.toInt()} = ${sch.totalMaxMarks.toInt()} (Pass ${sch.passMarks.toInt()}) • Teacher: ${sch.assignedTeacherName.ifBlank { "All Class Teachers" }}"
                                                ),
                                                fontFamily = BengaliFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                color = UdbhashAccentInk
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        MarksStatusPill(sch.resolvedMarksStatus)
                                    }
                                }
                            }

                            if (!selectedExam.routinePublished && selectedExam.resolvedStatus != ExamLifecycleStatus.CANCELLED) {
                                Button(
                                    onClick = { onPublishRoutine(selectedExam) },
                                    enabled = !uiState.isSubmitting,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = UdbhashSuccessGreen,
                                        contentColor = UdbhashOnPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_publish_routine_button")
                                ) {
                                    Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("পরীক্ষার রুটিন প্রকাশ করুন", "Publish Exam Routine"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateExamDialog) {
        CreateOrEditExamDialog(
            initial = editingExam,
            uiState = uiState,
            onDismiss = { showCreateExamDialog = false },
            onSave = {
                showCreateExamDialog = false
                onSaveExam(it)
            }
        )
    }

    if (showScheduleDialog && selectedExam != null) {
        AddExamScheduleDialog(
            exam = selectedExam,
            uiState = uiState,
            onDismiss = { showScheduleDialog = false },
            onSave = {
                showScheduleDialog = false
                onSaveSchedule(it)
            }
        )
    }

    if (showPolicyDialog && editingPolicy != null) {
        GradingPolicyEditorDialog(
            initialPolicy = editingPolicy!!,
            onDismiss = { showPolicyDialog = false },
            onSave = {
                showPolicyDialog = false
                onSavePolicy(it)
            }
        )
    }

    if (cancellingExam != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cancellingExam = null },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    tr("পরীক্ষা বাতিল নিশ্চিতকরণ", "Confirm Exam Cancellation"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = UdbhashDangerRed
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        tr(
                            "${cancellingExam!!.examName} পরীক্ষাটি বাতিল করতে কারণ উল্লেখ করুন:",
                            "Specify reason to cancel ${cancellingExam!!.examName}:"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.5.sp,
                        color = UdbhashSlateText
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("বাতিলের কারণ *", "Cancellation Reason *"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetId = cancellingExam!!.id
                        cancellingExam = null
                        onCancelExam(targetId, reason)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashDangerRed,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("বাতিল করুন", "Cancel Exam"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { cancellingExam = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("ফিরে যান", "Go Back"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun CreateOrEditExamDialog(
    initial: ExaminationRecord?,
    uiState: ExamUiState,
    onDismiss: () -> Unit,
    onSave: (ExaminationRecord) -> Unit
) {
    val isBn = isBengali()
    var examName by remember { mutableStateOf(initial?.examName ?: "") }
    var examType by remember { mutableStateOf(initial?.resolvedExamType ?: ExamType.HALF_YEARLY) }
    var customTypeName by remember { mutableStateOf(initial?.customTypeName ?: "") }
    var academicYear by remember { mutableStateOf(initial?.academicYear ?: uiState.selectedAcademicYear.ifBlank { "2026" }) }
    var className by remember { mutableStateOf(initial?.className ?: uiState.classes.firstOrNull()?.className ?: "দশম শ্রেণি") }
    var sectionName by remember { mutableStateOf(initial?.sectionName ?: "সকল শাখা") }
    var startDate by remember { mutableStateOf(initial?.startDate ?: "2026-12-15") }
    var endDate by remember { mutableStateOf(initial?.endDate ?: "2026-12-28") }
    var selectedPolicy by remember {
        mutableStateOf(
            uiState.gradingPolicies.firstOrNull { it.id == initial?.gradingPolicyId } ?: uiState.defaultPolicy
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (initial == null) tr("নতুন পরীক্ষা তৈরি করুন", "Create New Examination") else tr("পরীক্ষা সম্পাদনা", "Edit Examination"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = examName,
                    onValueChange = { examName = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(tr("পরীক্ষার নাম *", "Exam Name *"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("exam_name_input")
                )

                Text(tr("পরীক্ষার ধরন:", "Exam Type:"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExamType.entries.forEach { t ->
                        FilterChip(
                            selected = examType == t,
                            onClick = { examType = t },
                            label = { Text(tr(t.titleBn, t.titleEn), fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                        )
                    }
                }
                if (examType == ExamType.CUSTOM) {
                    OutlinedTextField(
                        value = customTypeName,
                        onValueChange = { customTypeName = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("কাস্টম পরীক্ষার ধরন লিখুন", "Enter Custom Exam Type"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }

                if (uiState.classes.isNotEmpty()) {
                    Text(tr("শ্রেণি নির্বাচন করুন:", "Select Class:"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        uiState.classes.forEach { cls ->
                            FilterChip(
                                selected = className == cls.className,
                                onClick = { className = cls.className },
                                label = { Text(localizeClass(cls.className), fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = localizeClass(className),
                        onValueChange = { className = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("শ্রেণি *", "Class *"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("শিক্ষাবর্ষ", "Session"), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = localizeSection(sectionName),
                        onValueChange = { sectionName = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("শাখা", "Section"), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("শুরুর তারিখ", "Start Date"), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("শেষ তারিখ", "End Date"), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }

                if (uiState.gradingPolicies.isNotEmpty()) {
                    Text(tr("গ্রেডিং নীতিমালা:", "Grading Policy:"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        uiState.gradingPolicies.forEach { p ->
                            FilterChip(
                                selected = selectedPolicy.id == p.id,
                                onClick = { selectedPolicy = p },
                                label = { Text(p.localizedPolicyName(isBn), fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initial ?: ExaminationRecord()
                    val normalizedSection = if (sectionName.trim().equals("All Sections", ignoreCase = true)) {
                        "সকল শাখা"
                    } else {
                        sectionName.trim()
                    }
                    onSave(
                        base.copy(
                            examName = examName.trim(),
                            examType = examType.name,
                            customTypeName = customTypeName.trim(),
                            academicYear = academicYear.trim(),
                            className = className.trim(),
                            sectionName = normalizedSection,
                            startDate = startDate.trim(),
                            endDate = endDate.trim(),
                            gradingPolicyId = selectedPolicy.id,
                            gradingPolicyName = selectedPolicy.policyName
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_save_exam_button")
            ) {
                Text(tr("সংরক্ষণ করুন", "Save"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun AddExamScheduleDialog(
    exam: ExaminationRecord,
    uiState: ExamUiState,
    onDismiss: () -> Unit,
    onSave: (ExamSubjectSchedule) -> Unit
) {
    val isBn = isBengali()
    val classSubjects = uiState.subjects.filter { it.className.equals(exam.className, ignoreCase = true) }
    var subjectCode by remember { mutableStateOf(classSubjects.firstOrNull()?.subjectCode ?: "PHY-101") }
    var subjectNameBn by remember { mutableStateOf(classSubjects.firstOrNull()?.subjectNameBn ?: "পদার্থবিজ্ঞান") }
    var subjectNameEn by remember { mutableStateOf(classSubjects.firstOrNull()?.subjectNameEn ?: "Physics") }
    var examDate by remember { mutableStateOf(exam.startDate.ifBlank { "2026-12-15" }) }
    var startTime by remember { mutableStateOf("10:00 AM") }
    var endTime by remember { mutableStateOf("01:00 PM") }
    val defaultRoom = tr("রুম ৩০১", "Room 301")
    var roomNumber by remember { mutableStateOf(defaultRoom) }
    var maxWritten by remember { mutableStateOf("70") }
    var maxMcq by remember { mutableStateOf("30") }
    var maxPractical by remember { mutableStateOf("0") }
    var maxOther by remember { mutableStateOf("0") }
    var passMarks by remember { mutableStateOf("33") }
    var isOptional by remember { mutableStateOf(classSubjects.firstOrNull()?.isCompulsory == false) }
    var selectedTeacher by remember { mutableStateOf(uiState.teachers.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                tr("বিষয়ের সময়সূচি ও নম্বর বণ্টন", "Subject Schedule & Mark Distribution"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (classSubjects.isNotEmpty()) {
                    Text(tr("নিবন্ধিত বিষয় নির্বাচন:", "Select Registered Subject:"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classSubjects.forEach { sub ->
                            val subTitle = if (isBn) sub.subjectNameBn.ifBlank { sub.subjectNameEn } else sub.subjectNameEn.ifBlank { sub.subjectNameBn }
                            FilterChip(
                                selected = subjectCode == sub.subjectCode,
                                onClick = {
                                    subjectCode = sub.subjectCode
                                    subjectNameBn = sub.subjectNameBn
                                    subjectNameEn = sub.subjectNameEn
                                    isOptional = !sub.isCompulsory
                                },
                                label = { Text("$subTitle (${sub.subjectCode})", fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("কোড *", "Code *"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(0.9f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("schedule_subject_code_input")
                    )
                    OutlinedTextField(
                        value = if (isBn) subjectNameBn else subjectNameEn,
                        onValueChange = {
                            if (isBn) subjectNameBn = it else subjectNameEn = it
                        },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("বিষয়ের নাম *", "Subject Name *"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1.4f)
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("schedule_subject_name_input")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = examDate,
                        onValueChange = { examDate = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("তারিখ", "Date"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = roomNumber,
                        onValueChange = { roomNumber = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("কক্ষ", "Room"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = maxWritten,
                        onValueChange = { maxWritten = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("লিখিত", "Written"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 54.dp)
                    )
                    OutlinedTextField(
                        value = maxMcq,
                        onValueChange = { maxMcq = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("নৈর্ব্য.", "MCQ"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 54.dp)
                    )
                    OutlinedTextField(
                        value = maxPractical,
                        onValueChange = { maxPractical = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("ব্যব.", "Pract."), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 54.dp)
                    )
                    OutlinedTextField(
                        value = maxOther,
                        onValueChange = { maxOther = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("অন্য", "Other"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 54.dp)
                    )
                }

                OutlinedTextField(
                    value = passMarks,
                    onValueChange = { passMarks = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(tr("পাস নম্বর", "Pass Marks"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isOptional, onCheckedChange = { isOptional = it })
                    Text(tr("ঐচ্ছিক বা ৪র্থ বিষয়", "Optional / 4th Subject"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                }

                if (uiState.teachers.isNotEmpty()) {
                    Text(tr("দায়িত্বপ্রাপ্ত শিক্ষক:", "Assigned Teacher:"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        uiState.teachers.forEach { t ->
                            FilterChip(
                                selected = selectedTeacher?.teacherId == t.teacherId,
                                onClick = { selectedTeacher = t },
                                label = { Text(t.fullName, fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = maxWritten.toDoubleOrNull() ?: 0.0
                    val m = maxMcq.toDoubleOrNull() ?: 0.0
                    val p = maxPractical.toDoubleOrNull() ?: 0.0
                    val o = maxOther.toDoubleOrNull() ?: 0.0
                    val pm = passMarks.toDoubleOrNull() ?: 33.0
                    onSave(
                        ExamSubjectSchedule(
                            examId = exam.id,
                            schoolCode = exam.schoolCode,
                            academicYear = exam.academicYear,
                            className = exam.className,
                            sectionName = exam.sectionName,
                            subjectCode = subjectCode.trim().uppercase(),
                            subjectNameBn = subjectNameBn.trim().ifBlank { subjectNameEn.trim() },
                            subjectNameEn = subjectNameEn.trim().ifBlank { subjectNameBn.trim() },
                            examDate = examDate.trim(),
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            roomNumber = roomNumber.trim(),
                            maxWritten = w,
                            maxMcq = m,
                            maxPractical = p,
                            maxOther = o,
                            totalMaxMarks = w + m + p + o,
                            passMarks = pm,
                            isOptional = isOptional,
                            assignedTeacherId = selectedTeacher?.teacherId.orEmpty(),
                            assignedTeacherName = selectedTeacher?.fullName.orEmpty()
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_save_schedule_button")
            ) {
                Text(tr("যোগ করুন", "Add"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
