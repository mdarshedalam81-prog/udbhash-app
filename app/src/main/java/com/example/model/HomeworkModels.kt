package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.trStatic
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class HomeworkAssignmentStatus(
    val titleBn: String,
    val titleEn: String
) {
    DRAFT("খসড়া", "Draft"),
    PUBLISHED("প্রকাশিত", "Published"),
    CLOSED("সময় সমাপ্ত", "Closed"),
    CANCELLED("বাতিল", "Cancelled");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String = if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): HomeworkAssignmentStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: DRAFT
    }
}

enum class HomeworkSubmissionStatus(
    val titleBn: String,
    val titleEn: String
) {
    DRAFT("খসড়া সংরক্ষিত", "Draft"),
    SUBMITTED("জমা হয়েছে", "Submitted"),
    REVIEWED("পর্যালোচিত", "Reviewed"),
    NEEDS_IMPROVEMENT("সংশোধন প্রয়োজন", "Needs Improvement"),
    COMPLETED("মূল্যায়ন সম্পন্ন", "Completed");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String = if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): HomeworkSubmissionStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: DRAFT
    }
}

enum class LearningMaterialType(
    val titleBn: String,
    val titleEn: String
) {
    PDF("পিডিএফ", "PDF"),
    DOCUMENT("ডকুমেন্ট", "Document"),
    IMAGE("ছবি / নোট", "Image"),
    VIDEO("ভিডিও লেকচার", "Video");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String = if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): LearningMaterialType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PDF
    }
}

enum class HomeworkNotificationType(
    val titleBn: String,
    val titleEn: String
) {
    NEW_HOMEWORK("নতুন বাড়ির কাজ", "New Homework"),
    DEADLINE_REMINDER("সময়সীমা স্মারক", "Deadline Reminder"),
    NEW_SUBMISSION("শিক্ষার্থীর জমাদান", "Student Submission"),
    GUARDIAN_PENDING_ALERT("অভিভাবক বকেয়া সতর্কতা", "Guardian Pending Alert"),
    SUBMISSION_EVALUATED("মূল্যায়ন ও নম্বর প্রকাশ", "Evaluation Published");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String = if (isBn) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): HomeworkNotificationType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NEW_HOMEWORK
    }
}

enum class HomeworkDueState(
    val titleBn: String,
    val titleEn: String
) {
    UPCOMING("চলমান", "Upcoming"),
    DUE_SOON("শীঘ্রই শেষ", "Due Soon"),
    OVERDUE("মেয়াদোত্তীর্ণ", "Overdue");

    fun localizedTitle(isBn: Boolean = isCurrentLocaleBengali()): String = if (isBn) titleBn else titleEn
}

object HomeworkIdFactory {
    private fun asciiSlug(raw: String, maxLen: Int = 18): String {
        val clean = raw.trim()
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        return clean.take(maxLen).ifBlank { "hw" }
    }

    private fun shortHash(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(14)
    }

    fun assignmentId(
        schoolCode: String,
        academicYear: String,
        className: String,
        sectionName: String,
        subjectCode: String,
        title: String,
        dueDate: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${className.trim()}|${sectionName.trim()}|${subjectCode.trim().uppercase()}|${title.trim()}|${dueDate.trim()}"
        return "hw_${asciiSlug(subjectCode, 10)}_${shortHash(key)}".take(120)
    }

    fun submissionId(homeworkId: String, studentId: String): String {
        val key = "${homeworkId.trim()}|${studentId.trim().uppercase()}"
        return "hwsub_${asciiSlug(studentId, 16)}_${shortHash(key)}".take(120)
    }

    fun materialId(
        schoolCode: String,
        academicYear: String,
        className: String,
        subjectCode: String,
        chapterName: String,
        title: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${className.trim()}|${subjectCode.trim().uppercase()}|${chapterName.trim()}|${title.trim()}"
        return "dlm_${asciiSlug(subjectCode, 10)}_${shortHash(key)}".take(120)
    }

