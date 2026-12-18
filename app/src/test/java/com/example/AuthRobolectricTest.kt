package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.credentials.CredentialManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.AuthPreferencesRepository
import com.example.data.DataStoreAuthPreferencesRepository
import com.example.data.DuplicateRegistrationException
import com.example.data.EmailRegistrationOutcome
import com.example.data.RememberedLoginState
import com.example.data.SchoolUserRepository
import com.google.firebase.auth.FirebaseAuthException
import com.example.model.PublicAccountRole
import com.example.model.SchoolUserProfile
import com.example.ui.auth.AuthFlowScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import com.example.data.StaffRepository
import com.example.model.AccountStatus
import com.example.model.HolidayItem
import com.example.model.OfficialDocument
import com.example.model.SchoolNotice
import com.example.model.StaffAdminMessage
import com.example.model.StaffAssignedDuty
import com.example.model.StaffAttendanceRecord
import com.example.model.StaffLeaveRequest
import com.example.model.StaffSalaryRecord
import com.example.model.UserRole
import com.example.ui.dashboard.StaffDashboardScreen
import com.example.ui.dashboard.StaffViewModel
import com.example.ui.navigation.UdbhashNavigationRegistry
import com.example.ui.navigation.UdbhashRoleNavigationScaffold
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AuthRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeAuthPreferencesRepository : AuthPreferencesRepository {
        private val state = MutableStateFlow(RememberedLoginState())
        override val rememberedLoginState: Flow<RememberedLoginState> = state
        override suspend fun saveRememberedIdentifier(rememberMe: Boolean, identifier: String) {
            state.value = RememberedLoginState(
                rememberMe = rememberMe,
                rememberedIdentifier = if (rememberMe) identifier else ""
            )
        }
    }

    private class FakeSchoolUserRepository(
        private val duplicateOnSubmit: Boolean = false
    ) : SchoolUserRepository {
        var lastCustomToken: String? = null
        var lastLoginEmail: String? = null
        var lastRegisteredEmail: String? = null
        var lastRegisteredRole: PublicAccountRole? = null
        var lastResetEmail: String? = null

        override fun authStateFlow(): Flow<FirebaseUser?> = flowOf(null)
        override fun currentFirebaseUser(): FirebaseUser? = null

        override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<Unit> {
            lastLoginEmail = email
            return Result.success(Unit)
        }

        override suspend fun registerWithEmailAndPassword(
            email: String,
            password: String,
            fullName: String,
            schoolCode: String,
            mobileNumber: String,
            role: PublicAccountRole
        ): Result<EmailRegistrationOutcome> {
            lastRegisteredEmail = email
            lastRegisteredRole = role
            return if (duplicateOnSubmit) {
                Result.failure(FirebaseAuthException("ERROR_EMAIL_ALREADY_IN_USE", "Duplicate"))
            } else {
                Result.success(
                    EmailRegistrationOutcome(
                        userId = "test_uid_1",
                        verificationEmailSent = true,
                        profilePersisted = true
                    )
                )
            }
        }

        override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
            lastResetEmail = email
            return Result.success(Unit)
        }

        override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> = Result.success(Unit)
        override suspend fun signInWithCustomToken(customToken: String): Result<Unit> {
            lastCustomToken = customToken
            return Result.success(Unit)
        }

        override fun observeUserProfile(userId: String): Flow<SchoolUserProfile?> = flowOf(null)
        override suspend fun submitPendingRegistration(
            fullName: String,
            schoolCode: String,
            mobileNumber: String,
            role: PublicAccountRole
        ): Result<Unit> = if (duplicateOnSubmit) {
            Result.failure(DuplicateRegistrationException("Duplicate"))
        } else {
            Result.success(Unit)
        }

        override suspend fun signOut(credentialManager: CredentialManager) {}
    }

    private fun createViewModel(
        repo: FakeSchoolUserRepository = FakeSchoolUserRepository(),
        prefs: FakeAuthPreferencesRepository = FakeAuthPreferencesRepository()
    ): AuthViewModel = AuthViewModel(repo, null, prefs)

    @Test
    fun `login validates empty fields, remembers email identifier, and signs in via Firebase`() = runTest {
        val repo = FakeSchoolUserRepository()
        val prefs = FakeAuthPreferencesRepository()
        val vm = createViewModel(repo, prefs)

        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = vm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        // Empty submit triggers validation errors
        composeTestRule.onNodeWithTag("login_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_identifier_input_error").assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_password_input_error").assertIsDisplayed()

        // Enter Email + Password, toggle visibility & Remember Me
        composeTestRule.onNodeWithTag("login_identifier_input").performScrollTo().performTextInput("student@udbhash.edu")
        composeTestRule.onNodeWithTag("login_password_input").performScrollTo().performTextInput("StrongPass1")
        composeTestRule.onNodeWithTag("login_password_input_toggle").performClick()
        composeTestRule.onNodeWithTag("login_remember_me").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("login_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("student@udbhash.edu", repo.lastLoginEmail)
        val savedPrefs = prefs.rememberedLoginState.first()
        assertTrue(savedPrefs.rememberMe)
        assertEquals("student@udbhash.edu", savedPrefs.rememberedIdentifier)
    }

    @Test
    fun `signup allows only public roles, validates password match, and submits pending request`() {
        val repo = FakeSchoolUserRepository()
        val vm = createViewModel(repo = repo)

        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = vm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("signup_screen").assertIsDisplayed()

        // Admin / Head Teacher options must never exist on public signup
        composeTestRule.onNodeWithText("Admin").assertDoesNotExist()
        composeTestRule.onNodeWithText("Super Admin").assertDoesNotExist()
        composeTestRule.onNodeWithTag("signup_role_EDUCATION_ENTHUSIAST").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("signup_role_CLASS_TEACHER").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("signup_role_SUBJECT_TEACHER").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("signup_role_GUARDIAN").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("signup_role_STAFF").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("signup_role_SMC_MEMBER").performScrollTo().assertIsDisplayed()

        // Select Class Teacher role
        composeTestRule.onNodeWithTag("signup_role_CLASS_TEACHER").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("signup_full_name_input").performScrollTo().performTextInput("Karim Hasan")
        composeTestRule.onNodeWithTag("signup_school_code_input").performScrollTo().performTextInput("UDB-101")
        composeTestRule.onNodeWithTag("signup_mobile_input").performScrollTo().performTextInput("01712345678")
        composeTestRule.onNodeWithTag("signup_email_input").performScrollTo().performTextInput("karim@udbhash.edu")
        composeTestRule.onNodeWithTag("signup_password_input").performScrollTo().performTextInput("Pass1234")
        composeTestRule.onNodeWithTag("signup_confirm_password_input").performScrollTo().performTextInput("Mismatch1")
        composeTestRule.onNodeWithTag("signup_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Password mismatch error displayed
        composeTestRule.onNodeWithTag("signup_confirm_password_input_error").assertIsDisplayed()

        // Fix confirm password and submit
        vm.onSignupConfirmPasswordChange("Pass1234")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("signup_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(PublicAccountRole.CLASS_TEACHER, repo.lastRegisteredRole)
        assertEquals("karim@udbhash.edu", repo.lastRegisteredEmail)
        composeTestRule.onNodeWithTag("signup_success_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `signup surfaces duplicate email error clearly`() {
        val repo = FakeSchoolUserRepository(duplicateOnSubmit = true)
        val vm = createViewModel(repo = repo)

        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = vm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("signup_full_name_input").performScrollTo().performTextInput("Nadia Islam")
        composeTestRule.onNodeWithTag("signup_school_code_input").performScrollTo().performTextInput("UDB-202")
        composeTestRule.onNodeWithTag("signup_mobile_input").performScrollTo().performTextInput("01812345678")
        composeTestRule.onNodeWithTag("signup_email_input").performScrollTo().performTextInput("nadia@udbhash.edu")
        composeTestRule.onNodeWithTag("signup_password_input").performScrollTo().performTextInput("Secure99")
        composeTestRule.onNodeWithTag("signup_confirm_password_input").performScrollTo().performTextInput("Secure99")
        composeTestRule.onNodeWithTag("signup_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("signup_error_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `forgot password navigation and reset email submission work cleanly`() {
        val repo = FakeSchoolUserRepository()
        val vm = createViewModel(repo = repo)

        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = vm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_forgot_password_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("forgot_password_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("forgot_identifier_input").performScrollTo().performTextInput("student@udbhash.edu")
        composeTestRule.onNodeWithTag("forgot_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("student@udbhash.edu", repo.lastResetEmail)
        composeTestRule.onNodeWithTag("forgot_success_banner")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("forgot_back_to_login_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_screen").assertIsDisplayed()
    }

    @Test
    fun `datastore auth preferences stores only identifier and never stores password`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DataStoreAuthPreferencesRepository(context)

        repo.saveRememberedIdentifier(rememberMe = true, identifier = "STU-777")
        val enabled = repo.rememberedLoginState.first()
        assertTrue(enabled.rememberMe)
        assertEquals("STU-777", enabled.rememberedIdentifier)

        repo.saveRememberedIdentifier(rememberMe = false, identifier = "STU-777")
        val disabled = repo.rememberedLoginState.first()
        assertFalse(disabled.rememberMe)
        assertEquals("", disabled.rememberedIdentifier)
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-mdpi")
    fun `auth screens render cleanly on small Android screens`() {
        assertAuthScreensResponsive()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `auth screens render cleanly on medium Android screens`() {
        assertAuthScreensResponsive()
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `auth screens render cleanly on large Android screens`() {
        assertAuthScreensResponsive()
    }

    private fun assertAuthScreensResponsive() {
        val vm = createViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = vm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_identifier_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_submit_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("signup_full_name_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("signup_submit_button").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("signup_login_link").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_screen").assertIsDisplayed()
    }

    private class FakeStaffRepository : StaffRepository {
        val attendance = MutableStateFlow<List<StaffAttendanceRecord>>(emptyList())
        val leaves = MutableStateFlow<List<StaffLeaveRequest>>(emptyList())
        val duties = MutableStateFlow<List<StaffAssignedDuty>>(
            listOf(
                StaffAssignedDuty(
                    id = "duty_1",
                    userId = "staff_123",
                    title = "ভর্তি ফরম ডিজিটালাইজেশন",
                    priority = "HIGH",
                    status = "PENDING"
                )
            )
        )
        val salaries = MutableStateFlow<List<StaffSalaryRecord>>(
            listOf(
                StaffSalaryRecord(
                    id = "sal_1",
                    userId = "staff_123",
                    month = "December 2026",
                    basicSalary = 20000.0,
                    allowance = 5000.0,
                    deductions = 500.0,
                    netSalary = 24500.0
                )
            )
        )
        val adminMessages = MutableStateFlow<List<StaffAdminMessage>>(emptyList())
        val notices = MutableStateFlow<List<SchoolNotice>>(
            listOf(
                SchoolNotice(
                    id = "not_1",
                    title = "বার্ষিক ছুটি ঘোষণা",
                    content = "আগামী ১৬ই ডিসেম্বর বিদ্যালয় বন্ধ থাকবে।"
                )
            )
        )
        val documents = MutableStateFlow<List<OfficialDocument>>(
            listOf(
                OfficialDocument(
                    id = "doc_1",
                    title = "স্টাফ আচরণবিধি ও নীতিমালা",
                    fileSize = "1.2 MB"
                )
            )
        )

        override fun observeAttendance(userId: String): Flow<List<StaffAttendanceRecord>> = attendance
        override suspend fun checkInToday(userId: String, notes: String?): Result<Unit> {
            val record = StaffAttendanceRecord(
                id = "att_today",
                userId = userId,
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                checkInTime = "09:00 AM",
                status = "PRESENT"
            )
            attendance.value = listOf(record)
            return Result.success(Unit)
        }
        override suspend fun checkOutToday(userId: String, attendanceId: String): Result<Unit> {
            val updated = attendance.value.map {
                if (it.id == attendanceId) it.copy(checkOutTime = "05:00 PM") else it
            }
            attendance.value = updated
            return Result.success(Unit)
        }
        override fun observeLeaveRequests(userId: String): Flow<List<StaffLeaveRequest>> = leaves
        override suspend fun submitLeaveRequest(
            userId: String,
            leaveType: String,
            startDate: String,
            endDate: String,
            daysCount: Long,
            reason: String
        ): Result<Unit> {
            val newLeave = StaffLeaveRequest(
                id = "leave_${System.currentTimeMillis()}",
                userId = userId,
                leaveType = leaveType,
                startDate = startDate,
                endDate = endDate,
                daysCount = daysCount,
                reason = reason,
                status = "PENDING"
            )
            leaves.value = leaves.value + newLeave
            return Result.success(Unit)
        }
        override fun observeAssignedDuties(userId: String): Flow<List<StaffAssignedDuty>> = duties
        override suspend fun updateDutyStatus(userId: String, dutyId: String, status: String): Result<Unit> {
            duties.value = duties.value.map {
                if (it.id == dutyId) it.copy(status = status) else it
            }
            return Result.success(Unit)
        }
        override fun observeSalaryRecords(userId: String): Flow<List<StaffSalaryRecord>> = salaries
        override fun observeAdminMessages(userId: String): Flow<List<StaffAdminMessage>> = adminMessages
        override suspend fun sendAdminMessage(
            userId: String,
            senderName: String,
            subject: String,
            message: String,
            category: String
        ): Result<Unit> {
            val msg = StaffAdminMessage(
                id = "msg_${System.currentTimeMillis()}",
                userId = userId,
                senderName = senderName,
                subject = subject,
                message = message,
                category = category
            )
            adminMessages.value = adminMessages.value + msg
            return Result.success(Unit)
        }
        override fun observeSchoolNotices(): Flow<List<SchoolNotice>> = notices
        override fun observeOfficialDocuments(): Flow<List<OfficialDocument>> = documents
        override fun getOfficialHolidays(): List<HolidayItem> = listOf(
            HolidayItem("16 Dec 2026", "বিজয় দিবস", "Victory Day", "১ দিন")
        )
        override suspend fun ensureInitialStaffDataSeeded(userId: String, staffName: String): Result<Unit> = Result.success(Unit)
    }

    @Test
    fun `signup allows Staff role registration request`() {
        val repo = FakeSchoolUserRepository()
        val vm = createViewModel(repo = repo)

        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = vm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("signup_role_STAFF").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("signup_full_name_input").performScrollTo().performTextInput("Farhana Begum")
        composeTestRule.onNodeWithTag("signup_school_code_input").performScrollTo().performTextInput("UDB-101")
        composeTestRule.onNodeWithTag("signup_mobile_input").performScrollTo().performTextInput("01719876543")
        composeTestRule.onNodeWithTag("signup_email_input").performScrollTo().performTextInput("farhana@udbhash.edu")
        composeTestRule.onNodeWithTag("signup_password_input").performScrollTo().performTextInput("StaffPass99")
        composeTestRule.onNodeWithTag("signup_confirm_password_input").performScrollTo().performTextInput("StaffPass99")
        composeTestRule.onNodeWithTag("signup_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(PublicAccountRole.STAFF, repo.lastRegisteredRole)
        composeTestRule.onNodeWithTag("signup_success_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `staff dashboard renders attendance, allows check-in, and switches tabs cleanly`() {
        val fakeRepo = FakeStaffRepository()
        val staffProfile = SchoolUserProfile(
            id = "staff_123",
            userId = "staff_123",
            fullName = "Farhana Begum",
            schoolCode = "UDB-101",
            role = "STAFF",
            staffCategory = "OFFICE_ASSISTANT",
            accountStatus = "APPROVED"
        )
        val staffVm = StaffViewModel(
            staffRepository = fakeRepo,
            userId = "staff_123",
            staffFullName = "Farhana Begum"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                StaffDashboardScreen(
                    profile = staffProfile,
                    viewModel = staffVm,
                    onSignOutClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Staff dashboard root is displayed
        composeTestRule.onNodeWithTag("staff_dashboard_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("staff_bottom_nav").assertIsDisplayed()

        // Check in
        composeTestRule.onNodeWithTag("staff_overview_content")
            .performScrollToNode(hasTestTag("staff_check_in_button"))
        composeTestRule.onNodeWithTag("staff_check_in_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, fakeRepo.attendance.value.size)
        assertEquals("PRESENT", fakeRepo.attendance.value.first().status)

        // Switch to Duties tab
        composeTestRule.onNodeWithTag("staff_tab_duties").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("staff_duties_content").assertIsDisplayed()

        // Switch to Payroll & Docs tab
        composeTestRule.onNodeWithTag("staff_tab_payroll").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("staff_payroll_docs_content").assertIsDisplayed()

        // Switch to Communication & Notices tab
        composeTestRule.onNodeWithTag("staff_tab_communication").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("staff_communication_content").assertIsDisplayed()
    }

    @Test
    fun `navigation drawer opens, displays role items, common items, and navigates to Profile`() {
        val fakeRepo = FakeStaffRepository()
        val teacherProfile = SchoolUserProfile(
            id = "tea_101",
            userId = "tea_101",
            fullName = "আব্দুল্লাহ আল মামুন",
            schoolCode = "UD-101",
            role = "TEACHER",
            accountStatus = "APPROVED"
        )
        val staffVm = StaffViewModel(fakeRepo, "tea_101", "আব্দুল্লাহ আল মামুন")

        composeTestRule.setContent {
            MyApplicationTheme {
                UdbhashRoleNavigationScaffold(
                    profile = teacherProfile,
                    staffViewModel = staffVm,
                    onSignOutClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Verify top bar and bottom nav
        composeTestRule.onNodeWithTag("role_navigation_scaffold").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_drawer_toggle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("app_bottom_nav_bar").assertIsDisplayed()

        // Open Drawer
        composeTestRule.onNodeWithTag("nav_drawer_toggle_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("app_navigation_drawer").assertIsDisplayed()

        // Verify Teacher specific items exist
        composeTestRule.onNodeWithTag("nav_item_tea_classes").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_tea_routine").performScrollTo().assertIsDisplayed()

        // Verify common items exist in scrollable drawer
        composeTestRule.onNodeWithTag("nav_item_profile").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_notifications").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_messages").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_help_support").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_item_settings").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_drawer_logout_item").performScrollTo().assertIsDisplayed()

        // Navigate to Profile from Drawer
        composeTestRule.onNodeWithTag("nav_item_profile").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_screen_profile").assertIsDisplayed()
    }

    @Test
    fun `all eight roles have authorized role-specific navigation items defined in registry`() {
        val adminItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.ADMIN).map { it.route }
        assertEquals(
            listOf(
                "sa_schools", "sa_admins", "sa_system", "adm_ai_hub", "sa_reports", "sa_settings",
                "adm_students", "adm_teachers", "adm_class_teachers", "adm_subject_teachers",
                "adm_staff", "adm_smc", "adm_admissions", "adm_classes", "adm_attendance", "adm_exams",
                "adm_fees", "adm_library", "adm_notices", "adm_reports"
            ),
            adminItems
        )

        val headTeacherItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.HEAD_TEACHER).map { it.route }
        assertEquals(
            listOf(
                "adm_students", "adm_teachers", "adm_class_teachers", "adm_subject_teachers",
                "adm_staff", "adm_smc", "adm_admissions", "adm_classes", "adm_attendance", "adm_exams",
                "adm_fees", "adm_library", "adm_ai_hub", "adm_notices", "adm_reports"
            ),
            headTeacherItems
        )

        val expectedTeacherRoutes = listOf(
            "tea_classes", "adm_class_teachers", "adm_subject_teachers", "tea_routine",
            "tea_attendance", "tea_homework", "tea_exams", "tea_materials",
            "adm_library", "adm_ai_hub", "tea_notices"
        )
        assertEquals(expectedTeacherRoutes, UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.CLASS_TEACHER).map { it.route })
        assertEquals(expectedTeacherRoutes, UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.SUBJECT_TEACHER).map { it.route })

        val enthusiastItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.EDUCATION_ENTHUSIAST).map { it.route }
        assertEquals(
            listOf(
                "stu_routine", "adm_class_teachers", "adm_subject_teachers", "stu_attendance",
                "stu_results", "stu_homework", "stu_materials", "adm_library",
                "adm_ai_hub", "stu_notices", "stu_calendar"
            ),
            enthusiastItems
        )

        val guardianItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.GUARDIAN).map { it.route }
        assertEquals(
            listOf(
                "gua_children", "adm_class_teachers", "adm_subject_teachers", "gua_homework",
                "gua_attendance", "gua_results", "gua_fees", "gua_teachers",
                "adm_ai_hub", "gua_notices"
            ),
            guardianItems
        )

        val staffItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.STAFF).map { it.route }
        assertEquals(
            listOf(
                "stf_duties", "adm_class_teachers", "adm_subject_teachers", "stf_attendance",
                "stf_leave", "stf_salary", "adm_library", "adm_ai_hub",
                "stf_notices", "stf_schedule"
            ),
            staffItems
        )

        val smcItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(UserRole.SMC_MEMBER).map { it.route }
        assertEquals(
            listOf("adm_smc", "adm_class_teachers", "adm_subject_teachers", "adm_ai_hub", "adm_notices", "adm_reports"),
            smcItems
        )
    }

    @Test
    fun `logout confirmation dialog prevents accidental sign out and confirms when accepted`() {
        val fakeRepo = FakeStaffRepository()
        var signedOutCalled = false
        val profile = SchoolUserProfile(
            id = "user_1",
            userId = "user_1",
            fullName = "সাদিয়া জাহান",
            schoolCode = "UD-101",
            role = "STUDENT",
            accountStatus = "APPROVED"
        )
        val staffVm = StaffViewModel(fakeRepo, "user_1", "সাদিয়া জাহান")

        composeTestRule.setContent {
            MyApplicationTheme {
                UdbhashRoleNavigationScaffold(
                    profile = profile,
                    staffViewModel = staffVm,
                    onSignOutClick = { signedOutCalled = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Click top bar logout button
        composeTestRule.onNodeWithTag("top_bar_logout_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("logout_dialog_confirm_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("logout_dialog_cancel_button").assertIsDisplayed()

        // Cancel dialog
        composeTestRule.onNodeWithTag("logout_dialog_cancel_button").performClick()
        composeTestRule.waitForIdle()
        assertFalse(signedOutCalled)

        // Click logout again and confirm
        composeTestRule.onNodeWithTag("top_bar_logout_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("logout_dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(signedOutCalled)
    }
}


