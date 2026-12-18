package com.example

import com.example.data.InMemoryAppBrandingRepository
import com.example.model.AppBrandingConfig
import com.example.model.HeroSlideItem
import com.example.ui.branding.AppBrandingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AppBrandingUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun appBrandingConfig_defaultsAndLocalizationFallbacks() {
        val defaultConfig = AppBrandingConfig.DEFAULT
        assertEquals("উদ্ভাস", defaultConfig.resolvedAppName(isBengali = true))
        assertEquals("UDBHASH", defaultConfig.resolvedAppName(isBengali = false))
        assertEquals("উজানগ্রাম মাধ্যমিক বিদ্যালয়", defaultConfig.resolvedSchoolName(isBengali = true))
        assertEquals("Ujangram Secondary School", defaultConfig.resolvedSchoolName(isBengali = false))

        val partialConfig = AppBrandingConfig(
            appNameBn = "ক্যাম্পাস প্লাস",
            appNameEn = "",
            schoolNameBn = "",
            schoolNameEn = "Sunrise High School",
            taglineBn = "নতুন ট্যাগলাইন",
            taglineEn = ""
        )
        assertEquals("ক্যাম্পাস প্লাস", partialConfig.resolvedAppName(isBengali = false))
        assertEquals("Sunrise High School", partialConfig.resolvedSchoolName(isBengali = true))
        assertEquals("নতুন ট্যাগলাইন", partialConfig.resolvedTagline(isBengali = false))
    }

    @Test
    fun appBrandingConfig_imageSourceValidationRules() {
        assertTrue(AppBrandingConfig.isValidImageSourceOrBlank(""))
        assertTrue(AppBrandingConfig.isValidImageSourceOrBlank("https://example.com/logo.png"))
        assertTrue(
            AppBrandingConfig.isValidImageSourceOrBlank(
                "data:image/webp;base64,UklGRh4AAABXRUJQVlA4TBEAAAAvAAAAAAfQ//73v/+BiOh/AAA="
            )
        )

        // Insecure HTTP, spaces in URL, unsupported schemes, and oversized strings fail
        assertFalse(AppBrandingConfig.isValidImageSourceOrBlank("http://example.com/logo.png"))
        assertFalse(AppBrandingConfig.isValidImageSourceOrBlank("https://example.com/my logo.png"))
        assertFalse(AppBrandingConfig.isValidImageSourceOrBlank("ftp://example.com/logo.png"))
        assertFalse(
            AppBrandingConfig.isValidImageSourceOrBlank(
                "data:image/webp;base64," + "A".repeat(AppBrandingConfig.MAX_LOGO_SOURCE_CHARS),
                maxLength = AppBrandingConfig.MAX_LOGO_SOURCE_CHARS
            )
        )
    }

    @Test
    fun appBrandingViewModel_editTextDeleteLogoAndSave() = runTest {
        val repo = InMemoryAppBrandingRepository()
        val viewModel = AppBrandingViewModel(repo)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hasUnsavedChanges)
        assertEquals("উদ্ভাস", viewModel.uiState.value.liveBranding.appNameBn)

        viewModel.onAppNameBnChange("উদ্ভাস ডিজিটাল")
        viewModel.onAppNameEnChange("UDBHASH Digital")
        viewModel.onSchoolNameBnChange("নবজাগরণ উচ্চ বিদ্যালয়")
        viewModel.onSchoolNameEnChange("Nabajagaran High School")
        viewModel.onTaglineBnChange("স্মার্ট শিক্ষাঙ্গন")
        viewModel.onTaglineEnChange("Smart Campus")
        viewModel.onLogoUrlInputChange("https://example.com/new-logo.webp")

        assertTrue(viewModel.uiState.value.hasUnsavedChanges)

        viewModel.saveAllBranding()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hasUnsavedChanges)
        assertNull(viewModel.uiState.value.errorMessage)
        assertNotNull(viewModel.uiState.value.statusMessage)

        val saved = repo.observeBranding().first()
        assertEquals("উদ্ভাস ডিজিটাল", saved.appNameBn)
        assertEquals("UDBHASH Digital", saved.appNameEn)
        assertEquals("নবজাগরণ উচ্চ বিদ্যালয়", saved.schoolNameBn)
        assertEquals("Nabajagaran High School", saved.schoolNameEn)
        assertEquals("https://example.com/new-logo.webp", saved.logoImageSource)

        // Delete logo clears custom logo and saves cleanly
        viewModel.deleteLogo()
        assertEquals("", viewModel.uiState.value.logoImageSourceInput)
        assertTrue(viewModel.uiState.value.hasUnsavedChanges)

        viewModel.saveAllBranding()
        advanceUntilIdle()
        assertEquals("", repo.observeBranding().first().logoImageSource)
    }

    @Test
    fun appBrandingViewModel_validationRejectsBlankNamesAndHttpLogo() = runTest {
        val repo = InMemoryAppBrandingRepository()
        val viewModel = AppBrandingViewModel(repo)
        advanceUntilIdle()

        // Blank app name rejected
        viewModel.onAppNameBnChange("")
        viewModel.onAppNameEnChange("")
        viewModel.saveAllBranding()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals("উদ্ভাস", repo.observeBranding().first().appNameBn)

        // Restore app name, enter invalid HTTP logo URL
        viewModel.onAppNameBnChange("উদ্ভাস")
        viewModel.onLogoUrlInputChange("http://insecure.example.com/logo.png")
        viewModel.saveAllBranding()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals("", repo.observeBranding().first().logoImageSource)
    }

    @Test
    fun appBrandingViewModel_heroSlideAddEditReorderDeleteAndMaxLimit() = runTest {
        val repo = InMemoryAppBrandingRepository()
        val viewModel = AppBrandingViewModel(repo)
        advanceUntilIdle()

        // Add slide 1
        viewModel.startAddHeroSlide()
        assertTrue(viewModel.uiState.value.heroEditor.isVisible)
        assertFalse(viewModel.uiState.value.heroEditor.isEditMode)

        // Empty submission in hero editor shows error
        viewModel.saveHeroSlideDraft()
        assertNotNull(viewModel.uiState.value.heroEditor.errorMessage)
        assertTrue(viewModel.uiState.value.heroEditor.isVisible)

        // Fill valid slide 1
        viewModel.onHeroTitleBnChange("প্রথম ব্যানার")
        viewModel.onHeroTitleEnChange("First Banner")
        viewModel.onHeroSubtitleBnChange("স্বাগতম")
        viewModel.onHeroSubtitleEnChange("Welcome")
        viewModel.onHeroImageSourceChange("https://example.com/hero1.webp")
        viewModel.saveHeroSlideDraft()

        assertFalse(viewModel.uiState.value.heroEditor.isVisible)
        assertEquals(1, viewModel.uiState.value.heroSlidesDraft.size)
        val slide1 = viewModel.uiState.value.heroSlidesDraft.first()
        assertEquals("প্রথম ব্যানার", slide1.titleBn)

        // Add slide 2
        viewModel.startAddHeroSlide()
        viewModel.onHeroTitleBnChange("দ্বিতীয় ব্যানার")
        viewModel.onHeroTitleEnChange("Second Banner")
        viewModel.onHeroImageSourceChange("https://example.com/hero2.webp")
        viewModel.saveHeroSlideDraft()
        assertEquals(2, viewModel.uiState.value.heroSlidesDraft.size)

        // Edit slide 1
        viewModel.startEditHeroSlide(slide1)
        assertTrue(viewModel.uiState.value.heroEditor.isVisible)
        assertTrue(viewModel.uiState.value.heroEditor.isEditMode)
        viewModel.onHeroTitleBnChange("আপডেটেড ব্যানার")
        viewModel.saveHeroSlideDraft()
        assertEquals("আপডেটেড ব্যানার", viewModel.uiState.value.heroSlidesDraft[0].titleBn)

        // Reorder: move slide 2 up -> becomes index 0
        viewModel.moveHeroSlideUp(1)
        assertEquals("দ্বিতীয় ব্যানার", viewModel.uiState.value.heroSlidesDraft[0].titleBn)
        assertEquals("আপডেটেড ব্যানার", viewModel.uiState.value.heroSlidesDraft[1].titleBn)

        // Reorder: move index 0 back down
        viewModel.moveHeroSlideDown(0)
        assertEquals("আপডেটেড ব্যানার", viewModel.uiState.value.heroSlidesDraft[0].titleBn)

        // Delete slide 1
        viewModel.deleteHeroSlide(slide1.id)
        assertEquals(1, viewModel.uiState.value.heroSlidesDraft.size)
        assertEquals("দ্বিতীয় ব্যানার", viewModel.uiState.value.heroSlidesDraft[0].titleBn)

        // Add 4 more to reach MAX_HERO_SLIDES (5)
        repeat(4) { i ->
            viewModel.startAddHeroSlide()
            viewModel.onHeroTitleEnChange("Banner ${i + 3}")
            viewModel.onHeroImageSourceChange("https://example.com/hero_${i + 3}.webp")
            viewModel.saveHeroSlideDraft()
        }
        assertEquals(AppBrandingConfig.MAX_HERO_SLIDES, viewModel.uiState.value.heroSlidesDraft.size)

        // Adding a 6th slide is blocked with error message
        viewModel.startAddHeroSlide()
        assertFalse(viewModel.uiState.value.heroEditor.isVisible)
        assertNotNull(viewModel.uiState.value.errorMessage)

        // Save to repo & verify persistence
        viewModel.saveAllBranding()
        advanceUntilIdle()
        assertEquals(AppBrandingConfig.MAX_HERO_SLIDES, repo.observeBranding().first().heroImages.size)

        // Reset restores defaults and clears hero images
        viewModel.resetAllToDefaults()
        advanceUntilIdle()
        val afterReset = repo.observeBranding().first()
        assertEquals(AppBrandingConfig.DEFAULT, afterReset)
        assertTrue(viewModel.uiState.value.heroSlidesDraft.isEmpty())
        assertEquals("", viewModel.uiState.value.logoImageSourceInput)
        assertFalse(viewModel.uiState.value.hasUnsavedChanges)
    }
}
