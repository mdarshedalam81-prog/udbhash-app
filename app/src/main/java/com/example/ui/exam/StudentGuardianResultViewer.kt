package com.example.ui.exam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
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
import com.example.model.StudentExamResultRecord
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr

@Composable
fun StudentGuardianResultViewer(
    uiState: ExamUiState,
    onSelectChild: (String) -> Unit,
    onExportPdf: (StudentExamResultRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val isGuardian = uiState.userRole == UserRole.GUARDIAN
    val children = uiState.guardianLinkedChildren
    val publishedResults = uiState.visibleResultsForRole
    val publishedRoutines = uiState.schedules.filter { it.routinePublished }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_guardian_result_viewer"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ExamHeaderBanner(
                title = if (isGuardian) {
                    tr("সন্তানের প্রকাশিত ফলাফল ও নম্বরপত্র", "Child's Published Results & Marksheet")
                } else {
                    tr("আমার পরীক্ষার ফলাফল ও নম্বরপত্র", "My Exam Results & Marksheet")
                },
                subtitle = if (isGuardian) {
                    tr("অভিভাবক যাচাইকৃত সন্তানের প্রকাশিত একাডেমিক ট্রান্সক্রিপ্ট", "Guardian-verified published academic transcript")
                } else {
                    tr("আনুষ্ঠানিকভাবে প্রকাশিত ফলাফল ও PDF ডাউনলোড", "Officially published results & PDF download")
                },
                badgeLabel = if (isGuardian) tr("অভিভাবক", "GUARDIAN") else tr("শিক্ষার্থী", "STUDENT")
            )
        }

        // Multi-child selector for Guardians
        if (isGuardian && children.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = UdbhashRoyalBlue)
                        Text(tr("সন্তান নির্বাচন করুন:", "Select Child:"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = UdbhashNavy)
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        children.forEach { child ->
                            FilterChip(
                                selected = uiState.activeChildStudentId == child.studentId,
                                onClick = { onSelectChild(child.studentId) },
                                label = { Text(tr("${child.fullName} (রোল ${child.rollNumber})", "${child.fullName} (Roll ${child.rollNumber})"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                                modifier = Modifier.testTag("guardian_child_chip_${child.studentId}")
                            )
                        }
                    }
                }
            }
        }

        // Strict Published-only privacy notice when no published results exist yet
        if (publishedResults.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("unpublished_results_privacy_notice"),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashWarningBg,
                    border = BorderStroke(1.dp, UdbhashWarningAmber.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = UdbhashWarningAmber)
                            Text(
                                text = tr("প্রকাশিত ফলাফল এখনও পাওয়া যায়নি", "No Published Results Yet"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                        }
                        Text(
                            text = tr(
                                "বিদ্যালয় কর্তৃপক্ষ আনুষ্ঠানিকভাবে ফলাফল প্রকাশ না করা পর্যন্ত খসড়া বা পর্যালোচনাধীন নম্বর গোপন থাকে। ফলাফল প্রকাশিত হলে স্বয়ংক্রিয়ভাবে এখানে প্রদর্শিত হবে।",
                                "Draft and under-review marks remain confidential until officially published by school administration. Published results will appear here automatically."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    text = tr("প্রকাশিত নম্বরপত্র (${publishedResults.size})", "Published Marksheets (${publishedResults.size})"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
            }
            items(publishedResults, key = { it.id.ifBlank { "${it.examId}_${it.studentId}" } }) { result ->
                OfficialMarksheetCard(
                    result = result,
                    onExportPdfClick = { onExportPdf(result) },
                    isSubmitting = uiState.isSubmitting
                )
            }
        }

        // Published Exam Routines section
        if (publishedRoutines.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = UdbhashRoyalBlue)
                    Text(
                        tr("প্রকাশিত পরীক্ষার সময়সূচি (${publishedRoutines.size})", "Published Exam Routines (${publishedRoutines.size})"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                }
            }
            items(publishedRoutines, key = { it.id }) { sch ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${sch.localizedSubjectName(isBn)} (${sch.subjectCode}) — ${localizeClass(sch.className)}",
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "তারিখ: ${sch.examDate} • সময়: ${sch.startTime} - ${sch.endTime} • কক্ষ: ${sch.roomNumber.ifBlank { "—" }}",
                                "Date: ${sch.examDate} • Time: ${sch.startTime} - ${sch.endTime} • Room: ${sch.roomNumber.ifBlank { "—" }}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        }
    }
}
