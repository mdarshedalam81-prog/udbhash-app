package com.example.model

import androidx.annotation.Keep
import com.example.ui.theme.isCurrentLocaleBengali
import com.example.ui.theme.toLatinDigitsIfNeeded
import com.example.ui.theme.trStatic
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.security.MessageDigest
import kotlin.math.roundToInt

enum class ExamType(
    val titleBn: String,
    val titleEn: String
) {
    CLASS_TEST("শ্রেণি পরীক্ষা", "Class Test"),
    HALF_YEARLY("অর্ধবার্ষিক পরীক্ষা", "Half-Yearly"),
    ANNUAL("বার্ষিক পরীক্ষা", "Annual"),
    SELECTION("নির্বাচনি পরীক্ষা", "Selection"),
    CUSTOM("প্রতিষ্ঠান নির্ধারিত", "Custom Exam");

    fun localizedTitle(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): ExamType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: CUSTOM
    }
}

enum class ExamLifecycleStatus(
    val titleBn: String,
    val titleEn: String
) {
    DRAFT("খসড়া", "Draft"),
    ROUTINE_PUBLISHED("রুটিন প্রকাশিত", "Routine Published"),
    MARKS_ENTRY("নম্বর এন্ট্রি", "Marks Entry"),
    UNDER_REVIEW("পর্যালোচনাধীন", "Under Review"),
    APPROVED("অনুমোদিত", "Approved"),
    PUBLISHED("ফলাফল প্রকাশিত", "Published"),
    CANCELLED("বাতিল", "Cancelled");

    fun localizedTitle(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): ExamLifecycleStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: DRAFT
    }
}

enum class MarksSubmissionStatus(
    val titleBn: String,
    val titleEn: String
) {
    DRAFT("খসড়া সংরক্ষিত", "Draft Saved"),
    SUBMITTED("অনুমোদনের জন্য জমা", "Submitted"),
    APPROVED("অনুমোদিত", "Approved"),
    PUBLISHED("প্রকাশিত", "Published");

    fun localizedTitle(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): MarksSubmissionStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: DRAFT
    }
}

enum class ResultApprovalStatus(
    val titleBn: String,
    val titleEn: String
) {
    PENDING_REVIEW("পর্যালোচনাধীন", "Pending Review"),
    APPROVED("অনুমোদিত", "Approved"),
    PUBLISHED("প্রকাশিত", "Published");

    fun localizedTitle(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): ResultApprovalStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PENDING_REVIEW
    }
}

enum class ExamResultOutcome(
    val titleBn: String,
    val titleEn: String
) {
    PASSED("উত্তীর্ণ", "Passed"),
    FAILED("অকৃতকার্য", "Failed");

    fun localizedTitle(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) titleBn else titleEn

    companion object {
        fun fromRaw(raw: String?): ExamResultOutcome =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: FAILED
    }
}

enum class ExamNotificationType {
    EXAM_ROUTINE,
    RESULT_PUBLISHED
}

object ExamIdFactory {
    private fun asciiSlug(raw: String, maxLen: Int = 18): String {
        val clean = raw.trim()
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        return clean.take(maxLen).ifBlank { "ex" }
    }

    private fun shortHash(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(14)
    }

    fun examId(
        schoolCode: String,
        academicYear: String,
        className: String,
        examName: String
    ): String {
        val key = "${schoolCode.trim()}|${academicYear.trim()}|${className.trim()}|${examName.trim()}"
        return "exam_${asciiSlug(academicYear, 6)}_${shortHash(key)}".take(120)
    }

    fun scheduleId(examId: String, subjectCode: String): String {
        val normalizedCode = subjectCode.trim().uppercase()
        val key = "${examId.trim()}|$normalizedCode"
        return "exsch_${asciiSlug(normalizedCode, 14)}_${shortHash(key)}".take(120)
    }

    fun studentMarkId(examId: String, studentId: String, subjectCode: String): String {
        val normalizedCode = subjectCode.trim().uppercase()
        val key = "${examId.trim()}|${studentId.trim()}|$normalizedCode"
        return "exmrk_${asciiSlug(studentId, 14)}_${asciiSlug(normalizedCode, 10)}_${shortHash(key)}".take(120)
    }

    fun studentResultId(examId: String, studentId: String): String {
        val key = "${examId.trim()}|${studentId.trim()}"
        return "exres_${asciiSlug(studentId, 16)}_${shortHash(key)}".take(120)
    }

    fun notificationId(examId: String, recipientKey: String, type: ExamNotificationType): String {
        val key = "${type.name}|${examId.trim()}|${recipientKey.trim()}"
        return "exntf_${asciiSlug(type.name, 10)}_${shortHash(key)}".take(120)
    }
}

