package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AssignmentStatus(
    val titleBn: String,
    val titleEn: String
) {
    ACTIVE("সক্রিয়", "Active"),
    INACTIVE("নিষ্ক্রিয়", "Inactive");

    companion object {
        fun fromRaw(raw: String?): AssignmentStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ACTIVE
    }
}

data class SchoolClassOption(
    val classId: String,
    val nameBn: String,
    val nameEn: String,
    val sections: List<String>
)

data class SchoolSubjectOption(
    val subjectId: String,
    val nameBn: String,
    val nameEn: String
)

object SchoolAcademicCatalog {
    val defaultClasses: List<SchoolClassOption> = listOf(
        SchoolClassOption("CLASS_6", "ষষ্ঠ শ্রেণি", "Class 6", listOf("শাখা ক", "শাখা খ", "শাখা গ")),
        SchoolClassOption("CLASS_7", "সপ্তম শ্রেণি", "Class 7", listOf("শাখা ক", "শাখা খ", "শাখা গ")),
        SchoolClassOption("CLASS_8", "অষ্টম শ্রেণি", "Class 8", listOf("শাখা ক", "শাখা খ", "শাখা গ")),
        SchoolClassOption("CLASS_9", "নবম শ্রেণি", "Class 9", listOf("বিজ্ঞান", "মানবিক", "ব্যবসায় শিক্ষা")),
        SchoolClassOption("CLASS_10", "দশম শ্রেণি", "Class 10", listOf("বিজ্ঞান", "মানবিক", "ব্যবসায় শিক্ষা"))
    )

    val defaultSubjects: List<SchoolSubjectOption> = listOf(
        SchoolSubjectOption("SUB_BNG", "বাংলা", "Bangla"),
        SchoolSubjectOption("SUB_ENG", "ইংরেজি", "English"),
        SchoolSubjectOption("SUB_MTH", "সাধারণ গণিত", "General Mathematics"),
        SchoolSubjectOption("SUB_SCI", "সাধারণ বিজ্ঞান", "General Science"),
        SchoolSubjectOption("SUB_ICT", "তথ্য ও যোগাযোগ প্রযুক্তি", "ICT"),
        SchoolSubjectOption("SUB_PHY", "পদার্থবিজ্ঞান", "Physics"),
        SchoolSubjectOption("SUB_CHE", "রসায়ন", "Chemistry"),
        SchoolSubjectOption("SUB_BIO", "জীববিজ্ঞান", "Biology"),
        SchoolSubjectOption("SUB_HMT", "উচ্চতর গণিত", "Higher Mathematics"),
        SchoolSubjectOption("SUB_BGS", "বাংলাদেশ ও বিশ্বপরিচয়", "Bangladesh & Global Studies"),
        SchoolSubjectOption("SUB_ACC", "হিসাববিজ্ঞান", "Accounting"),
        SchoolSubjectOption("SUB_FIN", "ফিন্যান্স ও ব্যাংকিং", "Finance & Banking"),
        SchoolSubjectOption("SUB_BUS", "ব্যবসায় উদ্যোগ", "Business Entrepreneurship"),
        SchoolSubjectOption("SUB_GEO", "ভূগোল ও পরিবেশ", "Geography & Environment"),
        SchoolSubjectOption("SUB_HIS", "ইতিহাস ও বিশ্বসভ্যতা", "History & Civilization"),
        SchoolSubjectOption("SUB_CIV", "পৌরনীতি ও নাগরিকতা", "Civics & Citizenship"),
        SchoolSubjectOption("SUB_REL", "ধর্ম ও নৈতিক শিক্ষা", "Religion & Moral Education"),
        SchoolSubjectOption("SUB_AGR", "কৃষিশিক্ষা", "Agriculture Studies")
    )

