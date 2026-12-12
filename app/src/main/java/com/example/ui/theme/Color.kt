package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Global Compose snapshot-backed theme polarity updated synchronously by MyApplicationTheme.
internal var udbhashIsDarkMode by mutableStateOf(false)

// ------------------------------------------------------------------------------------------------
// UDBHASH Warm Minimalist Design Tokens (JavaGoat Inspired)
// ------------------------------------------------------------------------------------------------
val WarmIvoryMainBg = Color(0xFFF7F5EA)      // Main Background: #F7F5EA
val WarmCardWhite = Color(0xFFFFFFFF)        // Card Background: #FFFFFF
val WarmPrimaryYellow = Color(0xFFF4C542)    // Primary Action: #F4C542
val WarmPrimaryText = Color(0xFF121212)      // Primary Text: #121212 (Deep high-contrast black)
val WarmSecondaryText = Color(0xFF3B3B3B)    // Secondary Text: #3B3B3B (High-contrast dark grey)
val WarmBlueAccent = Color(0xFF3977D5)       // Blue Accent: #3977D5
val WarmTealAccent = Color(0xFF159C8C)       // Teal Accent: #159C8C
val WarmPurpleAccent = Color(0xFF7955C8)     // Purple Accent: #7955C8
val WarmRedAccent = Color(0xFFE45B50)        // Red Accent: #E45B50
val WarmBorder = Color(0xFFECE9DE)           // Border: #ECE9DE
val WarmSoftIvorySurface = Color(0xFFF1EFE3) // Soft secondary warm surface

// Concrete Warm Minimalist Light Palette
val LightCanvas = WarmIvoryMainBg
val LightSurface = WarmCardWhite
val LightSoftSurface = WarmSoftIvorySurface
val LightCardBorder = WarmBorder
val LightInkPrimary = WarmPrimaryText
val LightInkSecondary = Color(0xFF3D3D3D)
val LightSlateText = WarmSecondaryText
val LightMutedText = WarmSecondaryText
val LightIndigoPrimary = WarmPrimaryYellow
val LightIndigoDark = WarmPrimaryText
val LightCyanAccent = WarmTealAccent
val LightCyanBright = WarmTealAccent
val LightIndicatorInactive = Color(0xFFDEDACD)
val LightSuccessGreen = WarmTealAccent
val LightSuccessBg = Color(0xFFE9F6F4)
val LightSuccessBorder = Color(0xFFBCE5DF)
val LightWarningAmber = Color(0xFFE5A11F)
val LightWarningIcon = Color(0xFFE5A11F)
val LightWarningBg = Color(0xFFFEF8EC)
val LightWarningBorder = Color(0xFFFBE4B3)
val LightDangerRed = WarmRedAccent
val LightDangerBg = Color(0xFFFDEEEC)
val LightDangerBorder = Color(0xFFF9C8C4)

// Concrete Warm Minimalist Dark Palette (Warm Charcoal Night Mode)
val DarkCanvas = Color(0xFF1B1B18)
val DarkSurface = Color(0xFF252522)
val DarkSoftSurface = Color(0xFF30302B)
val DarkCardBorder = Color(0xFF3E3D35)
val DarkInkPrimary = Color(0xFFF7F5EA)
val DarkInkSecondary = Color(0xFFECE9DE)
val DarkSlateText = Color(0xFFA6A498)
val DarkMutedText = Color(0xFFA6A498)
val DarkIndigoPrimary = WarmPrimaryYellow
val DarkIndigoDark = Color(0xFFF7F5EA)
val DarkCyanAccent = Color(0xFF22B8A6)
val DarkCyanBright = Color(0xFF2DD4BF)
val DarkIndicatorInactive = Color(0xFF4A4940)
val DarkSuccessGreen = Color(0xFF22B8A6)
val DarkSuccessBg = Color(0xFF102824)
val DarkSuccessBorder = Color(0xFF159C8C)
val DarkWarningAmber = WarmPrimaryYellow
val DarkWarningIcon = WarmPrimaryYellow
val DarkWarningBg = Color(0xFF302408)
val DarkWarningBorder = WarmPrimaryYellow
val DarkDangerRed = Color(0xFFF0756B)
val DarkDangerBg = Color(0xFF3B1614)
val DarkDangerBorder = WarmRedAccent

// Distinct Functional Accent Colors (JavaGoat Style)
val UdbhashBlue = WarmBlueAccent
val UdbhashTeal = WarmTealAccent
val UdbhashPurple = WarmPurpleAccent
val UdbhashRed = WarmRedAccent
val UdbhashYellow = WarmPrimaryYellow
val UdbhashBorderColor = WarmBorder

