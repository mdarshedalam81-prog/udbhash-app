package com.example.ui.communication

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.messaging.UdbhashNotificationManager
import com.example.model.NoticePriority
import com.example.model.NotificationCenterFilter
import com.example.model.UnifiedNotificationItem
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    viewModel: CommunicationViewModel,
    onNavigateDeepLink: (route: String, relatedEntityId: String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showPrefsSheet by remember { mutableStateOf(false) }
    var hasNotificationPermission by remember {
        mutableStateOf(UdbhashNotificationManager.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .testTag("notification_center_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp)
                .testTag("notification_center_list"),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CommunicationHeroHeader(
                    badgeText = tr("কেন্দ্রীয় বিজ্ঞপ্তি কেন্দ্র", "NOTIFICATION CENTER"),
                    title = tr("সকল বিজ্ঞপ্তি ও সতর্কবার্তা", "All Notifications & Alerts"),
                    subtitle = tr(
                        "নোটিশ, পরীক্ষা, রুটিন, বাড়ির কাজ, উপস্থিতি ও সরাসরি বার্তা এক স্থানে",
                        "Notices, exams, routine, homework, attendance, and messages in one place"
                    ),
                    icon = Icons.Filled.Notifications
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CommunicationMetricPill(
                            label = tr("মোট বিজ্ঞপ্তি", "Total"),
                            value = state.unifiedNotifications.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        CommunicationMetricPill(
                            label = tr("অপঠিত", "Unread"),
                            value = state.unreadNotificationsCount.toString(),
                            accent = UdbhashDangerRed,
                            modifier = Modifier.weight(1f)
                        )
                        CommunicationMetricPill(
                            label = tr("জরুরি", "Urgent"),
                            value = state.unifiedNotifications.count { it.priority == NoticePriority.URGENT }.toString(),
                            accent = UdbhashCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashWarningBg,
                        border = BorderStroke(1.dp, UdbhashWarningAmber.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = UdbhashWarningAmber)
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = tr("পুশ নোটিফিকেশন অনুমতি প্রয়োজন", "Push Notification Permission Required"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr(
                                        "জরুরি নোটিশ ও সরাসরি বার্তা তাৎক্ষণিকভাবে পেতে অনুমতি দিন।",
                                        "Allow notifications to receive urgent notices and direct messages instantly."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UdbhashSlateText
                                )
                            }
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("grant_notifications_permission_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary)
                            ) {
                                Text(tr("চালু করুন", "Enable"))
                            }
                        }
                    }
                }
            }

            item {
                CommunicationFeedbackBanner(
                    statusBanner = state.statusBanner,
                    errorBanner = state.errorBanner,
                    onDismiss = viewModel::dismissBanners
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.markAllNotificationsRead() },
                        enabled = state.unreadNotificationsCount > 0,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mark_all_notifications_read_button")
                    ) {
                        Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(tr("সব পঠিত হিসেবে চিহ্নিত করুন", "Mark All Read"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showPrefsSheet = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_notification_prefs_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = tr("পছন্দসমূহ", "Preferences"))
                        Spacer(Modifier.size(4.dp))
                        Text(tr("সেটিংস", "Settings"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NotificationCenterFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.notificationFilter == filter,
                            onClick = { viewModel.setNotificationFilter(filter) },
                            label = { Text(tr(filter.titleBn, filter.titleEn), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ntf_filter_${filter.name}")
                        )
                    }
                }
            }

            if (state.filteredNotifications.isEmpty()) {
                item {
                    CommunicationEmptyStateCard(
                        icon = Icons.Outlined.NotificationsNone,
                        title = tr("কোনো বিজ্ঞপ্তি পাওয়া যায়নি", "No Notifications Found"),
                        subtitle = tr(
                            "নোটিশ, পরীক্ষা, রুটিন, বাড়ির কাজ বা উপস্থিতি সংক্রান্ত যেকোনো আপডেট এলে এখানে দেখা যাবে।",
                            "Updates for notices, exams, routines, homework, or attendance will appear here."
                        )
                    )
                }
            } else {
                items(
                    items = state.filteredNotifications,
                    key = { it.dedupeKey }
                ) { item ->
                    UnifiedNotificationCard(
                        item = item,
                        onOpen = {
                            if (!item.isRead) {
                                viewModel.markNotificationRead(item.dedupeKey, true)
                            }
                            onNavigateDeepLink(item.deepLinkRoute, item.relatedEntityId)
                        },
                        onToggleRead = {
                            viewModel.markNotificationRead(item.dedupeKey, !item.isRead)
                        }
                    )
                }
            }
        }
    }

    if (showPrefsSheet) {
        BackHandler { showPrefsSheet = false }
        ModalBottomSheet(
            onDismissRequest = { showPrefsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = UdbhashPureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CommunicationPreferencesCard(
                    preferences = state.notificationPreferences,
                    onUpdatePreferences = viewModel::updateNotificationPreferences
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun UnifiedNotificationCard(
    item: UnifiedNotificationItem,
    onOpen: () -> Unit,
    onToggleRead: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .testTag("notification_card_${item.dedupeKey}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isRead) UdbhashPureWhite else UdbhashSoftSurface
        ),
        border = BorderStroke(
            1.dp,
            if (!item.isRead) UdbhashAccentInk.copy(alpha = 0.4f) else UdbhashCardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            item.isRead -> UdbhashCardBorder
                            item.priority == NoticePriority.URGENT -> UdbhashDangerRed
                            else -> UdbhashAccentInk
                        }
                    )
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NoticePriorityBadge(item.priority)
                        Surface(
                            color = UdbhashCyan.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = tr(item.sourceTagBn, item.sourceTagEn.ifBlank { item.eventType.titleEn }),
                                style = MaterialTheme.typography.labelSmall,
                                color = UdbhashNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = item.timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = UdbhashMutedText
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold,
                    color = UdbhashNavy
                )
                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = UdbhashSlateText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleRead,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_read_${item.dedupeKey}")
            ) {
                Icon(
                    imageVector = if (item.isRead) Icons.Filled.MarkEmailUnread else Icons.Filled.MarkEmailRead,
                    contentDescription = if (item.isRead) tr("অপঠিত করুন", "Mark unread") else tr("পঠিত করুন", "Mark read"),
                    tint = if (item.isRead) UdbhashMutedText else UdbhashAccentInk
                )
            }
        }
    }
}
