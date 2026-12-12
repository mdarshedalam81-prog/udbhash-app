package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSuccessGreen
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.io.Serializable

/**
 * Categories of books available in Udbhash Digital Library.
 */
enum class BookCategory(
    val titleBn: String,
    val titleEn: String,
    val code: String
) : Serializable {
    TEXTBOOK("পাঠ্যবই", "Textbook", "TXT"),
    REFERENCE("রেফারেন্স বই", "Reference", "REF"),
    FICTION("উপন্যাস ও গল্প", "Fiction & Story", "FIC"),
    SCIENCE("বিজ্ঞান ও প্রযুক্তি", "Science & Tech", "SCI"),
    RELIGIOUS("ধর্মীয় গ্রন্থ", "Religious", "REL"),
    GENERAL("সাধারণ জ্ঞান", "General Knowledge", "GEN"),
    MAGAZINE("ম্যাগাজিন ও সাময়িকী", "Magazine", "MAG"),
    ICT_COMPUTER("কম্পিউটার ও আইসিটি", "ICT & Computer", "ICT");

    companion object {
        fun fromCode(code: String?): BookCategory =
            entries.find { it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true) } ?: TEXTBOOK
    }
}

/**
 * Status of a book issue record.
 */
enum class BookIssueStatus(
    val titleBn: String,
    val titleEn: String,
    val primaryColor: Color,
    val bgColor: Color
) : Serializable {
    ISSUED("ইস্যু করা হয়েছে", "Issued", UdbhashRoyalBlue, Color(0xFFEFF6FF)),
    RETURNED("ফেরত দেওয়া হয়েছে", "Returned", UdbhashSuccessGreen, Color(0xFFECFDF5)),
    OVERDUE("মেয়াদোত্তীর্ণ", "Overdue", UdbhashDangerRed, Color(0xFFFEF2F2)),
    LOST("হারিয়ে গেছে", "Lost", Color(0xFF6B7280), Color(0xFFF3F4F6));

    companion object {
        fun fromRaw(raw: String?): BookIssueStatus =
            entries.find { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ISSUED
    }
}

/**
 * Library book entity.
 */
@Keep
@IgnoreExtraProperties
data class BookItem(
    @DocumentId val id: String = "",
    val schoolCode: String = "UDB-001",
    val titleBn: String = "",
    val titleEn: String = "",
    val authorBn: String = "",
    val authorEn: String = "",
    val publisher: String = "",
    val isbn: String = "",
    val category: BookCategory = BookCategory.TEXTBOOK,
    val coverImageUrl: String = "",
    val publicationYear: String = "2025",
    val totalCopies: Int = 5,
    val availableCopies: Int = 5,
    val shelfNumber: String = "Shelf-A1",
    val location: String = "Main Library Floor 1",
    @get:PropertyName("isArchived")
    @PropertyName("isArchived")
    val isArchived: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) : Serializable {
    fun toFirestoreMap(actorUid: String? = null): Map<String, Any> {
        val raw = mapOf(
            "schoolCode" to schoolCode.trim(),
            "titleBn" to titleBn.trim(),
            "titleEn" to titleEn.trim(),
            "authorBn" to authorBn.trim(),
            "authorEn" to authorEn.trim(),
            "publisher" to publisher.trim(),
            "isbn" to isbn.trim(),
            "category" to category.name,
            "coverImageUrl" to coverImageUrl.trim(),
            "publicationYear" to publicationYear.trim(),
            "totalCopies" to totalCopies,
            "availableCopies" to availableCopies,
            "shelfNumber" to shelfNumber.trim(),
            "location" to location.trim(),
            "isArchived" to isArchived,
            "updatedBy" to actorUid?.takeIf { it.isNotBlank() },
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): BookItem? {
            if (!doc.exists()) return null
            return BookItem(
                id = doc.id,
                schoolCode = doc.getString("schoolCode") ?: "UDB-001",
                titleBn = doc.getString("titleBn") ?: "",
                titleEn = doc.getString("titleEn") ?: "",
                authorBn = doc.getString("authorBn") ?: "",
                authorEn = doc.getString("authorEn") ?: "",
                publisher = doc.getString("publisher") ?: "",
                isbn = doc.getString("isbn") ?: "",
                category = BookCategory.fromCode(doc.getString("category")),
                coverImageUrl = doc.getString("coverImageUrl") ?: "",
                publicationYear = doc.getString("publicationYear") ?: "2025",
                totalCopies = doc.getLong("totalCopies")?.toInt() ?: 0,
                availableCopies = doc.getLong("availableCopies")?.toInt() ?: 0,
                shelfNumber = doc.getString("shelfNumber") ?: "",
                location = doc.getString("location") ?: "",
                isArchived = doc.getBoolean("isArchived") ?: false,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

/**
 * Book issue and return transaction record.
 */
@Keep
@IgnoreExtraProperties
data class BookIssueRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "UDB-001",
    val bookId: String = "",
    val bookTitle: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val memberRole: String = "STUDENT", // STUDENT, TEACHER, STAFF
    val issueDate: String = "",
    val dueDate: String = "",
    val returnDate: String = "",
    val status: BookIssueStatus = BookIssueStatus.ISSUED,
    val fineAmount: Double = 0.0,
    val finePaid: Boolean = false,
    val issuedBy: String = "Admin",
    val auditLog: String = "Issued normally",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) : Serializable {
    fun toFirestoreMap(actorUid: String? = null): Map<String, Any> {
        val raw = mapOf(
            "schoolCode" to schoolCode.trim(),
            "bookId" to bookId.trim(),
            "bookTitle" to bookTitle.trim(),
            "memberId" to memberId.trim(),
            "memberName" to memberName.trim(),
            "memberRole" to memberRole.trim(),
            "issueDate" to issueDate.trim(),
            "dueDate" to dueDate.trim(),
            "returnDate" to returnDate.trim(),
            "status" to status.name,
            "fineAmount" to fineAmount,
            "finePaid" to finePaid,
            "issuedBy" to issuedBy.trim(),
            "auditLog" to auditLog.trim(),
            "updatedBy" to actorUid?.takeIf { it.isNotBlank() },
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): BookIssueRecord? {
            if (!doc.exists()) return null
            return BookIssueRecord(
                id = doc.id,
                schoolCode = doc.getString("schoolCode") ?: "UDB-001",
                bookId = doc.getString("bookId") ?: "",
                bookTitle = doc.getString("bookTitle") ?: "",
                memberId = doc.getString("memberId") ?: "",
                memberName = doc.getString("memberName") ?: "",
                memberRole = doc.getString("memberRole") ?: "STUDENT",
                issueDate = doc.getString("issueDate") ?: "",
                dueDate = doc.getString("dueDate") ?: "",
                returnDate = doc.getString("returnDate") ?: "",
                status = BookIssueStatus.fromRaw(doc.getString("status")),
                fineAmount = doc.getDouble("fineAmount") ?: 0.0,
                finePaid = doc.getBoolean("finePaid") ?: false,
                issuedBy = doc.getString("issuedBy") ?: "Admin",
                auditLog = doc.getString("auditLog") ?: "",
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

/**
 * Library member profile.
 */
@Keep
@IgnoreExtraProperties
data class LibraryMember(
    @DocumentId val id: String = "",
    val schoolCode: String = "UDB-001",
    val memberId: String = "",
    val nameBn: String = "",
    val nameEn: String = "",
    val role: String = "STUDENT", // STUDENT, TEACHER, STAFF
    val mobile: String = "",
    val email: String = "",
    val maxAllowedBooks: Int = 3,
    val currentlyIssuedCount: Int = 0,
    @get:PropertyName("isActive")
    @PropertyName("isActive")
    val isActive: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) : Serializable {
    fun toFirestoreMap(actorUid: String? = null): Map<String, Any> {
        val raw = mapOf(
            "schoolCode" to schoolCode.trim(),
            "memberId" to memberId.trim(),
            "nameBn" to nameBn.trim(),
            "nameEn" to nameEn.trim(),
            "role" to role.trim(),
            "mobile" to mobile.trim(),
            "email" to email.trim(),
            "maxAllowedBooks" to maxAllowedBooks,
            "currentlyIssuedCount" to currentlyIssuedCount,
            "isActive" to isActive,
            "updatedBy" to actorUid?.takeIf { it.isNotBlank() },
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): LibraryMember? {
            if (!doc.exists()) return null
            return LibraryMember(
                id = doc.id,
                schoolCode = doc.getString("schoolCode") ?: "UDB-001",
                memberId = doc.getString("memberId") ?: "",
                nameBn = doc.getString("nameBn") ?: "",
                nameEn = doc.getString("nameEn") ?: "",
                role = doc.getString("role") ?: "STUDENT",
                mobile = doc.getString("mobile") ?: "",
                email = doc.getString("email") ?: "",
                maxAllowedBooks = doc.getLong("maxAllowedBooks")?.toInt() ?: 3,
                currentlyIssuedCount = doc.getLong("currentlyIssuedCount")?.toInt() ?: 0,
                isActive = doc.getBoolean("isActive") ?: true,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

/**
 * Library dashboard summary metrics.
 */
data class LibraryDashboardSummary(
    val totalBooks: Int = 0,
    val availableBooks: Int = 0,
    val issuedBooks: Int = 0,
    val pendingReturns: Int = 0,
    val overdueBooks: Int = 0,
    val totalMembers: Int = 0,
    val recentActivities: List<String> = emptyList()
) : Serializable
