package com.example.ui.communication

import android.widget.Toast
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalPickedFile
import com.example.model.CommunicationAttachment
import com.example.model.NoticeCategory
import com.example.model.NoticePriority
import com.example.model.SchoolNoticeBoardRecord
import com.example.model.UserRole
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashBrandDark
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
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoticeBoardScreen(
    viewModel: CommunicationViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showEditorSheet by remember { mutableStateOf(false) }
    var editingNotice by remember { mutableStateOf<SchoolNoticeBoardRecord?>(null) }
    var selectedNoticeDetail by remember { mutableStateOf<SchoolNoticeBoardRecord?>(null) }

    LaunchedEffect(state.pendingNoticeDetailId, state.notices) {
        if (state.pendingNoticeDetailId.isNotBlank()) {
            val match = state.notices.firstOrNull { it.id == state.pendingNoticeDetailId }
            if (match != null) {
                selectedNoticeDetail = match
                viewModel.clearPendingDeepLinks()
            }
        }
    }

    LaunchedEffect(state.openFileEvent) {
        val ev = state.openFileEvent
        if (ev is CommunicationOpenFileEvent.OpenLocalUri) {
            runCatching {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                    setDataAndType(ev.uri, ev.mimeType.ifBlank { "*/*" })
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                Toast.makeText(
                    context,
                    trStatic("ফাইল খোলার উপযুক্ত অ্যাপ পাওয়া যায়নি।", "No app found to open this file."),
                    Toast.LENGTH_SHORT
                ).show()
            }
            viewModel.consumeOpenFileEvent()
        }
    }

    Scaffold(
        containerColor = UdbhashCanvas,
        floatingActionButton = {
            if (state.canPublishNotices) {
                FloatingActionButton(
                    onClick = {
                        editingNotice = null
                        showEditorSheet = true
                    },
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary,
                    modifier = Modifier.testTag("publish_notice_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = tr("নতুন নোটিশ প্রকাশ করুন", "Publish new notice"))
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(UdbhashCanvas)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val activeCount = state.notices.count { !it.isArchivedOrExpired() }
                    val urgentCount = state.notices.count { !it.isArchivedOrExpired() && it.resolvedPriority == NoticePriority.URGENT }
                    val archivedCount = state.notices.count { it.isArchivedOrExpired() }

                    CommunicationHeroHeader(
                        badgeText = tr("স্মার্ট নোটিশ বোর্ড", "SMART NOTICE BOARD"),
                        title = tr("বিদ্যালয় নোটিশ ও ঘোষণা", "School Notices & Announcements"),
                        subtitle = if (state.userProfile.resolvedRole == UserRole.ADMIN) {
                            tr("কেন্দ্রীয় ও বিদ্যালয়ভিত্তিক ঘোষণা পরিচালনা করুন", "Manage central & school-wide announcements")
                        } else {
                            tr(
                                "বিদ্যালয় কোড: ${state.userProfile.schoolCode.ifBlank { "UD-101" }}",
                                "School Code: ${state.userProfile.schoolCode.ifBlank { "UD-101" }}"
                            )
                        },
                        icon = Icons.Filled.Campaign
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CommunicationMetricPill(
                                label = tr("সক্রিয় নোটিশ", "Active Notices"),
                                value = activeCount.toString(),
                                accent = UdbhashCyan,
                                modifier = Modifier.weight(1f)
                            )
                            CommunicationMetricPill(
                                label = tr("জরুরি ঘোষণা", "Urgent"),
                                value = urgentCount.toString(),
                                accent = UdbhashDangerRed,
                                modifier = Modifier.weight(1f)
                            )
                            CommunicationMetricPill(
                                label = tr("আর্কাইভ", "Archived"),
                                value = archivedCount.toString(),
                                accent = UdbhashPureWhite,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    CommunicationFeedbackBanner(
                        statusBanner = state.statusBanner,
                        errorBanner = state.errorBanner ?: state.noticeErrorMessage,
                        onDismiss = { viewModel.dismissBanners() }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TabRow(
                            selectedTabIndex = if (state.showArchivedNotices) 1 else 0,
                            containerColor = UdbhashSoftSurface,
                            contentColor = UdbhashAccentInk
                        ) {
                            Tab(
                                selected = !state.showArchivedNotices,
                                onClick = { viewModel.setShowArchivedNotices(false) },
                                text = { Text(tr("সক্রিয় নোটিশ", "Active Notices"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("tab_active_notices")
                            )
                            Tab(
                                selected = state.showArchivedNotices,
                                onClick = { viewModel.setShowArchivedNotices(true) },
                                text = { Text(tr("মেয়াদোত্তীর্ণ / আর্কাইভ", "Expired / Archived"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("tab_archived_notices")
                            )
                        }

                        OutlinedTextField(
                            value = state.noticeSearchQuery,
                            onValueChange = viewModel::setNoticeSearchQuery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .testTag("notice_search_input"),
                            placeholder = { Text(tr("শিরোনাম, শ্রেণি বা বিবরণ দিয়ে খুঁজুন...", "Search by title, class, or details...")) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.noticeSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.setNoticeSearchQuery("") },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = tr("পরিষ্কার করুন", "Clear"))
                                    }
                                }
                            },
                            textStyle = udbhashInputTextStyle(),
                            colors = udbhashInputColors(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = state.noticeCategoryFilter == null,
                                onClick = { viewModel.setNoticeCategoryFilter(null) },
                                label = { Text(tr("সকল ধরন", "All Types"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            NoticeCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = state.noticeCategoryFilter == cat,
                                    onClick = {
                                        viewModel.setNoticeCategoryFilter(
                                            if (state.noticeCategoryFilter == cat) null else cat
                                        )
                                    },
                                    label = { Text(tr(cat.titleBn, cat.titleEn), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NoticePriority.entries.forEach { pri ->
                                FilterChip(
                                    selected = state.noticePriorityFilter == pri,
                                    onClick = {
                                        viewModel.setNoticePriorityFilter(
                                            if (state.noticePriorityFilter == pri) null else pri
                                        )
                                    },
                                    label = { Text(tr(pri.titleBn, pri.titleEn), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }

                if (state.isLoadingNotices) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = UdbhashAccentInk)
                        }
                    }
                } else if (state.filteredNotices.isEmpty()) {
                    item {
                        CommunicationEmptyStateCard(
                            icon = Icons.Outlined.Campaign,
                            title = if (state.showArchivedNotices) {
                                tr("আর্কাইভ করা কোনো নোটিশ নেই", "No archived notices")
                            } else {
                                tr("কোনো নোটিশ পাওয়া যায়নি", "No notices found")
                            },
                            subtitle = tr(
                                "ফিল্টার পরিবর্তন করুন অথবা নতুন নোটিশ প্রকাশের জন্য অপেক্ষা করুন।",
                                "Adjust your filters or check back later for new announcements."
                            ),
                            actionLabel = if (state.canPublishNotices && !state.showArchivedNotices) {
                                tr("নতুন নোটিশ প্রকাশ করুন", "Publish New Notice")
                            } else null,
                            onActionClick = if (state.canPublishNotices && !state.showArchivedNotices) {
                                {
                                    editingNotice = null
                                    showEditorSheet = true
                                }
                            } else null
                        )
                    }
                } else {
                    items(
                        items = state.filteredNotices,
                        key = { it.id.ifBlank { "${it.title}_${it.publishedDate}" } }
                    ) { notice ->
                        val canEditThis = when (state.userProfile.resolvedRole) {
                            UserRole.ADMIN -> true
                            UserRole.HEAD_TEACHER -> !notice.isSystemWide &&
                                notice.schoolCode.equals(state.userProfile.schoolCode, ignoreCase = true)
                            UserRole.CLASS_TEACHER -> notice.publisherUid == state.userProfile.userId
                            else -> false
                        }
                        NoticeCardItem(
                            notice = notice,
                            canManage = canEditThis,
                            onClick = { selectedNoticeDetail = notice },
                            onEdit = {
                                editingNotice = notice
                                showEditorSheet = true
                            },
                            onArchive = { viewModel.archiveNotice(notice) },
                            onDelete = { viewModel.deleteNotice(notice) }
                        )
                    }

                    if (state.hasMoreNotices) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.loadMoreNotices() },
                                    enabled = !state.isLoadingMoreNotices,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("load_more_notices_button")
                                ) {
                                    Text(
                                        if (state.isLoadingMoreNotices) {
                                            tr("লোড হচ্ছে...", "Loading...")
                                        } else {
                                            tr("আরও নোটিশ দেখুন", "Load More Notices")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedNoticeDetail != null) {
        BackHandler { selectedNoticeDetail = null }
        val detail = selectedNoticeDetail!!
        ModalBottomSheet(
            onDismissRequest = { selectedNoticeDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = UdbhashPureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NoticePriorityBadge(detail.resolvedPriority)
                    NoticeCategoryChip(detail.resolvedCategory)
                    if (detail.isSystemWide) {
                        Surface(
                            color = UdbhashNavy.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(13.dp), tint = UdbhashNavy)
                                Text(tr("সিস্টেম-ওয়াইড", "System-Wide"), style = MaterialTheme.typography.labelSmall, color = UdbhashNavy)
                            }
                        }
                    }
                }

                Text(
                    text = detail.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )

                val expirySuffix = if (!detail.expiryDate.isNullOrBlank()) {
                    tr(" • মেয়াদ: ${detail.expiryDate}", " • Expires: ${detail.expiryDate}")
                } else ""
                Text(
                    text = tr(
                        "প্রকাশক: ${detail.publisherName} • তারিখ: ${detail.publishedDate}$expirySuffix",
                        "Published by: ${detail.publisherName} • Date: ${detail.publishedDate}$expirySuffix"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = UdbhashMutedText
                )

                if (detail.targetClassNames.isNotEmpty() || detail.targetRoles.isNotEmpty()) {
                    val targetRoleLabels = detail.targetRoles.joinToString(", ")
                    val rolePrefix = tr("লক্ষ্য ভূমিকা: ", "Target Roles: ")
                    val classPrefix = tr("\nশ্রেণি: ", "\nClasses: ")
                    val sectionPrefix = tr(" | শাখা: ", " | Sections: ")
                    Text(
                        text = buildString {
                            if (detail.targetRoles.isNotEmpty()) {
                                append("$rolePrefix$targetRoleLabels")
                            }
                            if (detail.targetClassNames.isNotEmpty()) {
                                append("$classPrefix${detail.targetClassNames.joinToString(", ")}")
                            }
                            if (detail.targetSectionNames.isNotEmpty()) {
                                append("$sectionPrefix${detail.targetSectionNames.joinToString(", ")}")
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = UdbhashAccentInk
                    )
                }

                HorizontalDivider(color = UdbhashCardBorder)

                Text(
                    text = detail.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = UdbhashSlateText
                )

                if (detail.attachments.isNotEmpty()) {
                    Text(
                        text = tr("সংযুক্ত ফাইলসমূহ", "Attachments"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = UdbhashNavy
                    )
                    AttachmentChipList(
                        attachments = detail.attachments,
                        onAttachmentClick = { viewModel.openAttachment(it) }
                    )
                }

                Button(
                    onClick = { selectedNoticeDetail = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    )
                ) {
                    Text(tr("বন্ধ করুন", "Close"))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showEditorSheet) {
        BackHandler { showEditorSheet = false }
        NoticePublisherSheet(
            userProfile = state.userProfile,
            existingNotice = editingNotice,
            isSubmitting = state.isSubmittingNotice,
            onInspectFile = { uri -> viewModel.inspectPickedAttachment(uri) },
            onDismiss = { showEditorSheet = false },
            onSubmit = { title, desc, cat, pri, sysWide, roles, classes, sections, expiry, newFiles, keptAttachments ->
                viewModel.saveNotice(
                    title = title,
                    description = desc,
                    category = cat,
                    priority = pri,
                    isSystemWide = sysWide,
                    targetRoles = roles,
                    targetClasses = classes,
                    targetSections = sections,
                    expiryDate = expiry,
                    newLocalAttachments = newFiles,
                    existingAttachments = keptAttachments,
                    existingNotice = editingNotice,
                    onCompleted = { showEditorSheet = false }
                )
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoticeCardItem(
    notice: SchoolNoticeBoardRecord,
    canManage: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("notice_card_${notice.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(
            1.dp,
            if (notice.resolvedPriority == NoticePriority.URGENT) UdbhashDangerRed.copy(alpha = 0.45f) else UdbhashCardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    NoticePriorityBadge(notice.resolvedPriority)
                    NoticeCategoryChip(notice.resolvedCategory)
                    if (notice.isSystemWide) {
                        Surface(
                            color = UdbhashBrandDark,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tr("সিস্টেম-ওয়াইড", "System-Wide"),
                                style = MaterialTheme.typography.labelSmall,
                                color = UdbhashWhiteText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.Event, contentDescription = null, modifier = Modifier.size(14.dp), tint = UdbhashMutedText)
                    Text(
                        text = notice.publishedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = UdbhashMutedText
                    )
                }
            }

            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = notice.description,
                style = MaterialTheme.typography.bodySmall,
                color = UdbhashSlateText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val attachmentLabel = if (notice.attachments.isNotEmpty()) {
                    tr(" • ${notice.attachments.size}টি সংযুক্তি", " • ${notice.attachments.size} attachment(s)")
                } else ""
                Text(
                    text = buildString {
                        append(notice.publisherName)
                        if (notice.targetClassNames.isNotEmpty()) {
                            append(" • ")
                            append(notice.targetClassNames.joinToString(", "))
                        }
                        append(attachmentLabel)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = UdbhashMutedText,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (canManage) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_notice_${notice.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = tr("সম্পাদনা", "Edit"), tint = UdbhashAccentInk)
                        }
                        if (notice.resolvedStatus != com.example.model.NoticeStatus.ARCHIVED) {
                            IconButton(
                                onClick = onArchive,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("archive_notice_${notice.id}")
                            ) {
                                Icon(Icons.Filled.Archive, contentDescription = tr("আর্কাইভ", "Archive"), tint = UdbhashSlateText)
                            }
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("delete_notice_${notice.id}")
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = tr("মুছুন", "Delete"), tint = UdbhashDangerRed)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NoticePublisherSheet(
    userProfile: com.example.model.SchoolUserProfile,
    existingNotice: SchoolNoticeBoardRecord?,
    isSubmitting: Boolean,
    onInspectFile: suspend (android.net.Uri) -> Result<LocalPickedFile>,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        description: String,
        category: NoticeCategory,
        priority: NoticePriority,
        isSystemWide: Boolean,
        targetRoles: List<UserRole>,
        targetClasses: List<String>,
        targetSections: List<String>,
        expiryDate: String?,
        newLocalAttachments: List<LocalPickedFile>,
        existingAttachments: List<CommunicationAttachment>
    ) -> Unit
) {
    val role = userProfile.resolvedRole
    val isSuperAdmin = role == UserRole.ADMIN
    val isTeacher = role == UserRole.CLASS_TEACHER
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(existingNotice?.title.orEmpty()) }
    var description by remember { mutableStateOf(existingNotice?.description.orEmpty()) }
    var category by remember { mutableStateOf(existingNotice?.resolvedCategory ?: NoticeCategory.GENERAL) }
    var priority by remember { mutableStateOf(existingNotice?.resolvedPriority ?: NoticePriority.NORMAL) }
    var isSystemWide by remember { mutableStateOf(existingNotice?.isSystemWide ?: isSuperAdmin) }
    var expiryDate by remember { mutableStateOf(existingNotice?.expiryDate.orEmpty()) }
    var classesInput by remember {
        mutableStateOf(
            existingNotice?.targetClassNames?.joinToString(", ")
                ?: if (isTeacher) userProfile.resolvedAssignedClasses.take(1).joinToString(", ") else ""
        )
    }
    var sectionsInput by remember { mutableStateOf(existingNotice?.targetSectionNames?.joinToString(", ").orEmpty()) }

    val availableTargetRoles = remember(role) {
        when (role) {
            UserRole.ADMIN -> listOf(
                UserRole.HEAD_TEACHER,
                UserRole.CLASS_TEACHER,
                UserRole.SUBJECT_TEACHER,
                UserRole.STAFF,
                UserRole.SMC_MEMBER,
                UserRole.GUARDIAN,
                UserRole.EDUCATION_ENTHUSIAST
            )
            UserRole.HEAD_TEACHER -> listOf(
                UserRole.CLASS_TEACHER,
                UserRole.SUBJECT_TEACHER,
                UserRole.STAFF,
                UserRole.SMC_MEMBER,
                UserRole.GUARDIAN,
                UserRole.EDUCATION_ENTHUSIAST
            )
            UserRole.CLASS_TEACHER -> listOf(
                UserRole.GUARDIAN,
                UserRole.CLASS_TEACHER
            )
            else -> emptyList()
        }
    }

    var selectedRoles by remember {
        mutableStateOf(
            existingNotice?.targetRoles?.mapNotNull { raw ->
                UserRole.entries.firstOrNull { it.name == raw }
            }?.filter { it in availableTargetRoles }?.toSet()
                ?: setOf(UserRole.GUARDIAN, UserRole.CLASS_TEACHER).intersect(availableTargetRoles.toSet())
        )
    }

    var pickedFiles by remember { mutableStateOf<List<LocalPickedFile>>(emptyList()) }
    var keptAttachments by remember { mutableStateOf(existingNotice?.attachments.orEmpty()) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                onInspectFile(uri).onSuccess { file ->
                    pickedFiles = (pickedFiles + file).take(5)
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: trStatic("অবৈধ ফাইল", "Invalid file"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = UdbhashPureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingNotice == null) tr("নতুন নোটিশ প্রকাশ করুন", "Publish New Notice") else tr("নোটিশ হালনাগাদ করুন", "Update Notice"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(tr("নোটিশের শিরোনাম *", "Notice Title *")) },
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("notice_title_input"),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(tr("বিস্তারিত বিবরণ *", "Details *")) },
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp)
                    .testTag("notice_description_input"),
                minLines = 3
            )

            Text(tr("বিভাগ", "Category"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NoticeCategory.entries.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(tr(item.titleBn, item.titleEn), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Text(tr("গুরুত্ব", "Priority"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NoticePriority.entries.forEach { item ->
                    FilterChip(
                        selected = priority == item,
                        onClick = { priority = item },
                        label = { Text(tr(item.titleBn, item.titleEn), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("priority_chip_${item.name}")
                    )
                }
            }

            if (isSuperAdmin && existingNotice == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(tr("সিস্টেম-ওয়াইড ঘোষণা", "System-Wide Announcement"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
                        Text(tr("সকল বিদ্যালয়ে প্রদর্শিত হবে", "Visible across all schools"), style = MaterialTheme.typography.bodySmall, color = UdbhashMutedText)
                    }
                    Switch(
                        checked = isSystemWide,
                        onCheckedChange = { isSystemWide = it }
                    )
                }
            }

            Text(tr("লক্ষ্য প্রাপক", "Target Roles"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = UdbhashNavy)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                availableTargetRoles.forEach { targetRole ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                selectedRoles = if (targetRole in selectedRoles) {
                                    selectedRoles - targetRole
                                } else {
                                    selectedRoles + targetRole
                                }
                            }
                    ) {
                        Checkbox(
                            checked = targetRole in selectedRoles,
                            onCheckedChange = { checked ->
                                selectedRoles = if (checked) selectedRoles + targetRole else selectedRoles - targetRole
                            }
                        )
                        Text(tr(targetRole.titleBn, targetRole.titleEn), style = MaterialTheme.typography.bodySmall, color = UdbhashNavy)
                    }
                }
            }

            if (isTeacher && userProfile.resolvedAssignedClasses.isNotEmpty()) {
                Text(
                    text = tr(
                        "নির্ধারিত শ্রেণিসমূহ: ${userProfile.resolvedAssignedClasses.joinToString(", ")}",
                        "Assigned Classes: ${userProfile.resolvedAssignedClasses.joinToString(", ")}"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = UdbhashAccentInk
                )
            }

            OutlinedTextField(
                value = classesInput,
                onValueChange = { classesInput = it },
                label = {
                    Text(
                        if (isTeacher) {
                            tr("শ্রেণি * (কমা দিয়ে)", "Classes * (comma separated)")
                        } else {
                            tr("নির্দিষ্ট শ্রেণি (ঐচ্ছিক, কমা দিয়ে)", "Target classes (optional, comma separated)")
                        }
                    )
                },
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("notice_classes_input"),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = sectionsInput,
                    onValueChange = { sectionsInput = it },
                    label = { Text(tr("শাখা (ঐচ্ছিক)", "Sections (optional)")) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text(tr("মেয়াদ (YYYY-MM-DD)", "Expiry (YYYY-MM-DD)")) },
                    placeholder = { Text("2026-12-31") },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 56.dp),
                    singleLine = true
                )
            }

            OutlinedButton(
                onClick = {
                    pickerLauncher.launch(
                        arrayOf(
                            "application/pdf",
                            "image/*",
                            "application/msword",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                            "text/plain"
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("notice_attach_file_button")
            ) {
                Icon(Icons.Filled.AttachFile, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(tr("পিডিএফ বা ছবি সংযুক্ত করুন (সর্বোচ্চ ১০ মেগাবাইট)", "Attach PDF or image (Max 10 MB)"))
            }

            if (keptAttachments.isNotEmpty() || pickedFiles.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    keptAttachments.forEach { att ->
                        Surface(color = UdbhashSoftSurface, shape = RoundedCornerShape(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(att.fileName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f).padding(end = 8.dp))
                                IconButton(
                                    onClick = { keptAttachments = keptAttachments - att },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = tr("সরান", "Remove"))
                                }
                            }
                        }
                    }
                    pickedFiles.forEach { pf ->
                        Surface(color = UdbhashSoftSurface, shape = RoundedCornerShape(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    tr("${pf.fileName} (নতুন)", "${pf.fileName} (New)"),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                IconButton(
                                    onClick = { pickedFiles = pickedFiles - pf },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = tr("সরান", "Remove"))
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val classes = classesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val sections = sectionsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onSubmit(
                        title,
                        description,
                        category,
                        priority,
                        isSystemWide,
                        selectedRoles.toList(),
                        classes,
                        sections,
                        expiryDate.takeIf { it.isNotBlank() },
                        pickedFiles,
                        keptAttachments
                    )
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("submit_notice_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = UdbhashOnPrimary,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (existingNotice == null) tr("নোটিশ প্রকাশ করুন", "Publish Notice") else tr("পরিবর্তন সংরক্ষণ করুন", "Save Changes"))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
