package com.example.ui.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiHubRepository
import com.example.model.AiChatGenerationState
import com.example.model.AiChatMessage
import com.example.model.AiQuizSession
import com.example.model.AiQuizUiState
import com.example.model.AiSummaryUiState
import com.example.model.SchoolAiContext
import com.example.ui.theme.isCurrentLocaleBengali
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "AiHubViewModel"

class AiHubViewModel(
    private val repository: AiHubRepository = AiHubRepository()
) : ViewModel() {

    private val _schoolContext = MutableStateFlow(SchoolAiContext())
    val schoolContext: StateFlow<SchoolAiContext> = _schoolContext.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _chatState = MutableStateFlow<AiChatGenerationState>(AiChatGenerationState.Idle)
    val chatState: StateFlow<AiChatGenerationState> = _chatState.asStateFlow()

    private val _quizState = MutableStateFlow<AiQuizUiState>(AiQuizUiState.Setup)
    val quizState: StateFlow<AiQuizUiState> = _quizState.asStateFlow()

    private val _summaryState = MutableStateFlow<AiSummaryUiState>(AiSummaryUiState.Idle)
    val summaryState: StateFlow<AiSummaryUiState> = _summaryState.asStateFlow()

    private var chatJob: Job? = null
    private var lastFailedChatPrompt: String? = null

    fun updateSchoolContext(context: SchoolAiContext) {
        _schoolContext.value = context
    }

    fun sendChatMessage(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) return
        if (_chatState.value is AiChatGenerationState.Loading || _chatState.value is AiChatGenerationState.Streaming) {
            return
        }

        val nowLabel = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val priorHistory = _chatMessages.value.filter { !it.isError && !it.isStreaming }
        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = query,
            timestamp = nowLabel
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderAssistantMsg = AiChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            timestamp = nowLabel,
            isStreaming = true
        )

        lastFailedChatPrompt = query
        _chatMessages.value = priorHistory + userMsg + placeholderAssistantMsg
        _chatState.value = AiChatGenerationState.Loading

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                val finalReply = repository.sendChatMessageStream(
                    priorMessages = priorHistory,
                    userMessage = query,
                    schoolContext = _schoolContext.value,
                    onStreamDelta = { accumulated ->
                        _chatState.value = AiChatGenerationState.Streaming
                        _chatMessages.update { list ->
                            list.map { item ->
                                if (item.id == assistantMsgId) {
                                    item.copy(text = accumulated, isStreaming = true, isError = false)
                                } else {
                                    item
                                }
                            }
                        }
                    }
                )
                lastFailedChatPrompt = null
                _chatMessages.update { list ->
                    list.map { item ->
                        if (item.id == assistantMsgId) {
                            item.copy(text = finalReply, isStreaming = false, isError = false)
                        } else {
                            item
                        }
                    }
                }
                _chatState.value = AiChatGenerationState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat reply timed out after fallback attempt", e)
                val msg = localizedTimeoutError()
                markChatMessageError(assistantMsgId, msg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed", e)
                val msg = formatReadableError(e)
                markChatMessageError(assistantMsgId, msg)
            }
        }
    }

    fun retryLastChatMessage() {
        val retryPrompt = lastFailedChatPrompt ?: return
        // Strip the failed placeholder and duplicate failed user message before resending
        _chatMessages.update { list ->
            list.dropLastWhile { it.isError || (it.isUser && it.text == retryPrompt) }
        }
        _chatState.value = AiChatGenerationState.Idle
        sendChatMessage(retryPrompt)
    }

    fun clearChat() {
        chatJob?.cancel()
        lastFailedChatPrompt = null
        _chatMessages.value = emptyList()
        _chatState.value = AiChatGenerationState.Idle
    }

    private fun markChatMessageError(assistantMsgId: String, errorMessage: String) {
        _chatMessages.update { list ->
            list.map { item ->
                if (item.id == assistantMsgId) {
                    item.copy(text = errorMessage, isStreaming = false, isError = true)
                } else {
                    item
                }
            }
        }
        _chatState.value = AiChatGenerationState.Error(errorMessage)
    }

    fun generateQuiz(rawTopic: String) {
        val topic = rawTopic.trim()
        if (topic.isBlank()) return
        viewModelScope.launch {
            _quizState.value = AiQuizUiState.Loading
            try {
                val questions = repository.generateQuiz(topic, _schoolContext.value)
                _quizState.value = AiQuizUiState.Active(
                    AiQuizSession(topic = topic, questions = questions)
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out after fallback attempt", e)
                _quizState.value = AiQuizUiState.Error(localizedTimeoutError(), topic)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizState.value = AiQuizUiState.Error(formatReadableError(e), topic)
            }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val current = _quizState.value as? AiQuizUiState.Active ?: return
        _quizState.value = current.copy(
            session = current.session.copy(selectedOptionIndex = optionIndex)
        )
    }

    fun submitQuizAnswer() {
        val current = _quizState.value as? AiQuizUiState.Active ?: return
        val session = current.session
        val selected = session.selectedOptionIndex ?: return
        val currentQ = session.questions.getOrNull(session.currentQuestionIndex) ?: return

        val isCorrect = selected == currentQ.correctAnswerIndex
        val newScore = if (isCorrect) session.score + 1 else session.score
        val nextIndex = session.currentQuestionIndex + 1

        val updatedSession = if (nextIndex >= session.questions.size) {
            session.copy(score = newScore, isCompleted = true, selectedOptionIndex = null)
        } else {
            session.copy(
                score = newScore,
                currentQuestionIndex = nextIndex,
                selectedOptionIndex = null
            )
        }
        _quizState.value = AiQuizUiState.Active(updatedSession)
    }

    fun resetQuiz() {
        _quizState.value = AiQuizUiState.Setup
    }

    fun summarizeTopic(rawTopic: String) {
        val topic = rawTopic.trim()
        if (topic.isBlank()) return
        viewModelScope.launch {
            _summaryState.value = AiSummaryUiState.Loading
            try {
                val fullSummary = repository.summarizeTopicStream(
                    topic = topic,
                    schoolContext = _schoolContext.value,
                    onStreamDelta = { accumulated ->
                        _summaryState.value = AiSummaryUiState.Streaming(accumulated)
                    }
                )
                _summaryState.value = AiSummaryUiState.Success(fullSummary)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Summary generation timed out after fallback attempt", e)
                _summaryState.value = AiSummaryUiState.Error(localizedTimeoutError(), topic)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Summary generation failed", e)
                _summaryState.value = AiSummaryUiState.Error(formatReadableError(e), topic)
            }
        }
    }

    private fun localizedTimeoutError(): String =
        if (isCurrentLocaleBengali()) {
            "সার্ভার থেকে উত্তর আসতে সময় বেশি লেগেছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
        } else {
            "The request timed out while waiting for AI response. Please try again."
        }

    private fun formatReadableError(e: Exception): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        return if (raw.isNotEmpty()) {
            raw
        } else if (isCurrentLocaleBengali()) {
            "এআই সংযোগে ত্রুটি ঘটেছে। অনুগ্রহ করে ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
        } else {
            "Failed to connect to Firebase AI. Please check your connection and try again."
        }
    }
}
