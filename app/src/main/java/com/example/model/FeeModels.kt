package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.trStatic
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.io.Serializable

/**
 * Standard fee categories supported across UDBHASH schools.
 */
enum class FeeCategory(
    val titleBn: String,
    val titleEn: String,
    val code: String
) : Serializable {
    TUITION("মাসিক বেতন", "Monthly Tuition", "TUI"),
    ADMISSION("ভর্তি ফি", "Admission Fee", "ADM"),
    EXAMINATION("পরীক্ষার ফি", "Exam Fee", "EXM"),
    SESSION_CHARGE("সেশন চার্জ", "Session Charge", "SES"),
    LABORATORY("বিজ্ঞান ও ল্যাব ফি", "Science & Lab Fee", "LAB"),
    LIBRARY("লাইব্রেরি ফি", "Library Fee", "LIB"),
    SPORTS_CULTURAL("ক্রীড়া ও সাংস্কৃতিক ফি", "Sports & Cultural", "SPT"),
    TRANSPORT("যাতায়াত / পরিবহন ফি", "Transport Fee", "TRN"),
    ICT_COMPUTER("কম্পিউটার ও আইসিটি", "ICT & Computer", "ICT"),
    OTHER("অন্যান্য নির্ধারিত ফি", "Other Specified Fee", "OTH");

    companion object {
        fun fromCode(code: String?): FeeCategory =
            entries.find { it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true) } ?: TUITION
    }
}

/**
 * Billing frequency for fee heads.
 */
enum class FeeFrequency(
    val titleBn: String,
    val titleEn: String
) : Serializable {
    MONTHLY("মাসিক", "Monthly"),
    TERM_WISE("টার্ম / পরীক্ষাভিত্তিক", "Term / Exam Wise"),
    YEARLY("বাৎসরিক / এককালীন", "Yearly / Annual"),
    ONE_TIME("এককালীন", "One-Time");

    companion object {
        fun fromRaw(raw: String?): FeeFrequency =
            entries.find { it.name.equals(raw?.trim(), ignoreCase = true) } ?: MONTHLY
    }
}

/**
 * Fee payment status for student invoices.
 */
enum class PaymentStatus(
    val titleBn: String,
    val titleEn: String,
    val primaryColor: Color,
    val bgColor: Color
) : Serializable {
    PAID("পরিশোধিত", "Paid", UdbhashSuccessGreen, Color(0xFFECFDF5)),
    PARTIAL("আংশিক পরিশোধ", "Partially Paid", UdbhashWarningAmber, Color(0xFFFFFBEB)),
    UNPAID("অপরিশোধিত", "Unpaid", UdbhashDangerRed, Color(0xFFFEF2F2)),
    OVERDUE("বকেয়া / মেয়াদোত্তীর্ণ", "Overdue", Color(0xFFB91C1C), Color(0xFFFEE2E2)),
    WAIVED("মওকুফকৃত", "Waived", Color(0xFF00ACC1), Color(0xFFE0F7FA));

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.find { it.name.equals(raw?.trim(), ignoreCase = true) } ?: UNPAID
    }
}

/**
 * Payment method channels.
 */
enum class PaymentMethod(
    val titleBn: String,
    val titleEn: String,
    val brandColor: Color,
    val isOnlineDigital: Boolean
) : Serializable {
    BKASH("বিকাশ", "bKash", Color(0xFFE2136E), true),
    NAGAD("নগদ", "Nagad", Color(0xFFF7941D), true),
    ROCKET("রকেট", "Rocket", Color(0xFF8C3494), true),
    UPAY("উপায়", "Upay", Color(0xFF005DAA), true),
    BANK_TRANSFER("ব্যাংক ট্রান্সফার / চেক", "Bank Transfer / Cheque", UdbhashRoyalBlue, false),
    CASH_COUNTER("ক্যাশ কাউন্টার / সরাসরি নগদ", "Cash at Counter", UdbhashSuccessGreen, false),
    OTHER_DIGITAL("অন্যান্য অনলাইন পেমেন্ট", "Other Digital Gateway", UdbhashNavy, true);

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.find { it.name.equals(raw?.trim(), ignoreCase = true) } ?: BKASH
    }
}

/**
 * Specific fee structure head defined by School Admin.
 */