@Keep
@IgnoreExtraProperties
data class GradeRuleBracket(
    val letterGrade: String = "",
    val minPercentage: Double = 0.0,
    val maxPercentage: Double = 100.0,
    val gradePoint: Double = 0.0,
    @get:PropertyName("isPassingGrade") @PropertyName("isPassingGrade")
    val isPassingGrade: Boolean = true,
    val remarksBn: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "letterGrade" to letterGrade.trim(),
        "minPercentage" to minPercentage,
        "maxPercentage" to maxPercentage,
        "gradePoint" to gradePoint,
        "isPassingGrade" to isPassingGrade,
        "remarksBn" to remarksBn.trim()
    )
}

@Keep
@IgnoreExtraProperties
data class GradingPolicyRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val policyName: String = "",
    val scaleMaxGpa: Double = 5.0,
    val optionalSubjectEnabled: Boolean = true,
    val optionalSubjectThresholdGp: Double = 2.0,
    val requireAllCompulsoryPass: Boolean = true,
    val requireComponentWisePass: Boolean = false,
    val gradeRules: List<GradeRuleBracket> = emptyList(),
    @get:PropertyName("isDefault") @PropertyName("isDefault")
    val isDefault: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedPolicyName(isBengali: Boolean = isCurrentLocaleBengali()): String {
        val trimmed = policyName.trim()
        return if (isBengali) {
            when (trimmed) {
                "National Grading Policy (5.00 Scale)" -> "জাতীয় গ্রেডিং নীতিমালা (৫.০০ স্কেল)"
                "Standard 4.00 GPA Scale" -> "স্ট্যান্ডার্ড ৪.০০ জিপিএ স্কেল"
                else -> trimmed
            }
        } else {
            when (trimmed) {
                "জাতীয় গ্রেডিং নীতিমালা (৫.০০ স্কেল)" -> "National Grading Policy (5.00 Scale)"
                "স্ট্যান্ডার্ড ৪.০০ জিপিএ স্কেল" -> "Standard 4.00 GPA Scale"
                else -> trimmed.toLatinDigitsIfNeeded()
            }
        }
    }

    fun toWriteMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "policyName" to policyName.trim(),
            "scaleMaxGpa" to scaleMaxGpa.coerceIn(1.0, 10.0),
            "optionalSubjectEnabled" to optionalSubjectEnabled,
            "optionalSubjectThresholdGp" to optionalSubjectThresholdGp.coerceAtLeast(0.0),
            "requireAllCompulsoryPass" to requireAllCompulsoryPass,
            "requireComponentWisePass" to requireComponentWisePass,
            "gradeRules" to gradeRules.map { it.toMap() },
            "isDefault" to isDefault,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            map["createdBy"] = actorUid
            map["createdAt"] = FieldValue.serverTimestamp()
        }
        return map
    }

    companion object {
        fun nctbFivePointTemplate(): GradingPolicyRecord = GradingPolicyRecord(
            id = "policy_nctb_5",
            policyName = trStatic("জাতীয় গ্রেডিং নীতিমালা (৫.০০ স্কেল)", "National Grading Policy (5.00 Scale)"),
            scaleMaxGpa = 5.0,
            optionalSubjectEnabled = true,
            optionalSubjectThresholdGp = 2.0,
            requireAllCompulsoryPass = true,
            requireComponentWisePass = false,
            isDefault = true,
            gradeRules = listOf(
                GradeRuleBracket("A+", 80.0, 100.0, 5.0, true, trStatic("অসাধারণ", "Outstanding")),
                GradeRuleBracket("A", 70.0, 79.99, 4.0, true, trStatic("অতি উত্তম", "Excellent")),
                GradeRuleBracket("A-", 60.0, 69.99, 3.5, true, trStatic("উত্তম", "Very Good")),
                GradeRuleBracket("B", 50.0, 59.99, 3.0, true, trStatic("সন্তোষজনক", "Satisfactory")),
                GradeRuleBracket("C", 40.0, 49.99, 2.0, true, trStatic("গ্রহণযোগ্য", "Acceptable")),
                GradeRuleBracket("D", 33.0, 39.99, 1.0, true, trStatic("ন্যূনতম উত্তীর্ণ", "Minimum Pass")),
                GradeRuleBracket("F", 0.0, 32.99, 0.0, false, trStatic("অকৃতকার্য", "Fail"))
            )
        )

        fun universityFourPointTemplate(): GradingPolicyRecord = GradingPolicyRecord(
            id = "policy_scale_4",
            policyName = trStatic("স্ট্যান্ডার্ড ৪.০০ জিপিএ স্কেল", "Standard 4.00 GPA Scale"),
            scaleMaxGpa = 4.0,
            optionalSubjectEnabled = false,
            optionalSubjectThresholdGp = 0.0,
            requireAllCompulsoryPass = true,
            requireComponentWisePass = false,
            isDefault = false,
            gradeRules = listOf(
                GradeRuleBracket("A+", 80.0, 100.0, 4.0, true, trStatic("অসাধারণ", "Outstanding")),
                GradeRuleBracket("A", 75.0, 79.99, 3.75, true, trStatic("অতি উত্তম", "Excellent")),
                GradeRuleBracket("A-", 70.0, 74.99, 3.5, true, trStatic("উত্তম", "Very Good")),
                GradeRuleBracket("B+", 65.0, 69.99, 3.25, true, trStatic("ভালো", "Good")),
                GradeRuleBracket("B", 60.0, 64.99, 3.0, true, trStatic("গড়পড়তার উপরে", "Above Average")),
                GradeRuleBracket("C", 50.0, 59.99, 2.5, true, trStatic("গড়পড়তা", "Average")),
                GradeRuleBracket("D", 40.0, 49.99, 2.0, true, trStatic("উত্তীর্ণ", "Pass")),
                GradeRuleBracket("F", 0.0, 39.99, 0.0, false, trStatic("অকৃতকার্য", "Fail"))
            )
        )
    }
}

