package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AssignmentStatus
import com.example.model.TeacherRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.IconGreen
import com.example.ui.theme.IconPurple
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessBorder
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr

@Composable
fun TeacherCircleAvatar(
    name: String,
    photoUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    accentColor: Color = IconPurple
) {
    val trimmedUrl = photoUrl?.trim().orEmpty()
    if (trimmedUrl.isNotBlank()) {
        com.example.ui.components.MemberAvatarImage(
            photoSource = trimmedUrl,
            fallbackIcon = Icons.Rounded.Badge,
            contentDescription = tr("$name এর ছবি", "Photo of $name"),
            modifier = modifier,
            size = size,
            accentColor = accentColor,
            borderWidth = 1.5.dp
        )
    } else {
        val initials = remember(name) {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            when {
                parts.isEmpty() -> "T"
                parts.size == 1 -> parts.first().take(1).uppercase()
                else -> "${parts.first().take(1)}${parts.last().take(1)}".uppercase()
            }
        }

        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f))
                .border(1.5.dp, accentColor.copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
                color = accentColor
            )
        }
    }
}

@Composable
fun AssignmentStatusBadge(
    status: AssignmentStatus,
    modifier: Modifier = Modifier
) {
    val isActive = status == AssignmentStatus.ACTIVE
    val bgColor = if (isActive) UdbhashSuccessBg else UdbhashSoftSurface
    val borderColor = if (isActive) UdbhashSuccessBorder else UdbhashCardBorder
    val textColor = if (isActive) IconGreen else UdbhashSlateText

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = tr(status.titleBn, status.titleEn),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AssignmentFeedbackBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isError = message.contains("ব্যর্থ", ignoreCase = true) ||
        message.contains("failed", ignoreCase = true) ||
        message.contains("শুধুমাত্র অ্যাডমিন", ignoreCase = true) ||
        message.contains("Only Admin", ignoreCase = true)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (isError) UdbhashDangerBg else UdbhashSuccessBg,
        border = BorderStroke(1.dp, if (isError) UdbhashDangerBorder else UdbhashSuccessBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isError) UdbhashDangerRed else IconGreen,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                fontFamily = BengaliFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = UdbhashNavy,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = tr("বন্ধ করুন", "Dismiss"),
                    tint = UdbhashSlateText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AssignmentLoadingCard(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = UdbhashRoyalBlue)
            Text(
                text = tr("তথ্য লোড হচ্ছে...", "Loading teacher assignments..."),
                fontFamily = BengaliFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = UdbhashSlateText
            )
        }
    }
}

@Composable
fun AssignmentErrorBanner(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashDangerBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = UdbhashDangerRed,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = errorMessage,
                fontFamily = BengaliFontFamily,
                fontSize = 13.5.sp,
                color = UdbhashNavy,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("আবার চেষ্টা করুন", "Retry"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AssignmentEmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = UdbhashSoftSurface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = UdbhashSlateText,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = UdbhashNavy,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TeacherPickerDropdown(
    teachers: List<TeacherRecord>,
    selectedTeacher: TeacherRecord?,
    onSelectTeacher: (TeacherRecord) -> Unit,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val isBn = isBengali()

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { expanded = true }
                .testTag(testTag),
            shape = RoundedCornerShape(14.dp),
            color = UdbhashSoftSurface,
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTeacher != null) {
                    TeacherCircleAvatar(
                        name = selectedTeacher.fullName,
                        photoUrl = selectedTeacher.photoUrl,
                        size = 38.dp,
                        accentColor = accentColor
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedTeacher.fullName,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = UdbhashNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: ${selectedTeacher.teacherId.ifBlank { selectedTeacher.id }} • ${selectedTeacher.localizedDesignation(isBn)}",
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = if (teachers.isEmpty()) {
                            tr("কোনো শিক্ষক পাওয়া যায়নি", "No teachers available")
                        } else {
                            tr("শিক্ষক নির্বাচন করুন", "Select a teacher")
                        },
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.5.sp,
                        color = UdbhashSlateText,
                        modifier = Modifier.weight(1f)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = tr("শিক্ষক তালিকা খুলুন", "Open teacher list"),
                    tint = UdbhashNavy
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = UdbhashPureWhite
        ) {
            if (teachers.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = tr("প্রথমে শিক্ষক প্রোফাইল যুক্ত করুন", "Please add a teacher profile first"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashSlateText
                        )
                    },
                    onClick = { expanded = false }
                )
            } else {
                teachers.forEach { teacher ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TeacherCircleAvatar(
                                    name = teacher.fullName,
                                    photoUrl = teacher.photoUrl,
                                    size = 34.dp,
                                    accentColor = accentColor
                                )
                                Column {
                                    Text(
                                        text = teacher.fullName,
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = UdbhashNavy
                                    )
                                    Text(
                                        text = "ID: ${teacher.teacherId.ifBlank { teacher.id }} • ${teacher.localizedDesignation(isBn)}",
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        color = UdbhashSlateText
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSelectTeacher(teacher)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DeleteAssignmentConfirmDialog(
    title: String,
    targetSummary: String,
    isBusy: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = UdbhashActionDanger,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = targetSummary,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "এতে শুধুমাত্র এই দায়িত্ব/পদায়ন রেকর্ডটি মুছে যাবে; শিক্ষকের মূল প্রোফাইল বা অ্যাকাউন্ট মুছে যাবে না।",
                        "This removes ONLY this assignment record. The teacher's main profile and account will remain intact."
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashSlateText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashActionDanger,
                    contentColor = UdbhashWhiteText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_delete_assignment_button")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tr("মুছে ফেলুন", "Delete"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier.testTag("cancel_delete_assignment_button")
            ) {
                Text(
                    text = tr("বাতিল করুন", "Cancel"),
                    fontFamily = BengaliFontFamily,
                    color = UdbhashSlateText
                )
            }
        }
    )
}
