package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class AppReleaseInfo(
    @DocumentId val id: String = DEFAULT_RELEASE_DOC_ID,
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0",
    val minSupportedVersionCode: Int = 1,
    val apkDownloadUrl: String = "",
    val sha256Checksum: String = "",
    val releaseNotesBn: String = "",
    val releaseNotesEn: String = "",
    val mandatoryUpdate: Boolean = false,
    val fileSizeBytes: Long = 0L,
    val publishedByUid: String = "",
    val publishedByName: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun isUpdateAvailableFor(currentVersionCode: Int): Boolean =
        latestVersionCode > currentVersionCode && isValidHttpsApkUrl(apkDownloadUrl)

    fun isMandatoryFor(currentVersionCode: Int): Boolean =
        isUpdateAvailableFor(currentVersionCode) &&
            (mandatoryUpdate || currentVersionCode < minSupportedVersionCode)

    fun localizedNotes(isBengali: Boolean): String =
        if (isBengali) {
            releaseNotesBn.ifBlank { releaseNotesEn }
        } else {
            releaseNotesEn.ifBlank { releaseNotesBn }
        }

    fun toCreateMap(actorUid: String): Map<String, Any> = mapOf(
        "latestVersionCode" to latestVersionCode,
        "latestVersionName" to latestVersionName.trim(),
        "minSupportedVersionCode" to minSupportedVersionCode.coerceIn(1, latestVersionCode),
        "apkDownloadUrl" to apkDownloadUrl.trim(),
        "sha256Checksum" to sha256Checksum.trim().lowercase(Locale.ROOT),
        "releaseNotesBn" to releaseNotesBn.trim(),
        "releaseNotesEn" to releaseNotesEn.trim(),
        "mandatoryUpdate" to mandatoryUpdate,
        "fileSizeBytes" to fileSizeBytes.coerceAtLeast(0L),
        "publishedByUid" to actorUid,
        "publishedByName" to publishedByName.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(actorUid: String, existingCreatedAt: Timestamp?): Map<String, Any> = mapOf(
        "latestVersionCode" to latestVersionCode,
        "latestVersionName" to latestVersionName.trim(),
        "minSupportedVersionCode" to minSupportedVersionCode.coerceIn(1, latestVersionCode),
        "apkDownloadUrl" to apkDownloadUrl.trim(),
        "sha256Checksum" to sha256Checksum.trim().lowercase(Locale.ROOT),
        "releaseNotesBn" to releaseNotesBn.trim(),
        "releaseNotesEn" to releaseNotesEn.trim(),
        "mandatoryUpdate" to mandatoryUpdate,
        "fileSizeBytes" to fileSizeBytes.coerceAtLeast(0L),
        "publishedByUid" to actorUid,
        "publishedByName" to publishedByName.trim(),
        "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        const val COLLECTION_APP_RELEASES = "app_releases"
        const val DEFAULT_RELEASE_DOC_ID = "android_latest"
        private val SHA256_REGEX = Regex("^[a-fA-F0-9]{64}$")

        fun isValidHttpsApkUrl(url: String): Boolean {
            val clean = url.trim()
            return clean.startsWith("https://") && clean.length in 10..1000 && !clean.contains(" ")
        }

        fun isValidSha256OrBlank(checksum: String): Boolean {
            val clean = checksum.trim()
            return clean.isEmpty() || SHA256_REGEX.matches(clean)
        }

        fun formatFileSize(bytes: Long): String {
            if (bytes <= 0L) return ""
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            return if (mb >= 1.0) {
                String.format(Locale.US, "%.1f MB", mb)
            } else {
                String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
            }
        }

        fun fromSnapshot(snapshot: DocumentSnapshot): AppReleaseInfo? {
            if (!snapshot.exists()) return null
            val data = snapshot.data ?: return null
            val versionCode = (data["latestVersionCode"] as? Number)?.toInt() ?: return null
            val minVersionCode = (data["minSupportedVersionCode"] as? Number)?.toInt() ?: 1
            val url = (data["apkDownloadUrl"] as? String).orEmpty().trim()
            if (versionCode < 1 || url.isEmpty()) return null
            return AppReleaseInfo(
                id = snapshot.id,
                latestVersionCode = versionCode,
                latestVersionName = (data["latestVersionName"] as? String).orEmpty().ifBlank { "1.0" },
                minSupportedVersionCode = minVersionCode.coerceIn(1, versionCode),
                apkDownloadUrl = url,
                sha256Checksum = (data["sha256Checksum"] as? String).orEmpty().trim(),
                releaseNotesBn = (data["releaseNotesBn"] as? String).orEmpty(),
                releaseNotesEn = (data["releaseNotesEn"] as? String).orEmpty(),
                mandatoryUpdate = data["mandatoryUpdate"] as? Boolean ?: false,
                fileSizeBytes = (data["fileSizeBytes"] as? Number)?.toLong() ?: 0L,
                publishedByUid = (data["publishedByUid"] as? String).orEmpty(),
                publishedByName = (data["publishedByName"] as? String).orEmpty(),
                createdAt = snapshot.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = snapshot.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

data class UploadedApkArtifact(
    val downloadUrl: String,
    val sha256Checksum: String,
    val fileSizeBytes: Long
)
