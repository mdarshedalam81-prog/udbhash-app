package com.example.ui.communication

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CommunicationFileGateway
import com.example.data.CommunicationFileScope
import com.example.data.CommunicationRepository
import com.example.data.LocalPickedFile
import com.example.data.NotificationPreferencesRepository
import com.example.model.AllowedMessagingPairType
import com.example.model.AttendanceNotificationType
import com.example.model.AuthorizedMessagingPolicy
import com.example.model.CommunicationAttachment
import com.example.model.CommunicationDirectoryEntry
import com.example.model.CommunicationEventType
import com.example.model.ConversationThreadRecord
import com.example.model.DirectMessageRecord
import com.example.model.ExamNotificationType
import com.example.model.HomeworkNotificationType
import com.example.model.ModerationReportRecord
import com.example.model.ModerationStatus
import com.example.model.NoticeCategory
import com.example.model.NoticeExpiryHelper
import com.example.model.NoticePriority
import com.example.model.NoticeStatus
import com.example.model.NotificationCenterFilter
import com.example.model.NotificationPreferencesState
import com.example.model.RoutineNotificationType
import com.example.model.SchoolNoticeBoardRecord
import com.example.model.SchoolUserProfile
import com.example.model.UnifiedNotificationItem
import com.example.model.UserRole
import com.example.ui.theme.trStatic
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface CommunicationOpenFileEvent {
    data class OpenLocalUri(val uri: Uri, val mimeType: String) : CommunicationOpenFileEvent
}

data class CommunicationUiState(
    val userProfile: SchoolUserProfile = SchoolUserProfile(),
    val isLoadingNotices: Boolean = true,
    val isSubmittingNotice: Boolean = false,
    val notices: List<SchoolNoticeBoardRecord> = emptyList(),
    val noticeSearchQuery: String = "",
    val noticeCategoryFilter: NoticeCategory? = null,
    val noticePriorityFilter: NoticePriority? = null,
    val showArchivedNotices: Boolean = false,
    val hasMoreNotices: Boolean = false,
    val isLoadingMoreNotices: Boolean = false,
    val noticeErrorMessage: String? = null,
    val pendingNoticeDetailId: String = "",

    // Messaging
    val isLoadingMessages: Boolean = true,
    val isSendingMessage: Boolean = false,
    val directoryPeers: List<CommunicationDirectoryEntry> = emptyList(),
    val conversations: List<ConversationThreadRecord> = emptyList(),
    val moderationConversations: List<ConversationThreadRecord> = emptyList(),
    val moderationReports: List<ModerationReportRecord> = emptyList(),
    val activeThread: ConversationThreadRecord? = null,
    val activeMessages: List<DirectMessageRecord> = emptyList(),
    val olderMessages: List<DirectMessageRecord> = emptyList(),
    val hasMoreOlderMessages: Boolean = false,
    val pendingThreadId: String = "",
    val messagingSearchQuery: String = "",

    // Notifications & Preferences
    val unifiedNotifications: List<UnifiedNotificationItem> = emptyList(),
    val notificationFilter: NotificationCenterFilter = NotificationCenterFilter.ALL,
    val notificationPreferences: NotificationPreferencesState = NotificationPreferencesState(),

    // Feedback & Attachment picking
    val statusBanner: String? = null,
    val errorBanner: String? = null,
    val openFileEvent: CommunicationOpenFileEvent? = null
) {
    val unreadNotificationsCount: Int
        get() = unifiedNotifications.count { !it.isRead }

    val unreadMessagesCount: Int
        get() = conversations.sumOf { it.unreadCountFor(userProfile.userId).toInt() }

    val canPublishNotices: Boolean
        get() = userProfile.resolvedRole in listOf(
            UserRole.ADMIN,
            UserRole.HEAD_TEACHER,
            UserRole.CLASS_TEACHER
        )

    val canModerateMessaging: Boolean
        get() = userProfile.resolvedRole in listOf(UserRole.ADMIN, UserRole.HEAD_TEACHER)

    val isMessagingDisabledForRole: Boolean
        get() = userProfile.resolvedRole == UserRole.EDUCATION_ENTHUSIAST

    val filteredNotices: List<SchoolNoticeBoardRecord>
        get() {
            val today = NoticeExpiryHelper.todayIsoDate()
            return notices.filter { notice ->
                val archivedOrExpired = notice.isArchivedOrExpired(today)
                if (showArchivedNotices != archivedOrExpired) return@filter false
                if (noticeCategoryFilter != null && notice.resolvedCategory != noticeCategoryFilter) return@filter false
                if (noticePriorityFilter != null && notice.resolvedPriority != noticePriorityFilter) return@filter false
                val q = noticeSearchQuery.trim()
                if (q.isNotEmpty()) {
                    val hay = listOf(
                        notice.title,
                        notice.description,
                        notice.publisherName,
                        notice.targetClassNames.joinToString(" "),
                        notice.resolvedCategory.titleBn,
                        notice.resolvedCategory.titleEn
                    ).joinToString(" ")
                    if (!hay.contains(q, ignoreCase = true)) return@filter false
                }
                true
            }
        }

    val filteredNotifications: List<UnifiedNotificationItem>
        get() = when (notificationFilter) {
            NotificationCenterFilter.ALL -> unifiedNotifications
            NotificationCenterFilter.URGENT -> unifiedNotifications.filter {
                it.priority == NoticePriority.URGENT || it.category == NotificationCenterFilter.URGENT
            }
            else -> unifiedNotifications.filter { it.category == notificationFilter }
        }
}

