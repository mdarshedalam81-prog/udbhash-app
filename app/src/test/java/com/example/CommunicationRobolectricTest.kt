package com.example

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.CommunicationFileGateway
import com.example.data.CommunicationFileScope
import com.example.data.CommunicationRepository
import com.example.data.InMemoryNotificationPreferencesRepository
import com.example.data.LocalPickedFile
import com.example.data.PaginatedMessagesResult
import com.example.data.PaginatedNoticesResult
import com.example.data.StaffRepository
import com.example.messaging.UdbhashNotificationManager
import com.example.model.AccountStatus
import com.example.model.AllowedMessagingPairType
import com.example.model.AttendanceNotificationRecord
import com.example.model.AttendanceNotificationType
import com.example.model.AuthorizedMessagingPolicy
import com.example.model.CommunicationAttachment
import com.example.model.CommunicationAttachmentValidator
import com.example.model.CommunicationDeepLink
import com.example.model.CommunicationDirectoryEntry
import com.example.model.CommunicationEventType
import com.example.model.CommunicationIdFactory
import com.example.model.CommunicationNotificationRecord
import com.example.model.ConversationThreadRecord
import com.example.model.DirectMessageRecord
import com.example.model.ExamNotificationRecord
import com.example.model.ExamNotificationType
import com.example.model.HolidayItem
import com.example.model.HomeworkNotificationRecord
import com.example.model.HomeworkNotificationType
import com.example.model.ModerationReportRecord
import com.example.model.ModerationStatus
import com.example.model.NoticeCategory
import com.example.model.NoticeExpiryHelper
import com.example.model.NoticePriority
import com.example.model.NoticeStatus
import com.example.model.NotificationCenterFilter
import com.example.model.NotificationPreferencesState
import com.example.model.OfficialDocument
import com.example.model.RoutineCalendarNotification
import com.example.model.RoutineNotificationType
import com.example.model.SchoolNotice
import com.example.model.SchoolNoticeBoardRecord
import com.example.model.SchoolUserProfile
import com.example.model.StaffAdminMessage
import com.example.model.StaffAssignedDuty
import com.example.model.StaffAttendanceRecord
import com.example.model.StaffLeaveRequest
import com.example.model.StaffSalaryRecord
import com.example.model.UnifiedNotificationItem
import com.example.model.UserRole
import com.example.ui.communication.CommunicationViewModel
import com.example.ui.communication.MessagingHubScreen
import com.example.ui.communication.NotificationCenterScreen
import com.example.ui.dashboard.StaffViewModel
import com.example.ui.navigation.UdbhashRoleNavigationScaffold
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CommunicationRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `notice expiry and role class visibility policy filters notices accurately`() {
        val today = "2026-12-08"
        assertFalse(NoticeExpiryHelper.isNoticeExpired(null, today))
        assertFalse(NoticeExpiryHelper.isNoticeExpired("2026-12-08", today))
        assertFalse(NoticeExpiryHelper.isNoticeExpired("2026-12-10", today))
        assertTrue(NoticeExpiryHelper.isNoticeExpired("2026-12-07", today))

        val classNineNotice = SchoolNoticeBoardRecord(
            id = "nt_1",
            title = "নবম শ্রেণির বিশেষ ক্লাস",
            description = "আগামীকাল অতিরিক্ত গণিত ক্লাস হবে।",
            schoolCode = "UD-101",
            isSystemWide = false,
            targetRoles = listOf(UserRole.GUARDIAN.name, UserRole.CLASS_TEACHER.name, UserRole.SUBJECT_TEACHER.name),
            targetClassNames = listOf("নবম শ্রেণি"),
            publishedDate = "2026-12-08",
            status = NoticeStatus.PUBLISHED.name,
            publisherUid = "adm_1"
        )
        val systemNotice = SchoolNoticeBoardRecord(
            id = "nt_sys",
            title = "কেন্দ্রীয় সার্ভার রক্ষণাবেক্ষণ",
            description = "রাত ১২টায় রক্ষণাবেক্ষণ কাজ চলবে।",
            schoolCode = "SYSTEM_WIDE",
            isSystemWide = true,
            targetRoles = listOf(
                UserRole.HEAD_TEACHER.name,
                UserRole.CLASS_TEACHER.name,
                UserRole.GUARDIAN.name,
                UserRole.STAFF.name,
                UserRole.EDUCATION_ENTHUSIAST.name
            ),
            publishedDate = "2026-12-08",
            status = NoticeStatus.PUBLISHED.name,
            publisherUid = "sa_1"
        )

        val guardianClassNine = SchoolUserProfile(
            userId = "gua_9",
            schoolCode = "UD-101",
            role = UserRole.GUARDIAN.name,
            accountStatus = AccountStatus.APPROVED.name
        )
        val guardianOtherSchool = SchoolUserProfile(
            userId = "gua_other",
            schoolCode = "UD-999",
            role = UserRole.GUARDIAN.name,
            accountStatus = AccountStatus.APPROVED.name
        )
        val enthusiastOtherSchool = SchoolUserProfile(
            userId = "ent_other",
            schoolCode = "UD-999",
            role = UserRole.EDUCATION_ENTHUSIAST.name,
            accountStatus = AccountStatus.APPROVED.name
        )
        val teacherClassTen = SchoolUserProfile(
            userId = "tea_10",
            schoolCode = "UD-101",
            role = UserRole.CLASS_TEACHER.name,
            assignedClasses = "দশম শ্রেণি",
            accountStatus = AccountStatus.APPROVED.name
        )
        val admin = SchoolUserProfile(
            userId = "sa_1",
            schoolCode = "HQ",
            role = UserRole.ADMIN.name,
            accountStatus = AccountStatus.APPROVED.name
        )

        assertTrue(NoticeExpiryHelper.isNoticeVisibleToUser(classNineNotice, guardianClassNine, listOf("নবম শ্রেণি")))
        assertFalse(NoticeExpiryHelper.isNoticeVisibleToUser(classNineNotice, guardianClassNine, listOf("অষ্টম শ্রেণি")))
        assertFalse(NoticeExpiryHelper.isNoticeVisibleToUser(classNineNotice, guardianOtherSchool, listOf("নবম শ্রেণি")))
        assertFalse(NoticeExpiryHelper.isNoticeVisibleToUser(classNineNotice, teacherClassTen))
        assertTrue(NoticeExpiryHelper.isNoticeVisibleToUser(systemNotice, guardianOtherSchool))
        assertTrue(NoticeExpiryHelper.isNoticeVisibleToUser(systemNotice, enthusiastOtherSchool))
        assertTrue(NoticeExpiryHelper.isNoticeVisibleToUser(classNineNotice, admin))
    }

    @Test
    fun `authorized messaging policy enforces allowed pairs, school isolation, and deterministic thread ids`() {
        assertEquals(
            AllowedMessagingPairType.TEACHER_GUARDIAN,
            AuthorizedMessagingPolicy.resolveAllowedPairType(UserRole.TEACHER, UserRole.GUARDIAN)
        )
        assertEquals(
            AllowedMessagingPairType.ADMIN_TEACHER,
            AuthorizedMessagingPolicy.resolveAllowedPairType(UserRole.SCHOOL_ADMIN, UserRole.TEACHER)
        )
        assertEquals(
            AllowedMessagingPairType.ADMIN_STAFF,
            AuthorizedMessagingPolicy.resolveAllowedPairType(UserRole.STAFF, UserRole.SCHOOL_ADMIN)
        )

        assertTrue(AuthorizedMessagingPolicy.canCommunicate(UserRole.TEACHER, "UD-101", UserRole.GUARDIAN, "UD-101"))
        assertTrue(AuthorizedMessagingPolicy.canCommunicate(UserRole.SCHOOL_ADMIN, "UD-101", UserRole.TEACHER, "UD-101"))
        assertTrue(AuthorizedMessagingPolicy.canCommunicate(UserRole.SCHOOL_ADMIN, "UD-101", UserRole.STAFF, "UD-101"))
        assertTrue(AuthorizedMessagingPolicy.canCommunicate(UserRole.SUPER_ADMIN, "HQ", UserRole.TEACHER, "UD-101"))

        // Disallowed pairs & cross-school
        assertFalse(AuthorizedMessagingPolicy.canCommunicate(UserRole.STUDENT, "UD-101", UserRole.TEACHER, "UD-101"))
        assertFalse(AuthorizedMessagingPolicy.canCommunicate(UserRole.GUARDIAN, "UD-101", UserRole.GUARDIAN, "UD-101"))
        assertFalse(AuthorizedMessagingPolicy.canCommunicate(UserRole.GUARDIAN, "UD-101", UserRole.STAFF, "UD-101"))
        assertFalse(AuthorizedMessagingPolicy.canCommunicate(UserRole.TEACHER, "UD-101", UserRole.STAFF, "UD-101"))
        assertFalse(AuthorizedMessagingPolicy.canCommunicate(UserRole.TEACHER, "UD-101", UserRole.GUARDIAN, "UD-202"))

        assertEquals(
            CommunicationIdFactory.threadId("uid_alpha", "uid_beta"),
            CommunicationIdFactory.threadId("uid_beta", "uid_alpha")
        )
    }

    @Test
    fun `attachment validator enforces size limits and allowed formats`() {
        assertNull(CommunicationAttachmentValidator.validateFile("notice.pdf", "application/pdf", 250_000L))
        assertNull(CommunicationAttachmentValidator.validateFile("photo.jpg", "image/jpeg", 2_000_000L))
        assertNull(CommunicationAttachmentValidator.validateFile("sheet.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", 100_000L))

        assertNotNull(CommunicationAttachmentValidator.validateFile("virus.exe", "application/x-msdownload", 1024L))
        assertNotNull(CommunicationAttachmentValidator.validateFile("huge.pdf", "application/pdf", 12L * 1024L * 1024L))
        assertNotNull(CommunicationAttachmentValidator.validateFile("empty.pdf", "application/pdf", 0L))
    }

    @Test
    fun `notification preferences, deduplication, channels, and deep link intent parsing work reliably`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        UdbhashNotificationManager.ensureChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertNotNull(manager.getNotificationChannel(UdbhashNotificationManager.CHANNEL_URGENT_NOTICES))
        assertNotNull(manager.getNotificationChannel(UdbhashNotificationManager.CHANNEL_GENERAL_ACADEMIC))
        assertNotNull(manager.getNotificationChannel(UdbhashNotificationManager.CHANNEL_DIRECT_MESSAGES))

        val prefsDisabledWithUrgentBypass = NotificationPreferencesState(
            pushEnabled = false,
            urgentOnlyBypass = true,
            examAlerts = false
        )
        assertTrue(prefsDisabledWithUrgentBypass.isEventAllowed(CommunicationEventType.URGENT_ANNOUNCEMENT, NoticePriority.URGENT))
        assertFalse(prefsDisabledWithUrgentBypass.isEventAllowed(CommunicationEventType.EXAM_SCHEDULE, NoticePriority.NORMAL))

        val key = "dedupe_exam_2026_1"
        assertFalse(UdbhashNotificationManager.isKeyAlreadyDelivered(context, key))
        UdbhashNotificationManager.markKeyDelivered(context, key)
        assertTrue(UdbhashNotificationManager.isKeyAlreadyDelivered(context, key))

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(UdbhashNotificationManager.EXTRA_DEEP_LINK_ROUTE, "tea_notices")
            putExtra(UdbhashNotificationManager.EXTRA_NOTICE_ID, "nt_99")
            putExtra(UdbhashNotificationManager.EXTRA_THREAD_ID, "")
        }
        val parsed = UdbhashNotificationManager.extractDeepLinkFromIntent(intent)
        assertNotNull(parsed)
        assertEquals("tea_notices", parsed?.route)
        assertEquals("nt_99", parsed?.noticeId)
        assertEquals("", parsed?.threadId)
    }

    @Test
    fun `communication viewmodel publishes notices, enforces messaging moderation, and aggregates unified notifications`() = runTest {
        val repo = FakeCommunicationRepository()
        val prefsRepo = InMemoryNotificationPreferencesRepository()
        val dispatched = mutableListOf<UnifiedNotificationItem>()
        val teacherProfile = SchoolUserProfile(
            userId = "tea_1",
            fullName = "মোঃ মামুন",
            schoolCode = "UD-101",
            role = UserRole.TEACHER.name,
            assignedClasses = "নবম শ্রেণি",
            accountStatus = AccountStatus.APPROVED.name
        )

        val vm = CommunicationViewModel(
            repository = repo,
            fileGateway = FakeCommunicationFileGateway(),
            preferencesRepository = prefsRepo,
            userProfile = teacherProfile,
            onLocalNotificationDispatch = { item, _ -> dispatched.add(item) }
        )
        advanceUntilIdle()

        // 1. Unified notifications from all modules are aggregated & local dispatch runs once per key
        val stateInitial = vm.uiState.value
        assertEquals(3, stateInitial.unifiedNotifications.size)
        assertEquals(3, stateInitial.unreadNotificationsCount)
        assertEquals(3, dispatched.size)

        // Filter & mark all as read
        vm.setNotificationFilter(NotificationCenterFilter.EXAM)
        assertEquals(1, vm.uiState.value.filteredNotifications.size)
        vm.setNotificationFilter(NotificationCenterFilter.ALL)
        vm.markAllNotificationsRead()
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.unreadNotificationsCount)

        // 2. Teacher publishes a class-scoped notice with attachment
        val localFile = LocalPickedFile(
            fileName = "routine.pdf",
            mimeType = "application/pdf",
            sizeBytes = 4096L,
            uriString = "content://udbhash/routine.pdf"
        )
        vm.saveNotice(
            title = "নবম শ্রেণির অ্যাসাইনমেন্ট বিজ্ঞপ্তি",
            description = "আগামী রবিবারের মধ্যে পদার্থবিজ্ঞান খাতা জমা দিন।",
            category = NoticeCategory.ACADEMIC,
            priority = NoticePriority.IMPORTANT,
            isSystemWide = false,
            targetRoles = listOf(UserRole.STUDENT, UserRole.GUARDIAN),
            targetClasses = listOf("নবম শ্রেণি"),
            targetSections = listOf("ক"),
            expiryDate = "2026-12-30",
            newLocalAttachments = listOf(localFile),
            existingAttachments = emptyList()
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value.notices.any { it.title == "নবম শ্রেণির অ্যাসাইনমেন্ট বিজ্ঞপ্তি" })
        vm.setNoticeSearchQuery("অ্যাসাইনমেন্ট")
        assertEquals(1, vm.uiState.value.filteredNotices.size)
        vm.setNoticeSearchQuery("")

        // Archive notice and verify archive filter
        val createdNotice = vm.uiState.value.notices.first { it.title == "নবম শ্রেণির অ্যাসাইনমেন্ট বিজ্ঞপ্তি" }
        vm.archiveNotice(createdNotice)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.filteredNotices.any { it.id == createdNotice.id })
        vm.setShowArchivedNotices(true)
        assertTrue(vm.uiState.value.filteredNotices.any { it.id == createdNotice.id })
        vm.setShowArchivedNotices(false)

        // 3. Open authorized Guardian conversation & send message
        val guardianPeer = CommunicationDirectoryEntry(
            id = "gua_1",
            uid = "gua_1",
            schoolCode = "UD-101",
            displayName = "আবদুল করিম (অভিভাবক)",
            role = UserRole.GUARDIAN.name,
            contextLabel = "অভিভাবক"
        )
        vm.startOrOpenConversation(guardianPeer)
        advanceUntilIdle()

        val activeThread = vm.uiState.value.activeThread
        assertNotNull(activeThread)
        vm.sendMessage("আরিয়ানের ক্লাস পারফরম্যান্স বেশ ভালো হয়েছে।", null)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.activeMessages.any { it.bodyText.contains("পারফরম্যান্স") })

        // Report and block thread
        vm.reportThread(activeThread!!, "স্প্যাম বার্তা যাচাই")
        vm.toggleBlockThread(activeThread, true)
        advanceUntilIdle()
        assertTrue(repo.reportsFlow.value.isNotEmpty())
        assertTrue(vm.uiState.value.activeThread!!.isBlocked)

        // Sending while blocked shows error banner instead of writing
        vm.sendMessage("ব্লক অবস্থায় বার্তা", null)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.errorBanner)

        // 4. Update preferences
        vm.updateNotificationPreferences(NotificationPreferencesState(pushEnabled = false, urgentOnlyBypass = true))
        advanceUntilIdle()
        assertFalse(vm.uiState.value.notificationPreferences.pushEnabled)
    }

    @Test
    fun `super admin opens central notice board and student messaging is blocked in compose UI`() {
        val fakeRepo = FakeCommunicationRepository()
        val prefsRepo = InMemoryNotificationPreferencesRepository()
        val superAdminProfile = SchoolUserProfile(
            userId = "sa_1",
            fullName = "কেন্দ্রীয় সুপার অ্যাডমিন",
            schoolCode = "HQ",
            role = UserRole.SUPER_ADMIN.name,
            accountStatus = AccountStatus.APPROVED.name
        )
        val staffVm = StaffViewModel(FakeEmptyStaffRepository(), "sa_1", "কেন্দ্রীয় সুপার অ্যাডমিন")

        composeTestRule.setContent {
            MyApplicationTheme {
                UdbhashRoleNavigationScaffold(
                    profile = superAdminProfile,
                    staffViewModel = staffVm,
                    communicationRepository = fakeRepo,
                    communicationFileGateway = FakeCommunicationFileGateway(),
                    notificationPreferencesRepository = prefsRepo,
                    onSignOutClick = {}
                )
            }
        }
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        // Navigate to Super Admin Smart Notice Board
        composeTestRule.onNodeWithTag("super_admin_dashboard_list")
            .performScrollToNode(hasTestTag("sa_open_notice_board_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sa_open_notice_board_button").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_screen_sa_notices").assertIsDisplayed()
        composeTestRule.onNodeWithTag("publish_notice_fab").assertIsDisplayed()

        // Switch role preview to EDUCATION_ENTHUSIAST and open Messages -> restricted banner shown
        composeTestRule.onNodeWithTag("role_preview_EDUCATION_ENTHUSIAST").performScrollTo().performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("top_bar_messages_button").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("messaging_student_disabled_card").assertIsDisplayed()
    }

    @Test
    fun `guardian messaging hub and notification center UI display live entries and filter chips`() {
        val fakeRepo = FakeCommunicationRepository()
        val guardianProfile = SchoolUserProfile(
            userId = "gua_1",
            fullName = "আবদুল করিম",
            schoolCode = "UD-101",
            role = UserRole.GUARDIAN.name,
            accountStatus = AccountStatus.APPROVED.name
        )
        val vm = CommunicationViewModel(
            repository = fakeRepo,
            fileGateway = FakeCommunicationFileGateway(),
            preferencesRepository = InMemoryNotificationPreferencesRepository(),
            userProfile = guardianProfile
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                NotificationCenterScreen(
                    viewModel = vm,
                    onNavigateDeepLink = { _, _ -> }
                )
            }
        }
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("notification_center_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("notification_center_list")
            .performScrollToNode(hasTestTag("notification_card_cn_urgent_1"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notification_card_cn_urgent_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("notification_center_list")
            .performScrollToNode(hasTestTag("mark_all_notifications_read_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mark_all_notifications_read_button").performClick()
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        assertEquals(0, vm.uiState.value.unreadNotificationsCount)
    }

    private class FakeCommunicationFileGateway : CommunicationFileGateway {
        override suspend fun inspectPickedUri(uri: Uri): Result<LocalPickedFile> =
            Result.success(LocalPickedFile("sample.pdf", "application/pdf", 1024L, uri.toString()))

        override suspend fun uploadAttachment(
            localFile: LocalPickedFile,
            scope: CommunicationFileScope,
            schoolCode: String,
            entityId: String,
            uploadedByUid: String,
            recipientUid: String
        ): Result<CommunicationAttachment> = Result.success(
            CommunicationAttachment(
                fileName = localFile.fileName,
                mimeType = localFile.mimeType,
                sizeBytes = localFile.sizeBytes,
                storagePath = "fake/${localFile.fileName}",
                uploadedByUid = uploadedByUid,
                localUriString = localFile.uriString
            )
        )

        override suspend fun downloadOrOpenAttachment(attachment: CommunicationAttachment): Result<Uri> =
            Result.success(Uri.parse(attachment.localUriString.ifBlank { "content://udbhash/${attachment.fileName}" }))

        override fun createOpenFileIntent(uri: Uri, mimeType: String): Intent = Intent(Intent.ACTION_VIEW, uri)
    }

    private class FakeCommunicationRepository : CommunicationRepository {
        val noticesFlow = MutableStateFlow<List<SchoolNoticeBoardRecord>>(emptyList())
        val directoryFlow = MutableStateFlow(
            listOf(
                CommunicationDirectoryEntry(
                    id = "tea_1",
                    uid = "tea_1",
                    schoolCode = "UD-101",
                    displayName = "মোঃ মামুন",
                    role = UserRole.TEACHER.name,
                    contextLabel = "নবম শ্রেণি"
                ),
                CommunicationDirectoryEntry(
                    id = "gua_1",
                    uid = "gua_1",
                    schoolCode = "UD-101",
                    displayName = "আবদুল করিম",
                    role = UserRole.GUARDIAN.name,
                    contextLabel = "অভিভাবক"
                )
            )
        )
        val threadsFlow = MutableStateFlow<List<ConversationThreadRecord>>(emptyList())
        val messagesMap = mutableMapOf<String, MutableStateFlow<List<DirectMessageRecord>>>()
        val reportsFlow = MutableStateFlow<List<ModerationReportRecord>>(emptyList())
        val readStatesFlow = MutableStateFlow<Map<String, Boolean>>(emptyMap())

        private val commNotifications = MutableStateFlow(
            listOf(
                CommunicationNotificationRecord(
                    id = "cn_1",
                    dedupeKey = "cn_urgent_1",
                    eventType = CommunicationEventType.URGENT_ANNOUNCEMENT.name,
                    priority = NoticePriority.URGENT.name,
                    schoolCode = "UD-101",
                    title = "জরুরি: বিদ্যালয় সময়সূচি পরিবর্তন",
                    message = "আগামীকাল সকাল ৯টায় অ্যাসেম্বলি শুরু হবে।",
                    targetRoles = listOf("TEACHER", "STUDENT", "GUARDIAN"),
                    deepLinkRoute = "notifications",
                    relatedEntityId = "nt_1",
                    createdAt = Timestamp(Date())
                )
            )
        )

        private val examNotifications = MutableStateFlow(
            listOf(
                ExamNotificationRecord(
                    id = "ex_1",
                    dedupeKey = "ex_sched_1",
                    examId = "exam_annual_2026",
                    examName = "বার্ষিক পরীক্ষা",
                    notificationType = ExamNotificationType.EXAM_ROUTINE.name,
                    title = "বার্ষিক পরীক্ষার রুটিন প্রকাশিত",
                    message = "দশম শ্রেণির রুটিন ডাউনলোড করা যাবে।",
                    targetRoles = listOf("TEACHER", "STUDENT", "GUARDIAN"),
                    createdAt = Timestamp(Date())
                )
            )
        )

        private val homeworkNotifications = MutableStateFlow(
            listOf(
                HomeworkNotificationRecord(
                    id = "hw_1",
                    dedupeKey = "hw_assign_1",
                    homeworkId = "hw_math_4",
                    homeworkTitle = "অধ্যায় ৪ অনুশীলনী",
                    notificationType = HomeworkNotificationType.NEW_HOMEWORK.name,
                    title = "নতুন গণিত বাড়ির কাজ",
                    message = "অধ্যায় ৪ অনুশীলনী জমা দিতে হবে।",
                    targetRoles = listOf("TEACHER", "STUDENT", "GUARDIAN"),
                    createdAt = Timestamp(Date())
                )
            )
        )

        override fun observeSchoolNotices(profile: SchoolUserProfile?): Flow<List<SchoolNoticeBoardRecord>> = noticesFlow

        override suspend fun fetchNoticesPage(
            profile: SchoolUserProfile?,
            pageSize: Long,
            cursor: DocumentSnapshot?
        ): Result<PaginatedNoticesResult> = Result.success(PaginatedNoticesResult(noticesFlow.value, null, false))

        override suspend fun publishNotice(
            notice: SchoolNoticeBoardRecord,
            actorProfile: SchoolUserProfile,
            existingId: String?
        ): Result<String> {
            val id = existingId ?: "nt_${noticesFlow.value.size + 1}"
            val saved = notice.copy(id = id, createdBy = actorProfile.userId, createdAt = Timestamp(Date()))
            noticesFlow.value = listOf(saved) + noticesFlow.value.filterNot { it.id == id }
            return Result.success(id)
        }

        override suspend fun archiveNotice(notice: SchoolNoticeBoardRecord, actorProfile: SchoolUserProfile): Result<Unit> {
            noticesFlow.value = noticesFlow.value.map {
                if (it.id == notice.id) it.copy(status = NoticeStatus.ARCHIVED.name) else it
            }
            return Result.success(Unit)
        }

        override suspend fun deleteNotice(notice: SchoolNoticeBoardRecord, actorProfile: SchoolUserProfile): Result<Unit> {
            noticesFlow.value = noticesFlow.value.filterNot { it.id == notice.id }
            return Result.success(Unit)
        }

        override suspend fun syncOwnDirectoryEntry(
            profile: SchoolUserProfile,
            contextLabel: String,
            linkedClasses: List<String>
        ): Result<Unit> = Result.success(Unit)

        override fun observeDirectoryPeers(profile: SchoolUserProfile?): Flow<List<CommunicationDirectoryEntry>> = directoryFlow

        override fun observeMyConversations(uid: String): Flow<List<ConversationThreadRecord>> =
            threadsFlow.map { list -> list.filter { uid in it.participantUids } }

        override fun observeModerationConversations(schoolCode: String, isSuperAdmin: Boolean): Flow<List<ConversationThreadRecord>> =
            threadsFlow

        override fun observeModerationReports(schoolCode: String, isSuperAdmin: Boolean): Flow<List<ModerationReportRecord>> =
            reportsFlow

        override suspend fun openOrCreateConversation(
            myProfile: SchoolUserProfile,
            peerEntry: CommunicationDirectoryEntry
        ): Result<ConversationThreadRecord> {
            val pairType = AuthorizedMessagingPolicy.resolveAllowedPairType(myProfile.resolvedRole, peerEntry.resolvedRole)
                ?: return Result.failure(IllegalStateException("অননুমোদিত বার্তালাপ"))
            val tid = CommunicationIdFactory.threadId(myProfile.userId, peerEntry.uid)
            val existing = threadsFlow.value.firstOrNull { it.id == tid }
            if (existing != null) return Result.success(existing)
            val created = ConversationThreadRecord(
                id = tid,
                schoolCode = myProfile.schoolCode,
                allowedPairType = pairType.name,
                participantUids = listOf(myProfile.userId, peerEntry.uid).sorted(),
                participantRoles = mapOf(myProfile.userId to myProfile.role, peerEntry.uid to peerEntry.role),
                participantNames = mapOf(myProfile.userId to myProfile.fullName, peerEntry.uid to peerEntry.displayName),
                participantContexts = mapOf(myProfile.userId to myProfile.resolvedRole.titleBn, peerEntry.uid to peerEntry.contextLabel),
                createdBy = myProfile.userId,
                createdAt = Timestamp(Date()),
                updatedAt = Timestamp(Date())
            )
            threadsFlow.value = listOf(created) + threadsFlow.value
            messagesMap.getOrPut(tid) { MutableStateFlow(emptyList()) }
            return Result.success(created)
        }

        override fun observeThreadMessages(threadId: String, limit: Long): Flow<List<DirectMessageRecord>> =
            messagesMap.getOrPut(threadId) { MutableStateFlow(emptyList()) }

        override suspend fun loadOlderMessages(
            threadId: String,
            cursor: DocumentSnapshot?,
            pageSize: Long
        ): Result<PaginatedMessagesResult> = Result.success(PaginatedMessagesResult())

        override suspend fun sendMessage(
            thread: ConversationThreadRecord,
            senderProfile: SchoolUserProfile,
            bodyText: String,
            attachments: List<CommunicationAttachment>
        ): Result<Unit> {
            val flow = messagesMap.getOrPut(thread.id) { MutableStateFlow(emptyList()) }
            val msg = DirectMessageRecord(
                id = "msg_${flow.value.size + 1}",
                threadId = thread.id,
                schoolCode = thread.schoolCode,
                participantUids = thread.participantUids,
                senderUid = senderProfile.userId,
                senderName = senderProfile.fullName,
                senderRole = senderProfile.role,
                bodyText = bodyText,
                attachments = attachments,
                readByUids = listOf(senderProfile.userId),
                sentTimeText = "10:00 AM",
                createdAt = Timestamp(Date())
            )
            flow.value = flow.value + msg
            threadsFlow.value = threadsFlow.value.map {
                if (it.id == thread.id) it.copy(lastMessagePreview = bodyText, lastMessageSenderUid = senderProfile.userId) else it
            }
            return Result.success(Unit)
        }

        override suspend fun markThreadAsRead(
            thread: ConversationThreadRecord,
            myUid: String,
            messages: List<DirectMessageRecord>
        ): Result<Unit> = Result.success(Unit)

        override suspend fun toggleBlockThread(thread: ConversationThreadRecord, myUid: String, block: Boolean): Result<Unit> {
            threadsFlow.value = threadsFlow.value.map { t ->
                if (t.id == thread.id) {
                    val updated = if (block) (t.blockedByUids + myUid).distinct() else t.blockedByUids.filterNot { it == myUid }
                    t.copy(blockedByUids = updated)
                } else t
            }
            return Result.success(Unit)
        }

        override suspend fun reportThread(
            thread: ConversationThreadRecord,
            reporterProfile: SchoolUserProfile,
            reason: String,
            excerpt: String
        ): Result<Unit> {
            val rep = ModerationReportRecord(
                id = "rep_${reportsFlow.value.size + 1}",
                threadId = thread.id,
                schoolCode = thread.schoolCode,
                reporterUid = reporterProfile.userId,
                reporterName = reporterProfile.fullName,
                reportedUid = thread.otherParticipantUid(reporterProfile.userId),
                reportedName = thread.otherParticipantName(reporterProfile.userId),
                reason = reason,
                excerpt = excerpt
            )
            reportsFlow.value = listOf(rep) + reportsFlow.value
            return Result.success(Unit)
        }

        override suspend fun resolveModeration(
            thread: ConversationThreadRecord,
            reportId: String?,
            newStatus: ModerationStatus,
            resolutionNote: String,
            adminProfile: SchoolUserProfile
        ): Result<Unit> {
            threadsFlow.value = threadsFlow.value.map {
                if (it.id == thread.id) it.copy(moderationStatus = newStatus.name, moderationNote = resolutionNote) else it
            }
            return Result.success(Unit)
        }

        override fun observeCommunicationNotifications(profile: SchoolUserProfile?): Flow<List<CommunicationNotificationRecord>> = commNotifications
        override fun observeRoutineNotifications(profile: SchoolUserProfile?): Flow<List<RoutineCalendarNotification>> = flowOf(emptyList())
        override fun observeAttendanceNotifications(profile: SchoolUserProfile?): Flow<List<AttendanceNotificationRecord>> = flowOf(emptyList())
        override fun observeExamNotifications(profile: SchoolUserProfile?): Flow<List<ExamNotificationRecord>> = examNotifications
        override fun observeHomeworkNotifications(profile: SchoolUserProfile?): Flow<List<HomeworkNotificationRecord>> = homeworkNotifications
        override fun observeNotificationReadStates(uid: String): Flow<Map<String, Boolean>> = readStatesFlow

        override suspend fun setNotificationReadState(uid: String, dedupeKey: String, isRead: Boolean): Result<Unit> {
            readStatesFlow.value = readStatesFlow.value + (dedupeKey to isRead)
            return Result.success(Unit)
        }

        override suspend fun markAllNotificationsRead(uid: String, dedupeKeys: List<String>): Result<Unit> {
            readStatesFlow.value = readStatesFlow.value + dedupeKeys.associateWith { true }
            return Result.success(Unit)
        }

        override suspend fun syncNotificationPreferencesToCloud(uid: String, prefs: NotificationPreferencesState): Result<Unit> =
            Result.success(Unit)

        override suspend fun syncFcmToken(token: String): Result<Unit> = Result.success(Unit)
    }

    private class FakeEmptyStaffRepository : StaffRepository {
        override fun observeAttendance(userId: String): Flow<List<StaffAttendanceRecord>> = flowOf(emptyList())
        override suspend fun checkInToday(userId: String, notes: String?): Result<Unit> = Result.success(Unit)
        override suspend fun checkOutToday(userId: String, attendanceId: String): Result<Unit> = Result.success(Unit)
        override fun observeLeaveRequests(userId: String): Flow<List<StaffLeaveRequest>> = flowOf(emptyList())
        override suspend fun submitLeaveRequest(
            userId: String,
            leaveType: String,
            startDate: String,
            endDate: String,
            daysCount: Long,
            reason: String
        ): Result<Unit> = Result.success(Unit)
        override fun observeAssignedDuties(userId: String): Flow<List<StaffAssignedDuty>> = flowOf(emptyList())
        override suspend fun updateDutyStatus(userId: String, dutyId: String, status: String): Result<Unit> = Result.success(Unit)
        override fun observeSalaryRecords(userId: String): Flow<List<StaffSalaryRecord>> = flowOf(emptyList())
        override fun observeAdminMessages(userId: String): Flow<List<StaffAdminMessage>> = flowOf(emptyList())
        override suspend fun sendAdminMessage(
            userId: String,
            senderName: String,
            subject: String,
            message: String,
            category: String
        ): Result<Unit> = Result.success(Unit)
        override fun observeSchoolNotices(): Flow<List<SchoolNotice>> = flowOf(emptyList())
        override fun observeOfficialDocuments(): Flow<List<OfficialDocument>> = flowOf(emptyList())
        override fun getOfficialHolidays(): List<HolidayItem> = emptyList()
        override suspend fun ensureInitialStaffDataSeeded(userId: String, staffName: String): Result<Unit> = Result.success(Unit)
    }
}
