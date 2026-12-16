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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExamResultCalculator
import com.example.model.MarksSubmissionStatus
import com.example.model.StudentRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerRed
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
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun MarksEntryTab(
    uiState: ExamUiState,
    getDraftForStudent: (StudentRecord) -> MarkDraftInput,
    onSelectExam: (String) -> Unit,
    onSelectSchedule: (String) -> Unit,
    onUpdateDraft: (String, String, String, String, String, String) -> Unit,
    onSaveDraft: () -> Unit,
    onSubmitMarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val selectedExam = uiState.selectedExam
    val schedules = uiState.selectedExamSchedules
    val selectedSch = uiState.selectedSchedule
    val roster = uiState.enrolledRosterForSelectedExam
    val policy = uiState.resolvePolicyForExam(selectedExam)
    val isLockedPublished = selectedSch?.resolvedMarksStatus == MarksSubmissionStatus.PUBLISHED

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("marks_entry_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ExamHeaderBanner(
                title = tr("বিষয়ভিত্তিক নম্বর এন্ট্রি", "Subject-wise Marks Entry"),
                subtitle = tr(
                    "লিখিত, নৈর্ব্যক্তিক, ব্যবহারিক ও অন্যান্য অংশ অনুযায়ী মূল্যায়ন",
                    "Evaluate by Written, MCQ, Practical & Other components"
                ),
                badgeLabel = tr(uiState.userRole.titleBn, uiState.userRole.titleEn)
            )
        }

        if (uiState.visibleExams.isEmpty()) {
            item {
                ExamEmptyStateCard(
                    title = tr("আপনার নির্ধারিত কোনো পরীক্ষা নেই", "No Assigned Examinations"),
                    description = tr(
                        "স্কুল অ্যাডমিন পরীক্ষা ও বিষয় বরাদ্দ করলে এখানে নম্বর এন্ট্রি তালিকা প্রদর্শিত হবে।",
                        "Marks entry rosters appear here once the School Admin assigns exams and subjects."
                    )
                )
            }
        } else {
            // Exam selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr("পরীক্ষা নির্বাচন করুন:", "Select Examination:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UdbhashNavy)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.visibleExams.forEach { exam ->
                            FilterChip(
                                selected = selectedExam?.id == exam.id,
                                onClick = { onSelectExam(exam.id) },
                                label = { Text("${exam.examName} (${localizeClass(exam.className)})", fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                                modifier = Modifier.testTag("marks_exam_chip_${exam.id}")
                            )
                        }
                    }
                }
            }

            // Authorized Subject selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr("বিষয় নির্বাচন করুন:", "Select Subject:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UdbhashNavy)
                    if (schedules.isEmpty()) {
                        Text(
                            tr("এই পরীক্ষার জন্য আপনার নির্ধারিত কোনো বিষয় পাওয়া যায়নি।", "No assigned subjects found for this examination."),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashDangerRed
                        )
                    } else {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            schedules.forEach { sch ->
                                FilterChip(
                                    selected = selectedSch?.id == sch.id,
                                    onClick = { onSelectSchedule(sch.id) },
                                    label = { Text("${sch.localizedSubjectName(isBn)} (${sch.subjectCode})", fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                                    modifier = Modifier.testTag("marks_subject_chip_${sch.subjectCode}")
                                )
                            }
                        }
                    }
                }
            }

            if (selectedSch != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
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
                                    text = tr(
                                        "${selectedSch.localizedSubjectName(true)} — মোট পূর্ণমান ${selectedSch.totalMaxMarks.toInt()} (পাস ${selectedSch.passMarks.toInt()})",
                                        "${selectedSch.localizedSubjectName(false)} — Total ${selectedSch.totalMaxMarks.toInt()} (Pass ${selectedSch.passMarks.toInt()})"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = UdbhashNavy
                                )
                                MarksStatusPill(selectedSch.resolvedMarksStatus)
                            }
                            Text(
                                text = tr(
                                    "নীতিমালা: ${policy.localizedPolicyName(true)} • লিখিত ${selectedSch.maxWritten.toInt()} • নৈর্ব্যক্তিক ${selectedSch.maxMcq.toInt()} • ব্যব. ${selectedSch.maxPractical.toInt()} • অন্যান্য ${selectedSch.maxOther.toInt()}",
                                    "Policy: ${policy.localizedPolicyName(false)} • Written ${selectedSch.maxWritten.toInt()} • MCQ ${selectedSch.maxMcq.toInt()} • Pract. ${selectedSch.maxPractical.toInt()} • Other ${selectedSch.maxOther.toInt()}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }

                if (roster.isEmpty()) {
                    item {
                        ExamEmptyStateCard(
                            title = tr("এই শ্রেণিতে কোনো শিক্ষার্থী পাওয়া যায়নি", "No Students Found in This Class"),
                            description = tr(
                                "শিক্ষার্থী ডিরেক্টরিতে এই শ্রেণি ও শিক্ষাবর্ষের সক্রিয় শিক্ষার্থী যুক্ত করুন।",
                                "Add active students for this class and academic session in the Student Directory."
                            )
                        )
                    }
                } else {
                    items(roster, key = { it.studentId }) { student ->
                        val draft = getDraftForStudent(student)
                        val w = draft.written.toDoubleOrNull() ?: 0.0
                        val m = draft.mcq.toDoubleOrNull() ?: 0.0
                        val p = draft.practical.toDoubleOrNull() ?: 0.0
                        val o = draft.other.toDoubleOrNull() ?: 0.0
                        val validationError = ExamResultCalculator.validateMarkInput(w, m, p, o, selectedSch)
                        val liveScore = ExamResultCalculator.evaluateSubjectMark(w, m, p, o, selectedSch, policy)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("marks_row_${student.studentId}"),
                            shape = RoundedCornerShape(14.dp),
                            color = UdbhashPureWhite,
                            border = BorderStroke(1.dp, if (validationError != null) UdbhashDangerRed else UdbhashCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${student.rollNumber}. ${student.fullName}",
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = UdbhashNavy
                                        )
                                        Text(
                                            text = tr(
                                                "আইডি: ${student.studentId} • ${localizeSection(student.section)}",
                                                "ID: ${student.studentId} • ${localizeSection(student.section)}"
                                            ),
                                            fontFamily = BrandDisplayFontFamily,
                                            fontSize = 12.sp,
                                            color = UdbhashSlateText
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (liveScore.isPassed) UdbhashSuccessBg else UdbhashSoftSurface
                                    ) {
                                        Text(
                                            text = "${formatScoreUi(liveScore.totalMarks)} | ${liveScore.letterGrade} (${liveScore.gradePoint})",
                                            fontFamily = BrandDisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (liveScore.isPassed) UdbhashSuccessGreen else UdbhashDangerRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (selectedSch.maxWritten > 0) {
                                        OutlinedTextField(
                                            value = draft.written,
                                            onValueChange = { onUpdateDraft(student.studentId, it, draft.mcq, draft.practical, draft.other, draft.remarks) },
                                            enabled = !isLockedPublished,
                                            singleLine = true,
                                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.5.sp),
                                            colors = udbhashInputColors(),
                                            shape = RoundedCornerShape(12.dp),
                                            label = { Text(tr("লিখিত (${selectedSch.maxWritten.toInt()})", "Written (${selectedSch.maxWritten.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("mark_written_${student.studentId}")
                                        )
                                    }
                                    if (selectedSch.maxMcq > 0) {
                                        OutlinedTextField(
                                            value = draft.mcq,
                                            onValueChange = { onUpdateDraft(student.studentId, draft.written, it, draft.practical, draft.other, draft.remarks) },
                                            enabled = !isLockedPublished,
                                            singleLine = true,
                                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.5.sp),
                                            colors = udbhashInputColors(),
                                            shape = RoundedCornerShape(12.dp),
                                            label = { Text(tr("নৈর্ব্য. (${selectedSch.maxMcq.toInt()})", "MCQ (${selectedSch.maxMcq.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("mark_mcq_${student.studentId}")
                                        )
                                    }
                                    if (selectedSch.maxPractical > 0) {
                                        OutlinedTextField(
                                            value = draft.practical,
                                            onValueChange = { onUpdateDraft(student.studentId, draft.written, draft.mcq, it, draft.other, draft.remarks) },
                                            enabled = !isLockedPublished,
                                            singleLine = true,
                                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.5.sp),
                                            colors = udbhashInputColors(),
                                            shape = RoundedCornerShape(12.dp),
                                            label = { Text(tr("ব্যব. (${selectedSch.maxPractical.toInt()})", "Pract. (${selectedSch.maxPractical.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("mark_practical_${student.studentId}")
                                        )
                                    }
                                    if (selectedSch.maxOther > 0) {
                                        OutlinedTextField(
                                            value = draft.other,
                                            onValueChange = { onUpdateDraft(student.studentId, draft.written, draft.mcq, draft.practical, it, draft.remarks) },
                                            enabled = !isLockedPublished,
                                            singleLine = true,
                                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.5.sp),
                                            colors = udbhashInputColors(),
                                            shape = RoundedCornerShape(12.dp),
                                            label = { Text(tr("অন্য (${selectedSch.maxOther.toInt()})", "Other (${selectedSch.maxOther.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp).testTag("mark_other_${student.studentId}")
                                        )
                                    }
                                }

                                if (validationError != null) {
                                    Text(validationError, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashDangerRed)
                                }
                            }
                        }
                    }

                    if (!isLockedPublished) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onSaveDraft,
                                    enabled = !uiState.isSubmitting,
                                    border = BorderStroke(1.dp, UdbhashAccentInk),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("marks_save_draft_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("খসড়া সংরক্ষণ", "Save Draft"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UdbhashAccentInk)
                                }

                                Button(
                                    onClick = onSubmitMarks,
                                    enabled = !uiState.isSubmitting,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = UdbhashRoyalBlue,
                                        contentColor = UdbhashOnPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("marks_submit_approval_button")
                                ) {
                                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("অনুমোদনের জন্য জমা", "Submit for Approval"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = tr(
                                    "এই বিষয়ের নম্বর চূড়ান্তভাবে প্রকাশিত। পরিবর্তনের জন্য অ্যাডমিনের নিয়ন্ত্রিত সংশোধন প্রয়োজন।",
                                    "Marks for this subject are published. Admin audit-tracked correction is required for changes."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashWarningAmber
                            )
                        }
                    }
                }
            }

            if (uiState.auditLogs.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = UdbhashNavy, modifier = Modifier.size(18.dp))
                        Text(
                            tr("নম্বর সংশোধন অডিট লগ (${uiState.auditLogs.size})", "Mark Correction Audit Log (${uiState.auditLogs.size})"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                    }
                }
                items(uiState.auditLogs.take(15)) { log ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${log.studentName} (${log.subjectCode}): ${formatScoreUi(log.previousMarks)} -> ${formatScoreUi(log.newMarks)}",
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = UdbhashNavy
                            )
                            Text(tr("কারণ: ${log.reason}", "Reason: ${log.reason}"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                            Text(tr("পরিবর্তনকারী: ${log.changedByName} (${log.changedByRole})", "Modified By: ${log.changedByName} (${log.changedByRole})"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashAccentInk)
                        }
                    }
                }
            }
        }
    }
}
