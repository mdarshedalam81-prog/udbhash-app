package com.example.ui.update

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppApkInstaller
import com.example.data.AppUpdateRepository
import com.example.data.FirebaseAppUpdateRepository
import com.example.data.NoOpAppUpdateRepository
import com.example.model.AppReleaseInfo
import com.example.model.SchoolUserProfile
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadState

    data class ReadyToInstall(val apkFile: File) : ApkDownloadState
    data class Error(val message: String) : ApkDownloadState
}

data class AdminReleaseFormState(
    val versionCodeInput: String = (BuildConfig.VERSION_CODE + 1).toString(),
    val versionNameInput: String = BuildConfig.VERSION_NAME,
    val minSupportedCodeInput: String = "1",
    val apkDownloadUrlInput: String = "",
    val sha256Input: String = "",
    val fileSizeBytes: Long = 0L,
    val releaseNotesBnInput: String = "",
    val releaseNotesEnInput: String = "",
    val mandatoryUpdate: Boolean = false,
    val isUploadingApk: Boolean = false,
    val uploadProgressPercent: Int = 0,
    val isPublishing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

data class AppUpdateUiState(
    val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    val currentVersionName: String = BuildConfig.VERSION_NAME,
    val latestRelease: AppReleaseInfo? = null,
    val isChecking: Boolean = false,
    val checkFeedbackMessage: String? = null,
    val dismissedVersionCode: Int? = null,
    val showNeedsInstallPermissionPrompt: Boolean = false,
    val downloadState: ApkDownloadState = ApkDownloadState.Idle,
    val adminForm: AdminReleaseFormState = AdminReleaseFormState()
) {
    val isUpdateAvailable: Boolean
        get() = latestRelease?.isUpdateAvailableFor(currentVersionCode) == true

    val isMandatoryUpdate: Boolean
        get() = latestRelease?.isMandatoryFor(currentVersionCode) == true

    val shouldShowUpdateDialog: Boolean
        get() {
            val release = latestRelease ?: return false
            if (!release.isUpdateAvailableFor(currentVersionCode)) return false
            return isMandatoryUpdate || dismissedVersionCode != release.latestVersionCode
        }
}

class AppUpdateViewModel(
    private val repository: AppUpdateRepository,
    currentVersionCode: Int = BuildConfig.VERSION_CODE,
    currentVersionName: String = BuildConfig.VERSION_NAME
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AppUpdateUiState(
            currentVersionCode = currentVersionCode,
            currentVersionName = currentVersionName
        )
    )
    val uiState: StateFlow<AppUpdateUiState> = _uiState.asStateFlow()

    private var downloadJob: Job? = null
    private var prefilledFromRemote = false

    init {
        viewModelScope.launch {
            repository.observeLatestRelease().collect { release ->
                _uiState.update { state ->
                    val updatedAdminForm = if (!prefilledFromRemote && release != null) {
                        prefilledFromRemote = true
                        state.adminForm.copy(
                            versionCodeInput = (maxOf(release.latestVersionCode, state.currentVersionCode) + 1).toString(),
                            versionNameInput = release.latestVersionName,
                            minSupportedCodeInput = release.minSupportedVersionCode.toString(),
                            apkDownloadUrlInput = release.apkDownloadUrl,
                            sha256Input = release.sha256Checksum,
                            fileSizeBytes = release.fileSizeBytes,
                            releaseNotesBnInput = release.releaseNotesBn,
                            releaseNotesEnInput = release.releaseNotesEn,
                            mandatoryUpdate = release.mandatoryUpdate
                        )
                    } else {
                        state.adminForm
                    }
                    state.copy(
                        latestRelease = release,
                        adminForm = updatedAdminForm
                    )
                }
            }
        }
    }

    fun checkForUpdatesManually() {
        if (_uiState.value.isChecking) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isChecking = true,
                    checkFeedbackMessage = null,
                    dismissedVersionCode = null
                )
            }
            val result = repository.fetchLatestReleaseOnce()
            _uiState.update { state ->
                result.fold(
                    onSuccess = { release ->
                        val msg = when {
                            release == null -> trStatic(
                                "এখনো কোনো আপডেট প্রকাশিত হয়নি (বর্তমান: v${state.currentVersionName})।",
                                "No published update found yet (Current: v${state.currentVersionName})."
                            )
                            release.isUpdateAvailableFor(state.currentVersionCode) -> trStatic(
                                "নতুন ভার্সন v${release.latestVersionName} (Build ${release.latestVersionCode}) পাওয়া গেছে!",
                                "New version v${release.latestVersionName} (Build ${release.latestVersionCode}) is available!"
                            )
                            else -> trStatic(
                                "আপনি সর্বশেষ ভার্সন (v${state.currentVersionName}) ব্যবহার করছেন।",
                                "You are on the latest version (v${state.currentVersionName})."
                            )
                        }
                        state.copy(
                            latestRelease = release ?: state.latestRelease,
                            isChecking = false,
                            checkFeedbackMessage = msg
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            isChecking = false,
                            checkFeedbackMessage = err.message ?: trStatic(
                                "আপডেট যাচাই করা যায়নি।",
                                "Could not check for updates."
                            )
                        )
                    }
                )
            }
        }
    }

    fun dismissOptionalUpdateDialog() {
        val state = _uiState.value
        if (state.isMandatoryUpdate) return
        val versionCode = state.latestRelease?.latestVersionCode ?: return
        _uiState.update { it.copy(dismissedVersionCode = versionCode) }
    }

    fun reopenUpdateDialog() {
        _uiState.update { it.copy(dismissedVersionCode = null) }
    }

    fun startDownloadAndInstall(context: Context) {
        val release = _uiState.value.latestRelease ?: return
        if (_uiState.value.downloadState is ApkDownloadState.Downloading) return

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    showNeedsInstallPermissionPrompt = false,
                    downloadState = ApkDownloadState.Downloading(0, 0L, release.fileSizeBytes)
                )
            }
            val result = repository.downloadApk(release) { pct, downloaded, total ->
                _uiState.update {
                    it.copy(
                        downloadState = ApkDownloadState.Downloading(pct, downloaded, total)
                    )
                }
            }
            result.fold(
                onSuccess = { apkFile ->
                    _uiState.update {
                        it.copy(downloadState = ApkDownloadState.ReadyToInstall(apkFile))
                    }
                    installReadyApk(context)
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            downloadState = ApkDownloadState.Error(
                                err.message ?: trStatic("ডাউনলোড ব্যর্থ হয়েছে।", "Download failed.")
                            )
                        )
                    }
                }
            )
        }
    }

    fun installReadyApk(context: Context) {
        val ready = _uiState.value.downloadState as? ApkDownloadState.ReadyToInstall ?: return
        if (!AppApkInstaller.canRequestPackageInstalls(context)) {
            _uiState.update { it.copy(showNeedsInstallPermissionPrompt = true) }
            return
        }
        _uiState.update { it.copy(showNeedsInstallPermissionPrompt = false) }
        val launchResult = AppApkInstaller.launchApkInstaller(context, ready.apkFile)
        launchResult.onFailure { err ->
            _uiState.update {
                it.copy(
                    downloadState = ApkDownloadState.Error(
                        err.message ?: trStatic("ইনস্টলার খোলা যায়নি।", "Could not open installer.")
                    )
                )
            }
        }
    }

    fun onInstallPermissionSettingsReturned(context: Context) {
        if (AppApkInstaller.canRequestPackageInstalls(context)) {
            _uiState.update { it.copy(showNeedsInstallPermissionPrompt = false) }
            installReadyApk(context)
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.update {
            it.copy(
                showNeedsInstallPermissionPrompt = false,
                downloadState = ApkDownloadState.Idle
            )
        }
    }

    // --- Admin Release Publishing Form ---
    fun onAdminVersionCodeChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(7)
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    versionCodeInput = digitsOnly,
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminVersionNameChange(value: String) {
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    versionNameInput = value.take(40),
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminMinVersionCodeChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(7)
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    minSupportedCodeInput = digitsOnly,
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminUrlChange(value: String) {
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    apkDownloadUrlInput = value,
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminSha256Change(value: String) {
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    sha256Input = value.trim(),
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminNotesBnChange(value: String) {
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    releaseNotesBnInput = value.take(1500),
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminNotesEnChange(value: String) {
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    releaseNotesEnInput = value.take(1500),
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun onAdminMandatoryChange(mandatory: Boolean) {
        _uiState.update {
            it.copy(
                adminForm = it.adminForm.copy(
                    mandatoryUpdate = mandatory,
                    errorMessage = null,
                    statusMessage = null
                )
            )
        }
    }

    fun inspectLocalApkForChecksum(uri: Uri) {
        val form = _uiState.value.adminForm
        if (form.isUploadingApk || form.isPublishing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    adminForm = it.adminForm.copy(
                        isUploadingApk = true,
                        uploadProgressPercent = 50,
                        errorMessage = null,
                        statusMessage = null
                    )
                )
            }
            val result = repository.inspectLocalApkFile(uri)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { artifact ->
                        state.copy(
                            adminForm = state.adminForm.copy(
                                isUploadingApk = false,
                                uploadProgressPercent = 100,
                                sha256Input = artifact.sha256Checksum,
                                fileSizeBytes = artifact.fileSizeBytes,
                                statusMessage = trStatic(
                                    "APK যাচাই সম্পন্ন (${AppReleaseInfo.formatFileSize(artifact.fileSizeBytes)}) ও SHA-256 যুক্ত হয়েছে! এখন GitHub Releases ডাউনলোড লিংক দিয়ে 'নতুন আপডেট প্রকাশ করুন' চাপুন।",
                                    "APK verified (${AppReleaseInfo.formatFileSize(artifact.fileSizeBytes)}) & SHA-256 filled! Paste the GitHub Releases HTTPS URL and tap 'Publish Update'."
                                )
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            adminForm = state.adminForm.copy(
                                isUploadingApk = false,
                                errorMessage = err.message ?: trStatic("APK ফাইল যাচাই ব্যর্থ হয়েছে।", "APK inspection failed.")
                            )
                        )
                    }
                )
            }
        }
    }

    fun uploadSelectedApkFile(uri: Uri, schoolCode: String) {
        val form = _uiState.value.adminForm
        if (form.isUploadingApk || form.isPublishing) return
        val targetVersionCode = form.versionCodeInput.toIntOrNull() ?: (BuildConfig.VERSION_CODE + 1)
        val targetVersionName = form.versionNameInput.trim().ifBlank { BuildConfig.VERSION_NAME }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    adminForm = it.adminForm.copy(
                        isUploadingApk = true,
                        uploadProgressPercent = 0,
                        errorMessage = null,
                        statusMessage = null
                    )
                )
            }
            val result = repository.uploadApkToStorage(
                uri = uri,
                schoolCode = schoolCode,
                versionName = targetVersionName,
                versionCode = targetVersionCode
            ) { pct ->
                _uiState.update {
                    it.copy(adminForm = it.adminForm.copy(uploadProgressPercent = pct))
                }
            }
            _uiState.update { state ->
                result.fold(
                    onSuccess = { artifact ->
                        state.copy(
                            adminForm = state.adminForm.copy(
                                isUploadingApk = false,
                                uploadProgressPercent = 100,
                                apkDownloadUrlInput = artifact.downloadUrl,
                                sha256Input = artifact.sha256Checksum,
                                fileSizeBytes = artifact.fileSizeBytes,
                                statusMessage = trStatic(
                                    "APK আপলোড সম্পন্ন (${AppReleaseInfo.formatFileSize(artifact.fileSizeBytes)}) ও SHA-256 যুক্ত হয়েছে! এখন 'আপডেট প্রকাশ করুন' চাপুন।",
                                    "APK uploaded (${AppReleaseInfo.formatFileSize(artifact.fileSizeBytes)}) & SHA-256 filled! Tap 'Publish Update' to notify users."
                                )
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            adminForm = state.adminForm.copy(
                                isUploadingApk = false,
                                errorMessage = err.message ?: trStatic("APK আপলোড ব্যর্থ হয়েছে।", "APK upload failed.")
                            )
                        )
                    }
                )
            }
        }
    }

    fun publishAdminRelease(actorProfile: SchoolUserProfile) {
        val form = _uiState.value.adminForm
        if (form.isPublishing || form.isUploadingApk) return

        val versionCode = form.versionCodeInput.toIntOrNull()
        val versionName = form.versionNameInput.trim()
        val minSupported = form.minSupportedCodeInput.toIntOrNull() ?: 1
        val url = form.apkDownloadUrlInput.trim()
        val sha256 = form.sha256Input.trim()

        val validationError = when {
            versionCode == null || versionCode < 1 -> trStatic(
                "সঠিক Version Code দিন (যেমন: 2)।",
                "Enter a valid Version Code (e.g. 2)."
            )
            versionName.isEmpty() -> trStatic(
                "Version Name লিখুন (যেমন: 1.1)।",
                "Enter a Version Name (e.g. 1.1)."
            )
            minSupported < 1 || minSupported > versionCode -> trStatic(
                "সর্বনিম্ন সাপোর্টেড কোড ১ থেকে $versionCode-এর মধ্যে হতে হবে।",
                "Min supported version code must be between 1 and $versionCode."
            )
            !AppReleaseInfo.isValidHttpsApkUrl(url) -> trStatic(
                "সঠিক HTTPS APK ডাউনলোড লিংক দিন (https://...)।",
                "Enter a valid HTTPS APK download URL (https://...)."
            )
            !AppReleaseInfo.isValidSha256OrBlank(sha256) -> trStatic(
                "SHA-256 চেকসাম ৬৪ অক্ষরের হেক্স হতে হবে অথবা খালি রাখুন।",
                "SHA-256 checksum must be 64 hex characters or blank."
            )
            else -> null
        }

        if (validationError != null) {
            _uiState.update {
                it.copy(adminForm = it.adminForm.copy(errorMessage = validationError, statusMessage = null))
            }
            return
        }

        val release = AppReleaseInfo(
            latestVersionCode = versionCode!!,
            latestVersionName = versionName,
            minSupportedVersionCode = minSupported,
            apkDownloadUrl = url,
            sha256Checksum = sha256,
            releaseNotesBn = form.releaseNotesBnInput.trim(),
            releaseNotesEn = form.releaseNotesEnInput.trim(),
            mandatoryUpdate = form.mandatoryUpdate,
            fileSizeBytes = form.fileSizeBytes,
            publishedByUid = actorProfile.userId,
            publishedByName = actorProfile.fullName
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    adminForm = it.adminForm.copy(
                        isPublishing = true,
                        errorMessage = null,
                        statusMessage = null
                    )
                )
            }
            val result = repository.publishRelease(release)
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            adminForm = state.adminForm.copy(
                                isPublishing = false,
                                statusMessage = trStatic(
                                    "নতুন ভার্সন v$versionName (Build $versionCode) সফলভাবে প্রকাশিত হয়েছে! অন্য ফোনে অ্যাপ খুললেই আপডেট নোটিশ দেখাবে।",
                                    "Version v$versionName (Build $versionCode) published! Other devices will see the update prompt immediately."
                                )
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            adminForm = state.adminForm.copy(
                                isPublishing = false,
                                errorMessage = err.message ?: trStatic("প্রকাশ করা যায়নি।", "Failed to publish update.")
                            )
                        )
                    }
                )
            }
        }
    }

    class Factory(
        private val repository: AppUpdateRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppUpdateViewModel(repository = repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo: AppUpdateRepository = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseAppUpdateRepository(appContext)
                } else {
                    NoOpAppUpdateRepository()
                }
                return Factory(repo)
            }
        }
    }
}
