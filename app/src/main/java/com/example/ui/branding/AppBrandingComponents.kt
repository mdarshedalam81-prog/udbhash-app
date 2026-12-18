package com.example.ui.branding

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppBrandingConfig
import com.example.model.HeroSlideItem
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashIndicatorInactive
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessBorder
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import com.example.ui.theme.udbhashIsDarkMode

val LocalAppBranding = compositionLocalOf { AppBrandingConfig.DEFAULT }

private fun decodeDataImageBitmap(dataUrl: String): ImageBitmap? {
    if (!dataUrl.startsWith("data:image/", ignoreCase = true)) return null
    val base64Marker = ";base64,"
    val idx = dataUrl.indexOf(base64Marker, ignoreCase = true)
    if (idx < 0) return null
    val encoded = dataUrl.substring(idx + base64Marker.length)
    return runCatching {
        val bytes = Base64.decode(encoded, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

@Composable
fun UdbhashBrandImage(
    imageSource: String,
    @DrawableRes fallbackRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val trimmed = imageSource.trim()
    val embeddedBitmap = remember(trimmed) { decodeDataImageBitmap(trimmed) }

    when {
        embeddedBitmap != null -> {
            Image(
                bitmap = embeddedBitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        trimmed.startsWith("https://", ignoreCase = true) -> {
            val fallbackPainter = painterResource(id = fallbackRes)
            AsyncImage(
                model = trimmed,
                contentDescription = contentDescription,
                placeholder = fallbackPainter,
                error = fallbackPainter,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = fallbackRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}

@Composable
fun DynamicHeroBannerSection(
    branding: AppBrandingConfig = LocalAppBranding.current,
    modifier: Modifier = Modifier
) {
    val slides = branding.heroImages
    if (slides.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val bengali = isBengali()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dynamic_hero_banner_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { index ->
            val slide = slides[index]
            val slideTitle = slide.localizedTitle(bengali)
            val slideSubtitle = slide.localizedSubtitle(bengali)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .testTag("hero_banner_slide_$index"),
                shape = RoundedCornerShape(22.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    UdbhashBrandImage(
                        imageSource = slide.imageSource,
                        fallbackRes = R.drawable.img_onboarding_smart_learning,
                        contentDescription = slideTitle.ifBlank { branding.resolvedSchoolName(bengali) },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (slideTitle.isNotBlank() || slideSubtitle.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.42f to Color(0x280B1220),
                                            1.0f to Color(0xD90B1220)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (slideTitle.isNotBlank()) {
                                Text(
                                    text = slideTitle,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = UdbhashWhiteText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (slideSubtitle.isNotBlank()) {
                                Text(
                                    text = slideSubtitle,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    color = UdbhashWhiteText.copy(alpha = 0.90f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (slides.size > 1) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xAA0B1220)
                        ) {
                            Text(
                                text = "${index + 1}/${slides.size}",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = UdbhashWhiteText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        if (slides.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .width(if (selected) 20.dp else 7.dp)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(if (selected) UdbhashRoyalBlue else UdbhashIndicatorInactive)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAppBrandingEditorCard(
    actorProfile: SchoolUserProfile,
    viewModel: AppBrandingViewModel,
    modifier: Modifier = Modifier
) {
    if (actorProfile.resolvedRole != UserRole.ADMIN) return

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.pickLogoFromGallery(uri)
        }
    }

    val heroPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.pickHeroImageFromGallery(uri)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_branding_editor_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = UdbhashRoyalBlue.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = if (udbhashIsDarkMode) UdbhashCyanBright else UdbhashRoyalBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("অ্যাপ ও স্কুল ব্র্যান্ডিং ম্যানেজার", "App & School Branding Manager"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "অ্যাপের নাম, স্কুলের নাম, লোগো ও হিরো ব্যানার এখান থেকে এড, এডিট ও ডিলেট করুন (ফ্রি ক্লাউড সিঙ্ক)।",
                            "Add, edit & delete app name, school name, logo & hero banners live across devices (Free sync)."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }

            // Live Mini Preview Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        UdbhashBrandImage(
                            imageSource = uiState.logoImageSourceInput,
                            fallbackRes = R.drawable.udbhash_app_icon_1796696575306,
                            contentDescription = tr("লোগো প্রিভিউ", "Logo preview"),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBengali()) {
                                uiState.appNameBnInput.ifBlank { AppBrandingConfig.DEFAULT_APP_NAME_BN }
                            } else {
                                uiState.appNameEnInput.ifBlank { AppBrandingConfig.DEFAULT_APP_NAME_EN }
                            },
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBengali()) {
                                uiState.schoolNameBnInput.ifBlank { AppBrandingConfig.DEFAULT_SCHOOL_NAME_BN }
                            } else {
                                uiState.schoolNameEnInput.ifBlank { AppBrandingConfig.DEFAULT_SCHOOL_NAME_EN }
                            },
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = UdbhashAccentInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // App & School Names
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.appNameBnInput,
                    onValueChange = viewModel::onAppNameBnChange,
                    label = { Text(tr("অ্যাপের নাম (বাংলা)", "App Name (BN)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("branding_app_name_bn_input")
                )
                OutlinedTextField(
                    value = uiState.appNameEnInput,
                    onValueChange = viewModel::onAppNameEnChange,
                    label = { Text(tr("অ্যাপের নাম (EN)", "App Name (EN)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("branding_app_name_en_input")
                )
            }

            OutlinedTextField(
                value = uiState.schoolNameBnInput,
                onValueChange = viewModel::onSchoolNameBnChange,
                label = { Text(tr("বিদ্যালয়ের নাম (বাংলা)", "School Name (Bengali)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                singleLine = true,
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("branding_school_name_bn_input")
            )

            OutlinedTextField(
                value = uiState.schoolNameEnInput,
                onValueChange = viewModel::onSchoolNameEnChange,
                label = { Text(tr("বিদ্যালয়ের নাম (English)", "School Name (English)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                singleLine = true,
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("branding_school_name_en_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.taglineBnInput,
                    onValueChange = viewModel::onTaglineBnChange,
                    label = { Text(tr("ট্যাগলাইন (বাংলা)", "Tagline (BN)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = uiState.taglineEnInput,
                    onValueChange = viewModel::onTaglineEnChange,
                    label = { Text(tr("ট্যাগলাইন (EN)", "Tagline (EN)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = UdbhashCardBorder)

            // Logo Editor Section
            Text(
                text = tr("স্কুল / অ্যাপ লোগো", "School / App Logo"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UdbhashNavy
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        logoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !uiState.isProcessingLogo && !uiState.isSaving,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UdbhashRoyalBlue),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("branding_pick_logo_button")
                ) {
                    if (uiState.isProcessingLogo) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = UdbhashRoyalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("গ্যালারি থেকে লোগো", "Pick Logo"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }

                if (uiState.logoImageSourceInput.isNotBlank()) {
                    OutlinedButton(
                        onClick = viewModel::deleteLogo,
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashActionDanger),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("branding_delete_logo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = tr("লোগো মুছুন", "Delete logo"),
                            tint = UdbhashActionDanger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tr("লোগো মুছুন", "Delete"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UdbhashActionDanger
                        )
                    }
                }
            }

            if (uiState.logoImageSourceInput.startsWith("data:image/")) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashSuccessBg,
                    border = BorderStroke(1.dp, UdbhashSuccessBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr(
                                "গ্যালারি থেকে কমপ্রেসড লোগো সংযুক্ত আছে।",
                                "Compressed gallery logo attached."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashSuccessGreen
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = uiState.logoImageSourceInput,
                    onValueChange = viewModel::onLogoUrlInputChange,
                    label = { Text(tr("অথবা লোগো HTTPS লিংক দিন (ঐচ্ছিক)", "Or paste Logo HTTPS URL (Optional)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                    placeholder = { Text("https://.../logo.png", fontSize = 12.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("branding_logo_url_input")
                )
            }

            HorizontalDivider(color = UdbhashCardBorder)

            // Hero Section Manager Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(
                            "হিরো সেকশন ব্যানার (${uiState.heroSlidesDraft.size}/${AppBrandingConfig.MAX_HERO_SLIDES})",
                            "Hero Section Banners (${uiState.heroSlidesDraft.size}/${AppBrandingConfig.MAX_HERO_SLIDES})"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "ড্যাশবোর্ডের শুরুতে দেখানোর জন্য ছবি যোগ, এডিট ও ডিলেট করুন।",
                            "Add, edit, reorder, or delete hero photos shown on dashboards."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.5.sp,
                        color = UdbhashSlateText
                    )
                }

                Button(
                    onClick = viewModel::startAddHeroSlide,
                    enabled = !uiState.isSaving && uiState.heroSlidesDraft.size < AppBrandingConfig.MAX_HERO_SLIDES,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("branding_add_hero_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("ছবি যোগ", "Add Hero"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            if (uiState.heroSlidesDraft.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Text(
                        text = tr(
                            "এখনো কোনো হিরো ছবি যোগ করা হয়নি। উপরে 'ছবি যোগ' বাটনে চাপ দিয়ে বিদ্যালয়ের ক্যাম্পাস বা ইভেন্ট ব্যানার যোগ করুন।",
                            "No hero images added yet. Tap 'Add Hero' above to showcase campus or event banners."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashSlateText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.heroSlidesDraft.forEachIndexed { index, slide ->
                        HeroSlideAdminRow(
                            index = index,
                            total = uiState.heroSlidesDraft.size,
                            slide = slide,
                            onMoveUp = { viewModel.moveHeroSlideUp(index) },
                            onMoveDown = { viewModel.moveHeroSlideDown(index) },
                            onEdit = { viewModel.startEditHeroSlide(slide) },
                            onDelete = { viewModel.deleteHeroSlide(slide.id) }
                        )
                    }
                }
            }

            // Status / Error Banner
            AnimatedVisibility(visible = uiState.errorMessage != null) {
                uiState.errorMessage?.let { err ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashDangerBg,
                        border = BorderStroke(1.dp, UdbhashDangerBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = UdbhashDangerRed, modifier = Modifier.size(18.dp))
                            Text(text = err, fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashDangerRed)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = uiState.statusMessage != null) {
                uiState.statusMessage?.let { msg ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashSuccessBg,
                        border = BorderStroke(1.dp, UdbhashSuccessBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(18.dp))
                            Text(text = msg, fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashSuccessGreen)
                        }
                    }
                }
            }

            // Save & Reset Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = viewModel::saveAllBranding,
                    enabled = !uiState.isSaving && !uiState.isProcessingLogo,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("branding_save_publish_button")
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = UdbhashOnPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("সেভ ও প্রকাশ করুন", "Save & Publish"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    enabled = !uiState.isSaving,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("branding_reset_default_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = tr("ডিফল্ট রিসেট", "Reset default"), tint = UdbhashNavy, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tr("ডিফল্ট", "Reset"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }
    }

    // Hero Slide Add/Edit Dialog
    if (uiState.heroEditor.isVisible) {
        val editor = uiState.heroEditor
        AlertDialog(
            onDismissRequest = { if (!editor.isProcessingImage) viewModel.cancelHeroSlideEdit() },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = if (editor.isEditMode) {
                        tr("হিরো ছবি ও তথ্য এডিট করুন", "Edit Hero Banner")
                    } else {
                        tr("নতুন হিরো ছবি যোগ করুন", "Add Hero Banner")
                    },
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = UdbhashNavy
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            UdbhashBrandImage(
                                imageSource = editor.imageSource,
                                fallbackRes = R.drawable.img_onboarding_smart_learning,
                                contentDescription = tr("হিরো ছবি প্রিভিউ", "Hero image preview"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (editor.isProcessingImage) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x880B1220)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = UdbhashWhiteText)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                heroPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !editor.isProcessingImage,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, UdbhashRoyalBlue),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hero_editor_pick_image_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = UdbhashRoyalBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr("গ্যালারি থেকে ছবি বাছুন", "Pick From Gallery"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                        }
                        if (editor.imageSource.isNotBlank()) {
                            IconButton(
                                onClick = viewModel::clearHeroEditorImage,
                                modifier = Modifier.testTag("hero_editor_clear_image_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("ছবি সরান", "Clear image"), tint = UdbhashActionDanger)
                            }
                        }
                    }

                    if (!editor.imageSource.startsWith("data:image/")) {
                        OutlinedTextField(
                            value = editor.imageSource,
                            onValueChange = viewModel::onHeroImageSourceChange,
                            label = { Text(tr("অথবা ছবির HTTPS লিংক দিন", "Or HTTPS Image URL"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                            placeholder = { Text("https://.../hero.jpg", fontSize = 12.sp) },
                            singleLine = true,
                            textStyle = udbhashInputTextStyle(),
                            colors = udbhashInputColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hero_editor_url_input")
                        )
                    }

                    OutlinedTextField(
                        value = editor.titleBn,
                        onValueChange = viewModel::onHeroTitleBnChange,
                        label = { Text(tr("শিরোনাম (বাংলা)", "Title (Bengali)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hero_editor_title_bn_input")
                    )

                    OutlinedTextField(
                        value = editor.titleEn,
                        onValueChange = viewModel::onHeroTitleEnChange,
                        label = { Text(tr("শিরোনাম (English)", "Title (English)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        singleLine = true,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hero_editor_title_en_input")
                    )

                    OutlinedTextField(
                        value = editor.subtitleBn,
                        onValueChange = viewModel::onHeroSubtitleBnChange,
                        label = { Text(tr("উপশিরোনাম (বাংলা)", "Subtitle (Bengali)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        maxLines = 2,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editor.subtitleEn,
                        onValueChange = viewModel::onHeroSubtitleEnChange,
                        label = { Text(tr("উপশিরোনাম (English)", "Subtitle (English)"), fontFamily = BengaliFontFamily, fontSize = 12.5.sp) },
                        maxLines = 2,
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    editor.errorMessage?.let { err ->
                        Text(
                            text = err,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashDangerRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::saveHeroSlideDraft,
                    enabled = !editor.isProcessingImage,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("hero_editor_save_button")
                ) {
                    Text(
                        text = if (editor.isEditMode) tr("আপডেট করুন", "Update Slide") else tr("যোগ করুন", "Add Slide"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::cancelHeroSlideEdit,
                    enabled = !editor.isProcessingImage,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
                }
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            containerColor = UdbhashPureWhite,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = tr("ডিফল্ট ব্র্যান্ডিং ফেরাবেন?", "Reset Branding to Default?"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
            },
            text = {
                Text(
                    text = tr(
                        "এতে কাস্টম লোগো, হিরো ছবি এবং পরিবর্তিত নাম মুছে গিয়ে অ্যাপটি মূল উদ্ভাস ডিফল্ট ব্র্যান্ডিং-এ ফিরে যাবে।",
                        "This removes custom logo, hero banners, and edited names and restores the built-in UDBHASH defaults."
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.5.sp,
                    color = UdbhashSlateText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        viewModel.resetAllToDefaults()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashActionDanger,
                        contentColor = UdbhashWhiteText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(tr("হ্যাঁ, রিসেট করুন", "Yes, Reset"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirmDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(tr("না, থাকুক", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
                }
            }
        )
    }
}

@Composable
private fun HeroSlideAdminRow(
    index: Int,
    total: Int,
    slide: HeroSlideItem,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val title = slide.localizedTitle(isBengali()).ifBlank { tr("হিরো ব্যানার #${index + 1}", "Hero Banner #${index + 1}") }
    val subtitle = slide.localizedSubtitle(isBengali())

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_admin_row_$index"),
        shape = RoundedCornerShape(12.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .width(72.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                UdbhashBrandImage(
                    imageSource = slide.imageSource,
                    fallbackRes = R.drawable.img_onboarding_smart_learning,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.5.sp,
                        color = UdbhashSlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (total > 1) {
                if (index > 0) {
                    IconButton(onClick = onMoveUp) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = tr("উপরে নিন", "Move up"),
                            tint = UdbhashNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (index < total - 1) {
                    IconButton(onClick = onMoveDown) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = tr("নিচে নিন", "Move down"),
                            tint = UdbhashNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("hero_slide_edit_$index")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = tr("এডিট", "Edit"),
                    tint = UdbhashRoyalBlue,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("hero_slide_delete_$index")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = tr("ডিলেট", "Delete"),
                    tint = UdbhashActionDanger,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
