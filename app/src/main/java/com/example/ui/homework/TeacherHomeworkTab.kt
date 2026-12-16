package com.example.ui.homework

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HomeworkFileScope
import com.example.data.LocalPickedFile
import com.example.model.HomeworkAssignmentRecord
import com.example.model.HomeworkAssignmentStatus
import com.example.model.HomeworkAttachment
import com.example.model.HomeworkSubmissionStatus
import com.example.model.SubjectRecord
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun TeacherHomeworkTab(
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    onOpenEvaluationForHomework: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingAssignment by remember { mutableStateOf<HomeworkAssignmentRecord?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var cancellingAssignment by remember { mutableStateOf<HomeworkAssignmentRecord?>(null) }
    var cancelReason by remember { mutableStateOf("") }

    val isBn = isBengali()
    val totalCount = uiState.visibleAssignments.size
    val publishedCount = uiState.visibleAssignments.count { it.resolvedStatus == HomeworkAssignmentStatus.PUBLISHED }
    val pendingEvalCount = uiState.allSubmissions.count {
        it.resolvedStatus == HomeworkSubmissionStatus.SUBMITTED ||
            it.resolvedStatus == HomeworkSubmissionStatus.REVIEWED
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("teacher_homework_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeworkHeroBanner(
                titleBn = tr("শিক্ষক হোমওয়ার্ক ও অ্যাসাইনমেন্ট প্যানেল", "Teacher Homework & Assignment Panel"),
                subtitleBn = tr(
                    "শ্রেণি ও বিষয়ভিত্তিক বাড়ির কাজ তৈরি, প্রকাশ, সংযুক্তি এবং সময়সীমা নিয়ন্ত্রণ করুন",
                    "Create, publish, attach files, and manage deadlines by class and subject"
                ),
                metrics = listOf(
                    tr("মোট কাজ", "Total") to totalCount.toString(),
                    tr("প্রকাশিত", "Published") to publishedCount.toString(),
                    tr("মূল্যায়ন বাকি", "Pending Grading") to pendingEvalCount.toString()
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isTeacherRole = uiState.userRole == UserRole.CLASS_TEACHER || uiState.userRole == UserRole.SUBJECT_TEACHER
                val allowedClasses = if (isTeacherRole && uiState.authorizedTeacherClasses.isNotEmpty()) {
                    uiState.authorizedTeacherClasses
                } else {
                    uiState.classes.map { it.className }
                }
                val allClassesLabel = tr("সকল শ্রেণি", "All Classes")
                val classOptions = listOf("" to allClassesLabel) + allowedClasses.distinct().map { it to localizeClass(it) }
                HomeworkDropdownField(
                    label = tr("শ্রেণি ফিল্টার", "Class Filter"),
                    selectedText = if (uiState.selectedClass.isBlank()) allClassesLabel else localizeClass(uiState.selectedClass),
                    options = classOptions,
                    onSelected = viewModel::selectClass,
                    modifier = Modifier.weight(1f),
                    testTag = "tea_hw_class_filter"
                )

                val allowedSubjects = if (isTeacherRole && uiState.authorizedTeacherSubjects.isNotEmpty()) {
                    uiState.subjects.filter { it.subjectCode in uiState.authorizedTeacherSubjects }
                } else {
                    uiState.subjects
                }
                val allSubjectsLabel = tr("সকল বিষয়", "All Subjects")
                val subjectOptions = listOf("" to allSubjectsLabel) + allowedSubjects.distinctBy { it.subjectCode }.map { subj ->
                    val name = if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                    subj.subjectCode to "$name (${subj.subjectCode})"
                }
                val selectedSubjectLabel = uiState.subjects.firstOrNull { it.subjectCode == uiState.selectedSubjectCode }?.let { subj ->
                    if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                } ?: uiState.selectedSubjectCode.ifBlank { allSubjectsLabel }
                HomeworkDropdownField(
                    label = tr("বিষয় ফিল্টার", "Subject Filter"),
                    selectedText = selectedSubjectLabel,
                    options = subjectOptions,
                    onSelected = viewModel::selectSubject,
                    modifier = Modifier.weight(1f),
                    testTag = "tea_hw_subject_filter"
                )
            }
        }

        item {
            Button(
                onClick = {
                    editingAssignment = null
                    showCreateDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tea_create_homework_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("নতুন হোমওয়ার্ক ও অ্যাসাইনমেন্ট তৈরি করুন", "Create New Homework & Assignment"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (uiState.visibleAssignments.isEmpty()) {
            item {
                HomeworkEmptyStateCard(
                    title = tr("কোনো হোমওয়ার্ক পাওয়া যায়নি", "No Homework Found"),
                    subtitle = tr(
                        "আপনার নির্ধারিত শ্রেণি ও বিষয়ের জন্য উপরের বোতাম থেকে নতুন বাড়ির কাজ যোগ করুন।",
                        "Tap the button above to create a new assignment for your assigned classes and subjects."
                    )
                )
            }
        } else {
            items(uiState.visibleAssignments, key = { it.id }) { hw ->
                val hwSubmissions = uiState.allSubmissions.filter {
                    it.homeworkId == hw.id && it.resolvedStatus != HomeworkSubmissionStatus.DRAFT
                }
                val evaluatedCount = hwSubmissions.count { it.resolvedStatus == HomeworkSubmissionStatus.COMPLETED }
                val subjLabel = hw.localizedSubjectName(isBn)
                val classLabel = localizeClass(hw.className)
                val sectionLabel = localizeSection(hw.sectionName)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tea_homework_card_${hw.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$subjLabel (${hw.subjectCode}) • $classLabel ($sectionLabel)",
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = UdbhashAccentInk,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            AssignmentStatusBadge(hw.resolvedStatus)
                        }

                        Text(
                            text = hw.title,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )

                        Text(
                            text = tr("অধ্যায়: ${hw.chapterName}", "Chapter: ${hw.chapterName}") +
                                if (hw.topicName.isNotBlank()) tr(" • টপিক: ${hw.topicName}", " • Topic: ${hw.topicName}") else "",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashCyan
                        )

                        Text(
                            text = hw.instructions,
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashSlateText
                        )

                        if (hw.learningObjectives.isNotBlank()) {
                            Text(
                                text = tr("শিখনফল: ${hw.learningObjectives}", "Learning Objectives: ${hw.learningObjectives}"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashMutedText
                            )
                        }

                        if (hw.evaluationCriteria.isNotBlank()) {
                            Text(
                                text = tr("মূল্যায়ন মানদণ্ড: ${hw.evaluationCriteria}", "Evaluation Criteria: ${hw.evaluationCriteria}"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashMutedText
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(
                                    "শেষ তারিখ: ${hw.dueDate} (${hw.dueTime}) • নম্বর: ${hw.maxMarks}",
                                    "Due: ${hw.dueDate} (${hw.dueTime}) • Marks: ${hw.maxMarks}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                color = UdbhashNavy,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            DueStateBadge(hw.dueState())
                        }

                        if (hw.attachments.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                hw.attachments.forEach { att ->
                                    HomeworkAttachmentChip(
                                        attachment = att,
                                        onOpenClick = { viewModel.openAttachment(att) }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = UdbhashCardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(
                                    "জমা: ${hwSubmissions.size} জন • মূল্যায়িত: $evaluatedCount জন",
                                    "Submitted: ${hwSubmissions.size} • Graded: $evaluatedCount"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = UdbhashSuccessGreen,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            if (hw.resolvedStatus == HomeworkAssignmentStatus.CANCELLED && hw.cancelReason.isNotBlank()) {
                                Text(
                                    text = tr("কারণ: ${hw.cancelReason}", "Reason: ${hw.cancelReason}"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashDangerRed
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenEvaluationForHomework(hw.id) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("tea_eval_open_${hw.id}")
                            ) {
                                Icon(Icons.Rounded.Grading, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    tr("মূল্যায়ন", "Grade"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (hw.resolvedStatus != HomeworkAssignmentStatus.CANCELLED) {
                                OutlinedButton(
                                    onClick = {
                                        editingAssignment = hw
                                        showCreateDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("tea_edit_hw_${hw.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        tr("সম্পাদনা", "Edit"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (hw.resolvedStatus == HomeworkAssignmentStatus.PUBLISHED) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.sendDeadlineAndGuardianReminders(hw) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("tea_remind_hw_${hw.id}")
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        tr("স্মারক ও অভিভাবক বার্তা", "Reminders & Alerts"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        cancellingAssignment = hw
                                        cancelReason = ""
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, UdbhashDangerRed.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tea_cancel_hw_${hw.id}")
                                ) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = null, tint = UdbhashDangerRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        tr("বাতিল", "Cancel"),
                                        fontFamily = BengaliFontFamily,
                                        color = UdbhashDangerRed,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        TeacherHomeworkEditorDialog(
            existing = editingAssignment,
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { showCreateDialog = false }
        )
    }

    cancellingAssignment?.let { target ->
        AlertDialog(
            onDismissRequest = { cancellingAssignment = null },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    tr("অ্যাসাইনমেন্ট বাতিল করুন", "Cancel Assignment"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
            },
            text = {
                Column(
                    modifier = Modifier.imePadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(
                            "'${target.title}' বাতিল করলে শিক্ষার্থীরা আর এটি জমা দিতে পারবে না।",
                            "Cancelling '${target.title}' will prevent students from submitting it."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = { Text(tr("বাতিলের কারণ", "Reason for cancellation"), fontFamily = BengaliFontFamily) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .testTag("tea_cancel_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelHomeworkAssignment(target.id, cancelReason) {
                            cancellingAssignment = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashDangerRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tea_confirm_cancel_hw_button")
                ) {
                    Text(tr("বাতিল নিশ্চিত করুন", "Confirm Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { cancellingAssignment = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("ফিরে যান", "Go Back"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
                }
            }
        )
    }
}

@Composable
private fun TeacherHomeworkEditorDialog(
    existing: HomeworkAssignmentRecord?,
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isBn = isBengali()

    val isTeacherRole = uiState.userRole == UserRole.CLASS_TEACHER || uiState.userRole == UserRole.SUBJECT_TEACHER
    val availableClasses = remember(uiState.classes, uiState.authorizedTeacherClasses, uiState.userRole) {
        val allNames = uiState.classes.map { it.className }.distinct()
        if (isTeacherRole && uiState.authorizedTeacherClasses.isNotEmpty()) {
            uiState.authorizedTeacherClasses.distinct()
        } else {
            allNames
        }
    }

    val availableSubjects = remember(uiState.subjects, uiState.authorizedTeacherSubjects, uiState.userRole) {
        val scoped = if (isTeacherRole && uiState.authorizedTeacherSubjects.isNotEmpty()) {
            uiState.subjects.filter { it.subjectCode in uiState.authorizedTeacherSubjects }
        } else {
            uiState.subjects
        }
        scoped.ifEmpty {
            uiState.authorizedTeacherSubjects.map { code ->
                SubjectRecord(id = code, subjectCode = code, subjectNameBn = code, subjectNameEn = code)
            }
        }
    }

    var selectedYear by remember {
        mutableStateOf(existing?.academicYear ?: uiState.selectedYear)
    }
    var selectedClass by remember {
        mutableStateOf(existing?.className ?: availableClasses.firstOrNull().orEmpty())
    }
    var selectedSection by remember {
        mutableStateOf(existing?.sectionName.orEmpty())
    }
    var selectedSubject by remember {
        mutableStateOf<SubjectRecord?>(
            availableSubjects.firstOrNull { it.subjectCode == existing?.subjectCode } ?: availableSubjects.firstOrNull()
        )
    }
    var chapterName by remember { mutableStateOf(existing?.chapterName ?: "") }
    var topicName by remember { mutableStateOf(existing?.topicName ?: "") }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var instructions by remember { mutableStateOf(existing?.instructions ?: "") }
    var learningObjectives by remember { mutableStateOf(existing?.learningObjectives ?: "") }
    var evaluationCriteria by remember { mutableStateOf(existing?.evaluationCriteria ?: "") }
    var assignedDate by remember { mutableStateOf(existing?.assignedDate ?: LocalDate.now().toString()) }
    var dueDate by remember { mutableStateOf(existing?.dueDate ?: LocalDate.now().plusDays(3).toString()) }
    var dueTime by remember { mutableStateOf(existing?.dueTime ?: "11:59 PM") }
    var maxMarksText by remember { mutableStateOf(existing?.maxMarks?.toString() ?: "20") }
    var allowResubmission by remember { mutableStateOf(existing?.allowResubmission ?: true) }
    var notifyGuardians by remember { mutableStateOf(existing?.notifyGuardians ?: true) }
    var existingAttachments by remember { mutableStateOf(existing?.attachments ?: emptyList()) }
    var pendingFiles by remember { mutableStateOf<List<LocalPickedFile>>(emptyList()) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = viewModel.inspectPickedUri(uri, HomeworkFileScope.TEACHER_HOMEWORK)
                res.onSuccess { picked ->
                    pendingFiles = (pendingFiles + picked).distinctBy { it.uriString }
                }
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = viewModel.inspectPickedUri(uri, HomeworkFileScope.TEACHER_HOMEWORK)
                res.onSuccess { picked ->
                    pendingFiles = (pendingFiles + picked).distinctBy { it.uriString }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (existing == null) tr("নতুন হোমওয়ার্ক তৈরি", "Create Homework") else tr("হোমওয়ার্ক সম্পাদনা", "Edit Homework"),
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
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeworkDropdownField(
                        label = tr("শিক্ষাবর্ষ", "Academic Year"),
                        selectedText = selectedYear,
                        options = uiState.academicYears.map { it.yearName to it.yearName },
                        onSelected = { selectedYear = it },
                        modifier = Modifier.weight(1f)
                    )
                    HomeworkDropdownField(
                        label = tr("শ্রেণি", "Class"),
                        selectedText = localizeClass(selectedClass),
                        options = availableClasses.map { it to localizeClass(it) },
                        onSelected = { selectedClass = it },
                        modifier = Modifier.weight(1f),
                        testTag = "tea_hw_form_class"
                    )
                }

                val sectionList = uiState.sections
                    .filter { sec ->
                        val clsId = uiState.classes.firstOrNull { it.className == selectedClass }?.id
                        clsId == null || sec.classId == clsId
                    }
                    .map { it.sectionName }
                    .distinct()

                val selectedSubjLabel = selectedSubject?.let { subj ->
                    if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                } ?: tr("বিষয় নির্বাচন করুন", "Select Subject")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeworkDropdownField(
                        label = tr("শাখা", "Section"),
                        selectedText = if (selectedSection.isBlank()) tr("সকল শাখা", "All Sections") else localizeSection(selectedSection),
                        options = listOf("" to tr("সকল শাখা", "All Sections")) + sectionList.map { it to localizeSection(it) },
                        onSelected = { selectedSection = it },
                        modifier = Modifier.weight(1f)
                    )
                    HomeworkDropdownField(
                        label = tr("বিষয়", "Subject"),
                        selectedText = selectedSubjLabel,
                        options = availableSubjects.map { subj ->
                            val label = if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                            subj.subjectCode to "$label (${subj.subjectCode})"
                        },
                        onSelected = { code ->
                            availableSubjects.firstOrNull { it.subjectCode == code }?.let { selectedSubject = it }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "tea_hw_form_subject"
                    )
                }

                if (availableClasses.isEmpty() || availableSubjects.isEmpty()) {
                    Text(
                        text = tr(
                            "তথ্য পাওয়া যায়নি: আগে শ্রেণি ও বিষয় কনফিগার করুন।",
                            "No classes or subjects configured yet."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashDangerRed
                    )
                }

                OutlinedTextField(
                    value = chapterName,
                    onValueChange = { chapterName = it },
                    label = { Text(tr("অধ্যায়", "Chapter"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).testTag("tea_hw_form_chapter")
                )
                OutlinedTextField(
                    value = topicName,
                    onValueChange = { topicName = it },
                    label = { Text(tr("টপিক", "Topic"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).testTag("tea_hw_form_topic")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("অ্যাসাইনমেন্টের শিরোনাম", "Assignment Title"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).testTag("tea_hw_form_title")
                )
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text(tr("নির্দেশনা", "Instructions"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp).testTag("tea_hw_form_instructions")
                )
                OutlinedTextField(
                    value = learningObjectives,
                    onValueChange = { learningObjectives = it },
                    label = { Text(tr("শিখনফল", "Learning Objectives"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp)
                )
                OutlinedTextField(
                    value = evaluationCriteria,
                    onValueChange = { evaluationCriteria = it },
                    label = { Text(tr("মূল্যায়ন মানদণ্ড", "Evaluation Criteria"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 56.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = assignedDate,
                        onValueChange = { assignedDate = it },
                        label = { Text(tr("প্রদানের তারিখ", "Assigned Date"), fontFamily = BengaliFontFamily) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text(tr("শেষ তারিখ", "Due Date (YYYY-MM-DD)"), fontFamily = BengaliFontFamily) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("tea_hw_form_due_date")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dueTime,
                        onValueChange = { dueTime = it },
                        label = { Text(tr("শেষ সময়", "Due Time"), fontFamily = BengaliFontFamily) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = maxMarksText,
                        onValueChange = { maxMarksText = it },
                        label = { Text(tr("সর্বোচ্চ নম্বর", "Max Marks"), fontFamily = BengaliFontFamily) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("tea_hw_form_marks")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr("পুনরায় জমা দেওয়ার অনুমতি", "Allow Resubmission"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = allowResubmission,
                        onCheckedChange = { allowResubmission = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = UdbhashOnPrimary, checkedTrackColor = UdbhashRoyalBlue)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        tr("অভিভাবককে বিজ্ঞপ্তি পাঠান", "Notify Guardians"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = notifyGuardians,
                        onCheckedChange = { notifyGuardians = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = UdbhashOnPrimary, checkedTrackColor = UdbhashRoyalBlue)
                    )
                }

                Text(
                    text = tr(
                        "সংযুক্তি (PDF, ডকুমেন্ট অথবা ছবি — সর্বোচ্চ ১০ MB):",
                        "Attachments (PDF, document, or image — max 10 MB):"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = UdbhashNavy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            docPicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "text/plain",
                                    "image/*"
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("PDF / ফাইল", "PDF / File"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("ছবি নির্বাচন", "Select Photo"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                existingAttachments.forEach { att ->
                    HomeworkAttachmentChip(
                        attachment = att,
                        onOpenClick = { viewModel.openAttachment(att) },
                        onRemoveClick = { existingAttachments = existingAttachments - att }
                    )
                }
                pendingFiles.forEach { picked ->
                    LocalPickedFileChip(
                        picked = picked,
                        onRemoveClick = { pendingFiles = pendingFiles - picked }
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val canSubmit = !uiState.isSubmitting && selectedSubject != null && selectedClass.isNotBlank()
                OutlinedButton(
                    enabled = canSubmit,
                    onClick = {
                        val subj = selectedSubject ?: return@OutlinedButton
                        viewModel.saveHomeworkAssignment(
                            existingId = existing?.id.orEmpty(),
                            academicYear = selectedYear,
                            className = selectedClass,
                            sectionName = selectedSection,
                            subject = subj,
                            chapterName = chapterName,
                            topicName = topicName,
                            title = title,
                            instructions = instructions,
                            learningObjectives = learningObjectives,
                            evaluationCriteria = evaluationCriteria,
                            assignedDate = assignedDate,
                            dueDate = dueDate,
                            dueTime = dueTime,
                            maxMarks = maxMarksText.toDoubleOrNull() ?: 0.0,
                            allowResubmission = allowResubmission,
                            notifyGuardians = notifyGuardians,
                            publishImmediately = false,
                            existingAttachments = existingAttachments,
                            pendingFiles = pendingFiles,
                            onSuccess = onDismiss
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tea_hw_save_draft_button")
                ) {
                    Text(tr("খসড়া", "Draft"), fontFamily = BengaliFontFamily, fontSize = 13.sp)
                }
                Button(
                    enabled = canSubmit,
                    onClick = {
                        val subj = selectedSubject ?: return@Button
                        viewModel.saveHomeworkAssignment(
                            existingId = existing?.id.orEmpty(),
                            academicYear = selectedYear,
                            className = selectedClass,
                            sectionName = selectedSection,
                            subject = subj,
                            chapterName = chapterName,
                            topicName = topicName,
                            title = title,
                            instructions = instructions,
                            learningObjectives = learningObjectives,
                            evaluationCriteria = evaluationCriteria,
                            assignedDate = assignedDate,
                            dueDate = dueDate,
                            dueTime = dueTime,
                            maxMarks = maxMarksText.toDoubleOrNull() ?: 0.0,
                            allowResubmission = allowResubmission,
                            notifyGuardians = notifyGuardians,
                            publishImmediately = true,
                            existingAttachments = existingAttachments,
                            pendingFiles = pendingFiles,
                            onSuccess = onDismiss
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tea_hw_publish_button")
                ) {
                    Text(tr("প্রকাশ করুন", "Publish"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
            }
        }
    )
}
