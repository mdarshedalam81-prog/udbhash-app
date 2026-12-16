package com.example.model

import androidx.annotation.Keep
import com.example.ui.theme.trStatic
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NoticeCategory(
    val titleBn: String,
    val titleEn: String
) {
    GENERAL("সাধারণ", "General"),
    ACADEMIC("একাডেমিক", "Academic"),
    EXAM("পরীক্ষা", "Examination"),
    EVENT("অনুষ্ঠান ও কার্যক্রম", "Events"),
    HOLIDAY("ছুটি ঘোষণা", "Holiday"),
    ADMINISTRATIVE("প্রশাসনিক", "Administrative"),
    EMERGENCY("জরুরি ঘোষণা", "Emergency");

    companion object {
        fun fromRaw(raw: String?): NoticeCategory =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: GENERAL
    }
}

enum class NoticePriority(
    val titleBn: String,
    val titleEn: String
) {
    NORMAL("সাধারণ", "Normal"),
    IMPORTANT("গুরুত্বপূর্ণ", "Important"),
    URGENT("জরুরি", "Urgent");

    companion object {
        fun fromRaw(raw: String?): NoticePriority =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NORMAL
    }
}

enum class NoticeStatus(
    val titleBn: String,
    val titleEn: String
) {
    PUBLISHED("প্রকাশিত", "Published"),
    ARCHIVED("আর্কাইভড", "Archived");

    companion object {
        fun fromRaw(raw: String?): NoticeStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PUBLISHED
    }
}

enum class AllowedMessagingPairType(
    val titleBn: String,
    val titleEn: String
) {
    TEACHER_GUARDIAN("শিক্ষক ও অভিভাবক", "Teacher & Guardian"),
    ADMIN_TEACHER("অ্যাডমিন ও শিক্ষক", "Admin & Teacher"),
    ADMIN_STAFF("অ্যাডমিন ও স্টাফ", "Admin & Staff");

    companion object {
        fun fromRaw(raw: String?): AllowedMessagingPairType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: TEACHER_GUARDIAN
    }
}

enum class ModerationStatus(
    val titleBn: String,
    val titleEn: String
) {
    NONE("স্বাভাবিক", "Active"),
    REPORTED("রিপোর্টকৃত", "Reported"),
    RESOLVED("সমাধানকৃত", "Resolved"),
    LOCKED("লক করা হয়েছে", "Locked");

    companion object {
        fun fromRaw(raw: String?): ModerationStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NONE
    }
}

enum class CommunicationEventType(
    val titleBn: String,
    val titleEn: String,
    val filterCategory: NotificationCenterFilter
) {
    NEW_NOTICE("নতুন নোটিশ", "New Notice", NotificationCenterFilter.NOTICE),
    URGENT_ANNOUNCEMENT("জরুরি ঘোষণা", "Urgent Announcement", NotificationCenterFilter.URGENT),
    EXAM_SCHEDULE("পরীক্ষার সময়সূচি", "Exam Schedule", NotificationCenterFilter.EXAM),
    ROUTINE_CHANGE("রুটিন পরিবর্তন", "Routine Change", NotificationCenterFilter.ROUTINE),
    HOMEWORK_ASSIGNMENT("নতুন বাড়ির কাজ", "Homework Assignment", NotificationCenterFilter.HOMEWORK),
    HOMEWORK_DEADLINE("জমাদানের শেষ সময়", "Homework Deadline", NotificationCenterFilter.HOMEWORK),
    RESULT_PUBLICATION("ফলাফল প্রকাশ", "Result Publication", NotificationCenterFilter.EXAM),
    ATTENDANCE_UPDATE("উপস্থিতি তথ্য", "Attendance Update", NotificationCenterFilter.ATTENDANCE),
    DIRECT_MESSAGE("সরাসরি বার্তা", "Direct Message", NotificationCenterFilter.MESSAGE);

    companion object {
        fun fromRaw(raw: String?): CommunicationEventType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NEW_NOTICE
    }
}

