package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PublicAccountRole(
    val titleBn: String,
    val titleEn: String
) {
    EDUCATION_ENTHUSIAST("শিক্ষা অনুরাগী", "Education Enthusiast"),
    GUARDIAN("অভিভাবক", "Guardian"),
    CLASS_TEACHER("শ্রেণি শিক্ষক", "Class Teacher"),
    SUBJECT_TEACHER("বিষয় শিক্ষক", "Subject Teacher"),
    STAFF("স্টাফ", "Staff"),
    SMC_MEMBER("এসএমসি সদস্য", "SMC Member")
}

enum class UserRole(
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String
) {
    ADMIN("অ্যাডমিন", "Admin", "সিস্টেম সেটিংস, ব্যবহারকারী, ক্লাস-বিষয়, নোটিশ ও নিরাপত্তা লগ পরিচালনা"),
    HEAD_TEACHER("প্রধান শিক্ষক", "Head Teacher", "পূর্ণ বিদ্যালয় মনিটরিং, ছুটি ও ফলাফল অনুমোদন এবং অফিসিয়াল নোটিশ প্রকাশ"),
    CLASS_TEACHER("শ্রেণি শিক্ষক", "Class Teacher", "নির্ধারিত শ্রেণির উপস্থিতি, শৃঙ্খলা, অভিভাবক যোগাযোগ ও শ্রেণি প্রতিবেদন"),
    SUBJECT_TEACHER("বিষয় শিক্ষক", "Subject Teacher", "নির্ধারিত বিষয়ে নম্বর এন্ট্রি, বাড়ির কাজ, পাঠসামগ্রী ও অগ্রগতি মূল্যায়ন"),
    STAFF("স্টাফ", "Staff", "দাপ্তরিক কাজ, নথিপত্র সংরক্ষণ, উপস্থিতি, ছুটি ও বেতন ব্যবস্থাপনা"),
    SMC_MEMBER("এসএমসি সদস্য", "SMC Member", "প্রতিষ্ঠানের উন্নয়ন প্রতিবেদন, সভা, নোটিশ ও গঠনমূলক পরামর্শ পর্যালোচনা"),
    GUARDIAN("অভিভাবক", "Guardian", "সন্তানের উপস্থিতি, প্রকাশিত ফলাফল, ফি পরিশোধ ও শিক্ষকদের সাথে যোগাযোগ"),
    EDUCATION_ENTHUSIAST("শিক্ষা অনুরাগী", "Education Enthusiast", "বিদ্যালয়ের সাধারণ তথ্য, উন্মুক্ত নোটিশ, অর্জন ও শিক্ষামূলক ক্যালেন্ডার");

    val isSuperAdmin: Boolean
        get() = this == ADMIN

    companion object {
        val SUPER_ADMIN = ADMIN
        val SCHOOL_ADMIN = ADMIN
        val TEACHER = CLASS_TEACHER
        val STUDENT = EDUCATION_ENTHUSIAST

        fun fromRaw(raw: String?): UserRole = when (raw?.uppercase()?.trim()) {
            "ADMIN", "SCHOOL_ADMIN", "SUPER_ADMIN" -> ADMIN
            "HEAD_TEACHER", "PRINCIPAL", "HEADMASTER" -> HEAD_TEACHER
            "CLASS_TEACHER", "TEACHER" -> CLASS_TEACHER
            "SUBJECT_TEACHER" -> SUBJECT_TEACHER
            "STAFF" -> STAFF
            "SMC_MEMBER", "SMC" -> SMC_MEMBER
            "GUARDIAN" -> GUARDIAN
            "EDUCATION_ENTHUSIAST", "STUDENT", "PUBLIC" -> EDUCATION_ENTHUSIAST
            else -> EDUCATION_ENTHUSIAST
        }
    }
}

enum class StaffCategory(
    val titleBn: String,
    val titleEn: String
) {
    OFFICE_ASSISTANT("অফিস সহকারী", "Office Assistant"),
    ACCOUNTANT("হিসাবরক্ষক", "Accountant"),
    LIBRARIAN("গ্রন্থাগারিক", "Librarian"),
    LAB_ASSISTANT("ল্যাব সহকারী", "Lab Assistant"),
    COMPUTER_OPERATOR("কম্পিউটার অপারেটর", "Computer Operator"),
    SUPPORT_STAFF("সহায়ক কর্মী", "Support Staff"),
    OTHER("অন্যান্য কর্মচারী", "Other School Employees");

    companion object {
        fun fromRaw(raw: String?): StaffCategory {
            val clean = raw?.trim()
            return entries.firstOrNull { it.name.equals(clean, ignoreCase = true) } ?: OFFICE_ASSISTANT
        }
    }
}

enum class AccountStatus {
    PENDING,
    APPROVED,
    REJECTED,
    SUSPENDED;

    companion object {
        fun fromRaw(raw: String?): AccountStatus {
            val clean = raw?.trim()
            return entries.firstOrNull { it.name.equals(clean, ignoreCase = true) } ?: PENDING
        }
    }
}

