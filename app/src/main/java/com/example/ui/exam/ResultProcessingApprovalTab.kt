package com.example.ui.exam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExamLifecycleStatus
import com.example.model.ResultApprovalStatus
import com.example.model.StudentExamMarkRecord
import com.example.model.StudentExamResultRecord
import com.example.model.UserRole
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
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr
import java.util.Locale

@Composable
fun ResultProcessingApprovalTab(
    uiState: ExamUiState,
    onSelectExam: (String) -> Unit,
    onProcessResults: (Boolean) -> Unit,
    onPublishResults: () -> Unit,
    onCorrectPublishedMark: (StudentExamMarkRecord, Double, Double, Double, Double, String) -> Unit,
    onExportPdf: (StudentExamResultRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val isAdmin = uiState.userRole == UserRole.ADMIN || uiState.userRole == UserRole.HEAD_TEACHER
    val selectedExam = uiState.selectedExam
    val perf = uiState.selectedClassPerformance
    val examResults = uiState.visibleResultsForRole
    val examSchedules = uiState.selectedExamSchedules
    val examMarks = uiState.studentMarks.filter { it.examId == selectedExam?.id }

    var showPublishConfirm by remember { mutableStateOf(false) }
    var correctingMark by remember { mutableStateOf<StudentExamMarkRecord?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("result_processing_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ExamHeaderBanner(
                title = if (isAdmin) {
                    tr("ফলাফল প্রক্রিয়াকরণ, অনুমোদন ও প্রকাশ", "Result Processing, Approval & Publish")
                } else {
                    tr("শ্রেণি ভিত্তিক ফলাফল প্রতিবেদন", "Class-wise Result Report")
                },
                subtitle = if (isAdmin) {
                    tr("জিপিএ হিসাব, মেধা তালিকা, অনুমোদন ও আনুষ্ঠানিক ফলাফল প্রকাশ", "GPA calculation, merit rank, approval & official result publishing")
                } else {
                    tr("নির্ধারিত শ্রেণির ফলাফল সারসংক্ষেপ ও পরিসংখ্যান", "Result summary and statistics for assigned classes")
                },
                badgeLabel = if (isAdmin) tr("অনুমোদন", "APPROVAL") else tr("প্রতিবেদন", "REPORT")
            )
        }

        if (uiState.visibleExams.isEmpty()) {
            item {
                ExamEmptyStateCard(
                    title = tr("কোনো পরীক্ষা পাওয়া যায়নি", "No Examinations Found"),
                    description = tr(
                        "ফলাফল প্রক্রিয়াকরণের জন্য প্রথমে পরীক্ষা তৈরি ও নম্বর এন্ট্রি সম্পন্ন করুন।",
                        "Create an exam and complete marks entry before processing results."
                    )
                )
            }
        } else {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.visibleExams.forEach { exam ->
                        FilterChip(
                            selected = selectedExam?.id == exam.id,
                            onClick = { onSelectExam(exam.id) },
                            label = { Text("${exam.examName} (${localizeClass(exam.className)})", fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                        )
                    }
                }
            }

            // Class Performance Summary (Strictly 0 when no evaluated students)
            if (perf != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("class_performance_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Assessment, contentDescription = null, tint = UdbhashAccentInk)
                                Text(
                                    tr("শ্রেণিভিত্তিক ফলাফল বিশ্লেষণ (${localizeClass(perf.className)})", "Class Performance Analysis (${localizeClass(perf.className)})"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = UdbhashNavy
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ExamStatCard(
                                    label = tr("মূল্যায়িত", "Evaluated"),
                                    value = perf.totalEvaluatedStudents.toString(),
                                    icon = Icons.Rounded.Verified,
                                    tint = UdbhashAccentInk,
                                    modifier = Modifier.weight(1f)
                                )
                                ExamStatCard(
                                    label = tr("পাসের হার", "Pass Rate"),
                                    value = "${String.format(Locale.US, "%.1f", perf.passRatePercent)}%",
                                    icon = Icons.Rounded.CheckCircle,
                                    tint = UdbhashSuccessGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                ExamStatCard(
                                    label = tr("গড় জিপিএ", "Avg GPA"),
                                    value = String.format(Locale.US, "%.2f", perf.averageGpa),
                                    icon = Icons.Rounded.Calculate,
                                    tint = UdbhashCyan,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Subject marks submission status summary
            if (isAdmin && examSchedules.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                tr("বিষয়ভিত্তিক নম্বর জমার অবস্থা (${examSchedules.size} বিষয়)", "Subject-wise Marks Submission (${examSchedules.size} Subjects)"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            examSchedules.forEach { sch ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${sch.localizedSubjectName(isBn)} (${sch.subjectCode})", fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashNavy)
                                    MarksStatusPill(sch.resolvedMarksStatus)
                                }
                            }
                        }
                    }
                }
            }

            // Admin workflow buttons: Process -> Approve -> Publish
            if (isAdmin && selectedExam != null && selectedExam.resolvedStatus != ExamLifecycleStatus.CANCELLED) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onProcessResults(false) },
                                enabled = !uiState.isSubmitting && examMarks.isNotEmpty(),
                                border = BorderStroke(1.dp, UdbhashAccentInk),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_process_results_button")
                            ) {
                                Text(tr("ফলাফল হিসাব করুন", "Calculate Results"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = UdbhashAccentInk)
                            }
                            Button(
                                onClick = { onProcessResults(true) },
                                enabled = !uiState.isSubmitting && examMarks.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UdbhashRoyalBlue,
                                    contentColor = UdbhashOnPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_approve_results_button")
                            ) {
                                Text(tr("অনুমোদন করুন", "Approve Results"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }

                        if (!selectedExam.resultsPublished) {
                            Button(
                                onClick = { showPublishConfirm = true },
                                enabled = !uiState.isSubmitting && examMarks.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UdbhashSuccessGreen,
                                    contentColor = UdbhashOnPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_publish_results_button")
                            ) {
                                Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("ফলাফল আনুষ্ঠানিকভাবে প্রকাশ করুন", "Publish Official Results"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            }
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = UdbhashSuccessBg
                            ) {
                                Text(
                                    text = tr(
                                        "এই পরীক্ষার ফলাফল প্রকাশিত হয়েছে। নিচে যেকোনো নম্বর সংশোধনের জন্য নিয়ন্ত্রিত সংশোধন ব্যবহার করুন।",
                                        "Results for this exam are published. Use audit-tracked correction below to update any mark."
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSuccessGreen,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Results cards
            if (examResults.isEmpty()) {
                item {
                    ExamEmptyStateCard(
                        title = tr("এখনও কোনো ফলাফল তৈরি হয়নি", "No Results Generated Yet"),
                        description = if (isAdmin) {
                            tr("বিষয়ভিত্তিক নম্বর এন্ট্রি শেষে 'ফলাফল হিসাব করুন' ও 'অনুমোদন করুন' চাপুন।", "After marks entry, tap 'Calculate Results' and 'Approve Results'.")
                        } else {
                            tr("অ্যাডমিন ফলাফল প্রক্রিয়াকরণ করলে এখানে শ্রেণির ফলাফল দেখা যাবে।", "Class results will appear here once Admin processes the exam.")
                        }
                    )
                }
            } else {
                item {
                    Text(
                        tr("মেধা তালিকা ও শিক্ষার্থী ফলাফল (${examResults.size})", "Merit List & Student Results (${examResults.size})"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                }
                items(examResults, key = { it.id.ifBlank { it.studentId } }) { res ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OfficialMarksheetCard(
                            result = res,
                            onExportPdfClick = { onExportPdf(res) },
                            isSubmitting = uiState.isSubmitting
                        )
                        if (isAdmin) {
                            val studentMarksForExam = examMarks.filter { it.studentId == res.studentId }
                            if (studentMarksForExam.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    studentMarksForExam.forEach { m ->
                                        OutlinedButton(
                                            onClick = { correctingMark = m },
                                            border = BorderStroke(1.dp, UdbhashWarningAmber.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("correct_mark_button_${m.studentId}_${m.subjectCode}")
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = UdbhashWarningAmber, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = tr("সংশোধন: ${m.localizedSubjectName(true)}", "Edit: ${m.localizedSubjectName(false)}"),
                                                fontFamily = BengaliFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = UdbhashWarningAmber
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPublishConfirm && selectedExam != null) {
        AlertDialog(
            onDismissRequest = { showPublishConfirm = false },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(24.dp),
            title = { Text(tr("ফলাফল প্রকাশ নিশ্চিতকরণ", "Confirm Result Publication"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = UdbhashNavy) },
            text = {
                Text(
                    text = tr(
                        "${selectedExam.examName}-এর ফলাফল প্রকাশ করলে সংশ্লিষ্ট সকল শিক্ষার্থী ও অভিভাবকের কাছে ফলাফল দৃশ্যমান হবে এবং বিজ্ঞপ্তি পাঠানো হবে। আপনি কি নিশ্চিত?",
                        "Publishing results for ${selectedExam.examName} will make marksheets visible to students & guardians and send notifications. Continue?"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = UdbhashSlateText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPublishConfirm = false
                        onPublishResults()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashSuccessGreen,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_publish_results_button")
                ) {
                    Text(tr("প্রকাশ করুন", "Publish"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPublishConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (correctingMark != null) {
        PublishedMarkCorrectionDialog(
            mark = correctingMark!!,
            onDismiss = { correctingMark = null },
            onConfirm = { w, m, p, o, reason ->
                val target = correctingMark!!
                correctingMark = null
                onCorrectPublishedMark(target, w, m, p, o, reason)
            }
        )
    }
}
