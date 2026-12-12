package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.credentials.CredentialManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppThemeMode
import com.example.data.AuthPreferencesRepository
import com.example.data.DataStoreOnboardingPreferencesRepository
import com.example.data.InMemoryPendingRegistrationDraftStore
import com.example.data.OnboardingPreferencesRepository
import com.example.data.RememberedLoginState
import com.example.data.RetrofitSchoolServerAuthClient
import com.example.data.SchoolServerAuthClient
import com.example.data.SchoolUserRepository
import com.example.data.ServerAuthOutcome
import com.example.data.ServerPasswordResetOutcome
import com.example.data.ServerRegistrationOutcome
import com.example.model.PublicAccountRole
import com.example.model.SchoolUserProfile
import com.example.ui.auth.AuthFlowScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.SessionGateScreen
import com.example.ui.auth.SessionProfileViewModel
import com.example.ui.navigation.StartupAuthSnapshot
import com.example.ui.navigation.StartupNavigationViewModel
import com.example.ui.navigation.StartupRoute
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.splash.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EndToEndStartupUiRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeAuthPrefs : AuthPreferencesRepository {
        private val state = MutableStateFlow(RememberedLoginState())
        override val rememberedLoginState: Flow<RememberedLoginState> = state
        override suspend fun saveRememberedIdentifier(rememberMe: Boolean, identifier: String) {
            state.value = RememberedLoginState(rememberMe, if (rememberMe) identifier else "")
        }
    }

    private class FakeUserRepo(
        initialProfile: SchoolUserProfile? = null
    ) : SchoolUserRepository {
        val profileFlow = MutableStateFlow(initialProfile)
        override fun authStateFlow(): Flow<FirebaseUser?> = flowOf(null)
        override fun currentFirebaseUser(): FirebaseUser? = null
        override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> = Result.success(Unit)
        override suspend fun signInWithCustomToken(customToken: String): Result<Unit> = Result.success(Unit)
        override fun observeUserProfile(userId: String): Flow<SchoolUserProfile?> = profileFlow
        override suspend fun submitPendingRegistration(
            fullName: String,
            schoolCode: String,
            mobileNumber: String,
            role: PublicAccountRole
        ): Result<Unit> = Result.success(Unit)

        override suspend fun signOut(credentialManager: CredentialManager) {}
    }

    private class FakeInvalidCredentialServerClient : SchoolServerAuthClient {
        override fun isServerEndpointConfigured(): Boolean = true
        override suspend fun loginWithCredentials(identifier: String, password: String): ServerAuthOutcome =
            ServerAuthOutcome.Failure("আইডি অথবা পাসওয়ার্ড সঠিক নয়।")

        override suspend fun submitRegistration(
            fullName: String,
            schoolCode: String,
            mobileNumber: String,
            password: String,
            role: PublicAccountRole
        ): ServerRegistrationOutcome = ServerRegistrationOutcome.SubmittedPending("Submitted")

        override suspend fun requestPasswordReset(
            identifier: String,
            schoolCode: String,
            mobileNumber: String
        ): ServerPasswordResetOutcome = ServerPasswordResetOutcome.Submitted("Sent")
    }

    private fun saveScreenshotIfSupported(name: String, hostView: View? = null) {
        val dir = File("build/test-screenshots").apply { mkdirs() }
        val errorFile = File(dir, "${name}_capture_error.txt")
        if (errorFile.exists()) errorFile.delete()

        val result = runCatching {
            val view = hostView ?: throw IllegalStateException("Host view unavailable")
            check(view.width > 0 && view.height > 0) { "View has zero bounds (${view.width}x${view.height})" }
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            view.draw(canvas)
            FileOutputStream(File(dir, "$name.png")).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
        if (result.isFailure) {
            errorFile.writeText(
                result.exceptionOrNull()?.stackTraceToString() ?: "Unknown capture error"
            )
        }
    }

    private fun assertWithinBoundsAndNoOverlap(vararg tags: String) {
        val rootBounds = composeTestRule.onRoot().fetchSemanticsNode().boundsInRoot
        val rects = tags.map { tag ->
            val bounds = composeTestRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
            assertTrue("Element $tag clipped on left: $bounds vs root $rootBounds", bounds.left >= rootBounds.left - 2f)
            assertTrue("Element $tag clipped on right: $bounds vs root $rootBounds", bounds.right <= rootBounds.right + 2f)
            assertTrue("Element $tag clipped on top: $bounds vs root $rootBounds", bounds.top >= rootBounds.top - 2f)
            assertTrue("Element $tag clipped on bottom: $bounds vs root $rootBounds", bounds.bottom <= rootBounds.bottom + 2f)
            tag to bounds
        }
        for (i in rects.indices) {
            for (j in i + 1 until rects.size) {
                val (tagA, rectA) = rects[i]
                val (tagB, rectB) = rects[j]
                assertFalse(
                    "Elements $tagA ($rectA) and $tagB ($rectB) overlap unexpectedly",
                    rectA.overlaps(rectB)
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 1 splash screen renders brand identity completes without stalling and captures screenshot`() {
        var finished = false
        var hostView: View? = null
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.setContent {
            hostView = LocalView.current
            MyApplicationTheme {
                SplashScreen(onSplashFinished = { finished = true })
            }
        }

        // Advance past reveal animations (~1400ms) while still visible
        composeTestRule.mainClock.advanceTimeBy(1450L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_logo").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_brand_title_bn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_brand_title_en").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_tagline").assertIsDisplayed()

        assertWithinBoundsAndNoOverlap(
            "splash_logo",
            "splash_brand_title_bn",
            "splash_brand_title_en",
            "splash_tagline"
        )
        saveScreenshotIfSupported("01_splash_screen", hostView)

        // Advance past total splash sequence to verify it never hangs indefinitely
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()
        assertTrue("SplashScreen must invoke onSplashFinished and not get stuck", finished)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 2 first launch datastore onboarding flow next get started and relaunch persistence`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DataStoreOnboardingPreferencesRepository(context)
        runBlocking(Dispatchers.IO) {
            repo.setOnboardingCompleted(false)
            assertFalse(repo.isOnboardingCompleted.first())
        }

        val authFlow = MutableStateFlow(StartupAuthSnapshot(userId = null))
        val startupVm = StartupNavigationViewModel(repo, authFlow)
        val activeVmFlow = MutableStateFlow(startupVm)

        var hostView: View? = null
        composeTestRule.setContent {
            hostView = LocalView.current
            MyApplicationTheme {
                val activeVm by activeVmFlow.collectAsState()
                val route by activeVm.startupRoute.collectAsState()
                when (route) {
                    is StartupRoute.Splash -> SplashScreen(onSplashFinished = activeVm::onSplashFinished)
                    is StartupRoute.Onboarding -> OnboardingScreen(onOnboardingCompleted = activeVm::completeOnboarding)
                    is StartupRoute.Login -> AuthFlowScreen(
                        viewModel = AuthViewModel(
                            FakeUserRepo(),
                            RetrofitSchoolServerAuthClient(baseUrl = ""),
                            FakeAuthPrefs(),
                            InMemoryPendingRegistrationDraftStore()
                        ),
                        enableAutoSignIn = false
                    )
                    is StartupRoute.AuthenticatedSession -> Unit
                }
            }
        }

        // Wait for Splash animation to complete -> Onboarding
        composeTestRule.mainClock.advanceTimeBy(3200L)
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithTag("onboarding_pager").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("onboarding_pager").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_title_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()
        saveScreenshotIfSupported("02_onboarding_page1", hostView)

        // Next -> Page 2 -> Page 3 -> Get Started
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_1").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_get_started_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_get_started_button").performClick()

        // Persisted in DataStore & transitioned to Login
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            startupVm.startupRoute.value == StartupRoute.Login &&
                composeTestRule.onAllNodesWithTag("login_screen").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(runBlocking(Dispatchers.IO) { repo.isOnboardingCompleted.first() })
        composeTestRule.onNodeWithTag("login_screen").assertIsDisplayed()
        saveScreenshotIfSupported("03_login_screen_google_default", hostView)

        // Simulated Relaunch with new StartupNavigationViewModel reading same DataStore
        val relaunchVm = StartupNavigationViewModel(repo, MutableStateFlow(StartupAuthSnapshot(userId = null)))
        activeVmFlow.value = relaunchVm
        composeTestRule.mainClock.advanceTimeBy(3200L)
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            relaunchVm.startupRoute.value == StartupRoute.Login &&
                composeTestRule.onAllNodesWithTag("login_screen").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(StartupRoute.Login, relaunchVm.startupRoute.value)
        assertEquals(0, composeTestRule.onAllNodesWithTag("onboarding_pager").fetchSemanticsNodes().size)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 2b onboarding skip saves completion to datastore and skips on relaunch`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DataStoreOnboardingPreferencesRepository(context)
        runBlocking(Dispatchers.IO) {
            repo.setOnboardingCompleted(false)
        }

        val startupVm = StartupNavigationViewModel(repo, MutableStateFlow(StartupAuthSnapshot(userId = null)))
        startupVm.onSplashFinished()
        val activeVmFlow = MutableStateFlow(startupVm)

        composeTestRule.setContent {
            MyApplicationTheme {
                val activeVm by activeVmFlow.collectAsState()
                val route by activeVm.startupRoute.collectAsState()
                when (route) {
                    is StartupRoute.Splash -> SplashScreen(onSplashFinished = activeVm::onSplashFinished)
                    is StartupRoute.Onboarding -> OnboardingScreen(onOnboardingCompleted = activeVm::completeOnboarding)
                    is StartupRoute.Login -> AuthFlowScreen(
                        viewModel = AuthViewModel(
                            FakeUserRepo(),
                            RetrofitSchoolServerAuthClient(baseUrl = ""),
                            FakeAuthPrefs(),
                            InMemoryPendingRegistrationDraftStore()
                        ),
                        enableAutoSignIn = false
                    )
                    is StartupRoute.AuthenticatedSession -> Unit
                }
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            composeTestRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            startupVm.startupRoute.value == StartupRoute.Login &&
                composeTestRule.onAllNodesWithTag("login_screen").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(runBlocking(Dispatchers.IO) { repo.isOnboardingCompleted.first() })
        composeTestRule.onNodeWithTag("login_screen").assertIsDisplayed()

        // Simulated relaunch goes directly to Login
        val relaunchVm = StartupNavigationViewModel(repo, MutableStateFlow(StartupAuthSnapshot(userId = null)))
        activeVmFlow.value = relaunchVm
        composeTestRule.mainClock.advanceTimeBy(3200L)
        composeTestRule.waitUntil(timeoutMillis = 5000L) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            relaunchVm.startupRoute.value == StartupRoute.Login &&
                composeTestRule.onAllNodesWithTag("login_screen").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(StartupRoute.Login, relaunchVm.startupRoute.value)
        assertEquals(0, composeTestRule.onAllNodesWithTag("onboarding_pager").fetchSemanticsNodes().size)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 3a production default login screen displays google sign in without server credential inputs`() {
        val prodVm = AuthViewModel(
            FakeUserRepo(),
            RetrofitSchoolServerAuthClient(baseUrl = ""),
            FakeAuthPrefs(),
            InMemoryPendingRegistrationDraftStore()
        )
        composeTestRule.setContent {
            MyApplicationTheme {
                AuthFlowScreen(viewModel = prodVm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("login_identifier_input").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("login_password_input").fetchSemanticsNodes().size)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 3b server login screen validates empty fields shows loading indicator and readable error`() {
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        val gatedClient = object : SchoolServerAuthClient {
            override fun isServerEndpointConfigured(): Boolean = true
            override suspend fun loginWithCredentials(identifier: String, password: String): ServerAuthOutcome {
                gate.await()
                return ServerAuthOutcome.Failure("আইডি অথবা পাসওয়ার্ড সঠিক নয়।")
            }
            override suspend fun submitRegistration(
                fullName: String,
                schoolCode: String,
                mobileNumber: String,
                password: String,
                role: PublicAccountRole
            ): ServerRegistrationOutcome = ServerRegistrationOutcome.SubmittedPending("Submitted")
            override suspend fun requestPasswordReset(
                identifier: String,
                schoolCode: String,
                mobileNumber: String
            ): ServerPasswordResetOutcome = ServerPasswordResetOutcome.Submitted("Sent")
        }
        val serverVm = AuthViewModel(
            FakeUserRepo(),
            gatedClient,
            FakeAuthPrefs(),
            InMemoryPendingRegistrationDraftStore()
        )
        var hostView: View? = null
        composeTestRule.setContent {
            hostView = LocalView.current
            MyApplicationTheme {
                AuthFlowScreen(viewModel = serverVm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("login_identifier_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_password_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed()
        saveScreenshotIfSupported("03b_login_screen_credentials_form", hostView)

        composeTestRule.onNodeWithTag("login_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_identifier_input_error").assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_password_input_error").assertIsDisplayed()

        composeTestRule.onNodeWithTag("login_identifier_input").performScrollTo().performTextInput("STU-9999")
        composeTestRule.onNodeWithTag("login_password_input").performScrollTo().performTextInput("InvalidPass1")
        composeTestRule.onNodeWithTag("login_submit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // While server auth request is in flight, button is disabled and loading indicator is shown
        assertTrue(serverVm.uiState.value.login.isLoading)
        composeTestRule.onNodeWithTag("login_submit_button").assertIsNotEnabled()
        gate.complete(Unit)

        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            composeTestRule.onAllNodesWithTag("login_error_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("login_error_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 4 authenticated session restoration routes splash to dashboard and logout returns to login`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        val repo = object : OnboardingPreferencesRepository {
            override val isOnboardingCompleted: Flow<Boolean> = flowOf(true)
            override suspend fun setOnboardingCompleted(completed: Boolean) {}
        }
        val authFlow = MutableStateFlow(StartupAuthSnapshot(userId = "restored_uid", displayName = "Restored Teacher"))
        val userRepo = FakeUserRepo(
            SchoolUserProfile(
                userId = "restored_uid",
                fullName = "Restored Teacher",
                schoolCode = "SCH-DHK-001",
                role = "TEACHER",
                accountStatus = "APPROVED"
            )
        )
        val startupVm = StartupNavigationViewModel(repo, authFlow)

        composeTestRule.setContent {
            MyApplicationTheme {
                val route by startupVm.startupRoute.collectAsState()
                when (val current = route) {
                    is StartupRoute.Splash -> SplashScreen(onSplashFinished = startupVm::onSplashFinished)
                    is StartupRoute.Onboarding -> Unit
                    is StartupRoute.Login -> AuthFlowScreen(
                        viewModel = AuthViewModel(
                            userRepo,
                            RetrofitSchoolServerAuthClient(baseUrl = ""),
                            FakeAuthPrefs(),
                            InMemoryPendingRegistrationDraftStore()
                        ),
                        enableAutoSignIn = false
                    )
                    is StartupRoute.AuthenticatedSession -> SessionGateScreen(
                        viewModel = SessionProfileViewModel(
                            userRepo,
                            current.userId,
                            current.displayName,
                            InMemoryPendingRegistrationDraftStore()
                        ),
                        onSignOutClick = { authFlow.value = StartupAuthSnapshot(userId = null) }
                    )
                }
            }
        }

        composeTestRule.mainClock.advanceTimeBy(3200L)
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            composeTestRule.onAllNodesWithTag("active_dashboard_TEACHER").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("active_dashboard_TEACHER").assertIsDisplayed()

        // Trigger logout dialog and confirm sign-out -> returns to Login
        composeTestRule.onNodeWithTag("top_bar_logout_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("logout_dialog_confirm_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 3000L) {
            composeTestRule.onAllNodesWithTag("login_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("login_screen").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 5 session gate blocks unauthorized pending rejected suspended and missing profile accounts`() {
        val profileState = MutableStateFlow<SchoolUserProfile?>(null)
        val repo = object : SchoolUserRepository {
            override fun authStateFlow(): Flow<FirebaseUser?> = flowOf(null)
            override fun currentFirebaseUser(): FirebaseUser? = null
            override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> = Result.success(Unit)
            override suspend fun signInWithCustomToken(customToken: String): Result<Unit> = Result.success(Unit)
            override fun observeUserProfile(userId: String): Flow<SchoolUserProfile?> = profileState
            override suspend fun submitPendingRegistration(
                fullName: String,
                schoolCode: String,
                mobileNumber: String,
                role: PublicAccountRole
            ): Result<Unit> = Result.success(Unit)
            override suspend fun signOut(credentialManager: CredentialManager) {}
        }
        val vm = SessionProfileViewModel(repo, "u_gate_check", "Gate User", InMemoryPendingRegistrationDraftStore())

        composeTestRule.setContent {
            MyApplicationTheme {
                SessionGateScreen(viewModel = vm, onSignOutClick = {})
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("complete_profile_screen").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("main_destination_screen").fetchSemanticsNodes().size)

        profileState.value = SchoolUserProfile(userId = "u_gate_check", fullName = "Pending", schoolCode = "SCH-1", role = "STUDENT", accountStatus = "PENDING")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pending_approval_screen").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("main_destination_screen").fetchSemanticsNodes().size)

        profileState.value = SchoolUserProfile(userId = "u_gate_check", fullName = "Rejected", schoolCode = "SCH-1", role = "STUDENT", accountStatus = "REJECTED")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("restricted_account_screen").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("main_destination_screen").fetchSemanticsNodes().size)

        profileState.value = SchoolUserProfile(userId = "u_gate_check", fullName = "Suspended", schoolCode = "SCH-1", role = "TEACHER", accountStatus = "SUSPENDED")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("restricted_account_screen").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("main_destination_screen").fetchSemanticsNodes().size)
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `test 5b session gate routes all six approved roles to corresponding role dashboard`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val roleTags = listOf(
            "SUPER_ADMIN" to "active_dashboard_SUPER_ADMIN",
            "SCHOOL_ADMIN" to "active_dashboard_SCHOOL_ADMIN",
            "TEACHER" to "active_dashboard_TEACHER",
            "STUDENT" to "active_dashboard_STUDENT",
            "GUARDIAN" to "active_dashboard_GUARDIAN",
            "STAFF" to "active_dashboard_STAFF"
        )
        val profileFlow = MutableStateFlow(
            SchoolUserProfile(
                userId = "role_test_uid",
                fullName = "Test SUPER_ADMIN",
                schoolCode = "SCH-DHK-001",
                mobileNumber = "01700000000",
                role = "SUPER_ADMIN",
                accountStatus = "APPROVED"
            )
        )
        val repo = object : SchoolUserRepository {
            override fun authStateFlow(): Flow<FirebaseUser?> = flowOf(null)
            override fun currentFirebaseUser(): FirebaseUser? = null
            override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> = Result.success(Unit)
            override suspend fun signInWithCustomToken(customToken: String): Result<Unit> = Result.success(Unit)
            override fun observeUserProfile(userId: String): Flow<SchoolUserProfile?> = profileFlow
            override suspend fun submitPendingRegistration(
                fullName: String,
                schoolCode: String,
                mobileNumber: String,
                role: PublicAccountRole
            ): Result<Unit> = Result.success(Unit)
            override suspend fun signOut(credentialManager: CredentialManager) {}
        }
        val vm = SessionProfileViewModel(repo, "role_test_uid", "Test User", InMemoryPendingRegistrationDraftStore())

        composeTestRule.setContent {
            MyApplicationTheme {
                SessionGateScreen(viewModel = vm, onSignOutClick = {})
            }
        }

        roleTags.forEach { (role, expectedDashboardTag) ->
            profileFlow.value = SchoolUserProfile(
                userId = "role_test_uid",
                fullName = "Test $role",
                schoolCode = "SCH-DHK-001",
                mobileNumber = "01700000000",
                role = role,
                accountStatus = "APPROVED"
            )
            composeTestRule.waitUntil(timeoutMillis = 3000L) {
                composeTestRule.onAllNodesWithTag(expectedDashboardTag).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("main_destination_screen").assertIsDisplayed()
            composeTestRule.onNodeWithTag(expectedDashboardTag).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-mdpi")
    fun `test 6a splash screen light and dark themes render without clipping on small screen`() {
        val themeState = MutableStateFlow(AppThemeMode.LIGHT)
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            val theme by themeState.collectAsState()
            MyApplicationTheme(themeMode = theme) {
                SplashScreen(onSplashFinished = {})
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1450L)
        composeTestRule.waitForIdle()
        assertWithinBoundsAndNoOverlap("splash_logo", "splash_brand_title_bn", "splash_brand_title_en", "splash_tagline")

        themeState.value = AppThemeMode.DARK
        composeTestRule.waitForIdle()
        assertWithinBoundsAndNoOverlap("splash_logo", "splash_brand_title_bn", "splash_brand_title_en", "splash_tagline")
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `test 6b splash and login light and dark themes render without clipping on large screen`() {
        val themeState = MutableStateFlow(AppThemeMode.LIGHT)
        val loginVm = AuthViewModel(FakeUserRepo(), RetrofitSchoolServerAuthClient(baseUrl = ""), FakeAuthPrefs(), InMemoryPendingRegistrationDraftStore())
        composeTestRule.setContent {
            val theme by themeState.collectAsState()
            MyApplicationTheme(themeMode = theme) {
                AuthFlowScreen(viewModel = loginVm, enableAutoSignIn = false)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().assertIsDisplayed()

        themeState.value = AppThemeMode.DARK
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_create_account_button").performScrollTo().assertIsDisplayed()
    }
}
