package com.example.ui.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.branding.LocalAppBranding
import com.example.ui.branding.UdbhashBrandImage
import com.example.ui.theme.ActiveThemeStatusBadge
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.LanguageTogglePill
import com.example.ui.theme.ThemeTogglePill
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashIndicatorInactive
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr
import kotlin.math.abs
import kotlinx.coroutines.launch

@Immutable
data class OnboardingPage(
    @StringRes val tagRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @DrawableRes val imageRes: Int
)

private val udbhashOnboardingPages = listOf(
    OnboardingPage(
        tagRes = R.string.onboarding_page_1_tag,
        titleRes = R.string.onboarding_page_1_title,
        descriptionRes = R.string.onboarding_page_1_desc,
        imageRes = R.drawable.img_onboarding_smart_learning
    ),
    OnboardingPage(
        tagRes = R.string.onboarding_page_2_tag,
        titleRes = R.string.onboarding_page_2_title,
        descriptionRes = R.string.onboarding_page_2_desc,
        imageRes = R.drawable.img_onboarding_communication
    ),
    OnboardingPage(
        tagRes = R.string.onboarding_page_3_tag,
        titleRes = R.string.onboarding_page_3_title,
        descriptionRes = R.string.onboarding_page_3_desc,
        imageRes = R.drawable.img_onboarding_management
    )
)

@Composable
fun OnboardingScreen(
    onOnboardingCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = udbhashOnboardingPages
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OnboardingTopBar(
                showSkip = !isLastPage,
                onSkipClick = onOnboardingCompleted
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("onboarding_pager"),
                beyondViewportPageCount = 1
            ) { pageIndex ->
                OnboardingPageContent(
                    page = pages[pageIndex],
                    pageIndex = pageIndex,
                    pagerState = pagerState
                )
            }

            OnboardingBottomControls(
                pageCount = pages.size,
                currentPage = pagerState.currentPage,
                isLastPage = isLastPage,
                onIndicatorClick = { targetPage ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(
                            page = targetPage,
                            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                        )
                    }
                },
                onNextClick = {
                    coroutineScope.launch {
                        val nextPage = (pagerState.currentPage + 1).coerceAtMost(pages.lastIndex)
                        pagerState.animateScrollToPage(
                            page = nextPage,
                            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                        )
                    }
                },
                onGetStartedClick = onOnboardingCompleted
            )
        }
    }
}