@Keep
@IgnoreExtraProperties
data class SchoolUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val schoolCode: String = "",
    val studentOrStaffId: String? = null,
    val designation: String? = null,
    val staffCategory: String? = null,
    val department: String? = null,
    val assignedClasses: String? = null,
    val assignedClassesList: List<String> = emptyList(),
    val assignedSubjects: String? = null,
    val assignedSubjectsList: List<String> = emptyList(),
    val mobileNumber: String = "",
    val role: String = PublicAccountRole.EDUCATION_ENTHUSIAST.name,
    val accountStatus: String = AccountStatus.PENDING.name,
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedRole: UserRole
        get() = UserRole.fromRaw(role)

    val resolvedStatus: AccountStatus
        get() = AccountStatus.fromRaw(accountStatus)

    val isAccountActive: Boolean
        get() = isActive && resolvedStatus == AccountStatus.APPROVED

    val resolvedCategory: StaffCategory
        get() = StaffCategory.fromRaw(staffCategory ?: designation)

    val resolvedAssignedClasses: List<String>
        get() = (assignedClassesList + (assignedClasses?.split(",", ";", "|") ?: emptyList()))
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

    val resolvedAssignedSubjects: List<String>
        get() = (assignedSubjectsList + (assignedSubjects?.split(",", ";", "|") ?: emptyList()))
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

    fun toCreateMap(authenticatedUid: String, publicRole: PublicAccountRole): Map<String, Any> {
        val rawMap = mapOf(
            "userId" to authenticatedUid,
            "fullName" to fullName.trim(),
            "schoolCode" to schoolCode.trim(),
            "studentOrStaffId" to studentOrStaffId?.trim()?.takeIf { it.isNotEmpty() },
            "designation" to designation?.trim()?.takeIf { it.isNotEmpty() },
            "staffCategory" to staffCategory?.trim()?.takeIf { it.isNotEmpty() },
            "department" to department?.trim()?.takeIf { it.isNotEmpty() },
            "mobileNumber" to mobileNumber.trim(),
            "role" to publicRole.name,
            "accountStatus" to AccountStatus.PENDING.name,
            "isActive" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return rawMap.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class RegistrationRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val schoolCode: String = "",
    val mobileNumber: String = "",
    val role: String = PublicAccountRole.EDUCATION_ENTHUSIAST.name,
    val status: String = AccountStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(authenticatedUid: String, publicRole: PublicAccountRole): Map<String, Any> =
        mapOf(
            "userId" to authenticatedUid,
            "fullName" to fullName.trim(),
            "schoolCode" to schoolCode.trim(),
            "mobileNumber" to mobileNumber.trim(),
            "role" to publicRole.name,
            "status" to AccountStatus.PENDING.name,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
}

// --- STAFF MODULE DATA MODELS ---

@Keep
@IgnoreExtraProperties
data class StaffAttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "", // e.g., "2026-12-08"
    val checkInTime: String = "", // e.g., "08:45 AM"
    val checkOutTime: String? = null,
    val status: String = "PRESENT", // PRESENT, LATE, HALF_DAY
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mapOf(
            "userId" to userId,
            "date" to date,
            "checkInTime" to checkInTime,
            "checkOutTime" to checkOutTime,
            "status" to status,
            "notes" to notes,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class StaffLeaveRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val leaveType: String = "CASUAL", // CASUAL, MEDICAL, ANNUAL, SPECIAL
    val startDate: String = "",
    val endDate: String = "",
    val daysCount: Long = 1L,
    val reason: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val adminRemarks: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mapOf(
            "userId" to userId,
            "leaveType" to leaveType,
            "startDate" to startDate,
            "endDate" to endDate,
            "daysCount" to daysCount,
            "reason" to reason,
            "status" to status,
            "adminRemarks" to adminRemarks,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class StaffAssignedDuty(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val dueDate: String = "",
    val status: String = "PENDING", // PENDING, IN_PROGRESS, COMPLETED
    val assignedBy: String = "School Administration",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title,
        "description" to description,
        "priority" to priority,
        "dueDate" to dueDate,
        "status" to status,
        "assignedBy" to assignedBy,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StaffSalaryRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val month: String = "", // e.g. "December 2026"
    val basicSalary: Double = 0.0,
    val allowance: Double = 0.0,
    val deductions: Double = 0.0,
    val netSalary: Double = 0.0,
    val paymentStatus: String = "PAID", // PAID, PROCESSING
    val paymentDate: String = "",
    val paymentMethod: String = "Bank Transfer",
    val transactionRef: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffAdminMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderName: String = "",
    val subject: String = "",
    val message: String = "",
    val category: String = "GENERAL", // GENERAL, FACILITY, PAYROLL, LEAVE_INQUIRY
    val adminReply: String? = null,
    val status: String = "OPEN", // OPEN, RESOLVED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> {
        val map = mapOf(
            "userId" to userId,
            "senderName" to senderName,
            "subject" to subject,
            "message" to message,
            "category" to category,
            "adminReply" to adminReply,
            "status" to status,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return map.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class SchoolNotice(
    @DocumentId val id: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "GENERAL", // GENERAL, STAFF, ACADEMIC, URGENT
    val publishedDate: String = "",
    val priority: String = "NORMAL",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OfficialDocument(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "GUIDELINES",
    val description: String = "",
    val fileSize: String = "",
    val fileType: String = "PDF",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class HolidayItem(
    val date: String,
    val titleBn: String,
    val titleEn: String,
    val duration: String,
    val isNational: Boolean = false
)
