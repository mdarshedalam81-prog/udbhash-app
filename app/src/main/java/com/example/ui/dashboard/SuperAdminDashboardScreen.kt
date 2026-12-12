package com.example.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SchoolUserProfile
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashActionSuccess
import com.example.ui.theme.UdbhashAmber
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboardScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    onOpenNoticeBoard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("super_admin_dashboard_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = UdbhashPureWhite,
                            border = BorderStroke(1.dp, UdbhashCardBorder)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.udbhash_app_icon_1796696575306),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Column {
                            Text(
                                text = tr("উদ্ভাস — সুপার অ্যাডমিন", "UDBHASH — Super Admin"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয় • কেন্দ্রীয় নিয়ন্ত্রণ", "Ujangram Secondary School • Central Control"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 11.sp,
                                color = UdbhashRoyalBlue
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onSignOutClick,
                        modifier = Modifier.testTag("super_admin_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = localizedString(id = R.string.sign_out_button), tint = UdbhashNavy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UdbhashPureWhite)
            )
        },
        containerColor = UdbhashCanvas
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("super_admin_dashboard_list"),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashBrandDark,
                    border = BorderStroke(1.dp, UdbhashBrandDivider)
                ) {
                    Box(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(46.dp),
                                        shape = CircleShape,
                                        color = UdbhashCyanBright.copy(alpha = 0.2f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AdminPanelSettings,
                                                contentDescription = null,
                                                tint = UdbhashCyanBright,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = tr("সুপার অ্যাডমিনিস্ট্রেটর", "Super Administrator"),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = UdbhashCyanBright
                                        )
                                        Text(
                                            text = profile.fullName.ifBlank { tr("সিস্টেম রুট", "System Root") },
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = UdbhashWhiteText
                                        )
                                    }
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = UdbhashActionSuccess) {
                                    Text(
                                        text = tr("সিস্টেম সক্রিয়", "SYSTEM ACTIVE"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UdbhashWhiteText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SuperAdminMetricCard(
                        title = tr("অনুমোদিত স্কুল", "Approved Schools"),
                        value = tr("২৪ টি", "24"),
                        icon = Icons.Rounded.Apartment,
                        color = UdbhashRoyalBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SuperAdminMetricCard(
                        title = tr("মোট ইউজার", "Total Users"),
                        value = tr("১২,৪৮০ জন", "12,480"),
                        icon = Icons.Rounded.Group,
                        color = UdbhashCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SuperAdminMetricCard(
                        title = tr("সার্ভার হেলথ", "Server Health"),
                        value = tr("৯৯.৯%", "99.9%"),
                        icon = Icons.Rounded.Dns,
                        color = UdbhashSuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = tr("কেন্দ্রীয় নিরাপত্তা ও অ্যাক্টিভিটি লগ", "Central Security & Activity Log"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = UdbhashRoyalBlue)
                            Text(
                                text = tr("জিরো-ট্রাস্ট ডাটাবেস নিরাপত্তা কার্যকর", "Firestore Zero-Trust Security Active"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                        }
                        Text(
                            text = tr(
                                "সকল ডাটা অ্যাক্সেস রুলস ভেরিফাইড এবং এনক্রিপ্টেড চ্যানেলে ট্রান্সমিট হচ্ছে। কোনো অনিবন্ধিত অনুরোধ অনুমোদিত নয়।",
                                "All data access rules are verified and transmitted over encrypted channels. Unauthenticated requests are blocked."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = UdbhashRoyalBlue)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("সিস্টেম-ওয়াইড ও স্কুল নোটিশ বোর্ড", "System-Wide & School Notice Board"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr("সকল বিদ্যালয়ে জরুরি ঘোষণা প্রকাশ করুন ও মডারেশন তদারকি করুন", "Publish urgent announcements across all schools and oversee moderation"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                        Button(
                            onClick = onOpenNoticeBoard,
                            colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sa_open_notice_board_button")
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr("স্মার্ট নোটিশ বোর্ড খুলুন", "Open Smart Notice Board"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperAdminMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(10.dp),
                color = color.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
            }
            Text(text = value, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = UdbhashNavy)
            Text(text = title, fontFamily = BengaliFontFamily, fontSize = 11.sp, color = UdbhashSlateText)
        }
    }
}
