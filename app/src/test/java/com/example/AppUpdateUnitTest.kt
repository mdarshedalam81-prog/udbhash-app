package com.example

import android.content.Context
import android.net.Uri
import com.example.data.AppUpdateRepository
import com.example.model.AppReleaseInfo
import com.example.model.SchoolUserProfile
import com.example.model.UploadedApkArtifact
import com.example.ui.update.AppUpdateViewModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.robolectric.RuntimeEnvironment
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AppUpdateUnitTest {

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
    fun appReleaseInfo_availabilityAndMandatoryRulesWorkCorrectly() {
        val optionalRelease = AppReleaseInfo(
            latestVersionCode = 2,
            latestVersionName = "1.1",
            minSupportedVersionCode = 1,
            apkDownloadUrl = "https://github.com/buddhirbari7-ship-it/UDBHASH/releases/download/v1.1/app-debug.apk",
            mandatoryUpdate = false
        )
        assertTrue(optionalRelease.isUpdateAvailableFor(currentVersionCode = 1))
        assertFalse(optionalRelease.isUpdateAvailableFor(currentVersionCode = 2))
        assertFalse(optionalRelease.isUpdateAvailableFor(currentVersionCode = 3))
        assertFalse(optionalRelease.isMandatoryFor(currentVersionCode = 1))

        val forcedViaMinSupported = optionalRelease.copy(
            latestVersionCode = 5,
            minSupportedVersionCode = 3,
            mandatoryUpdate = false
        )
        assertTrue(forcedViaMinSupported.isMandatoryFor(currentVersionCode = 2))
        assertFalse(forcedViaMinSupported.isMandatoryFor(currentVersionCode = 3))

        val forcedViaFlag = optionalRelease.copy(mandatoryUpdate = true)
        assertTrue(forcedViaFlag.isMandatoryFor(currentVersionCode = 1))
    }

    @Test
    fun appReleaseInfo_urlAndSha256AndSizeValidation() {
        assertTrue(AppReleaseInfo.isValidHttpsApkUrl("https://firebasestorage.googleapis.com/v0/b/app/o/release.apk"))
        assertFalse(AppReleaseInfo.isValidHttpsApkUrl("http://example.com/app.apk"))
        assertFalse(AppReleaseInfo.isValidHttpsApkUrl("https://example.com/has space.apk"))
        assertFalse(AppReleaseInfo.isValidHttpsApkUrl("https://"))

        val validSha = "fd8a9b56edc61f7a208c012c4c9ed5168ec66ebb7114ef22939096c319066c15"
        assertTrue(AppReleaseInfo.isValidSha256OrBlank(""))
        assertTrue(AppReleaseInfo.isValidSha256OrBlank(validSha))
        assertTrue(AppReleaseInfo.isValidSha256OrBlank(validSha.uppercase()))
        assertFalse(AppReleaseInfo.isValidSha256OrBlank("abc123"))
        assertFalse(AppReleaseInfo.isValidSha256OrBlank("z".repeat(64)))

        assertEquals("", AppReleaseInfo.formatFileSize(0L))
        assertEquals("512 KB", AppReleaseInfo.formatFileSize(512L * 1024L))
        assertEquals("36.4 MB", AppReleaseInfo.formatFileSize(38_200_182L))
    }

    @Test
    fun appReleaseInfo_serializationMapsIncludeAllFieldsAndPreserveCreatedAt() {
        val existingTimestamp = Timestamp(1_760_000_000L, 0)
        val info = AppReleaseInfo(
            latestVersionCode = 4,
            latestVersionName = "2.0",
            minSupportedVersionCode = 2,
            apkDownloadUrl = "https://example.com/udbhash-v2.0.apk",
            sha256Checksum = "A".repeat(64),
            releaseNotesBn = "নতুন ফিচার যুক্ত হয়েছে",
            releaseNotesEn = "Added new features",
            mandatoryUpdate = true,
            fileSizeBytes = 40_000_000L,
            publishedByName = "Super Admin"
        )

        val createMap = info.toCreateMap(actorUid = "admin_uid_1")
        assertEquals(4, createMap["latestVersionCode"])
        assertEquals("2.0", createMap["latestVersionName"])
        assertEquals(2, createMap["minSupportedVersionCode"])
        assertEquals("a".repeat(64), createMap["sha256Checksum"])
        assertEquals(true, createMap["mandatoryUpdate"])
        assertEquals(40_000_000L, createMap["fileSizeBytes"])
        assertEquals("admin_uid_1", createMap["publishedByUid"])
        assertNotNull(createMap["createdAt"])
        assertNotNull(createMap["updatedAt"])

        val updateMap = info.toUpdateMap(actorUid = "admin_uid_1", existingCreatedAt = existingTimestamp)
        assertEquals(existingTimestamp, updateMap["createdAt"])
        assertEquals("admin_uid_1", updateMap["publishedByUid"])
        assertNotNull(updateMap["updatedAt"])
    }

    @Test
    fun appUpdateViewModel_optionalDialogDismissAndReopenAndValidation() = runTest {
        val fakeRepo = FakeAppUpdateRepository(
            initialRelease = AppReleaseInfo(
                latestVersionCode = 3,
                latestVersionName = "1.2",
                minSupportedVersionCode = 1,
                apkDownloadUrl = "https://example.com/udbhash-1.2.apk",
                mandatoryUpdate = false
            )
        )
        val viewModel = AppUpdateViewModel(
            repository = fakeRepo,
            currentVersionCode = 1,
            currentVersionName = "1.0"
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isUpdateAvailable)
        assertTrue(viewModel.uiState.value.shouldShowUpdateDialog)

        viewModel.dismissOptionalUpdateDialog()
        assertFalse(viewModel.uiState.value.shouldShowUpdateDialog)

        viewModel.reopenUpdateDialog()
        assertTrue(viewModel.uiState.value.shouldShowUpdateDialog)

        // Manual check refreshes cleanly
        viewModel.checkForUpdatesManually()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isChecking)
        assertNotNull(viewModel.uiState.value.checkFeedbackMessage)

        // Invalid HTTP URL rejected before publishing
        val admin = SchoolUserProfile(userId = "admin1", fullName = "Super Admin", role = "ADMIN", accountStatus = "APPROVED")
        viewModel.onAdminVersionCodeChange("4")
        viewModel.onAdminVersionNameChange("1.3")
        viewModel.onAdminUrlChange("http://insecure.example.com/app.apk")
        viewModel.publishAdminRelease(admin)
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.adminForm.errorMessage)
        assertNull(fakeRepo.lastPublished)

        // Valid HTTPS + SHA256 publishes cleanly
        viewModel.onAdminUrlChange("https://github.com/buddhirbari7-ship-it/UDBHASH/releases/download/v1.3/app-debug.apk")
        viewModel.onAdminSha256Change("b".repeat(64))
        viewModel.onAdminNotesBnChange("নিরাপত্তা ও গতি উন্নয়ন")
        viewModel.onAdminMandatoryChange(true)
        viewModel.publishAdminRelease(admin)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.adminForm.errorMessage)
        assertNotNull(viewModel.uiState.value.adminForm.statusMessage)
        assertEquals(4, fakeRepo.lastPublished?.latestVersionCode)
        assertEquals(true, fakeRepo.lastPublished?.mandatoryUpdate)

        // Offline APK inspection fills SHA-256 & fileSizeBytes cleanly without Firebase Storage
        viewModel.inspectLocalApkForChecksum(Uri.parse("content://mock/udbhash.apk"))
        advanceUntilIdle()
        assertEquals("d".repeat(64), viewModel.uiState.value.adminForm.sha256Input)
        assertEquals(39_000_000L, viewModel.uiState.value.adminForm.fileSizeBytes)
        assertNull(viewModel.uiState.value.adminForm.errorMessage)
    }

    @Test
    fun appUpdateViewModel_mandatoryUpdateCannotBeDismissed() = runTest {
        val fakeRepo = FakeAppUpdateRepository(
            initialRelease = AppReleaseInfo(
                latestVersionCode = 5,
                latestVersionName = "2.0",
                minSupportedVersionCode = 4,
                apkDownloadUrl = "https://example.com/udbhash-2.0.apk",
                mandatoryUpdate = true
            )
        )
        val viewModel = AppUpdateViewModel(
            repository = fakeRepo,
            currentVersionCode = 1,
            currentVersionName = "1.0"
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isMandatoryUpdate)
        viewModel.dismissOptionalUpdateDialog()
        assertTrue(viewModel.uiState.value.shouldShowUpdateDialog)
    }

    private class FakeAppUpdateRepository(
        initialRelease: AppReleaseInfo?
    ) : AppUpdateRepository {
        private val releaseFlow = MutableStateFlow(initialRelease)
        var lastPublished: AppReleaseInfo? = null

        override fun observeLatestRelease(): Flow<AppReleaseInfo?> = releaseFlow

        override suspend fun fetchLatestReleaseOnce(): Result<AppReleaseInfo?> =
            Result.success(releaseFlow.value)

        override suspend fun publishRelease(release: AppReleaseInfo): Result<Unit> {
            lastPublished = release
            releaseFlow.value = release
            return Result.success(Unit)
        }

        override suspend fun inspectLocalApkFile(uri: Uri): Result<UploadedApkArtifact> =
            Result.success(
                UploadedApkArtifact(
                    downloadUrl = "",
                    sha256Checksum = "d".repeat(64),
                    fileSizeBytes = 39_000_000L
                )
            )

        override suspend fun uploadApkToStorage(
            uri: Uri,
            schoolCode: String,
            versionName: String,
            versionCode: Int,
            onProgress: (Int) -> Unit
        ): Result<UploadedApkArtifact> {
            onProgress(100)
            return Result.success(
                UploadedApkArtifact(
                    downloadUrl = "https://firebasestorage.googleapis.com/v0/b/udbhash/o/app.apk",
                    sha256Checksum = "c".repeat(64),
                    fileSizeBytes = 10_000_000L
                )
            )
        }

        override suspend fun downloadApk(
            release: AppReleaseInfo,
            onProgress: (Int, Long, Long) -> Unit
        ): Result<File> {
            val ctx: Context = RuntimeEnvironment.getApplication()
            val out = File(ctx.cacheDir, "fake_test.apk").apply { writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04)) }
            onProgress(100, 4L, 4L)
            return Result.success(out)
        }
    }
}
