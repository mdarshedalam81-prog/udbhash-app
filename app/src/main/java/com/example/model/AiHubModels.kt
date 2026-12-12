package com.example.model

import java.io.Serializable
import java.util.UUID

data class AiQuizQuestion(
    val questionBn: String = "",
    val optionsBn: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0,
    val explanationBn: String = ""
) : Serializable

data class AiQuizSession(
    val topic: String = "",
    val questions: List<AiQuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isCompleted: Boolean = false
) : Serializable

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = "",
    val isStreaming: Boolean = false,
    val isError: Boolean = false
) : Serializable

data class SchoolAiContext(
    val role: UserRole = UserRole.STUDENT,
    val fullName: String = "",
    val schoolCode: String = "",
    val assignedClasses: List<String> = emptyList(),
    val assignedSubjects: List<String> = emptyList(),
    val todayClassesSummary: List<String> = emptyList(),
    val recentNoticesTitles: List<String> = emptyList(),
    val upcomingExamsTitles: List<String> = emptyList()
) : Serializable {
    fun toPromptContext(isBn: Boolean): String {
        val roleTitle = if (isBn) role.titleBn else role.titleEn
        val namePart = fullName.ifBlank { if (isBn) "ব্যবহারকারী" else "User" }
        val classesPart = if (assignedClasses.isNotEmpty()) assignedClasses.joinToString(", ") else if (isBn) "নির্ধারিত নয়" else "Not specified"
        val subjectsPart = if (assignedSubjects.isNotEmpty()) assignedSubjects.joinToString(", ") else if (isBn) "সাধারণ বিষয়" else "General subjects"
        val routinePart = if (todayClassesSummary.isNotEmpty()) todayClassesSummary.take(4).joinToString(" | ") else if (isBn) "তালিকাভুক্ত নেই" else "None listed"
        val noticesPart = if (recentNoticesTitles.isNotEmpty()) recentNoticesTitles.take(3).joinToString(" | ") else if (isBn) "সাম্প্রতিক নোটিশ নেই" else "No recent notices"
        val examsPart = if (upcomingExamsTitles.isNotEmpty()) upcomingExamsTitles.take(3).joinToString(" | ") else if (isBn) "নির্ধারিত পরীক্ষা নেই" else "None scheduled"

        return if (isBn) {
            """
            |বিদ্যালয়: উজানগ্রাম মাধ্যমিক বিদ্যালয় (উদ্ভাস স্মার্ট স্কুল সিস্টেম)
            |ব্যবহারকারীর নাম: $namePart
            |বর্তমান ভূমিকা: $roleTitle (${role.name})
            |প্রতিষ্ঠান কোড: ${schoolCode.ifBlank { "UDBHASH" }}
            |শ্রেণি: $classesPart
            |বিষয়সমূহ: $subjectsPart
            |আজকের ক্লাস/কার্যক্রম: $routinePart
            |সাম্প্রতিক নোটিশ: $noticesPart
            |আসন্ন পরীক্ষা: $examsPart
            """.trimMargin()
        } else {
            """
            |School: Ujangram Secondary School (UDBHASH Smart School System)
            |User Name: $namePart
            |Active Role: $roleTitle (${role.name})
            |School Code: ${schoolCode.ifBlank { "UDBHASH" }}
            |Classes: $classesPart
            |Subjects: $subjectsPart
            |Today's Classes/Schedule: $routinePart
            |Recent Notices: $noticesPart
            |Upcoming Exams: $examsPart
            """.trimMargin()
        }
    }
}

data class AiQuickPrompt(
    val labelBn: String,
    val labelEn: String,
    val promptBn: String,
    val promptEn: String
)

