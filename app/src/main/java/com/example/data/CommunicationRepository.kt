package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.AttendanceNotificationRecord
import com.example.model.AuthorizedMessagingPolicy
import com.example.model.CommunicationAuditLog
import com.example.model.CommunicationDirectoryEntry
import com.example.model.CommunicationEventType
import com.example.model.CommunicationIdFactory
import com.example.model.CommunicationNotificationRecord
import com.example.model.ConversationThreadRecord
import com.example.model.DirectMessageRecord
import com.example.model.ExamNotificationRecord
import com.example.model.HomeworkNotificationRecord
import com.example.model.ModerationReportRecord
import com.example.model.ModerationStatus
import com.example.model.NoticeExpiryHelper
import com.example.model.NoticePriority
import com.example.model.NoticeStatus
import com.example.model.NotificationPreferencesState
import com.example.model.RoutineCalendarNotification
import com.example.model.SchoolNoticeBoardRecord
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.trStatic
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "udbhash_notification_prefs"
)

interface NotificationPreferencesRepository {
    val preferencesFlow: Flow<NotificationPreferencesState>
    suspend fun updatePreferences(state: NotificationPreferencesState)
}

class DataStoreNotificationPreferencesRepository(
    private val context: Context
) : NotificationPreferencesRepository {

    override val preferencesFlow: Flow<NotificationPreferencesState> =
        context.notificationDataStore.data.map { prefs ->
            NotificationPreferencesState(
                pushEnabled = prefs[KEY_PUSH_ENABLED] ?: true,
                soundEnabled = prefs[KEY_SOUND_ENABLED] ?: true,
                urgentOnlyBypass = prefs[KEY_URGENT_BYPASS] ?: true,
                noticeAlerts = prefs[KEY_NOTICE_ALERTS] ?: true,
                examAlerts = prefs[KEY_EXAM_ALERTS] ?: true,
                routineAlerts = prefs[KEY_ROUTINE_ALERTS] ?: true,
                homeworkAlerts = prefs[KEY_HOMEWORK_ALERTS] ?: true,
                attendanceAlerts = prefs[KEY_ATTENDANCE_ALERTS] ?: true,
                messageAlerts = prefs[KEY_MESSAGE_ALERTS] ?: true
            )
        }

    override suspend fun updatePreferences(state: NotificationPreferencesState) {
        context.notificationDataStore.edit { prefs ->
            prefs[KEY_PUSH_ENABLED] = state.pushEnabled
            prefs[KEY_SOUND_ENABLED] = state.soundEnabled
            prefs[KEY_URGENT_BYPASS] = state.urgentOnlyBypass
            prefs[KEY_NOTICE_ALERTS] = state.noticeAlerts
            prefs[KEY_EXAM_ALERTS] = state.examAlerts
            prefs[KEY_ROUTINE_ALERTS] = state.routineAlerts
            prefs[KEY_HOMEWORK_ALERTS] = state.homeworkAlerts
            prefs[KEY_ATTENDANCE_ALERTS] = state.attendanceAlerts
            prefs[KEY_MESSAGE_ALERTS] = state.messageAlerts
        }
    }

    private companion object {
        val KEY_PUSH_ENABLED = booleanPreferencesKey("push_enabled")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_URGENT_BYPASS = booleanPreferencesKey("urgent_only_bypass")
        val KEY_NOTICE_ALERTS = booleanPreferencesKey("notice_alerts")
        val KEY_EXAM_ALERTS = booleanPreferencesKey("exam_alerts")
        val KEY_ROUTINE_ALERTS = booleanPreferencesKey("routine_alerts")
        val KEY_HOMEWORK_ALERTS = booleanPreferencesKey("homework_alerts")
        val KEY_ATTENDANCE_ALERTS = booleanPreferencesKey("attendance_alerts")
        val KEY_MESSAGE_ALERTS = booleanPreferencesKey("message_alerts")
    }
}

data class PaginatedNoticesResult(
    val items: List<SchoolNoticeBoardRecord> = emptyList(),
    val nextCursor: DocumentSnapshot? = null,
    val hasMore: Boolean = false
)

data class PaginatedMessagesResult(
    val items: List<DirectMessageRecord> = emptyList(),
    val nextCursor: DocumentSnapshot? = null,
    val hasMore: Boolean = false
)

interface CommunicationRepository {
    fun observeSchoolNotices(profile: SchoolUserProfile?): Flow<List<SchoolNoticeBoardRecord>>
    suspend fun fetchNoticesPage(
        profile: SchoolUserProfile?,
        pageSize: Long = 20L,
        cursor: DocumentSnapshot? = null
    ): Result<PaginatedNoticesResult>

