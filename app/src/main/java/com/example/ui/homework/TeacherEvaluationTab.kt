package com.example.ui.homework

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Grading
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOff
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.model.HomeworkAssignmentRecord
import com.example.model.HomeworkSubmissionRecord
import com.example.model.HomeworkSubmissionStatus
import com.example.model.StudentRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerBg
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
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun TeacherEvaluationTab(
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    initialSelectedHomeworkId: String = "",
    modifier: Modifier = Modifier
) {
    val assignments = uiState.visibleAssignments
    var selectedHomeworkId by remember(initialSelectedHomeworkId, assignments) {
        mutableStateOf(
            initialSelectedHomeworkId.takeIf { id -> assignments.any { it.id == id } }
                ?: assignments.firstOrNull()?.id.orEmpty()
        )
    }
    val selectedHomework = assignments.firstOrNull { it.id == selectedHomeworkId } ?: assignments.firstOrNull()

    var filterMode by remember { mutableStateOf("ALL") } // ALL, PENDING_EVAL, EVALUATED, NOT_SUBMITTED
    var evaluatingSubmission by remember { mutableStateOf<HomeworkSubmissionRecord?>(null) }
    var historySubmission by remember { mutableStateOf<HomeworkSubmissionRecord?>(null) }

    val hwSubmissions = remember(selectedHomework, uiState.allSubmissions) {
        if (selectedHomework == null) emptyList()
        else uiState.allSubmissions.filter {
            it.homeworkId == selectedHomework.id && it.resolvedStatus != HomeworkSubmissionStatus.DRAFT
        }
    }

    val enrolledInHwClass = remember(selectedHomework, uiState.students) {
        if (selectedHomework == null) emptyList()
        else uiState.students.filter {
            it.className == selectedHomework.className &&
                (selectedHomework.sectionName.isBlank() || it.section == selectedHomework.sectionName)
        }
    }

    val submittedIds = remember(hwSubmissions) { hwSubmissions.map { it.studentId }.toSet() }
    val nonSubmittedStudents = remember(enrolledInHwClass, submittedIds) {
        enrolledInHwClass.filter { it.studentId !in submittedIds }
    }

    val evaluatedSubmissions = hwSubmissions.filter { it.resolvedStatus == HomeworkSubmissionStatus.COMPLETED }
    val pendingEvalSubmissions = hwSubmissions.filter { it.resolvedStatus != HomeworkSubmissionStatus.COMPLETED }

    val displayedSubmissions = when (filterMode) {
        "PENDING_EVAL" -> pendingEvalSubmissions
        "EVALUATED" -> evaluatedSubmissions
        "NOT_SUBMITTED" -> emptyList()
        else -> hwSubmissions
    }

    val isBn = isBengali()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("teacher_evaluation_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeworkHeroBanner(
                titleBn = tr("শিক্ষার্থীর উত্তরপত্র মূল্যায়ন ও ট্র্যাকিং", "Student Submission Grading & Tracking"),
                subtitleBn = tr(
                    "জমাকৃত উত্তরপত্র পরীক্ষা, নম্বর প্রদান, মন্তব্য এবং পুনরায় জমা নেওয়ার অনুরোধ পরিচালনা করুন",
                    "Review submissions, assign marks, give feedback, and request resubmissions"
                ),
                metrics = listOf(
                    tr("জমা দিয়েছে", "Submitted") to hwSubmissions.size.toString(),
                    tr("মূল্যায়ন বাকি", "Pending Grading") to pendingEvalSubmissions.size.toString(),
                    tr("জমা দেয়নি", "Not Submitted") to nonSubmittedStudents.size.toString()
                )
            )
        }

        if (assignments.isEmpty()) {
            item {
                HomeworkEmptyStateCard(
                    title = tr("মূল্যায়নের জন্য কোনো অ্যাসাইনমেন্ট নেই", "No Assignments for Evaluation"),
                    subtitle = tr(
                        "প্রথমে 'হোমওয়ার্ক' ট্যাব থেকে একটি অ্যাসাইনমেন্ট প্রকাশ করুন।",
                        "Publish an assignment from the 'Homework' tab first."
                    )
                )
            }
        } else {
            item {
                val options = assignments.map { hw ->
                    hw.id to "${hw.localizedSubjectName(isBn)} • ${hw.title} (${localizeClass(hw.className)})"
                }
                HomeworkDropdownField(
                    label = tr("অ্যাসাইনমেন্ট নির্বাচন করুন", "Select Assignment"),
                    selectedText = selectedHomework?.let { "${it.localizedSubjectName(isBn)} • ${it.title}" }
                        ?: tr("নির্বাচন করুন", "Select"),
                    options = options,
                    onSelected = { selectedHomeworkId = it },
                    testTag = "tea_eval_homework_selector"
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        "ALL" to tr("সকল জমা (${hwSubmissions.size})", "All Submissions (${hwSubmissions.size})"),
                        "PENDING_EVAL" to tr("অপেক্ষমাণ (${pendingEvalSubmissions.size})", "Pending (${pendingEvalSubmissions.size})"),
                        "EVALUATED" to tr("সম্পন্ন (${evaluatedSubmissions.size})", "Completed (${evaluatedSubmissions.size})"),
                        "NOT_SUBMITTED" to tr("জমা দেয়নি (${nonSubmittedStudents.size})", "Missing (${nonSubmittedStudents.size})")
                    )
                    chips.forEach { (key, label) ->
                        FilterChip(
                            selected = filterMode == key,
                            onClick = { filterMode = key },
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
                                .testTag("tea_eval_filter_$key")
                        )
                    }
                }
            }

            if (filterMode != "NOT_SUBMITTED") {
                if (displayedSubmissions.isEmpty()) {
                    item {
                        HomeworkEmptyStateCard(
                            title = tr("এই বিভাগে কোনো উত্তরপত্র পাওয়া যায়নি", "No Submissions in This Category"),
                            subtitle = tr(
                                "শিক্ষার্থীরা উত্তরপত্র জমা দেওয়ার সাথে সাথেই এখানে তালিকা দেখা যাবে।",
                                "Submissions will appear here as soon as students submit their work."
                            )
                        )
                    }
                } else {
                    items(displayedSubmissions, key = { it.id }) { sub ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tea_submission_card_${sub.studentId}"),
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
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = tr(
                                                "${sub.studentName} (রোল ${sub.rollNumber})",
                                                "${sub.studentName} (Roll ${sub.rollNumber})"
                                            ),
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = UdbhashNavy
                                        )
                                        Text(
                                            text = tr(
                                                "প্রচেষ্টা #${sub.attemptNumber} • জমা: ${sub.submittedAtText.ifBlank { "সংরক্ষিত" }}",
                                                "Attempt #${sub.attemptNumber} • Submitted: ${sub.submittedAtText.ifBlank { "Saved" }}"
                                            ),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp,
                                            color = UdbhashMutedText
                                        )
                                    }
                                    SubmissionStatusBadge(sub.resolvedStatus)
                                }

                                if (sub.answerText.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = UdbhashSoftSurface
                                    ) {
                                        Text(
                                            text = sub.answerText,
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 13.sp,
                                            color = UdbhashNavy,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                if (sub.attachments.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        sub.attachments.forEach { att ->
                                            HomeworkAttachmentChip(
                                                attachment = att,
                                                onOpenClick = { viewModel.openAttachment(att) }
                                            )
                                        }
                                    }
                                }

                                if (sub.marksObtained != null || sub.teacherFeedback.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = UdbhashWarningBg
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (sub.marksObtained != null) {
                                                Text(
                                                    text = tr(
                                                        "প্রাপ্ত নম্বর: ${sub.marksObtained} / ${sub.maxMarks}",
                                                        "Marks Obtained: ${sub.marksObtained} / ${sub.maxMarks}"
                                                    ),
                                                    fontFamily = BengaliFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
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

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { evaluatingSubmission = sub },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = UdbhashRoyalBlue,
                                            contentColor = UdbhashOnPrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("tea_evaluate_btn_${sub.studentId}")
                                    ) {
                                        Icon(Icons.Rounded.Grading, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            tr("নম্বর ও মূল্যায়ন", "Grade & Feedback"),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { historySubmission = sub },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("tea_history_btn_${sub.studentId}")
                                    ) {
                                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            tr("ইতিহাস (${sub.submissionHistory.size})", "History (${sub.submissionHistory.size})"),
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

            if ((filterMode == "NOT_SUBMITTED" || filterMode == "ALL") && nonSubmittedStudents.isNotEmpty()) {
                item {
                    HorizontalDivider(color = UdbhashCardBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(
                                "যারা এখনো জমা দেয়নি (${nonSubmittedStudents.size} জন)",
                                "Pending Students (${nonSubmittedStudents.size})"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashDangerRed,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        selectedHomework?.let { hw ->
                            OutlinedButton(
                                onClick = { viewModel.sendDeadlineAndGuardianReminders(hw) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    tr("সতর্কতা পাঠান", "Send Alert"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                items(nonSubmittedStudents, key = { it.studentId }) { stu ->
                    NonSubmittedStudentCard(stu)
                }
            }
        }
    }

    evaluatingSubmission?.let { sub ->
        EvaluateSubmissionDialog(
            submission = sub,
            assignment = selectedHomework,
            isSubmitting = uiState.isSubmitting,
            onEvaluate = { newStatus, marks, feedback, requestResubmit ->
                viewModel.evaluateSubmission(
                    submission = sub,
                    status = newStatus,
                    marksObtained = marks,
                    feedback = feedback,
                    requestResubmission = requestResubmit,
                    onSuccess = { evaluatingSubmission = null }
                )
            },
            onOpenAttachment = viewModel::openAttachment,
            onDismiss = { evaluatingSubmission = null }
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
private fun NonSubmittedStudentCard(student: StudentRecord) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tea_non_submitted_${student.studentId}"),
        shape = RoundedCornerShape(12.dp),
        color = UdbhashDangerBg,
        border = BorderStroke(1.dp, UdbhashDangerRed.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = UdbhashDangerRed)
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = tr(
                        "${student.fullName} • রোল ${student.rollNumber}",
                        "${student.fullName} • Roll ${student.rollNumber}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "আইডি: ${student.studentId} • অভিভাবক: ${student.guardianMobile.ifBlank { "অনির্ধারিত" }}",
                        "ID: ${student.studentId} • Guardian: ${student.guardianMobile.ifBlank { "Not set" }}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
            HomeworkStatusPill(
                label = tr("বকেয়া", "Missing"),
                containerColor = UdbhashPureWhite,
                contentColor = UdbhashDangerRed
            )
        }
    }
}

@Composable
private fun EvaluateSubmissionDialog(
    submission: HomeworkSubmissionRecord,
    assignment: HomeworkAssignmentRecord?,
    isSubmitting: Boolean,
    onEvaluate: (HomeworkSubmissionStatus, Double?, String, Boolean) -> Unit,
    onOpenAttachment: (com.example.model.HomeworkAttachment) -> Unit,
    onDismiss: () -> Unit
) {
    val isBn = isBengali()
    var selectedStatus by remember {
        mutableStateOf(
            if (submission.resolvedStatus == HomeworkSubmissionStatus.SUBMITTED ||
                submission.resolvedStatus == HomeworkSubmissionStatus.DRAFT
            ) HomeworkSubmissionStatus.COMPLETED else submission.resolvedStatus
        )
    }
    var marksText by remember { mutableStateOf(submission.marksObtained?.toString() ?: "") }
    var feedbackText by remember { mutableStateOf(submission.teacherFeedback) }
    var requestResubmit by remember { mutableStateOf(submission.resubmissionRequested) }

    val evalStatuses = listOf(
        HomeworkSubmissionStatus.REVIEWED,
        HomeworkSubmissionStatus.NEEDS_IMPROVEMENT,
        HomeworkSubmissionStatus.COMPLETED
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = tr("মূল্যায়ন: ${submission.studentName}", "Evaluate: ${submission.studentName}"),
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
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (assignment != null && assignment.evaluationCriteria.isNotBlank()) {
                    Text(
                        text = tr("মানদণ্ড: ${assignment.evaluationCriteria}", "Criteria: ${assignment.evaluationCriteria}"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk
                    )
                }

                if (submission.answerText.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = UdbhashSoftSurface
                    ) {
                        Text(
                            text = submission.answerText,
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashNavy,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                submission.attachments.forEach { att ->
                    HomeworkAttachmentChip(
                        attachment = att,
                        onOpenClick = { onOpenAttachment(att) }
                    )
                }

                Text(
                    text = tr("মূল্যায়ন অবস্থা:", "Evaluation Status:"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = UdbhashNavy
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    evalStatuses.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = {
                                selectedStatus = status
                                if (status == HomeworkSubmissionStatus.NEEDS_IMPROVEMENT) {
                                    requestResubmit = true
                                }
                            },
                            label = {
                                Text(
                                    status.localizedTitle(isBn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tea_eval_status_${status.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = marksText,
                    onValueChange = { marksText = it },
                    label = {
                        Text(
                            tr("নম্বর (সর্বোচ্চ ${submission.maxMarks})", "Marks (Max ${submission.maxMarks})"),
                            fontFamily = BengaliFontFamily
                        )
                    },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("tea_eval_marks_input")
                )

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    label = { Text(tr("শিক্ষকের মন্তব্য ও পরামর্শ", "Teacher Feedback & Comments"), fontFamily = BengaliFontFamily) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("tea_eval_feedback_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(
                            "সংশোধনের পর পুনরায় জমা নেওয়ার অনুরোধ",
                            "Request resubmission after revision"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = requestResubmit,
                        onCheckedChange = { checked ->
                            requestResubmit = checked
                            if (checked) selectedStatus = HomeworkSubmissionStatus.NEEDS_IMPROVEMENT
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = UdbhashOnPrimary, checkedTrackColor = UdbhashRoyalBlue),
                        modifier = Modifier.testTag("tea_eval_resubmit_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val parsedMarks = marksText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                    onEvaluate(selectedStatus, parsedMarks, feedbackText, requestResubmit)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tea_eval_submit_button")
            ) {
                Text(tr("সংরক্ষণ করুন", "Save"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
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
