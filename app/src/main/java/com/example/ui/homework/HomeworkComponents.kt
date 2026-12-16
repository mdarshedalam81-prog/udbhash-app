package com.example.ui.homework

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalPickedFile
import com.example.model.HomeworkAssignmentStatus
import com.example.model.HomeworkAttachment
import com.example.model.HomeworkAttachmentValidator
import com.example.model.HomeworkDueState
import com.example.model.HomeworkSubmissionStatus
import com.example.model.LearningMaterialType
import com.example.model.SubmissionHistoryEntry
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
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr

@Composable
fun HomeworkHeroBanner(
    titleBn: String,
    subtitleBn: String,
    metrics: List<Pair<String, String>>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashBrandDark,
        border = BorderStroke(1.dp, UdbhashBrandDivider)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = titleBn,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashWhiteText
            )
            Text(
                text = subtitleBn,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashCyanBright
            )
            if (metrics.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    metrics.forEach { (label, value) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashWhiteText.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, UdbhashCyanBright.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = value,
                                    fontFamily = BrandDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashWhiteText
                                )
                                Text(
                                    text = label,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashWhiteText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeworkFeedbackBanner(
    feedbackMessage: String?,
    errorMessage: String?,
    uploadProgressLabel: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (uploadProgressLabel != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("homework_upload_progress_banner"),
                shape = RoundedCornerShape(12.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashAccentInk.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = uploadProgressLabel,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = UdbhashNavy
                    )
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = UdbhashAccentInk,
                        trackColor = UdbhashCardBorder
                    )
                }
            }
        }
        if (!feedbackMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("homework_success_banner"),
                shape = RoundedCornerShape(12.dp),
                color = UdbhashSuccessBg,
                border = BorderStroke(1.dp, UdbhashSuccessGreen.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashSuccessGreen)
                    Text(
                        text = feedbackMessage,
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = tr("বন্ধ করুন", "Close"), tint = UdbhashSlateText)
                    }
                }
            }
        }
        if (!errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("homework_error_banner"),
                shape = RoundedCornerShape(12.dp),
                color = UdbhashDangerBg,
                border = BorderStroke(1.dp, UdbhashDangerRed.copy(alpha = 0.45f))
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
                        fontSize = 13.sp,
                        color = UdbhashDangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = tr("বন্ধ করুন", "Close"), tint = UdbhashDangerRed)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeworkStatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = label,
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AssignmentStatusBadge(status: HomeworkAssignmentStatus) {
    val (bg, fg) = when (status) {
        HomeworkAssignmentStatus.DRAFT -> UdbhashWarningBg to UdbhashWarningAmber
        HomeworkAssignmentStatus.PUBLISHED -> UdbhashSuccessBg to UdbhashSuccessGreen
        HomeworkAssignmentStatus.CLOSED -> UdbhashSoftSurface to UdbhashSlateText
        HomeworkAssignmentStatus.CANCELLED -> UdbhashDangerBg to UdbhashDangerRed
    }
    HomeworkStatusPill(label = status.localizedTitle(isBengali()), containerColor = bg, contentColor = fg)
}

@Composable
fun SubmissionStatusBadge(status: HomeworkSubmissionStatus) {
    val (bg, fg) = when (status) {
        HomeworkSubmissionStatus.DRAFT -> UdbhashSoftSurface to UdbhashSlateText
        HomeworkSubmissionStatus.SUBMITTED -> UdbhashAccentInk.copy(alpha = 0.14f) to UdbhashAccentInk
        HomeworkSubmissionStatus.REVIEWED -> UdbhashCyan.copy(alpha = 0.15f) to UdbhashCyan
        HomeworkSubmissionStatus.NEEDS_IMPROVEMENT -> UdbhashWarningBg to UdbhashWarningAmber
        HomeworkSubmissionStatus.COMPLETED -> UdbhashSuccessBg to UdbhashSuccessGreen
    }
    HomeworkStatusPill(label = status.localizedTitle(isBengali()), containerColor = bg, contentColor = fg)
}

@Composable
fun DueStateBadge(dueState: HomeworkDueState) {
    val (bg, fg) = when (dueState) {
        HomeworkDueState.UPCOMING -> UdbhashSoftSurface to UdbhashAccentInk
        HomeworkDueState.DUE_SOON -> UdbhashWarningBg to UdbhashWarningAmber
        HomeworkDueState.OVERDUE -> UdbhashDangerBg to UdbhashDangerRed
    }
    HomeworkStatusPill(label = dueState.localizedTitle(isBengali()), containerColor = bg, contentColor = fg)
}

