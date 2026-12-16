package com.example.ui.communication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CommunicationAttachment
import com.example.model.ModerationStatus
import com.example.model.NoticeCategory
import com.example.model.NoticePriority
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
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
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr

@Composable
fun CommunicationHeroHeader(
    badgeText: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    statsContent: @Composable () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashBrandDark,
        border = BorderStroke(1.dp, UdbhashBrandDivider),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(UdbhashCyanBright.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = UdbhashWhiteText,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = UdbhashCyanBright.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = UdbhashWhiteText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UdbhashWhiteText
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = UdbhashWhiteText.copy(alpha = 0.86f)
                    )
                }
            }
            statsContent()
        }
    }
}

@Composable
fun CommunicationMetricPill(
    label: String,
    value: String,
    accent: Color = UdbhashCyanBright,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = UdbhashWhiteText.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = UdbhashWhiteText
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = UdbhashWhiteText.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun NoticePriorityBadge(priority: NoticePriority) {
    val (bg, fg, icon) = when (priority) {
        NoticePriority.URGENT -> Triple(UdbhashDangerBg, UdbhashDangerRed, Icons.Filled.PriorityHigh)
        NoticePriority.IMPORTANT -> Triple(UdbhashWarningBg, UdbhashWarningAmber, Icons.Filled.Campaign)
        NoticePriority.NORMAL -> Triple(UdbhashSoftSurface, UdbhashAccentInk, null)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            }
            Text(
                text = tr(priority.titleBn, priority.titleEn),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun NoticeCategoryChip(category: NoticeCategory) {
    Surface(
        color = UdbhashCyan.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = tr(category.titleBn, category.titleEn),
            style = MaterialTheme.typography.labelSmall,
            color = UdbhashNavy,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ModerationStatusBadge(status: ModerationStatus) {
    val (bg, fg) = when (status) {
        ModerationStatus.REPORTED -> UdbhashWarningBg to UdbhashWarningAmber
        ModerationStatus.LOCKED -> UdbhashDangerBg to UdbhashDangerRed
        ModerationStatus.RESOLVED -> UdbhashSuccessBg to UdbhashSuccessGreen
        ModerationStatus.NONE -> UdbhashSoftSurface to UdbhashAccentInk
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.3f))
    ) {
        Text(
            text = tr(status.titleBn, status.titleEn),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttachmentChipList(
    attachments: List<CommunicationAttachment>,
    onAttachmentClick: (CommunicationAttachment) -> Unit
) {
    if (attachments.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        attachments.forEach { item ->
            val icon = when {
                item.isPdf -> Icons.Filled.PictureAsPdf
                item.isImage -> Icons.Filled.Image
                else -> Icons.Filled.AttachFile
            }
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onAttachmentClick(item) },
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = item.fileName,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = item.fileName,
                            style = MaterialTheme.typography.labelMedium,
                            color = UdbhashNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.formattedSize,
                            style = MaterialTheme.typography.labelSmall,
                            color = UdbhashMutedText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CommunicationFeedbackBanner(
    statusBanner: String?,
    errorBanner: String?,
    onDismiss: () -> Unit
) {
    val message = errorBanner ?: statusBanner ?: return
    val isError = errorBanner != null
    val bg = if (isError) UdbhashDangerBg else UdbhashSuccessBg
    val fg = if (isError) UdbhashDangerRed else UdbhashSuccessGreen
    val icon = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isError) "comm_error_banner" else "comm_status_banner"),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = fg,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Close, contentDescription = tr("বন্ধ করুন", "Close"), tint = fg)
            }
        }
    }
}

@Composable
fun CommunicationEmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(UdbhashSoftSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(28.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = UdbhashSlateText
            )
            if (actionLabel != null && onActionClick != null) {
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
