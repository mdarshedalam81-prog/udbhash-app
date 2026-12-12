package com.example.ui.splash

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.SplashElectricIndigo
import com.example.ui.theme.SplashLightIndigo
import com.example.ui.theme.SplashLogoCore
import com.example.ui.theme.SplashModernTeal
import com.example.ui.theme.SplashPureWhite
import com.example.ui.theme.SplashRoyalNavy
import com.example.ui.theme.SplashRoyalNavyDeep
import com.example.ui.theme.SplashSoftWhite
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val EditorialEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestOnFinished by rememberUpdatedState(onSplashFinished)
    var hasDispatchedFinish by remember { mutableStateOf(false) }

    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    if (!view.isInEditMode) {
        DisposableEffect(view, isDarkTheme) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = !isDarkTheme
                controller?.isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
    }

    val backgroundProgress = remember { Animatable(0f) }
    val ambientLightProgress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.91f) }
    val brandTitleAlpha = remember { Animatable(0f) }
    val brandTitleSlide = remember { Animatable(12f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineSlide = remember { Animatable(8f) }
    val progressBarFill = remember { Animatable(0f) }
    val contentExitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        withTimeoutOrNull(2650L) {
            coroutineScope {
                // 1. Background Indigo depth & subtle geometric rings fade in smoothly
                launch {
                    backgroundProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                    )
                }
                // 2. Subtle ambient radial illumination blooms behind central emblem
                launch {
                    delay(110L)
                    ambientLightProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 620, easing = EditorialEaseOut)
                    )
                }
                // 3. Central logo gently fades in with a very subtle scale transition
                launch {
                    delay(180L)
                    launch {
                        logoAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 560, easing = EditorialEaseOut)
                        )
                    }
                    launch {
                        logoScale.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 640, easing = EditorialEaseOut)
                        )
                    }
                }
                // 4. Dual-script brand name lockup ("উদ্ভাস" & "UDBHASH") reveals smoothly
                launch {
                    delay(460L)
                    launch {
                        brandTitleAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 480, easing = EditorialEaseOut)
                        )
                    }
                    launch {
                        brandTitleSlide.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 520, easing = EditorialEaseOut)
                        )
                    }
                }
                // 5. Tagline appears softly
                launch {
                    delay(690L)
                    launch {
                        taglineAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 460, easing = EditorialEaseOut)
                        )
                    }
                    launch {
                        taglineSlide.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(durationMillis = 480, easing = EditorialEaseOut)
                        )
                    }
                }
                // Lightweight architectural progress bar glide
                launch {
                    delay(340L)
                    progressBarFill.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 1480, easing = LinearOutSlowInEasing)
                    )
                }
            }
            // Brief editorial hold before seamless handoff
            delay(180L)
            contentExitAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
        }
        if (!hasDispatchedFinish) {
            hasDispatchedFinish = true
            latestOnFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SplashRoyalNavy)
            .testTag("splash_screen")
    ) {
        // Layered Royal Navy -> Electric Indigo atmospheric gradient, ambient light, and subtle geometry
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bgAlpha = backgroundProgress.value
            val glowAlpha = ambientLightProgress.value
            val width = size.width
            val height = size.height
            val centerX = width * 0.5f
            val focalY = height * 0.43f
            val minDim = size.minDimension

            // 1. Deep Royal Navy to subtle Indigo-Navy vertical foundation
            if (bgAlpha > 0f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to SplashRoyalNavy,
                            0.42f to SplashRoyalNavy.copy(alpha = 1f),
                            1.0f to SplashRoyalNavyDeep
                        )
                    ),
                    alpha = bgAlpha
                )

                // Soft upper-horizon Electric Indigo atmospheric wash
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashElectricIndigo.copy(alpha = 0.24f * bgAlpha),
                            SplashElectricIndigo.copy(alpha = 0.08f * bgAlpha),
                            Color.Transparent
                        ),
                        center = Offset(centerX, height * 0.16f),
                        radius = minDim * 0.92f
                    ),
                    radius = minDim * 0.92f,
                    center = Offset(centerX, height * 0.16f)
                )
            }

            // 2. Subtle ambient light behind the central brand mark
            if (glowAlpha > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashLightIndigo.copy(alpha = 0.20f * glowAlpha),
                            SplashElectricIndigo.copy(alpha = 0.15f * glowAlpha),
                            Color.Transparent
                        ),
                        center = Offset(centerX, focalY),
                        radius = minDim * 0.54f
                    ),
                    radius = minDim * 0.54f,
                    center = Offset(centerX, focalY)
                )

                // Subtle secondary Teal ambient whisper echoing the brand mark's cyan wing
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashModernTeal.copy(alpha = 0.12f * glowAlpha),
                            Color.Transparent
                        ),
                        center = Offset(centerX - minDim * 0.12f, focalY + minDim * 0.06f),
                        radius = minDim * 0.40f
                    ),
                    radius = minDim * 0.40f,
                    center = Offset(centerX - minDim * 0.12f, focalY + minDim * 0.06f)
                )
            }

            // 3. Minimal abstract orbital geometric details (lightweight, hairline precision)
            val lineAlpha = bgAlpha * 0.10f
            if (lineAlpha > 0.002f) {
                val innerOrbitRadius = minDim * 0.30f
                val outerOrbitRadius = minDim * 0.45f

                drawCircle(
                    color = SplashLightIndigo.copy(alpha = lineAlpha),
                    radius = innerOrbitRadius,
                    center = Offset(centerX, focalY),
                    style = Stroke(width = 1.dp.toPx())
                )

                drawCircle(
                    color = SplashModernTeal.copy(alpha = lineAlpha * 0.72f),
                    radius = outerOrbitRadius,
                    center = Offset(centerX, focalY),
                    style = Stroke(width = 0.8.dp.toPx())
                )

                // Tilted hairline ellipse echoing the UDBHASH orbital ring
                rotate(degrees = -22f, pivot = Offset(centerX, focalY)) {
                    val ovalWidth = minDim * 0.78f
                    val ovalHeight = minDim * 0.28f
                    drawOval(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                SplashLightIndigo.copy(alpha = lineAlpha * 1.15f),
                                SplashModernTeal.copy(alpha = lineAlpha * 0.9f),
                                Color.Transparent
                            ),
                            startX = centerX - ovalWidth * 0.5f,
                            endX = centerX + ovalWidth * 0.5f
                        ),
                        topLeft = Offset(centerX - ovalWidth * 0.5f, focalY - ovalHeight * 0.5f),
                        size = Size(ovalWidth, ovalHeight),
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                }
            }
        }

        // Foreground responsive edge-to-edge layout inside safe drawing insets
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .graphicsLayer { alpha = contentExitAlpha.value }
        ) {
            val isUltraCompactHeight = maxHeight < 500.dp
            val isCompactHeight = maxHeight < 640.dp
            val isExpandedWidth = maxWidth >= 600.dp

            val emblemSize = when {
                isUltraCompactHeight -> 86.dp
                isExpandedWidth -> 136.dp
                isCompactHeight -> 104.dp
                else -> 122.dp
            }
            val emblemCorner = when {
                isUltraCompactHeight -> 22.dp
                isExpandedWidth -> 34.dp
                isCompactHeight -> 26.dp
                else -> 30.dp
            }
            val bengaliTitleSize = when {
                isUltraCompactHeight -> 32.sp
                isExpandedWidth -> 48.sp
                isCompactHeight -> 36.sp
                else -> 42.sp
            }
            val englishTitleSize = when {
                isExpandedWidth -> 15.sp
                isCompactHeight -> 13.sp
                else -> 14.sp
            }
            val taglineSize = when {
                isExpandedWidth -> 17.sp
                isCompactHeight -> 14.sp
                else -> 15.sp
            }

            // Centered Brand Lockup
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 32.dp)
                    .padding(bottom = if (isCompactHeight) 24.dp else 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Central Brand Mark with subtle illumination halo & crisp hairline border
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = logoAlpha.value
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                        }
                ) {
                    // Subtle soft illumination aura tightly hugging the emblem
                    Box(
                        modifier = Modifier
                            .size(emblemSize + 44.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        SplashLightIndigo.copy(alpha = 0.24f * ambientLightProgress.value),
                                        SplashModernTeal.copy(alpha = 0.12f * ambientLightProgress.value),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Surface(
                        modifier = Modifier
                            .size(emblemSize)
                            .testTag("splash_logo"),
                        shape = RoundedCornerShape(emblemCorner),
                        color = SplashLogoCore,
                        border = BorderStroke(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    SplashLightIndigo.copy(alpha = 0.55f),
                                    SplashPureWhite.copy(alpha = 0.18f),
                                    SplashModernTeal.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        shadowElevation = 12.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            SplashElectricIndigo.copy(alpha = 0.12f),
                                            SplashLogoCore,
                                            SplashRoyalNavyDeep.copy(alpha = 0.85f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.udbhash_launcher_foreground),
                                contentDescription = stringResource(id = R.string.onboarding_logo_desc),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(emblemCorner))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 22.dp else 30.dp))

                // Brand Title Lockup: "উদ্ভাস" + subtle accent hairline + "UDBHASH"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = brandTitleAlpha.value
                        translationY = brandTitleSlide.value.dp.toPx()
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.splash_brand_bn),
                        style = TextStyle(
                            fontFamily = BengaliFontFamily,
                            fontSize = bengaliTitleSize,
                            fontWeight = FontWeight.Bold,
                            color = SplashPureWhite,
                            letterSpacing = 1.2.sp,
                            shadow = Shadow(
                                color = SplashElectricIndigo.copy(alpha = 0.45f),
                                offset = Offset(0f, 3f),
                                blurRadius = 18f
                            )
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.testTag("splash_brand_title_bn")
                    )

                    Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 10.dp))

                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        SplashElectricIndigo,
                                        SplashLightIndigo,
                                        SplashModernTeal
                                    )
                                )
                            )
                    )

                    Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 12.dp))

                    Text(
                        text = stringResource(id = R.string.splash_brand_en),
                        fontFamily = BrandDisplayFontFamily,
                        fontSize = englishTitleSize,
                        fontWeight = FontWeight.Bold,
                        color = SplashLightIndigo,
                        letterSpacing = 7.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.testTag("splash_brand_title_en")
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 18.dp))

                // Brand Tagline: "আলোর পথে, জ্ঞানের সাথে"
                Text(
                    text = stringResource(id = R.string.splash_tagline),
                    fontFamily = BengaliFontFamily,
                    fontSize = taglineSize,
                    fontWeight = FontWeight.Medium,
                    color = SplashSoftWhite.copy(alpha = 0.88f),
                    letterSpacing = 0.4.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = taglineAlpha.value
                            translationY = taglineSlide.value.dp.toPx()
                        }
                        .testTag("splash_tagline")
                )
            }

            // Minimal architectural progress hairline anchored cleanly inside safe bottom inset
            if (!isUltraCompactHeight) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (isCompactHeight) 24.dp else 36.dp)
                        .graphicsLayer { alpha = brandTitleAlpha.value }
                        .width(68.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SplashPureWhite.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = progressBarFill.value.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        SplashElectricIndigo,
                                        SplashLightIndigo,
                                        SplashModernTeal
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}
