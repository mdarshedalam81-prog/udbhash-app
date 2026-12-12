package com.example

import androidx.credentials.CredentialManager
import com.example.data.AuthPreferencesRepository
import com.example.data.DuplicateRegistrationException
import com.example.data.InMemoryPendingRegistrationDraftStore
import com.example.data.RememberedLoginState
import com.example.data.RetrofitSchoolServerAuthClient
import com.example.data.SchoolUserRepository
import com.example.model.PublicAccountRole
import com.example.model.SchoolUserProfile
import com.example.ui.auth.AuthRoute
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.SessionProfileUiState
import com.example.ui.auth.SessionProfileViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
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
        var shouldBootstrapSucceed = true
        var lastSignedInIdToken: String? = null
        var submittedRegistration: Triple<String, String, String>? = null
        var submittedRole: PublicAccountRole? = null
        var registrationFailure: Throwable? = null

        override fun authStateFlow(): Flow<FirebaseUser?> = flowOf(null)
        override fun currentFirebaseUser(): FirebaseUser? = null

        override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> {
            lastSignedInIdToken = idToken
            return Result.success(Unit)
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
    fun `auth viewModel routes gmail submitLogin to google sign-in when server url is empty and signs in via token`() = runTest {
        val repo = FakeRepo()
        val serverClient = RetrofitSchoolServerAuthClient(baseUrl = "")
        val vm = AuthViewModel(repo, serverClient, FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        val googleRequests = mutableListOf<Unit>()
        val collectJob = launch { vm.googleSignInRequests.collect { googleRequests.add(it) } }
        advanceUntilIdle()

        assertFalse(vm.uiState.value.login.isServerAuthConfigured)

        vm.onLoginIdentifierChange("buddhirbari.7@gmail.com")
        vm.submitLogin()
        advanceUntilIdle()

        assertEquals(1, googleRequests.size)
        assertTrue(vm.uiState.value.login.isGoogleLoading)

        vm.signInWithGoogleIdToken("google_token_abc")
        advanceUntilIdle()

        assertEquals("google_token_abc", repo.lastSignedInIdToken)
        assertFalse(vm.uiState.value.login.isGoogleLoading)
        assertNull(vm.uiState.value.login.errorMessage)
        collectJob.cancel()
    }

    @Test
    fun `signup stores pending draft and triggers google sign-in without requiring server passwords`() = runTest {
        val repo = FakeRepo()
        val serverClient = RetrofitSchoolServerAuthClient(baseUrl = "")
        val draftStore = InMemoryPendingRegistrationDraftStore()
        val vm = AuthViewModel(repo, serverClient, FakeAuthPrefs(), draftStore)
        val googleRequests = mutableListOf<Unit>()
        val collectJob = launch { vm.googleSignInRequests.collect { googleRequests.add(it) } }
        advanceUntilIdle()

        vm.navigateTo(AuthRoute.SIGNUP)
        assertFalse(vm.uiState.value.signup.isServerAuthConfigured)

        vm.onSignupFullNameChange("রহিম উদ্দিন")
        vm.onSignupSchoolCodeChange("SCH-101")
        vm.onSignupMobileChange("01712345678")
        vm.onSignupRoleSelected(PublicAccountRole.TEACHER)
        vm.submitSignup()
        advanceUntilIdle()

        assertEquals(1, googleRequests.size)
        assertTrue(vm.uiState.value.signup.isLoading)

        val draft = draftStore.consumeDraft()
        assertNotNull(draft)
        assertEquals("রহিম উদ্দিন", draft?.fullName)
        assertEquals("SCH-101", draft?.schoolCode)
        assertEquals("01712345678", draft?.mobileNumber)
        assertEquals(PublicAccountRole.TEACHER, draft?.role)

        vm.onGoogleSignInCancelled()
        assertFalse(vm.uiState.value.signup.isLoading)
        assertTrue(!vm.uiState.value.signup.infoMessage.isNullOrBlank())

        collectJob.cancel()
    }

    @Test
    fun `session profile viewModel auto-submits pending draft and falls back cleanly on errors`() = runTest {
        val repo = FakeRepo()
        val draftStore = InMemoryPendingRegistrationDraftStore()
        draftStore.setDraft(
            com.example.data.PendingRegistrationDraft(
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

        // Verify duplicate registration surfaces Error cleanly
        val dupRepo = FakeRepo().apply {
            registrationFailure = DuplicateRegistrationException("Already registered")
        }
        val dupDraftStore = InMemoryPendingRegistrationDraftStore().apply {
            setDraft(
                com.example.data.PendingRegistrationDraft(
                    fullName = "সাবিনা ইয়াসমিন",
                    schoolCode = "SCH-202",
                    mobileNumber = "01812345678",
                    role = PublicAccountRole.STUDENT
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

        // Verify transient failure falls back to ProfileRequired with prefilled form
        val transientRepo = FakeRepo().apply {
            registrationFailure = IllegalStateException("Network issue")
        }
        val transientDraftStore = InMemoryPendingRegistrationDraftStore().apply {
            setDraft(
                com.example.data.PendingRegistrationDraft(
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
    fun `session profile viewModel bootstraps eligible admin and offers retry instead of registration on transient error`() = runTest {
        val repo = FakeRepo(bootstrapEligible = true)
        repo.shouldBootstrapSucceed = false
        val vm = SessionProfileViewModel(
            userRepository = repo,
            currentUserId = "admin_uid",
            initialDisplayName = "Admin",
            pendingDraftStore = InMemoryPendingRegistrationDraftStore()
        )

        val collected = mutableListOf<SessionProfileUiState>()
        val job = launch { vm.profileState.collect { collected.add(it) } }
        advanceUntilIdle()

        assertTrue(vm.profileState.value is SessionProfileUiState.Error)

        repo.shouldBootstrapSucceed = true
        vm.retryLoadProfile()
        advanceUntilIdle()

        val loaded = vm.profileState.value as? SessionProfileUiState.Loaded
        assertEquals("SCHOOL_ADMIN", loaded?.profile?.role)
        assertEquals("APPROVED", loaded?.profile?.accountStatus)

        job.cancel()
    }

    @Test
    fun `google sign in cancellation clears spinner and shows helpful info message`() = runTest {
        val repo = FakeRepo()
        val serverClient = RetrofitSchoolServerAuthClient(baseUrl = "")
        val vm = AuthViewModel(repo, serverClient, FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        advanceUntilIdle()

        vm.onGoogleSignInStarted()
        assertTrue(vm.uiState.value.login.isGoogleLoading)

        vm.onGoogleSignInCancelled()
        assertFalse(vm.uiState.value.login.isGoogleLoading)
        assertTrue(!vm.uiState.value.login.infoMessage.isNullOrBlank())
    }
}
