package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.R
import com.example.model.AppReleaseInfo
import com.example.model.UploadedApkArtifact
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

interface AppUpdateRepository {
    fun observeLatestRelease(): Flow<AppReleaseInfo?>
    suspend fun fetchLatestReleaseOnce(): Result<AppReleaseInfo?>
    suspend fun publishRelease(release: AppReleaseInfo): Result<Unit>
    suspend fun inspectLocalApkFile(uri: Uri): Result<UploadedApkArtifact>

    suspend fun uploadApkToStorage(
        uri: Uri,
        schoolCode: String,
        versionName: String,
        versionCode: Int,
        onProgress: (Int) -> Unit
    ): Result<UploadedApkArtifact>

    suspend fun downloadApk(
        release: AppReleaseInfo,
        onProgress: (progressPercent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File>
}

class NoOpAppUpdateRepository : AppUpdateRepository {
    override fun observeLatestRelease(): Flow<AppReleaseInfo?> = flowOf(null)
    override suspend fun fetchLatestReleaseOnce(): Result<AppReleaseInfo?> = Result.success(null)
    override suspend fun publishRelease(release: AppReleaseInfo): Result<Unit> =
        Result.failure(
            IllegalStateException(
                trStatic("Firebase কনফিগার করা নেই।", "Firebase is not configured.")
            )
        )

    override suspend fun inspectLocalApkFile(uri: Uri): Result<UploadedApkArtifact> =
        Result.failure(
            IllegalStateException(trStatic("APK ফাইল যাচাই উপলব্ধ নয়।", "Local APK inspection is unavailable."))
        )

    override suspend fun uploadApkToStorage(
        uri: Uri,
        schoolCode: String,
        versionName: String,
        versionCode: Int,
        onProgress: (Int) -> Unit
    ): Result<UploadedApkArtifact> = Result.failure(
        IllegalStateException(trStatic("Firebase Storage উপলব্ধ নয়।", "Firebase Storage is unavailable."))
    )

    override suspend fun downloadApk(
        release: AppReleaseInfo,
        onProgress: (progressPercent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = Result.failure(
        IllegalStateException(trStatic("ডাউনলোডার উপলব্ধ নয়।", "Downloader is unavailable."))
    )
}

class FirebaseAppUpdateRepository(
    context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    ),
    private val auth: FirebaseAuth = Firebase.auth,
    private val storageProvider: () -> FirebaseStorage = { Firebase.storage }
) : AppUpdateRepository {

    private val appContext = context.applicationContext
    private val releasesCol = db.collection(AppReleaseInfo.COLLECTION_APP_RELEASES)
    private val latestDoc = releasesCol.document(AppReleaseInfo.DEFAULT_RELEASE_DOC_ID)

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    override fun observeLatestRelease(): Flow<AppReleaseInfo?> =
        latestDoc.snapshots(MetadataChanges.EXCLUDE)
            .map { snapshot -> AppReleaseInfo.fromSnapshot(snapshot) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                // Gracefully swallow permission/unauthenticated transitions without crashing UI
                emit(null)
            }

    override suspend fun fetchLatestReleaseOnce(): Result<AppReleaseInfo?> =
        withContext(Dispatchers.IO) {
            try {
                if (auth.currentUser == null) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("আপডেট যাচাই করতে অনুগ্রহ করে লগইন করুন।", "Please sign in to check for updates.")
                        )
                    )
                }
                val snapshot = latestDoc.get().await()
                Result.success(AppReleaseInfo.fromSnapshot(snapshot))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(
                    e,
                    OperationType.GET,
                    "${AppReleaseInfo.COLLECTION_APP_RELEASES}/${AppReleaseInfo.DEFAULT_RELEASE_DOC_ID}"
                )
                Result.failure(
                    IllegalStateException(
                        trStatic(
                            "আপডেট তথ্য আনা যায়নি। ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।",
                            "Could not fetch update info. Check your internet connection and try again."
                        ),
                        e
                    )
                )
            }
        }