class CommunicationViewModel(
    private val repository: CommunicationRepository,
    private val fileGateway: CommunicationFileGateway,
    private val preferencesRepository: NotificationPreferencesRepository,
    private val userProfile: SchoolUserProfile,
    private val linkedClasses: List<String> = emptyList(),
    initialNoticeId: String = "",
    initialThreadId: String = "",
    private val onLocalNotificationDispatch: ((UnifiedNotificationItem, NotificationPreferencesState) -> Unit)? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CommunicationUiState(
            userProfile = userProfile,
            pendingNoticeDetailId = initialNoticeId,
            pendingThreadId = initialThreadId
        )
    )
    val uiState: StateFlow<CommunicationUiState> = _uiState.asStateFlow()

    private val extraPaginatedNotices = MutableStateFlow<List<SchoolNoticeBoardRecord>>(emptyList())
    private var noticeCursor: DocumentSnapshot? = null
    private var olderMessageCursor: DocumentSnapshot? = null
    private var activeThreadMessagesJob: Job? = null
    private val knownDispatchedKeys = mutableSetOf<String>()

    init {
        syncUserDirectoryPresence()
        observeNoticeBoard()
        observeMessagingStreams()
        observeUnifiedNotifications()
    }

    private fun syncUserDirectoryPresence() {
        viewModelScope.launch {
            val contextLabel = when (userProfile.resolvedRole) {
                UserRole.CLASS_TEACHER, UserRole.SUBJECT_TEACHER -> userProfile.resolvedAssignedClasses.take(2).joinToString(", ")
                    .ifBlank { userProfile.designation ?: trStatic(userProfile.resolvedRole.titleBn, userProfile.resolvedRole.titleEn) }
                UserRole.STAFF -> userProfile.staffCategory ?: userProfile.designation ?: trStatic("বিদ্যালয় কর্মী", "School Staff")
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.SMC_MEMBER -> userProfile.designation ?: trStatic(userProfile.resolvedRole.titleBn, userProfile.resolvedRole.titleEn)
                UserRole.GUARDIAN -> trStatic("অভিভাবক", "Guardian")
                UserRole.EDUCATION_ENTHUSIAST -> trStatic("শিক্ষা অনুরাগী", "Education Enthusiast")
            }
            repository.syncOwnDirectoryEntry(
                profile = userProfile,
                contextLabel = contextLabel,
                linkedClasses = linkedClasses
            )
        }
    }

    private fun observeNoticeBoard() {
        viewModelScope.launch {
            combine(
                repository.observeSchoolNotices(userProfile)
                    .catch { err ->
                        _uiState.update {
                            it.copy(
                                isLoadingNotices = false,
                                noticeErrorMessage = err.localizedMessage ?: trStatic("নোটিশ লোড করা যায়নি।", "Failed to load notices.")
                            )
                        }
                        emit(emptyList())
                    },
                extraPaginatedNotices
            ) { live, extra ->
                val merged = (live + extra)
                    .distinctBy { it.id.ifBlank { "${it.title}_${it.publishedDate}" } }
                    .filter { NoticeExpiryHelper.isNoticeVisibleToUser(it, userProfile, linkedClasses) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                merged
            }.collect { visibleNotices ->
                _uiState.update { state ->
                    state.copy(
                        isLoadingNotices = false,
                        notices = visibleNotices,
                        hasMoreNotices = visibleNotices.size >= 20
                    )
                }
            }
        }
    }

    private fun observeMessagingStreams() {
        viewModelScope.launch {
            repository.observeDirectoryPeers(userProfile)
                .catch { emit(emptyList()) }
                .collect { peers ->
                    _uiState.update { it.copy(directoryPeers = peers) }
                }
        }

        viewModelScope.launch {
            repository.observeMyConversations(userProfile.userId)
                .catch { emit(emptyList()) }
                .collect { threads ->
                    _uiState.update { state ->
                        val updatedActive = state.activeThread?.let { current ->
                            threads.firstOrNull { it.id == current.id } ?: current
                        }
                        val autoMatchedPending = if (state.activeThread == null && state.pendingThreadId.isNotBlank()) {
                            threads.firstOrNull { it.id == state.pendingThreadId }
                        } else {
                            null
                        }
                        state.copy(
                            isLoadingMessages = false,
                            conversations = threads,
                            activeThread = autoMatchedPending ?: updatedActive,
                            pendingThreadId = if (autoMatchedPending != null) "" else state.pendingThreadId
                        )
                    }
                    val targetToWatch = _uiState.value.activeThread
                    if (targetToWatch != null && activeThreadMessagesJob == null) {
                        subscribeToThreadMessages(targetToWatch)
                    }
                }
        }

        if (userProfile.resolvedRole == UserRole.ADMIN || userProfile.resolvedRole == UserRole.HEAD_TEACHER) {
            val isSuper = userProfile.resolvedRole == UserRole.ADMIN
            viewModelScope.launch {
                repository.observeModerationConversations(userProfile.schoolCode, isSuper)
                    .catch { emit(emptyList()) }
                    .collect { modThreads ->
                        _uiState.update { it.copy(moderationConversations = modThreads) }
                    }
            }
            viewModelScope.launch {
                repository.observeModerationReports(userProfile.schoolCode, isSuper)
                    .catch { emit(emptyList()) }
                    .collect { reports ->
                        _uiState.update { it.copy(moderationReports = reports) }
                    }
            }
        }
    }

    private fun observeUnifiedNotifications() {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow
                .catch { emit(NotificationPreferencesState()) }
                .collect { prefs ->
                    _uiState.update { it.copy(notificationPreferences = prefs) }
                }
        }

        viewModelScope.launch {
            val commFlow = repository.observeCommunicationNotifications(userProfile).catch { emit(emptyList()) }
            val routineFlow = repository.observeRoutineNotifications(userProfile).catch { emit(emptyList()) }
            val attendanceFlow = repository.observeAttendanceNotifications(userProfile).catch { emit(emptyList()) }
            val examFlow = repository.observeExamNotifications(userProfile).catch { emit(emptyList()) }
            val homeworkFlow = repository.observeHomeworkNotifications(userProfile).catch { emit(emptyList()) }
            val readFlow = repository.observeNotificationReadStates(userProfile.userId).catch { emit(emptyMap()) }
            val prefsFlow = preferencesRepository.preferencesFlow.catch { emit(NotificationPreferencesState()) }

            combine(
                combine(commFlow, routineFlow, attendanceFlow) { c, r, a -> Triple(c, r, a) },
                combine(examFlow, homeworkFlow, readFlow, prefsFlow) { e, h, reads, prefs ->
                    NotificationBundleExtras(e, h, reads, prefs)
                }
            ) { (comm, routine, attendance), extras ->
                val role = userProfile.resolvedRole
                val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                val items = mutableListOf<UnifiedNotificationItem>()

                comm.forEach { n ->
                    val ts = n.createdAt?.toDate()?.time ?: 0L
                    items.add(
                        UnifiedNotificationItem(
                            dedupeKey = n.dedupeKey.ifBlank { "comm_${n.id}" },
                            category = n.resolvedEventType.filterCategory,
                            eventType = n.resolvedEventType,
                            priority = n.resolvedPriority,
                            title = n.title,
                            message = n.message,
                            timeLabel = if (ts > 0L) formatter.format(Date(ts)) else trStatic("সাম্প্রতিক", "Recent"),
                            timestampMillis = ts,
                            deepLinkRoute = n.deepLinkRoute.ifBlank { NoticeExpiryHelper.defaultRouteForEvent(role, n.resolvedEventType) },
                            relatedEntityId = n.relatedEntityId,
                            sourceTagBn = n.resolvedEventType.titleBn,
                            isRead = extras.readStates[n.dedupeKey.ifBlank { "comm_${n.id}" }] == true,
                            sourceTagEn = n.resolvedEventType.titleEn
                        )
                    )
                }

                routine.forEach { n ->
                    val ts = n.createdAt?.toDate()?.time ?: 0L
                    val key = n.dedupeKey.ifBlank { "rtn_${n.id}" }
                    items.add(
                        UnifiedNotificationItem(
                            dedupeKey = key,
                            category = NotificationCenterFilter.ROUTINE,
                            eventType = CommunicationEventType.ROUTINE_CHANGE,
                            priority = if (n.resolvedType == RoutineNotificationType.ROUTINE_UPDATE) NoticePriority.IMPORTANT else NoticePriority.NORMAL,
                            title = n.title,
                            message = n.message,
                            timeLabel = n.relatedEventDate.ifBlank { if (ts > 0L) formatter.format(Date(ts)) else trStatic("রুটিন", "Routine") },
                            timestampMillis = ts,
                            deepLinkRoute = NoticeExpiryHelper.defaultRouteForEvent(role, CommunicationEventType.ROUTINE_CHANGE),
                            sourceTagBn = n.resolvedType.titleBn,
                            isRead = extras.readStates[key] == true,
                            sourceTagEn = n.resolvedType.titleEn
                        )
                    )
                }

                attendance.forEach { n ->
                    val ts = n.createdAt?.toDate()?.time ?: 0L
                    val key = n.dedupeKey.ifBlank { "att_${n.id}" }
                    items.add(
                        UnifiedNotificationItem(
                            dedupeKey = key,
                            category = NotificationCenterFilter.ATTENDANCE,
                            eventType = CommunicationEventType.ATTENDANCE_UPDATE,
                            priority = if (n.resolvedType == AttendanceNotificationType.GUARDIAN_ABSENCE) NoticePriority.IMPORTANT else NoticePriority.NORMAL,
                            title = n.title,
                            message = n.message,
                            timeLabel = n.date.ifBlank { if (ts > 0L) formatter.format(Date(ts)) else trStatic("উপস্থিতি", "Attendance") },
                            timestampMillis = ts,
                            deepLinkRoute = NoticeExpiryHelper.defaultRouteForEvent(role, CommunicationEventType.ATTENDANCE_UPDATE),
                            sourceTagBn = n.resolvedType.titleBn,
                            isRead = extras.readStates[key] == true,
                            sourceTagEn = n.resolvedType.titleEn
                        )
                    )
                }

                extras.exams.forEach { n ->
                    val ts = n.createdAt?.toDate()?.time ?: 0L
                    val key = n.dedupeKey.ifBlank { "exm_${n.id}" }
                    val isResult = n.notificationType.equals(ExamNotificationType.RESULT_PUBLISHED.name, ignoreCase = true)
                    val evType = if (isResult) CommunicationEventType.RESULT_PUBLICATION else CommunicationEventType.EXAM_SCHEDULE
                    items.add(
                        UnifiedNotificationItem(
                            dedupeKey = key,
                            category = NotificationCenterFilter.EXAM,
                            eventType = evType,
                            priority = NoticePriority.IMPORTANT,
                            title = n.title,
                            message = n.message,
                            timeLabel = if (ts > 0L) formatter.format(Date(ts)) else n.examName,
                            timestampMillis = ts,
                            deepLinkRoute = NoticeExpiryHelper.defaultRouteForEvent(role, evType),
                            relatedEntityId = n.examId,
                            sourceTagBn = evType.titleBn,
                            isRead = extras.readStates[key] == true,
                            sourceTagEn = evType.titleEn
                        )
                    )
                }

                extras.homeworks.forEach { n ->
                    val ts = n.createdAt?.toDate()?.time ?: 0L
                    val key = n.dedupeKey.ifBlank { "hw_${n.id}" }
                    val isDeadline = n.resolvedType == HomeworkNotificationType.DEADLINE_REMINDER
                    val evType = if (isDeadline) CommunicationEventType.HOMEWORK_DEADLINE else CommunicationEventType.HOMEWORK_ASSIGNMENT
                    items.add(
                        UnifiedNotificationItem(
                            dedupeKey = key,
                            category = NotificationCenterFilter.HOMEWORK,
                            eventType = evType,
                            priority = if (isDeadline) NoticePriority.IMPORTANT else NoticePriority.NORMAL,
                            title = n.title,
                            message = n.message,
                            timeLabel = n.dueDate.ifBlank { if (ts > 0L) formatter.format(Date(ts)) else trStatic("বাড়ির কাজ", "Homework") },
                            timestampMillis = ts,
                            deepLinkRoute = NoticeExpiryHelper.defaultRouteForEvent(role, evType),
                            relatedEntityId = n.homeworkId,
                            sourceTagBn = n.resolvedType.titleBn,
                            isRead = extras.readStates[key] == true,
                            sourceTagEn = n.resolvedType.titleEn
                        )
                    )
                }

                val sorted = items
                    .distinctBy { it.dedupeKey }
                    .sortedByDescending { it.timestampMillis }

                Pair(sorted, extras.prefs)
            }.collect { (items, prefs) ->
                _uiState.update { it.copy(unifiedNotifications = items) }
                items.filter { !it.isRead && it.dedupeKey !in knownDispatchedKeys }
                    .take(3)
                    .forEach { newItem ->
                        knownDispatchedKeys.add(newItem.dedupeKey)
                        onLocalNotificationDispatch?.invoke(newItem, prefs)
                    }
            }
        }
    }

    // --- NOTICE BOARD ACTIONS ---

    fun setNoticeSearchQuery(query: String) {
        _uiState.update { it.copy(noticeSearchQuery = query) }
    }

    fun setNoticeCategoryFilter(category: NoticeCategory?) {
        _uiState.update { it.copy(noticeCategoryFilter = category) }
    }

    fun setNoticePriorityFilter(priority: NoticePriority?) {
        _uiState.update { it.copy(noticePriorityFilter = priority) }
    }

    fun setShowArchivedNotices(showArchived: Boolean) {
        _uiState.update { it.copy(showArchivedNotices = showArchived) }
    }

    fun clearPendingDeepLinks() {
        _uiState.update { it.copy(pendingNoticeDetailId = "", pendingThreadId = "") }
    }

    fun setDeepLinkTargets(noticeId: String = "", threadId: String = "") {
        _uiState.update { state ->
            val matchedThread = if (threadId.isNotBlank()) {
                state.conversations.firstOrNull { it.id == threadId }
            } else {
                state.activeThread
            }
            if (matchedThread != null && matchedThread.id != state.activeThread?.id) {
                subscribeToThreadMessages(matchedThread)
            }
            state.copy(
                pendingNoticeDetailId = noticeId.ifBlank { state.pendingNoticeDetailId },
                pendingThreadId = if (matchedThread == null) threadId else "",
                activeThread = matchedThread
            )
        }
    }

    fun loadMoreNotices() {
        if (_uiState.value.isLoadingMoreNotices) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreNotices = true) }
            val result = repository.fetchNoticesPage(userProfile, pageSize = 20L, cursor = noticeCursor)
            result.onSuccess { page ->
                noticeCursor = page.nextCursor
                extraPaginatedNotices.update { current ->
                    (current + page.items).distinctBy { it.id }
                }
                _uiState.update {
                    it.copy(
                        isLoadingMoreNotices = false,
                        hasMoreNotices = page.hasMore
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingMoreNotices = false,
                        errorBanner = err.localizedMessage ?: trStatic("আরও নোটিশ লোড করা যায়নি।", "Failed to load more notices.")
                    )
                }
            }
        }
    }

    suspend fun inspectPickedAttachment(uri: Uri): Result<LocalPickedFile> =
        fileGateway.inspectPickedUri(uri)

    fun saveNotice(
        title: String,
        description: String,
        category: NoticeCategory,
        priority: NoticePriority,
        isSystemWide: Boolean,
        targetRoles: List<UserRole>,
        targetClasses: List<String>,
        targetSections: List<String>,
        expiryDate: String?,
        newLocalAttachments: List<LocalPickedFile>,
        existingAttachments: List<CommunicationAttachment>,
        existingNotice: SchoolNoticeBoardRecord? = null,
        onCompleted: () -> Unit = {}
    ) {
        if (title.trim().length < 2 || description.trim().length < 2) {
            _uiState.update { it.copy(errorBanner = trStatic("নোটিশের শিরোনাম ও বিবরণ সঠিকভাবে লিখুন।", "Please enter a valid notice title and description.")) }
            return
        }
        if (targetRoles.isEmpty()) {
            _uiState.update { it.copy(errorBanner = trStatic("কমপক্ষে একটি প্রাপক ভূমিকা নির্বাচন করুন।", "Please select at least one target role.")) }
            return
        }
        val role = userProfile.resolvedRole
        if (role == UserRole.CLASS_TEACHER && targetClasses.isEmpty()) {
            _uiState.update { it.copy(errorBanner = trStatic("শ্রেণি শিক্ষক নোটিশ প্রকাশের জন্য নির্ধারিত শ্রেণি নির্বাচন করা বাধ্যতামূলক।", "Please specify target classes when publishing a class teacher notice.")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingNotice = true, errorBanner = null) }
            val school = if (isSystemWide && role == UserRole.ADMIN) {
                "SYSTEM_WIDE"
            } else {
                userProfile.schoolCode.ifBlank { "UD-101" }
            }
            val tempEntityId = existingNotice?.id?.ifBlank { "nt_${System.currentTimeMillis()}" }
                ?: "nt_${System.currentTimeMillis()}"

            val uploadedList = mutableListOf<CommunicationAttachment>()
            uploadedList.addAll(existingAttachments)

            for (localFile in newLocalAttachments) {
                val up = fileGateway.uploadAttachment(
                    localFile = localFile,
                    scope = CommunicationFileScope.NOTICE_ATTACHMENT,
                    schoolCode = school,
                    entityId = tempEntityId,
                    uploadedByUid = userProfile.userId
                )
                if (up.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmittingNotice = false,
                            errorBanner = up.exceptionOrNull()?.localizedMessage ?: trStatic("সংযুক্তি আপলোড ব্যর্থ।", "Attachment upload failed.")
                        )
                    }
                    return@launch
                }
                uploadedList.add(up.getOrThrow())
            }

            val draftRecord = SchoolNoticeBoardRecord(
                id = existingNotice?.id.orEmpty(),
                title = title.trim(),
                description = description.trim(),
                category = category.name,
                priority = priority.name,
                schoolCode = school,
                isSystemWide = isSystemWide && role == UserRole.ADMIN,
                targetRoles = targetRoles.map { it.name },
                targetClassNames = targetClasses.map { it.trim() }.filter { it.isNotEmpty() },
                targetSectionNames = targetSections.map { it.trim() }.filter { it.isNotEmpty() },
                publishedDate = existingNotice?.publishedDate?.ifBlank { NoticeExpiryHelper.todayIsoDate() }
                    ?: NoticeExpiryHelper.todayIsoDate(),
                expiryDate = expiryDate?.trim()?.takeIf { it.isNotEmpty() },
                status = NoticeStatus.PUBLISHED.name,
                attachments = uploadedList,
                publisherUid = existingNotice?.publisherUid?.ifBlank { userProfile.userId } ?: userProfile.userId,
                publisherName = existingNotice?.publisherName?.ifBlank { userProfile.fullName } ?: userProfile.fullName,
                publisherRole = existingNotice?.publisherRole?.ifBlank { role.name } ?: role.name,
                createdBy = existingNotice?.createdBy.orEmpty(),
                createdAt = existingNotice?.createdAt
            )

            repository.publishNotice(draftRecord, userProfile, existingNotice?.id?.takeIf { it.isNotBlank() })
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingNotice = false,
                            statusBanner = if (existingNotice == null) {
                                trStatic("নোটিশ সফলভাবে প্রকাশিত হয়েছে।", "Notice published successfully.")
                            } else {
                                trStatic("নোটিশ হালনাগাদ হয়েছে।", "Notice updated successfully.")
                            }
                        )
                    }
                    onCompleted()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingNotice = false,
                            errorBanner = err.localizedMessage ?: trStatic("নোটিশ প্রকাশ করা যায়নি।", "Failed to publish notice.")
                        )
                    }
                }
        }
    }

    fun archiveNotice(notice: SchoolNoticeBoardRecord) {
        viewModelScope.launch {
            repository.archiveNotice(notice, userProfile)
                .onSuccess {
                    _uiState.update { it.copy(statusBanner = trStatic("নোটিশ আর্কাইভ করা হয়েছে।", "Notice archived.")) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorBanner = err.localizedMessage ?: trStatic("আর্কাইভ করা যায়নি।", "Failed to archive notice.")) }
                }
        }
    }

    fun deleteNotice(notice: SchoolNoticeBoardRecord) {
        viewModelScope.launch {
            repository.deleteNotice(notice, userProfile)
                .onSuccess {
                    _uiState.update { it.copy(statusBanner = trStatic("নোটিশটি স্থায়ীভাবে মুছে ফেলা হয়েছে।", "Notice deleted permanently.")) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorBanner = err.localizedMessage ?: trStatic("মুছে ফেলা যায়নি।", "Failed to delete notice.")) }
                }
        }
    }

    fun openAttachment(attachment: CommunicationAttachment) {
        viewModelScope.launch {
            fileGateway.downloadOrOpenAttachment(attachment)
                .onSuccess { uri ->
                    _uiState.update {
                        it.copy(openFileEvent = CommunicationOpenFileEvent.OpenLocalUri(uri, attachment.mimeType))
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorBanner = err.localizedMessage ?: trStatic("সংযুক্তি খোলা যায়নি।", "Could not open attachment."))
                    }
                }
        }
    }

    fun consumeOpenFileEvent() {
        _uiState.update { it.copy(openFileEvent = null) }
    }

    // --- MESSAGING ACTIONS ---

    fun setMessagingSearchQuery(query: String) {
        _uiState.update { it.copy(messagingSearchQuery = query) }
    }

    fun startOrOpenConversation(peer: CommunicationDirectoryEntry) {
        if (!AuthorizedMessagingPolicy.canCommunicate(
                userProfile.resolvedRole,
                userProfile.schoolCode,
                peer.resolvedRole,
                peer.schoolCode
            )
        ) {
            _uiState.update { it.copy(errorBanner = trStatic("এই ভূমিকায় সরাসরি বার্তালাপ অনুমোদিত নয়।", "Direct messaging is not permitted for this role.")) }
            return
        }
        viewModelScope.launch {
            repository.openOrCreateConversation(userProfile, peer)
                .onSuccess { thread ->
                    selectThread(thread)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorBanner = err.localizedMessage ?: trStatic("কথোপকথন শুরু করা যায়নি।", "Could not start conversation.")) }
                }
        }
    }

    fun selectThread(thread: ConversationThreadRecord) {
        olderMessageCursor = null
        _uiState.update {
            it.copy(
                activeThread = thread,
                activeMessages = emptyList(),
                olderMessages = emptyList(),
                hasMoreOlderMessages = false
            )
        }
        subscribeToThreadMessages(thread)
    }

    fun closeActiveThread() {
        activeThreadMessagesJob?.cancel()
        activeThreadMessagesJob = null
        olderMessageCursor = null
        _uiState.update {
            it.copy(
                activeThread = null,
                activeMessages = emptyList(),
                olderMessages = emptyList()
            )
        }
    }

    private fun subscribeToThreadMessages(thread: ConversationThreadRecord) {
        activeThreadMessagesJob?.cancel()
        activeThreadMessagesJob = viewModelScope.launch {
            repository.observeThreadMessages(thread.id, limit = 40L)
                .catch { emit(emptyList()) }
                .collect { liveMessages ->
                    _uiState.update { state ->
                        val merged = (state.olderMessages + liveMessages)
                            .distinctBy { it.id.ifBlank { "${it.senderUid}_${it.bodyText.hashCode()}_${it.sentTimeText}" } }
                            .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                        state.copy(
                            activeMessages = merged,
                            hasMoreOlderMessages = liveMessages.size >= 40
                        )
                    }
                    repository.markThreadAsRead(thread, userProfile.userId, liveMessages)
                }
        }
    }

    fun loadOlderMessages() {
        val thread = _uiState.value.activeThread ?: return
        viewModelScope.launch {
            repository.loadOlderMessages(thread.id, olderMessageCursor, pageSize = 25L)
                .onSuccess { page ->
                    olderMessageCursor = page.nextCursor
                    _uiState.update { state ->
                        val merged = (page.items + state.olderMessages + state.activeMessages)
                            .distinctBy { it.id }
                            .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                        state.copy(
                            olderMessages = (page.items + state.olderMessages).distinctBy { it.id },
                            activeMessages = merged,
                            hasMoreOlderMessages = page.hasMore
                        )
                    }
                }
        }
    }

    fun sendMessage(bodyText: String, attachmentFile: LocalPickedFile?) {
        val thread = _uiState.value.activeThread ?: return
        if (thread.isBlocked || thread.isLocked) {
            _uiState.update { it.copy(errorBanner = trStatic("এই কথোপকথনটি ব্লক বা লক করা রয়েছে।", "This conversation is blocked or locked.")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true, errorBanner = null) }
            val uploaded = mutableListOf<CommunicationAttachment>()
            if (attachmentFile != null) {
                val up = fileGateway.uploadAttachment(
                    localFile = attachmentFile,
                    scope = CommunicationFileScope.MESSAGE_ATTACHMENT,
                    schoolCode = thread.schoolCode,
                    entityId = thread.id,
                    uploadedByUid = userProfile.userId,
                    recipientUid = thread.otherParticipantUid(userProfile.userId)
                )
                if (up.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSendingMessage = false,
                            errorBanner = up.exceptionOrNull()?.localizedMessage ?: trStatic("ফাইল আপলোড ব্যর্থ।", "File upload failed.")
                        )
                    }
                    return@launch
                }
                uploaded.add(up.getOrThrow())
            }

            repository.sendMessage(thread, userProfile, bodyText, uploaded)
                .onSuccess {
                    _uiState.update { it.copy(isSendingMessage = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSendingMessage = false,
                            errorBanner = err.localizedMessage ?: trStatic("বার্তা পাঠানো যায়নি।", "Could not send message.")
                        )
                    }
                }
        }
    }

    fun toggleBlockThread(thread: ConversationThreadRecord, block: Boolean) {
        viewModelScope.launch {
            repository.toggleBlockThread(thread, userProfile.userId, block)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            statusBanner = if (block) {
                                trStatic("ব্যবহারকারীকে ব্লক করা হয়েছে।", "User blocked.")
                            } else {
                                trStatic("ব্লক সরানো হয়েছে।", "User unblocked.")
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorBanner = err.localizedMessage ?: trStatic("সম্পন্ন করা যায়নি।", "Action failed.")) }
                }
        }
    }

    fun reportThread(thread: ConversationThreadRecord, reason: String) {
        val excerpt = _uiState.value.activeMessages.lastOrNull()?.bodyText ?: thread.lastMessagePreview
        viewModelScope.launch {
            repository.reportThread(thread, userProfile, reason, excerpt)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            statusBanner = trStatic(
                                "নিরাপত্তা রিপোর্ট অ্যাডমিনের নিকট পাঠানো হয়েছে।",
                                "Safety report sent to administration."
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorBanner = err.localizedMessage ?: trStatic("রিপোর্ট পাঠানো যায়নি।", "Could not submit report.")) }
                }
        }
    }

    fun resolveModeration(
        thread: ConversationThreadRecord,
        reportId: String?,
        newStatus: ModerationStatus,
        note: String
    ) {
        viewModelScope.launch {
            repository.resolveModeration(thread, reportId, newStatus, note, userProfile)
                .onSuccess {
                    _uiState.update { it.copy(statusBanner = trStatic("মডারেশন সিদ্ধান্ত সংরক্ষিত হয়েছে।", "Moderation decision saved.")) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorBanner = err.localizedMessage ?: trStatic("মডারেশন আপডেট ব্যর্থ।", "Moderation update failed.")) }
                }
        }
    }

    // --- UNIFIED NOTIFICATION CENTER & PREFERENCES ---

    fun setNotificationFilter(filter: NotificationCenterFilter) {
        _uiState.update { it.copy(notificationFilter = filter) }
    }

    fun markNotificationRead(dedupeKey: String, isRead: Boolean) {
        viewModelScope.launch {
            repository.setNotificationReadState(userProfile.userId, dedupeKey, isRead)
        }
    }

    fun markAllNotificationsRead() {
        val keys = _uiState.value.unifiedNotifications.filter { !it.isRead }.map { it.dedupeKey }
        if (keys.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsRead(userProfile.userId, keys)
                .onSuccess {
                    _uiState.update {
                        it.copy(statusBanner = trStatic("সকল বিজ্ঞপ্তি পঠিত হিসেবে চিহ্নিত হয়েছে।", "All notifications marked as read."))
                    }
                }
        }
    }

    fun updateNotificationPreferences(newState: NotificationPreferencesState) {
        viewModelScope.launch {
            preferencesRepository.updatePreferences(newState)
            repository.syncNotificationPreferencesToCloud(userProfile.userId, newState)
            _uiState.update { it.copy(statusBanner = trStatic("বিজ্ঞপ্তি পছন্দসমূহ সংরক্ষিত হয়েছে।", "Notification preferences saved.")) }
        }
    }

    fun dismissBanners() {
        _uiState.update { it.copy(statusBanner = null, errorBanner = null) }
    }

    private data class NotificationBundleExtras(
        val exams: List<com.example.model.ExamNotificationRecord>,
        val homeworks: List<com.example.model.HomeworkNotificationRecord>,
        val readStates: Map<String, Boolean>,
        val prefs: NotificationPreferencesState
    )

    class Factory(
        private val repository: CommunicationRepository,
        private val fileGateway: CommunicationFileGateway,
        private val preferencesRepository: NotificationPreferencesRepository,
        private val userProfile: SchoolUserProfile,
        private val linkedClasses: List<String> = emptyList(),
        private val initialNoticeId: String = "",
        private val initialThreadId: String = "",
        private val onLocalNotificationDispatch: ((UnifiedNotificationItem, NotificationPreferencesState) -> Unit)? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CommunicationViewModel(
                repository = repository,
                fileGateway = fileGateway,
                preferencesRepository = preferencesRepository,
                userProfile = userProfile,
                linkedClasses = linkedClasses,
                initialNoticeId = initialNoticeId,
                initialThreadId = initialThreadId,
                onLocalNotificationDispatch = onLocalNotificationDispatch
            ) as T
        }
    }
}