    fun notificationId(
        type: HomeworkNotificationType,
        homeworkId: String,
        recipientKey: String,
        attemptNumber: Int = 0
    ): String {
        val key = "${type.name}|${homeworkId.trim()}|${recipientKey.trim()}|$attemptNumber"
        return "hwntf_${asciiSlug(type.name, 10)}_${shortHash(key)}".take(120)
    }
}

object HomeworkAttachmentValidator {
    const val MAX_HOMEWORK_FILE_BYTES: Long = 10L * 1024L * 1024L // 10 MB
    const val MAX_LEARNING_MATERIAL_BYTES: Long = 50L * 1024L * 1024L // 50 MB

    private val teacherHomeworkMimeTypes = setOf(
        "application/pdf",
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "text/plain"
    )

    private val studentSubmissionMimeTypes = setOf(
        "application/pdf",
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp"
    )

    private val learningMaterialMimeTypes = teacherHomeworkMimeTypes + setOf(
        "video/mp4",
        "video/webm",
        "video/quicktime"
    )

    private val teacherHomeworkExtensions = setOf("pdf", "jpg", "jpeg", "png", "webp", "doc", "docx", "txt")
    private val studentSubmissionExtensions = setOf("pdf", "jpg", "jpeg", "png", "webp")
    private val learningMaterialExtensions = teacherHomeworkExtensions + setOf("mp4", "webm", "mov")

    fun normalizeMimeType(rawMime: String?, fileName: String): String {
        val mime = rawMime?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (mime == "image/jpg") return "image/jpeg"
        if (mime.isNotBlank() && mime != "application/octet-stream") return mime
        return when (fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "txt" -> "text/plain"
            "mp4" -> "video/mp4"
            "webm" -> "video/webm"
            "mov" -> "video/quicktime"
            else -> mime
        }
    }

    fun validateTeacherHomeworkFile(
        fileName: String,
        rawMime: String?,
        sizeBytes: Long
    ): String? {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val mime = normalizeMimeType(rawMime, fileName)
        if (ext !in teacherHomeworkExtensions && mime !in teacherHomeworkMimeTypes) {
            return trStatic(
                "শুধুমাত্র PDF, ছবি অথবা ডকুমেন্ট ফাইল অনুমোদিত।",
                "Only PDF, image (JPG/PNG/WEBP), or document (DOC/DOCX/TXT) files are allowed."
            )
        }
        if (mime.isNotBlank() && mime !in teacherHomeworkMimeTypes) {
            return trStatic(
                "অসমর্থিত ফাইল ফরম্যাট ($mime)। PDF, ছবি অথবা ডকুমেন্ট নির্বাচন করুন।",
                "Unsupported file format ($mime). Please choose a PDF, image, or DOC/TXT file."
            )
        }
        if (sizeBytes <= 0L) {
            return trStatic("ফাইলটি খালি বা পাঠযোগ্য নয়।", "The selected file is empty or unreadable.")
        }
        if (sizeBytes > MAX_HOMEWORK_FILE_BYTES) {
            return trStatic(
                "হোমওয়ার্ক ফাইলের সর্বোচ্চ আকার ১০ MB হতে পারবে।",
                "Homework attachments must be 10 MB or smaller."
            )
        }
        return null
    }

    fun validateStudentSubmissionFile(
        fileName: String,
        rawMime: String?,
        sizeBytes: Long
    ): String? {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val mime = normalizeMimeType(rawMime, fileName)
        if (ext !in studentSubmissionExtensions && mime !in studentSubmissionMimeTypes) {
            return trStatic(
                "শিক্ষার্থীরা কেবল PDF অথবা ছবি জমা দিতে পারবেন।",
                "Students can only submit PDF or image (JPG/PNG/WEBP) files."
            )
        }
        if (mime.isNotBlank() && mime !in studentSubmissionMimeTypes) {
            return trStatic(
                "জমাদানের জন্য কেবল PDF বা ছবি ফরম্যাট অনুমোদিত।",
                "Only PDF or image formats are allowed for submission."
            )
        }
        if (sizeBytes <= 0L) {
            return trStatic("নির্বাচিত ফাইলটি খালি।", "The selected file is empty.")
        }
        if (sizeBytes > MAX_HOMEWORK_FILE_BYTES) {
            return trStatic(
                "প্রতিটি ফাইলের সর্বোচ্চ আকার ১০ MB হতে পারবে।",
                "Each file must be 10 MB or smaller."
            )
        }
        return null
    }