    fun canonicalClassId(rawClassIdOrName: String): String {
        val clean = rawClassIdOrName.trim()
        return when {
            clean.equals("CLASS_6", ignoreCase = true) || clean == "cls_06" ||
                clean.contains("ষষ্ঠ") || clean.contains("৬") || clean.endsWith("6") -> "CLASS_6"
            clean.equals("CLASS_7", ignoreCase = true) || clean == "cls_07" ||
                clean.contains("সপ্তম") || clean.contains("৭") || clean.endsWith("7") -> "CLASS_7"
            clean.equals("CLASS_8", ignoreCase = true) || clean == "cls_08" ||
                clean.contains("অষ্টম") || clean.contains("৮") || clean.endsWith("8") -> "CLASS_8"
            clean.equals("CLASS_9", ignoreCase = true) || clean == "cls_09" ||
                clean.contains("নবম") || clean.contains("৯") || clean.endsWith("9") -> "CLASS_9"
            clean.equals("CLASS_10", ignoreCase = true) || clean == "cls_10" ||
                clean.contains("দশম") || clean.contains("১০") || clean.endsWith("10") -> "CLASS_10"
            else -> clean.uppercase().replace(" ", "_")
        }
    }

    fun classDisplayName(classIdOrName: String, isBn: Boolean, extraClasses: List<SchoolClassOption> = emptyList()): String {
        val canonical = canonicalClassId(classIdOrName)
        val matched = (defaultClasses + extraClasses).firstOrNull {
            it.classId.equals(classIdOrName, ignoreCase = true) ||
                canonicalClassId(it.classId) == canonical ||
                it.nameBn == classIdOrName ||
                it.nameEn.equals(classIdOrName, ignoreCase = true)
        }
        return if (matched != null) {
            if (isBn) matched.nameBn else matched.nameEn
        } else {
            classIdOrName
        }
    }

    fun localizeSectionLabel(section: String, isBn: Boolean): String {
        if (isBn) return section
        return when (section.trim()) {
            "শাখা ক", "ক" -> "Section A"
            "শাখা খ", "খ" -> "Section B"
            "শাখা গ", "গ" -> "Section C"
            "বিজ্ঞান" -> "Science"
            "মানবিক" -> "Humanities"
            "ব্যবসায় শিক্ষা" -> "Business Studies"
            "সকল শাখা" -> "All Sections"
            else -> section
        }
    }
}

@Keep
@IgnoreExtraProperties
data class ClassTeacherAssignment(
    @DocumentId val id: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val classId: String = "",
    val className: String = "",
    val section: String = "",
    val status: String = AssignmentStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedStatus: AssignmentStatus
        get() = AssignmentStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "teacherId" to teacherId.trim(),
        "teacherName" to teacherName.trim(),
        "classId" to classId.trim(),
        "className" to className.trim(),
        "section" to section.trim(),
        "status" to AssignmentStatus.fromRaw(status).name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "teacherId" to teacherId.trim(),
        "teacherName" to teacherName.trim(),
        "classId" to classId.trim(),
        "className" to className.trim(),
        "section" to section.trim(),
        "status" to AssignmentStatus.fromRaw(status).name,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SubjectTeacherAssignment(
    @DocumentId val id: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val classIds: List<String> = emptyList(),
    val section: String = "",
    val status: String = AssignmentStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedStatus: AssignmentStatus
        get() = AssignmentStatus.fromRaw(status)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "teacherId" to teacherId.trim(),
        "teacherName" to teacherName.trim(),
        "subjectId" to subjectId.trim(),
        "subjectName" to subjectName.trim(),
        "classIds" to classIds.map { it.trim() }.filter { it.isNotBlank() }.distinct(),
        "section" to section.trim(),
        "status" to AssignmentStatus.fromRaw(status).name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "teacherId" to teacherId.trim(),
        "teacherName" to teacherName.trim(),
        "subjectId" to subjectId.trim(),
        "subjectName" to subjectName.trim(),
        "classIds" to classIds.map { it.trim() }.filter { it.isNotBlank() }.distinct(),
        "section" to section.trim(),
        "status" to AssignmentStatus.fromRaw(status).name,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class ClassTeacherDisplayItem(
    val assignment: ClassTeacherAssignment,
    val teacher: TeacherRecord?,
    val resolvedName: String,
    val resolvedPhotoUrl: String?,
    val resolvedDesignation: String,
    val resolvedMobile: String?
)

data class SubjectTeacherDisplayItem(
    val assignment: SubjectTeacherAssignment,
    val teacher: TeacherRecord?,
    val resolvedName: String,
    val resolvedPhotoUrl: String?,
    val resolvedDesignation: String,
    val resolvedMobile: String?
)