@Composable
fun MaterialTypeBadge(type: LearningMaterialType) {
    val (bg, fg) = when (type) {
        LearningMaterialType.PDF -> UdbhashDangerBg to UdbhashDangerRed
        LearningMaterialType.DOCUMENT -> UdbhashSoftSurface to UdbhashAccentInk
        LearningMaterialType.IMAGE -> UdbhashSuccessBg to UdbhashSuccessGreen
        LearningMaterialType.VIDEO -> UdbhashWarningBg to UdbhashWarningAmber
    }
    HomeworkStatusPill(label = type.localizedTitle(isBengali()), containerColor = bg, contentColor = fg)
}

@Composable
fun HomeworkEmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.AutoMirrored.Rounded.Assignment,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("homework_empty_state_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = UdbhashAccentInk,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashMutedText
            )
        }
    }
}

@Composable
fun HomeworkAttachmentChip(
    attachment: HomeworkAttachment,
    onOpenClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.fileName,
                    fontFamily = BrandDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = UdbhashNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = HomeworkAttachmentValidator.formatByteSize(attachment.sizeBytes),
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashMutedText
                )
            }
            IconButton(onClick = onOpenClick) {
                Icon(Icons.Rounded.Download, contentDescription = tr("ডাউনলোড বা দেখুন", "Download or view"), tint = UdbhashAccentInk)
            }
            if (onRemoveClick != null) {
                IconButton(onClick = onRemoveClick) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("সরান", "Remove"), tint = UdbhashDangerRed)
                }
            }
        }
    }
}

@Composable
fun LocalPickedFileChip(
    picked: LocalPickedFile,
    onRemoveClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = UdbhashWarningBg,
        border = BorderStroke(1.dp, UdbhashWarningAmber.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = UdbhashWarningAmber, modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = picked.fileName,
                    fontFamily = BrandDisplayFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = UdbhashNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tr(
                        "${HomeworkAttachmentValidator.formatByteSize(picked.sizeBytes)} • আপলোডের জন্য প্রস্তুত",
                        "${HomeworkAttachmentValidator.formatByteSize(picked.sizeBytes)} • Ready to upload"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashWarningAmber
                )
            }
            IconButton(onClick = onRemoveClick) {
                Icon(Icons.Rounded.Close, contentDescription = tr("বাতিল করুন", "Remove"), tint = UdbhashDangerRed)
            }
        }
    }
}

@Composable
fun HomeworkDropdownField(
    label: String,
    selectedText: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UdbhashCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashMutedText
                )
                Text(
                    text = selectedText.ifBlank { tr("নির্বাচন করুন", "Select") },
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = UdbhashNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = UdbhashNavy)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = UdbhashPureWhite
        ) {
            options.forEach { (key, display) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = display,
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelected(key)
                    }
                )
            }
        }
    }
}

@Composable
private fun localizeSubmissionEventType(raw: String): String {
    val isBn = isBengali()
    return when (raw.trim().uppercase()) {
        "SUBMITTED" -> if (isBn) "জমা হয়েছে" else "Submitted"
        "RESUBMITTED" -> if (isBn) "পুনরায় জমা" else "Resubmitted"
        "DRAFT_SAVED" -> if (isBn) "খসড়া সংরক্ষিত" else "Draft Saved"
        else -> HomeworkSubmissionStatus.entries.firstOrNull {
            it.name.equals(raw.trim(), ignoreCase = true)
        }?.localizedTitle(isBn) ?: raw
    }
}

@Composable
fun SubmissionHistoryDialog(
    studentName: String,
    homeworkTitle: String,
    history: List<SubmissionHistoryEntry>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = UdbhashAccentInk)
                Text(
                    text = tr("জমা ও মূল্যায়ন ইতিহাস", "Submission & Evaluation History"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$studentName • $homeworkTitle",
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
                HorizontalDivider(color = UdbhashCardBorder)
                if (history.isEmpty()) {
                    Text(
                        text = tr("এখনো কোনো কার্যক্রম নথিভুক্ত হয়নি।", "No activity recorded yet."),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashMutedText
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history.reversed()) { entry ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = UdbhashSoftSurface,
                                border = BorderStroke(1.dp, UdbhashCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val eventLabel = localizeSubmissionEventType(entry.eventType)
                                        Text(
                                            text = tr(
                                                "প্রচেষ্টা #${entry.attemptNumber} • $eventLabel",
                                                "Attempt #${entry.attemptNumber} • $eventLabel"
                                            ),
                                            fontFamily = BrandDisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = UdbhashAccentInk,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )
                                        if (entry.marksSnapshot != null) {
                                            Text(
                                                text = tr("নম্বর: ${entry.marksSnapshot}", "Marks: ${entry.marksSnapshot}"),
                                                fontFamily = BengaliFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = UdbhashSuccessGreen
                                            )
                                        }
                                    }
                                    if (entry.note.isNotBlank()) {
                                        Text(
                                            text = entry.note,
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.5.sp,
                                            color = UdbhashNavy
                                        )
                                    }
                                    Text(
                                        text = "${entry.actorName} • ${entry.timestampText}",
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        color = UdbhashMutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বন্ধ করুন", "Close"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp)
            }
        }
    )
}
