package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

@Keep
@IgnoreExtraProperties
data class HeroSlideItem(
    val id: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val subtitleBn: String = "",
    val subtitleEn: String = "",
    val imageSource: String = ""
) {
    fun localizedTitle(isBengali: Boolean): String =
        if (isBengali) titleBn.ifBlank { titleEn } else titleEn.ifBlank { titleBn }

    fun localizedSubtitle(isBengali: Boolean): String =
        if (isBengali) subtitleBn.ifBlank { subtitleEn } else subtitleEn.ifBlank { subtitleBn }

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id.ifBlank { UUID.randomUUID().toString() },
        "titleBn" to titleBn.trim().take(100),
        "titleEn" to titleEn.trim().take(100),
        "subtitleBn" to subtitleBn.trim().take(180),
        "subtitleEn" to subtitleEn.trim().take(180),
        "imageSource" to imageSource.trim()
    )

    companion object {
        fun fromRawMap(raw: Map<*, *>): HeroSlideItem? {
            val imageSource = (raw["imageSource"] as? String).orEmpty().trim()
            val titleBn = (raw["titleBn"] as? String).orEmpty().trim()
            val titleEn = (raw["titleEn"] as? String).orEmpty().trim()
            val subtitleBn = (raw["subtitleBn"] as? String).orEmpty().trim()
            val subtitleEn = (raw["subtitleEn"] as? String).orEmpty().trim()
            if (imageSource.isEmpty() && titleBn.isEmpty() && titleEn.isEmpty()) return null
            return HeroSlideItem(
                id = (raw["id"] as? String).orEmpty().ifBlank { UUID.randomUUID().toString() },
                titleBn = titleBn,
                titleEn = titleEn,
                subtitleBn = subtitleBn,
                subtitleEn = subtitleEn,
                imageSource = imageSource
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AppBrandingConfig(
    val appNameBn: String = DEFAULT_APP_NAME_BN,
    val appNameEn: String = DEFAULT_APP_NAME_EN,
    val schoolNameBn: String = DEFAULT_SCHOOL_NAME_BN,
    val schoolNameEn: String = DEFAULT_SCHOOL_NAME_EN,
    val taglineBn: String = DEFAULT_TAGLINE_BN,
    val taglineEn: String = DEFAULT_TAGLINE_EN,
    val logoImageSource: String = "",
    val heroImages: List<HeroSlideItem> = emptyList(),
    val updatedByUid: String = "",
    val updatedAt: Timestamp? = null
) {
    fun resolvedAppName(isBengali: Boolean): String =
        if (isBengali) {
            appNameBn.trim().ifBlank { appNameEn.trim() }.ifBlank { DEFAULT_APP_NAME_BN }
        } else {
            appNameEn.trim().ifBlank { appNameBn.trim() }.ifBlank { DEFAULT_APP_NAME_EN }
        }

    fun resolvedSchoolName(isBengali: Boolean): String =
        if (isBengali) {
            schoolNameBn.trim().ifBlank { schoolNameEn.trim() }.ifBlank { DEFAULT_SCHOOL_NAME_BN }
        } else {
            schoolNameEn.trim().ifBlank { schoolNameBn.trim() }.ifBlank { DEFAULT_SCHOOL_NAME_EN }
        }

    fun resolvedTagline(isBengali: Boolean): String =
        if (isBengali) {
            taglineBn.trim().ifBlank { taglineEn.trim() }.ifBlank { DEFAULT_TAGLINE_BN }
        } else {
            taglineEn.trim().ifBlank { taglineBn.trim() }.ifBlank { DEFAULT_TAGLINE_EN }
        }

    fun toFirestoreMap(actorUid: String): Map<String, Any> = mapOf(
        "appNameBn" to appNameBn.trim().take(60),
        "appNameEn" to appNameEn.trim().take(60),
        "schoolNameBn" to schoolNameBn.trim().take(150),
        "schoolNameEn" to schoolNameEn.trim().take(150),
        "taglineBn" to taglineBn.trim().take(160),
        "taglineEn" to taglineEn.trim().take(160),
        "logoImageSource" to logoImageSource.trim(),
        "heroImages" to heroImages.take(MAX_HERO_SLIDES).map { it.toMap() },
        "updatedByUid" to actorUid,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        const val COLLECTION_APP_BRANDING = "app_branding"
        const val DOC_ID_MAIN = "main"
        const val MAX_HERO_SLIDES = 5
        const val MAX_LOGO_SOURCE_CHARS = 180_000
        const val MAX_HERO_SOURCE_CHARS = 150_000

        const val DEFAULT_APP_NAME_BN = "উদ্ভাস"
        const val DEFAULT_APP_NAME_EN = "UDBHASH"
        const val DEFAULT_SCHOOL_NAME_BN = "উজানগ্রাম মাধ্যমিক বিদ্যালয়"
        const val DEFAULT_SCHOOL_NAME_EN = "Ujangram Secondary School"
        const val DEFAULT_TAGLINE_BN = "স্মার্ট স্কুল ম্যানেজমেন্ট ও লার্নিং প্ল্যাটফর্ম"
        const val DEFAULT_TAGLINE_EN = "Smart School Management & Learning Platform"

        val DEFAULT = AppBrandingConfig()

        fun isValidImageSourceOrBlank(source: String, maxLength: Int = MAX_LOGO_SOURCE_CHARS): Boolean {
            val clean = source.trim()
            if (clean.isEmpty()) return true
            if (clean.length > maxLength) return false
            return (clean.startsWith("https://") && !clean.contains(" ")) ||
                clean.startsWith("data:image/")
        }

        fun fromRawMap(data: Map<String, Any?>?): AppBrandingConfig {
            if (data == null) return DEFAULT
            val rawHeroList = (data["heroImages"] as? List<*>)
                .orEmpty()
                .mapNotNull { item -> (item as? Map<*, *>)?.let { HeroSlideItem.fromRawMap(it) } }
                .take(MAX_HERO_SLIDES)

            return AppBrandingConfig(
                appNameBn = (data["appNameBn"] as? String).orEmpty().ifBlank { DEFAULT_APP_NAME_BN },
                appNameEn = (data["appNameEn"] as? String).orEmpty().ifBlank { DEFAULT_APP_NAME_EN },
                schoolNameBn = (data["schoolNameBn"] as? String).orEmpty().ifBlank { DEFAULT_SCHOOL_NAME_BN },
                schoolNameEn = (data["schoolNameEn"] as? String).orEmpty().ifBlank { DEFAULT_SCHOOL_NAME_EN },
                taglineBn = (data["taglineBn"] as? String).orEmpty().ifBlank { DEFAULT_TAGLINE_BN },
                taglineEn = (data["taglineEn"] as? String).orEmpty().ifBlank { DEFAULT_TAGLINE_EN },
                logoImageSource = (data["logoImageSource"] as? String).orEmpty().trim(),
                heroImages = rawHeroList,
                updatedByUid = (data["updatedByUid"] as? String).orEmpty(),
                updatedAt = data["updatedAt"] as? Timestamp
            )
        }

        fun fromSnapshot(snapshot: DocumentSnapshot): AppBrandingConfig {
            if (!snapshot.exists()) return DEFAULT
            return fromRawMap(snapshot.data)
        }
    }
}
