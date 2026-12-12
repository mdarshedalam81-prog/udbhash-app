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
data class StudentRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val admissionNumber: String = "",
    val fullName: String = "",
    val photoUrl: String? = null,
    val dateOfBirth: String = "",
    val gender: String = "ছাত্র", // ছাত্র / ছাত্রী
    val bloodGroup: String? = null, // A+, B+, O+, AB+ etc.
    val address: String = "",
    val admissionDate: String = "",
    val academicYear: String = "2026",
    val className: String = "শ্রেণি ১০",
    val section: String = "শাখা ক",
    val rollNumber: Int = 1,
    val guardianName: String = "",
    val guardianMobile: String = "",
    val previousSchool: String? = null,
    val status: String = "ACTIVE", // ACTIVE, TRANSFERRED, ARCHIVED, SUSPENDED
    val attendanceRate: String = "95%",
    val gpa: String = "4.80",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isActive: Boolean
        get() = status.equals("ACTIVE", ignoreCase = true)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "studentId" to studentId.trim(),
            "admissionNumber" to admissionNumber.trim(),
            "fullName" to fullName.trim(),
            "photoUrl" to photoUrl?.trim()?.takeIf { it.isNotEmpty() },
            "dateOfBirth" to dateOfBirth.trim(),
            "gender" to gender.trim(),
            "bloodGroup" to bloodGroup?.trim()?.takeIf { it.isNotEmpty() },
            "address" to address.trim(),
            "admissionDate" to admissionDate.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "section" to section.trim(),
            "rollNumber" to rollNumber,
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "previousSchool" to previousSchool?.trim()?.takeIf { it.isNotEmpty() },
            "status" to status.trim(),
            "attendanceRate" to attendanceRate.trim(),
            "gpa" to gpa.trim(),
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(): Map<String, Any> {
        val raw = mapOf(
            "studentId" to studentId.trim(),
            "admissionNumber" to admissionNumber.trim(),
            "fullName" to fullName.trim(),
            "photoUrl" to photoUrl?.trim()?.takeIf { it.isNotEmpty() },
            "dateOfBirth" to dateOfBirth.trim(),
            "gender" to gender.trim(),
            "bloodGroup" to bloodGroup?.trim()?.takeIf { it.isNotEmpty() },
            "address" to address.trim(),
            "admissionDate" to admissionDate.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "section" to section.trim(),
            "rollNumber" to rollNumber,
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "previousSchool" to previousSchool?.trim()?.takeIf { it.isNotEmpty() },
            "status" to status.trim(),
            "attendanceRate" to attendanceRate.trim(),
            "gpa" to gpa.trim(),
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun localizedGender(isBn: Boolean): String = when (gender.trim().uppercase()) {
        "ছাত্র", "MALE", "BOY" -> if (isBn) "ছাত্র" else "Male"
        "ছাত্রী", "FEMALE", "GIRL" -> if (isBn) "ছাত্রী" else "Female"
        else -> gender
    }

    fun localizedStatus(isBn: Boolean): String = when (status.trim().uppercase()) {
        "ACTIVE" -> if (isBn) "সক্রিয়" else "Active"
        "TRANSFERRED" -> if (isBn) "বদলিকৃত" else "Transferred"
        "ARCHIVED" -> if (isBn) "আর্কাইভকৃত" else "Archived"
        "SUSPENDED" -> if (isBn) "সাময়িক স্থগিত" else "Suspended"
        else -> status
    }
}
