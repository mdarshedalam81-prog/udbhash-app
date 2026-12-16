package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Global Compose snapshot-backed theme polarity updated synchronously by MyApplicationTheme.
internal var udbhashIsDarkMode by mutableStateOf(false)

// ------------------------------------------------------------------------------------------------
// UDBHASH Premium Smart Dashboard Design Tokens (#F8FAFC, #FFFFFF, #172554, #4F46E5)
// ------------------------------------------------------------------------------------------------
val UdbhashMainBg = Color(0xFFF8FAFC)        // Main content background: #F8FAFC
val UdbhashCardWhite = Color(0xFFFFFFFF)     // All dashboard cards: Pure White #FFFFFF
val UdbhashPrimary = Color(0xFF172554)       // Primary color: #172554
val UdbhashPrimaryAccent = Color(0xFF4F46E5) // Primary accent: #4F46E5
val UdbhashSecondaryAccent = Color(0xFF0D9488) // Secondary accent: #0D9488
val UdbhashSuccess = Color(0xFF16A34A)       // Success: #16A34A
val UdbhashWarning = Color(0xFFF59E0B)       // Warning: #F59E0B
val UdbhashNotification = Color(0xFFEF4444)  // Notification: #EF4444
val UdbhashBorder = Color(0xFFE2E8F0)        // Border: #E2E8F0
val UdbhashSecondaryText = Color(0xFF64748B) // Slate 500
val UdbhashSoftSurfaceColor = Color(0xFFF1F5F9) // Slate 100
val UdbhashRolePillBg = Color(0xFFEEF2FF)     // Role pill bg #EEF2FF
val UdbhashRolePillBorder = Color(0xFFC7D2FE) // Role pill border #C7D2FE


// Legacy / compatibility aliases
val WarmIvoryMainBg = UdbhashMainBg
val WarmSidebarBg = Color(0xFFFFFFFF)
val WarmCardWhite = UdbhashCardWhite
val WarmPrimaryYellow = UdbhashWarning
val WarmPrimaryText = UdbhashPrimary
val WarmSecondaryText = UdbhashSecondaryText
val WarmBorder = UdbhashBorder
val WarmSoftIvorySurface = UdbhashSoftSurfaceColor

// Functional colorful icons palette with soft subtle icon backgrounds
val IconBlue = Color(0xFF2563EB)             // Blue: Students / Routine
val IconPurple = Color(0xFF7C3AED)           // Purple: Teachers / Admin
val IconGreen = UdbhashSuccess               // Green: Attendance / Success #16A34A
val IconOrange = Color(0xFFEA580C)           // Orange: Dashboard / Duty
val IconRed = UdbhashNotification            // Red: Notices #EF4444
val IconAmber = UdbhashWarning               // Amber: Results / Fees #F59E0B
val IconTeal = UdbhashSecondaryAccent        // Teal: Reports / Routine #0D9488

val WarmBlueAccent = IconBlue
val WarmBlueInk = Color(0xFF1E40AF)
val WarmTealAccent = IconTeal
val WarmPurpleAccent = IconPurple
val WarmRedAccent = IconRed
val WarmOrangeAccent = IconOrange
val WarmAmberAccent = IconAmber
val WarmGreenAccent = IconGreen

// Concrete Light Palette
val LightCanvas = UdbhashMainBg
val LightSurface = UdbhashCardWhite
val LightSoftSurface = UdbhashSoftSurfaceColor
val LightCardBorder = UdbhashBorder
val LightInkPrimary = UdbhashPrimary
val LightInkSecondary = UdbhashSecondaryText
val LightSlateText = UdbhashSecondaryText
val LightMutedText = Color(0xFF94A3B8)
val LightIndigoPrimary = UdbhashPrimaryAccent
val LightIndigoDark = Color(0xFF1E1B4B)
val LightCyanAccent = UdbhashSecondaryAccent
val LightCyanBright = Color(0xFF14B8A6)
val LightIndicatorInactive = Color(0xFFCBD5E1)
val LightSuccessGreen = UdbhashSuccess
val LightSuccessBg = Color(0xFFF0FDF4)
val LightSuccessBorder = Color(0xFFBBF7D0)
val LightWarningAmber = UdbhashWarning
val LightWarningIcon = UdbhashWarning
val LightWarningBg = Color(0xFFFFFBEB)
val LightWarningBorder = Color(0xFFFDE68A)
val LightDangerRed = UdbhashNotification
val LightDangerBg = Color(0xFFFEF2F2)
val LightDangerBorder = Color(0xFFFECACA)

