package com.example

import com.example.data.OnboardingPreferencesRepository
import com.example.model.AccountStatus
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.navigation.StartupAuthSnapshot
import com.example.ui.navigation.StartupNavigationViewModel
import com.example.ui.navigation.StartupRoute
import com.example.ui.navigation.resolveStartupRoute
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartupNavigationUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeOnboardingRepository(initial: Boolean = false) : OnboardingPreferencesRepository {
        val state = MutableStateFlow(initial)
        override val isOnboardingCompleted: Flow<Boolean> = state
        var setCalls = 0

        override suspend fun setOnboardingCompleted(completed: Boolean) {
            setCalls += 1
            state.value = completed
        }
    }

    @Test
    fun `first launch navigates splash to onboarding and persists completion to login`() = runTest {
        val onboardingRepo = FakeOnboardingRepository(initial = false)
        val authFlow = MutableStateFlow(StartupAuthSnapshot(userId = null))
        val vm = StartupNavigationViewModel(onboardingRepo, authFlow)

        val collectJob = launch { vm.startupRoute.collect {} }
        advanceUntilIdle()

        // 1. Starts on Splash
        assertEquals(StartupRoute.Splash, vm.startupRoute.value)

        // 2. Splash finishes -> First launch goes to Onboarding
        vm.onSplashFinished()
        advanceUntilIdle()
        assertEquals(StartupRoute.Onboarding, vm.startupRoute.value)
        assertFalse(onboardingRepo.state.first())

        // 3. Completing/skipping Onboarding persists flag and transitions to Login
        vm.completeOnboarding()
        advanceUntilIdle()
        assertTrue(onboardingRepo.state.first())
        assertEquals(1, onboardingRepo.setCalls)
        assertEquals(StartupRoute.Login, vm.startupRoute.value)

        collectJob.cancel()
    }

    @Test
    fun `returning unauthenticated user navigates splash directly to login skipping onboarding`() = runTest {
        val onboardingRepo = FakeOnboardingRepository(initial = true)
        val authFlow = MutableStateFlow(StartupAuthSnapshot(userId = null))
        val vm = StartupNavigationViewModel(onboardingRepo, authFlow)

        val collectJob = launch { vm.startupRoute.collect {} }
        advanceUntilIdle()

        assertEquals(StartupRoute.Splash, vm.startupRoute.value)

        vm.onSplashFinished()
        advanceUntilIdle()

        assertEquals(StartupRoute.Login, vm.startupRoute.value)
        collectJob.cancel()
    }

    @Test
    fun `returning authenticated user navigates splash directly to authenticated dashboard session`() = runTest {
        val onboardingRepo = FakeOnboardingRepository(initial = true)
        val authFlow = MutableStateFlow(
            StartupAuthSnapshot(userId = "teacher_uid_42", displayName = "Anisur Rahman")
        )
        val vm = StartupNavigationViewModel(onboardingRepo, authFlow)

        val collectJob = launch { vm.startupRoute.collect {} }
        advanceUntilIdle()

        assertEquals(StartupRoute.Splash, vm.startupRoute.value)

        vm.onSplashFinished()
        advanceUntilIdle()

        assertEquals(
            StartupRoute.AuthenticatedSession(
                userId = "teacher_uid_42",
                displayName = "Anisur Rahman"
            ),
            vm.startupRoute.value
        )
        collectJob.cancel()
    }

    @Test
    fun `returning authenticated user bypasses onboarding even if local onboarding flag was false`() = runTest {
        val onboardingRepo = FakeOnboardingRepository(initial = false)
        val authFlow = MutableStateFlow(
            StartupAuthSnapshot(userId = "admin_uid_1", displayName = "School Admin")
        )
        val vm = StartupNavigationViewModel(onboardingRepo, authFlow)

        val collectJob = launch { vm.startupRoute.collect {} }
        advanceUntilIdle()

        vm.onSplashFinished()
        advanceUntilIdle()

        assertTrue(vm.startupRoute.value is StartupRoute.AuthenticatedSession)
        assertEquals("admin_uid_1", (vm.startupRoute.value as StartupRoute.AuthenticatedSession).userId)
        collectJob.cancel()
    }

    @Test
    fun `login and sign out transition between login and authenticated session without replaying splash or onboarding`() = runTest {
        val onboardingRepo = FakeOnboardingRepository(initial = true)
        val authFlow = MutableStateFlow(StartupAuthSnapshot(userId = null))
        val vm = StartupNavigationViewModel(onboardingRepo, authFlow)

        val collectJob = launch { vm.startupRoute.collect {} }
        vm.onSplashFinished()
        advanceUntilIdle()
        assertEquals(StartupRoute.Login, vm.startupRoute.value)

        // User signs in
        authFlow.value = StartupAuthSnapshot(userId = "student_uid_9", displayName = "Nadia Akter")
        advanceUntilIdle()
        assertEquals(
            StartupRoute.AuthenticatedSession(userId = "student_uid_9", displayName = "Nadia Akter"),
            vm.startupRoute.value
        )

        // User signs out -> returns directly to Login
        authFlow.value = StartupAuthSnapshot(userId = null)
        advanceUntilIdle()
        assertEquals(StartupRoute.Login, vm.startupRoute.value)

        collectJob.cancel()
    }

    @Test
    fun `loading onboarding flag holds splash cleanly and datastore error falls back to onboarding`() = runTest {
        // Pending DataStore state holds Splash instead of flashing an empty screen
        assertEquals(
            StartupRoute.Splash,
            resolveStartupRoute(
                splashCompleted = true,
                isOnboardingCompleted = null,
                authSnapshot = StartupAuthSnapshot(userId = null)
            )
        )

        // Corrupted DataStore error safely emits false -> Onboarding
        val failingRepo = object : OnboardingPreferencesRepository {
            override val isOnboardingCompleted: Flow<Boolean> = flow { throw IOException("Disk read failure") }
            override suspend fun setOnboardingCompleted(completed: Boolean) {}
        }
        val authFlow = MutableStateFlow(StartupAuthSnapshot(userId = null))
        val vm = StartupNavigationViewModel(failingRepo, authFlow)

        val collectJob = launch { vm.startupRoute.collect {} }
        vm.onSplashFinished()
        advanceUntilIdle()

        assertEquals(StartupRoute.Onboarding, vm.startupRoute.value)
        collectJob.cancel()
    }

    @Test
    fun `all role permissions and non-approved account statuses resolve securely without unauthorized bypass`() {
        val roleCases = listOf(
            "SUPER_ADMIN" to UserRole.SUPER_ADMIN,
            "SCHOOL_ADMIN" to UserRole.SCHOOL_ADMIN,
            "ADMIN" to UserRole.SCHOOL_ADMIN,
            "TEACHER" to UserRole.TEACHER,
            "STUDENT" to UserRole.STUDENT,
            "GUARDIAN" to UserRole.GUARDIAN,
            "STAFF" to UserRole.STAFF
        )
        roleCases.forEach { (raw, expected) ->
            val profile = SchoolUserProfile(userId = "u1", role = raw, accountStatus = "APPROVED")
            assertEquals(expected, profile.resolvedRole)
            assertEquals(AccountStatus.APPROVED, profile.resolvedStatus)
        }

        // Unapproved or unrecognized statuses never default to APPROVED
        assertEquals(AccountStatus.PENDING, SchoolUserProfile(accountStatus = "PENDING").resolvedStatus)
        assertEquals(AccountStatus.REJECTED, SchoolUserProfile(accountStatus = "REJECTED").resolvedStatus)
        assertEquals(AccountStatus.SUSPENDED, SchoolUserProfile(accountStatus = "SUSPENDED").resolvedStatus)
        assertEquals(AccountStatus.PENDING, SchoolUserProfile(accountStatus = "UNKNOWN").resolvedStatus)
    }
}
