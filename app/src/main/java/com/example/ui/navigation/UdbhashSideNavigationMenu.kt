package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.branding.LocalAppBranding
import com.example.ui.branding.UdbhashBrandImage
import com.example.ui.theme.ActiveThemeStatusBadge
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.LanguageTogglePill
import com.example.ui.theme.ThemeTogglePill
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr

private object SidebarPalette {
    val WhiteBackground = Color(0xFFFFFFFF) // Sidebar background: Pure White
    val HeaderGradientTop = Color(0xFFF8FAFC)
    val CardSurface = Color(0xFFFFFFFF)     // All dashboard cards: #FFFFFF (Pure White)
    val SoftBorder = Color(0xFFE2E8F0)      // Borders: #E2E8F0
    val Divider = Color(0xFFE2E8F0)         // Borders: #E2E8F0
    val HoverSurface = Color(0xFFF1F5F9)    // Hover background: #F1F5F9
    val TextPrimary = Color(0xFF172554)     // Main text: #172554
    val TextSecondary = Color(0xFF64748B)   // Secondary text: #64748B
    val TextMuted = Color(0xFF64748B)       // Muted descriptions
    val BrandBlue = Color(0xFF2563EB)       // Blue: #2563EB
    val BrandIndigo = Color(0xFF4F46E5)     // Indigo: #4F46E5
    val SelectedItemBg = Color(0xFFEEF2FF)  // Selected menu item: soft indigo background #EEF2FF
    val SelectedItemBorder = Color(0xFFC7D2FE) // Subtle indigo border #C7D2FE
    val RolePillBg = Color(0xFFEEF2FF)
    val RolePillBorder = Color(0xFFC7D2FE)
    val RolePillText = Color(0xFF4F46E5)
    val LogoutBg = Color(0xFFFEF2F2)
    val LogoutBorder = Color(0xFFFECACA)
    val LogoutHoverBg = Color(0xFFFEE2E2)
    val LogoutAccent = Color(0xFFEF4444)    // Red: #EF4444
    val LogoutText = Color(0xFFEF4444)
}

