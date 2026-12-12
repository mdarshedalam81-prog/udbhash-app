package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class AcademicYearRecord(
    @DocumentId val id: String = "",
    val yearName: String = "2026",
    val startDate: String = "01-01-2026",
    val endDate: String = "31-12-2026",
    @get:PropertyName("isActive")
    @PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "yearName" to yearName.trim(),
        "startDate" to startDate.trim(),
        "endDate" to endDate.trim(),
        "isActive" to isActive,
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ClassRecord(
    @DocumentId val id: String = "",
    val className: String = "",
    val classLevel: String = "Secondary",
    val classTeacherName: String = "",
    val academicYear: String = "2026",
    val enrolledCount: Int = 0,
    val status: String = "ACTIVE", // ACTIVE, ARCHIVED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "className" to className.trim(),
        "classLevel" to classLevel.trim(),
        "classTeacherName" to classTeacherName.trim(),
        "academicYear" to academicYear.trim(),
        "enrolledCount" to enrolledCount,
        "status" to status.trim(),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SectionRecord(
    @DocumentId val id: String = "",
    val classId: String = "",
    val sectionName: String = "",
    val sectionTeacherName: String = "",
    val academicYear: String = "2026",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "classId" to classId.trim(),
        "sectionName" to sectionName.trim(),
        "sectionTeacherName" to sectionTeacherName.trim(),
        "academicYear" to academicYear.trim(),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SubjectRecord(
    @DocumentId val id: String = "",
    val subjectNameBn: String = "",
    val subjectNameEn: String = "",
    val subjectCode: String = "",
    @get:PropertyName("isCompulsory")
    @PropertyName("isCompulsory")
    val isCompulsory: Boolean = true,
    val className: String = "",
    val assignedTeacherName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedSubjectName(isBn: Boolean): String =
        if (isBn) subjectNameBn.ifBlank { subjectNameEn } else subjectNameEn.ifBlank { subjectNameBn }

    fun toCreateMap(): Map<String, Any> = mapOf(
        "subjectNameBn" to subjectNameBn.trim(),
        "subjectNameEn" to subjectNameEn.trim(),
        "subjectCode" to subjectCode.trim(),
        "isCompulsory" to isCompulsory,
        "className" to className.trim(),
        "assignedTeacherName" to assignedTeacherName.trim(),
        "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
