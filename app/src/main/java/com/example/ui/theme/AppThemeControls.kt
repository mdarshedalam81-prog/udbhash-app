package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppThemeMode

/**
 * High-visibility segmented theme switcher pill. Shows Sun (Light) and Moon (Dark)
 * options with a glowing active pill and optional status dot so the currently active
 * theme mode is immediately noticeable from anywhere in the app.
 */
@Composable
fun ThemeTogglePill(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    testTag: String = "theme_toggle_pill"
) {
    val currentMode = LocalAppThemeMode.current
    val onThemeModeChange = LocalOnThemeModeChange.current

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
            AppThemeMode.entries.forEach { mode ->
                val selected = mode == currentMode
                val isDarkOption = mode == AppThemeMode.DARK

                val chipBg by animateColorAsState(
                    targetValue = when {
                        selected && darkSurface -> UdbhashRoyalBlue
                        selected -> UdbhashRoyalBlue
                        else -> Color.Transparent
                    },
                    animationSpec = tween(180),
                    label = "theme_pill_bg_${mode.code}"
                )
                val chipFg by animateColorAsState(
                    targetValue = when {
                        selected -> UdbhashWhiteText
                        darkSurface -> UdbhashWhiteText.copy(alpha = 0.88f)
                        else -> UdbhashSlateText
                    },
                    animationSpec = tween(180),
                    label = "theme_pill_fg_${mode.code}"
                )

                Surface(
                    shape = CircleShape,
                    color = chipBg,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 38.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.RadioButton) {
                            if (!selected) onThemeModeChange(mode)
                        }
                        .semantics {
                            contentDescription = if (isDarkOption) {
                                "Switch app to Full Dark Mode"
                            } else {
                                "Switch app to Indigo-Slate Light Mode"
                            }
                        }
                        .testTag("${testTag}_${mode.code}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkOption) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = chipFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = tr(mode.shortBn, mode.shortEn),
                            fontFamily = BengaliFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = chipFg
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(UdbhashCyanBright)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact badge indicating whichever mode is currently active (e.g. "ডার্ক মোড চালু" / "Dark Mode ON").
 */
@Composable
fun ActiveThemeStatusBadge(
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = false
) {
    val currentMode = LocalAppThemeMode.current
    val isDark = currentMode == AppThemeMode.DARK

    val bgColor = when {
        onDarkSurface && isDark -> UdbhashCyanBright.copy(alpha = 0.18f)
        onDarkSurface -> UdbhashWhiteText.copy(alpha = 0.14f)
        isDark -> UdbhashSoftSurface
        else -> UdbhashSoftSurface
    }
    val borderColor = when {
        onDarkSurface && isDark -> UdbhashCyanBright.copy(alpha = 0.55f)
        onDarkSurface -> UdbhashWhiteText.copy(alpha = 0.28f)
        isDark -> UdbhashRoyalBlue.copy(alpha = 0.6f)
        else -> UdbhashRoyalBlue.copy(alpha = 0.3f)
    }
    val textColor = when {
        onDarkSurface && isDark -> UdbhashCyanBright
        onDarkSurface -> UdbhashWhiteText
        isDark -> UdbhashCyanBright
        else -> UdbhashRoyalBlue
    }

    Surface(
        modifier = modifier.testTag("active_theme_status_badge"),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isDark) UdbhashCyanBright else UdbhashSuccessGreen)
            )
            Icon(
                imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isDark) {
                    tr("সক্রিয়: ডার্ক মোড", "Active: Dark Mode")
                } else {
                    tr("সক্রিয়: লাইট মোড", "Active: Light Mode")
                },
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = textColor
            )
        }
    }
}

/**
 * Full settings appearance selector card showing live visual previews of
 * Indigo-Slate Light Mode and Full Dark Mode, with a clear active indicator badge.
 */
@Composable
fun SettingsThemeSelectorCard(
    modifier: Modifier = Modifier
) {
    val currentMode = LocalAppThemeMode.current
    val onThemeModeChange = LocalOnThemeModeChange.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_theme_selector_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashRoyalBlue.copy(alpha = 0.14f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = UdbhashRoyalBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = tr("থিম ও ডিসপ্লে মোড", "Theme & Display Mode"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "প্রিমিয়াম ইন্ডিগো-স্ল্যাট লাইট বা সম্পূর্ণ ডার্ক মোড বেছে নিন",
                                "Choose Premium Indigo-Slate Light or Full Dark Mode"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }

            ActiveThemeStatusBadge()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemeOptionTile(
                    mode = AppThemeMode.LIGHT,
                    title = tr("ইন্ডিগো-স্ল্যাট লাইট", "Indigo-Slate Light"),
                    subtitle = tr("উজ্জ্বল স্ল্যাট ও ইন্ডিগো লুক", "Crisp Slate & Indigo look"),
                    previewBg = LightCanvas,
                    previewCard = LightSurface,
                    previewAccent = LightIndigoPrimary,
                    previewInk = LightInkPrimary,
                    isSelected = currentMode == AppThemeMode.LIGHT,
                    onClick = { onThemeModeChange(AppThemeMode.LIGHT) },
                    testTag = "settings_theme_light",
                    modifier = Modifier.weight(1f)
                )

                ThemeOptionTile(
                    mode = AppThemeMode.DARK,
                    title = tr("সম্পূর্ণ ডার্ক মোড", "Full Dark Mode"),
                    subtitle = tr("চোখ-সুরক্ষিত গভীর ডার্ক থিম", "Eye-friendly deep Indigo dark"),
                    previewBg = DarkCanvas,
                    previewCard = DarkSurface,
                    previewAccent = DarkIndigoPrimary,
                    previewInk = DarkInkPrimary,
                    isSelected = currentMode == AppThemeMode.DARK,
                    onClick = { onThemeModeChange(AppThemeMode.DARK) },
                    testTag = "settings_theme_dark",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionTile(
    mode: AppThemeMode,
    title: String,
    subtitle: String,
    previewBg: Color,
    previewCard: Color,
    previewAccent: Color,
    previewInk: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = 112.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) UdbhashSoftSurface else UdbhashPureWhite,
        border = BorderStroke(
            width = if (isSelected) 1.75.dp else 1.dp,
            color = if (isSelected) UdbhashRoyalBlue else UdbhashCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (mode == AppThemeMode.DARK) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = if (isSelected) UdbhashWhiteText else UdbhashNavy,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isSelected) tr("সক্রিয়", "ON") else tr(mode.shortBn, mode.shortEn),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isSelected) UdbhashWhiteText else UdbhashNavy
                        )
                    }
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = UdbhashRoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Mini Palette Preview Strip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                shape = RoundedCornerShape(8.dp),
                color = previewBg,
                border = BorderStroke(1.dp, previewInk.copy(alpha = 0.14f))
            ) {
                Row(
                    modifier = Modifier.padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(previewAccent)
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(18.dp),
                        shape = RoundedCornerShape(5.dp),
                        color = previewCard
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(previewInk.copy(alpha = 0.85f))
                            )
                        }
                    }
                }
            }

            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = UdbhashNavy
            )
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = UdbhashSlateText
            )
        }
    }
}