@Composable
fun UdbhashSideNavigationDrawerSheet(
    profile: SchoolUserProfile,
    activeRole: UserRole,
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    onCloseDrawer: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)

    BoxWithConstraints(modifier = modifier) {
        val drawerWidth = if (maxWidth >= 600.dp) {
            336.dp
        } else {
            (maxWidth * 0.85f).coerceIn(288.dp, 324.dp)
        }

        ModalDrawerSheet(
            drawerShape = drawerShape,
            drawerContainerColor = SidebarPalette.WhiteBackground,
            drawerContentColor = SidebarPalette.TextPrimary,
            drawerTonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier
                .width(drawerWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 18.dp,
                    shape = drawerShape,
                    spotColor = Color(0x1E0F172A),
                    ambientColor = Color(0x140F172A)
                )
                .border(
                    width = 1.dp,
                    color = SidebarPalette.SoftBorder,
                    shape = drawerShape
                )
                .testTag("app_navigation_drawer")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SidebarPalette.WhiteBackground)
            ) {
                SidebarBrandAndProfileHeader(
                    profile = profile,
                    activeRole = activeRole,
                    onCloseDrawer = onCloseDrawer
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = SidebarPalette.Divider
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .navigationBarsPadding()
                ) {
                    val roleItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(activeRole)
                    SidebarSectionLabel(
                        title = localizedString(id = R.string.nav_section_modules),
                        accentColor = SidebarPalette.BrandBlue,
                        itemCount = roleItems.size
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    for (item in roleItems) {
                        SidebarNavigationMenuItem(
                            item = item,
                            label = localizedString(id = item.titleRes),
                            selected = currentRoute == item.route,
                            onClick = { onSelectRoute(item.route) }
                        )
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = SidebarPalette.Divider,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )

                    val commonItems = UdbhashNavigationRegistry.getCommonDrawerItems()
                    SidebarSectionLabel(
                        title = localizedString(id = R.string.nav_section_common),
                        accentColor = SidebarAccentPalette.Teal,
                        itemCount = commonItems.size
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    for (item in commonItems) {
                        SidebarNavigationMenuItem(
                            item = item,
                            label = localizedString(id = item.titleRes),
                            selected = currentRoute == item.route,
                            onClick = { onSelectRoute(item.route) }
                        )
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = SidebarPalette.Divider,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )

                    SidebarLogoutMenuItem(
                        label = localizedString(id = R.string.nav_logout),
                        onClick = onLogoutClick
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val drawerBranding = LocalAppBranding.current
                    val drawerBn = com.example.ui.theme.isBengali()
                    Text(
                        text = "${drawerBranding.resolvedSchoolName(drawerBn)} • ${drawerBranding.resolvedAppName(drawerBn)}",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SidebarPalette.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = SidebarPalette.TextMuted.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarBrandAndProfileHeader(
    profile: SchoolUserProfile,
    activeRole: UserRole,
    onCloseDrawer: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SidebarPalette.HeaderGradientTop,
                        SidebarPalette.WhiteBackground
                    )
                )
            )
            .statusBarsPadding()
            .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp)
            .testTag("sidebar_brand_header")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val headerBranding = LocalAppBranding.current
                val headerBn = com.example.ui.theme.isBengali()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(
                                elevation = 4.dp,
                                shape = RoundedCornerShape(14.dp),
                                spotColor = Color(0x1A2563EB)
                            ),
                        shape = RoundedCornerShape(14.dp),
                        color = SidebarPalette.WhiteBackground,
                        border = BorderStroke(1.dp, SidebarPalette.SoftBorder)
                    ) {
                        UdbhashBrandImage(
                            imageSource = headerBranding.logoImageSource,
                            fallbackRes = R.drawable.udbhash_app_icon_1796696575306,
                            contentDescription = localizedString(id = R.string.onboarding_logo_desc),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (headerBranding.appNameEn.equals(headerBranding.appNameBn, ignoreCase = true)) {
                                headerBranding.resolvedAppName(headerBn)
                            } else {
                                "${headerBranding.appNameEn} (${headerBranding.appNameBn})"
                            },
                            fontFamily = BrandDisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = 0.2.sp,
                            color = SidebarPalette.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = headerBranding.resolvedSchoolName(headerBn),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = SidebarPalette.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sidebar_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = tr("মেনু বন্ধ করুন", "Close navigation menu"),
                        tint = SidebarPalette.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Sleek User Profile Card on White Surface
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SidebarPalette.CardSurface,
                border = BorderStroke(1.dp, SidebarPalette.SoftBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        SidebarPalette.BrandBlue.copy(alpha = 0.16f),
                                        SidebarPalette.BrandIndigo.copy(alpha = 0.14f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = SidebarPalette.BrandBlue.copy(alpha = 0.25f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = SidebarPalette.BrandBlue,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = SidebarPalette.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SidebarPalette.RolePillBg,
                                border = BorderStroke(0.8.dp, SidebarPalette.RolePillBorder)
                            ) {
                                Text(
                                    text = tr(activeRole.titleBn, activeRole.titleEn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SidebarPalette.RolePillText,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = tr("কোড: ${profile.schoolCode}", "Code: ${profile.schoolCode}"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SidebarPalette.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Preserved Theme & Language Switchers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemeTogglePill(
                    darkSurface = false,
                    testTag = "drawer_theme_toggle"
                )
                LanguageTogglePill(
                    darkSurface = false,
                    testTag = "drawer_language_toggle"
                )
            }

            ActiveThemeStatusBadge(onDarkSurface = false)
        }
    }
}

@Composable
private fun SidebarSectionLabel(
    title: String,
    accentColor: Color,
    itemCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                letterSpacing = 0.3.sp,
                color = SidebarPalette.TextMuted
            )
        }

        Surface(
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.10f)
        ) {
            Text(
                text = itemCount.toString(),
                fontFamily = BrandDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun SidebarNavigationMenuItem(
    item: NavItem,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val itemScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "sidebar_item_scale_${item.route}"
    )

    val containerBg by animateColorAsState(
        targetValue = when {
            selected -> SidebarPalette.SelectedItemBg
            isHovered -> SidebarPalette.HoverSurface
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 180),
        label = "sidebar_item_bg_${item.route}"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> SidebarPalette.SelectedItemBorder
            isHovered -> SidebarPalette.SoftBorder
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 180),
        label = "sidebar_item_border_${item.route}"
    )

    val iconContainerBg by animateColorAsState(
        targetValue = when {
            selected -> item.accentColor.copy(alpha = 0.18f)
            isHovered -> item.accentColor.copy(alpha = 0.14f)
            else -> item.accentColor.copy(alpha = 0.10f)
        },
        animationSpec = tween(durationMillis = 180),
        label = "sidebar_icon_bg_${item.route}"
    )

    val itemShape = RoundedCornerShape(14.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = itemShape,
        color = containerBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .defaultMinSize(minHeight = 50.dp)
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .testTag(item.testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Subtle active left accent bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = selected,
                    enter = fadeIn(tween(180)) + scaleIn(tween(180)),
                    exit = fadeOut(tween(140)) + scaleOut(tween(140))
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(item.accentColor)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Colorful Icon inside subtle pastel badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconContainerBg)
                    .border(
                        width = 0.8.dp,
                        color = item.accentColor.copy(alpha = if (selected) 0.30f else 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = label,
                    tint = item.accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = label,
                fontFamily = BengaliFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.5.sp,
                color = SidebarPalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = item.accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SidebarLogoutMenuItem(
    label: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val itemScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "sidebar_logout_scale"
    )

    val containerBg by animateColorAsState(
        targetValue = if (isHovered) SidebarPalette.LogoutHoverBg else SidebarPalette.LogoutBg,
        animationSpec = tween(durationMillis = 160),
        label = "sidebar_logout_bg"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = containerBg,
        border = BorderStroke(1.dp, SidebarPalette.LogoutBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .defaultMinSize(minHeight = 50.dp)
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .testTag("nav_drawer_logout_item")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SidebarPalette.LogoutAccent.copy(alpha = 0.14f))
                    .border(
                        width = 0.8.dp,
                        color = SidebarPalette.LogoutAccent.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = label,
                    tint = SidebarPalette.LogoutAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = label,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = SidebarPalette.LogoutText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
