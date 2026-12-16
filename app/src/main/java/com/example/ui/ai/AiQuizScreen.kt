package com.example.ui.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiQuizUiState
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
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
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun AiQuizScreen(
    viewModel: AiHubViewModel,
    modifier: Modifier = Modifier
) {
    val quizState by viewModel.quizState.collectAsState()
    val defaultTopic = tr("নিউটনের গতিসূত্র ও বল", "Newton's Laws of Motion & Force")
    var topicInput by remember(defaultTopic) { mutableStateOf(defaultTopic) }

    val quickTopics = listOf(
        tr("নিউটনের গতিসূত্র", "Newton's Laws of Motion") to "physics",
        tr("বীজগণিত ও সমীকরণ", "Algebra & Equations") to "math",
        tr("বাংলাদেশ ও মুক্তিযুদ্ধ", "Bangladesh Liberation War") to "history",
        tr("English Grammar & Tenses", "English Grammar & Tenses") to "english"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = tr("এআই কুইজ জেনারেটর ও প্র্যাকটিস", "AI Quiz Generator & Practice"),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = UdbhashNavy,
            modifier = Modifier.testTag("ai_quiz_title")
        )

        when (val state = quizState) {
            AiQuizUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = UdbhashAccentInk)
                        Text(
                            text = tr("এআই আপনার জন্য নতুন MCQ কুইজ তৈরি করছে...", "Generating fresh MCQ questions with AI..."),
                            fontFamily = BengaliFontFamily,
                            fontSize = 14.sp,
                            color = UdbhashAccentInk
                        )
                    }
                }
            }

            AiQuizUiState.Setup -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = tr("যেকোনো অধ্যায়ের ওপর ৫টি MCQ প্রশ্ন অনুশীলন করুন", "Practice 5 tailored MCQs on any subject or chapter"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 13.sp,
                                color = UdbhashSlateText
                            )
                            OutlinedTextField(
                                value = topicInput,
                                onValueChange = { topicInput = it },
                                label = {
                                    Text(
                                        tr("বিষয়ের নাম বা অধ্যায় লিখুন", "Enter subject or chapter topic"),
                                        fontFamily = BengaliFontFamily
                                    )
                                },
                                textStyle = udbhashInputTextStyle(),
                                colors = udbhashInputColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 56.dp)
                                    .testTag("input_quiz_topic")
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickTopics.forEach { (label, _) ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = UdbhashSoftSurface,
                                        border = BorderStroke(1.dp, UdbhashCardBorder),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable { topicInput = label }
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
                            Button(
                                onClick = { viewModel.generateQuiz(topicInput) },
                                enabled = topicInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UdbhashRoyalBlue,
                                    contentColor = UdbhashOnPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_generate_quiz")
                            ) {
                                Text(
                                    text = tr("এআই কুইজ শুরু করুন", "Start AI Quiz"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = UdbhashOnPrimary
                                )
                            }
                        }
                    }
                }
            }

            is AiQuizUiState.Error -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashDangerBg,
                    border = BorderStroke(1.dp, UdbhashDangerBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = UdbhashDangerRed
                            )
                            Text(
                                text = tr("কুইজ তৈরি করা যায়নি", "Could not generate quiz"),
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
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { viewModel.generateQuiz(state.topic) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = UdbhashRoyalBlue,
                                    contentColor = UdbhashOnPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_retry_quiz")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("আবার চেষ্টা করুন", "Retry"), fontFamily = BengaliFontFamily)
                            }
                            OutlinedButton(
                                onClick = { viewModel.resetQuiz() },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(tr("বিষয় পরিবর্তন", "Change Topic"), fontFamily = BengaliFontFamily, color = UdbhashNavy)
                            }
                        }
                    }
                }
            }

            is AiQuizUiState.Active -> {
                val session = state.session
                if (session.isCompleted) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_result_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = UdbhashSuccessBg),
                            border = BorderStroke(1.dp, UdbhashSuccessBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = UdbhashSuccessGreen,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = tr("কুইজ সম্পন্ন হয়েছে!", "Quiz Completed!"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr(
                                        "আপনার স্কোর: ${session.score} / ${session.questions.size}",
                                        "Your Score: ${session.score} / ${session.questions.size}"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = UdbhashSuccessGreen
                                )
                                Button(
                                    onClick = { viewModel.resetQuiz() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = UdbhashRoyalBlue,
                                        contentColor = UdbhashOnPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.padding(top = 6.dp).heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = tr("নতুন কুইজ খেলুন", "Take Another Quiz"),
                                        fontFamily = BengaliFontFamily,
                                        color = UdbhashOnPrimary
                                    )
                                }
                            }
                        }

                        session.questions.forEachIndexed { idx, q ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = UdbhashPureWhite,
                                border = BorderStroke(1.dp, UdbhashCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${q.questionBn}",
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = UdbhashNavy
                                    )
                                    val correctAns = q.optionsBn.getOrNull(q.correctAnswerIndex).orEmpty()
                                    Text(
                                        text = tr("সঠিক উত্তর: $correctAns", "Correct Answer: $correctAns"),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = UdbhashSuccessGreen
                                    )
                                    if (q.explanationBn.isNotBlank()) {
                                        Text(
                                            text = q.explanationBn,
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp,
                                            color = UdbhashSlateText
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val currentQ = session.questions[session.currentQuestionIndex]
                    val progress = (session.currentQuestionIndex + 1).toFloat() / session.questions.size.coerceAtLeast(1)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(
                                    "প্রশ্ন ${session.currentQuestionIndex + 1} / ${session.questions.size}",
                                    "Question ${session.currentQuestionIndex + 1} / ${session.questions.size}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = UdbhashAccentInk,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Text(
                                text = session.topic,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = UdbhashAccentInk,
                            trackColor = UdbhashCardBorder
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
                            border = BorderStroke(1.dp, UdbhashCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = currentQ.questionBn,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    lineHeight = 23.sp,
                                    color = UdbhashNavy
                                )
                            }
                        }

                        currentQ.optionsBn.forEachIndexed { index, optionText ->
                            val isSelected = session.selectedOptionIndex == index
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) UdbhashAccentInk.copy(alpha = 0.1f) else UdbhashPureWhite,
                                border = BorderStroke(1.dp, if (isSelected) UdbhashAccentInk else UdbhashCardBorder),
                                onClick = { viewModel.selectQuizOption(index) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { viewModel.selectQuizOption(index) }
                                    )
                                    Text(
                                        text = optionText,
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 14.sp,
                                        color = UdbhashNavy
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = { viewModel.submitQuizAnswer() },
                            enabled = session.selectedOptionIndex != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_submit_quiz_answer")
                        ) {
                            Text(
                                text = if (session.currentQuestionIndex + 1 == session.questions.size) {
                                    tr("কুইজ শেষ করুন", "Finish Quiz")
                                } else {
                                    tr("পরবর্তী প্রশ্ন", "Next Question")
                                },
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = UdbhashOnPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