// Concrete Dark Palette (Premium Navy + Slate Night Mode)
val DarkCanvas = Color(0xFF0B1220)        // Background: #0B1220
val DarkSurface = Color(0xFF111C2E)       // Surface/Card: #111C2E
val DarkSoftSurface = Color(0xFF1E293B)  // Elevated Surface: #1E293B
val DarkCardBorder = Color(0xFF334155)   // Divider / Border: #334155
val DarkInkPrimary = Color(0xFFF8FAFC)   // Primary Text: #F8FAFC
val DarkInkSecondary = Color(0xFFCBD5E1) // Secondary Text: #CBD5E1
val DarkSlateText = Color(0xFFCBD5E1)    // Secondary Text: #CBD5E1
val DarkMutedText = Color(0xFF94A3B8)
val DarkIndigoPrimary = Color(0xFF4F46E5)  // Primary: #4F46E5
val DarkIndigoDark = Color(0xFFE0E7FF)
val DarkCyanAccent = Color(0xFF38BDF8)   // Secondary: #38BDF8
val DarkCyanBright = Color(0xFF5EEAD4)
val DarkIndicatorInactive = Color(0xFF475569)
val DarkSuccessGreen = Color(0xFF22C55E) // Success: #22C55E
val DarkSuccessBg = Color(0xFF052E16)
val DarkSuccessBorder = Color(0xFF22C55E)
val DarkWarningAmber = Color(0xFFF59E0B) // Warning: #F59E0B
val DarkWarningIcon = Color(0xFFF59E0B)
val DarkWarningBg = Color(0xFF451A03)
val DarkWarningBorder = Color(0xFFF59E0B)
val DarkDangerRed = Color(0xFFF87171)    // Error: #F87171
val DarkDangerBg = Color(0xFF450A0A)
val DarkDangerBorder = Color(0xFFF87171)

// Distinct Functional Accent Colors
val UdbhashBlue = IconBlue
val UdbhashTeal = IconTeal
val UdbhashPurple = IconPurple
val UdbhashRed = IconRed
val UdbhashYellow = UdbhashWarning
val UdbhashOrange = IconOrange
val UdbhashAmber = IconAmber
val UdbhashGreen = IconGreen
val UdbhashBorderColor = UdbhashBorder
val UdbhashSidebarBg = Color(0xFFFFFFFF)

// Fixed brand non-inverting tokens
val UdbhashWhiteText = Color(0xFFFFFFFF)
val UdbhashOnPrimary = Color(0xFFFFFFFF) // Crisp white text on #4F46E5 Primary Accent
val UdbhashOnAccentDark = Color(0xFFFFFFFF)
val UdbhashActionDanger = UdbhashNotification
val UdbhashActionSuccess = UdbhashSuccess
val UdbhashBrandDark: Color
    get() = if (udbhashIsDarkMode) DarkSurface else UdbhashPrimary
val UdbhashBrandDarkLight: Color
    get() = if (udbhashIsDarkMode) DarkSoftSurface else Color(0xFF1E293B)
val UdbhashBrandDivider: Color
    get() = if (udbhashIsDarkMode) DarkCardBorder else Color(0xFF334155)

// Dedicated UDBHASH Splash Brand Palette
val SplashIvoryBg = UdbhashMainBg
val SplashCardWhite = UdbhashCardWhite
val SplashGoldenAccent = UdbhashPrimaryAccent
val SplashTealAccent = UdbhashSecondaryAccent
val SplashBlueAccent = IconBlue
val SplashPrimaryText = UdbhashPrimary
val SplashSecondaryText = UdbhashSecondaryText

val SplashRoyalNavy = SplashIvoryBg
val SplashRoyalNavyDeep = Color(0xFF0F172A)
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
val UdbhashInputBorder: Color
    get() = if (udbhashIsDarkMode) Color(0xFF475569) else Color(0xFFCBD5E1)
val UdbhashNavy: Color
    get() = if (udbhashIsDarkMode) DarkInkPrimary else LightInkPrimary
val UdbhashNavyLight: Color
    get() = if (udbhashIsDarkMode) DarkInkSecondary else LightInkSecondary
val UdbhashRoyalBlue: Color
    get() = if (udbhashIsDarkMode) DarkIndigoPrimary else LightIndigoPrimary
val UdbhashRoyalBlueDark: Color
    get() = if (udbhashIsDarkMode) DarkIndigoDark else LightIndigoDark
val UdbhashAccentInk: Color
    get() = if (udbhashIsDarkMode) DarkCyanBright else UdbhashPrimaryAccent
val UdbhashCyan: Color
    get() = if (udbhashIsDarkMode) DarkCyanAccent else LightCyanAccent
val UdbhashCyanBright: Color
    get() = if (udbhashIsDarkMode) DarkCyanBright else LightCyanBright
val UdbhashDynamicAmber: Color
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


