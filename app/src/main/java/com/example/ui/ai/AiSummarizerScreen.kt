package com.example.ui.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiSummaryUiState
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun AiSummarizerScreen(
    viewModel: AiHubViewModel,
    modifier: Modifier = Modifier
) {
    val summaryState by viewModel.summaryState.collectAsState()
    var topicInput by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .imePadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = tr("এআই নোটস ও চ্যাপ্টার সামারি", "AI Notes & Chapter Summary"),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = UdbhashNavy,
            modifier = Modifier.testTag("ai_summarizer_title")
        )

        OutlinedTextField(
            value = topicInput,
            onValueChange = { topicInput = it },
            label = {
                Text(
                    tr("অধ্যায় বা পাঠের নাম লিখুন", "Enter chapter or lesson topic"),
                    fontFamily = BengaliFontFamily
                )
            },
            textStyle = udbhashInputTextStyle(),
            colors = udbhashInputColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .testTag("input_summarizer_topic")
        )

        Button(
            onClick = {
                copied = false
                viewModel.summarizeTopic(topicInput)
            },
            enabled = topicInput.isNotBlank() && summaryState !is AiSummaryUiState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_generate_summary")
        ) {
            Text(
                text = tr("এআই সারসংক্ষেপ তৈরি করুন", "Generate AI Summary"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                color = UdbhashOnPrimary
            )
        }

        when (val state = summaryState) {
            AiSummaryUiState.Idle -> Unit

            AiSummaryUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(color = UdbhashAccentInk)
                    Text(
                        text = tr("এআই মূল পয়েন্ট ও নোটস সাজাচ্ছে...", "Drafting key study notes..."),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashAccentInk
                    )
                }
            }

            is AiSummaryUiState.Streaming -> {
                SummaryOutputCard(
                    summaryText = state.text,
                    isStreaming = true,
                    copied = false,
                    onCopyClick = {}
                )
            }

            is AiSummaryUiState.Success -> {
                SummaryOutputCard(
                    summaryText = state.text,
                    isStreaming = false,
                    copied = copied,
                    onCopyClick = {
                        clipboardManager.setText(AnnotatedString(state.text))
                        copied = true
                    }
                )
            }

            is AiSummaryUiState.Error -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashDangerBg,
                    border = BorderStroke(1.dp, UdbhashDangerBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = UdbhashDangerRed)
                            Text(
                                text = tr("সারসংক্ষেপ তৈরি করা যায়নি", "Could not generate summary"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashDangerRed
                            )
                        }
                        Text(
                            text = state.message,
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                        Button(
                            onClick = { viewModel.summarizeTopic(state.topic) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_retry_summary")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("আবার চেষ্টা করুন", "Retry"), fontFamily = BengaliFontFamily)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryOutputCard(
    summaryText: String,
    isStreaming: Boolean,
    copied: Boolean,
    onCopyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("summary_result_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isStreaming) {
                        tr("সারসংক্ষেপ তৈরি হচ্ছে...", "Generating summary...")
                    } else {
                        tr("সারসংক্ষেপ ও মূল পয়েন্ট:", "Summary & Key Points:")
                    },
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                if (!isStreaming) {
                    IconButton(onClick = onCopyClick, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = tr("সারসংক্ষেপ কপি করুন", "Copy summary"),
                            tint = if (copied) UdbhashSuccessGreen else UdbhashMutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            SelectionContainer {
                Text(
                    text = summaryText,
                    fontFamily = BengaliFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = UdbhashNavy
                )
            }
        }
    }
}