object AiQuickPromptRegistry {
    fun promptsForRole(role: UserRole): List<AiQuickPrompt> = when (role) {
        UserRole.STUDENT -> listOf(
            AiQuickPrompt(
                labelBn = "জটিল পড়া সহজভাবে বোঝাও",
                labelEn = "Explain a tough topic",
                promptBn = "মাধ্যমিক স্তরের পদার্থবিজ্ঞানের নিউটনের গতিসূত্র ৩টি বাস্তব উদাহরণসহ সহজ বাংলায় বুঝিয়ে দাও।",
                promptEn = "Explain Newton's laws of motion simply with 3 real-world examples for a secondary school student."
            ),
            AiQuickPrompt(
                labelBn = "পরীক্ষার প্রস্তুতি রুটিন",
                labelEn = "Exam study plan",
                promptBn = "আসন্ন পরীক্ষার আগে গণিত, বিজ্ঞান ও ইংরেজি রিভিশন দেওয়ার জন্য একটি ৭ দিনের স্মার্ট পড়ার রুটিন তৈরি করে দাও।",
                promptEn = "Create a smart 7-day revision plan covering Math, Science, and English before school exams."
            ),
            AiQuickPrompt(
                labelBn = "রচনা ও অনুচ্ছেদ সহায়তা",
                labelEn = "Essay & paragraph help",
                promptBn = "‘ডিজিটাল শিক্ষা ও স্মার্ট বাংলাদেশ’ বিষয়ে একটি সুন্দর ও মানসম্মত বাংলা অনুচ্ছেদের কাঠামো ও মূল পয়েন্ট দাও।",
                promptEn = "Provide a structured outline and key points for an essay on 'Digital Education and Smart Learning'."
            )
        )
        UserRole.TEACHER -> listOf(
            AiQuickPrompt(
                labelBn = "ক্লাস লেসন প্ল্যান",
                labelEn = "Draft a lesson plan",
                promptBn = "৪৫ মিনিটের একটি মাধ্যমিক শ্রেণির বিজ্ঞান বা গণিত ক্লাসের জন্য আকর্ষণীয় লেসন প্ল্যান তৈরি করে দাও (উদ্দেশ্য, পাঠদান ও মূল্যায়নসহ)।",
                promptEn = "Create an engaging 45-minute secondary school lesson plan with objectives, activities, and quick assessment."
            ),
            AiQuickPrompt(
                labelBn = "সৃজনশীল ও MCQ প্রশ্ন",
                labelEn = "Create practice questions",
                promptBn = "অষ্টম-নবম শ্রেণির উপযোগী ৫টি অনুধাবনমূলক ও সৃজনশীল প্রশ্ন তৈরির কাঠামো এবং নম্বর বণ্টন পরামর্শ দাও।",
                promptEn = "Suggest 5 conceptual and creative assessment questions with a clear marking rubric for grades 8-9."
            ),
            AiQuickPrompt(
                labelBn = "অভিভাবক ফিডব্যাক বার্তা",
                labelEn = "Guardian feedback note",
                promptBn = "একজন শিক্ষার্থীর নিয়মিত উপস্থিতি ও বাড়ির কাজের অগ্রগতি সম্পর্কে অভিভাবকের জন্য বিনয়ী ও উৎসাহমূলক বার্তা লিখে দাও।",
                promptEn = "Draft a polite and encouraging progress update message to a guardian regarding attendance and homework."
            )
        )
        UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> listOf(
            AiQuickPrompt(
                labelBn = "অফিসিয়াল নোটিশ খসড়া",
                labelEn = "Draft school notice",
                promptBn = "উজানগ্রাম মাধ্যমিক বিদ্যালয়ের পক্ষ থেকে আসন্ন অর্ধ-বার্ষিক পরীক্ষা ও অভিভাবক সমাবেশ সংক্রান্ত একটি আনুষ্ঠানিক বাংলা নোটিশ লিখে দাও।",
                promptEn = "Draft a formal school notice from Ujangram Secondary School announcing upcoming term exams and a parent-teacher meeting."
            ),
            AiQuickPrompt(
                labelBn = "শিক্ষক সভার এজেন্ডা",
                labelEn = "Staff meeting agenda",
                promptBn = "বিদ্যালয়ের মাসিক শিক্ষক-কর্মচারী সমন্বয় সভার জন্য ৭ দফা কার্যকর এজেন্ডা তৈরি করে দাও।",
                promptEn = "Create a structured 7-point agenda for a monthly school faculty and staff coordination meeting."
            ),
            AiQuickPrompt(
                labelBn = "উপস্থিতি ও ফলাফল উন্নয়ন",
                labelEn = "Improve attendance & results",
                promptBn = "মাধ্যমিক বিদ্যালয়ে শিক্ষার্থীদের উপস্থিতি বাড়ানো এবং দুর্বল শিক্ষার্থীদের মান উন্নয়নে ৫টি বাস্তবসম্মত প্রশাসনিক কৌশল দাও।",
                promptEn = "Suggest 5 practical school administration strategies to boost student attendance and support struggling learners."
            )
        )
        UserRole.GUARDIAN -> listOf(
            AiQuickPrompt(
                labelBn = "সন্তানের পড়ায় সাহায্য",
                labelEn = "Help child study at home",
                promptBn = "বাসায় সন্তানের পড়াশোনায় মনোযোগ বাড়াতে এবং অতিরিক্ত মোবাইল আসক্তি কমাতে অভিভাবক হিসেবে কী কী কার্যকর পদক্ষেপ নেওয়া যায়?",
                promptEn = "What practical steps can a guardian take at home to improve a child's study focus and reduce screen distraction?"
            ),
            AiQuickPrompt(
                labelBn = "পরীক্ষার সময় মানসিক সহায়তা",
                labelEn = "Support during exams",
                promptBn = "পরীক্ষার আগে সন্তানের উদ্বেগ কমানো, সঠিক ঘুম এবং স্বাস্থ্যকর পড়ার পরিবেশ নিশ্চিত করতে অভিভাবকের করণীয় কী?",
                promptEn = "How can parents help reduce exam anxiety and ensure healthy study habits and sleep before exams?"
            ),
            AiQuickPrompt(
                labelBn = "শিক্ষকের কাছে চিঠি/বার্তা",
                labelEn = "Message a teacher",
                promptBn = "সন্তানের অসুস্থতার কারণে ২ দিনের ছুটির আবেদন ও পড়ার বিষয়ে শ্রেণিশিক্ষকের কাছে পাঠানোর জন্য একটি সুন্দর বার্তা লিখে দাও।",
                promptEn = "Write a polite message to a class teacher requesting 2 days of sick leave and asking about missed classwork."
            )
        )
        UserRole.STAFF -> listOf(
            AiQuickPrompt(
                labelBn = "ছুটির আবেদনপত্র",
                labelEn = "Leave application draft",
                promptBn = "উজানগ্রাম মাধ্যমিক বিদ্যালয়ের প্রধান শিক্ষকের বরাবর জরুরি পারিবারিক প্রয়োজনে ২ দিনের নৈমিত্তিক ছুটির আবেদনপত্র লিখে দাও।",
                promptEn = "Draft a formal 2-day casual leave application addressed to the Headmaster of Ujangram Secondary School."
            ),
            AiQuickPrompt(
                labelBn = "দাপ্তরিক রেজিস্টার চেকলিস্ট",
                labelEn = "Office register checklist",
                promptBn = "বিদ্যালয় অফিস ও ল্যাবরেটরি রক্ষণাবেক্ষণের জন্য দৈনিক ও সাপ্তাহিক কাজের একটি সুশৃঙ্খল চেকলিস্ট তৈরি করে দাও।",
                promptEn = "Create a clean daily and weekly maintenance checklist for school office and facility operations."
            ),
            AiQuickPrompt(
                labelBn = "অফিসিয়াল চিঠি খসড়া",
                labelEn = "Official letter template",
                promptBn = "বিদ্যালয়ের প্রয়োজনীয় শিক্ষা উপকরণ বা মেরামত কাজের অনুমোদন চেয়ে প্রশাসনিক নোটের একটি আনুষ্ঠানিক খসড়া দাও।",
                promptEn = "Draft a formal internal office memo requesting approval for school supplies or maintenance work."
            )
        )
    }
}

sealed interface AiChatGenerationState {
    data object Idle : AiChatGenerationState
    data object Loading : AiChatGenerationState
    data object Streaming : AiChatGenerationState
    data class Error(val message: String) : AiChatGenerationState
}

sealed interface AiQuizUiState {
    data object Setup : AiQuizUiState
    data object Loading : AiQuizUiState
    data class Active(val session: AiQuizSession) : AiQuizUiState
    data class Error(val message: String, val topic: String) : AiQuizUiState
}

sealed interface AiSummaryUiState {
    data object Idle : AiSummaryUiState
    data object Loading : AiSummaryUiState
    data class Streaming(val text: String) : AiSummaryUiState
    data class Success(val text: String) : AiSummaryUiState
    data class Error(val message: String, val topic: String) : AiSummaryUiState
}