enum class NotificationCenterFilter(
    val titleBn: String,
    val titleEn: String
) {
    ALL("সকল", "All"),
    URGENT("জরুরি", "Urgent"),
    NOTICE("নোটিশ", "Notices"),
    MESSAGE("বার্তা", "Messages"),
    EXAM("পরীক্ষা ও ফল", "Exams"),
    ROUTINE("রুটিন ও ক্যালেন্ডার", "Routine"),
    HOMEWORK("বাড়ির কাজ", "Homework"),
    ATTENDANCE("উপস্থিতি", "Attendance")
}

@Keep
@IgnoreExtraProperties
data class CommunicationAttachment(
    val fileName: String = "",
    val mimeType: String = "",
    val sizeBytes: Long = 0L,
    val storagePath: String = "",
    val uploadedByUid: String = "",
    val localUriString: String = ""
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "fileName" to fileName.trim(),
        "mimeType" to mimeType.trim(),
        "sizeBytes" to sizeBytes,
        "storagePath" to storagePath.trim(),
        "uploadedByUid" to uploadedByUid.trim()
    )

    val isImage: Boolean
        get() = mimeType.startsWith("image/", ignoreCase = true)

    val isPdf: Boolean
        get() = mimeType.equals("application/pdf", ignoreCase = true) ||
            fileName.endsWith(".pdf", ignoreCase = true)

    val formattedSize: String
        get() = when {
            sizeBytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", sizeBytes / (1024f * 1024f))
            sizeBytes >= 1024L -> "${sizeBytes / 1024L} KB"
            else -> "$sizeBytes B"
        }
}

