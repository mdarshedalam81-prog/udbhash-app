package com.example.ui.branding

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppBrandingRepository
import com.example.data.FirebaseAppBrandingRepository
import com.example.data.InMemoryAppBrandingRepository
import com.example.model.AppBrandingConfig
import com.example.model.HeroSlideItem
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class HeroSlideEditorState(
    val isVisible: Boolean = false,
    val editingSlideId: String? = null,
    val titleBn: String = "",
    val titleEn: String = "",
    val subtitleBn: String = "",
    val subtitleEn: String = "",
    val imageSource: String = "",
    val isProcessingImage: Boolean = false,
    val errorMessage: String? = null
) {
    val isEditMode: Boolean get() = editingSlideId != null
}

data class AppBrandingUiState(
    val liveBranding: AppBrandingConfig = AppBrandingConfig.DEFAULT,
    val appNameBnInput: String = AppBrandingConfig.DEFAULT_APP_NAME_BN,
    val appNameEnInput: String = AppBrandingConfig.DEFAULT_APP_NAME_EN,
    val schoolNameBnInput: String = AppBrandingConfig.DEFAULT_SCHOOL_NAME_BN,
    val schoolNameEnInput: String = AppBrandingConfig.DEFAULT_SCHOOL_NAME_EN,
    val taglineBnInput: String = AppBrandingConfig.DEFAULT_TAGLINE_BN,
    val taglineEnInput: String = AppBrandingConfig.DEFAULT_TAGLINE_EN,
    val logoImageSourceInput: String = "",
    val heroSlidesDraft: List<HeroSlideItem> = emptyList(),
    val hasUnsavedChanges: Boolean = false,
    val isProcessingLogo: Boolean = false,
    val isSaving: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val heroEditor: HeroSlideEditorState = HeroSlideEditorState()
)

