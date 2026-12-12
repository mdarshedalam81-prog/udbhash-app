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
data class StaffRecord(
    @DocumentId val id: String = "",
    val staffId: String = "",
    val fullName: String = "",
    val photoUrl: String? = null,
    val staffCategory: String = "OFFICE_ASSISTANT",
    val designation: String = "অফিস সহকারী",
    val department: String = "প্রশাসন শাখা",
    val mobileNumber: String = "",
    val joiningDate: String = "",
    val employmentStatus: String = "ACTIVE", // ACTIVE, ON_LEAVE, DEACTIVATED
    val assignedDuty: String = "দাপ্তরিক নথি ও ফাইল ব্যবস্থাপনা",
    val attendanceRate: String = "96%",
    val salaryAmount: Double = 25000.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isActive: Boolean
        get() = employmentStatus.equals("ACTIVE", ignoreCase = true)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "staffId" to staffId.trim(),
            "fullName" to fullName.trim(),
            "photoUrl" to photoUrl?.trim()?.takeIf { it.isNotEmpty() },
            "staffCategory" to staffCategory.trim(),
            "designation" to designation.trim(),
            "department" to department.trim(),
            "mobileNumber" to mobileNumber.trim(),
            "joiningDate" to joiningDate.trim(),
            "employmentStatus" to employmentStatus.trim(),
            "assignedDuty" to assignedDuty.trim(),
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

    fun localizedCategory(isBn: Boolean): String = when (staffCategory.trim().uppercase()) {
        "OFFICE_ASSISTANT" -> if (isBn) "অফিস সহকারী" else "Office Assistant"
        "ACCOUNTANT" -> if (isBn) "হিসাবরক্ষক" else "Accountant"
        "LIBRARIAN" -> if (isBn) "লাইব্রেরিয়ান" else "Librarian"
        "LAB_ASSISTANT" -> if (isBn) "ল্যাব সহকারী" else "Lab Assistant"
        "SECURITY" -> if (isBn) "নিরাপত্তা কর্মী" else "Security Staff"
        "IT_SUPPORT" -> if (isBn) "আইটি সাপোর্ট" else "IT Support"
        else -> staffCategory
    }

    fun localizedDesignation(isBn: Boolean): String {
        if (isBn) return designation
        return when (designation.trim()) {
            "অফিস সহকারী" -> "Office Assistant"
            "হিসাবরক্ষক" -> "Accountant"
            "লাইব্রেরিয়ান" -> "Librarian"
            "ল্যাব সহকারী" -> "Lab Assistant"
            "নিরাপত্তা প্রহরী" -> "Security Guard"
            else -> designation
        }
    }

    fun localizedDepartment(isBn: Boolean): String {
        if (isBn) return department
        return when (department.trim()) {
            "প্রশাসন শাখা" -> "Administration Dept."
            "হিসাব শাখা" -> "Accounts Dept."
            "লাইব্রেরি" -> "Library"
            "বিজ্ঞান ল্যাব" -> "Science Lab"
            "নিরাপত্তা ও রক্ষণাবেক্ষণ" -> "Security & Maintenance"
            else -> department
        }
    }

    fun localizedDuty(isBn: Boolean): String {
        if (isBn) return assignedDuty
        return when (assignedDuty.trim()) {
            "দাপ্তরিক নথি ও ফাইল ব্যবস্থাপনা" -> "Official Records & File Management"
            "দাপ্তরিক নথি ও চিঠি ব্যবস্থাপনা" -> "Official Documents & Correspondence"
            else -> assignedDuty
        }
    }
}
