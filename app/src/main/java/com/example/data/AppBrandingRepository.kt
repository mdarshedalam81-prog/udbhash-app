package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.R
import com.example.model.AppBrandingConfig
import com.example.model.HeroSlideItem
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

interface AppBrandingRepository {
    fun observeBranding(): Flow<AppBrandingConfig>
    suspend fun saveBranding(config: AppBrandingConfig): Result<Unit>
    suspend fun resetBrandingToDefaults(): Result<Unit>
    suspend fun compressPickedImageToDataUrl(uri: Uri, isHero: Boolean): Result<String>
}

class InMemoryAppBrandingRepository(
    initial: AppBrandingConfig = AppBrandingConfig.DEFAULT
) : AppBrandingRepository {
    private val state = MutableStateFlow(initial)

    override fun observeBranding(): Flow<AppBrandingConfig> = state

    override suspend fun saveBranding(config: AppBrandingConfig): Result<Unit> {
        state.value = config
        return Result.success(Unit)
    }

    override suspend fun resetBrandingToDefaults(): Result<Unit> {
        state.value = AppBrandingConfig.DEFAULT
        return Result.success(Unit)
    }

    override suspend fun compressPickedImageToDataUrl(uri: Uri, isHero: Boolean): Result<String> =
        Result.failure(
            IllegalStateException(
                trStatic("ছবি প্রসেস উপলব্ধ নয়।", "Image compression unavailable in preview.")
            )
        )
}

