package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.example.data.DataStoreOnboardingPreferencesRepository
import com.example.data.OnboardingPreferencesRepository
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.onboarding.OnboardingViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnboardingRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeOnboardingRepository(initial: Boolean = false) : OnboardingPreferencesRepository {
        private val state = MutableStateFlow(initial)
        override val isOnboardingCompleted: Flow<Boolean> = state
        override suspend fun setOnboardingCompleted(completed: Boolean) {
            state.value = completed
        }
    }

    @Test
    fun `next button navigates through all three pages and shows get started on final page`() {
        var completed = false
        composeTestRule.setContent {
            MyApplicationTheme {
                OnboardingScreen(onOnboardingCompleted = { completed = true })
            }
        }
        composeTestRule.waitForIdle()

        // Page 1 assertions
        composeTestRule.onNodeWithText("উদ্ভাস").assertIsDisplayed()
        composeTestRule.onNodeWithText("উজানগ্রাম মাধ্যমিক বিদ্যালয়").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_title_0")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("স্মার্ট শিক্ষার নতুন দিগন্ত")
        composeTestRule.onNodeWithTag("onboarding_description_0")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("ডিজিটাল প্রযুক্তির মাধ্যমে শিক্ষা ও শেখার অভিজ্ঞতাকে আরও সহজ ও সমৃদ্ধ করুন।")
        composeTestRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()

        // Navigate to Page 2
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_title_1")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("সবার সঙ্গে সহজ যোগাযোগ")
        composeTestRule.onNodeWithTag("onboarding_description_1")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("শিক্ষক, শিক্ষার্থী ও অভিভাবকদের মধ্যে প্রয়োজনীয় তথ্য ও যোগাযোগ এক জায়গায়।")
        composeTestRule.onNodeWithTag("onboarding_skip_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()

        // Navigate to Page 3
        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_title_2")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("বিদ্যালয় ব্যবস্থাপনা এখন সহজ")
        composeTestRule.onNodeWithTag("onboarding_description_2")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("উপস্থিতি, রুটিন, পরীক্ষা, ফলাফল ও নোটিশ পরিচালনা করুন সহজেই।")
        composeTestRule.onNodeWithTag("onboarding_skip_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("onboarding_get_started_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("শুরু করুন").assertIsDisplayed()

        // Click Get Started
        composeTestRule.onNodeWithTag("onboarding_get_started_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun `horizontal swipe navigates forward and backward across pages`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                OnboardingScreen(onOnboardingCompleted = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_pager").performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_1").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_pager").performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_2").assertIsDisplayed()
        composeTestRule.onNodeWithText("শুরু করুন").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_pager").performTouchInput { swipeRight() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_1").assertIsDisplayed()
    }

    @Test
    fun `skip button completes onboarding immediately`() {
        var completed = false
        composeTestRule.setContent {
            MyApplicationTheme {
                OnboardingScreen(onOnboardingCompleted = { completed = true })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun `page indicators allow direct page navigation`() {
        composeTestRule.setContent {
            MyApplicationTheme {
                OnboardingScreen(onOnboardingCompleted = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_indicator_2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_get_started_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_indicator_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_0").assertIsDisplayed()
    }

    @Test
    fun `viewmodel persists onboarding completion status for returning users`() = runTest {
        val fakeRepo = FakeOnboardingRepository(initial = false)
        val viewModel = OnboardingViewModel(fakeRepo)

        assertEquals(false, viewModel.isOnboardingCompleted.first { it != null })

        viewModel.completeOnboarding()
        assertEquals(true, fakeRepo.isOnboardingCompleted.first { it })
    }

    @Test
    fun `datastore repository stores and retrieves onboarding completion status`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = DataStoreOnboardingPreferencesRepository(context)

        assertFalse(repository.isOnboardingCompleted.first())
        repository.setOnboardingCompleted(true)
        assertTrue(repository.isOnboardingCompleted.first())
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-mdpi")
    fun `layout displays cleanly on small Android screens without clipping`() {
        assertAllOnboardingPagesRenderCleanly()
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xxhdpi")
    fun `layout displays cleanly on medium Android screens without clipping`() {
        assertAllOnboardingPagesRenderCleanly()
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `layout displays cleanly on large Android screens without clipping`() {
        assertAllOnboardingPagesRenderCleanly()
    }

    private fun assertAllOnboardingPagesRenderCleanly() {
        composeTestRule.setContent {
            MyApplicationTheme {
                OnboardingScreen(onOnboardingCompleted = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_title_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_description_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_indicators").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_next_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_description_1").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("onboarding_title_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_description_2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_get_started_button").assertIsDisplayed()
    }
}