    suspend fun publishNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile,
        existingId: String? = null
    ): Result<String>

    suspend fun archiveNotice(notice: SchoolNoticeBoardRecord, actorProfile: SchoolUserProfile): Result<Unit>
    suspend fun deleteNotice(notice: SchoolNoticeBoardRecord, actorProfile: SchoolUserProfile): Result<Unit>

    suspend fun syncOwnDirectoryEntry(
        profile: SchoolUserProfile,
        contextLabel: String,
        linkedClasses: List<String> = emptyList()
    ): Result<Unit>

    fun observeDirectoryPeers(profile: SchoolUserProfile?): Flow<List<CommunicationDirectoryEntry>>
    fun observeMyConversations(uid: String): Flow<List<ConversationThreadRecord>>
    fun observeModerationConversations(schoolCode: String, isSuperAdmin: Boolean): Flow<List<ConversationThreadRecord>>
    fun observeModerationReports(schoolCode: String, isSuperAdmin: Boolean): Flow<List<ModerationReportRecord>>

    suspend fun openOrCreateConversation(
        myProfile: SchoolUserProfile,
        peerEntry: CommunicationDirectoryEntry
    ): Result<ConversationThreadRecord>

    fun observeThreadMessages(threadId: String, limit: Long = 40L): Flow<List<DirectMessageRecord>>
    suspend fun loadOlderMessages(
        threadId: String,
        cursor: DocumentSnapshot?,
        pageSize: Long = 25L
    ): Result<PaginatedMessagesResult>

    suspend fun sendMessage(
        thread: ConversationThreadRecord,
        senderProfile: SchoolUserProfile,
        bodyText: String,
        attachments: List<com.example.model.CommunicationAttachment>
    ): Result<Unit>

    suspend fun markThreadAsRead(
        thread: ConversationThreadRecord,
        myUid: String,
        messages: List<DirectMessageRecord>
    ): Result<Unit>

    suspend fun toggleBlockThread(
        thread: ConversationThreadRecord,
        myUid: String,
        block: Boolean
    ): Result<Unit>

    suspend fun reportThread(
        thread: ConversationThreadRecord,
        reporterProfile: SchoolUserProfile,
        reason: String,
        excerpt: String
    ): Result<Unit>

    suspend fun resolveModeration(
        thread: ConversationThreadRecord,
        reportId: String?,
        newStatus: ModerationStatus,
        resolutionNote: String,
        adminProfile: SchoolUserProfile
    ): Result<Unit>

    fun observeCommunicationNotifications(profile: SchoolUserProfile?): Flow<List<CommunicationNotificationRecord>>
    fun observeRoutineNotifications(profile: SchoolUserProfile?): Flow<List<RoutineCalendarNotification>>
    fun observeAttendanceNotifications(profile: SchoolUserProfile?): Flow<List<AttendanceNotificationRecord>>
    fun observeExamNotifications(profile: SchoolUserProfile?): Flow<List<ExamNotificationRecord>>
    fun observeHomeworkNotifications(profile: SchoolUserProfile?): Flow<List<HomeworkNotificationRecord>>
    fun observeNotificationReadStates(uid: String): Flow<Map<String, Boolean>>

    suspend fun setNotificationReadState(uid: String, dedupeKey: String, isRead: Boolean): Result<Unit>
    suspend fun markAllNotificationsRead(uid: String, dedupeKeys: List<String>): Result<Unit>
    suspend fun syncNotificationPreferencesToCloud(uid: String, prefs: NotificationPreferencesState): Result<Unit>
    suspend fun syncFcmToken(token: String): Result<Unit>
}

