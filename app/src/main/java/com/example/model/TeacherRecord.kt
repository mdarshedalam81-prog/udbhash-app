package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class TeacherRecord(
    @DocumentId val id: String = "",
    val teacherId: String = "",
    val fullName: String = "",
    val photoUrl: String? = null,
    val designation: String = "সহকারী শিক্ষক",
    val qualifications: String = "B.Sc, B.Ed",
    val subjectSpecialization: String = "গণিত ও বিজ্ঞান",
    val mobileNumber: String = "",
    val joiningDate: String = "",
    val employmentStatus: String = "ACTIVE", // ACTIVE, ON_LEAVE, DEACTIVATED
    val assignedClasses: String = "শ্রেণি ৯, ১০",
    val attendanceRate: String = "98%",
    val salaryAmount: Double = 42000.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isActive: Boolean
        get() = employmentStatus.equals("ACTIVE", ignoreCase = true)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "teacherId" to teacherId.trim(),
            "fullName" to fullName.trim(),
            "photoUrl" to photoUrl?.trim()?.takeIf { it.isNotEmpty() },
            "designation" to designation.trim(),
            "qualifications" to qualifications.trim(),
            "subjectSpecialization" to subjectSpecialization.trim(),
            "mobileNumber" to mobileNumber.trim(),
            "joiningDate" to joiningDate.trim(),
            "employmentStatus" to employmentStatus.trim(),
            "assignedClasses" to assignedClasses.trim(),
            "attendanceRate" to attendanceRate.trim(),
            "salaryAmount" to salaryAmount,
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> = toCreateMap()

    fun localizedStatus(isBn: Boolean): String = when (employmentStatus.trim().uppercase()) {
        "ACTIVE" -> if (isBn) "সক্রিয়" else "Active"
        "ON_LEAVE" -> if (isBn) "ছুটিতে" else "On Leave"
        "DEACTIVATED" -> if (isBn) "নিষ্ক্রিয়" else "Deactivated"
        else -> employmentStatus
    }

    fun localizedDesignation(isBn: Boolean): String {
        if (isBn) return designation
        return when (designation.trim()) {
            "সহকারী শিক্ষক" -> "Assistant Teacher"
            "সিনিয়র শিক্ষক" -> "Senior Teacher"
            "প্রভাষক" -> "Lecturer"
            "সহকারী প্রধান শিক্ষক" -> "Assistant Head Teacher"
            "প্রধান শিক্ষক" -> "Head Teacher"
            else -> designation
        }
    }

    fun localizedSubject(isBn: Boolean): String {
        if (isBn) return subjectSpecialization
        return when (subjectSpecialization.trim()) {
            "গণিত ও বিজ্ঞান" -> "Mathematics & Science"
            "পদার্থবিজ্ঞান" -> "Physics"
            "রসায়ন" -> "Chemistry"
            "জীববিজ্ঞান" -> "Biology"
            "গণিত" -> "Mathematics"
            "উচ্চতর গণিত" -> "Higher Mathematics"
            "ইংরেজি" -> "English"
            "বাংলা" -> "Bangla"
            "তথ্য ও যোগাযোগ প্রযুক্তি" -> "ICT"
            else -> subjectSpecialization
        }
    }
}