    override suspend fun publishRelease(release: AppReleaseInfo): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val uid = auth.currentUser?.uid?.trim().orEmpty()
                if (uid.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("আপডেট প্রকাশ করতে অ্যাডমিন লগইন প্রয়োজন।", "Admin sign-in is required to publish updates.")
                        )
                    )
                }
                if (!AppReleaseInfo.isValidHttpsApkUrl(release.apkDownloadUrl)) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("সঠিক HTTPS APK ডাউনলোড লিংক দিন।", "Provide a valid HTTPS APK download URL.")
                        )
                    )
                }
                if (!AppReleaseInfo.isValidSha256OrBlank(release.sha256Checksum)) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("SHA-256 চেকসাম ৬৪ অক্ষরের হেক্স হতে হবে অথবা খালি রাখুন।", "SHA-256 checksum must be 64 hex characters or left blank.")
                        )
                    )
                }
                val existing = latestDoc.get().await()
                val payload = if (existing.exists()) {
                    release.toUpdateMap(uid, existing.getTimestamp("createdAt"))
                } else {
                    release.toCreateMap(uid)
                }
                latestDoc.set(payload).await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(
                    e,
                    OperationType.WRITE,
                    "${AppReleaseInfo.COLLECTION_APP_RELEASES}/${AppReleaseInfo.DEFAULT_RELEASE_DOC_ID}"
                )
                Result.failure(
                    IllegalStateException(
                        trStatic(
                            "আপডেট প্রকাশ করা যায়নি। আপনার অ্যাডমিন অনুমতি ও নেটওয়ার্ক যাচাই করুন।",
                            "Failed to publish release. Verify your admin permissions and network connection."
                        ),
                        e
                    )
                )
            }
        }

    override suspend fun inspectLocalApkFile(uri: Uri): Result<UploadedApkArtifact> =
        withContext(Dispatchers.IO) {
            try {
                val digest = MessageDigest.getInstance("SHA-256")
                var totalBytes = 0L
                val header = ByteArray(4)
                var headerBytesRead = 0

                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        if (headerBytesRead < 4) {
                            val toCopy = minOf(read, 4 - headerBytesRead)
                            System.arraycopy(buffer, 0, header, headerBytesRead, toCopy)
                            headerBytesRead += toCopy
                        }
                        totalBytes += read
                        digest.update(buffer, 0, read)
                    }
                } ?: return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("নির্বাচিত APK ফাইলটি পড়া যায়নি।", "Could not read the selected APK file.")
                    )
                )

                if (totalBytes <= 0L || !isValidZipApkHeader(header, headerBytesRead)) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("অনুগ্রহ করে একটি সঠিক Android .apk ফাইল নির্বাচন করুন।", "Please select a valid Android .apk file.")
                        )
                    )
                }

                val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
                Result.success(
                    UploadedApkArtifact(
                        downloadUrl = "",
                        sha256Checksum = sha256,
                        fileSizeBytes = totalBytes
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(
                        trStatic("APK ফাইল যাচাই করা যায়নি।", "Could not inspect APK file."),
                        e
                    )
                )
            }
        }

    override suspend fun uploadApkToStorage(
        uri: Uri,
        schoolCode: String,
        versionName: String,
        versionCode: Int,
        onProgress: (Int) -> Unit
    ): Result<UploadedApkArtifact> = withContext(Dispatchers.IO) {
        var tempFile: File? = null
        try {
            val uid = auth.currentUser?.uid?.trim().orEmpty()
            if (uid.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("APK আপলোড করতে লগইন প্রয়োজন।", "Authentication required to upload APK.")
                    )
                )
            }

            val updatesDir = File(appContext.cacheDir, "app_updates").apply { mkdirs() }
            val safeVersion = versionName.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "1.0" }
            val safeSchool = schoolCode.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "UDBHASH" }
            val stagingFile = File(updatesDir, "upload-staging-$versionCode.apk")
            tempFile = stagingFile

            val digest = MessageDigest.getInstance("SHA-256")
            var totalBytes = 0L
            val header = ByteArray(4)
            var headerBytesRead = 0

            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(stagingFile).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        if (headerBytesRead < 4) {
                            val toCopy = minOf(read, 4 - headerBytesRead)
                            System.arraycopy(buffer, 0, header, headerBytesRead, toCopy)
                            headerBytesRead += toCopy
                        }
                        totalBytes += read
                        if (totalBytes > MAX_APK_UPLOAD_BYTES) {
                            return@withContext Result.failure(
                                IllegalArgumentException(
                                    trStatic("APK ফাইল ১৫০ MB-এর বেশি হতে পারবে না।", "APK file cannot exceed 150 MB.")
                                )
                            )
                        }
                        digest.update(buffer, 0, read)
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return@withContext Result.failure(
                IllegalStateException(
                    trStatic("নির্বাচিত APK ফাইলটি পড়া যায়নি।", "Could not read the selected APK file.")
                )
            )

            if (totalBytes <= 0L || !isValidZipApkHeader(header, headerBytesRead)) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("অনুগ্রহ করে একটি সঠিক Android .apk ফাইল নির্বাচন করুন।", "Please select a valid Android .apk file.")
                    )
                )
            }

            val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
            val storageRef = storageProvider().reference
                .child("app_releases")
                .child(safeSchool)
                .child("udbhash-v${safeVersion}-c${versionCode}.apk")

            val metadata = storageMetadata {
                contentType = APK_MIME_TYPE
                setCustomMetadata("uploadedByUid", uid)
                setCustomMetadata("versionCode", versionCode.toString())
                setCustomMetadata("sha256", sha256)
            }

            val uploadTask = storageRef.putFile(Uri.fromFile(stagingFile), metadata)
            uploadTask.addOnProgressListener { snapshot ->
                val expected = snapshot.totalByteCount.takeIf { it > 0L } ?: totalBytes
                if (expected > 0L) {
                    val pct = ((snapshot.bytesTransferred * 100L) / expected).toInt().coerceIn(0, 100)
                    onProgress(pct)
                }
            }
            uploadTask.await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            onProgress(100)

            Result.success(
                UploadedApkArtifact(
                    downloadUrl = downloadUrl,
                    sha256Checksum = sha256,
                    fileSizeBytes = totalBytes
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "Firebase Storage সক্রিয় নেই (Blaze প্ল্যান প্রয়োজন)। এর বদলে ফ্রি GitHub Releases-এ APK আপলোড করে লিংক বসান এবং 'SHA-256 ও সাইজ নিন' বাটন ব্যবহার করুন।",
                        "Firebase Storage is unavailable (requires Blaze billing). Upload APK to free GitHub Releases instead, paste its HTTPS URL, and use 'Read APK SHA-256 & Size'."
                    ),
                    e
                )
            )
        } finally {
            runCatching { tempFile?.delete() }
        }
    }

    override suspend fun downloadApk(
        release: AppReleaseInfo,
        onProgress: (progressPercent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val url = release.apkDownloadUrl.trim()
        if (!AppReleaseInfo.isValidHttpsApkUrl(url)) {
            return@withContext Result.failure(
                IllegalArgumentException(
                    trStatic("আপডেট লিংকটি নিরাপদ HTTPS নয়।", "Update download URL must use HTTPS.")
                )
            )
        }

        val updatesDir = File(appContext.cacheDir, "app_updates").apply { mkdirs() }
        val safeVersion = release.latestVersionName
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .ifBlank { release.latestVersionCode.toString() }
        val finalFile = File(updatesDir, "udbhash-v${safeVersion}-c${release.latestVersionCode}.apk")
        val partFile = File(updatesDir, "udbhash-v${safeVersion}-c${release.latestVersionCode}.apk.part")

        try {
            if (finalFile.exists() && finalFile.length() > 0L) {
                val existingSha = computeFileSha256(finalFile)
                val expectedSha = release.sha256Checksum.trim().lowercase(Locale.ROOT)
                if (expectedSha.isEmpty() || existingSha == expectedSha) {
                    onProgress(100, finalFile.length(), finalFile.length())
                    return@withContext Result.success(finalFile)
                } else {
                    finalFile.delete()
                }
            }

            val request = Request.Builder().url(url).get().build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic(
                                "APK ডাউনলোড ব্যর্থ হয়েছে (HTTP ${response.code})।",
                                "Failed to download APK (HTTP ${response.code})."
                            )
                        )
                    )
                }
                val body = response.body ?: return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("সার্ভার থেকে খালি ফাইল পাওয়া গেছে।", "Server returned an empty response.")
                    )
                )

                val totalBytes = body.contentLength().takeIf { it > 0L } ?: release.fileSizeBytes
                val digest = MessageDigest.getInstance("SHA-256")
                var downloaded = 0L
                val header = ByteArray(4)
                var headerRead = 0
                var lastPct = -1

                partFile.delete()
                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            if (headerRead < 4) {
                                val toCopy = minOf(read, 4 - headerRead)
                                System.arraycopy(buffer, 0, header, headerRead, toCopy)
                                headerRead += toCopy
                            }
                            digest.update(buffer, 0, read)
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (totalBytes > 0L) {
                                ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99)
                            } else {
                                -1
                            }
                            if (pct != lastPct || pct < 0) {
                                lastPct = pct
                                onProgress(pct.coerceAtLeast(0), downloaded, totalBytes)
                            }
                        }
                    }
                }

                if (downloaded <= 0L || !isValidZipApkHeader(header, headerRead)) {
                    partFile.delete()
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic(
                                "ডাউনলোড করা ফাইলটি সঠিক APK নয় (HTML পেজ হতে পারে)। সরাসরি ডাইরেক্ট APK লিংক ব্যবহার করুন।",
                                "Downloaded file is not a valid APK archive. Ensure the URL points directly to an .apk file."
                            )
                        )
                    )
                }

                val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                val expectedSha = release.sha256Checksum.trim().lowercase(Locale.ROOT)
                if (expectedSha.isNotEmpty() && actualSha != expectedSha) {
                    partFile.delete()
                    return@withContext Result.failure(
                        SecurityException(
                            trStatic(
                                "নিরাপত্তা যাচাই (SHA-256) ব্যর্থ হয়েছে! ফাইলটি ক্ষতিগ্রস্ত বা পরিবর্তিত হতে পারে।",
                                "Security verification (SHA-256 mismatch) failed! The APK may be corrupted."
                            )
                        )
                    )
                }

                // Remove stale cached APKs before finalizing
                updatesDir.listFiles()?.forEach { existingFile ->
                    if (existingFile.name != partFile.name && existingFile.name != finalFile.name) {
                        runCatching { existingFile.delete() }
                    }
                }

                if (finalFile.exists()) finalFile.delete()
                if (!partFile.renameTo(finalFile)) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }
                onProgress(100, downloaded, downloaded)
                Result.success(finalFile)
            }
        } catch (e: CancellationException) {
            runCatching { partFile.delete() }
            throw e
        } catch (e: Exception) {
            runCatching { partFile.delete() }
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "APK ডাউনলোড সম্পন্ন করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।",
                        "Could not download APK update. Please check your internet connection."
                    ),
                    e
                )
            )
        }
    }

    companion object {
        const val APK_MIME_TYPE = "application/vnd.android.package-archive"
        const val MAX_APK_UPLOAD_BYTES = 150L * 1024L * 1024L

        internal fun isValidZipApkHeader(bytes: ByteArray, length: Int): Boolean =
            length >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
                bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()

        internal fun computeFileSha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}

object AppApkInstaller {
    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun buildUnknownSourcesSettingsIntent(context: Context): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            null
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, FirebaseAppUpdateRepository.APK_MIME_TYPE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    trStatic(
                        "অ্যাপ ইনস্টলার চালু করা যায়নি। অনুগ্রহ করে ব্রাউজার থেকে ডাউনলোড বা 'Unknown sources' অনুমতি দিন।",
                        "Could not open Android package installer. Please grant install permission or download in browser."
                    ),
                    e
                )
            )
        }
    }

    fun openDownloadUrlInBrowser(context: Context, url: String): Result<Unit> {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