    fun validateLearningMaterialFile(
        fileName: String,
        rawMime: String?,
        sizeBytes: Long
    ): String? {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val mime = normalizeMimeType(rawMime, fileName)
        if (ext !in learningMaterialExtensions && mime !in learningMaterialMimeTypes) {
            return trStatic(
                "PDF, ডকুমেন্ট, ছবি অথবা ভিডিও ফাইল অনুমোদিত।",
                "Only PDF, document (DOC/DOCX/TXT), image, or video (MP4/WEBM/MOV) files are allowed."
            )
        }
        if (mime.isNotBlank() && mime !in learningMaterialMimeTypes) {
            return trStatic(
                "অসমর্থিত পাঠ উপকরণ ফরম্যাট ($mime)।",
                "Unsupported learning material format ($mime)."
            )
        }
        if (sizeBytes <= 0L) {
            return trStatic("নির্বাচিত ফাইলটি খালি।", "The selected file is empty.")
        }
        if (sizeBytes > MAX_LEARNING_MATERIAL_BYTES) {
            return trStatic(
                "পাঠ উপকরণের সর্বোচ্চ আকার ৫০ MB হতে পারবে।",
                "Learning material files must be 50 MB or smaller."
            )
        }
        return null
    }

    fun validateHttpsResourceUrl(url: String): String? {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.startsWith("https://")) {
            return trStatic(
                "নিরাপত্তার জন্য রিসোর্স লিংক অবশ্যই https:// দিয়ে শুরু হতে হবে।",
                "For security, the resource URL must start with https://"
            )
        }
        if (trimmed.any { it.isWhitespace() } || trimmed.length < 12) {
            return trStatic(
                "সঠিক https:// লিংক প্রদান করুন।",
                "Please enter a valid https:// URL."
            )
        }
        return null
    }

    fun parseLocalDateSafe(rawDate: String): LocalDate? {
        val clean = rawDate.trim()
        if (clean.isEmpty()) return null
        val formatters = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd")
        )
        for (fmt in formatters) {
            try {
                return LocalDate.parse(clean, fmt)
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun computeHomeworkDueState(
        dueDate: String,
        referenceDate: LocalDate = LocalDate.now()
    ): HomeworkDueState {
        val parsedDue = parseLocalDateSafe(dueDate) ?: return HomeworkDueState.UPCOMING
        val diff = ChronoUnit.DAYS.between(referenceDate, parsedDue)
        return when {
            diff < 0L -> HomeworkDueState.OVERDUE
            diff <= 2L -> HomeworkDueState.DUE_SOON
            else -> HomeworkDueState.UPCOMING
        }
    }

    fun formatByteSize(bytes: Long): String = when {
        bytes <= 0L -> "0 KB"
        bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

@Keep
@IgnoreExtraProperties
data class HomeworkAttachment(
    val fileName: String = "",
    val mimeType: String = "",
    val sizeBytes: Long = 0L,
    val storagePath: String = "",
    val uploadedByUid: String = "",
    @get:Exclude val localUriString: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "fileName" to fileName.trim(),
        "mimeType" to mimeType.trim(),
        "sizeBytes" to sizeBytes.coerceAtLeast(0L),
        "storagePath" to storagePath.trim(),
        "uploadedByUid" to uploadedByUid.trim()
    )
}

@Keep
@IgnoreExtraProperties
data class SubmissionHistoryEntry(
    val attemptNumber: Int = 1,
    val eventType: String = "SUBMITTED",
    val note: String = "",
    val timestampText: String = "",
    val actorName: String = "",
    val marksSnapshot: Double? = null
) {
    fun toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "attemptNumber" to attemptNumber,
            "eventType" to eventType.trim(),
            "note" to note.trim(),
            "timestampText" to timestampText.trim(),
            "actorName" to actorName.trim()
        )
        if (marksSnapshot != null) {
            map["marksSnapshot"] = marksSnapshot
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class HomeworkAssignmentRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val subjectCode: String = "",
    val subjectNameBn: String = "",
    val subjectNameEn: String = "",
    val chapterName: String = "",
    val topicName: String = "",
    val title: String = "",
    val instructions: String = "",
    val learningObjectives: String = "",
    val evaluationCriteria: String = "",
    val assignedDate: String = "",
    val dueDate: String = "",
    val dueTime: String = "11:59 PM",
    val maxMarks: Double = 10.0,
    val allowResubmission: Boolean = true,
    val notifyGuardians: Boolean = true,
    @get:PropertyName("isVisibleToStudents") @PropertyName("isVisibleToStudents")
    val isVisibleToStudents: Boolean = false,
    val status: String = HomeworkAssignmentStatus.DRAFT.name,
    val cancelReason: String = "",
    val attachments: List<HomeworkAttachment> = emptyList(),
    val teacherId: String = "",
    val teacherUid: String = "",
    val teacherName: String = "",
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedStatus: HomeworkAssignmentStatus
        get() = HomeworkAssignmentStatus.fromRaw(status)

    fun localizedSubjectName(isBn: Boolean = isCurrentLocaleBengali()): String =
        if (isBn) subjectNameBn.ifBlank { subjectNameEn } else subjectNameEn.ifBlank { subjectNameBn }

    fun dueState(referenceDate: LocalDate = LocalDate.now()): HomeworkDueState =
        HomeworkAttachmentValidator.computeHomeworkDueState(dueDate, referenceDate)

    fun toWriteMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val resolved = HomeworkAssignmentStatus.fromRaw(status)
        val visible = resolved == HomeworkAssignmentStatus.PUBLISHED || resolved == HomeworkAssignmentStatus.CLOSED
        val effectiveTeacherUid = teacherUid.ifBlank { if (isCreate) actorUid else createdBy.ifBlank { actorUid } }
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "subjectCode" to subjectCode.trim().uppercase(Locale.ROOT),
            "subjectNameBn" to subjectNameBn.trim(),
            "subjectNameEn" to subjectNameEn.trim(),
            "chapterName" to chapterName.trim(),
            "topicName" to topicName.trim(),
            "title" to title.trim(),
            "instructions" to instructions.trim(),
            "learningObjectives" to learningObjectives.trim(),
            "evaluationCriteria" to evaluationCriteria.trim(),
            "assignedDate" to assignedDate.trim(),
            "dueDate" to dueDate.trim(),
            "dueTime" to dueTime.trim(),
            "maxMarks" to maxMarks,
            "allowResubmission" to allowResubmission,
            "notifyGuardians" to notifyGuardians,
            "isVisibleToStudents" to visible,
            "status" to resolved.name,
            "cancelReason" to cancelReason.trim(),
            "attachments" to attachments.map { it.toMap() },
            "teacherId" to teacherId.trim(),
            "teacherUid" to effectiveTeacherUid,
            "teacherName" to teacherName.trim(),
            "modifiedBy" to actorUid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class HomeworkSubmissionRecord(
    @DocumentId val id: String = "",
    val homeworkId: String = "",
    val schoolCode: String = "",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val subjectCode: String = "",
    val subjectNameBn: String = "",
    val homeworkTitle: String = "",
    val teacherId: String = "",
    val teacherUid: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val rollNumber: Int = 1,
    val guardianName: String = "",
    val guardianMobile: String = "",
    val answerText: String = "",
    val attachments: List<HomeworkAttachment> = emptyList(),
    val submissionStatus: String = HomeworkSubmissionStatus.DRAFT.name,
    val attemptNumber: Int = 0,
    val submittedAtText: String = "",
    val allowStudentResubmit: Boolean = true,
    val resubmissionRequested: Boolean = false,
    val marksObtained: Double? = null,
    val maxMarks: Double = 10.0,
    val teacherFeedback: String = "",
    val evaluatedByUid: String = "",
    val evaluatedByName: String = "",
    val evaluatedAtText: String = "",
    val submissionHistory: List<SubmissionHistoryEntry> = emptyList(),
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @get:Exclude val isPendingLocalSync: Boolean = false
) {
    val resolvedStatus: HomeworkSubmissionStatus
        get() = HomeworkSubmissionStatus.fromRaw(submissionStatus)

    fun canStudentEditOrResubmit(assignmentAllowResubmission: Boolean): Boolean {
        return when (resolvedStatus) {
            HomeworkSubmissionStatus.DRAFT, HomeworkSubmissionStatus.NEEDS_IMPROVEMENT -> true
            HomeworkSubmissionStatus.SUBMITTED, HomeworkSubmissionStatus.REVIEWED ->
                resubmissionRequested || (allowStudentResubmit && assignmentAllowResubmission)
            HomeworkSubmissionStatus.COMPLETED ->
                resubmissionRequested || (allowStudentResubmit && assignmentAllowResubmission)
        }
    }

    fun toStudentWriteMap(
        actorUid: String,
        isCreate: Boolean,
        preserveExistingEvaluation: Boolean = false
    ): Map<String, Any> {
        val statusToWrite = if (resolvedStatus == HomeworkSubmissionStatus.SUBMITTED) {
            HomeworkSubmissionStatus.SUBMITTED.name
        } else {
            HomeworkSubmissionStatus.DRAFT.name
        }
        val map = mutableMapOf<String, Any>(
            "homeworkId" to homeworkId.trim(),
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "subjectCode" to subjectCode.trim().uppercase(Locale.ROOT),
            "subjectNameBn" to subjectNameBn.trim(),
            "homeworkTitle" to homeworkTitle.trim(),
            "teacherId" to teacherId.trim(),
            "teacherUid" to teacherUid.trim(),
            "studentId" to studentId.trim(),
            "studentUid" to studentUid.ifBlank { actorUid },
            "studentName" to studentName.trim(),
            "rollNumber" to rollNumber,
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "answerText" to answerText.trim(),
            "attachments" to attachments.map { it.toMap() },
            "submissionStatus" to statusToWrite,
            "attemptNumber" to attemptNumber,
            "submittedAtText" to submittedAtText.trim(),
            "allowStudentResubmit" to allowStudentResubmit,
            "resubmissionRequested" to resubmissionRequested,
            "maxMarks" to maxMarks,
            "teacherFeedback" to if (preserveExistingEvaluation) teacherFeedback else "",
            "evaluatedByUid" to if (preserveExistingEvaluation) evaluatedByUid else "",
            "evaluatedByName" to if (preserveExistingEvaluation) evaluatedByName else "",
            "evaluatedAtText" to if (preserveExistingEvaluation) evaluatedAtText else "",
            "submissionHistory" to submissionHistory.map { it.toMap() },
            "modifiedBy" to actorUid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (preserveExistingEvaluation && marksObtained != null) {
            map["marksObtained"] = marksObtained
        }
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }

    fun toTeacherEvaluationMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "homeworkId" to homeworkId.trim(),
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "subjectCode" to subjectCode.trim().uppercase(Locale.ROOT),
            "subjectNameBn" to subjectNameBn.trim(),
            "homeworkTitle" to homeworkTitle.trim(),
            "teacherId" to teacherId.trim(),
            "teacherUid" to teacherUid.trim(),
            "studentId" to studentId.trim(),
            "studentUid" to studentUid.trim(),
            "studentName" to studentName.trim(),
            "rollNumber" to rollNumber,
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "answerText" to answerText.trim(),
            "attachments" to attachments.map { it.toMap() },
            "submissionStatus" to resolvedStatus.name,
            "attemptNumber" to attemptNumber,
            "submittedAtText" to submittedAtText.trim(),
            "allowStudentResubmit" to allowStudentResubmit,
            "resubmissionRequested" to resubmissionRequested,
            "maxMarks" to maxMarks,
            "teacherFeedback" to teacherFeedback.trim(),
            "evaluatedByUid" to actorUid,
            "evaluatedByName" to evaluatedByName.trim(),
            "evaluatedAtText" to evaluatedAtText.trim(),
            "submissionHistory" to submissionHistory.map { it.toMap() },
            "modifiedBy" to actorUid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (marksObtained != null) {
            map["marksObtained"] = marksObtained
        }
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class DigitalLearningMaterialRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val subjectCode: String = "",
    val subjectNameBn: String = "",
    val subjectNameEn: String = "",
    val chapterName: String = "",
    val topicName: String = "",
    val title: String = "",
    val description: String = "",
    val materialType: String = LearningMaterialType.PDF.name,
    val externalResourceUrl: String = "",
    val attachments: List<HomeworkAttachment> = emptyList(),
    @get:PropertyName("isPublished") @PropertyName("isPublished")
    val isPublished: Boolean = true,
    val teacherId: String = "",
    val teacherUid: String = "",
    val teacherName: String = "",
    val downloadCount: Int = 0,
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedType: LearningMaterialType
        get() = LearningMaterialType.fromRaw(materialType)

    fun localizedSubjectName(isBn: Boolean = isCurrentLocaleBengali()): String =
        if (isBn) subjectNameBn.ifBlank { subjectNameEn } else subjectNameEn.ifBlank { subjectNameBn }

    fun toWriteMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val effectiveTeacherUid = teacherUid.ifBlank { if (isCreate) actorUid else createdBy.ifBlank { actorUid } }
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "subjectCode" to subjectCode.trim().uppercase(Locale.ROOT),
            "subjectNameBn" to subjectNameBn.trim(),
            "subjectNameEn" to subjectNameEn.trim(),
            "chapterName" to chapterName.trim(),
            "topicName" to topicName.trim(),
            "title" to title.trim(),
            "description" to description.trim(),
            "materialType" to resolvedType.name,
            "externalResourceUrl" to externalResourceUrl.trim(),
            "attachments" to attachments.map { it.toMap() },
            "isPublished" to isPublished,
            "teacherId" to teacherId.trim(),
            "teacherUid" to effectiveTeacherUid,
            "teacherName" to teacherName.trim(),
            "downloadCount" to downloadCount.coerceAtLeast(0),
            "modifiedBy" to actorUid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class HomeworkNotificationRecord(
    @DocumentId val id: String = "",
    val dedupeKey: String = "",
    val homeworkId: String = "",
    val homeworkTitle: String = "",
    val notificationType: String = HomeworkNotificationType.NEW_HOMEWORK.name,
    val title: String = "",
    val message: String = "",
    val targetRoles: List<String> = emptyList(),
    val targetStudentId: String = "",
    val targetTeacherUid: String = "",
    val guardianMobile: String = "",
    val className: String = "",
    val subjectCode: String = "",
    val dueDate: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedType: HomeworkNotificationType
        get() = HomeworkNotificationType.fromRaw(notificationType)

    fun toCreateMap(actorUid: String): Map<String, Any> = mapOf(
        "dedupeKey" to dedupeKey.ifBlank { id },
        "homeworkId" to homeworkId.trim(),
        "homeworkTitle" to homeworkTitle.trim(),
        "notificationType" to resolvedType.name,
        "title" to title.trim(),
        "message" to message.trim(),
        "targetRoles" to targetRoles,
        "targetStudentId" to targetStudentId.trim(),
        "targetTeacherUid" to targetTeacherUid.trim(),
        "guardianMobile" to guardianMobile.trim(),
        "className" to className.trim(),
        "subjectCode" to subjectCode.trim(),
        "dueDate" to dueDate.trim(),
        "createdBy" to actorUid,
        "createdAt" to FieldValue.serverTimestamp()
    )
}