@Keep
@IgnoreExtraProperties
data class FeeHeadStructure(
    @DocumentId val id: String = "",
    val schoolCode: String = "",
    val academicYear: String = "2026",
    val className: String = "ALL",
    val sectionName: String = "ALL",
    val category: FeeCategory = FeeCategory.TUITION,
    val headNameBn: String = "",
    val headNameEn: String = "",
    val amount: Double = 0.0,
    val frequency: FeeFrequency = FeeFrequency.MONTHLY,
    val dueDayOfMonth: Int = 10,
    val lateFineDaily: Double = 10.0,
    val lateFineGraceDays: Int = 5,
    @get:PropertyName("isMandatory")
    @PropertyName("isMandatory")
    val isMandatory: Boolean = true,
    @get:PropertyName("isActive")
    @PropertyName("isActive")
    val isActive: Boolean = true,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable {
    fun localizedHeadName(): String =
        trStatic(headNameBn.ifBlank { headNameEn }, headNameEn.ifBlank { headNameBn })

    fun toFirestoreMap(actorUid: String? = null): Map<String, Any> {
        val raw = mapOf(
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "category" to category.name,
            "headNameBn" to headNameBn.trim(),
            "headNameEn" to headNameEn.trim(),
            "amount" to amount,
            "frequency" to frequency.name,
            "dueDayOfMonth" to dueDayOfMonth,
            "lateFineDaily" to lateFineDaily,
            "lateFineGraceDays" to lateFineGraceDays,
            "isMandatory" to isMandatory,
            "isActive" to isActive,
            "description" to description.trim(),
            "createdAt" to createdAt,
            "updatedAt" to System.currentTimeMillis(),
            "updatedBy" to actorUid?.takeIf { it.isNotBlank() },
            "serverUpdatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FeeHeadStructure? {
            if (!doc.exists()) return null
            return FeeHeadStructure(
                id = doc.id,
                schoolCode = doc.getString("schoolCode") ?: "",
                academicYear = doc.getString("academicYear") ?: "2026",
                className = doc.getString("className") ?: "ALL",
                sectionName = doc.getString("sectionName") ?: "ALL",
                category = FeeCategory.fromCode(doc.getString("category")),
                headNameBn = doc.getString("headNameBn") ?: "",
                headNameEn = doc.getString("headNameEn") ?: "",
                amount = doc.getDouble("amount") ?: 0.0,
                frequency = FeeFrequency.fromRaw(doc.getString("frequency")),
                dueDayOfMonth = doc.getLong("dueDayOfMonth")?.toInt() ?: 10,
                lateFineDaily = doc.getDouble("lateFineDaily") ?: 10.0,
                lateFineGraceDays = doc.getLong("lateFineGraceDays")?.toInt() ?: 5,
                isMandatory = doc.getBoolean("isMandatory") ?: true,
                isActive = doc.getBoolean("isActive") ?: true,
                description = doc.getString("description") ?: "",
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        }
    }
}

/**
 * Single line item in an invoice.
 */
@Keep
@IgnoreExtraProperties
data class InvoiceItem(
    val headId: String = "",
    val headNameBn: String = "",
    val headNameEn: String = "",
    val category: FeeCategory = FeeCategory.TUITION,
    val amount: Double = 0.0,
    val waiverDiscount: Double = 0.0,
    val fineAmount: Double = 0.0,
    val netPayable: Double = 0.0
) : Serializable {
    fun localizedHeadName(): String =
        trStatic(headNameBn.ifBlank { headNameEn }, headNameEn.ifBlank { headNameBn })

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "headId" to headId,
        "headNameBn" to headNameBn,
        "headNameEn" to headNameEn,
        "category" to category.name,
        "amount" to amount,
        "waiverDiscount" to waiverDiscount,
        "fineAmount" to fineAmount,
        "netPayable" to netPayable
    )

    companion object {
        fun fromMap(map: Map<*, *>): InvoiceItem {
            return InvoiceItem(
                headId = map["headId"] as? String ?: "",
                headNameBn = map["headNameBn"] as? String ?: "",
                headNameEn = map["headNameEn"] as? String ?: "",
                category = FeeCategory.fromCode(map["category"] as? String),
                amount = (map["amount"] as? Number)?.toDouble() ?: 0.0,
                waiverDiscount = (map["waiverDiscount"] as? Number)?.toDouble() ?: 0.0,
                fineAmount = (map["fineAmount"] as? Number)?.toDouble() ?: 0.0,
                netPayable = (map["netPayable"] as? Number)?.toDouble() ?: 0.0
            )
        }
    }
}

/**
 * Student month-wise or term-wise invoice.
 */
@Keep
@IgnoreExtraProperties
data class FeeInvoice(
    @DocumentId val invoiceId: String = "",
    val schoolCode: String = "",
    val academicYear: String = "2026",
    val monthYear: String = trStatic("জুন ২০২৬", "June 2026"),
    val monthKey: String = "2026-06",
    val studentId: String = "",
    val studentName: String = "",
    val studentRoll: Int = 1,
    val className: String = "",
    val sectionName: String = "",
    val guardianName: String = "",
    val guardianMobile: String = "",
    val items: List<InvoiceItem> = emptyList(),
    val subTotal: Double = 0.0,
    val totalWaiverDiscount: Double = 0.0,
    val totalLateFine: Double = 0.0,
    val previousArrears: Double = 0.0,
    val totalPayable: Double = 0.0,
    val paidAmount: Double = 0.0,
    val dueAmount: Double = 0.0,
    val status: PaymentStatus = PaymentStatus.UNPAID,
    val issueDate: String = "",
    val dueDate: String = "",
    val lastPaymentDate: String? = null,
    val receiptIds: List<String> = emptyList(),
    val remarks: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable {
    @get:Exclude
    val isOverdue: Boolean
        get() = status == PaymentStatus.OVERDUE || (status != PaymentStatus.PAID && status != PaymentStatus.WAIVED && dueAmount > 0.0)

    fun toFirestoreMap(actorUid: String? = null): Map<String, Any> {
        val raw = mapOf(
            "invoiceId" to invoiceId.trim(),
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "monthYear" to monthYear.trim(),
            "monthKey" to monthKey.trim(),
            "studentId" to studentId.trim(),
            "studentName" to studentName.trim(),
            "studentRoll" to studentRoll,
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "guardianName" to guardianName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "items" to items.map { it.toFirestoreMap() },
            "subTotal" to subTotal,
            "totalWaiverDiscount" to totalWaiverDiscount,
            "totalLateFine" to totalLateFine,
            "previousArrears" to previousArrears,
            "totalPayable" to totalPayable,
            "paidAmount" to paidAmount,
            "dueAmount" to dueAmount,
            "status" to status.name,
            "issueDate" to issueDate.trim(),
            "dueDate" to dueDate.trim(),
            "lastPaymentDate" to lastPaymentDate?.trim()?.takeIf { it.isNotEmpty() },
            "receiptIds" to receiptIds,
            "remarks" to remarks.trim(),
            "createdAt" to createdAt,
            "updatedAt" to System.currentTimeMillis(),
            "updatedBy" to actorUid?.takeIf { it.isNotBlank() },
            "serverUpdatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FeeInvoice? {
            if (!doc.exists()) return null
            val rawItems = (doc.get("items") as? List<*>)?.mapNotNull { it as? Map<*, *> }?.map { InvoiceItem.fromMap(it) }.orEmpty()
            val rawReceipts = (doc.get("receiptIds") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
            return FeeInvoice(
                invoiceId = doc.getString("invoiceId")?.takeIf { it.isNotBlank() } ?: doc.id,
                schoolCode = doc.getString("schoolCode") ?: "",
                academicYear = doc.getString("academicYear") ?: "2026",
                monthYear = doc.getString("monthYear") ?: "",
                monthKey = doc.getString("monthKey") ?: "",
                studentId = doc.getString("studentId") ?: "",
                studentName = doc.getString("studentName") ?: "",
                studentRoll = doc.getLong("studentRoll")?.toInt() ?: 1,
                className = doc.getString("className") ?: "",
                sectionName = doc.getString("sectionName") ?: "",
                guardianName = doc.getString("guardianName") ?: "",
                guardianMobile = doc.getString("guardianMobile") ?: "",
                items = rawItems,
                subTotal = doc.getDouble("subTotal") ?: 0.0,
                totalWaiverDiscount = doc.getDouble("totalWaiverDiscount") ?: 0.0,
                totalLateFine = doc.getDouble("totalLateFine") ?: 0.0,
                previousArrears = doc.getDouble("previousArrears") ?: 0.0,
                totalPayable = doc.getDouble("totalPayable") ?: 0.0,
                paidAmount = doc.getDouble("paidAmount") ?: 0.0,
                dueAmount = doc.getDouble("dueAmount") ?: 0.0,
                status = PaymentStatus.fromRaw(doc.getString("status")),
                issueDate = doc.getString("issueDate") ?: "",
                dueDate = doc.getString("dueDate") ?: "",
                lastPaymentDate = doc.getString("lastPaymentDate"),
                receiptIds = rawReceipts,
                remarks = doc.getString("remarks") ?: "",
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        }
    }
}

/**
 * Digital Money Receipt record for payment transactions.
 */
@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val receiptNumber: String = "",
    val invoiceId: String = "",
    val schoolCode: String = "",
    val academicYear: String = "2026",
    val studentId: String = "",
    val studentName: String = "",
    val studentRoll: Int = 1,
    val className: String = "",
    val sectionName: String = "",
    val guardianMobile: String = "",
    val amountPaid: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.BKASH,
    val transactionId: String = "",
    val senderPhoneNumber: String = "",
    val bankName: String = "",
    val collectedBy: String = "Digital Gateway",
    val paymentTimestamp: Long = System.currentTimeMillis(),
    val formattedDate: String = "",
    val remainingDueAfterPayment: Double = 0.0,
    val remarks: String = "",
    @get:PropertyName("isVerified")
    @PropertyName("isVerified")
    val isVerified: Boolean = true
) : Serializable {
    fun toCreateMap(actorUid: String): Map<String, Any> {
        val raw = mapOf(
            "receiptNumber" to receiptNumber.trim(),
            "invoiceId" to invoiceId.trim(),
            "schoolCode" to schoolCode.trim(),
            "academicYear" to academicYear.trim(),
            "studentId" to studentId.trim(),
            "studentName" to studentName.trim(),
            "studentRoll" to studentRoll,
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "guardianMobile" to guardianMobile.trim(),
            "amountPaid" to amountPaid,
            "paymentMethod" to paymentMethod.name,
            "transactionId" to transactionId.trim(),
            "senderPhoneNumber" to senderPhoneNumber.trim(),
            "bankName" to bankName.trim(),
            "collectedBy" to collectedBy.trim(),
            "paymentTimestamp" to paymentTimestamp,
            "formattedDate" to formattedDate.trim(),
            "remainingDueAfterPayment" to remainingDueAfterPayment,
            "remarks" to remarks.trim(),
            "isVerified" to isVerified,
            "createdBy" to actorUid,
            "createdAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): PaymentTransaction? {
            if (!doc.exists()) return null
            return PaymentTransaction(
                receiptNumber = doc.getString("receiptNumber")?.takeIf { it.isNotBlank() } ?: doc.id,
                invoiceId = doc.getString("invoiceId") ?: "",
                schoolCode = doc.getString("schoolCode") ?: "",
                academicYear = doc.getString("academicYear") ?: "2026",
                studentId = doc.getString("studentId") ?: "",
                studentName = doc.getString("studentName") ?: "",
                studentRoll = doc.getLong("studentRoll")?.toInt() ?: 1,
                className = doc.getString("className") ?: "",
                sectionName = doc.getString("sectionName") ?: "",
                guardianMobile = doc.getString("guardianMobile") ?: "",
                amountPaid = doc.getDouble("amountPaid") ?: 0.0,
                paymentMethod = PaymentMethod.fromRaw(doc.getString("paymentMethod")),
                transactionId = doc.getString("transactionId") ?: "",
                senderPhoneNumber = doc.getString("senderPhoneNumber") ?: "",
                bankName = doc.getString("bankName") ?: "",
                collectedBy = doc.getString("collectedBy") ?: "Digital Gateway",
                paymentTimestamp = doc.getLong("paymentTimestamp") ?: System.currentTimeMillis(),
                formattedDate = doc.getString("formattedDate") ?: "",
                remainingDueAfterPayment = doc.getDouble("remainingDueAfterPayment") ?: 0.0,
                remarks = doc.getString("remarks") ?: "",
                isVerified = doc.getBoolean("isVerified") ?: true
            )
        }
    }
}

/**
 * Student fee concession or scholarship waiver.
 */
@Keep
@IgnoreExtraProperties
data class FeeWaiver(
    @DocumentId val waiverId: String = "",
    val schoolCode: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "",
    val sectionName: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val waiverType: String = "PERCENTAGE", // "PERCENTAGE" or "FIXED_AMOUNT"
    val waiverValue: Double = 0.0,
    val applicableCategory: FeeCategory? = null,
    val approvedBy: String = "",
    val reason: String = "",
    val validUntil: String = "31-12-2026",
    @get:PropertyName("isActive")
    @PropertyName("isActive")
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable {
    fun localizedTitle(): String =
        trStatic(titleBn.ifBlank { titleEn }, titleEn.ifBlank { titleBn })

    fun toFirestoreMap(actorUid: String? = null): Map<String, Any> {
        val raw = mapOf(
            "waiverId" to waiverId.trim(),
            "schoolCode" to schoolCode.trim(),
            "studentId" to studentId.trim(),
            "studentName" to studentName.trim(),
            "className" to className.trim(),
            "sectionName" to sectionName.trim(),
            "titleBn" to titleBn.trim(),
            "titleEn" to titleEn.trim(),
            "waiverType" to waiverType.trim(),
            "waiverValue" to waiverValue,
            "applicableCategory" to applicableCategory?.name,
            "approvedBy" to approvedBy.trim(),
            "reason" to reason.trim(),
            "validUntil" to validUntil.trim(),
            "isActive" to isActive,
            "createdAt" to createdAt,
            "updatedBy" to actorUid?.takeIf { it.isNotBlank() },
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FeeWaiver? {
            if (!doc.exists()) return null
            val catStr = doc.getString("applicableCategory")
            return FeeWaiver(
                waiverId = doc.getString("waiverId")?.takeIf { it.isNotBlank() } ?: doc.id,
                schoolCode = doc.getString("schoolCode") ?: "",
                studentId = doc.getString("studentId") ?: "",
                studentName = doc.getString("studentName") ?: "",
                className = doc.getString("className") ?: "",
                sectionName = doc.getString("sectionName") ?: "",
                titleBn = doc.getString("titleBn") ?: "",
                titleEn = doc.getString("titleEn") ?: "",
                waiverType = doc.getString("waiverType") ?: "PERCENTAGE",
                waiverValue = doc.getDouble("waiverValue") ?: 0.0,
                applicableCategory = catStr?.let { FeeCategory.fromCode(it) },
                approvedBy = doc.getString("approvedBy") ?: "",
                reason = doc.getString("reason") ?: "",
                validUntil = doc.getString("validUntil") ?: "31-12-2026",
                isActive = doc.getBoolean("isActive") ?: true,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }
}

/**
 * Fee collection reminder sent to parents.
 */
@Keep
@IgnoreExtraProperties
data class FeeReminder(
    @DocumentId val id: String = "",
    val schoolCode: String = "",
    val targetClass: String = "ALL",
    val targetSection: String = "ALL",
    val targetStudentId: String? = null,
    val title: String = "",
    val message: String = "",
    val dueDate: String = "",
    val sentAt: Long = System.currentTimeMillis(),
    val senderName: String = "",
    val recipientsCount: Int = 0
) : Serializable {
    fun toFirestoreMap(actorUid: String): Map<String, Any> {
        val raw = mapOf(
            "schoolCode" to schoolCode.trim(),
            "targetClass" to targetClass.trim(),
            "targetSection" to targetSection.trim(),
            "targetStudentId" to targetStudentId?.trim()?.takeIf { it.isNotEmpty() },
            "title" to title.trim(),
            "message" to message.trim(),
            "dueDate" to dueDate.trim(),
            "sentAt" to sentAt,
            "senderName" to senderName.trim(),
            "recipientsCount" to recipientsCount,
            "createdBy" to actorUid,
            "createdAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FeeReminder? {
            if (!doc.exists()) return null
            return FeeReminder(
                id = doc.id,
                schoolCode = doc.getString("schoolCode") ?: "",
                targetClass = doc.getString("targetClass") ?: "ALL",
                targetSection = doc.getString("targetSection") ?: "ALL",
                targetStudentId = doc.getString("targetStudentId"),
                title = doc.getString("title") ?: "",
                message = doc.getString("message") ?: "",
                dueDate = doc.getString("dueDate") ?: "",
                sentAt = doc.getLong("sentAt") ?: System.currentTimeMillis(),
                senderName = doc.getString("senderName") ?: "",
                recipientsCount = doc.getLong("recipientsCount")?.toInt() ?: 0
            )
        }
    }
}

/**
 * High-level financial analytics and reports.
 */
data class FeeAnalyticsSummary(
    val totalExpected: Double = 0.0,
    val totalCollected: Double = 0.0,
    val totalOutstandingDue: Double = 0.0,
    val totalWaiversGranted: Double = 0.0,
    val totalLateFinesCollected: Double = 0.0,
    val collectionPercentage: Double = 0.0,
    val totalInvoicesCount: Int = 0,
    val paidInvoicesCount: Int = 0,
    val partialInvoicesCount: Int = 0,
    val overdueInvoicesCount: Int = 0,
    val headWiseCollection: Map<String, Double> = emptyMap(),
    val classWiseSummary: List<ClassFeeSummary> = emptyList()
) : Serializable

/**
 * Class-wise fee summary for reports.
 */
data class ClassFeeSummary(
    val className: String = "",
    val totalStudents: Int = 0,
    val totalBilled: Double = 0.0,
    val totalCollected: Double = 0.0,
    val totalDue: Double = 0.0,
    val collectionRate: Double = 0.0
) : Serializable
