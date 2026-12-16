package com.example.ui.homework

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HomeworkFileScope
import com.example.data.LocalPickedFile
import com.example.model.HomeworkAssignmentRecord
import com.example.model.HomeworkAttachment
import com.example.model.HomeworkSubmissionRecord
import com.example.model.HomeworkSubmissionStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import kotlinx.coroutines.launch

@Composable
fun StudentHomeworkTab(
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    var activeAssignmentForSubmission by remember { mutableStateOf<HomeworkAssignmentRecord?>(null) }
    var historySubmission by remember { mutableStateOf<HomeworkSubmissionRecord?>(null) }

    val studentClassLabel = uiState.matchedStudent?.let { "${localizeClass(it.className)} • ${localizeSection(it.section)}" }
        ?: tr("নির্ধারিত শ্রেণির তালিকা", "Assigned Class Schedule")

    val totalCount = uiState.visibleAssignments.size
    val completedCount = uiState.visibleAssignments.count { hw ->
        val sub = uiState.visibleSubmissions.firstOrNull { it.homeworkId == hw.id }
        sub?.resolvedStatus == HomeworkSubmissionStatus.SUBMITTED ||
            sub?.resolvedStatus == HomeworkSubmissionStatus.REVIEWED ||
            sub?.resolvedStatus == HomeworkSubmissionStatus.COMPLETED
    }
    val pendingCount = (totalCount - completedCount).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_homework_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeworkHeroBanner(
                titleBn = tr("আমার বাড়ির কাজ ও অ্যাসাইনমেন্ট", "My Homework & Assignments"),
                subtitleBn = tr(
                    "$studentClassLabel — নির্দেশনা দেখুন, উত্তর লিখুন এবং ছবি বা PDF জমা দিন",
                    "$studentClassLabel — Read instructions, write answers, and upload images or PDFs"
                ),
                metrics = listOf(
                    tr("মোট কাজ", "Total") to totalCount.toString(),
                    tr("বাকি আছে", "Pending") to pendingCount.toString(),
                    tr("জমা / সম্পন্ন", "Submitted") to completedCount.toString()
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val allSubjectsLabel = tr("সকল বিষয়", "All Subjects")
                val subjectOptions = listOf("" to allSubjectsLabel) +
                    uiState.subjects.distinctBy { it.subjectCode }.map { subj ->
                        val name = if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                        subj.subjectCode to name
                    }
                val selectedSubjectText = uiState.subjects.firstOrNull { it.subjectCode == uiState.selectedSubjectCode }?.let { subj ->
                    if (isBn) subj.subjectNameBn.ifBlank { subj.subjectNameEn } else subj.subjectNameEn.ifBlank { subj.subjectNameBn }
                } ?: allSubjectsLabel
                HomeworkDropdownField(
                    label = tr("বিষয় ফিল্টার", "Subject Filter"),
                    selectedText = selectedSubjectText,
                    options = subjectOptions,
                    onSelected = viewModel::selectSubject,
                    modifier = Modifier.weight(1f),
                    testTag = "stu_hw_subject_filter"
                )

                val dateOptions = HomeworkDateFilter.entries.map { it.name to it.localizedTitle(isBn) }
                HomeworkDropdownField(
                    label = tr("সময়সীমা ফিল্টার", "Due Filter"),
                    selectedText = uiState.selectedDateFilter.localizedTitle(isBn),
                    options = dateOptions,
                    onSelected = { raw ->
                        viewModel.selectDateFilter(HomeworkDateFilter.valueOf(raw))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "stu_hw_date_filter"
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val statusChips = listOf(
                    "ALL" to tr("সব", "All"),
                    "PENDING" to tr("বাকি / খসড়া", "Pending / Draft"),
                    "SUBMITTED" to tr("জমাকৃত", "Submitted"),
                    "NEEDS_IMPROVEMENT" to tr("সংশোধন প্রয়োজন", "Needs Revision"),
                    "EVALUATED" to tr("মূল্যায়িত", "Evaluated")
                )
                statusChips.forEach { (key, label) ->
                    FilterChip(
                        selected = uiState.selectedSubmissionFilter == key,
                        onClick = { viewModel.selectSubmissionFilter(key) },
                        label = {
                            Text(
                                label,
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
                            .testTag("stu_hw_status_filter_$key")
                    )
                }
            }
        }

        if (uiState.visibleAssignments.isEmpty()) {
            item {
                HomeworkEmptyStateCard(
                    title = tr("কোনো প্রকাশিত বাড়ির কাজ নেই", "No Published Homework"),
                    subtitle = tr(
                        "আপনার শ্রেণি বা নির্বাচিত ফিল্টার অনুযায়ী এই মুহূর্তে কোনো বাড়ির কাজ পাওয়া যায়নি।",
                        "No homework found for your class or selected filter right now."
                    )
                )
            }
        } else {
            items(uiState.visibleAssignments, key = { it.id }) { hw ->
                val sub = uiState.visibleSubmissions.firstOrNull { it.homeworkId == hw.id }
                val canEditOrResubmit = sub?.canStudentEditOrResubmit(hw.allowResubmission) ?: true

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stu_homework_card_${hw.id}"),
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
                                text = "${hw.localizedSubjectName(isBn)} (${hw.subjectCode})",
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = UdbhashAccentInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DueStateBadge(hw.dueState())
                                if (sub != null) {
                                    SubmissionStatusBadge(sub.resolvedStatus)
                                } else {
                                    HomeworkStatusPill(
                                        label = tr("অপেক্ষমাণ", "Pending"),
                                        containerColor = UdbhashWarningBg,
                                        contentColor = com.example.ui.theme.UdbhashWarningAmber
                                    )
                                }
                            }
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
                                if (hw.topicName.isNotBlank()) " • ${hw.topicName}" else "",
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

                        Text(
                            text = tr(
                                "জমাদানের শেষ সময়: ${hw.dueDate} (${hw.dueTime}) • পূর্ণমান: ${hw.maxMarks}",
                                "Due: ${hw.dueDate} (${hw.dueTime}) • Full Marks: ${hw.maxMarks}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = UdbhashNavy
                        )

                        if (hw.attachments.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = tr("শিক্ষকের সংযুক্ত ফাইল:", "Teacher's Attachments:"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = UdbhashNavy
                                )
                                hw.attachments.forEach { att ->
                                    HomeworkAttachmentChip(
                                        attachment = att,
                                        onOpenClick = { viewModel.openAttachment(att) }
                                    )
                                }
                            }
                        }

                        if (sub != null && sub.submittedAtText.isNotBlank()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("stu_submission_receipt_${hw.id}"),
                                shape = RoundedCornerShape(10.dp),
                                color = UdbhashSoftSurface
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            "জমার প্রমাণ: প্রচেষ্টা #${sub.attemptNumber} • ${sub.submittedAtText}",
                                            "Submission Receipt: Attempt #${sub.attemptNumber} • ${sub.submittedAtText}"
                                        ),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = UdbhashAccentInk
                                    )
                                    if (sub.marksObtained != null || sub.teacherFeedback.isNotBlank()) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            color = UdbhashSuccessBg
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                sub.marksObtained?.let { marks ->
                                                    Text(
                                                        text = tr("প্রাপ্ত নম্বর: $marks / ${sub.maxMarks}", "Marks Obtained: $marks / ${sub.maxMarks}"),
                                                        fontFamily = BengaliFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = UdbhashSuccessGreen
                                                    )
                                                }
                                                if (sub.teacherFeedback.isNotBlank()) {
                                                    Text(
                                                        text = tr("শিক্ষকের মন্তব্য: ${sub.teacherFeedback}", "Teacher Feedback: ${sub.teacherFeedback}"),
                                                        fontFamily = BengaliFontFamily,
                                                        fontSize = 12.sp,
                                                        color = UdbhashNavy
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = UdbhashCardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (canEditOrResubmit) {
                                val btnLabel = when {
                                    sub == null -> tr("উত্তর জমা দিন", "Submit Work")
                                    sub.resolvedStatus == HomeworkSubmissionStatus.DRAFT -> tr("খসড়া সম্পাদনা / জমা", "Edit Draft / Submit")
                                    else -> tr("পুনরায় জমা দিন", "Resubmit")
                                }
                                Button(
                                    onClick = { activeAssignmentForSubmission = hw },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = UdbhashRoyalBlue,
                                        contentColor = UdbhashOnPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("stu_open_submit_dialog_${hw.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        btnLabel,
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    enabled = false,
                                    onClick = {},
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("stu_submission_locked_${hw.id}")
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        tr("মূল্যায়িত ও লকড", "Graded & Locked"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (sub != null && sub.submissionHistory.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { historySubmission = sub },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        tr("ইতিহাস", "History"),
                                        fontFamily = BengaliFontFamily,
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

    activeAssignmentForSubmission?.let { hw ->
        val existingSub = uiState.visibleSubmissions.firstOrNull { it.homeworkId == hw.id }
        StudentSubmissionDialog(
            assignment = hw,
            existingSubmission = existingSub,
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { activeAssignmentForSubmission = null }
        )
    }

    historySubmission?.let { sub ->
        SubmissionHistoryDialog(
            studentName = sub.studentName,
            homeworkTitle = sub.homeworkTitle,
            history = sub.submissionHistory,
            onDismiss = { historySubmission = null }
        )
    }
}

@Composable
private fun StudentSubmissionDialog(
    assignment: HomeworkAssignmentRecord,
    existingSubmission: HomeworkSubmissionRecord?,
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var answerText by remember(existingSubmission?.id) {
        mutableStateOf(existingSubmission?.answerText ?: "")
    }
    var existingAttachments by remember(existingSubmission?.id) {
        mutableStateOf(existingSubmission?.attachments ?: emptyList())
    }
    var pendingFiles by remember { mutableStateOf<List<LocalPickedFile>>(emptyList()) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = viewModel.inspectPickedUri(uri, HomeworkFileScope.STUDENT_SUBMISSION)
                res.onSuccess { picked ->
                    pendingFiles = (pendingFiles + picked).distinctBy { it.uriString }
                }
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = viewModel.inspectPickedUri(uri, HomeworkFileScope.STUDENT_SUBMISSION)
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
                text = tr("উত্তরপত্র জমা: ${assignment.title}", "Submit Work: ${assignment.title}"),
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
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = assignment.instructions,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashSlateText
                )

                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    label = { Text(tr("আপনার লিখিত উত্তর", "Your Written Answer"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("stu_submission_answer_input")
                )

                Text(
                    text = tr(
                        "ছবি বা PDF ফাইল যুক্ত করুন (সর্বোচ্চ ১০ MB):",
                        "Attach photo or PDF file (Max 10 MB):"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = UdbhashNavy
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("PDF নির্বাচন", "Select PDF"), fontFamily = BengaliFontFamily, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr("ছবি নির্বাচন", "Select Photo"), fontFamily = BengaliFontFamily, fontSize = 12.sp)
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
                OutlinedButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.saveOrSubmitStudentHomework(
                            assignment = assignment,
                            existingSubmission = existingSubmission,
                            answerText = answerText,
                            existingAttachments = existingAttachments,
                            pendingFiles = pendingFiles,
                            submitNow = false,
                            onSuccess = onDismiss
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stu_save_draft_button")
                ) {
                    Text(tr("খসড়া", "Draft"), fontFamily = BengaliFontFamily, fontSize = 13.sp)
                }
                Button(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.saveOrSubmitStudentHomework(
                            assignment = assignment,
                            existingSubmission = existingSubmission,
                            answerText = answerText,
                            existingAttachments = existingAttachments,
                            pendingFiles = pendingFiles,
                            submitNow = true,
                            onSuccess = onDismiss
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stu_submit_final_button")
                ) {
                    Text(tr("জমা দিন", "Submit"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
            }
        }
    )
}
