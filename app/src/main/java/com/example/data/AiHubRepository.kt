package com.example.data

import android.util.Log
import com.example.model.AiChatMessage
import com.example.model.AiQuizQuestion
import com.example.model.SchoolAiContext
import com.example.ui.theme.isCurrentLocaleBengali
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiHubRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiHubRepository {

    private val schoolAssistantSystemInstruction: Content by lazy {
        content {
            text(
                """
                You are "উদ্ভাস এআই সহায়ক" (UDBHASH AI Assistant), the official smart campus assistant of Ujangram Secondary School (উজানগ্রাম মাধ্যমিক বিদ্যালয়).
                Follow these core principles:
                1. Respond in clear, respectful, natural Bengali when the user writes in Bengali (or when the active app locale is Bengali), and clear natural English when asked in English.
                2. Adapt your assistance to the user's active school role (Student tutor/study coach, Teacher lesson & assessment helper, Admin notice & agenda drafter, Guardian guidance & communication helper, or Staff office assistant).
                3. Format explanations neatly with short paragraphs and concise bullet points so students and educators can read easily on mobile screens.
                4. Be honest about what you know: never fabricate real student grades, attendance numbers, fee receipts, or private school records that are not provided in the active campus context; instead guide the user to check the corresponding module in the app.
                5. Encourage safe, constructive, academic, and respectful school communication.
                """.trimIndent()
            )
        }
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = schoolAssistantSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel: GenerativeModel by lazy {
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel: GenerativeModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val quizItemSchema = Schema.obj(
        properties = mapOf(
            "question" to Schema.string(description = "The multiple choice question text"),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly four distinct answer options"
            ),
            "correctAnswerIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
            "explanation" to Schema.string(description = "Short educational explanation of the correct answer")
        )
    )

    private val quizResponseSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = quizItemSchema,
                description = "List of 5 multiple choice quiz questions"
            )
        )
    )

    private val quizSystemInstruction: Content by lazy {
        content {
            text(
                "You are an expert secondary school curriculum designer creating accurate, age-appropriate 5-question multiple choice quizzes with clear explanations."
            )
        }
    }

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = quizSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuizModel: GenerativeModel by lazy {
        createQuizModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackQuizModel: GenerativeModel by lazy {
        createQuizModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val summarySystemInstruction: Content by lazy {
        content {
            text(
                "You are an academic study-notes expert for secondary school students. Produce crisp, well-organized revision notes with key definitions, formulas or facts, and exam tips."
            )
        }
    }

    private fun createSummaryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = summarySystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primarySummaryModel: GenerativeModel by lazy {
        createSummaryModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackSummaryModel: GenerativeModel by lazy {
        createSummaryModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Multi-turn streaming chat reply with live school & user role context.
     * Emits accumulated reply text chunks via [onStreamDelta] while returning the final text.
     */
    suspend fun sendChatMessageStream(
        priorMessages: List<AiChatMessage>,
        userMessage: String,
        schoolContext: SchoolAiContext,
        onStreamDelta: (accumulatedText: String) -> Unit
    ): String {
        val isBn = isCurrentLocaleBengali()
        val historyContent = buildList {
            add(
                content("user") {
                    text(
                        if (isBn) {
                            "[সক্রিয় ব্যবহারকারী ও বিদ্যালয়ের প্রেক্ষাপট]\n${schoolContext.toPromptContext(true)}\nঅনুগ্রহ করে এই ভূমিকা ও প্রেক্ষাপট মাথায় রেখে উত্তর দিন।"
                        } else {
                            "[Active User & Campus Context]\n${schoolContext.toPromptContext(false)}\nPlease keep this role and campus context in mind while assisting."
                        }
                    )
                }
            )
            add(
                content("model") {
                    text(
                        if (isBn) {
                            "বুঝেছি। আমি উদ্ভাস এআই সহায়ক হিসেবে আপনার বর্তমান ভূমিকা অনুযায়ী সহায়তা করতে প্রস্তুত।"
                        } else {
                            "Understood. I am ready to assist you as UDBHASH AI Assistant tailored to your active role."
                        }
                    )
                }
            )
            priorMessages
                .filter { !it.isError && !it.isStreaming && it.text.isNotBlank() }
                .takeLast(14)
                .forEach { msg ->
                    add(content(if (msg.isUser) "user" else "model") { text(msg.text) })
                }
        }

        val fullReply = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = historyContent)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamDelta(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }

        if (fullReply.isBlank()) {
            throw IllegalStateException(
                if (isBn) "এআই থেকে কোনো উত্তর পাওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                else "The AI model returned an empty response. Please try again."
            )
        }
        return fullReply
    }

    /**
     * Generates a 5-question multiple choice quiz using structured JSON Schema + streaming.
     */
    suspend fun generateQuiz(topic: String, schoolContext: SchoolAiContext): List<AiQuizQuestion> {
        val isBn = isCurrentLocaleBengali()
        val classHint = if (schoolContext.assignedClasses.isNotEmpty()) {
            schoolContext.assignedClasses.joinToString(", ")
        } else {
            if (isBn) "মাধ্যমিক শ্রেণি (৬ষ্ঠ–১০ম)" else "Secondary School (Grades 6-10)"
        }

        val prompt = if (isBn) {
            "বিষয়/অধ্যায়: '$topic' ($classHint)। উজানগ্রাম মাধ্যমিক বিদ্যালয়ের শিক্ষার্থীদের জন্য ৫টি মানসম্মত বহুনির্বাচনি (MCQ) প্রশ্ন তৈরি করো। প্রশ্ন, ৪টি বিকল্প ও সংক্ষিপ্ত ব্যাখ্যা স্পষ্ট ও নির্ভুল বাংলায় দাও।"
        } else {
            "Topic/Chapter: '$topic' ($classHint). Create 5 high-quality multiple choice questions for secondary school students with 4 clear options and a concise educational explanation in clear English."
        }

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException(
                if (isBn) "কুইজ তৈরিতে খালি উত্তর পাওয়া গেছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
                else "Model returned empty JSON for quiz generation. Please try again."
            )
        }

        val root = JSONObject(jsonString)
        val questionsArray = root.getJSONArray("questions")
        val parsed = mutableListOf<AiQuizQuestion>()
        for (i in 0 until questionsArray.length()) {
            val item = questionsArray.getJSONObject(i)
            val questionText = item.getString("question").trim()
            val optionsArray = item.getJSONArray("options")
            val options = (0 until optionsArray.length()).map { idx -> optionsArray.getString(idx).trim() }
            if (questionText.isNotBlank() && options.size >= 2) {
                val correctIdx = item.optInt("correctAnswerIndex", 0)
                    .coerceIn(0, options.lastIndex)
                val explanation = item.optString("explanation", "").trim()
                parsed.add(
                    AiQuizQuestion(
                        questionBn = questionText,
                        optionsBn = options,
                        correctAnswerIndex = correctIdx,
                        explanationBn = explanation
                    )
                )
            }
        }

        if (parsed.isEmpty()) {
            throw IllegalStateException(
                if (isBn) "কুইজের প্রশ্ন সঠিকভাবে পার্স করা যায়নি। আবার চেষ্টা করুন।"
                else "No valid quiz questions could be parsed. Please try again."
            )
        }
        return parsed
    }

    /**
     * Generates a streaming chapter/topic summary using split-timeout failover.
     */
    suspend fun summarizeTopicStream(
        topic: String,
        schoolContext: SchoolAiContext,
        onStreamDelta: (accumulatedText: String) -> Unit
    ): String {
        val isBn = isCurrentLocaleBengali()
        val classHint = if (schoolContext.assignedClasses.isNotEmpty()) {
            schoolContext.assignedClasses.joinToString(", ")
        } else {
            if (isBn) "মাধ্যমিক স্তর" else "Secondary School"
        }

        val prompt = if (isBn) {
            "পাঠ বা অধ্যায়: '$topic' ($classHint)। শিক্ষার্থীদের দ্রুত প্রস্তুতির জন্য স্পষ্ট ও গোছানো বাংলায় মূল ধারণা, গুরুত্বপূর্ণ পয়েন্ট, সূত্র বা তথ্য এবং পরীক্ষার টিপসসহ একটি সারসংক্ষেপ তৈরি করো।"
        } else {
            "Lesson or Topic: '$topic' ($classHint). Write a well-structured study summary with core concepts, key bullet points, important facts/formulas, and exam preparation tips in clear English."
        }

        val fullSummary = runWithFallback(primarySummaryModel, fallbackSummaryModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamDelta(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }

        if (fullSummary.isBlank()) {
            throw IllegalStateException(
                if (isBn) "সারসংক্ষেপ পাওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                else "Model returned an empty summary. Please try again."
            )
        }
        return fullSummary
    }
}
