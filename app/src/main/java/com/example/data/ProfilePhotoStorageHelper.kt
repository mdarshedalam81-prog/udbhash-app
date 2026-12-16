package com.example.data

import android.content.Context
import android.net.Uri
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ProfilePhotoStorageHelper(
    private val context: Context,
    private val storageProvider: () -> FirebaseStorage = { Firebase.storage },
    private val authProvider: () -> FirebaseAuth = { Firebase.auth }
) {
    companion object {
        const val MAX_PHOTO_BYTES = 5L * 1024 * 1024 // 5 MB
        private val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")

        internal fun normalizeAllowedMimeType(rawMime: String?): String? {
            val cleaned = rawMime?.trim()?.lowercase().orEmpty()
            val canonical = if (cleaned == "image/jpg") "image/jpeg" else cleaned
            return canonical.takeIf { it in ALLOWED_MIME_TYPES }
        }
    }

    suspend fun uploadTeacherPhoto(teacherId: String, uri: Uri): Result<String> =
        uploadProfilePhoto(
            targetType = "teacher",
            pathPrefix = "teachers/photos",
            targetId = teacherId,
            uri = uri
        )

    suspend fun uploadStaffPhoto(staffId: String, uri: Uri): Result<String> =
        uploadProfilePhoto(
            targetType = "staff",
            pathPrefix = "staff/photos",
            targetId = staffId,
            uri = uri
        )

    private suspend fun uploadProfilePhoto(
        targetType: String,
        pathPrefix: String,
        targetId: String,
        uri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanId = targetId.trim()
            if (cleanId.isEmpty() || cleanId.contains('/')) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("সঠিক আইডি পাওয়া যায়নি।", "A valid profile ID is required.")
                    )
                )
            }

            val uid = authProvider().currentUser?.uid?.trim().orEmpty()
            if (uid.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("ছবি আপলোড করতে অনুগ্রহ করে লগইন করুন।", "Authentication required to upload photo.")
                    )
                )
            }

            val resolver = context.contentResolver
            val normalizedMime = normalizeAllowedMimeType(resolver.getType(uri))
                ?: return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("শুধুমাত্র JPG, PNG বা WEBP ছবি আপলোড করা যাবে।", "Only JPG, PNG, or WEBP image files are allowed.")
                    )
                )

            var size = 0L
            val inputStream = resolver.openInputStream(uri)
                ?: return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("নির্বাচিত ছবি ফাইলটি পড়া যায়নি।", "Selected image file could not be opened.")
                    )
                )

            inputStream.use { stream ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = stream.read(buffer)
                    if (read == -1) break
                    size += read
                    if (size > MAX_PHOTO_BYTES) break
                }
            }

            if (size <= 0L) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("খালি ছবি আপলোড করা যাবে না।", "Selected image file is empty.")
                    )
                )
            }

            if (size > MAX_PHOTO_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("ছবির সাইজ ৫ মেগাবাইটের বেশি হতে পারবে না।", "Photo size cannot exceed 5 MB.")
                    )
                )
            }

            val metadata = storageMetadata {
                contentType = normalizedMime
                setCustomMetadata("uploadedByUid", uid)
                setCustomMetadata("targetType", targetType)
                setCustomMetadata("targetId", cleanId)
            }

            val storageRef = storageProvider().reference.child("$pathPrefix/$cleanId/profile.jpg")
            storageRef.putFile(uri, metadata).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