class FirebaseAppBrandingRepository(
    context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    ),
    private val auth: FirebaseAuth = Firebase.auth
) : AppBrandingRepository {

    private val appContext = context.applicationContext
    private val brandingDoc = db.collection(AppBrandingConfig.COLLECTION_APP_BRANDING)
        .document(AppBrandingConfig.DOC_ID_MAIN)
    private val prefs by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    override fun observeBranding(): Flow<AppBrandingConfig> =
        brandingDoc.snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                val resolved = AppBrandingConfig.fromSnapshot(snapshot)
                writeLocalCache(resolved)
                resolved
            }
            .onStart {
                emit(readLocalCache())
            }
            .catch { err ->
                if (!err.message.orEmpty().contains("PERMISSION_DENIED", ignoreCase = true)) {
                    handleFirestoreError(
                        err,
                        OperationType.GET,
                        "${AppBrandingConfig.COLLECTION_APP_BRANDING}/${AppBrandingConfig.DOC_ID_MAIN}"
                    )
                }
                emit(readLocalCache())
            }

    override suspend fun saveBranding(config: AppBrandingConfig): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val uid = auth.currentUser?.uid?.trim().orEmpty()
                if (uid.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("ব্র্যান্ডিং আপডেট করতে অ্যাডমিন লগইন প্রয়োজন।", "Admin sign-in is required to save branding.")
                        )
                    )
                }
                if (!AppBrandingConfig.isValidImageSourceOrBlank(config.logoImageSource, AppBrandingConfig.MAX_LOGO_SOURCE_CHARS)) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("লোগো ছবির লিংক বা সাইজ সঠিক নয় (সর্বোচ্চ ~130 KB)।", "Logo image URL or size is invalid (max ~130 KB).")
                        )
                    )
                }
                val invalidHero = config.heroImages.any {
                    !AppBrandingConfig.isValidImageSourceOrBlank(it.imageSource, AppBrandingConfig.MAX_HERO_SOURCE_CHARS)
                }
                if (invalidHero) {
                    return@withContext Result.failure(
                        IllegalArgumentException(
                            trStatic("হিরো ছবির লিংক HTTPS হতে হবে অথবা গ্যালারি থেকে কমপ্রেসড ছবি নিন।", "Hero image must be an HTTPS URL or compressed gallery image.")
                        )
                    )
                }

                brandingDoc.set(config.toFirestoreMap(uid)).await()
                writeLocalCache(config)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(
                    e,
                    OperationType.WRITE,
                    "${AppBrandingConfig.COLLECTION_APP_BRANDING}/${AppBrandingConfig.DOC_ID_MAIN}"
                )
                Result.failure(
                    IllegalStateException(
                        trStatic(
                            "ব্র্যান্ডিং সেভ করা যায়নি। আপনার সুপার অ্যাডমিন অনুমতি ও ইন্টারনেট সংযোগ যাচাই করুন।",
                            "Failed to save branding. Verify Super Admin permissions and network connection."
                        ),
                        e
                    )
                )
            }
        }

    override suspend fun resetBrandingToDefaults(): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val uid = auth.currentUser?.uid?.trim().orEmpty()
                if (uid.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            trStatic("রিসেট করতে অ্যাডমিন লগইন প্রয়োজন।", "Admin sign-in is required to reset branding.")
                        )
                    )
                }
                brandingDoc.delete().await()
                writeLocalCache(AppBrandingConfig.DEFAULT)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(
                        trStatic("ডিফল্ট ব্র্যান্ডিং রিসেট করা যায়নি।", "Could not reset branding to defaults."),
                        e
                    )
                )
            }
        }

    override suspend fun compressPickedImageToDataUrl(uri: Uri, isHero: Boolean): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                } ?: return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("ছবি ফাইলটি পড়া যায়নি।", "Could not read selected image.")
                    )
                )

                val targetMaxDim = if (isHero) 960 else 256
                val maxEncodedChars = if (isHero) {
                    AppBrandingConfig.MAX_HERO_SOURCE_CHARS - 10_000
                } else {
                    AppBrandingConfig.MAX_LOGO_SOURCE_CHARS - 20_000
                }

                val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, targetMaxDim, targetMaxDim)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val rawBitmap = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext Result.failure(
                    IllegalStateException(
                        trStatic("ছবি ডিকোড করা যায়নি।", "Could not decode selected image.")
                    )
                )

                val scaledBitmap = scaleBitmapToMaxDimension(rawBitmap, targetMaxDim)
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
                val qualities = intArrayOf(82, 68, 54, 40, 28)
                for (q in qualities) {
                    val out = ByteArrayOutputStream()
                    scaledBitmap.compress(compressFormat, q, out)
                    val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    val candidate = "data:image/webp;base64,$encoded"
                    if (candidate.length <= maxEncodedChars) {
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
                                "Image is too large even after compression. Please select a smaller image."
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
                        trStatic("ছবি প্রক্রিয়াজাত করা যায়নি।", "Failed to process selected image."),
                        e
                    )
                )
            }
        }

    private fun readLocalCache(): AppBrandingConfig {
        val raw = prefs.getString(KEY_CACHED_BRANDING, null) ?: return AppBrandingConfig.DEFAULT
        return runCatching {
            val obj = JSONObject(raw)
            val heroArr = obj.optJSONArray("heroImages") ?: JSONArray()
            val heroList = buildList {
                for (i in 0 until heroArr.length()) {
                    val itemObj = heroArr.optJSONObject(i) ?: continue
                    val img = itemObj.optString("imageSource").trim()
                    val tBn = itemObj.optString("titleBn").trim()
                    val tEn = itemObj.optString("titleEn").trim()
                    if (img.isNotEmpty() || tBn.isNotEmpty() || tEn.isNotEmpty()) {
                        add(
                            HeroSlideItem(
                                id = itemObj.optString("id"),
                                titleBn = tBn,
                                titleEn = tEn,
                                subtitleBn = itemObj.optString("subtitleBn").trim(),
                                subtitleEn = itemObj.optString("subtitleEn").trim(),
                                imageSource = img
                            )
                        )
                    }
                }
            }
            AppBrandingConfig(
                appNameBn = obj.optString("appNameBn").ifBlank { AppBrandingConfig.DEFAULT_APP_NAME_BN },
                appNameEn = obj.optString("appNameEn").ifBlank { AppBrandingConfig.DEFAULT_APP_NAME_EN },
                schoolNameBn = obj.optString("schoolNameBn").ifBlank { AppBrandingConfig.DEFAULT_SCHOOL_NAME_BN },
                schoolNameEn = obj.optString("schoolNameEn").ifBlank { AppBrandingConfig.DEFAULT_SCHOOL_NAME_EN },
                taglineBn = obj.optString("taglineBn").ifBlank { AppBrandingConfig.DEFAULT_TAGLINE_BN },
                taglineEn = obj.optString("taglineEn").ifBlank { AppBrandingConfig.DEFAULT_TAGLINE_EN },
                logoImageSource = obj.optString("logoImageSource"),
                heroImages = heroList
            )
        }.getOrDefault(AppBrandingConfig.DEFAULT)
    }

    private fun writeLocalCache(config: AppBrandingConfig) {
        runCatching {
            val arr = JSONArray()
            config.heroImages.take(AppBrandingConfig.MAX_HERO_SLIDES).forEach { slide ->
                arr.put(
                    JSONObject().apply {
                        put("id", slide.id)
                        put("titleBn", slide.titleBn)
                        put("titleEn", slide.titleEn)
                        put("subtitleBn", slide.subtitleBn)
                        put("subtitleEn", slide.subtitleEn)
                        put("imageSource", slide.imageSource)
                    }
                )
            }
            val obj = JSONObject().apply {
                put("appNameBn", config.appNameBn)
                put("appNameEn", config.appNameEn)
                put("schoolNameBn", config.schoolNameBn)
                put("schoolNameEn", config.schoolNameEn)
                put("taglineBn", config.taglineBn)
                put("taglineEn", config.taglineEn)
                put("logoImageSource", config.logoImageSource)
                put("heroImages", arr)
            }
            prefs.edit().putString(KEY_CACHED_BRANDING, obj.toString()).apply()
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

    companion object {
        private const val PREFS_NAME = "udbhash_app_branding_cache"
        private const val KEY_CACHED_BRANDING = "cached_branding_json"
    }
}
