package com.example.ui.communication

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocalPickedFile
import com.example.model.CommunicationDirectoryEntry
import com.example.model.ConversationThreadRecord
import com.example.model.DirectMessageRecord
import com.example.model.ModerationReportRecord
import com.example.model.ModerationStatus
import com.example.model.UserRole
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashCanvas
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
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagingHubScreen(
    viewModel: CommunicationViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Chats, 1 = Contacts, 2 = Moderation (Admin)
    var showNewChatSheet by remember { mutableStateOf(false) }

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
                    trStatic("সংযুক্তি খোলার অ্যাপ পাওয়া যায়নি।", "No app found to open this attachment."),
                    Toast.LENGTH_SHORT
                ).show()
            }
            viewModel.consumeOpenFileEvent()
        }
    }

    if (state.isMessagingDisabledForRole) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(UdbhashCanvas)
                .padding(20.dp)
                .testTag("messaging_student_disabled_card"),
            contentAlignment = Alignment.Center
        ) {
            CommunicationEmptyStateCard(
                icon = Icons.Outlined.Lock,
                title = tr("১-টু-১ সরাসরি বার্তালাপ সীমাবদ্ধ", "1-on-1 Direct Messaging Restricted"),
                subtitle = tr(
                    "শিক্ষা অনুরাগী ভূমিকার জন্য সরাসরি ব্যক্তিগত মেসেজিং বন্ধ রয়েছে। সকল সাধারণ তথ্য ও ঘোষণার জন্য অনুগ্রহ করে স্মার্ট নোটিশ বোর্ড ব্যবহার করুন।",
                    "Direct personal messaging is restricted for Education Enthusiasts. Please check the Smart Notice Board for public school updates."
                )
            )
        }
        return
    }

    val activeThread = state.activeThread
    if (activeThread != null) {
        BackHandler { viewModel.closeActiveThread() }
        ConversationDetailView(
            thread = activeThread,
            myUid = state.userProfile.userId,
            messages = state.activeMessages,
            hasMoreOlder = state.hasMoreOlderMessages,
            isSending = state.isSendingMessage,
            statusBanner = state.statusBanner,
            errorBanner = state.errorBanner,
            onDismissBanners = viewModel::dismissBanners,
            onBack = viewModel::closeActiveThread,
            onLoadOlder = viewModel::loadOlderMessages,
            onInspectFile = viewModel::inspectPickedAttachment,
            onSendMessage = viewModel::sendMessage,
            onAttachmentClick = viewModel::openAttachment,
            onToggleBlock = { block -> viewModel.toggleBlockThread(activeThread, block) },
            onReport = { reason -> viewModel.reportThread(activeThread, reason) }
        )
        return
    }

    Scaffold(
        containerColor = UdbhashCanvas,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewChatSheet = true },
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary,
                modifier = Modifier.testTag("start_new_chat_fab")
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = tr("নতুন কথোপকথন শুরু করুন", "Start new conversation"))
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
                    val policyLabel = when (state.userProfile.resolvedRole) {
                        UserRole.GUARDIAN -> tr("শ্রেণি শিক্ষক ও প্রশাসনের সাথে নিরাপদ বার্তালাপ", "Direct secure messaging with class teachers & administration")
                        UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> tr("অভিভাবক ও বিদ্যালয় প্রশাসনের সাথে নিরাপদ বার্তালাপ", "Secure messaging with guardians & administration")
                        UserRole.STAFF -> tr("বিদ্যালয় প্রশাসনের সাথে দাপ্তরিক বার্তালাপ", "Official messaging with school administration")
                        UserRole.SMC_MEMBER -> tr("প্রধান শিক্ষক ও প্রশাসনের সাথে এসএমসি যোগাযোগ", "Official SMC communication with leadership")
                        UserRole.ADMIN, UserRole.HEAD_TEACHER -> tr("শিক্ষক, স্টাফ, এসএমসি ও নিরাপত্তা মডারেশন", "Communicate with school members & moderate safety")
                        UserRole.EDUCATION_ENTHUSIAST -> ""
                    }
                    CommunicationHeroHeader(
                        badgeText = tr("সুরক্ষিত বার্তালাপ", "PRIVACY-SAFE MESSAGING"),
                        title = tr("যোগাযোগ ও সরাসরি বার্তা", "Messaging & Direct Chat"),
                        subtitle = tr("$policyLabel (ফোন নম্বর গোপন রাখা হয়)", "$policyLabel (phone numbers stay private)"),
                        icon = Icons.Filled.ChatBubble
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CommunicationMetricPill(
                                label = tr("কথোপকথন", "Chats"),
                                value = state.conversations.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            CommunicationMetricPill(
                                label = tr("অপঠিত বার্তা", "Unread"),
                                value = state.unreadMessagesCount.toString(),
                                accent = UdbhashDangerRed,
                                modifier = Modifier.weight(1f)
                            )
                            CommunicationMetricPill(
                                label = tr("অনুমোদিত সদস্য", "Approved Peers"),
                                value = state.directoryPeers.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = UdbhashSoftSurface,
                            contentColor = UdbhashAccentInk
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = {
                                    Text(
                                        tr("ইনবক্স (${state.conversations.size})", "Inbox (${state.conversations.size})"),
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("tab_msg_inbox")
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = {
                                    Text(
                                        tr("যোগাযোগ (${state.directoryPeers.size})", "Contacts (${state.directoryPeers.size})"),
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("tab_msg_peers")
                            )
                            if (state.canModerateMessaging) {
                                Tab(
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    text = {
                                        val openCount = state.moderationReports.count { it.status == "OPEN" }
                                        Text(
                                            tr("মডারেশন ($openCount)", "Moderation ($openCount)"),
                                            fontSize = 12.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("tab_msg_moderation")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.messagingSearchQuery,
                            onValueChange = viewModel::setMessagingSearchQuery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .testTag("messaging_search_input"),
                            placeholder = { Text(tr("নাম বা ভূমিকা দিয়ে খুঁজুন...", "Search by name or role...")) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            textStyle = udbhashInputTextStyle(),
                            colors = udbhashInputColors(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                when (selectedTab) {
                    0 -> {
                        val filtered = state.conversations.filter { thread ->
                            val q = state.messagingSearchQuery.trim()
                            q.isBlank() ||
                                thread.otherParticipantName(state.userProfile.userId).contains(q, ignoreCase = true) ||
                                thread.lastMessagePreview.contains(q, ignoreCase = true)
                        }
                        if (state.isLoadingMessages) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = UdbhashAccentInk)
                                }
                            }
                        } else if (filtered.isEmpty()) {
                            item {
                                CommunicationEmptyStateCard(
                                    icon = Icons.Outlined.ChatBubbleOutline,
                                    title = tr("এখনো কোনো কথোপকথন নেই", "No conversations yet"),
                                    subtitle = tr(
                                        "নিচের বাটনে ট্যাপ করে অনুমোদিত শিক্ষক, অভিভাবক বা প্রশাসনের সাথে কথা বলুন।",
                                        "Tap the button below to message approved teachers, guardians, or administrators."
                                    ),
                                    actionLabel = tr("নতুন কথোপকথন শুরু করুন", "Start New Chat"),
                                    onActionClick = { showNewChatSheet = true }
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { thread ->
                                ThreadRowCard(
                                    thread = thread,
                                    myUid = state.userProfile.userId,
                                    onClick = { viewModel.selectThread(thread) }
                                )
                            }
                        }
                    }

                    1 -> {
                        val peers = state.directoryPeers.filter { peer ->
                            val q = state.messagingSearchQuery.trim()
                            q.isBlank() ||
                                peer.displayName.contains(q, ignoreCase = true) ||
                                peer.contextLabel.contains(q, ignoreCase = true) ||
                                peer.resolvedRole.titleBn.contains(q, ignoreCase = true) ||
                                peer.resolvedRole.titleEn.contains(q, ignoreCase = true)
                        }
                        if (peers.isEmpty()) {
                            item {
                                CommunicationEmptyStateCard(
                                    icon = Icons.Filled.Shield,
                                    title = tr("কোনো অনুমোদিত যোগাযোগ পাওয়া যায়নি", "No approved contacts found"),
                                    subtitle = tr(
                                        "আপনার বিদ্যালয়ের অনুমোদিত ও নীতিমালা-সম্মত যোগাযোগ তালিকা এখানে প্রদর্শিত হবে।",
                                        "Your school's approved, policy-compliant directory contacts appear here."
                                    )
                                )
                            }
                        } else {
                            items(peers, key = { it.uid }) { peer ->
                                DirectoryPeerCard(
                                    peer = peer,
                                    onStartChat = { viewModel.startOrOpenConversation(peer) }
                                )
                            }
                        }
                    }

                    2 -> {
                        if (state.moderationReports.isEmpty() && state.moderationConversations.isEmpty()) {
                            item {
                                CommunicationEmptyStateCard(
                                    icon = Icons.Filled.Shield,
                                    title = tr("কোনো নিরাপত্তা রিপোর্ট নেই", "No safety reports"),
                                    subtitle = tr(
                                        "কোনো কথোপকথনে রিপোর্ট করা হলে অ্যাডমিন এখান থেকে পর্যালোচনা ও লক করতে পারবেন।",
                                        "Reported conversations will appear here for administrative review and moderation."
                                    )
                                )
                            }
                        } else {
                            items(state.moderationReports, key = { it.id }) { report ->
                                val linkedThread = state.moderationConversations.firstOrNull { it.id == report.threadId }
                                ModerationReportCard(
                                    report = report,
                                    thread = linkedThread,
                                    onResolve = { status, note ->
                                        if (linkedThread != null) {
                                            viewModel.resolveModeration(linkedThread, report.id, status, note)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewChatSheet) {
        BackHandler { showNewChatSheet = false }
        ModalBottomSheet(
            onDismissRequest = { showNewChatSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = UdbhashPureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr("অনুমোদিত সদস্য নির্বাচন করুন", "Select an Approved Contact"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "গোপনীয়তা নীতি অনুযায়ী কারও ব্যক্তিগত মোবাইল নম্বর বা ইমেইল প্রদর্শন করা হয় না।",
                        "For privacy protection, personal phone numbers and email addresses are never exposed."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = UdbhashMutedText
                )
                if (state.directoryPeers.isEmpty()) {
                    Text(
                        text = tr(
                            "এই মুহূর্তে কোনো অনুমোদিত সদস্য অনলাইনে নিবন্ধিত নেই।",
                            "No approved members are registered in the directory yet."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = UdbhashSlateText,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.directoryPeers, key = { it.uid }) { peer ->
                            DirectoryPeerCard(
                                peer = peer,
                                onStartChat = {
                                    showNewChatSheet = false
                                    viewModel.startOrOpenConversation(peer)
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ThreadRowCard(
    thread: ConversationThreadRecord,
    myUid: String,
    onClick: () -> Unit
) {
    val peerName = thread.otherParticipantName(myUid)
    val peerRole = thread.otherParticipantRole(myUid)
    val unread = thread.unreadCountFor(myUid)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("thread_card_${thread.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(UdbhashAccentInk.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = peerName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashAccentInk
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = peerName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = UdbhashNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Text(
                        text = thread.lastMessageTimeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = UdbhashMutedText
                    )
                }
                val roleTitle = tr(peerRole.titleBn, peerRole.titleEn)
                val pairTitle = tr(thread.resolvedPairType.titleBn, thread.resolvedPairType.titleEn)
                Text(
                    text = "$roleTitle • $pairTitle",
                    style = MaterialTheme.typography.labelSmall,
                    color = UdbhashCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = thread.lastMessagePreview.ifBlank { tr("কথোপকথন শুরু করুন...", "Start conversation...") },
                        style = MaterialTheme.typography.bodySmall,
                        color = UdbhashSlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    if (unread > 0) {
                        Badge(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary) {
                            Text(unread.toString())
                        }
                    }
                }
                if (thread.isBlocked || thread.resolvedModerationStatus != ModerationStatus.NONE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (thread.isBlocked) {
                            Surface(color = UdbhashDangerBg, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = tr("ব্লক করা হয়েছে", "Blocked"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UdbhashDangerRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (thread.resolvedModerationStatus != ModerationStatus.NONE) {
                            ModerationStatusBadge(thread.resolvedModerationStatus)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectoryPeerCard(
    peer: CommunicationDirectoryEntry,
    onStartChat: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("peer_card_${peer.uid}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(UdbhashSoftSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = peer.displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
            }
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = peer.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
                val roleTitle = tr(peer.resolvedRole.titleBn, peer.resolvedRole.titleEn)
                Text(
                    text = "$roleTitle${if (peer.contextLabel.isNotBlank()) " • ${peer.contextLabel}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = UdbhashMutedText
                )
            }
            Button(
                onClick = onStartChat,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary)
            ) {
                Text(tr("বার্তা", "Message"))
            }
        }
    }
}

@Composable
private fun ConversationDetailView(
    thread: ConversationThreadRecord,
    myUid: String,
    messages: List<DirectMessageRecord>,
    hasMoreOlder: Boolean,
    isSending: Boolean,
    statusBanner: String?,
    errorBanner: String?,
    onDismissBanners: () -> Unit,
    onBack: () -> Unit,
    onLoadOlder: () -> Unit,
    onInspectFile: suspend (android.net.Uri) -> Result<LocalPickedFile>,
    onSendMessage: (String, LocalPickedFile?) -> Unit,
    onAttachmentClick: (com.example.model.CommunicationAttachment) -> Unit,
    onToggleBlock: (Boolean) -> Unit,
    onReport: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var messageInput by remember { mutableStateOf("") }
    var attachedFile by remember { mutableStateOf<LocalPickedFile?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                onInspectFile(uri).onSuccess {
                    attachedFile = it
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

    val peerName = thread.otherParticipantName(myUid)
    val peerRole = thread.otherParticipantRole(myUid)
    val isBlockedByMe = thread.isBlockedBy(myUid)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
    ) {
        Surface(
            color = UdbhashBrandDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("ফিরে যান", "Back"), tint = UdbhashWhiteText)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = peerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UdbhashWhiteText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${tr(peerRole.titleBn, peerRole.titleEn)} • ${thread.schoolCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = UdbhashCyanBright
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_options_button")
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = tr("অপশন", "Options"), tint = UdbhashWhiteText)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = UdbhashPureWhite
                    ) {
                        if (!thread.isBlocked || isBlockedByMe) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isBlockedByMe) {
                                            tr("ব্লক সরান", "Unblock User")
                                        } else {
                                            tr("ব্যবহারকারীকে ব্লক করুন", "Block User")
                                        }
                                    )
                                },
                                leadingIcon = { Icon(Icons.Filled.Block, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onToggleBlock(!isBlockedByMe)
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(tr("অ্যাডমিনের নিকট রিপোর্ট করুন", "Report to Admin")) },
                            leadingIcon = { Icon(Icons.Filled.Flag, contentDescription = null, tint = UdbhashDangerRed) },
                            onClick = {
                                menuExpanded = false
                                showReportDialog = true
                            }
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            CommunicationFeedbackBanner(
                statusBanner = statusBanner,
                errorBanner = errorBanner,
                onDismiss = onDismissBanners
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hasMoreOlder) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TextButton(onClick = onLoadOlder, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(tr("পূর্বের বার্তা লোড করুন", "Load Earlier Messages"))
                        }
                    }
                }
            }

            if (messages.isEmpty()) {
                item {
                    CommunicationEmptyStateCard(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        title = tr("বার্তালাপ শুরু করুন", "Start a Conversation"),
                        subtitle = tr(
                            "এখানে পাঠানো সকল বার্তা সুরক্ষিত ও বিদ্যালয়ের নীতিমালা অনুযায়ী সংরক্ষিত থাকে।",
                            "All messages here are protected and logged per school communication policy."
                        )
                    )
                }
            } else {
                items(messages, key = { it.id.ifBlank { "${it.senderUid}_${it.sentTimeText}_${it.bodyText.hashCode()}" } }) { msg ->
                    val isMine = msg.senderUid == myUid
                    val isReadByPeer = msg.readByUids.size > 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp
                            ),
                            color = if (isMine) UdbhashRoyalBlue else UdbhashSoftSurface,
                            border = if (isMine) null else BorderStroke(1.dp, UdbhashCardBorder),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (msg.bodyText.isNotBlank()) {
                                    Text(
                                        text = msg.bodyText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) UdbhashOnPrimary else UdbhashNavy
                                    )
                                }
                                if (msg.attachments.isNotEmpty()) {
                                    AttachmentChipList(
                                        attachments = msg.attachments,
                                        onAttachmentClick = onAttachmentClick
                                    )
                                }
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = msg.sentTimeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMine) UdbhashOnPrimary.copy(alpha = 0.78f) else UdbhashMutedText
                                    )
                                    if (isMine) {
                                        Icon(
                                            imageVector = Icons.Filled.DoneAll,
                                            contentDescription = if (isReadByPeer) tr("পঠিত", "Read") else tr("প্রেরিত", "Sent"),
                                            tint = if (isReadByPeer) UdbhashAccentInk else UdbhashOnPrimary.copy(alpha = 0.65f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = UdbhashCardBorder)

        if (thread.isBlocked || thread.isLocked) {
            Surface(
                color = UdbhashDangerBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (thread.isLocked) Icons.Filled.Lock else Icons.Filled.Block,
                        contentDescription = null,
                        tint = UdbhashDangerRed
                    )
                    Text(
                        text = if (thread.isLocked) {
                            tr("অ্যাডমিন কর্তৃক এই কথোপকথন লক করা হয়েছে।", "This conversation has been locked by administration.")
                        } else if (isBlockedByMe) {
                            tr("আপনি এই ব্যবহারকারীকে ব্লক করেছেন।", "You have blocked this user.")
                        } else {
                            tr("এই কথোপকথনটি বর্তমানে ব্লক রয়েছে।", "This conversation is currently blocked.")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = UdbhashDangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    if (isBlockedByMe && !thread.isLocked) {
                        TextButton(
                            onClick = { onToggleBlock(false) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(tr("আনব্লক", "Unblock"))
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UdbhashPureWhite)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (attachedFile != null) {
                    Surface(color = UdbhashSoftSurface, shape = RoundedCornerShape(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = attachedFile!!.fileName,
                                style = MaterialTheme.typography.labelMedium,
                                color = UdbhashNavy,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { attachedFile = null },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = tr("সরান", "Remove"))
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            filePicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "image/*",
                                    "application/msword",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                )
                            )
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_attach_button")
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = tr("ফাইল সংযুক্ত করুন", "Attach file"), tint = UdbhashAccentInk)
                    }

                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("chat_message_input"),
                        placeholder = { Text(tr("বার্তা লিখুন...", "Type a message...")) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp)
                    )

                    IconButton(
                        onClick = {
                            val text = messageInput
                            val file = attachedFile
                            messageInput = ""
                            attachedFile = null
                            onSendMessage(text, file)
                        },
                        enabled = !isSending && (messageInput.isNotBlank() || attachedFile != null),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = UdbhashAccentInk, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = tr("পাঠান", "Send"), tint = UdbhashAccentInk)
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(24.dp),
            title = { Text(tr("অভিযোগ / রিপোর্ট দাখিল করুন", "Submit Safety Report"), fontWeight = FontWeight.Bold, color = UdbhashNavy) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text(tr("রিপোর্টের কারণ বিস্তারিত লিখুন", "Describe the reason for reporting")) },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .imePadding()
                        .testTag("report_reason_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val r = reportReason
                        reportReason = ""
                        showReportDialog = false
                        onReport(r)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashDangerRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("submit_report_button")
                ) {
                    Text(tr("রিপোর্ট পাঠান", "Submit Report"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showReportDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(tr("বাতিল", "Cancel")) }
            }
        )
    }
}

@Composable
private fun ModerationReportCard(
    report: ModerationReportRecord,
    thread: ConversationThreadRecord?,
    onResolve: (ModerationStatus, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${report.reporterName} ➔ ${report.reportedName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                ModerationStatusBadge(thread?.resolvedModerationStatus ?: ModerationStatus.REPORTED)
            }
            Text(
                text = tr("কারণ: ${report.reason}", "Reason: ${report.reason}"),
                style = MaterialTheme.typography.bodySmall,
                color = UdbhashDangerRed
            )
            if (report.excerpt.isNotBlank()) {
                Text(
                    text = tr("বার্তা অংশ: \"${report.excerpt}\"", "Message excerpt: \"${report.excerpt}\""),
                    style = MaterialTheme.typography.labelSmall,
                    color = UdbhashMutedText
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onResolve(
                            ModerationStatus.RESOLVED,
                            trStatic("সতর্কতামূলক সমাধান প্রদান করা হয়েছে।", "Resolved with safety warning.")
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(tr("সমাধান করুন", "Resolve"))
                }
                Button(
                    onClick = {
                        onResolve(
                            ModerationStatus.LOCKED,
                            trStatic("নিরাপত্তা নীতির কারণে অ্যাডমিন কর্তৃক লক করা হয়েছে।", "Locked by admin due to safety policy.")
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashDangerRed),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(tr("থ্রেড লক করুন", "Lock Thread"))
                }
            }
        }
    }
}
