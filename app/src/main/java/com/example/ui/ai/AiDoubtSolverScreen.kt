package com.example.ui.ai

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiChatGenerationState
import com.example.model.AiChatMessage
import com.example.model.AiQuickPromptRegistry
import com.example.model.SchoolAiContext
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBorder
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
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun AiDoubtSolverScreen(
    viewModel: AiHubViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.chatMessages.collectAsState()
    val chatState by viewModel.chatState.collectAsState()
    val schoolContext by viewModel.schoolContext.collectAsState()
    var inputQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isGenerating = chatState is AiChatGenerationState.Loading || chatState is AiChatGenerationState.Streaming
    val quickPrompts = remember(schoolContext.role) {
        AiQuickPromptRegistry.promptsForRole(schoolContext.role)
    }

    val lastMsgLength = messages.lastOrNull()?.text?.length ?: 0
    LaunchedEffect(messages.size, lastMsgLength) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .imePadding()
    ) {
        // Branded AI Chatbot Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = UdbhashBrandDark,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = CircleShape,
                        color = UdbhashCyanBright.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, UdbhashCyanBright.copy(alpha = 0.45f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SmartToy,
                                contentDescription = tr("উদ্ভাস এআই সহায়ক", "UDBHASH AI Assistant"),
                                tint = UdbhashCyanBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = tr("উদ্ভাস এআই চ্যাটবট", "UDBHASH AI Chatbot"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = UdbhashWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("ai_doubt_title")
                        )
                        Text(
                            text = tr(
                                "${schoolContext.role.titleBn} মোড • তাৎক্ষণিক স্মার্ট সহায়তা",
                                "${schoolContext.role.titleEn} Mode • Live Smart Assistance"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashCyanBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (messages.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearChat() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_clear_chat")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = tr("নতুন চ্যাট", "New chat"),
                            tint = UdbhashWhiteText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tr("নতুন", "Clear"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = UdbhashWhiteText
                        )
                    }
                }
            }
        }

        // Chat Transcript or Welcome Onboarding View
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (messages.isEmpty()) {
                ChatWelcomeState(
                    schoolContext = schoolContext,
                    quickPrompts = quickPrompts,
                    onPromptClick = { selectedPrompt ->
                        viewModel.sendChatMessage(selectedPrompt)
                    }
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubbleItem(
                            message = msg,
                            onRetryClick = { viewModel.retryLastChatMessage() }
                        )
                    }
                }
            }
        }

        // Compact Suggestion Bar while chatting
        if (messages.isNotEmpty() && !isGenerating) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { suggestion ->
                    val label = tr(suggestion.labelBn, suggestion.labelEn)
                    val prompt = tr(suggestion.promptBn, suggestion.promptEn)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { viewModel.sendChatMessage(prompt) }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = UdbhashAccentInk
                            )
                        }
                    }
                }
            }
        }

        // Message Composer Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = inputQuery,
                    onValueChange = { inputQuery = it },
                    placeholder = {
                        Text(
                            text = placeholderForRole(schoolContext.role),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashMutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("input_doubt_query"),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputQuery.isNotBlank() && !isGenerating) {
                                val text = inputQuery
                                inputQuery = ""
                                viewModel.sendChatMessage(text)
                            }
                        }
                    )
                )
                Button(
                    onClick = {
                        if (inputQuery.isNotBlank() && !isGenerating) {
                            val text = inputQuery
                            inputQuery = ""
                            viewModel.sendChatMessage(text)
                        }
                    },
                    enabled = inputQuery.isNotBlank() && !isGenerating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary,
                        disabledContainerColor = UdbhashCardBorder,
                        disabledContentColor = UdbhashMutedText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(50.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_send_doubt")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = UdbhashAccentInk
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = tr("বার্তা পাঠান", "Send message"),
                            tint = UdbhashOnPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatWelcomeState(
    schoolContext: SchoolAiContext,
    quickPrompts: List<com.example.model.AiQuickPrompt>,
    onPromptClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = welcomeHeadlineForRole(schoolContext),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                    }
                    Text(
                        text = welcomeBodyForRole(schoolContext.role),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = UdbhashSlateText
                    )
                    if (schoolContext.todayClassesSummary.isNotEmpty() || schoolContext.recentNoticesTitles.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = UdbhashSoftSurface
                        ) {
                            Text(
                                text = tr(
                                    "লাইভ স্কুল প্রেক্ষাপট সংযুক্ত: ${schoolContext.recentNoticesTitles.size}টি নোটিশ, ${schoolContext.todayClassesSummary.size}টি ক্লাস ও ${schoolContext.upcomingExamsTitles.size}টি পরীক্ষার তথ্য।",
                                    "Live school context linked: ${schoolContext.recentNoticesTitles.size} notices, ${schoolContext.todayClassesSummary.size} classes & ${schoolContext.upcomingExamsTitles.size} exams."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashAccentInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = tr("দ্রুত শুরু করতে নিচের যেকোনো বিষয়ে ট্যাপ করুন:", "Tap any suggested prompt to start:"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = UdbhashNavy,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(quickPrompts) { promptItem ->
            val label = tr(promptItem.labelBn, promptItem.labelEn)
            val fullPrompt = tr(promptItem.promptBn, promptItem.promptEn)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { onPromptClick(fullPrompt) }
                    .testTag("ai_quick_prompt"),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = UdbhashSoftSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = UdbhashAccentInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = label,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = fullPrompt,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: AiChatMessage,
    onRetryClick: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember(message.id) { mutableStateOf(false) }

    if (message.isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .testTag("chat_user_bubble"),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                color = UdbhashRoyalBlue
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = message.text,
                        fontFamily = BengaliFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = UdbhashOnPrimary
                    )
                    if (message.timestamp.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = message.timestamp,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashOnPrimary.copy(alpha = 0.78f),
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(30.dp),
                shape = CircleShape,
                color = if (message.isError) UdbhashDangerBg else UdbhashSoftSurface,
                border = BorderStroke(1.dp, if (message.isError) UdbhashDangerBorder else UdbhashCardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (message.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (message.isError) UdbhashDangerRed else UdbhashAccentInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 320.dp)
                    .testTag("doubt_card"),
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                color = if (message.isError) UdbhashDangerBg else UdbhashPureWhite,
                border = BorderStroke(1.dp, if (message.isError) UdbhashDangerBorder else UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    if (message.isStreaming && message.text.isBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = UdbhashAccentInk
                            )
                            Text(
                                text = tr("এআই চিন্তা করছে ও উত্তর লিখছে...", "Thinking and drafting reply..."),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashAccentInk
                            )
                        }
                    } else {
                        SelectionContainer {
                            Text(
                                text = message.text,
                                fontFamily = BengaliFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = if (message.isError) UdbhashDangerRed else UdbhashNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (message.isStreaming) {
                                    tr("লিখছে...", "Streaming...")
                                } else {
                                    message.timestamp
                                },
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = if (message.isError) UdbhashDangerRed else UdbhashMutedText
                            )

                            if (message.isError) {
                                OutlinedButton(
                                    onClick = onRetryClick,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, UdbhashDangerRed),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_retry_chat")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = tr("আবার চেষ্টা করুন", "Retry"),
                                        tint = UdbhashDangerRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tr("আবার চেষ্টা", "Retry"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UdbhashDangerRed
                                    )
                                }
                            } else if (!message.isStreaming && message.text.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(message.text))
                                        copied = true
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = tr("উত্তর কপি করুন", "Copy answer"),
                                        tint = if (copied) UdbhashSuccessGreen else UdbhashMutedText,
                                        modifier = Modifier.size(18.dp)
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

@Composable
private fun welcomeHeadlineForRole(context: SchoolAiContext): String {
    val name = context.fullName.ifBlank { tr(context.role.titleBn, context.role.titleEn) }
    return tr(
        "স্বাগতম, $name! আমি আপনার উদ্ভাস এআই সহায়ক",
        "Welcome, $name! I am your UDBHASH AI Assistant"
    )
}

@Composable
private fun welcomeBodyForRole(role: UserRole): String = when (role) {
    UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> tr(
        "ক্লাস লেসন প্ল্যান, সৃজনশীল ও MCQ প্রশ্নপত্র, বা অভিভাবক বার্তা দ্রুত তৈরি করতে সহায়তা নিন।",
        "Get instant help drafting lesson plans, creative/MCQ questions, or parent feedback notes."
    )
    UserRole.ADMIN, UserRole.HEAD_TEACHER -> tr(
        "বিদ্যালয়ের অফিশিয়াল নোটিশ, সভার এজেন্ডা, একাডেমিক পরিকল্পনা বা রিপোর্ট সারসংক্ষেপ তৈরিতে সাহায্য নিন।",
        "Draft official school notices, meeting agendas, academic policies, and administrative summaries."
    )
    UserRole.SMC_MEMBER -> tr(
        "এসএমসি সভার এজেন্ডা, প্রাতিষ্ঠানিক উন্নয়ন প্রস্তাবনা বা স্কুল প্রতিবেদন বিশ্লেষণে সহায়তা নিন।",
        "Draft SMC meeting agendas, institutional development notes, or review school reports."
    )
    UserRole.GUARDIAN -> tr(
        "সন্তানের বাড়ির কাজ ও পরীক্ষার প্রস্তুতিতে সহায়তা, পড়াশোনার পরামর্শ বা শিক্ষকের জন্য বার্তা লিখতে প্রশ্ন করুন।",
        "Get practical study guidance for your child, exam support tips, or draft messages for teachers."
    )
    UserRole.STAFF -> tr(
        "ছুটির আবেদন, অফিসিয়াল চিঠি, দৈনন্দিন কাজের চেকলিস্ট বা দাপ্তরিক নোট সহজে তৈরি করুন।",
        "Draft leave applications, official letters, daily facility checklists, or office memos effortlessly."
    )
    UserRole.EDUCATION_ENTHUSIAST -> tr(
        "বিদ্যালয়ের ইতিহাস, পাঠ্যক্রম, সহশিক্ষা কার্যক্রম বা শিক্ষামূলক যেকোনো প্রশ্ন করুন।",
        "Ask about school activities, curriculum overview, or general educational topics."
    )
}

@Composable
private fun placeholderForRole(role: UserRole): String = when (role) {
    UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> tr("লেসন প্ল্যান বা প্রশ্নের বিষয় লিখুন...", "Ask about lesson plans or questions...")
    UserRole.ADMIN, UserRole.HEAD_TEACHER -> tr("নোটিশ বা প্রশাসনিক সহায়তার কথা লিখুন...", "Ask to draft a notice or plan...")
    UserRole.SMC_MEMBER -> tr("এসএমসি সভা বা প্রতিবেদন বিষয়ে লিখুন...", "Ask about SMC agendas or reports...")
    UserRole.GUARDIAN -> tr("সন্তানের পড়া বা স্কুল সম্পর্কে লিখুন...", "Ask about study tips or school help...")
    UserRole.STAFF -> tr("দাপ্তরিক চিঠি বা কাজের কথা লিখুন...", "Ask to draft a memo or leave note...")
    UserRole.EDUCATION_ENTHUSIAST -> tr("শিক্ষা ও বিদ্যালয় সম্পর্কে প্রশ্ন লিখুন...", "Ask an educational question...")
}
