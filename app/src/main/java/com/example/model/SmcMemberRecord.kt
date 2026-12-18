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
data class SmcMemberRecord(
    @DocumentId val id: String = "",
    val memberCode: String = "",
    val fullName: String = "",
    val photoUrl: String? = null,
    val designation: String = "এসএমসি সদস্য",
    val committeeCategory: String = "EXECUTIVE", // EXECUTIVE, GUARDIAN_REP, TEACHER_REP, DONOR, ENTHUSIAST
    val mobileNumber: String = "",
    val termPeriod: String = "২০২৫ - ২০২৭",
    val occupationOrDetails: String = "",
    val memberStatus: String = "ACTIVE", // ACTIVE, INACTIVE
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isActive: Boolean
        get() = memberStatus.equals("ACTIVE", ignoreCase = true)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "memberCode" to memberCode.trim().take(40),
            "fullName" to fullName.trim().take(100),
            "photoUrl" to photoUrl?.trim()?.takeIf { it.isNotEmpty() },
            "designation" to designation.trim().take(80),
            "committeeCategory" to committeeCategory.trim().uppercase().take(40),
            "mobileNumber" to mobileNumber.trim().take(20),
            "termPeriod" to termPeriod.trim().take(60),
            "occupationOrDetails" to occupationOrDetails.trim().take(160),
            "memberStatus" to memberStatus.trim().uppercase().ifBlank { "ACTIVE" },
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(existingCreatedAt: Timestamp? = createdAt): Map<String, Any> {
        val raw = mapOf(
            "memberCode" to memberCode.trim().take(40),
            "fullName" to fullName.trim().take(100),
            "photoUrl" to (photoUrl?.trim() ?: ""),
            "designation" to designation.trim().take(80),
            "committeeCategory" to committeeCategory.trim().uppercase().take(40),
            "mobileNumber" to mobileNumber.trim().take(20),
            "termPeriod" to termPeriod.trim().take(60),
            "occupationOrDetails" to occupationOrDetails.trim().take(160),
            "memberStatus" to memberStatus.trim().uppercase().ifBlank { "ACTIVE" },
            "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return raw
    }

    fun localizedDesignation(isBn: Boolean): String {
        if (isBn) return designation
        return when (designation.trim()) {
            "সভাপতি" -> "President (Chairman)"
            "সহ-সভাপতি" -> "Vice President"
            "সদস্য সচিব (প্রধান শিক্ষক)" -> "Member Secretary (Head Teacher)"
            "অভিভাবক প্রতিনিধি" -> "Guardian Representative"
            "শিক্ষক প্রতিনিধি" -> "Teacher Representative"
            "দাতা সদস্য" -> "Donor Member"
            "বিদ্যোৎসাহী সদস্য" -> "Education Enthusiast Member"
            "এসএমসি সদস্য" -> "SMC Member"
            else -> designation
        }
    }

    fun localizedCategory(isBn: Boolean): String = when (committeeCategory.trim().uppercase()) {
        "EXECUTIVE" -> if (isBn) "নির্বাহী পর্ষদ" else "Executive Board"
        "GUARDIAN_REP" -> if (isBn) "অভিভাবক প্রতিনিধি" else "Guardian Rep."
        "TEACHER_REP" -> if (isBn) "শিক্ষক প্রতিনিধি" else "Teacher Rep."
        "DONOR" -> if (isBn) "দাতা সদস্য" else "Donor Member"
        "ENTHUSIAST" -> if (isBn) "বিদ্যোৎসাহী" else "Enthusiast"
        else -> committeeCategory
    }

    fun localizedStatus(isBn: Boolean): String = when (memberStatus.trim().uppercase()) {
        "ACTIVE" -> if (isBn) "সক্রিয়" else "Active"
        "INACTIVE" -> if (isBn) "নিষ্ক্রিয়" else "Inactive"
        else -> memberStatus
    }
}
