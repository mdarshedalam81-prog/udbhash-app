package com.example.ui.exam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExamLifecycleStatus
import com.example.model.ExamResultOutcome
import com.example.model.GradeRuleBracket
import com.example.model.GradingPolicyRecord
import com.example.model.MarksSubmissionStatus
import com.example.model.StudentExamMarkRecord
import com.example.model.StudentExamResultRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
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
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import java.util.Locale

@Composable
fun ExamHeaderBanner(
    title: String,
    subtitle: String,
    badgeLabel: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = com.example.ui.theme.IconAmber.copy(alpha = 0.12f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = com.example.ui.theme.IconAmber,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = UdbhashNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = com.example.ui.theme.WarmPrimaryYellow,
                    border = BorderStroke(1.dp, Color(0xFFE5BE2A))
                ) {
                    Text(
                        text = badgeLabel,
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashOnPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = value,
                fontFamily = BrandDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy
            )
            Text(
                text = label,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashSlateText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ExamLifecycleStatusChip(status: ExamLifecycleStatus) {
    val (bg, fg) = when (status) {
        ExamLifecycleStatus.PUBLISHED -> UdbhashSuccessBg to UdbhashSuccessGreen
        ExamLifecycleStatus.APPROVED, ExamLifecycleStatus.ROUTINE_PUBLISHED -> UdbhashSoftSurface to UdbhashAccentInk
        ExamLifecycleStatus.UNDER_REVIEW, ExamLifecycleStatus.MARKS_ENTRY -> UdbhashWarningBg to UdbhashWarningAmber
        ExamLifecycleStatus.CANCELLED -> UdbhashDangerBg to UdbhashDangerRed
        ExamLifecycleStatus.DRAFT -> UdbhashSoftSurface to UdbhashMutedText
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = tr(status.titleBn, status.titleEn),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MarksStatusPill(status: MarksSubmissionStatus) {
    val (bg, fg) = when (status) {
        MarksSubmissionStatus.PUBLISHED, MarksSubmissionStatus.APPROVED -> UdbhashSuccessBg to UdbhashSuccessGreen
        MarksSubmissionStatus.SUBMITTED -> UdbhashSoftSurface to UdbhashAccentInk
        MarksSubmissionStatus.DRAFT -> UdbhashWarningBg to UdbhashWarningAmber
    }
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = tr(status.titleBn, status.titleEn),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ExamFeedbackBanner(
    feedbackMessage: String?,
    errorMessage: String?,
    exportedPdf: MarksheetPdfExportResult?,
    onOpenPdfClick: (MarksheetPdfExportResult) -> Unit,
    onDismissMessages: () -> Unit
) {
    val closeDesc = tr("বন্ধ করুন", "Close")
    if (errorMessage != null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_error_banner"),
            shape = RoundedCornerShape(12.dp),
            color = UdbhashDangerBg,
            border = BorderStroke(1.dp, UdbhashDangerRed.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = UdbhashDangerRed)
                Text(
                    text = errorMessage,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashDangerRed,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissMessages) {
                    Icon(Icons.Rounded.Close, contentDescription = closeDesc, tint = UdbhashDangerRed, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    if (feedbackMessage != null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exam_feedback_banner"),
            shape = RoundedCornerShape(12.dp),
            color = UdbhashSuccessBg,
            border = BorderStroke(1.dp, UdbhashSuccessGreen.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashSuccessGreen)
                    Text(
                        text = feedbackMessage,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissMessages) {
                        Icon(Icons.Rounded.Close, contentDescription = closeDesc, tint = UdbhashSuccessGreen, modifier = Modifier.size(18.dp))
                    }
                }
                if (exportedPdf?.contentUri != null) {
                    OutlinedButton(
                        onClick = { onOpenPdfClick(exportedPdf) },
                        border = BorderStroke(1.dp, UdbhashSuccessGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("exam_open_pdf_button")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("PDF নম্বরপত্র খুলুন (${exportedPdf.fileName})", "Open Marksheet PDF (${exportedPdf.fileName})"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashSuccessGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExamEmptyStateCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.School, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(32.dp))
            Text(text = title, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashNavy)
            Text(text = description, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
        }
    }
}

@Composable
fun OfficialMarksheetCard(
    result: StudentExamResultRecord,
    onExportPdfClick: () -> Unit,
    isSubmitting: Boolean,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val isPassed = result.resolvedOutcome == ExamResultOutcome.PASSED
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("marksheet_card_${result.studentId}_${result.examId}"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.examName,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "${result.studentName} • ${localizeClass(result.className)} (${localizeSection(result.sectionName)}) • রোল: ${result.rollNumber}",
                            "${result.studentName} • ${localizeClass(result.className)} (${localizeSection(result.sectionName)}) • Roll: ${result.rollNumber}"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPassed) UdbhashSuccessBg else UdbhashDangerBg
                ) {
                    Text(
                        text = if (isPassed) {
                            tr("জিপিএ ${String.format(Locale.US, "%.2f", result.gpa)} (${result.finalGrade})", "GPA ${String.format(Locale.US, "%.2f", result.gpa)} (${result.finalGrade})")
                        } else {
                            tr("অকৃতকার্য (${result.finalGrade})", "Failed (${result.finalGrade})")
                        },
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isPassed) UdbhashSuccessGreen else UdbhashDangerRed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Summary metrics row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UdbhashSoftSurface, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(tr("মোট নম্বর", "Total Marks"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(
                        "${formatScoreUi(result.totalObtainedMarks)} / ${formatScoreUi(result.totalMaxMarks)}",
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = UdbhashNavy
                    )
                }
                Column {
                    Text(tr("শতাংশ", "Percentage"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(
                        "${String.format(Locale.US, "%.1f", result.overallPercentage)}%",
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = UdbhashAccentInk
                    )
                }
                Column {
                    Text(tr("মেধা স্থান", "Merit Rank"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(
                        if (result.meritRank > 0) tr("${result.meritRank} তম", "#${result.meritRank}") else "—",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = UdbhashNavy
                    )
                }
            }

            // Subject breakdown
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    tr("বিষয়ভিত্তিক নম্বর ও গ্রেড:", "Subject-wise Marks & Grades:"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = UdbhashNavy
                )
                result.subjectSummaries.forEach { sub ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(UdbhashSoftSurface.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${sub.localizedSubjectName(isBn)}${if (sub.isOptional) tr(" (ঐচ্ছিক)", " (Optional)") else ""}",
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "লিখিত ${formatScoreUi(sub.writtenMarks)} • নৈর্ব্যক্তিক ${formatScoreUi(sub.mcqMarks)} • ব্যব. ${formatScoreUi(sub.practicalMarks)} • অন্যান্য ${formatScoreUi(sub.otherMarks)}",
                                    "Written ${formatScoreUi(sub.writtenMarks)} • MCQ ${formatScoreUi(sub.mcqMarks)} • Pract. ${formatScoreUi(sub.practicalMarks)} • Other ${formatScoreUi(sub.otherMarks)}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = UdbhashSlateText
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${formatScoreUi(sub.totalMarks)}/${formatScoreUi(sub.maxMarks)}",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = UdbhashNavy
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (sub.isPassed) UdbhashSuccessBg else UdbhashDangerBg
                            ) {
                                Text(
                                    text = "${sub.letterGrade} (${String.format(Locale.US, "%.1f", sub.gradePoint)})",
                                    fontFamily = BrandDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (sub.isPassed) UdbhashSuccessGreen else UdbhashDangerRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (result.correctionReason.isNotBlank()) {
                Text(
                    text = tr("সংশোধন নোট: ${result.correctionReason}", "Correction Note: ${result.correctionReason}"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashWarningAmber
                )
            }

            Button(
                onClick = onExportPdfClick,
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("download_marksheet_pdf_${result.studentId}_${result.examId}")
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("নম্বরপত্র PDF ডাউনলোড করুন", "Download Marksheet PDF"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
            }
        }
    }
}

@Composable
fun GradingPolicyEditorDialog(
    initialPolicy: GradingPolicyRecord,
    onDismiss: () -> Unit,
    onSave: (GradingPolicyRecord) -> Unit
) {
    val isBn = isBengali()
    var policyName by remember { mutableStateOf(initialPolicy.localizedPolicyName(isBn)) }
    var scaleMaxText by remember { mutableStateOf(initialPolicy.scaleMaxGpa.toString()) }
    var optionalEnabled by remember { mutableStateOf(initialPolicy.optionalSubjectEnabled) }
    var optionalThresholdText by remember { mutableStateOf(initialPolicy.optionalSubjectThresholdGp.toString()) }
    var requireAllCompulsoryPass by remember { mutableStateOf(initialPolicy.requireAllCompulsoryPass) }
    var requireComponentPass by remember { mutableStateOf(initialPolicy.requireComponentWisePass) }
    var makeDefault by remember { mutableStateOf(initialPolicy.isDefault) }
    var rules by remember { mutableStateOf(initialPolicy.gradeRules.ifEmpty { GradingPolicyRecord.nctbFivePointTemplate().gradeRules }) }
    var localError by remember { mutableStateOf<String?>(null) }

    val invalidInputError = tr("সঠিক নাম ও সংখ্যা প্রদান করুন।", "Enter a valid name and numeric values.")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = tr("গ্রেডিং নীতিমালা কনফিগারেশন", "Grading Policy Configuration"),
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
                if (localError != null) {
                    Text(localError!!, fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashDangerRed)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val tpl = GradingPolicyRecord.nctbFivePointTemplate()
                            policyName = tpl.localizedPolicyName(isBn)
                            scaleMaxText = "5.0"
                            optionalEnabled = true
                            optionalThresholdText = "2.0"
                            rules = tpl.gradeRules
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            tr("৫.০০ স্কেল", "5.00 Scale"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val tpl = GradingPolicyRecord.universityFourPointTemplate()
                            policyName = tpl.localizedPolicyName(isBn)
                            scaleMaxText = "4.0"
                            optionalEnabled = false
                            optionalThresholdText = "0.0"
                            rules = tpl.gradeRules
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            tr("৪.০০ স্কেল", "4.00 Scale"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedTextField(
                    value = policyName,
                    onValueChange = { policyName = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(tr("নীতিমালার নাম", "Policy Name"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("policy_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scaleMaxText,
                        onValueChange = { scaleMaxText = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = {
                            Text(
                                tr("সর্বোচ্চ জিপিএ", "Max GPA"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = optionalThresholdText,
                        onValueChange = { optionalThresholdText = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = {
                            Text(
                                tr("ঐচ্ছিক সীমা", "Bonus Min"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = optionalEnabled, onCheckedChange = { optionalEnabled = it })
                    Text(tr("ঐচ্ছিক বিষয়ের অতিরিক্ত জিপিএ যোগ হবে", "Add optional subject bonus GP"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = requireAllCompulsoryPass, onCheckedChange = { requireAllCompulsoryPass = it })
                    Text(tr("সকল আবশ্যিক বিষয়ে পৃথকভাবে পাস বাধ্যতামূলক", "Require pass in all compulsory subjects"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = requireComponentPass, onCheckedChange = { requireComponentPass = it })
                    Text(tr("লিখিত/নৈর্ব্যক্তিক/ব্যবহারিক অংশে ন্যূনতম পাস প্রযোজ্য", "Require minimum pass per component"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = makeDefault, onCheckedChange = { makeDefault = it })
                    Text(tr("ডিফল্ট নীতিমালা হিসেবে সেট করুন", "Set as default policy"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashNavy)
                }
                HorizontalDivider(color = UdbhashCardBorder)
                Text(
                    tr("গ্রেড ব্র্যাকেট সমূহ (শতাংশ ও জিপি):", "Grade Brackets (% & GP):"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
                rules.forEachIndexed { idx, r ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = r.letterGrade,
                            onValueChange = { next ->
                                rules = rules.toMutableList().also { it[idx] = r.copy(letterGrade = next) }
                            },
                            singleLine = true,
                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                            colors = udbhashInputColors(),
                            shape = RoundedCornerShape(10.dp),
                            label = { Text(tr("গ্রেড", "Grade"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier
                                .weight(0.9f)
                                .defaultMinSize(minHeight = 54.dp)
                        )
                        OutlinedTextField(
                            value = r.minPercentage.toInt().toString(),
                            onValueChange = { next ->
                                val num = next.toDoubleOrNull() ?: r.minPercentage
                                rules = rules.toMutableList().also { it[idx] = r.copy(minPercentage = num) }
                            },
                            singleLine = true,
                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                            colors = udbhashInputColors(),
                            shape = RoundedCornerShape(10.dp),
                            label = { Text(tr("ন্যূন%", "Min%"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 54.dp)
                        )
                        OutlinedTextField(
                            value = r.maxPercentage.toInt().toString(),
                            onValueChange = { next ->
                                val num = next.toDoubleOrNull() ?: r.maxPercentage
                                rules = rules.toMutableList().also { it[idx] = r.copy(maxPercentage = num) }
                            },
                            singleLine = true,
                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                            colors = udbhashInputColors(),
                            shape = RoundedCornerShape(10.dp),
                            label = { Text(tr("সর্বো%", "Max%"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 54.dp)
                        )
                        OutlinedTextField(
                            value = r.gradePoint.toString(),
                            onValueChange = { next ->
                                val gp = next.toDoubleOrNull() ?: r.gradePoint
                                rules = rules.toMutableList().also { it[idx] = r.copy(gradePoint = gp) }
                            },
                            singleLine = true,
                            textStyle = udbhashInputTextStyle().copy(fontSize = 14.sp),
                            colors = udbhashInputColors(),
                            shape = RoundedCornerShape(10.dp),
                            label = { Text(tr("জিপি", "GP"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(0.9f)
                                .defaultMinSize(minHeight = 54.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val scale = scaleMaxText.toDoubleOrNull()
                    val thresh = optionalThresholdText.toDoubleOrNull()
                    if (policyName.isBlank() || scale == null || thresh == null) {
                        localError = invalidInputError
                        return@Button
                    }
                    onSave(
                        initialPolicy.copy(
                            policyName = policyName.trim(),
                            scaleMaxGpa = scale,
                            optionalSubjectEnabled = optionalEnabled,
                            optionalSubjectThresholdGp = thresh,
                            requireAllCompulsoryPass = requireAllCompulsoryPass,
                            requireComponentWisePass = requireComponentPass,
                            isDefault = makeDefault,
                            gradeRules = rules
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
                    .testTag("save_grading_policy_button")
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
fun PublishedMarkCorrectionDialog(
    mark: StudentExamMarkRecord,
    onDismiss: () -> Unit,
    onConfirm: (Double, Double, Double, Double, String) -> Unit
) {
    val isBn = isBengali()
    var written by remember { mutableStateOf(formatScoreUi(mark.writtenMarks)) }
    var mcq by remember { mutableStateOf(formatScoreUi(mark.mcqMarks)) }
    var practical by remember { mutableStateOf(formatScoreUi(mark.practicalMarks)) }
    var other by remember { mutableStateOf(formatScoreUi(mark.otherMarks)) }
    var reason by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val invalidNumberErr = tr("বৈধ সংখ্যা লিখুন।", "Please enter valid numbers.")
    val reasonRequiredErr = tr("সংশোধনের কারণ উল্লেখ করা বাধ্যতামূলক।", "Reason is mandatory for mark correction.")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = UdbhashWarningAmber)
                Text(
                    tr("নিয়ন্ত্রিত নম্বর সংশোধন", "Audit-Tracked Mark Correction"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            }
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
                    "${mark.studentName} • ${mark.localizedSubjectName(isBn)}",
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = UdbhashNavy
                )
                if (errorText != null) {
                    Text(errorText!!, fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashDangerRed)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = written,
                        onValueChange = { written = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("লিখিত (${mark.maxWritten.toInt()})", "Written (${mark.maxWritten.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = mcq,
                        onValueChange = { mcq = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("নৈর্ব্যক্তিক (${mark.maxMcq.toInt()})", "MCQ (${mark.maxMcq.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = practical,
                        onValueChange = { practical = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("ব্যব. (${mark.maxPractical.toInt()})", "Pract. (${mark.maxPractical.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = other,
                        onValueChange = { other = it },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        label = { Text(tr("অন্য (${mark.maxOther.toInt()})", "Other (${mark.maxOther.toInt()})"), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(tr("সংশোধনের কারণ (বাধ্যতামূলক) *", "Correction Reason (Required) *"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("correction_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = written.toDoubleOrNull()
                    val m = mcq.toDoubleOrNull()
                    val p = practical.toDoubleOrNull()
                    val o = other.toDoubleOrNull()
                    if (w == null || m == null || p == null || o == null) {
                        errorText = invalidNumberErr
                        return@Button
                    }
                    if (reason.isBlank()) {
                        errorText = reasonRequiredErr
                        return@Button
                    }
                    onConfirm(w, m, p, o, reason.trim())
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashWarningAmber,
                    contentColor = UdbhashOnPrimary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_mark_correction_button")
            ) {
                Text(tr("সংশোধন ও পুনঃহিসাব", "Update & Recalculate"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold)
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

fun formatScoreUi(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