class FirebaseCommunicationRepository(
    context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )
) : CommunicationRepository {

    private val noticesCol = firestore.collection("school_notices")
    private val directoryCol = firestore.collection("communication_directory")
    private val conversationsCol = firestore.collection("conversations")
    private val reportsCol = firestore.collection("communication_reports")
    private val auditCol = firestore.collection("communication_audit_logs")
    private val commNotificationsCol = firestore.collection("communication_notifications")
    private val routineNotificationsCol = firestore.collection("routine_notifications")
    private val attendanceNotificationsCol = firestore.collection("attendance_notifications")
    private val examNotificationsCol = firestore.collection("exam_notifications")
    private val homeworkNotificationsCol = firestore.collection("homework_notifications")
    private val usersCol = firestore.collection("users")

    override fun observeSchoolNotices(profile: SchoolUserProfile?): Flow<List<SchoolNoticeBoardRecord>> {
        val role = profile?.resolvedRole ?: return flowOf(emptyList())
        return callbackFlow {
            val baseQuery: Query = when (role) {
                UserRole.ADMIN -> noticesCol
                UserRole.HEAD_TEACHER -> noticesCol.whereEqualTo("schoolCode", profile.schoolCode.trim())
                else -> noticesCol.whereArrayContains("targetRoles", role.name)
            }
            val sub = baseQuery.limit(100).addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "school_notices")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val docs = snap?.toObjects(SchoolNoticeBoardRecord::class.java).orEmpty()
                    .filter { notice ->
                        role == UserRole.ADMIN ||
                            role == UserRole.EDUCATION_ENTHUSIAST ||
                            notice.isSystemWide ||
                            notice.schoolCode.equals(profile.schoolCode.trim(), ignoreCase = true)
                    }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                trySend(docs)
            }
            awaitClose { sub.remove() }
        }
    }

    override suspend fun fetchNoticesPage(
        profile: SchoolUserProfile?,
        pageSize: Long,
        cursor: DocumentSnapshot?
    ): Result<PaginatedNoticesResult> = withContext(Dispatchers.IO) {
        val role = profile?.resolvedRole ?: return@withContext Result.success(PaginatedNoticesResult())
        try {
            var query: Query = when (role) {
                UserRole.ADMIN -> noticesCol
                UserRole.HEAD_TEACHER -> noticesCol.whereEqualTo("schoolCode", profile.schoolCode.trim())
                else -> noticesCol.whereArrayContains("targetRoles", role.name)
            }.limit(pageSize)
            if (cursor != null) {
                query = query.startAfter(cursor)
            }
            val snap = query.get().await()
            val items = snap.toObjects(SchoolNoticeBoardRecord::class.java)
                .filter {
                    role == UserRole.ADMIN ||
                        role == UserRole.EDUCATION_ENTHUSIAST ||
                        it.isSystemWide ||
                        it.schoolCode.equals(profile.schoolCode.trim(), ignoreCase = true)
                }
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            val lastDoc = snap.documents.lastOrNull()
            Result.success(
                PaginatedNoticesResult(
                    items = items,
                    nextCursor = lastDoc,
                    hasMore = snap.size() >= pageSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.LIST, "school_notices")))
        }
    }

    override suspend fun publishNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile,
        existingId: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: actorProfile.userId
            val targetId = existingId?.takeIf { it.isNotBlank() }
                ?: CommunicationIdFactory.noticeId(if (notice.isSystemWide) "SYSTEM" else notice.schoolCode)

            val payload = if (existingId.isNullOrBlank()) {
                notice.copy(
                    publisherUid = uid,
                    publisherName = actorProfile.fullName.ifBlank { notice.publisherName },
                    publisherRole = actorProfile.resolvedRole.name
                ).toCreateMap(uid)
            } else {
                notice.copy(
                    createdBy = notice.createdBy.ifBlank { uid },
                    publisherUid = notice.publisherUid.ifBlank { uid }
                ).toUpdateMap(uid)
            }

            noticesCol.document(targetId).set(payload).await()

            val audit = CommunicationAuditLog(
                actionType = if (existingId.isNullOrBlank()) "NOTICE_PUBLISHED" else "NOTICE_UPDATED",
                entityId = targetId,
                schoolCode = if (notice.isSystemWide) "SYSTEM_WIDE" else notice.schoolCode,
                summary = "${notice.title} (${notice.resolvedPriority.titleBn})",
                actorUid = uid,
                actorRole = actorProfile.resolvedRole.name
            )
            auditCol.document(CommunicationIdFactory.auditId("NT", targetId)).set(audit.toCreateMap()).await()

            if (notice.resolvedStatus == NoticeStatus.PUBLISHED) {
                val eventType = if (notice.resolvedPriority == NoticePriority.URGENT) {
                    CommunicationEventType.URGENT_ANNOUNCEMENT
                } else {
                    CommunicationEventType.NEW_NOTICE
                }
                val dedupe = "notice_${targetId}_${notice.resolvedPriority.name}"
                val commNtf = CommunicationNotificationRecord(
                    dedupeKey = dedupe,
                    eventType = eventType.name,
                    priority = notice.resolvedPriority.name,
                    schoolCode = if (notice.isSystemWide) "SYSTEM_WIDE" else notice.schoolCode,
                    title = notice.title,
                    message = notice.description.take(240),
                    targetRoles = notice.targetRoles,
                    targetUserIds = emptyList(),
                    targetClassName = notice.targetClassNames.firstOrNull().orEmpty(),
                    targetSectionName = notice.targetSectionNames.firstOrNull().orEmpty(),
                    deepLinkRoute = "notifications",
                    relatedEntityId = targetId,
                    createdBy = uid
                )
                commNotificationsCol.document(CommunicationIdFactory.notificationDocId(dedupe))
                    .set(commNtf.toCreateMap())
                    .await()
            }

            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.WRITE, "school_notices")))
        }
    }

    override suspend fun archiveNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: actorProfile.userId
            val updated = notice.copy(status = NoticeStatus.ARCHIVED.name)
            noticesCol.document(notice.id).set(updated.toUpdateMap(uid)).await()
            val audit = CommunicationAuditLog(
                actionType = "NOTICE_ARCHIVED",
                entityId = notice.id,
                schoolCode = if (notice.isSystemWide) "SYSTEM_WIDE" else notice.schoolCode,
                summary = trStatic("আর্কাইভ করা হয়েছে: ${notice.title}", "Archived: ${notice.title}"),
                actorUid = uid,
                actorRole = actorProfile.resolvedRole.name
            )
            auditCol.document(CommunicationIdFactory.auditId("ARC", notice.id)).set(audit.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.UPDATE, "school_notices/${notice.id}")))
        }
    }

    override suspend fun deleteNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: actorProfile.userId
            noticesCol.document(notice.id).delete().await()
            val audit = CommunicationAuditLog(
                actionType = "NOTICE_DELETED",
                entityId = notice.id,
                schoolCode = if (notice.isSystemWide) "SYSTEM_WIDE" else notice.schoolCode,
                summary = trStatic("মুছে ফেলা হয়েছে: ${notice.title}", "Deleted: ${notice.title}"),
                actorUid = uid,
                actorRole = actorProfile.resolvedRole.name
            )
            auditCol.document(CommunicationIdFactory.auditId("DEL", notice.id)).set(audit.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.DELETE, "school_notices/${notice.id}")))
        }
    }

    override suspend fun syncOwnDirectoryEntry(
        profile: SchoolUserProfile,
        contextLabel: String,
        linkedClasses: List<String>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: profile.userId
            if (uid.isBlank() || profile.schoolCode.isBlank()) return@withContext Result.success(Unit)
            val entry = CommunicationDirectoryEntry(
                uid = uid,
                schoolCode = profile.schoolCode.trim(),
                displayName = profile.fullName.ifBlank { profile.resolvedRole.titleBn },
                role = profile.role.ifBlank { profile.resolvedRole.name },
                contextLabel = contextLabel.ifBlank { profile.designation ?: profile.resolvedRole.titleBn },
                assignedClassesList = profile.resolvedAssignedClasses,
                linkedClassesList = linkedClasses.distinct(),
                isMessagingEnabled = profile.resolvedRole != UserRole.EDUCATION_ENTHUSIAST
            )
            directoryCol.document(uid).set(entry.toUpsertMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("CommunicationRepo", "Directory sync skipped: ${e.message}")
            Result.success(Unit)
        }
    }

    override fun observeDirectoryPeers(profile: SchoolUserProfile?): Flow<List<CommunicationDirectoryEntry>> {
        val currentProfile = profile ?: return flowOf(emptyList())
        val myRole = currentProfile.resolvedRole
        if (myRole == UserRole.EDUCATION_ENTHUSIAST) return flowOf(emptyList())
        return callbackFlow {
            val query = if (myRole == UserRole.ADMIN) {
                directoryCol.limit(120)
            } else {
                directoryCol.whereEqualTo("schoolCode", currentProfile.schoolCode.trim()).limit(120)
            }
            val sub = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "communication_directory")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val peers = snap?.toObjects(CommunicationDirectoryEntry::class.java).orEmpty()
                    .filter { entry ->
                        entry.uid != currentProfile.userId &&
                            entry.isMessagingEnabled &&
                            AuthorizedMessagingPolicy.canCommunicate(
                                senderRole = myRole,
                                senderSchool = currentProfile.schoolCode,
                                peerRole = entry.resolvedRole,
                                peerSchool = entry.schoolCode
                            )
                    }
                    .sortedBy { it.displayName }
                trySend(peers)
            }
            awaitClose { sub.remove() }
        }
    }

    override fun observeMyConversations(uid: String): Flow<List<ConversationThreadRecord>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return callbackFlow {
            val sub = conversationsCol
                .whereArrayContains("participantUids", uid)
                .limit(60)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        handleFirestoreError(err, OperationType.LIST, "conversations")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.toObjects(ConversationThreadRecord::class.java).orEmpty()
                        .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                    trySend(list)
                }
            awaitClose { sub.remove() }
        }
    }

    override fun observeModerationConversations(
        schoolCode: String,
        isSuperAdmin: Boolean
    ): Flow<List<ConversationThreadRecord>> = callbackFlow {
        val query = if (isSuperAdmin) {
            conversationsCol.whereIn("moderationStatus", listOf("REPORTED", "LOCKED", "RESOLVED")).limit(60)
        } else {
            conversationsCol
                .whereEqualTo("schoolCode", schoolCode.trim())
                .whereIn("moderationStatus", listOf("REPORTED", "LOCKED", "RESOLVED"))
                .limit(60)
        }
        val sub = query.addSnapshotListener { snap, err ->
            if (err != null) {
                handleFirestoreError(err, OperationType.LIST, "conversations_moderation")
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snap?.toObjects(ConversationThreadRecord::class.java).orEmpty()
                .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
            trySend(items)
        }
        awaitClose { sub.remove() }
    }

    override fun observeModerationReports(
        schoolCode: String,
        isSuperAdmin: Boolean
    ): Flow<List<ModerationReportRecord>> = callbackFlow {
        val query = if (isSuperAdmin) {
            reportsCol.limit(60)
        } else {
            reportsCol.whereEqualTo("schoolCode", schoolCode.trim()).limit(60)
        }
        val sub = query.addSnapshotListener { snap, err ->
            if (err != null) {
                handleFirestoreError(err, OperationType.LIST, "communication_reports")
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.toObjects(ModerationReportRecord::class.java).orEmpty()
                .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            trySend(list)
        }
        awaitClose { sub.remove() }
    }

    override suspend fun openOrCreateConversation(
        myProfile: SchoolUserProfile,
        peerEntry: CommunicationDirectoryEntry
    ): Result<ConversationThreadRecord> = withContext(Dispatchers.IO) {
        try {
            val myUid = auth.currentUser?.uid ?: myProfile.userId
            val pairType = AuthorizedMessagingPolicy.resolveAllowedPairType(
                myProfile.resolvedRole,
                peerEntry.resolvedRole
            ) ?: return@withContext Result.failure(
                IllegalStateException(
                    trStatic(
                        "নিরাপত্তা নীতির কারণে এই ভূমিকায় বার্তালাপ অনুমোদিত নয়।",
                        "Messaging between these roles is not permitted by security policy."
                    )
                )
            )

            if (!AuthorizedMessagingPolicy.canCommunicate(
                    myProfile.resolvedRole,
                    myProfile.schoolCode,
                    peerEntry.resolvedRole,
                    peerEntry.schoolCode
                )
            ) {
                return@withContext Result.failure(
                    IllegalStateException(
                        trStatic(
                            "শুধুমাত্র অনুমোদিত বিদ্যালয়ের শিক্ষক-অভিভাবক ও প্রশাসন-স্টাফ বার্তালাপ অনুমোদিত।",
                            "Only authorized school teacher-guardian and admin-staff messaging is allowed."
                        )
                    )
                )
            }

            val threadId = CommunicationIdFactory.threadId(myUid, peerEntry.uid)
            val docRef = conversationsCol.document(threadId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val parsed = existing.toObject(ConversationThreadRecord::class.java)
                    ?: return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("কথোপকথনের তথ্য পড়া যায়নি।", "Could not load conversation details.")
                        )
                    )
                return@withContext Result.success(parsed)
            }

            val school = if (myProfile.resolvedRole == UserRole.ADMIN) {
                peerEntry.schoolCode.ifBlank { myProfile.schoolCode }
            } else {
                myProfile.schoolCode
            }

            val sortedUids = listOf(myUid, peerEntry.uid).sorted()
            val rolesMap = mapOf(
                myUid to (myProfile.role.ifBlank { myProfile.resolvedRole.name }),
                peerEntry.uid to (peerEntry.role.ifBlank { peerEntry.resolvedRole.name })
            )
            val namesMap = mapOf(
                myUid to myProfile.fullName.ifBlank { myProfile.resolvedRole.titleBn },
                peerEntry.uid to peerEntry.displayName.ifBlank { peerEntry.resolvedRole.titleBn }
            )
            val contextsMap = mapOf(
                myUid to (myProfile.designation ?: myProfile.resolvedRole.titleBn),
                peerEntry.uid to peerEntry.contextLabel.ifBlank { peerEntry.resolvedRole.titleBn }
            )
            val newThread = ConversationThreadRecord(
                id = threadId,
                schoolCode = school.trim(),
                allowedPairType = pairType.name,
                participantUids = sortedUids,
                participantRoles = rolesMap,
                participantNames = namesMap,
                participantContexts = contextsMap,
                unreadCounts = mapOf(myUid to 0L, peerEntry.uid to 0L),
                createdBy = myUid
            )
            docRef.set(newThread.toCreateMap(myUid)).await()
            Result.success(newThread)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.WRITE, "conversations")))
        }
    }

    override fun observeThreadMessages(threadId: String, limit: Long): Flow<List<DirectMessageRecord>> {
        if (threadId.isBlank()) return flowOf(emptyList())
        return callbackFlow {
            val sub = conversationsCol.document(threadId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        handleFirestoreError(err, OperationType.LIST, "conversations/$threadId/messages")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.toObjects(DirectMessageRecord::class.java).orEmpty()
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                    trySend(list)
                }
            awaitClose { sub.remove() }
        }
    }

    override suspend fun loadOlderMessages(
        threadId: String,
        cursor: DocumentSnapshot?,
        pageSize: Long
    ): Result<PaginatedMessagesResult> = withContext(Dispatchers.IO) {
        try {
            var q: Query = conversationsCol.document(threadId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize)
            if (cursor != null) {
                q = q.startAfter(cursor)
            }
            val snap = q.get().await()
            val msgs = snap.toObjects(DirectMessageRecord::class.java)
                .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            Result.success(
                PaginatedMessagesResult(
                    items = msgs,
                    nextCursor = snap.documents.lastOrNull(),
                    hasMore = snap.size() >= pageSize
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.LIST, "conversations/$threadId/messages")))
        }
    }

    override suspend fun sendMessage(
        thread: ConversationThreadRecord,
        senderProfile: SchoolUserProfile,
        bodyText: String,
        attachments: List<com.example.model.CommunicationAttachment>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: senderProfile.userId
            if (thread.isBlocked) {
                return@withContext Result.failure(
                    IllegalStateException(
                        trStatic(
                            "এই কথোপকথনটি ব্লক করা রয়েছে; নতুন বার্তা পাঠানো যাবে না।",
                            "This conversation is blocked; new messages cannot be sent."
                        )
                    )
                )
            }
            if (thread.isLocked) {
                return@withContext Result.failure(
                    IllegalStateException(
                        trStatic(
                            "অ্যাডমিন কর্তৃক এই কথোপকথনটি লক করা হয়েছে।",
                            "This conversation has been locked by an administrator."
                        )
                    )
                )
            }

            val cleanBody = bodyText.trim()
            if (cleanBody.isBlank() && attachments.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic(
                            "বার্তা লিখুন অথবা ফাইল সংযুক্ত করুন।",
                            "Please enter a message or attach a file."
                        )
                    )
                )
            }

            val messageId = CommunicationIdFactory.messageId()
            val timeLabel = NoticeExpiryHelper.currentTimeLabel()
            val msg = DirectMessageRecord(
                id = messageId,
                threadId = thread.id,
                schoolCode = thread.schoolCode,
                participantUids = thread.participantUids,
                senderUid = uid,
                senderName = senderProfile.fullName.ifBlank { senderProfile.resolvedRole.titleBn },
                senderRole = senderProfile.resolvedRole.name,
                bodyText = cleanBody,
                attachments = attachments,
                readByUids = listOf(uid),
                sentTimeText = timeLabel
            )

            conversationsCol.document(thread.id)
                .collection("messages")
                .document(messageId)
                .set(msg.toCreateMap())
                .await()

            val peerUid = thread.otherParticipantUid(uid)
            val preview = cleanBody.ifBlank {
                trStatic("সংযুক্তি: ", "Attachment: ") + attachments.firstOrNull()?.fileName.orEmpty()
            }.take(200)
            val nextUnread = thread.unreadCounts.toMutableMap().apply {
                this[uid] = 0L
                if (peerUid.isNotBlank()) {
                    this[peerUid] = (this[peerUid] ?: 0L) + 1L
                }
            }

            conversationsCol.document(thread.id).update(
                mapOf(
                    "lastMessagePreview" to preview,
                    "lastMessageSenderUid" to uid,
                    "lastMessageTimeText" to timeLabel,
                    "unreadCounts" to nextUnread,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (peerUid.isNotBlank()) {
                val peerRole = thread.otherParticipantRole(uid).name
                val dedupe = "dm_${thread.id}_$messageId"
                val ntf = CommunicationNotificationRecord(
                    dedupeKey = dedupe,
                    eventType = CommunicationEventType.DIRECT_MESSAGE.name,
                    priority = NoticePriority.IMPORTANT.name,
                    schoolCode = thread.schoolCode,
                    title = trStatic(
                        "${senderProfile.fullName.ifBlank { "নতুন বার্তা" }} বার্তা পাঠিয়েছেন",
                        "${senderProfile.fullName.ifBlank { "New Message" }} sent a message"
                    ),
                    message = preview,
                    targetRoles = listOf(peerRole),
                    targetUserIds = listOf(peerUid),
                    deepLinkRoute = "messages",
                    relatedEntityId = thread.id,
                    createdBy = uid
                )
                commNotificationsCol.document(CommunicationIdFactory.notificationDocId(dedupe))
                    .set(ntf.toCreateMap())
                    .await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.WRITE, "conversations/${thread.id}/messages")))
        }
    }

    override suspend fun markThreadAsRead(
        thread: ConversationThreadRecord,
        myUid: String,
        messages: List<DirectMessageRecord>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (myUid.isBlank()) return@withContext Result.success(Unit)
            val unreadMessages = messages.filter { it.id.isNotBlank() && myUid !in it.readByUids }
            val batch = firestore.batch()
            unreadMessages.take(50).forEach { msg ->
                val ref = conversationsCol.document(thread.id).collection("messages").document(msg.id)
                val updatedReads = (msg.readByUids + myUid).distinct()
                batch.update(
                    ref,
                    mapOf(
                        "readByUids" to updatedReads,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if ((thread.unreadCountFor(myUid) > 0L) && !thread.isBlocked && !thread.isLocked) {
                val nextUnread = thread.unreadCounts.toMutableMap().apply { this[myUid] = 0L }
                batch.update(
                    conversationsCol.document(thread.id),
                    mapOf(
                        "unreadCounts" to nextUnread,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (unreadMessages.isNotEmpty() || (thread.unreadCountFor(myUid) > 0L && !thread.isBlocked && !thread.isLocked)) {
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("CommunicationRepo", "markThreadAsRead non-fatal: ${e.message}")
            Result.success(Unit)
        }
    }

    override suspend fun toggleBlockThread(
        thread: ConversationThreadRecord,
        myUid: String,
        block: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val nextBlocked = if (block) {
                (thread.blockedByUids + myUid).distinct()
            } else {
                thread.blockedByUids.filter { it != myUid }
            }
            conversationsCol.document(thread.id).update(
                mapOf(
                    "blockedByUids" to nextBlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.UPDATE, "conversations/${thread.id}")))
        }
    }

    override suspend fun reportThread(
        thread: ConversationThreadRecord,
        reporterProfile: SchoolUserProfile,
        reason: String,
        excerpt: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: reporterProfile.userId
            val cleanReason = reason.trim()
            if (cleanReason.length < 2) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("রিপোর্টের কারণ বিস্তারিত লিখুন।", "Please provide a detailed reason for reporting.")
                    )
                )
            }
            val reportId = CommunicationIdFactory.reportId(thread.id, uid)
            val report = ModerationReportRecord(
                id = reportId,
                threadId = thread.id,
                schoolCode = thread.schoolCode,
                reporterUid = uid,
                reporterName = reporterProfile.fullName,
                reportedUid = thread.otherParticipantUid(uid),
                reportedName = thread.otherParticipantName(uid),
                reason = cleanReason,
                excerpt = excerpt.take(400)
            )
            reportsCol.document(reportId).set(report.toCreateMap()).await()

            val nextReporters = (thread.reportedByUids + uid).distinct()
            conversationsCol.document(thread.id).update(
                mapOf(
                    "reportedByUids" to nextReporters,
                    "reportReason" to cleanReason,
                    "moderationStatus" to ModerationStatus.REPORTED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val audit = CommunicationAuditLog(
                actionType = "THREAD_REPORTED",
                entityId = thread.id,
                schoolCode = thread.schoolCode,
                summary = trStatic("রিপোর্ট: $cleanReason", "Report: $cleanReason"),
                actorUid = uid,
                actorRole = reporterProfile.resolvedRole.name
            )
            auditCol.document(CommunicationIdFactory.auditId("REP", thread.id)).set(audit.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.WRITE, "communication_reports")))
        }
    }

    override suspend fun resolveModeration(
        thread: ConversationThreadRecord,
        reportId: String?,
        newStatus: ModerationStatus,
        resolutionNote: String,
        adminProfile: SchoolUserProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: adminProfile.userId
            conversationsCol.document(thread.id).update(
                mapOf(
                    "moderationStatus" to newStatus.name,
                    "moderationNote" to resolutionNote.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!reportId.isNullOrBlank()) {
                reportsCol.document(reportId).update(
                    mapOf(
                        "status" to if (newStatus == ModerationStatus.LOCKED || newStatus == ModerationStatus.RESOLVED) "RESOLVED" else "UNDER_REVIEW",
                        "resolutionNote" to resolutionNote.trim(),
                        "resolvedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val audit = CommunicationAuditLog(
                actionType = "MODERATION_${newStatus.name}",
                entityId = thread.id,
                schoolCode = thread.schoolCode,
                summary = resolutionNote.trim().ifBlank { newStatus.titleBn },
                actorUid = uid,
                actorRole = adminProfile.resolvedRole.name
            )
            auditCol.document(CommunicationIdFactory.auditId("MOD", thread.id)).set(audit.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.UPDATE, "conversations/${thread.id}")))
        }
    }

    override fun observeCommunicationNotifications(profile: SchoolUserProfile?): Flow<List<CommunicationNotificationRecord>> {
        val role = profile?.resolvedRole ?: return flowOf(emptyList())
        return callbackFlow {
            val query = when (role) {
                UserRole.ADMIN -> commNotificationsCol.limit(80)
                else -> commNotificationsCol.whereArrayContains("targetRoles", role.name).limit(80)
            }
            val sub = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "communication_notifications")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.toObjects(CommunicationNotificationRecord::class.java).orEmpty()
                    .filter { n ->
                        role == UserRole.ADMIN ||
                            ((n.schoolCode == "SYSTEM_WIDE" || n.schoolCode.equals(profile.schoolCode, ignoreCase = true)) &&
                                (n.targetUserIds.isEmpty() || profile.userId in n.targetUserIds))
                    }
                trySend(list)
            }
            awaitClose { sub.remove() }
        }
    }

    override fun observeRoutineNotifications(profile: SchoolUserProfile?): Flow<List<RoutineCalendarNotification>> {
        val role = profile?.resolvedRole ?: return flowOf(emptyList())
        return callbackFlow {
            val query = if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER) {
                routineNotificationsCol.limit(40)
            } else {
                routineNotificationsCol.whereArrayContains("targetRoles", role.name).limit(40)
            }
            val sub = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snap?.toObjects(RoutineCalendarNotification::class.java).orEmpty())
            }
            awaitClose { sub.remove() }
        }
    }

    override fun observeAttendanceNotifications(profile: SchoolUserProfile?): Flow<List<AttendanceNotificationRecord>> {
        val role = profile?.resolvedRole ?: return flowOf(emptyList())
        return callbackFlow {
            val query: Query = when (role) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER -> attendanceNotificationsCol.limit(40)
                UserRole.GUARDIAN -> attendanceNotificationsCol
                    .whereArrayContains("targetRoles", "GUARDIAN")
                    .whereEqualTo("guardianMobile", profile.mobileNumber.trim())
                    .limit(40)
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER, UserRole.STAFF -> attendanceNotificationsCol
                    .whereArrayContains("targetRoles", role.name)
                    .whereEqualTo("targetUserId", profile.userId)
                    .limit(40)
                UserRole.SMC_MEMBER, UserRole.EDUCATION_ENTHUSIAST -> {
                    trySend(emptyList())
                    awaitClose {}
                    return@callbackFlow
                }
            }
            val sub = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snap?.toObjects(AttendanceNotificationRecord::class.java).orEmpty())
            }
            awaitClose { sub.remove() }
        }
    }

    override fun observeExamNotifications(profile: SchoolUserProfile?): Flow<List<ExamNotificationRecord>> {
        val role = profile?.resolvedRole ?: return flowOf(emptyList())
        if (role == UserRole.SMC_MEMBER || role == UserRole.EDUCATION_ENTHUSIAST) return flowOf(emptyList())
        return callbackFlow {
            val query: Query = if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER) {
                examNotificationsCol.limit(40)
            } else {
                examNotificationsCol.whereArrayContains("targetRoles", role.name).limit(40)
            }
            val sub = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.toObjects(ExamNotificationRecord::class.java).orEmpty()
                    .filter { n ->
                        when (role) {
                            UserRole.GUARDIAN -> n.guardianMobile.isBlank() || n.guardianMobile == profile.mobileNumber.trim()
                            else -> true
                        }
                    }
                trySend(list)
            }
            awaitClose { sub.remove() }
        }
    }

    override fun observeHomeworkNotifications(profile: SchoolUserProfile?): Flow<List<HomeworkNotificationRecord>> {
        val role = profile?.resolvedRole ?: return flowOf(emptyList())
        if (role == UserRole.SMC_MEMBER || role == UserRole.EDUCATION_ENTHUSIAST) return flowOf(emptyList())
        return callbackFlow {
            val query: Query = if (role == UserRole.ADMIN || role == UserRole.HEAD_TEACHER) {
                homeworkNotificationsCol.limit(40)
            } else {
                homeworkNotificationsCol.whereArrayContains("targetRoles", role.name).limit(40)
            }
            val sub = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.toObjects(HomeworkNotificationRecord::class.java).orEmpty()
                    .filter { n ->
                        when (role) {
                            UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER ->
                                n.notificationType == "NEW_HOMEWORK" || n.targetTeacherUid == profile.userId
                            UserRole.GUARDIAN ->
                                n.notificationType == "NEW_HOMEWORK" || (profile.mobileNumber.isNotBlank() && n.guardianMobile == profile.mobileNumber.trim())
                            else -> true
                        }
                    }
                trySend(list)
            }
            awaitClose { sub.remove() }
        }
    }

    override fun observeNotificationReadStates(uid: String): Flow<Map<String, Boolean>> {
        if (uid.isBlank()) return flowOf(emptyMap())
        return callbackFlow {
            val sub = usersCol.document(uid).collection("notificationStates")
                .limit(200)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        trySend(emptyMap())
                        return@addSnapshotListener
                    }
                    val map = mutableMapOf<String, Boolean>()
                    snap?.documents.orEmpty().forEach { doc ->
                        val key = doc.getString("notificationKey").orEmpty()
                        val read = doc.getBoolean("isRead") ?: false
                        if (key.isNotBlank()) map[key] = read
                    }
                    trySend(map)
                }
            awaitClose { sub.remove() }
        }
    }

    override suspend fun setNotificationReadState(
        uid: String,
        dedupeKey: String,
        isRead: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (uid.isBlank() || dedupeKey.isBlank()) return@withContext Result.success(Unit)
            val stateKey = CommunicationIdFactory.notificationStateKey(dedupeKey)
            usersCol.document(uid).collection("notificationStates").document(stateKey)
                .set(
                    mapOf(
                        "userId" to uid,
                        "notificationKey" to dedupeKey.take(128),
                        "isRead" to isRead,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.WRITE, "notificationStates")))
        }
    }

    override suspend fun markAllNotificationsRead(
        uid: String,
        dedupeKeys: List<String>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (uid.isBlank() || dedupeKeys.isEmpty()) return@withContext Result.success(Unit)
            dedupeKeys.distinct().take(400).chunked(200).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { key ->
                    val stateKey = CommunicationIdFactory.notificationStateKey(key)
                    val ref = usersCol.document(uid).collection("notificationStates").document(stateKey)
                    batch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "notificationKey" to key.take(128),
                            "isRead" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(handleFirestoreError(e, OperationType.WRITE, "notificationStates")))
        }
    }

    override suspend fun syncNotificationPreferencesToCloud(
        uid: String,
        prefs: NotificationPreferencesState
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (uid.isBlank()) return@withContext Result.success(Unit)
            usersCol.document(uid).collection("notificationPrefs").document("default")
                .set(prefs.toFirestoreMap(uid))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("CommunicationRepo", "Prefs cloud sync skipped: ${e.message}")
            Result.success(Unit)
        }
    }

    override suspend fun syncFcmToken(token: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: return@withContext Result.success(Unit)
            if (token.length < 10) return@withContext Result.success(Unit)
            val docId = CommunicationIdFactory.fcmTokenDocId(token)
            usersCol.document(uid).collection("fcmTokens").document(docId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "token" to token,
                        "platform" to "ANDROID",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("CommunicationRepo", "FCM token sync skipped: ${e.message}")
            Result.success(Unit)
        }
    }
}