@Keep
@IgnoreExtraProperties
data class ExaminationRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UD-101",
    val examName: String = "",
    val examType: String = ExamType.HALF_YEARLY.name,
    val customTypeName: String = "",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "সকল শাখা",
    val startDate: String = "",
    val endDate: String = "",
    val defaultTotalMarks: Int = 100,
    val defaultPassMarks: Int = 33,
    val gradingPolicyId: String = "",
    val gradingPolicyName: String = "",
    val status: String = ExamLifecycleStatus.DRAFT.name,
    val cancelReason: String = "",
    @get:PropertyName("routinePublished") @PropertyName("routinePublished")
    val routinePublished: Boolean = false,
    @get:PropertyName("resultsPublished") @PropertyName("resultsPublished")
    val resultsPublished: Boolean = false,
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedExamType: ExamType
        get() = ExamType.fromRaw(examType)

    val resolvedStatus: ExamLifecycleStatus
        get() = ExamLifecycleStatus.fromRaw(status)

    val examTypeDisplayBn: String
        get() = if (resolvedExamType == ExamType.CUSTOM && customTypeName.isNotBlank()) {
            customTypeName
        } else {
            resolvedExamType.titleBn
        }

    fun localizedExamType(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (resolvedExamType == ExamType.CUSTOM && customTypeName.isNotBlank()) {
            customTypeName
        } else {
            resolvedExamType.localizedTitle(isBengali)
        }

    fun toWriteMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "examName" to examName.trim(),
            "examType" to resolvedExamType.name,
            "customTypeName" to customTypeName.trim(),
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "className" to className.trim(),
            "sectionName" to sectionName.trim().ifBlank { "সকল শাখা" },
            "startDate" to startDate.trim(),
            "endDate" to endDate.trim(),
            "defaultTotalMarks" to defaultTotalMarks.coerceIn(1, 1000),
            "defaultPassMarks" to defaultPassMarks.coerceIn(0, defaultTotalMarks.coerceIn(1, 1000)),
            "gradingPolicyId" to gradingPolicyId.trim(),
            "gradingPolicyName" to gradingPolicyName.trim(),
            "status" to resolvedStatus.name,
            "cancelReason" to cancelReason.trim(),
            "routinePublished" to routinePublished,
            "resultsPublished" to resultsPublished,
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
data class ExamSubjectSchedule(
    @DocumentId val id: String = "",
    val examId: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "সকল শাখা",
    val subjectCode: String = "",
    val subjectNameBn: String = "",
    val subjectNameEn: String = "",
    val examDate: String = "",
    val startTime: String = "10:00 AM",
    val endTime: String = "01:00 PM",
    val roomNumber: String = "",
    val maxWritten: Double = 70.0,
    val maxMcq: Double = 30.0,
    val maxPractical: Double = 0.0,
    val maxOther: Double = 0.0,
    val totalMaxMarks: Double = 100.0,
    val passMarks: Double = 33.0,
    val minWrittenPass: Double = 0.0,
    val minMcqPass: Double = 0.0,
    val minPracticalPass: Double = 0.0,
    @get:PropertyName("isOptional") @PropertyName("isOptional")
    val isOptional: Boolean = false,
    val assignedTeacherId: String = "",
    val assignedTeacherName: String = "",
    val marksStatus: String = MarksSubmissionStatus.DRAFT.name,
    @get:PropertyName("routinePublished") @PropertyName("routinePublished")
    val routinePublished: Boolean = false,
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedMarksStatus: MarksSubmissionStatus
        get() = MarksSubmissionStatus.fromRaw(marksStatus)

    val computedTotalMax: Double
        get() = maxWritten + maxMcq + maxPractical + maxOther

    fun localizedSubjectName(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) subjectNameBn.ifBlank { subjectNameEn } else subjectNameEn.ifBlank { subjectNameBn }

    fun toWriteMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val computedTotal = (maxWritten + maxMcq + maxPractical + maxOther).coerceAtLeast(1.0)
        val map = mutableMapOf<String, Any>(
            "examId" to examId.trim(),
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "className" to className.trim(),
            "sectionName" to sectionName.trim().ifBlank { "সকল শাখা" },
            "subjectCode" to subjectCode.trim().uppercase(),
            "subjectNameBn" to subjectNameBn.trim(),
            "subjectNameEn" to subjectNameEn.trim(),
            "examDate" to examDate.trim(),
            "startTime" to startTime.trim(),
            "endTime" to endTime.trim(),
            "roomNumber" to roomNumber.trim(),
            "maxWritten" to maxWritten.coerceAtLeast(0.0),
            "maxMcq" to maxMcq.coerceAtLeast(0.0),
            "maxPractical" to maxPractical.coerceAtLeast(0.0),
            "maxOther" to maxOther.coerceAtLeast(0.0),
            "totalMaxMarks" to computedTotal,
            "passMarks" to passMarks.coerceIn(0.0, computedTotal),
            "minWrittenPass" to minWrittenPass.coerceIn(0.0, maxWritten.coerceAtLeast(0.0)),
            "minMcqPass" to minMcqPass.coerceIn(0.0, maxMcq.coerceAtLeast(0.0)),
            "minPracticalPass" to minPracticalPass.coerceIn(0.0, maxPractical.coerceAtLeast(0.0)),
            "isOptional" to isOptional,
            "assignedTeacherId" to assignedTeacherId.trim(),
            "assignedTeacherName" to assignedTeacherName.trim(),
            "marksStatus" to resolvedMarksStatus.name,
            "routinePublished" to routinePublished,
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
data class StudentExamMarkRecord(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examName: String = "",
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val rollNumber: Int = 1,
    val guardianName: String = "",
    val guardianMobile: String = "",
    val subjectCode: String = "",
    val subjectNameBn: String = "",
    val subjectNameEn: String = "",
    @get:PropertyName("isOptional") @PropertyName("isOptional")
    val isOptional: Boolean = false,
    val writtenMarks: Double = 0.0,
    val mcqMarks: Double = 0.0,
    val practicalMarks: Double = 0.0,
    val otherMarks: Double = 0.0,
    val maxWritten: Double = 70.0,
    val maxMcq: Double = 30.0,
    val maxPractical: Double = 0.0,
    val maxOther: Double = 0.0,
    val totalMarks: Double = 0.0,
    val maxMarks: Double = 100.0,
    val passMarks: Double = 33.0,
    val percentage: Double = 0.0,
    val letterGrade: String = "",
    val gradePoint: Double = 0.0,
    @get:PropertyName("isPassed") @PropertyName("isPassed")
    val isPassed: Boolean = false,
    val submissionStatus: String = MarksSubmissionStatus.DRAFT.name,
    val assignedTeacherId: String = "",
    val remarks: String = "",
    val correctionReason: String = "",
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @get:Exclude
    val isPendingLocalSync: Boolean = false
) {
    val resolvedSubmissionStatus: MarksSubmissionStatus
        get() = MarksSubmissionStatus.fromRaw(submissionStatus)

    fun localizedSubjectName(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) subjectNameBn.ifBlank { subjectNameEn } else subjectNameEn.ifBlank { subjectNameBn }

    fun toWriteMap(actorUid: String, isCreate: Boolean): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "examId" to examId.trim(),
            "examName" to examName.trim(),
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "studentId" to studentId.trim(),
            "studentName" to studentName.trim(),
            "rollNumber" to rollNumber.coerceAtLeast(1),
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "subjectCode" to subjectCode.trim().uppercase(),
            "subjectNameBn" to subjectNameBn.trim(),
            "subjectNameEn" to subjectNameEn.trim(),
            "isOptional" to isOptional,
            "writtenMarks" to writtenMarks,
            "mcqMarks" to mcqMarks,
            "practicalMarks" to practicalMarks,
            "otherMarks" to otherMarks,
            "maxWritten" to maxWritten,
            "maxMcq" to maxMcq,
            "maxPractical" to maxPractical,
            "maxOther" to maxOther,
            "totalMarks" to totalMarks,
            "maxMarks" to maxMarks,
            "passMarks" to passMarks,
            "percentage" to percentage,
            "letterGrade" to letterGrade.trim(),
            "gradePoint" to gradePoint,
            "isPassed" to isPassed,
            "submissionStatus" to resolvedSubmissionStatus.name,
            "assignedTeacherId" to assignedTeacherId.trim(),
            "remarks" to remarks.trim(),
            "correctionReason" to correctionReason.trim(),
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
data class SubjectResultItem(
    val subjectCode: String = "",
    val subjectNameBn: String = "",
    val subjectNameEn: String = "",
    @get:PropertyName("isOptional") @PropertyName("isOptional")
    val isOptional: Boolean = false,
    val writtenMarks: Double = 0.0,
    val mcqMarks: Double = 0.0,
    val practicalMarks: Double = 0.0,
    val otherMarks: Double = 0.0,
    val totalMarks: Double = 0.0,
    val maxMarks: Double = 100.0,
    val percentage: Double = 0.0,
    val letterGrade: String = "",
    val gradePoint: Double = 0.0,
    @get:PropertyName("isPassed") @PropertyName("isPassed")
    val isPassed: Boolean = false
) {
    fun localizedSubjectName(isBengali: Boolean = isCurrentLocaleBengali()): String =
        if (isBengali) subjectNameBn.ifBlank { subjectNameEn } else subjectNameEn.ifBlank { subjectNameBn }

    fun toMap(): Map<String, Any> = mapOf(
        "subjectCode" to subjectCode.trim(),
        "subjectNameBn" to subjectNameBn.trim(),
        "subjectNameEn" to subjectNameEn.trim(),
        "isOptional" to isOptional,
        "writtenMarks" to writtenMarks,
        "mcqMarks" to mcqMarks,
        "practicalMarks" to practicalMarks,
        "otherMarks" to otherMarks,
        "totalMarks" to totalMarks,
        "maxMarks" to maxMarks,
        "percentage" to percentage,
        "letterGrade" to letterGrade.trim(),
        "gradePoint" to gradePoint,
        "isPassed" to isPassed
    )
}

@Keep
@IgnoreExtraProperties
data class StudentExamResultRecord(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examName: String = "",
    val examType: String = ExamType.HALF_YEARLY.name,
    val schoolCode: String = "UD-101",
    val academicYear: String = "2026",
    val className: String = "",
    val sectionName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val rollNumber: Int = 1,
    val guardianName: String = "",
    val guardianMobile: String = "",
    val policyId: String = "",
    val policyName: String = "",
    val totalObtainedMarks: Double = 0.0,
    val totalMaxMarks: Double = 0.0,
    val overallPercentage: Double = 0.0,
    val gpaWithoutOptional: Double = 0.0,
    val optionalBonusGp: Double = 0.0,
    val gpa: Double = 0.0,
    val finalGrade: String = "",
    val resultStatus: String = ExamResultOutcome.PASSED.name,
    val failedSubjectCount: Int = 0,
    val meritRank: Int = 0,
    val approvalStatus: String = ResultApprovalStatus.PENDING_REVIEW.name,
    val subjectSummaries: List<SubjectResultItem> = emptyList(),
    val teacherRemarks: String = "",
    val correctionReason: String = "",
    val createdBy: String = "",
    val modifiedBy: String = "",
    val publishedBy: String = "",
    @ServerTimestamp val publishedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedApprovalStatus: ResultApprovalStatus
        get() = ResultApprovalStatus.fromRaw(approvalStatus)

    val resolvedOutcome: ExamResultOutcome
        get() = ExamResultOutcome.fromRaw(resultStatus)

    fun localizedPolicyName(isBengali: Boolean = isCurrentLocaleBengali()): String {
        val trimmed = policyName.trim()
        return if (isBengali) {
            when (trimmed) {
                "National Grading Policy (5.00 Scale)" -> "জাতীয় গ্রেডিং নীতিমালা (৫.০০ স্কেল)"
                "Standard 4.00 GPA Scale" -> "স্ট্যান্ডার্ড ৪.০০ জিপিএ স্কেল"
                else -> trimmed
            }
        } else {
            when (trimmed) {
                "জাতীয় গ্রেডিং নীতিমালা (৫.০০ স্কেল)" -> "National Grading Policy (5.00 Scale)"
                "স্ট্যান্ডার্ড ৪.০০ জিপিএ স্কেল" -> "Standard 4.00 GPA Scale"
                else -> trimmed.toLatinDigitsIfNeeded()
            }
        }
    }

    fun toWriteMap(actorUid: String, isCreate: Boolean, stampPublished: Boolean): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "examId" to examId.trim(),
            "examName" to examName.trim(),
            "examType" to examType.trim(),
            "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
            "academicYear" to academicYear.trim().ifBlank { "2026" },
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "studentId" to studentId.trim(),
            "studentName" to studentName.trim(),
            "rollNumber" to rollNumber.coerceAtLeast(1),
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "policyId" to policyId.trim(),
            "policyName" to policyName.trim(),
            "totalObtainedMarks" to totalObtainedMarks,
            "totalMaxMarks" to totalMaxMarks,
            "overallPercentage" to overallPercentage,
            "gpaWithoutOptional" to gpaWithoutOptional,
            "optionalBonusGp" to optionalBonusGp,
            "gpa" to gpa,
            "finalGrade" to finalGrade.trim(),
            "resultStatus" to resolvedOutcome.name,
            "failedSubjectCount" to failedSubjectCount.coerceAtLeast(0),
            "meritRank" to meritRank.coerceAtLeast(0),
            "approvalStatus" to resolvedApprovalStatus.name,
            "subjectSummaries" to subjectSummaries.map { it.toMap() },
            "teacherRemarks" to teacherRemarks.trim(),
            "correctionReason" to correctionReason.trim(),
            "modifiedBy" to actorUid,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (stampPublished) {
            map["publishedBy"] = actorUid
            map["publishedAt"] = FieldValue.serverTimestamp()
        } else if (publishedBy.isNotBlank()) {
            map["publishedBy"] = publishedBy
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
data class ExamAuditLog(
    @DocumentId val id: String = "",
    val examId: String = "",
    val examName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "",
    val subjectCode: String = "",
    val previousMarks: Double = 0.0,
    val newMarks: Double = 0.0,
    val previousStatus: String = "",
    val newStatus: String = "",
    val reason: String = "",
    val changedByUid: String = "",
    val changedByName: String = "",
    val changedByRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "examId" to examId.trim(),
        "examName" to examName.trim(),
        "studentId" to studentId.trim(),
        "studentName" to studentName.trim(),
        "className" to className.trim(),
        "subjectCode" to subjectCode.trim(),
        "previousMarks" to previousMarks,
        "newMarks" to newMarks,
        "previousStatus" to previousStatus.trim(),
        "newStatus" to newStatus.trim(),
        "reason" to reason.trim(),
        "changedByUid" to changedByUid.trim(),
        "changedByName" to changedByName.trim(),
        "changedByRole" to changedByRole.trim(),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ExamNotificationRecord(
    @DocumentId val id: String = "",
    val dedupeKey: String = "",
    val examId: String = "",
    val examName: String = "",
    val notificationType: String = ExamNotificationType.RESULT_PUBLISHED.name,
    val title: String = "",
    val message: String = "",
    val targetRoles: List<String> = emptyList(),
    val targetStudentId: String = "",
    val guardianMobile: String = "",
    val className: String = "",
    val academicYear: String = "2026",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(actorUid: String): Map<String, Any> = mapOf(
        "dedupeKey" to dedupeKey.trim(),
        "examId" to examId.trim(),
        "examName" to examName.trim(),
        "notificationType" to notificationType.trim(),
        "title" to title.trim(),
        "message" to message.trim(),
        "targetRoles" to targetRoles,
        "targetStudentId" to targetStudentId.trim(),
        "guardianMobile" to guardianMobile.trim(),
        "className" to className.trim(),
        "academicYear" to academicYear.trim(),
        "createdBy" to actorUid,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

data class AdminExamOverview(
    val totalExams: Int = 0,
    val publishedRoutines: Int = 0,
    val pendingSubmissions: Int = 0,
    val pendingApprovals: Int = 0,
    val publishedExams: Int = 0
)

data class ClassExamPerformance(
    val examId: String = "",
    val examName: String = "",
    val className: String = "",
    val totalEvaluatedStudents: Int = 0,
    val passedStudents: Int = 0,
    val failedStudents: Int = 0,
    val passRatePercent: Double = 0.0,
    val averageGpa: Double = 0.0,
    val highestMarks: Double = 0.0
)

data class EvaluatedSubjectScore(
    val totalMarks: Double,
    val maxMarks: Double,
    val percentage: Double,
    val letterGrade: String,
    val gradePoint: Double,
    val isPassed: Boolean
)

object ExamResultCalculator {

    fun roundTwo(value: Double): Double =
        (value * 100.0).roundToInt() / 100.0

    fun validateMarkInput(
        written: Double,
        mcq: Double,
        practical: Double,
        other: Double,
        schedule: ExamSubjectSchedule
    ): String? {
        if (written < 0.0 || mcq < 0.0 || practical < 0.0 || other < 0.0) {
            return trStatic(
                "নম্বর শূন্যের চেয়ে কম হতে পারবে না।",
                "Marks cannot be less than zero."
            )
        }
        if (written > schedule.maxWritten) {
            return trStatic(
                "লিখিত নম্বর সর্বোচ্চ ${schedule.maxWritten.toInt()} এর বেশি হতে পারবে না।",
                "Written marks cannot exceed ${schedule.maxWritten.toInt()}."
            )
        }
        if (mcq > schedule.maxMcq) {
            return trStatic(
                "নৈর্ব্যক্তিক নম্বর সর্বোচ্চ ${schedule.maxMcq.toInt()} এর বেশি হতে পারবে না।",
                "MCQ marks cannot exceed ${schedule.maxMcq.toInt()}."
            )
        }
        if (practical > schedule.maxPractical) {
            return trStatic(
                "ব্যবহারিক নম্বর সর্বোচ্চ ${schedule.maxPractical.toInt()} এর বেশি হতে পারবে না।",
                "Practical marks cannot exceed ${schedule.maxPractical.toInt()}."
            )
        }
        if (other > schedule.maxOther) {
            return trStatic(
                "অন্যান্য মূল্যায়ন নম্বর সর্বোচ্চ ${schedule.maxOther.toInt()} এর বেশি হতে পারবে না।",
                "Other marks cannot exceed ${schedule.maxOther.toInt()}."
            )
        }
        return null
    }

    fun evaluateSubjectMark(
        written: Double,
        mcq: Double,
        practical: Double,
        other: Double,
        schedule: ExamSubjectSchedule,
        policy: GradingPolicyRecord
    ): EvaluatedSubjectScore {
        val total = roundTwo(written + mcq + practical + other)
        val maxMarks = schedule.computedTotalMax.coerceAtLeast(1.0)
        val percentage = roundTwo((total / maxMarks) * 100.0).coerceIn(0.0, 100.0)

        val sortedRules = policy.gradeRules.sortedByDescending { it.minPercentage }
        val matchedBracket = sortedRules.firstOrNull { bracket ->
            percentage + 1e-6 >= bracket.minPercentage && percentage - 1e-6 <= bracket.maxPercentage
        } ?: sortedRules.firstOrNull { percentage + 1e-6 >= it.minPercentage }
            ?: sortedRules.lastOrNull()

        val minComponentPassOk = if (policy.requireComponentWisePass) {
            written + 1e-6 >= schedule.minWrittenPass &&
                mcq + 1e-6 >= schedule.minMcqPass &&
                practical + 1e-6 >= schedule.minPracticalPass
        } else {
            true
        }

        val overallPassOk = total + 1e-6 >= schedule.passMarks &&
            (matchedBracket?.isPassingGrade ?: false) &&
            minComponentPassOk

        val failingBracket = sortedRules.firstOrNull { !it.isPassingGrade } ?: sortedRules.lastOrNull()
        val finalBracket = if (overallPassOk) matchedBracket else failingBracket

        return EvaluatedSubjectScore(
            totalMarks = total,
            maxMarks = roundTwo(maxMarks),
            percentage = percentage,
            letterGrade = finalBracket?.letterGrade?.ifBlank { if (overallPassOk) "P" else "F" } ?: if (overallPassOk) "P" else "F",
            gradePoint = if (overallPassOk) roundTwo(finalBracket?.gradePoint ?: 0.0) else roundTwo(failingBracket?.gradePoint ?: 0.0),
            isPassed = overallPassOk
        )
    }

    fun computeStudentResult(
        exam: ExaminationRecord,
        studentMarks: List<StudentExamMarkRecord>,
        policy: GradingPolicyRecord,
        approvalStatus: ResultApprovalStatus = ResultApprovalStatus.PENDING_REVIEW,
        correctionReason: String = ""
    ): StudentExamResultRecord? {
        if (studentMarks.isEmpty()) return null
        val first = studentMarks.first()
        val compulsory = studentMarks.filter { !it.isOptional }
        val optionals = studentMarks.filter { it.isOptional }

        val compulsoryFails = compulsory.count { !it.isPassed }
        val allSubjectFails = studentMarks.count { !it.isPassed }
        val totalObtained = roundTwo(studentMarks.sumOf { it.totalMarks })
        val totalMax = roundTwo(studentMarks.sumOf { it.maxMarks }).coerceAtLeast(1.0)
        val overallPercentage = roundTwo((totalObtained / totalMax) * 100.0)

        val failedOutcome = if (policy.requireAllCompulsoryPass) {
            compulsoryFails > 0
        } else {
            allSubjectFails == studentMarks.size
        }

        val compulsoryBasis = compulsory.ifEmpty { studentMarks }
        val gpaWithoutOptional = if (failedOutcome) {
            0.0
        } else {
            roundTwo(compulsoryBasis.sumOf { it.gradePoint } / compulsoryBasis.size)
        }

        val optionalBonusGp = if (!failedOutcome && policy.optionalSubjectEnabled && optionals.isNotEmpty() && compulsory.isNotEmpty()) {
            val bestOptionalGp = optionals.maxOf { it.gradePoint }
            val excess = (bestOptionalGp - policy.optionalSubjectThresholdGp).coerceAtLeast(0.0)
            roundTwo(excess / compulsory.size)
        } else {
            0.0
        }

        val finalGpa = if (failedOutcome) {
            0.0
        } else {
            roundTwo((gpaWithoutOptional + optionalBonusGp).coerceAtMost(policy.scaleMaxGpa))
        }

        val sortedByGpDesc = policy.gradeRules.sortedByDescending { it.gradePoint }
        val failingBracket = sortedByGpDesc.lastOrNull { !it.isPassingGrade } ?: sortedByGpDesc.lastOrNull()
        val finalGrade = if (failedOutcome) {
            failingBracket?.letterGrade ?: "F"
        } else {
            sortedByGpDesc.firstOrNull { it.isPassingGrade && finalGpa + 1e-6 >= it.gradePoint }?.letterGrade
                ?: sortedByGpDesc.lastOrNull { it.isPassingGrade }?.letterGrade
                ?: "P"
        }

        val summaries = studentMarks
            .sortedWith(compareBy<StudentExamMarkRecord> { it.isOptional }.thenBy { it.subjectCode })
            .map { mark ->
                SubjectResultItem(
                    subjectCode = mark.subjectCode,
                    subjectNameBn = mark.subjectNameBn,
                    subjectNameEn = mark.subjectNameEn,
                    isOptional = mark.isOptional,
                    writtenMarks = mark.writtenMarks,
                    mcqMarks = mark.mcqMarks,
                    practicalMarks = mark.practicalMarks,
                    otherMarks = mark.otherMarks,
                    totalMarks = mark.totalMarks,
                    maxMarks = mark.maxMarks,
                    percentage = mark.percentage,
                    letterGrade = mark.letterGrade,
                    gradePoint = mark.gradePoint,
                    isPassed = mark.isPassed
                )
            }

        return StudentExamResultRecord(
            id = ExamIdFactory.studentResultId(exam.id, first.studentId),
            examId = exam.id,
            examName = exam.examName,
            examType = exam.examType,
            schoolCode = exam.schoolCode,
            academicYear = exam.academicYear,
            className = first.className.ifBlank { exam.className },
            sectionName = first.sectionName,
            studentId = first.studentId,
            studentName = first.studentName,
            rollNumber = first.rollNumber,
            guardianName = first.guardianName,
            guardianMobile = first.guardianMobile,
            policyId = policy.id,
            policyName = policy.policyName,
            totalObtainedMarks = totalObtained,
            totalMaxMarks = totalMax,
            overallPercentage = overallPercentage,
            gpaWithoutOptional = gpaWithoutOptional,
            optionalBonusGp = optionalBonusGp,
            gpa = finalGpa,
            finalGrade = finalGrade,
            resultStatus = if (failedOutcome) ExamResultOutcome.FAILED.name else ExamResultOutcome.PASSED.name,
            failedSubjectCount = compulsoryFails,
            meritRank = 0,
            approvalStatus = approvalStatus.name,
            subjectSummaries = summaries,
            correctionReason = correctionReason
        )
    }

    fun assignMeritRanks(results: List<StudentExamResultRecord>): List<StudentExamResultRecord> {
        val passedSorted = results
            .filter { it.resolvedOutcome == ExamResultOutcome.PASSED }
            .sortedWith(
                compareByDescending<StudentExamResultRecord> { it.gpa }
                    .thenByDescending { it.totalObtainedMarks }
                    .thenBy { it.rollNumber }
            )
        val rankByStudent = mutableMapOf<String, Int>()
        passedSorted.forEachIndexed { index, record ->
            rankByStudent[record.studentId] = index + 1
        }
        return results.map { record ->
            record.copy(meritRank = rankByStudent[record.studentId] ?: 0)
        }
    }

    fun computeClassPerformance(
        exam: ExaminationRecord,
        results: List<StudentExamResultRecord>
    ): ClassExamPerformance {
        val examResults = results.filter { it.examId == exam.id }
        if (examResults.isEmpty()) {
            return ClassExamPerformance(
                examId = exam.id,
                examName = exam.examName,
                className = exam.className
            )
        }
        val passed = examResults.count { it.resolvedOutcome == ExamResultOutcome.PASSED }
        val failed = examResults.size - passed
        val passRate = roundTwo((passed.toDouble() / examResults.size) * 100.0)
        val avgGpa = roundTwo(examResults.sumOf { it.gpa } / examResults.size)
        val highest = roundTwo(examResults.maxOf { it.totalObtainedMarks })
        return ClassExamPerformance(
            examId = exam.id,
            examName = exam.examName,
            className = exam.className,
            totalEvaluatedStudents = examResults.size,
            passedStudents = passed,
            failedStudents = failed,
            passRatePercent = passRate,
            averageGpa = avgGpa,
            highestMarks = highest
        )
    }
}