class AppBrandingViewModel(
    private val repository: AppBrandingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppBrandingUiState())
    val uiState: StateFlow<AppBrandingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeBranding().collect { remote ->
                _uiState.update { state ->
                    if (!state.hasUnsavedChanges) {
                        state.copy(
                            liveBranding = remote,
                            appNameBnInput = remote.appNameBn,
                            appNameEnInput = remote.appNameEn,
                            schoolNameBnInput = remote.schoolNameBn,
                            schoolNameEnInput = remote.schoolNameEn,
                            taglineBnInput = remote.taglineBn,
                            taglineEnInput = remote.taglineEn,
                            logoImageSourceInput = remote.logoImageSource,
                            heroSlidesDraft = remote.heroImages
                        )
                    } else {
                        state.copy(liveBranding = remote)
                    }
                }
            }
        }
    }

    fun onAppNameBnChange(value: String) {
        _uiState.update {
            it.copy(
                appNameBnInput = value.take(60),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onAppNameEnChange(value: String) {
        _uiState.update {
            it.copy(
                appNameEnInput = value.take(60),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onSchoolNameBnChange(value: String) {
        _uiState.update {
            it.copy(
                schoolNameBnInput = value.take(150),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onSchoolNameEnChange(value: String) {
        _uiState.update {
            it.copy(
                schoolNameEnInput = value.take(150),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onTaglineBnChange(value: String) {
        _uiState.update {
            it.copy(
                taglineBnInput = value.take(160),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onTaglineEnChange(value: String) {
        _uiState.update {
            it.copy(
                taglineEnInput = value.take(160),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun onLogoUrlInputChange(value: String) {
        _uiState.update {
            it.copy(
                logoImageSourceInput = value.trim(),
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = null
            )
        }
    }

    fun pickLogoFromGallery(uri: Uri) {
        if (_uiState.value.isProcessingLogo || _uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingLogo = true,
                    errorMessage = null,
                    statusMessage = null
                )
            }
            val result = repository.compressPickedImageToDataUrl(uri, isHero = false)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { dataUrl ->
                        state.copy(
                            isProcessingLogo = false,
                            logoImageSourceInput = dataUrl,
                            hasUnsavedChanges = true,
                            statusMessage = trStatic(
                                "নতুন লোগো যুক্ত হয়েছে! স্থায়ীভাবে কার্যকর করতে 'সেভ ও প্রকাশ করুন' চাপুন।",
                                "New logo selected! Tap 'Save & Publish' to apply across all devices."
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            isProcessingLogo = false,
                            errorMessage = err.message ?: trStatic(
                                "লোগো ছবি প্রসেস করা যায়নি।",
                                "Failed to process logo image."
                            )
                        )
                    }
                )
            }
        }
    }

    fun deleteLogo() {
        _uiState.update {
            it.copy(
                logoImageSourceInput = "",
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = trStatic(
                    "কাস্টম লোগো সরানো হয়েছে (ডিফল্ট লোগো দেখাবে)। পরিবর্তন সেভ করতে 'সেভ ও প্রকাশ করুন' চাপুন।",
                    "Custom logo removed (will revert to default). Tap 'Save & Publish' to apply."
                )
            )
        }
    }

    // --- Hero Slide Add / Edit / Delete ---
    fun startAddHeroSlide() {
        if (_uiState.value.heroSlidesDraft.size >= AppBrandingConfig.MAX_HERO_SLIDES) {
            _uiState.update {
                it.copy(
                    errorMessage = trStatic(
                        "সর্বোচ্চ ${AppBrandingConfig.MAX_HERO_SLIDES}টি হিরো ছবি যোগ করা যায়।",
                        "Maximum ${AppBrandingConfig.MAX_HERO_SLIDES} hero slides allowed."
                    )
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                errorMessage = null,
                heroEditor = HeroSlideEditorState(isVisible = true)
            )
        }
    }

    fun startEditHeroSlide(slide: HeroSlideItem) {
        _uiState.update {
            it.copy(
                errorMessage = null,
                heroEditor = HeroSlideEditorState(
                    isVisible = true,
                    editingSlideId = slide.id,
                    titleBn = slide.titleBn,
                    titleEn = slide.titleEn,
                    subtitleBn = slide.subtitleBn,
                    subtitleEn = slide.subtitleEn,
                    imageSource = slide.imageSource
                )
            )
        }
    }

    fun cancelHeroSlideEdit() {
        _uiState.update {
            it.copy(heroEditor = HeroSlideEditorState(isVisible = false))
        }
    }

    fun onHeroTitleBnChange(value: String) {
        _uiState.update {
            it.copy(
                heroEditor = it.heroEditor.copy(
                    titleBn = value.take(100),
                    errorMessage = null
                )
            )
        }
    }

    fun onHeroTitleEnChange(value: String) {
        _uiState.update {
            it.copy(
                heroEditor = it.heroEditor.copy(
                    titleEn = value.take(100),
                    errorMessage = null
                )
            )
        }
    }

    fun onHeroSubtitleBnChange(value: String) {
        _uiState.update {
            it.copy(
                heroEditor = it.heroEditor.copy(
                    subtitleBn = value.take(180),
                    errorMessage = null
                )
            )
        }
    }

    fun onHeroSubtitleEnChange(value: String) {
        _uiState.update {
            it.copy(
                heroEditor = it.heroEditor.copy(
                    subtitleEn = value.take(180),
                    errorMessage = null
                )
            )
        }
    }

    fun onHeroImageSourceChange(value: String) {
        _uiState.update {
            it.copy(
                heroEditor = it.heroEditor.copy(
                    imageSource = value.trim(),
                    errorMessage = null
                )
            )
        }
    }

    fun clearHeroEditorImage() {
        _uiState.update {
            it.copy(
                heroEditor = it.heroEditor.copy(
                    imageSource = "",
                    errorMessage = null
                )
            )
        }
    }

    fun pickHeroImageFromGallery(uri: Uri) {
        if (_uiState.value.heroEditor.isProcessingImage) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    heroEditor = it.heroEditor.copy(
                        isProcessingImage = true,
                        errorMessage = null
                    )
                )
            }
            val result = repository.compressPickedImageToDataUrl(uri, isHero = true)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { dataUrl ->
                        state.copy(
                            heroEditor = state.heroEditor.copy(
                                isProcessingImage = false,
                                imageSource = dataUrl
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            heroEditor = state.heroEditor.copy(
                                isProcessingImage = false,
                                errorMessage = err.message ?: trStatic(
                                    "হিরো ছবি প্রক্রিয়াজাত করা যায়নি।",
                                    "Could not process hero image."
                                )
                            )
                        )
                    }
                )
            }
        }
    }

    fun saveHeroSlideDraft() {
        val editor = _uiState.value.heroEditor
        if (editor.isProcessingImage) return

        val image = editor.imageSource.trim()
        val titleBn = editor.titleBn.trim()
        val titleEn = editor.titleEn.trim()

        val error = when {
            image.isEmpty() && titleBn.isEmpty() && titleEn.isEmpty() -> trStatic(
                "অনুগ্রহ করে অন্তত একটি হিরো ছবি অথবা শিরোনাম দিন।",
                "Please select a hero image or enter a title."
            )
            !AppBrandingConfig.isValidImageSourceOrBlank(image, AppBrandingConfig.MAX_HERO_SOURCE_CHARS) -> trStatic(
                "ছবির লিংক HTTPS (https://...) হতে হবে অথবা গ্যালারি থেকে কমপ্রেসড ছবি নিন।",
                "Image URL must be HTTPS or selected from gallery within size limits."
            )
            else -> null
        }

        if (error != null) {
            _uiState.update {
                it.copy(heroEditor = it.heroEditor.copy(errorMessage = error))
            }
            return
        }

        val slide = HeroSlideItem(
            id = editor.editingSlideId ?: UUID.randomUUID().toString(),
            titleBn = titleBn,
            titleEn = titleEn,
            subtitleBn = editor.subtitleBn.trim(),
            subtitleEn = editor.subtitleEn.trim(),
            imageSource = image
        )

        _uiState.update { state ->
            val updatedList = if (editor.editingSlideId != null) {
                state.heroSlidesDraft.map { existing ->
                    if (existing.id == editor.editingSlideId) slide else existing
                }
            } else {
                (state.heroSlidesDraft + slide).take(AppBrandingConfig.MAX_HERO_SLIDES)
            }
            state.copy(
                heroSlidesDraft = updatedList,
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = trStatic(
                    "হিরো স্লাইড তালিকা আপডেট হয়েছে। সকল ডিভাইসে প্রকাশ করতে 'সেভ ও প্রকাশ করুন' চাপুন।",
                    "Hero slide list updated. Tap 'Save & Publish' to sync across devices."
                ),
                heroEditor = HeroSlideEditorState(isVisible = false)
            )
        }
    }

    fun moveHeroSlideUp(index: Int) {
        _uiState.update { state ->
            if (index <= 0 || index >= state.heroSlidesDraft.size) return@update state
            val mutable = state.heroSlidesDraft.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(index - 1, item)
            state.copy(
                heroSlidesDraft = mutable,
                hasUnsavedChanges = true,
                statusMessage = null
            )
        }
    }

    fun moveHeroSlideDown(index: Int) {
        _uiState.update { state ->
            if (index < 0 || index >= state.heroSlidesDraft.lastIndex) return@update state
            val mutable = state.heroSlidesDraft.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(index + 1, item)
            state.copy(
                heroSlidesDraft = mutable,
                hasUnsavedChanges = true,
                statusMessage = null
            )
        }
    }

    fun deleteHeroSlide(slideId: String) {
        _uiState.update { state ->
            state.copy(
                heroSlidesDraft = state.heroSlidesDraft.filterNot { it.id == slideId },
                hasUnsavedChanges = true,
                errorMessage = null,
                statusMessage = trStatic(
                    "হিরো ছবিটি তালিকা থেকে মুছে ফেলা হয়েছে। প্রকাশ করতে 'সেভ ও প্রকাশ করুন' চাপুন।",
                    "Hero image removed from list. Tap 'Save & Publish' to apply."
                )
            )
        }
    }

    fun saveAllBranding() {
        val state = _uiState.value
        if (state.isSaving || state.isProcessingLogo) return

        val appBn = state.appNameBnInput.trim()
        val appEn = state.appNameEnInput.trim()
        val schoolBn = state.schoolNameBnInput.trim()
        val schoolEn = state.schoolNameEnInput.trim()
        val logoSrc = state.logoImageSourceInput.trim()

        val validationError = when {
            appBn.isEmpty() && appEn.isEmpty() -> trStatic(
                "অনুগ্রহ করে অ্যাপের নাম লিখুন।",
                "Please enter an App Name."
            )
            schoolBn.isEmpty() && schoolEn.isEmpty() -> trStatic(
                "অনুগ্রহ করে বিদ্যালয়ের নাম লিখুন।",
                "Please enter a School Name."
            )
            !AppBrandingConfig.isValidImageSourceOrBlank(logoSrc, AppBrandingConfig.MAX_LOGO_SOURCE_CHARS) -> trStatic(
                "লোগোর লিংক HTTPS হতে হবে অথবা গ্যালারি থেকে ছবি বাছুন (সর্বোচ্চ ~130 KB)।",
                "Logo URL must be HTTPS or compressed gallery image (max ~130 KB)."
            )
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError, statusMessage = null) }
            return
        }

        val config = AppBrandingConfig(
            appNameBn = appBn.ifBlank { appEn },
            appNameEn = appEn.ifBlank { appBn },
            schoolNameBn = schoolBn.ifBlank { schoolEn },
            schoolNameEn = schoolEn.ifBlank { schoolBn },
            taglineBn = state.taglineBnInput.trim().ifBlank { AppBrandingConfig.DEFAULT_TAGLINE_BN },
            taglineEn = state.taglineEnInput.trim().ifBlank { AppBrandingConfig.DEFAULT_TAGLINE_EN },
            logoImageSource = logoSrc,
            heroImages = state.heroSlidesDraft.take(AppBrandingConfig.MAX_HERO_SLIDES)
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, errorMessage = null, statusMessage = null)
            }
            val result = repository.saveBranding(config)
            _uiState.update { current ->
                result.fold(
                    onSuccess = {
                        current.copy(
                            liveBranding = config,
                            hasUnsavedChanges = false,
                            isSaving = false,
                            statusMessage = trStatic(
                                "অ্যাপের নাম, স্কুলের নাম, লোগো ও হিরো সেকশন সফলভাবে সেভ ও প্রকাশিত হয়েছে! সকল ব্যবহারকারীর ফোনে তাৎক্ষণিক আপডেট হবে।",
                                "App name, school name, logo & hero banners saved and published! All users will see updates live."
                            )
                        )
                    },
                    onFailure = { err ->
                        current.copy(
                            isSaving = false,
                            errorMessage = err.message ?: trStatic(
                                "ব্র্যান্ডিং সেভ করা যায়নি।",
                                "Could not save branding."
                            )
                        )
                    }
                )
            }
        }
    }

    fun resetAllToDefaults() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, errorMessage = null, statusMessage = null)
            }
            val result = repository.resetBrandingToDefaults()
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        val def = AppBrandingConfig.DEFAULT
                        state.copy(
                            liveBranding = def,
                            appNameBnInput = def.appNameBn,
                            appNameEnInput = def.appNameEn,
                            schoolNameBnInput = def.schoolNameBn,
                            schoolNameEnInput = def.schoolNameEn,
                            taglineBnInput = def.taglineBn,
                            taglineEnInput = def.taglineEn,
                            logoImageSourceInput = "",
                            heroSlidesDraft = emptyList(),
                            hasUnsavedChanges = false,
                            isSaving = false,
                            statusMessage = trStatic(
                                "ব্র্যান্ডিং ডিফল্ট উদ্ভাস অবস্থায় ফিরিয়ে আনা হয়েছে।",
                                "Branding has been reset to default UDBHASH settings."
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            isSaving = false,
                            errorMessage = err.message ?: trStatic(
                                "ডিফল্ট অবস্থায় ফেরানো যায়নি।",
                                "Could not reset branding."
                            )
                        )
                    }
                )
            }
        }
    }

    class Factory(
        private val repository: AppBrandingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppBrandingViewModel(repository = repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo: AppBrandingRepository = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseAppBrandingRepository(appContext)
                } else {
                    InMemoryAppBrandingRepository()
                }
                return Factory(repo)
            }
        }
    }
}
