package com.example

import androidx.credentials.CredentialManager
import com.example.data.AuthPreferencesRepository
import com.example.data.DuplicateRegistrationException
import com.example.data.EmailRegistrationOutcome
import com.example.data.InMemoryPendingRegistrationDraftStore
import com.example.data.PendingRegistrationDraft
import com.example.data.RememberedLoginState
import com.example.data.SchoolUserRepository
import com.example.model.PublicAccountRole
import com.example.model.SchoolUserProfile
import com.example.ui.auth.AuthRoute
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.SessionProfileUiState
import com.example.ui.auth.SessionProfileViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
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
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthUnitTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var previousLocale: java.util.Locale

    @Before
    fun setUp() {
        previousLocale = java.util.Locale.getDefault()
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("bn"))
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        java.util.Locale.setDefault(previousLocale)
    }

    private class FakeAuthPrefs : AuthPreferencesRepository {
        private val state = MutableStateFlow(RememberedLoginState())
        override val rememberedLoginState: Flow<RememberedLoginState> = state
        override suspend fun saveRememberedIdentifier(rememberMe: Boolean, identifier: String) {
            state.value = RememberedLoginState(rememberMe, if (rememberMe) identifier else "")
        }
    }

    private class FakeRepo(
        private val bootstrapEligible: Boolean = false
    ) : SchoolUserRepository {
        val profileFlow = MutableStateFlow<SchoolUserProfile?>(null)
        private val _isEmailRegistrationInFlight = MutableStateFlow(false)
        override val isEmailRegistrationInFlight: StateFlow<Boolean> = _isEmailRegistrationInFlight

        var shouldBootstrapSucceed = true
        var lastSignedInIdToken: String? = null
        var lastEmailLogin: Pair<String, String>? = null
        var emailLoginCount = 0
        var emailLoginGate: CompletableDeferred<Unit>? = null
        var emailLoginResult: Result<Unit> = Result.success(Unit)
        var googleSignInResult: Result<Unit> = Result.success(Unit)

        var lastRegisteredEmail: String? = null
        var lastRegisteredRole: PublicAccountRole? = null
        var registerResult: Result<EmailRegistrationOutcome> = Result.success(
            EmailRegistrationOutcome(
                userId = "new_uid_1",
                verificationEmailSent = true,
                profilePersisted = true
            )
        )

        var lastResetEmail: String? = null
        var resetResult: Result<Unit> = Result.success(Unit)
        var resendVerificationResult: Result<Unit> = Result.success(Unit)
        var reloadResult: Result<Boolean> = Result.success(true)

        var submittedRegistration: Triple<String, String, String>? = null
        var submittedRole: PublicAccountRole? = null
        var registrationFailure: Throwable? = null

        fun setRegistrationInFlight(inFlight: Boolean) {
            _isEmailRegistrationInFlight.value = inFlight
        }

        override fun authStateFlow(): Flow<FirebaseUser?> = flowOf(null)
        override fun currentFirebaseUser(): FirebaseUser? = null

        override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<Unit> {
            emailLoginCount++
            lastEmailLogin = email to password
            emailLoginGate?.await()
            return emailLoginResult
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
            return registerResult
        }

        override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
            lastResetEmail = email
            return resetResult
        }

        override suspend fun sendCurrentUserEmailVerification(): Result<Unit> = resendVerificationResult
        override suspend fun reloadCurrentUser(): Result<Boolean> = reloadResult

        override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> {
            lastSignedInIdToken = idToken
            return googleSignInResult
        }

        override suspend fun signInWithCustomToken(customToken: String): Result<Unit> = Result.success(Unit)
        override fun observeUserProfile(userId: String): Flow<SchoolUserProfile?> = profileFlow

        override suspend fun submitPendingRegistration(
            fullName: String,
            schoolCode: String,
            mobileNumber: String,
            role: PublicAccountRole
        ): Result<Unit> {
            registrationFailure?.let { return Result.failure(it) }
            submittedRegistration = Triple(fullName, schoolCode, mobileNumber)
            submittedRole = role
            return Result.success(Unit)
        }

        override fun isBootstrapAdminEligible(): Boolean = bootstrapEligible

        override suspend fun ensureAdminBootstrapIfEligible(): Boolean {
            if (!bootstrapEligible || !shouldBootstrapSucceed) return false
            profileFlow.value = SchoolUserProfile(
                userId = "admin_uid",
                fullName = "School Administrator",
                schoolCode = "SCH-DHK-001",
                mobileNumber = "01700000000",
                role = "SCHOOL_ADMIN",
                accountStatus = "APPROVED"
            )
            return true
        }

        override suspend fun signOut(credentialManager: CredentialManager) {}
    }

    @Test
    fun `login validates email and password locally and blocks invalid input`() = runTest {
        val repo = FakeRepo()
        val vm = AuthViewModel(repo, null, FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        advanceUntilIdle()

        vm.submitLogin()
        assertNotNull(vm.uiState.value.login.identifierError)
        assertNotNull(vm.uiState.value.login.passwordError)
        assertEquals(0, repo.emailLoginCount)

        vm.onLoginIdentifierChange("not-an-email")
        vm.onLoginPasswordChange("123")
        vm.submitLogin()
        assertNotNull(vm.uiState.value.login.identifierError)
        assertNotNull(vm.uiState.value.login.passwordError)
        assertEquals(0, repo.emailLoginCount)
    }

    @Test
    fun `email login signs in with Firebase, prevents duplicate submits, and remembers identifier only`() = runTest {
        val repo = FakeRepo()
        val prefs = FakeAuthPrefs()
        val gate = CompletableDeferred<Unit>()
        repo.emailLoginGate = gate
        val vm = AuthViewModel(repo, null, prefs, InMemoryPendingRegistrationDraftStore())
        advanceUntilIdle()

        vm.onLoginIdentifierChange("teacher@udbhash.edu")
        vm.onLoginPasswordChange("StrongPass1")
        vm.onRememberMeChange(true)
        vm.submitLogin()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.login.isLoading)
        assertEquals(1, repo.emailLoginCount)

        // Second click while loading must be ignored
        vm.submitLogin()
        advanceUntilIdle()
        assertEquals(1, repo.emailLoginCount)

        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.login.isLoading)
        assertNull(vm.uiState.value.login.errorMessage)
        assertEquals("teacher@udbhash.edu" to "StrongPass1", repo.lastEmailLogin)
        val saved = prefs.rememberedLoginState.first()
        assertTrue(saved.rememberMe)
        assertEquals("teacher@udbhash.edu", saved.rememberedIdentifier)
    }

    @Test
    fun `firebase auth errors map to clear Bengali messages for login and google sign in`() = runTest {
        val repo = FakeRepo()
        val vm = AuthViewModel(repo, null, FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        advanceUntilIdle()

        repo.emailLoginResult = Result.failure(FirebaseAuthException("ERROR_WRONG_PASSWORD", "Invalid password"))
        vm.onLoginIdentifierChange("student@udbhash.edu")
        vm.onLoginPasswordChange("WrongPass1")
        vm.submitLogin()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.login.errorMessage?.contains("ইমেইল অথবা পাসওয়ার্ড সঠিক নয়") == true)

        repo.emailLoginResult = Result.failure(FirebaseAuthException("ERROR_USER_DISABLED", "Disabled"))
        vm.submitLogin()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.login.errorMessage?.contains("নিষ্ক্রিয়") == true)

        repo.emailLoginResult = Result.failure(FirebaseNetworkException("Network down"))
        vm.submitLogin()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.login.errorMessage?.contains("ইন্টারনেট সংযোগ") == true)

        repo.emailLoginResult = Result.failure(FirebaseTooManyRequestsException("Throttled"))
        vm.submitLogin()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.login.errorMessage?.contains("অনেকবার ভুল চেষ্টা") == true)

        repo.googleSignInResult = Result.failure(FirebaseAuthException("ERROR_OPERATION_NOT_ALLOWED", "Disabled"))
        vm.onGoogleSignInStarted()
        vm.signInWithGoogleIdToken("tok_123")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.login.errorMessage?.contains("সক্রিয় করা নেই") == true)
        assertFalse(vm.uiState.value.login.isGoogleLoading)
    }

    @Test
    fun `signup validates fields and submits email registration with pending approval and verification`() = runTest {
        val repo = FakeRepo()
        val draftStore = InMemoryPendingRegistrationDraftStore()
        val vm = AuthViewModel(repo, null, FakeAuthPrefs(), draftStore)
        advanceUntilIdle()

        vm.navigateTo(AuthRoute.SIGNUP)
        vm.onSignupRoleSelected(PublicAccountRole.CLASS_TEACHER)
        vm.onSignupFullNameChange("রহিম উদ্দিন")
        vm.onSignupSchoolCodeChange("SCH-101")
        vm.onSignupMobileChange("01712345678")
        vm.onSignupEmailChange("rahim@udbhash.edu")
        vm.onSignupPasswordChange("Pass1234")
        vm.onSignupConfirmPasswordChange("Mismatch1")
        vm.submitSignup()
        assertNotNull(vm.uiState.value.signup.confirmPasswordError)
        assertNull(repo.lastRegisteredEmail)

        vm.onSignupConfirmPasswordChange("Pass1234")
        vm.submitSignup()
        advanceUntilIdle()

        assertEquals("rahim@udbhash.edu", repo.lastRegisteredEmail)
        assertEquals(PublicAccountRole.CLASS_TEACHER, repo.lastRegisteredRole)
        assertFalse(vm.uiState.value.signup.isLoading)
        assertNotNull(vm.uiState.value.signup.successMessage)
        assertNull(vm.uiState.value.signup.errorMessage)
        assertNull(draftStore.consumeDraft())
    }

    @Test
    fun `signup saves pending draft if profile write fails after Firebase user creation and maps email collision`() = runTest {
        val repo = FakeRepo()
        val draftStore = InMemoryPendingRegistrationDraftStore()
        val vm = AuthViewModel(repo, null, FakeAuthPrefs(), draftStore)
        advanceUntilIdle()

        vm.navigateTo(AuthRoute.SIGNUP)
        vm.onSignupFullNameChange("নাদিয়া ইসলাম")
        vm.onSignupSchoolCodeChange("UDB-202")
        vm.onSignupMobileChange("01812345678")
        vm.onSignupEmailChange("nadia@udbhash.edu")
        vm.onSignupPasswordChange("Secure99")
        vm.onSignupConfirmPasswordChange("Secure99")

        repo.registerResult = Result.success(
            EmailRegistrationOutcome(
                userId = "uid_fallback",
                verificationEmailSent = false,
                profilePersisted = false,
                profilePersistenceError = IllegalStateException("Firestore offline")
            )
        )
        vm.submitSignup()
        advanceUntilIdle()

        val savedDraft = draftStore.consumeDraft()
        assertNotNull(savedDraft)
        assertEquals("নাদিয়া ইসলাম", savedDraft?.fullName)
        assertTrue(!vm.uiState.value.signup.errorMessage.isNullOrBlank())

        // Duplicate email collision maps clearly
        vm.onSignupPasswordChange("Secure99")
        vm.onSignupConfirmPasswordChange("Secure99")
        repo.registerResult = Result.failure(FirebaseAuthException("ERROR_EMAIL_ALREADY_IN_USE", "Exists"))
        vm.submitSignup()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.signup.errorMessage?.contains("ইতিমধ্যে একটি অ্যাকাউন্ট রয়েছে") == true)
    }

    @Test
    fun `forgot password validates email and reports success only when Firebase reset succeeds`() = runTest {
        val repo = FakeRepo()
        val vm = AuthViewModel(repo, null, FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        advanceUntilIdle()

        vm.navigateTo(AuthRoute.FORGOT_PASSWORD)
        vm.submitForgotPassword()
        assertNotNull(vm.uiState.value.forgotPassword.emailError)
        assertNull(repo.lastResetEmail)

        vm.onForgotEmailChange("student@udbhash.edu")
        repo.resetResult = Result.failure(FirebaseAuthException("ERROR_USER_NOT_FOUND", "Missing"))
        vm.submitForgotPassword()
        advanceUntilIdle()
        assertNull(vm.uiState.value.forgotPassword.successMessage)
        assertNotNull(vm.uiState.value.forgotPassword.errorMessage)

        repo.resetResult = Result.success(Unit)
        vm.submitForgotPassword()
        advanceUntilIdle()
        assertEquals("student@udbhash.edu", repo.lastResetEmail)
        assertNotNull(vm.uiState.value.forgotPassword.successMessage)
        assertNull(vm.uiState.value.forgotPassword.errorMessage)
    }

    @Test
    fun `session profile holds loading while email registration is in flight instead of hitting ProfileRequired`() = runTest {
        val repo = FakeRepo()
        repo.setRegistrationInFlight(true)
        val vm = SessionProfileViewModel(
            userRepository = repo,
            currentUserId = "uid_signup_1",
            initialDisplayName = "Rahim",
            pendingDraftStore = InMemoryPendingRegistrationDraftStore()
        )

        val job = launch { vm.profileState.collect {} }
        advanceUntilIdle()
        assertTrue(vm.profileState.value is SessionProfileUiState.Loading)

        repo.profileFlow.value = SchoolUserProfile(
            userId = "uid_signup_1",
            fullName = "Rahim",
            schoolCode = "SCH-101",
            role = "STUDENT",
            accountStatus = "PENDING"
        )
        repo.setRegistrationInFlight(false)
        advanceUntilIdle()

        val loaded = vm.profileState.value as? SessionProfileUiState.Loaded
        assertEquals("PENDING", loaded?.profile?.accountStatus)
        job.cancel()
    }

    @Test
    fun `session profile viewModel auto-submits pending draft and falls back cleanly on errors`() = runTest {
        val repo = FakeRepo()
        val draftStore = InMemoryPendingRegistrationDraftStore()
        draftStore.setDraft(
            PendingRegistrationDraft(
                fullName = "সাবিনা ইয়াসমিন",
                schoolCode = "SCH-202",
                mobileNumber = "01812345678",
                role = PublicAccountRole.GUARDIAN
            )
        )
        val vm = SessionProfileViewModel(
            userRepository = repo,
            currentUserId = "user_1",
            initialDisplayName = "Sabina",
            pendingDraftStore = draftStore
        )

        val job = launch { vm.profileState.collect {} }
        advanceUntilIdle()

        assertEquals(Triple("সাবিনা ইয়াসমিন", "SCH-202", "01812345678"), repo.submittedRegistration)
        assertEquals(PublicAccountRole.GUARDIAN, repo.submittedRole)
        assertTrue(vm.profileState.value is SessionProfileUiState.Loading)

        val dupRepo = FakeRepo().apply {
            registrationFailure = DuplicateRegistrationException("Already registered")
        }
        val dupDraftStore = InMemoryPendingRegistrationDraftStore().apply {
            setDraft(
                PendingRegistrationDraft(
                    fullName = "সাবিনা ইয়াসমিন",
                    schoolCode = "SCH-202",
                    mobileNumber = "01812345678",
                    role = PublicAccountRole.EDUCATION_ENTHUSIAST
                )
            )
        }
        val dupVm = SessionProfileViewModel(
            userRepository = dupRepo,
            currentUserId = "user_2",
            initialDisplayName = "Sabina",
            pendingDraftStore = dupDraftStore
        )
        val dupJob = launch { dupVm.profileState.collect {} }
        advanceUntilIdle()

        val errorState = dupVm.profileState.value as? SessionProfileUiState.Error
        assertEquals("Already registered", errorState?.message)

        val transientRepo = FakeRepo().apply {
            registrationFailure = IllegalStateException("Network issue")
        }
        val transientDraftStore = InMemoryPendingRegistrationDraftStore().apply {
            setDraft(
                PendingRegistrationDraft(
                    fullName = "তারেক হাসান",
                    schoolCode = "SCH-303",
                    mobileNumber = "01912345678",
                    role = PublicAccountRole.STAFF
                )
            )
        }
        val transientVm = SessionProfileViewModel(
            userRepository = transientRepo,
            currentUserId = "user_3",
            initialDisplayName = "Tarek",
            pendingDraftStore = transientDraftStore
        )
        val transientJob = launch { transientVm.profileState.collect {} }
        advanceUntilIdle()

        assertTrue(transientVm.profileState.value is SessionProfileUiState.ProfileRequired)
        assertEquals("তারেক হাসান", transientVm.completeForm.value.fullName)
        assertEquals("SCH-303", transientVm.completeForm.value.schoolCode)
        assertEquals("01912345678", transientVm.completeForm.value.mobileNumber)
        assertEquals(PublicAccountRole.STAFF, transientVm.completeForm.value.selectedRole)
        assertTrue(!transientVm.completeForm.value.errorMessage.isNullOrBlank())

        job.cancel()
        dupJob.cancel()
        transientJob.cancel()
    }

    @Test
    fun `session profile viewModel bootstraps eligible admin and handles email verification actions`() = runTest {
        val repo = FakeRepo(bootstrapEligible = true)
        repo.shouldBootstrapSucceed = false
        val vm = SessionProfileViewModel(
            userRepository = repo,
            currentUserId = "admin_uid",
            initialDisplayName = "Admin",
            pendingDraftStore = InMemoryPendingRegistrationDraftStore()
        )

        val job = launch { vm.profileState.collect {} }
        advanceUntilIdle()
        assertTrue(vm.profileState.value is SessionProfileUiState.Error)

        repo.shouldBootstrapSucceed = true
        vm.retryLoadProfile()
        advanceUntilIdle()

        val loaded = vm.profileState.value as? SessionProfileUiState.Loaded
        assertEquals("SCHOOL_ADMIN", loaded?.profile?.role)
        assertEquals("APPROVED", loaded?.profile?.accountStatus)

        vm.resendVerificationEmail()
        advanceUntilIdle()
        assertFalse(vm.emailVerificationState.value.isFeedbackError)
        assertNotNull(vm.emailVerificationState.value.feedbackMessage)

        vm.refreshEmailVerificationStatus()
        advanceUntilIdle()
        assertTrue(vm.emailVerificationState.value.isEmailVerified)
        assertFalse(vm.emailVerificationState.value.showBanner)

        job.cancel()
    }

    @Test
    fun `google sign in cancellation clears spinner and shows helpful info message`() = runTest {
        val repo = FakeRepo()
        val vm = AuthViewModel(repo, null, FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        advanceUntilIdle()

        vm.onGoogleSignInStarted()
        assertTrue(vm.uiState.value.login.isGoogleLoading)

        vm.onGoogleSignInCancelled()
        assertFalse(vm.uiState.value.login.isGoogleLoading)
        assertTrue(!vm.uiState.value.login.infoMessage.isNullOrBlank())
    }
}
