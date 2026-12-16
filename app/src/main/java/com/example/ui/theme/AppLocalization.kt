package com.example.ui.theme

import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import java.util.Locale

val LocalAppLanguage = compositionLocalOf { AppLanguage.BENGALI }
val LocalLocalizedResources = compositionLocalOf<Resources?> { null }
val LocalOnLanguageChange = compositionLocalOf<(AppLanguage) -> Unit> { {} }

@Composable
fun ProvideAppLocalization(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val localizedResources = remember(language, baseContext) {
        val config = Configuration(baseContext.resources.configuration)
        config.setLocale(Locale.forLanguageTag(language.code))
        baseContext.createConfigurationContext(config).resources
    }

    SideEffect {
        Locale.setDefault(Locale.forLanguageTag(language.code))
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLocalizedResources provides localizedResources,
        LocalOnLanguageChange provides onLanguageChange,
        content = content
    )
}

@Composable
fun isBengali(): Boolean = LocalAppLanguage.current == AppLanguage.BENGALI

@Composable
fun tr(bn: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.BENGALI) bn else en

fun isCurrentLocaleBengali(): Boolean =
    Locale.getDefault().language == AppLanguage.BENGALI.code

fun trStatic(bn: String, en: String): String =
    if (isCurrentLocaleBengali()) bn else en

private val bnDigitMap = mapOf(
    '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
    '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
)

fun String.toLatinDigitsIfNeeded(): String =
    if (isCurrentLocaleBengali()) this else map { bnDigitMap[it] ?: it }.joinToString("")

fun localizeClassStatic(raw: String): String {
    if (isCurrentLocaleBengali()) {
        return when (raw.trim()) {
            "ALL", "All", "All Classes" -> "সকল শ্রেণি"
            else -> raw
        }
    }
    return when (raw.trim()) {
        "ALL", "All", "সব শ্রেণি", "সকল শ্রেণি" -> "All Classes"
        "ষষ্ঠ শ্রেণি", "শ্রেণি ৬", "Class 6" -> "Class 6"
        "সপ্তম শ্রেণি", "শ্রেণি ৭", "Class 7" -> "Class 7"
        "অষ্টম শ্রেণি", "শ্রেণি ৮", "Class 8" -> "Class 8"
        "নবম শ্রেণি", "শ্রেণি ৯", "Class 9" -> "Class 9"
        "দশম শ্রেণি", "শ্রেণি ১০", "Class 10" -> "Class 10"
        "একাদশ শ্রেণি", "শ্রেণি ১১", "Class 11" -> "Class 11"
        "দ্বাদশ শ্রেণি", "শ্রেণি ১২", "Class 12" -> "Class 12"
        "নার্সারি" -> "Nursery"
        "প্লে গ্রুপ", "প্লে" -> "Play Group"
        "কেজি" -> "KG"
        "প্রথম শ্রেণি", "শ্রেণি ১" -> "Class 1"
        "দ্বিতীয় শ্রেণি", "শ্রেণি ২" -> "Class 2"
        "তৃতীয় শ্রেণি", "শ্রেণি ৩" -> "Class 3"
        "চতুর্থ শ্রেণি", "শ্রেণি ৪" -> "Class 4"
        "পঞ্চম শ্রেণি", "শ্রেণি ৫" -> "Class 5"
        else -> raw
            .replace("ষষ্ঠ শ্রেণি", "Class 6")
            .replace("সপ্তম শ্রেণি", "Class 7")
            .replace("অষ্টম শ্রেণি", "Class 8")
            .replace("নবম শ্রেণি", "Class 9")
            .replace("দশম শ্রেণি", "Class 10")
            .replace("একাদশ শ্রেণি", "Class 11")
            .replace("দ্বাদশ শ্রেণি", "Class 12")
            .replace("শ্রেণি", "Class")
            .toLatinDigitsIfNeeded()
    }
}

@Composable
fun localizeClass(raw: String): String {
    LocalAppLanguage.current
    return localizeClassStatic(raw)
}

fun localizeSectionStatic(raw: String): String {
    if (isCurrentLocaleBengali()) {
        return when (raw.trim()) {
            "ALL", "All", "All Sections" -> "সকল শাখা"
            else -> raw
        }
    }
    return when (raw.trim()) {
        "ALL", "All", "সব শাখা", "সকল শাখা" -> "All Sections"
        "শাখা ক", "ক", "Section A" -> "Section A"
        "শাখা খ", "খ", "Section B" -> "Section B"
        "শাখা গ", "গ", "Section C" -> "Section C"
        "শাখা ঘ", "ঘ", "Section D" -> "Section D"
        else -> raw
            .replace("শাখা ক", "Section A")
            .replace("শাখা খ", "Section B")
            .replace("শাখা গ", "Section C")
            .replace("শাখা ঘ", "Section D")
            .replace("শাখা", "Section")
            .toLatinDigitsIfNeeded()
    }
}

@Composable
fun localizeSection(raw: String): String {
    LocalAppLanguage.current
    return localizeSectionStatic(raw)
}