@Keep
@IgnoreExtraProperties
data class SchoolNoticeBoardRecord(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = NoticeCategory.GENERAL.name,
    val priority: String = NoticePriority.NORMAL.name,
    val schoolCode: String = "",
    @get:PropertyName("isSystemWide")
    @PropertyName("isSystemWide")
    val isSystemWide: Boolean = false,
    val targetRoles: List<String> = emptyList(),
    val targetClassNames: List<String> = emptyList(),
    val targetSectionNames: List<String> = emptyList(),
    val publishedDate: String = "",
    val expiryDate: String? = null,
    val status: String = NoticeStatus.PUBLISHED.name,
    val attachments: List<CommunicationAttachment> = emptyList(),
    val publisherUid: String = "",
    val publisherName: String = "",
    val publisherRole: String = "",
    val createdBy: String = "",
    val modifiedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedCategory: NoticeCategory
        get() = NoticeCategory.fromRaw(category)

    val resolvedPriority: NoticePriority
        get() = NoticePriority.fromRaw(priority)

    val resolvedStatus: NoticeStatus
        get() = NoticeStatus.fromRaw(status)

    fun isExpired(todayIso: String = NoticeExpiryHelper.todayIsoDate()): Boolean =
        NoticeExpiryHelper.isNoticeExpired(expiryDate, todayIso)

    fun isArchivedOrExpired(todayIso: String = NoticeExpiryHelper.todayIsoDate()): Boolean =
        resolvedStatus == NoticeStatus.ARCHIVED || isExpired(todayIso)

    fun toCreateMap(actorUid: String): Map<String, Any> {
        val raw = mapOf(
            "title" to title.trim(),
            "description" to description.trim(),
            "category" to resolvedCategory.name,
            "priority" to resolvedPriority.name,
            "schoolCode" to if (isSystemWide) "SYSTEM_WIDE" else schoolCode.trim(),
            "isSystemWide" to isSystemWide,
            "targetRoles" to targetRoles.map { it.trim().uppercase(Locale.US) }.distinct(),
            "targetClassNames" to targetClassNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            "targetSectionNames" to targetSectionNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            "publishedDate" to publishedDate.trim().ifBlank { NoticeExpiryHelper.todayIsoDate() },
            "expiryDate" to expiryDate?.trim()?.takeIf { it.isNotEmpty() },
            "status" to resolvedStatus.name,
            "attachments" to attachments.map { it.toFirestoreMap() },
            "publisherUid" to publisherUid.ifBlank { actorUid },
            "publisherName" to publisherName.trim().ifBlank { trStatic("প্রশাসন", "Administration") },
            "publisherRole" to publisherRole.trim().ifBlank { UserRole.ADMIN.name },
            "createdBy" to actorUid,
            "modifiedBy" to actorUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    fun toUpdateMap(actorUid: String): Map<String, Any> {
        val raw = mapOf(
            "title" to title.trim(),
            "description" to description.trim(),
            "category" to resolvedCategory.name,
            "priority" to resolvedPriority.name,
            "schoolCode" to if (isSystemWide) "SYSTEM_WIDE" else schoolCode.trim(),
            "isSystemWide" to isSystemWide,
            "targetRoles" to targetRoles.map { it.trim().uppercase(Locale.US) }.distinct(),
            "targetClassNames" to targetClassNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            "targetSectionNames" to targetSectionNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            "publishedDate" to publishedDate.trim().ifBlank { NoticeExpiryHelper.todayIsoDate() },
            "expiryDate" to expiryDate?.trim()?.takeIf { it.isNotEmpty() },
            "status" to resolvedStatus.name,
            "attachments" to attachments.map { it.toFirestoreMap() },
            "publisherUid" to publisherUid,
            "publisherName" to publisherName.trim().ifBlank { trStatic("প্রশাসন", "Administration") },
            "publisherRole" to publisherRole,
            "createdBy" to createdBy,
            "modifiedBy" to actorUid,
            "createdAt" to (createdAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class CommunicationDirectoryEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val schoolCode: String = "",
    val displayName: String = "",
    val role: String = "",
    val contextLabel: String = "",
    val assignedClassesList: List<String> = emptyList(),
    val linkedClassesList: List<String> = emptyList(),
    @get:PropertyName("isMessagingEnabled")
    @PropertyName("isMessagingEnabled")
    val isMessagingEnabled: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedRole: UserRole
        get() = UserRole.fromRaw(role)

    // Privacy-by-design: never stores mobileNumber, email, or phone.
    fun toUpsertMap(): Map<String, Any> = mapOf(
        "uid" to uid.trim(),
        "schoolCode" to schoolCode.trim(),
        "displayName" to displayName.trim(),
        "role" to role.trim(),
        "contextLabel" to contextLabel.trim().take(160),
        "assignedClassesList" to assignedClassesList.map { it.trim() }.filter { it.isNotEmpty() }.take(20),
        "linkedClassesList" to linkedClassesList.map { it.trim() }.filter { it.isNotEmpty() }.take(20),
        "isMessagingEnabled" to isMessagingEnabled,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ConversationThreadRecord(
    @DocumentId val id: String = "",
    val schoolCode: String = "",
    val allowedPairType: String = AllowedMessagingPairType.TEACHER_GUARDIAN.name,
    val participantUids: List<String> = emptyList(),
    val participantRoles: Map<String, String> = emptyMap(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantContexts: Map<String, String> = emptyMap(),
    val lastMessagePreview: String = "",
    val lastMessageSenderUid: String = "",
    val lastMessageTimeText: String = "",
    val unreadCounts: Map<String, Long> = emptyMap(),
    val blockedByUids: List<String> = emptyList(),
    val reportedByUids: List<String> = emptyList(),
    val reportReason: String = "",
    val moderationStatus: String = ModerationStatus.NONE.name,
    val moderationNote: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedPairType: AllowedMessagingPairType
        get() = AllowedMessagingPairType.fromRaw(allowedPairType)

    val resolvedModerationStatus: ModerationStatus
        get() = ModerationStatus.fromRaw(moderationStatus)

    val isBlocked: Boolean
        get() = blockedByUids.isNotEmpty()

    val isLocked: Boolean
        get() = resolvedModerationStatus == ModerationStatus.LOCKED

    fun isBlockedBy(uid: String): Boolean = uid in blockedByUids

    fun otherParticipantUid(myUid: String): String =
        participantUids.firstOrNull { it != myUid } ?: participantUids.firstOrNull().orEmpty()

    fun otherParticipantName(myUid: String): String {
        val other = otherParticipantUid(myUid)
        return participantNames[other].orEmpty().ifBlank { trStatic("বিদ্যালয় সদস্য", "School Member") }
    }

    fun otherParticipantRole(myUid: String): UserRole {
        val other = otherParticipantUid(myUid)
        return UserRole.fromRaw(participantRoles[other])
    }

    fun otherParticipantContext(myUid: String): String {
        val other = otherParticipantUid(myUid)
        return participantContexts[other].orEmpty()
    }

    fun unreadCountFor(myUid: String): Long = unreadCounts[myUid] ?: 0L

    fun toCreateMap(creatorUid: String): Map<String, Any> = mapOf(
        "schoolCode" to schoolCode.trim(),
        "allowedPairType" to resolvedPairType.name,
        "participantUids" to participantUids,
        "participantRoles" to participantRoles,
        "participantNames" to participantNames,
        "participantContexts" to participantContexts,
        "lastMessagePreview" to lastMessagePreview.take(400),
        "lastMessageSenderUid" to lastMessageSenderUid,
        "lastMessageTimeText" to lastMessageTimeText,
        "unreadCounts" to unreadCounts,
        "blockedByUids" to emptyList<String>(),
        "reportedByUids" to emptyList<String>(),
        "reportReason" to "",
        "moderationStatus" to ModerationStatus.NONE.name,
        "moderationNote" to "",
        "createdBy" to creatorUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class DirectMessageRecord(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val schoolCode: String = "",
    val participantUids: List<String> = emptyList(),
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val bodyText: String = "",
    val attachments: List<CommunicationAttachment> = emptyList(),
    val readByUids: List<String> = emptyList(),
    val sentTimeText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isReadBy(uid: String): Boolean = uid in readByUids

    fun toCreateMap(): Map<String, Any> = mapOf(
        "threadId" to threadId.trim(),
        "schoolCode" to schoolCode.trim(),
        "participantUids" to participantUids,
        "senderUid" to senderUid.trim(),
        "senderName" to senderName.trim().ifBlank { trStatic("সদস্য", "Member") },
        "senderRole" to senderRole.trim(),
        "bodyText" to bodyText.trim(),
        "attachments" to attachments.map { it.toFirestoreMap() },
        "readByUids" to listOf(senderUid.trim()),
        "sentTimeText" to sentTimeText.ifBlank { NoticeExpiryHelper.currentTimeLabel() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ModerationReportRecord(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val schoolCode: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val reportedUid: String = "",
    val reportedName: String = "",
    val reason: String = "",
    val excerpt: String = "",
    val status: String = "OPEN",
    val resolutionNote: String = "",
    val resolvedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "threadId" to threadId,
        "schoolCode" to schoolCode,
        "reporterUid" to reporterUid,
        "reporterName" to reporterName,
        "reportedUid" to reportedUid,
        "reportedName" to reportedName,
        "reason" to reason.trim(),
        "excerpt" to excerpt.take(400),
        "status" to "OPEN",
        "resolutionNote" to "",
        "resolvedByUid" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CommunicationAuditLog(
    @DocumentId val id: String = "",
    val actionType: String = "",
    val entityId: String = "",
    val schoolCode: String = "",
    val summary: String = "",
    val actorUid: String = "",
    val actorRole: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "actionType" to actionType.trim(),
        "entityId" to entityId.trim(),
        "schoolCode" to schoolCode.trim().ifBlank { "UD-101" },
        "summary" to summary.trim().take(400),
        "actorUid" to actorUid.trim(),
        "actorRole" to actorRole.trim(),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CommunicationNotificationRecord(
    @DocumentId val id: String = "",
    val dedupeKey: String = "",
    val eventType: String = CommunicationEventType.NEW_NOTICE.name,
    val priority: String = NoticePriority.NORMAL.name,
    val schoolCode: String = "",
    val title: String = "",
    val message: String = "",
    val targetRoles: List<String> = emptyList(),
    val targetUserIds: List<String> = emptyList(),
    val targetClassName: String = "",
    val targetSectionName: String = "",
    val deepLinkRoute: String = "",
    val relatedEntityId: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolvedEventType: CommunicationEventType
        get() = CommunicationEventType.fromRaw(eventType)

    val resolvedPriority: NoticePriority
        get() = NoticePriority.fromRaw(priority)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "dedupeKey" to dedupeKey.trim(),
        "eventType" to resolvedEventType.name,
        "priority" to resolvedPriority.name,
        "schoolCode" to schoolCode.trim().ifBlank { "SYSTEM_WIDE" },
        "title" to title.trim().take(200),
        "message" to message.trim().take(500),
        "targetRoles" to targetRoles.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        "targetUserIds" to targetUserIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
        "targetClassName" to targetClassName.trim().take(60),
        "targetSectionName" to targetSectionName.trim().take(40),
        "deepLinkRoute" to deepLinkRoute.trim().ifBlank { "notifications" },
        "relatedEntityId" to relatedEntityId.trim().take(128),
        "createdBy" to createdBy.trim(),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class NotificationPreferencesState(
    val userId: String = "",
    val pushEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val urgentOnlyBypass: Boolean = true,
    val noticeAlerts: Boolean = true,
    val examAlerts: Boolean = true,
    val routineAlerts: Boolean = true,
    val homeworkAlerts: Boolean = true,
    val attendanceAlerts: Boolean = true,
    val messageAlerts: Boolean = true
) {
    fun isEventAllowed(eventType: CommunicationEventType, priority: NoticePriority): Boolean {
        if (!pushEnabled) {
            return urgentOnlyBypass && priority == NoticePriority.URGENT
        }
        return when (eventType) {
            CommunicationEventType.URGENT_ANNOUNCEMENT -> true
            CommunicationEventType.NEW_NOTICE -> noticeAlerts || (urgentOnlyBypass && priority == NoticePriority.URGENT)
            CommunicationEventType.EXAM_SCHEDULE,
            CommunicationEventType.RESULT_PUBLICATION -> examAlerts
            CommunicationEventType.ROUTINE_CHANGE -> routineAlerts
            CommunicationEventType.HOMEWORK_ASSIGNMENT,
            CommunicationEventType.HOMEWORK_DEADLINE -> homeworkAlerts
            CommunicationEventType.ATTENDANCE_UPDATE -> attendanceAlerts
            CommunicationEventType.DIRECT_MESSAGE -> messageAlerts
        }
    }

    fun toFirestoreMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "pushEnabled" to pushEnabled,
        "soundEnabled" to soundEnabled,
        "urgentOnlyBypass" to urgentOnlyBypass,
        "noticeAlerts" to noticeAlerts,
        "examAlerts" to examAlerts,
        "routineAlerts" to routineAlerts,
        "homeworkAlerts" to homeworkAlerts,
        "attendanceAlerts" to attendanceAlerts,
        "messageAlerts" to messageAlerts,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

data class UnifiedNotificationItem(
    val dedupeKey: String,
    val category: NotificationCenterFilter,
    val eventType: CommunicationEventType,
    val priority: NoticePriority,
    val title: String,
    val message: String,
    val timeLabel: String,
    val timestampMillis: Long,
    val deepLinkRoute: String,
    val relatedEntityId: String = "",
    val sourceTagBn: String,
    val isRead: Boolean,
    val sourceTagEn: String = ""
)

data class CommunicationDeepLink(
    val route: String = "",
    val noticeId: String = "",
    val threadId: String = ""
)

object CommunicationIdFactory {
    private fun sanitize(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").replace(Regex("_+"), "_").trim('_')

    fun noticeId(schoolCode: String, seed: String = "${System.currentTimeMillis()}"): String =
        "nt_${sanitize(schoolCode)}_${sanitize(seed)}".take(120)

    fun threadId(uidA: String, uidB: String): String {
        val sorted = listOf(sanitize(uidA), sanitize(uidB)).sorted()
        return "thr_${sorted[0]}_${sorted[1]}".take(120)
    }

    fun messageId(seed: String = "${System.currentTimeMillis()}"): String =
        "msg_${sanitize(seed)}".take(120)

    fun reportId(threadId: String, reporterUid: String): String =
        "rep_${sanitize(threadId)}_${sanitize(reporterUid)}_${System.currentTimeMillis() % 100000}".take(120)

    fun auditId(prefix: String, entityId: String): String =
        "aud_${sanitize(prefix)}_${sanitize(entityId)}_${System.currentTimeMillis() % 100000}".take(120)

    fun notificationStateKey(dedupeKey: String): String =
        "st_${sanitize(dedupeKey)}".take(120).ifBlank { "st_default" }

    fun fcmTokenDocId(token: String): String =
        "fcm_${Integer.toHexString(token.hashCode())}".take(64)

    fun notificationDocId(dedupeKey: String): String =
        "cntf_${sanitize(dedupeKey)}".take(120)
}

object AuthorizedMessagingPolicy {
    private val leadershipRoles = setOf(UserRole.ADMIN, UserRole.HEAD_TEACHER)
    private val teacherRoles = setOf(UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER)

    fun resolveAllowedPairType(senderRole: UserRole, peerRole: UserRole): AllowedMessagingPairType? {
        if (senderRole == UserRole.EDUCATION_ENTHUSIAST || peerRole == UserRole.EDUCATION_ENTHUSIAST) {
            return null
        }
        val isSenderLeader = senderRole in leadershipRoles
        val isPeerLeader = peerRole in leadershipRoles

        return when {
            ((senderRole in teacherRoles || isSenderLeader) && peerRole == UserRole.GUARDIAN) ||
                (senderRole == UserRole.GUARDIAN && (peerRole in teacherRoles || isPeerLeader)) ->
                AllowedMessagingPairType.TEACHER_GUARDIAN

            (isSenderLeader && peerRole in teacherRoles) ||
                (senderRole in teacherRoles && isPeerLeader) ||
                (isSenderLeader && isPeerLeader) ->
                AllowedMessagingPairType.ADMIN_TEACHER

            (isSenderLeader && (peerRole == UserRole.STAFF || peerRole == UserRole.SMC_MEMBER)) ||
                ((senderRole == UserRole.STAFF || senderRole == UserRole.SMC_MEMBER) && isPeerLeader) ->
                AllowedMessagingPairType.ADMIN_STAFF

            else -> null
        }
    }

    fun canCommunicate(
        senderRole: UserRole,
        senderSchool: String,
        peerRole: UserRole,
        peerSchool: String
    ): Boolean {
        if (senderRole == UserRole.EDUCATION_ENTHUSIAST || peerRole == UserRole.EDUCATION_ENTHUSIAST) return false
        val pair = resolveAllowedPairType(senderRole, peerRole) ?: return false
        val cleanSenderSchool = senderSchool.trim()
        val cleanPeerSchool = peerSchool.trim()
        if (senderRole != UserRole.ADMIN && peerRole != UserRole.ADMIN &&
            cleanSenderSchool.isNotBlank() && cleanPeerSchool.isNotBlank() &&
            !cleanSenderSchool.equals(cleanPeerSchool, ignoreCase = true)
        ) {
            return false
        }
        return pair in AllowedMessagingPairType.entries
    }

    fun targetableRolesForSearch(myRole: UserRole): List<UserRole> = when (myRole) {
        UserRole.ADMIN -> listOf(
            UserRole.HEAD_TEACHER,
            UserRole.CLASS_TEACHER,
            UserRole.SUBJECT_TEACHER,
            UserRole.STAFF,
            UserRole.SMC_MEMBER,
            UserRole.GUARDIAN
        )
        UserRole.HEAD_TEACHER -> listOf(
            UserRole.ADMIN,
            UserRole.CLASS_TEACHER,
            UserRole.SUBJECT_TEACHER,
            UserRole.STAFF,
            UserRole.SMC_MEMBER,
            UserRole.GUARDIAN
        )
        UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> listOf(
            UserRole.GUARDIAN,
            UserRole.HEAD_TEACHER,
            UserRole.ADMIN
        )
        UserRole.GUARDIAN -> listOf(
            UserRole.CLASS_TEACHER,
            UserRole.SUBJECT_TEACHER,
            UserRole.HEAD_TEACHER,
            UserRole.ADMIN
        )
        UserRole.STAFF, UserRole.SMC_MEMBER -> listOf(
            UserRole.HEAD_TEACHER,
            UserRole.ADMIN
        )
        UserRole.EDUCATION_ENTHUSIAST -> emptyList()
    }
}

object CommunicationAttachmentValidator {
    const val MAX_ATTACHMENT_BYTES: Long = 10L * 1024L * 1024L

    private val allowedMimeTypes = setOf(
        "application/pdf",
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "text/plain"
    )

    private val allowedExtensions = setOf("pdf", "jpg", "jpeg", "png", "webp", "doc", "docx", "txt")

    fun normalizeMimeType(rawMime: String?, fileName: String): String {
        val clean = rawMime?.trim()?.lowercase(Locale.US).orEmpty()
        if (clean == "image/jpg") return "image/jpeg"
        if (clean.isNotBlank() && clean != "application/octet-stream") return clean
        return when (fileName.substringAfterLast('.', "").lowercase(Locale.US)) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "txt" -> "text/plain"
            else -> clean.ifBlank { "application/octet-stream" }
        }
    }

    fun validateFile(fileName: String, mimeType: String, sizeBytes: Long): String? {
        if (fileName.isBlank()) return trStatic("ফাইলের নাম সঠিক নয়।", "Invalid file name.")
        if (sizeBytes <= 0L) return trStatic("ফাইলটি খালি অথবা পড়া যাচ্ছে না।", "File is empty or unreadable.")
        if (sizeBytes > MAX_ATTACHMENT_BYTES) return trStatic("সর্বোচ্চ ১০ মেগাবাইট আকারের ফাইল সংযুক্ত করা যাবে।", "Maximum attachment size is 10 MB.")
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        val normalized = normalizeMimeType(mimeType, fileName)
        if (normalized !in allowedMimeTypes && ext !in allowedExtensions) {
            return trStatic(
                "শুধুমাত্র পিডিএফ, ছবি (জেপিজি/পিএনজি/ওয়েবপি) এবং ডকুমেন্ট ফাইল সমর্থিত।",
                "Only PDF, image (JPG/PNG/WEBP), and document (DOC/DOCX/TXT) files are supported."
            )
        }
        return null
    }
}

object NoticeExpiryHelper {
    fun todayIsoDate(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun currentTimeLabel(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("hh:mm a", Locale.US).format(Date(nowMillis))

    fun isNoticeExpired(expiryDate: String?, referenceIso: String = todayIsoDate()): Boolean {
        val cleanExpiry = expiryDate?.trim().orEmpty()
        if (cleanExpiry.isBlank()) return false
        return cleanExpiry < referenceIso
    }

    fun isNoticeVisibleToUser(
        notice: SchoolNoticeBoardRecord,
        profile: SchoolUserProfile?,
        linkedClasses: List<String> = emptyList()
    ): Boolean {
        val role = profile?.resolvedRole ?: return false
        if (role == UserRole.ADMIN) return true
        val mySchool = profile.schoolCode.trim()
        val schoolMatches = notice.isSystemWide || notice.schoolCode.equals(mySchool, ignoreCase = true)
        if (!schoolMatches && role != UserRole.EDUCATION_ENTHUSIAST) return false
        if (notice.publisherUid == profile.userId) return true
        if (role == UserRole.HEAD_TEACHER) return true
        if (notice.resolvedStatus != NoticeStatus.PUBLISHED) return false
        val matchesRoleOrPublic = role.name in notice.targetRoles ||
            (role == UserRole.EDUCATION_ENTHUSIAST && notice.isSystemWide)
        if (!matchesRoleOrPublic) return false

        val targetClasses = notice.targetClassNames.map { it.trim() }.filter { it.isNotEmpty() }
        if (targetClasses.isEmpty()) return true
        if (role == UserRole.CLASS_TEACHER || role == UserRole.SUBJECT_TEACHER) {
            val myClasses = profile.resolvedAssignedClasses
            return myClasses.isEmpty() || targetClasses.any { cls -> myClasses.any { it.equals(cls, ignoreCase = true) } }
        }
        if (role == UserRole.GUARDIAN) {
            return linkedClasses.isEmpty() || targetClasses.any { cls -> linkedClasses.any { it.equals(cls, ignoreCase = true) } }
        }
        return true
    }

    fun noticeRouteForRole(role: UserRole): String = when (role) {
        UserRole.ADMIN -> "adm_notices"
        UserRole.HEAD_TEACHER -> "ht_notices"
        UserRole.CLASS_TEACHER -> "ct_notices"
        UserRole.SUBJECT_TEACHER -> "st_notices"
        UserRole.STAFF -> "stf_notices"
        UserRole.SMC_MEMBER -> "smc_notices"
        UserRole.GUARDIAN -> "gua_notices"
        UserRole.EDUCATION_ENTHUSIAST -> "pub_notices"
    }

    fun defaultRouteForEvent(role: UserRole, eventType: CommunicationEventType): String = when (eventType) {
        CommunicationEventType.DIRECT_MESSAGE -> if (role == UserRole.EDUCATION_ENTHUSIAST) noticeRouteForRole(role) else "messages"
        CommunicationEventType.NEW_NOTICE, CommunicationEventType.URGENT_ANNOUNCEMENT -> noticeRouteForRole(role)
        CommunicationEventType.EXAM_SCHEDULE, CommunicationEventType.RESULT_PUBLICATION -> when (role) {
            UserRole.ADMIN -> "adm_exams"
            UserRole.HEAD_TEACHER -> "ht_exams"
            UserRole.CLASS_TEACHER -> "ct_performance"
            UserRole.SUBJECT_TEACHER -> "st_marks"
            UserRole.GUARDIAN -> "gua_results"
            UserRole.SMC_MEMBER -> "smc_reports"
            UserRole.STAFF -> "notifications"
            UserRole.EDUCATION_ENTHUSIAST -> "pub_notices"
        }
        CommunicationEventType.ROUTINE_CHANGE -> when (role) {
            UserRole.ADMIN -> "adm_routine"
            UserRole.HEAD_TEACHER -> "ht_routine"
            UserRole.CLASS_TEACHER -> "ct_routine"
            UserRole.SUBJECT_TEACHER -> "st_routine"
            UserRole.STAFF -> "stf_schedule"
            UserRole.GUARDIAN -> "gua_children_routine"
            UserRole.SMC_MEMBER -> "smc_overview"
            UserRole.EDUCATION_ENTHUSIAST -> "pub_calendar"
        }
        CommunicationEventType.HOMEWORK_ASSIGNMENT, CommunicationEventType.HOMEWORK_DEADLINE -> when (role) {
            UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.STAFF, UserRole.SMC_MEMBER -> "notifications"
            UserRole.CLASS_TEACHER -> "ct_homework"
            UserRole.SUBJECT_TEACHER -> "st_homework"
            UserRole.GUARDIAN -> "gua_homework"
            UserRole.EDUCATION_ENTHUSIAST -> "pub_notices"
        }
        CommunicationEventType.ATTENDANCE_UPDATE -> when (role) {
            UserRole.ADMIN -> "adm_attendance"
            UserRole.HEAD_TEACHER -> "ht_attendance"
            UserRole.CLASS_TEACHER -> "ct_attendance"
            UserRole.SUBJECT_TEACHER -> "st_attendance"
            UserRole.STAFF -> "stf_attendance"
            UserRole.GUARDIAN -> "gua_attendance"
            UserRole.SMC_MEMBER -> "smc_reports"
            UserRole.EDUCATION_ENTHUSIAST -> "pub_notices"
        }
    }
}