class InMemoryNotificationPreferencesRepository(
    initial: NotificationPreferencesState = NotificationPreferencesState()
) : NotificationPreferencesRepository {
    private val state = kotlinx.coroutines.flow.MutableStateFlow(initial)
    override val preferencesFlow: Flow<NotificationPreferencesState> = state
    override suspend fun updatePreferences(state: NotificationPreferencesState) {
        this.state.value = state
    }
}

class UnconfiguredCommunicationRepository : CommunicationRepository {
    override fun observeSchoolNotices(profile: SchoolUserProfile?): Flow<List<SchoolNoticeBoardRecord>> =
        flowOf(emptyList())

    override suspend fun fetchNoticesPage(
        profile: SchoolUserProfile?,
        pageSize: Long,
        cursor: DocumentSnapshot?
    ): Result<PaginatedNoticesResult> = Result.success(PaginatedNoticesResult())

    override suspend fun publishNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile,
        existingId: String?
    ): Result<String> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override suspend fun archiveNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override suspend fun deleteNotice(
        notice: SchoolNoticeBoardRecord,
        actorProfile: SchoolUserProfile
    ): Result<Unit> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override suspend fun syncOwnDirectoryEntry(
        profile: SchoolUserProfile,
        contextLabel: String,
        linkedClasses: List<String>
    ): Result<Unit> = Result.success(Unit)

    override fun observeDirectoryPeers(profile: SchoolUserProfile?): Flow<List<CommunicationDirectoryEntry>> =
        flowOf(emptyList())

    override fun observeMyConversations(uid: String): Flow<List<ConversationThreadRecord>> =
        flowOf(emptyList())

    override fun observeModerationConversations(
        schoolCode: String,
        isSuperAdmin: Boolean
    ): Flow<List<ConversationThreadRecord>> = flowOf(emptyList())

    override fun observeModerationReports(
        schoolCode: String,
        isSuperAdmin: Boolean
    ): Flow<List<ModerationReportRecord>> = flowOf(emptyList())

    override suspend fun openOrCreateConversation(
        myProfile: SchoolUserProfile,
        peerEntry: CommunicationDirectoryEntry
    ): Result<ConversationThreadRecord> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override fun observeThreadMessages(threadId: String, limit: Long): Flow<List<DirectMessageRecord>> =
        flowOf(emptyList())

    override suspend fun loadOlderMessages(
        threadId: String,
        cursor: DocumentSnapshot?,
        pageSize: Long
    ): Result<PaginatedMessagesResult> = Result.success(PaginatedMessagesResult())

    override suspend fun sendMessage(
        thread: ConversationThreadRecord,
        senderProfile: SchoolUserProfile,
        bodyText: String,
        attachments: List<com.example.model.CommunicationAttachment>
    ): Result<Unit> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override suspend fun markThreadAsRead(
        thread: ConversationThreadRecord,
        myUid: String,
        messages: List<DirectMessageRecord>
    ): Result<Unit> = Result.success(Unit)

    override suspend fun toggleBlockThread(
        thread: ConversationThreadRecord,
        myUid: String,
        block: Boolean
    ): Result<Unit> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override suspend fun reportThread(
        thread: ConversationThreadRecord,
        reporterProfile: SchoolUserProfile,
        reason: String,
        excerpt: String
    ): Result<Unit> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override suspend fun resolveModeration(
        thread: ConversationThreadRecord,
        reportId: String?,
        newStatus: ModerationStatus,
        resolutionNote: String,
        adminProfile: SchoolUserProfile
    ): Result<Unit> = Result.failure(IllegalStateException(trStatic("ফায়ারবেজ সার্ভার সংযুক্ত নয়।", "Firebase not initialized")))

    override fun observeCommunicationNotifications(profile: SchoolUserProfile?): Flow<List<CommunicationNotificationRecord>> =
        flowOf(emptyList())

    override fun observeRoutineNotifications(profile: SchoolUserProfile?): Flow<List<RoutineCalendarNotification>> =
        flowOf(emptyList())

    override fun observeAttendanceNotifications(profile: SchoolUserProfile?): Flow<List<AttendanceNotificationRecord>> =
        flowOf(emptyList())

    override fun observeExamNotifications(profile: SchoolUserProfile?): Flow<List<ExamNotificationRecord>> =
        flowOf(emptyList())

    override fun observeHomeworkNotifications(profile: SchoolUserProfile?): Flow<List<HomeworkNotificationRecord>> =
        flowOf(emptyList())

    override fun observeNotificationReadStates(uid: String): Flow<Map<String, Boolean>> =
        flowOf(emptyMap())

    override suspend fun setNotificationReadState(uid: String, dedupeKey: String, isRead: Boolean): Result<Unit> =
        Result.success(Unit)

    override suspend fun markAllNotificationsRead(uid: String, dedupeKeys: List<String>): Result<Unit> =
        Result.success(Unit)

    override suspend fun syncNotificationPreferencesToCloud(uid: String, prefs: NotificationPreferencesState): Result<Unit> =
        Result.success(Unit)

    override suspend fun syncFcmToken(token: String): Result<Unit> = Result.success(Unit)
}