// Fixed brand non-inverting tokens
val UdbhashWhiteText = Color(0xFFFFFFFF)
val UdbhashOnPrimary = WarmPrimaryText // #252525 dark readable text on #F4C542
val UdbhashOnAccentDark = Color(0xFF252525)
val UdbhashActionDanger = WarmRedAccent
val UdbhashActionSuccess = WarmTealAccent
val UdbhashBrandDark: Color
    get() = if (udbhashIsDarkMode) DarkSurface else LightSurface
val UdbhashBrandDarkLight: Color
    get() = if (udbhashIsDarkMode) DarkSoftSurface else LightSoftSurface
val UdbhashBrandDivider: Color
    get() = if (udbhashIsDarkMode) DarkCardBorder else LightCardBorder

// Dedicated UDBHASH Splash Brand Palette (Warm Minimalist)
val SplashIvoryBg = WarmIvoryMainBg
val SplashCardWhite = WarmCardWhite
val SplashGoldenAccent = WarmPrimaryYellow
val SplashTealAccent = WarmTealAccent
val SplashBlueAccent = WarmBlueAccent
val SplashPrimaryText = WarmPrimaryText
val SplashSecondaryText = WarmSecondaryText

val SplashRoyalNavy = SplashIvoryBg
val SplashRoyalNavyDeep = Color(0xFFEFEBD9)
val SplashElectricIndigo = SplashGoldenAccent
val SplashModernTeal = SplashTealAccent
val SplashSoftWhite = SplashIvoryBg
val SplashPureWhite = SplashCardWhite
val SplashLightIndigo = SplashGoldenAccent
val SplashLogoCore = SplashCardWhite

// Dynamic semantic surface/ink tokens matching current theme mode
val UdbhashCanvas: Color
    get() = if (udbhashIsDarkMode) DarkCanvas else LightCanvas
val UdbhashPureWhite: Color
    get() = if (udbhashIsDarkMode) DarkSurface else LightSurface
val UdbhashSoftSurface: Color
    get() = if (udbhashIsDarkMode) DarkSoftSurface else LightSoftSurface
val UdbhashCardBorder: Color
    get() = if (udbhashIsDarkMode) DarkCardBorder else LightCardBorder
val UdbhashNavy: Color
    get() = if (udbhashIsDarkMode) DarkInkPrimary else LightInkPrimary
val UdbhashNavyLight: Color
    get() = if (udbhashIsDarkMode) DarkInkSecondary else LightInkSecondary
val UdbhashRoyalBlue: Color
    get() = if (udbhashIsDarkMode) DarkIndigoPrimary else LightIndigoPrimary
val UdbhashRoyalBlueDark: Color
    get() = if (udbhashIsDarkMode) DarkIndigoDark else LightIndigoDark
val UdbhashCyan: Color
    get() = if (udbhashIsDarkMode) DarkCyanAccent else LightCyanAccent
val UdbhashCyanBright: Color
    get() = if (udbhashIsDarkMode) DarkCyanBright else LightCyanBright
val UdbhashAmber: Color
    get() = if (udbhashIsDarkMode) DarkWarningAmber else LightWarningIcon
val UdbhashIndicatorInactive: Color
    get() = if (udbhashIsDarkMode) DarkIndicatorInactive else LightIndicatorInactive
val UdbhashSlateText: Color
    get() = if (udbhashIsDarkMode) DarkSlateText else LightSlateText
val UdbhashMutedText: Color
    get() = if (udbhashIsDarkMode) DarkMutedText else LightMutedText
val UdbhashSuccessGreen: Color
    get() = if (udbhashIsDarkMode) DarkSuccessGreen else LightSuccessGreen
val UdbhashSuccessBg: Color
    get() = if (udbhashIsDarkMode) DarkSuccessBg else LightSuccessBg
val UdbhashSuccessBorder: Color
    get() = if (udbhashIsDarkMode) DarkSuccessBorder else LightSuccessBorder
val UdbhashWarningAmber: Color
    get() = if (udbhashIsDarkMode) DarkWarningAmber else LightWarningAmber
val UdbhashWarningBg: Color
    get() = if (udbhashIsDarkMode) DarkWarningBg else LightWarningBg
val UdbhashWarningBorder: Color
    get() = if (udbhashIsDarkMode) DarkWarningBorder else LightWarningBorder
val UdbhashDangerRed: Color
    get() = if (udbhashIsDarkMode) DarkDangerRed else LightDangerRed
val UdbhashDangerBg: Color
    get() = if (udbhashIsDarkMode) DarkDangerBg else LightDangerBg
val UdbhashDangerBorder: Color
    get() = if (udbhashIsDarkMode) DarkDangerBorder else LightDangerBorder