fun localizeMonthYearStatic(raw: String): String {
    if (isCurrentLocaleBengali()) return raw
    return raw
        .replace("জানুয়ারি", "January")
        .replace("জানুয়ারি", "January")
        .replace("ফেব্রুয়ারি", "February")
        .replace("ফেব্রুয়ারি", "February")
        .replace("মার্চ", "March")
        .replace("এপ্রিল", "April")
        .replace("মে", "May")
        .replace("জুন", "June")
        .replace("জুলাই", "July")
        .replace("আগস্ট", "August")
        .replace("সেপ্টেম্বর", "September")
        .replace("অক্টোবর", "October")
        .replace("নভেম্বর", "November")
        .replace("ডিসেম্বর", "December")
        .toLatinDigitsIfNeeded()
}

@Composable
fun localizeMonthYear(raw: String): String {
    LocalAppLanguage.current
    return localizeMonthYearStatic(raw)
}

@Composable
fun localizedString(@StringRes id: Int): String {
    val localizedRes = LocalLocalizedResources.current
    val fallbackContext = LocalContext.current
    return remember(id, localizedRes, fallbackContext) {
        localizedRes?.getString(id) ?: fallbackContext.getString(id)
    }
}

@Composable
fun localizedString(@StringRes id: Int, vararg formatArgs: Any): String {
    val localizedRes = LocalLocalizedResources.current
    val fallbackContext = LocalContext.current
    return localizedRes?.getString(id, *formatArgs) ?: fallbackContext.getString(id, *formatArgs)
}

@Composable
fun LanguageTogglePill(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    testTag: String = "language_toggle_pill"
) {
    val currentLanguage = LocalAppLanguage.current
    val onLanguageChange = LocalOnLanguageChange.current

    val containerBg = if (darkSurface) {
        UdbhashBrandDarkLight
    } else {
        UdbhashSoftSurface
    }
    val containerBorder = if (darkSurface) {
        UdbhashCyanBright.copy(alpha = 0.42f)
    } else {
        UdbhashCardBorder
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag),
        shape = CircleShape,
        color = containerBg,
        border = BorderStroke(1.dp, containerBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                val chipBg by animateColorAsState(
                    targetValue = when {
                        selected -> UdbhashRoyalBlue
                        else -> Color.Transparent
                    },
                    animationSpec = tween(180),
                    label = "lang_pill_bg_${lang.code}"
                )
                val chipFg by animateColorAsState(
                    targetValue = when {
                        selected -> UdbhashOnPrimary
                        darkSurface -> UdbhashWhiteText.copy(alpha = 0.88f)
                        else -> UdbhashNavy
                    },
                    animationSpec = tween(180),
                    label = "lang_pill_fg_${lang.code}"
                )

                Surface(
                    shape = CircleShape,
                    color = chipBg,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.RadioButton) {
                            if (!selected) onLanguageChange(lang)
                        }
                        .semantics {
                            contentDescription = if (lang == AppLanguage.BENGALI) {
                                "Switch app language to Bengali"
                            } else {
                                "Switch app language to English"
                            }
                        }
                        .testTag("${testTag}_${lang.code}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = lang.shortBadge,
                            fontFamily = if (lang == AppLanguage.BENGALI) BengaliFontFamily else BrandDisplayFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = chipFg
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsLanguageSelectorCard(
    modifier: Modifier = Modifier
) {
    val currentLanguage = LocalAppLanguage.current
    val onLanguageChange = LocalOnLanguageChange.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_language_selector_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashAccentInk.copy(alpha = 0.12f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = UdbhashAccentInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = tr("অ্যাপের ভাষা", "App Language"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "যেকোনো সময় ১০০% বাংলা বা ১০০% ইংরেজি বেছে নিন",
                                "Switch between 100% Bengali and 100% English anytime"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LanguageOptionTile(
                    language = AppLanguage.BENGALI,
                    title = "বাংলা",
                    subtitle = "সম্পূর্ণ বাংলা ইন্টারফেস",
                    previewSample = "স্বাগতম উদ্ভাস-এ",
                    isSelected = currentLanguage == AppLanguage.BENGALI,
                    onClick = { onLanguageChange(AppLanguage.BENGALI) },
                    testTag = "settings_language_bn",
                    modifier = Modifier.weight(1f)
                )

                LanguageOptionTile(
                    language = AppLanguage.ENGLISH,
                    title = "English",
                    subtitle = "Full English Interface",
                    previewSample = "Welcome to Udbhash",
                    isSelected = currentLanguage == AppLanguage.ENGLISH,
                    onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                    testTag = "settings_language_en",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionTile(
    language: AppLanguage,
    title: String,
    subtitle: String,
    previewSample: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) UdbhashSoftSurface else UdbhashPureWhite,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) UdbhashRoyalBlue else UdbhashCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) UdbhashRoyalBlue else UdbhashSoftSurface
                ) {
                    Text(
                        text = language.shortBadge,
                        fontFamily = if (language == AppLanguage.BENGALI) BengaliFontFamily else BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isSelected) UdbhashOnPrimary else UdbhashNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 12.5.sp,
                color = UdbhashSlateText
            )
            Text(
                text = previewSample,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = UdbhashAccentInk
            )
        }
    }
}
