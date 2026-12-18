package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.ui.theme.trStatic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Compresses gallery/camera photos picked via zero-permission Photo Picker or TakePicture
 * into compact WebP data URLs (`data:image/webp;base64,...`) stored in Firestore so
 * teacher, staff, and SMC member profile photos work without Firebase Storage / Blaze billing.
 */
class ProfilePhotoStorageHelper(
    private val context: Context
) {
    companion object {
        const val MAX_PHOTO_BYTES = 5L * 1024 * 1024 // 5 MB raw file sanity cap
        const val MAX_ENCODED_DATA_URL_CHARS = 135_000 // ~98 KB WebP well within Firestore 150k char rule
        private const val TARGET_AVATAR_MAX_DIM_PX = 256
        private val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")

        internal fun normalizeAllowedMimeType(rawMime: String?): String? {
            val cleaned = rawMime?.trim()?.lowercase().orEmpty()
            val canonical = if (cleaned == "image/jpg") "image/jpeg" else cleaned
            return canonical.takeIf { it in ALLOWED_MIME_TYPES }
        }
    }

    suspend fun uploadTeacherPhoto(teacherId: String, uri: Uri): Result<String> =
        processValidatedAvatar(targetId = teacherId, uri = uri)

    suspend fun uploadStaffPhoto(staffId: String, uri: Uri): Result<String> =
        processValidatedAvatar(targetId = staffId, uri = uri)

    suspend fun uploadSmcMemberPhoto(memberId: String, uri: Uri): Result<String> =
        processValidatedAvatar(targetId = memberId, uri = uri)

    suspend fun compressAvatarFromGallery(uri: Uri): Result<String> =
        compressUriToWebpDataUrl(uri)

    private suspend fun processValidatedAvatar(targetId: String, uri: Uri): Result<String> {
        val cleanId = targetId.trim()
        if (cleanId.isEmpty() || cleanId.contains('/')) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("সঠিক আইডি পাওয়া যায়নি।", "A valid profile ID is required.")
                )
            )
        }
        return compressUriToWebpDataUrl(uri)
    }

    private suspend fun compressUriToWebpDataUrl(uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val rawMime = resolver.getType(uri)
                if (!rawMime.isNullOrBlank() && normalizeAllowedMimeType(rawMime) == null && !rawMime.startsWith("image/", ignoreCase = true)) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("শুধুমাত্র JPG, PNG বা WEBP ছবি ব্যবহার করা যাবে।", "Only JPG, PNG, or WEBP image files are allowed.")
                        )
                    )
                }

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                } ?: return@withContext Result.failure(
                    IllegalArgumentException(
                        trStatic("নির্বাচিত ছবি ফাইলটি পড়া যায়নি।", "Selected image file could not be opened.")
                    )
                )

                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("সঠিক ছবি ফাইল নির্বাচন করুন।", "Please choose a valid image file.")
                        )
                    )
                }

                val sampleSize = calculateInSampleSize(
                    bounds.outWidth,
                    bounds.outHeight,
                    TARGET_AVATAR_MAX_DIM_PX,
                    TARGET_AVATAR_MAX_DIM_PX
                )
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("ছবিটি প্রক্রিয়াজাত করা যায়নি।", "Could not decode selected image.")
                    )
                )

                val scaledBitmap = scaleBitmapToMaxDimension(rawBitmap, TARGET_AVATAR_MAX_DIM_PX)
                if (scaledBitmap !== rawBitmap) {
                    rawBitmap.recycle()
                }

                val compressFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }

                var finalDataUrl = ""
                val qualities = intArrayOf(82, 68, 52, 38)
                for (q in qualities) {
                    val out = ByteArrayOutputStream()
                    scaledBitmap.compress(compressFormat, q, out)
                    val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    val candidate = "data:image/webp;base64,$encoded"
                    if (candidate.length <= MAX_ENCODED_DATA_URL_CHARS) {
                        finalDataUrl = candidate
                        break
                    }
                }
                scaledBitmap.recycle()

                if (finalDataUrl.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic(
                                "ছবিটি অতিরিক্ত বড়। অনুগ্রহ করে ছোট বা কম রেজোলিউশনের ছবি বেছে নিন।",
                                "Image is too large even after compression. Please choose a smaller image."
                            )
                        )
                    )
                }

                Result.success(finalDataUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(
                        trStatic("ছবি প্রক্রিয়াজাত করতে ব্যর্থ হয়েছে।", "Failed to process selected photo."),
                        e
                    )
                )
            }
        }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun scaleBitmapToMaxDimension(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = minOf(maxDim.toFloat() / w.toFloat(), maxDim.toFloat() / h.toFloat())
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
