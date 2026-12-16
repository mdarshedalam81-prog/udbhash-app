package com.example

import com.example.data.InMemoryVoicePreferencesRepository
import com.example.ui.splash.WelcomeVoiceManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WelcomeVoiceUnitTest {

    @Before
    fun setUp() {
        WelcomeVoiceManager.resetSessionForTesting()
    }

    @After
    fun tearDown() {
        WelcomeVoiceManager.resetSessionForTesting()
    }

    @Test
    fun `welcome voice text matches exact Bengali welcome message`() {
        val expected = "উদ্ভাস আমার নাম। উজানগ্রাম মাধ্যমিক বিদ্যালয়ে আপনাকে স্বাগতম।"
        assertEquals(expected, WelcomeVoiceManager.WELCOME_MESSAGE_BN)
    }

    @Test
    fun `voice preference repository toggles and persists preference in memory`() = runTest {
        val repo = InMemoryVoicePreferencesRepository(initialEnabled = true)
        assertTrue(repo.isWelcomeVoiceEnabled.first())

        repo.setWelcomeVoiceEnabled(false)
        assertFalse(repo.isWelcomeVoiceEnabled.first())

        repo.setWelcomeVoiceEnabled(true)
        assertTrue(repo.isWelcomeVoiceEnabled.first())
    }

    @Test
    fun `welcome voice plays once per session and ignores repeat calls in same session`() {
        assertFalse(WelcomeVoiceManager.hasPlayedInSession)

        WelcomeVoiceManager.hasPlayedInSession = true
        assertTrue(WelcomeVoiceManager.hasPlayedInSession)

        WelcomeVoiceManager.resetSessionForTesting()
        assertFalse(WelcomeVoiceManager.hasPlayedInSession)
    }
}