@Composable
private fun OnboardingTopBar(
    showSkip: Boolean,
    onSkipClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val branding = LocalAppBranding.current
            val bengali = com.example.ui.theme.isBengali()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    shadowElevation = 2.dp
                ) {
                    UdbhashBrandImage(
                        imageSource = branding.logoImageSource,
                        fallbackRes = R.drawable.udbhash_app_icon_1796696575306,
                        contentDescription = localizedString(id = R.string.onboarding_logo_desc),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                }

                Column {
                    Text(
                        text = branding.resolvedAppName(bengali),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = UdbhashNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = branding.resolvedSchoolName(bengali),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.2.sp,
                        color = UdbhashAccentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showSkip,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150))
            ) {
                TextButton(
                    onClick = onSkipClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_skip_button"),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = UdbhashSlateText
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = localizedString(id = R.string.onboarding_skip),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemeTogglePill(testTag = "onboarding_theme_toggle")
            LanguageTogglePill(testTag = "onboarding_language_toggle")
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    pageIndex: Int,
    pagerState: PagerState
) {
    val pageOffset = abs(
        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
    ).coerceIn(0f, 1f)

    val titleText = localizedString(id = page.titleRes)
    val descriptionText = localizedString(id = page.descriptionRes)
    val tagText = localizedString(id = page.tagRes)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val isUltraCompactHeight = maxHeight < 320.dp
        val isCompactHeight = maxHeight < 430.dp
        val isLargeScreen = maxWidth >= 460.dp && maxHeight >= 560.dp
        val illustrationMaxHeight = when {
            isUltraCompactHeight -> (maxHeight * 0.40f).coerceAtLeast(96.dp)
            isCompactHeight -> 175.dp
            isLargeScreen -> 295.dp
            else -> 240.dp
        }
        val titleSize = when {
            isUltraCompactHeight -> 19.sp
            isCompactHeight -> 21.sp
            isLargeScreen -> 27.sp
            else -> 24.sp
        }
        val titleLineHeight = when {
            isUltraCompactHeight -> 26.sp
            isCompactHeight -> 29.sp
            isLargeScreen -> 37.sp
            else -> 33.sp
        }
        val descSize = when {
            isUltraCompactHeight -> 13.sp
            isCompactHeight -> 14.sp
            else -> 16.sp
        }
        val descLineHeight = when {
            isUltraCompactHeight -> 19.sp
            isCompactHeight -> 22.sp
            else -> 25.sp
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = if (isCompactHeight) 4.dp else 12.dp)
                .graphicsLayer {
                    val scale = 1f - (pageOffset * 0.06f)
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - (pageOffset * 0.35f)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .heightIn(min = 96.dp, max = illustrationMaxHeight)
                    .aspectRatio(4f / 3f, matchHeightConstraintsFirst = true),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(if (isUltraCompactHeight) 16.dp else 20.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(
                        width = 1.dp,
                        color = UdbhashCardBorder
                    ),
                    shadowElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isUltraCompactHeight) 10.dp else 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val customHeroImage = LocalAppBranding.current.heroImages.getOrNull(pageIndex)?.imageSource.orEmpty()
                        UdbhashBrandImage(
                            imageSource = customHeroImage,
                            fallbackRes = page.imageRes,
                            contentDescription = titleText,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(if (isUltraCompactHeight) 14.dp else 18.dp)),
                            contentScale = if (customHeroImage.isNotBlank()) ContentScale.Crop else ContentScale.Fit
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isUltraCompactHeight) 10.dp else if (isCompactHeight) 16.dp else 26.dp))

            Surface(
                shape = CircleShape,
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashAccentInk.copy(alpha = 0.30f))
            ) {
                Text(
                    text = tagText,
                    fontFamily = BrandDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp,
                    color = UdbhashAccentInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = if (isUltraCompactHeight) 4.dp else 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(if (isUltraCompactHeight) 6.dp else if (isCompactHeight) 10.dp else 14.dp))

            Text(
                text = titleText,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = titleSize,
                lineHeight = titleLineHeight,
                color = UdbhashNavy,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .testTag("onboarding_title_$pageIndex")
            )

            Spacer(modifier = Modifier.height(if (isUltraCompactHeight) 4.dp else if (isCompactHeight) 8.dp else 12.dp))

            Text(
                text = descriptionText,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = descSize,
                lineHeight = descLineHeight,
                color = UdbhashSlateText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .testTag("onboarding_description_$pageIndex")
            )
        }
    }
}

@Composable
private fun OnboardingBottomControls(
    pageCount: Int,
    currentPage: Int,
    isLastPage: Boolean,
    onIndicatorClick: (Int) -> Unit,
    onNextClick: () -> Unit,
    onGetStartedClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.testTag("onboarding_indicators")
        ) {
            repeat(pageCount) { index ->
                val isSelected = index == currentPage
                val indicatorWidth by animateDpAsState(
                    targetValue = if (isSelected) 28.dp else 8.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "indicator_width"
                )
                val indicatorColor by animateColorAsState(
                    targetValue = if (isSelected) UdbhashRoyalBlue else UdbhashIndicatorInactive,
                    animationSpec = tween(durationMillis = 220),
                    label = "indicator_color"
                )
                val pageDesc = localizedString(
                    id = R.string.onboarding_page_indicator_desc,
                    index + 1,
                    pageCount
                )

                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onIndicatorClick(index) }
                        )
                        .semantics { contentDescription = pageDesc }
                        .testTag("onboarding_indicator_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(indicatorColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
            targetState = isLastPage,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                    .togetherWith(fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(150)))
            },
            label = "onboarding_cta_transition"
        ) { finalPage ->
            if (finalPage) {
                Button(
                    onClick = onGetStartedClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_get_started_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 1.dp
                    )
                ) {
                    Text(
                        text = localizedString(id = R.string.onboarding_get_started),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashOnPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = UdbhashOnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Button(
                    onClick = onNextClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Text(
                        text = localizedString(id = R.string.onboarding_next),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashOnPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = UdbhashOnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
