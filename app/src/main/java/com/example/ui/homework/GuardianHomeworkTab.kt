package com.example.ui.homework

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HomeworkDueState
import com.example.model.HomeworkSubmissionRecord
import com.example.model.HomeworkSubmissionStatus
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.tr

@Composable
fun GuardianHomeworkTab(
    uiState: HomeworkUiState,
    viewModel: HomeworkViewModel,
    onOpenChildMaterialsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    var historySubmission by remember { mutableStateOf<HomeworkSubmissionRecord?>(null) }
    val selectedChild = uiState.selectedGuardianChild

    val childAssignments = uiState.visibleAssignments
    val childSubmissions = uiState.visibleSubmissions
    val completedCount = childAssignments.count { hw ->
        val sub = childSubmissions.firstOrNull { it.homeworkId == hw.id }
        sub?.resolvedStatus == HomeworkSubmissionStatus.SUBMITTED ||
            sub?.resolvedStatus == HomeworkSubmissionStatus.REVIEWED ||
            sub?.resolvedStatus == HomeworkSubmissionStatus.COMPLETED
    }
    val pendingAssignments = childAssignments.filter { hw ->
        val sub = childSubmissions.firstOrNull { it.homeworkId == hw.id }
        sub == null || sub.resolvedStatus == HomeworkSubmissionStatus.DRAFT ||
            sub.resolvedStatus == HomeworkSubmissionStatus.NEEDS_IMPROVEMENT
    }
    val urgentPendingCount = pendingAssignments.count {
        it.dueState() == HomeworkDueState.DUE_SOON || it.dueState() == HomeworkDueState.OVERDUE
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("guardian_homework_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeworkHeroBanner(
                titleBn = tr("অভিভাবক বাড়ির কাজ পর্যবেক্ষণ প্যানেল", "Guardian Homework Monitoring Panel"),
                subtitleBn = selectedChild?.let {
                    val clsDisplay = localizeClass(it.className)
                    tr(
                        "${it.fullName} ($clsDisplay • রোল ${it.rollNumber}) — সম্পন্ন ও বকেয়া কাজ পর্যবেক্ষণ করুন",
                        "${it.fullName} ($clsDisplay • Roll ${it.rollNumber}) — Monitor completed & pending work"
                    )
                } ?: tr(
                    "আপনার নিবন্ধিত সন্তানের বাড়ির কাজ, সময়সীমা ও শিক্ষকের মূল্যায়ন দেখুন",
                    "View your child's homework, deadlines, and teacher evaluations"
                ),
                metrics = listOf(
                    tr("মোট কাজ", "Total") to childAssignments.size.toString(),
                    tr("বকেয়া / বাকি", "Pending") to pendingAssignments.size.toString(),
                    tr("জমা / সম্পন্ন", "Submitted") to completedCount.toString()
                )
            )
        }

        if (uiState.guardianChildren.isEmpty()) {
            item {
                val mobileText = uiState.profile.mobileNumber.ifBlank { tr("অনির্ধারিত", "Not set") }
                HomeworkEmptyStateCard(
                    icon = Icons.Rounded.FamilyRestroom,
                    title = tr("কোনো সন্তানের প্রোফাইল যুক্ত পাওয়া যায়নি", "No Child Profile Linked"),
                    subtitle = tr(
                        "শিক্ষার্থীর ভর্তি রেকর্ডে আপনার মোবাইল নম্বরটি ($mobileText) অভিভাবকের নম্বর হিসেবে যুক্ত হলে স্বয়ংক্রিয়ভাবে সন্তানের তালিকা দেখা যাবে।",
                        "Once your mobile number ($mobileText) is linked to a student's admission record, your child's details will appear here automatically."
                    )
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.guardianChildren.forEach { child ->
                        val isSelected = child.studentId == selectedChild?.studentId
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectGuardianChild(child.studentId) },
                            label = {
                                Text(
                                    text = "${child.fullName} (${localizeClass(child.className)})",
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
                                .testTag("gua_child_chip_${child.studentId}")
                        )
                    }
                }
            }

            if (urgentPendingCount > 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gua_deadline_reminder_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashDangerBg,
                        border = BorderStroke(1.dp, UdbhashDangerRed.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = UdbhashDangerRed)
                            Text(
                                text = tr(
                                    "সময়সীমা সতর্কতা: ${selectedChild?.fullName.orEmpty()}-এর $urgentPendingCount টি বাড়ির কাজের শেষ তারিখ নিকটবর্তী বা অতিক্রান্ত হয়েছে।",
                                    "Deadline Alert: ${selectedChild?.fullName.orEmpty()} has $urgentPendingCount pending assignment(s) nearing or past the deadline."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = UdbhashDangerRed,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                val childClassDisplay = selectedChild?.className?.let { localizeClass(it) }.orEmpty()
                OutlinedButton(
                    onClick = onOpenChildMaterialsClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("gua_open_child_materials_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(
                            "$childClassDisplay-এর ডিজিটাল পাঠ উপকরণ দেখুন (${uiState.visibleLearningMaterials.size})",
                            "View $childClassDisplay Learning Materials (${uiState.visibleLearningMaterials.size})"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp
                    )
                }
            }

            if (childAssignments.isEmpty()) {
                item {
                    val childClassDisplay = selectedChild?.className?.let { localizeClass(it) }.orEmpty()
                    HomeworkEmptyStateCard(
                        title = tr("সন্তানের কোনো প্রকাশিত বাড়ির কাজ নেই", "No Published Homework"),
                        subtitle = tr(
                            "$childClassDisplay-এর শিক্ষক নতুন বাড়ির কাজ প্রকাশ করলে এখানে তালিকা দেখা যাবে।",
                            "New assignments for $childClassDisplay will appear here once published by teachers."
                        )
                    )
                }
            } else {
                items(childAssignments, key = { it.id }) { hw ->
                    val sub = childSubmissions.firstOrNull { it.homeworkId == hw.id }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gua_homework_card_${hw.id}"),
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
                                    text = "${hw.localizedSubjectName(isBn)} • ${hw.chapterName}",
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = UdbhashAccentInk,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                if (sub != null) {
                                    SubmissionStatusBadge(sub.resolvedStatus)
                                } else {
                                    HomeworkStatusPill(
                                        label = tr("জমা হয়নি", "Not Submitted"),
                                        containerColor = UdbhashWarningBg,
                                        contentColor = UdbhashWarningAmber
                                    )
                                }
                            }

                            Text(
                                text = hw.title,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(
                                        "শেষ তারিখ: ${hw.dueDate} (${hw.dueTime})",
                                        "Due: ${hw.dueDate} (${hw.dueTime})"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.5.sp,
                                    color = UdbhashSlateText,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                DueStateBadge(hw.dueState())
                            }

                            if (sub != null && sub.submittedAtText.isNotBlank()) {
                                Text(
                                    text = tr(
                                        "জমা দিয়েছে: ${sub.submittedAtText} (প্রচেষ্টা #${sub.attemptNumber})",
                                        "Submitted: ${sub.submittedAtText} (Attempt #${sub.attemptNumber})"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashMutedText
                                )
                            }

                            if (sub != null && (sub.marksObtained != null || sub.teacherFeedback.isNotBlank())) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = UdbhashSuccessBg
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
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

                            if (sub != null && sub.submissionHistory.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { historySubmission = sub },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(tr("জমা ও মূল্যায়ন ইতিহাস", "Submission History"), fontFamily = BengaliFontFamily, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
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
