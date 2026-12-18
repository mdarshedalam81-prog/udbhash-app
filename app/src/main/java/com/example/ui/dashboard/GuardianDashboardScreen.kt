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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Scoreboard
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
import com.example.ui.branding.DynamicHeroBannerSection
import com.example.ui.branding.LocalAppBranding
import com.example.ui.branding.UdbhashBrandImage
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashAmber
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardianDashboardScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    onOpenRoutineCalendar: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenExamsResults: () -> Unit = {},
    onOpenHomework: () -> Unit = {},
    onOpenFees: () -> Unit = {},
    homeworkCount: Int? = null,
    publishedExamsCount: Int? = null,
    noticesCount: Int? = null,
    showTopBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val branding = LocalAppBranding.current
    val bengali = isBengali()
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("guardian_dashboard_screen"),
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = UdbhashWhiteText,
                                border = BorderStroke(1.dp, UdbhashCardBorder)
                            ) {
                                UdbhashBrandImage(
                                    imageSource = branding.logoImageSource,
                                    fallbackRes = R.drawable.udbhash_app_icon_1796696575306,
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
                                    text = "${branding.resolvedAppName(bengali)} — ${tr("অভিভাবক ড্যাশবোর্ড", "Guardian Dashboard")}",
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = branding.resolvedSchoolName(bengali),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = UdbhashAccentInk
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onSignOutClick,
                            modifier = Modifier.testTag("guardian_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = localizedString(id = R.string.sign_out_button), tint = UdbhashNavy)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = UdbhashPureWhite)
                )
            }
        },
        containerColor = UdbhashCanvas
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (branding.heroImages.isNotEmpty()) {
                item {
                    DynamicHeroBannerSection(branding = branding)
                }
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    shadowElevation = 2.dp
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
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(46.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = com.example.ui.theme.IconOrange.copy(alpha = 0.12f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.FamilyRestroom,
                                                contentDescription = null,
                                                tint = com.example.ui.theme.IconOrange,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "${branding.resolvedAppName(bengali)} ${tr("ডিজিটাল ক্যাম্পাস", "Digital Campus")}",
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = com.example.ui.theme.IconOrange
                                        )
                                        Text(
                                            text = profile.fullName,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = UdbhashNavy
                                        )
                                        Text(
                                            text = branding.resolvedSchoolName(bengali),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp,
                                            color = UdbhashSlateText
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = com.example.ui.theme.UdbhashRolePillBg,
                                    border = BorderStroke(1.dp, com.example.ui.theme.UdbhashRolePillBorder)
                                ) {
                                    Text(
                                        text = tr("অভিভাবক", "GUARDIAN"),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UdbhashRoyalBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                    GuardianMetricCard(
                        title = tr("বাড়ির কাজ", "Homework"),
                        value = homeworkCount?.toString() ?: "—",
                        icon = Icons.Rounded.CheckCircle,
                        color = com.example.ui.theme.IconGreen,
                        modifier = Modifier.weight(1f)
                    )
                    GuardianMetricCard(
                        title = tr("প্রকাশিত পরীক্ষা", "Exams"),
                        value = publishedExamsCount?.toString() ?: "—",
                        icon = Icons.Rounded.Scoreboard,
                        color = com.example.ui.theme.IconBlue,
                        modifier = Modifier.weight(1f)
                    )
                    GuardianMetricCard(
                        title = tr("নোটিশ", "Notices"),
                        value = noticesCount?.toString() ?: "—",
                        icon = Icons.Rounded.Payment,
                        color = com.example.ui.theme.IconAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = tr("সন্তানের দৈনন্দিন তদারকি", "Child's Daily Monitoring"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = tr(
                                "সংযুক্ত মোবাইল: ${profile.mobileNumber.ifBlank { tr("প্রদত্ত নয়", "Not provided") }}",
                                "Registered Mobile: ${profile.mobileNumber.ifBlank { "Not provided" }}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "নিচের বাটনগুলো থেকে সন্তানের ক্লাস রুটিন, দৈনিক উপস্থিতি, প্রকাশিত ফলাফল ও টিউশন ফি পরিচালনা করুন।",
                                "Use the quick actions below to check your child's routine, attendance, published results, and tuition fees."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }

            item {
                androidx.compose.material3.Button(
                    onClick = onOpenRoutineCalendar,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guardian_dashboard_open_routine_button")
                ) {
                    Text(
                        text = tr("সন্তানের ক্লাস রুটিন ও একাডেমিক ক্যালেন্ডার দেখুন", "View Child's Class Routine & Academic Calendar"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashOnPrimary
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenAttendance,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guardian_dashboard_open_attendance_button")
                ) {
                    Text(
                        text = tr("সন্তানের উপস্থিতি ও অনুপস্থিতি বিজ্ঞপ্তি দেখুন", "View Attendance & Absence Alerts"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenExamsResults,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guardian_dashboard_open_exams_button")
                ) {
                    Text(
                        text = tr("সন্তানের প্রকাশিত ফলাফল ও রিপোর্ট কার্ড", "Published Results & Report Card"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenHomework,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guardian_dashboard_open_homework_button")
                ) {
                    Text(
                        text = tr("সন্তানের বাড়ির কাজ ও ডিজিটাল পাঠ অগ্রগতি", "Homework & Digital Learning Progress"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }

            item {
                androidx.compose.material3.Button(
                    onClick = onOpenFees,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("guardian_dashboard_open_fees_button")
                ) {
                    Text(
                        text = tr("অনলাইনে টিউশন ফি পরিশোধ ও মানি রিসিট", "Online Tuition Fee Payment & Money Receipt"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashOnPrimary
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun GuardianMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.10f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                }
            }
            Text(text = value, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = UdbhashNavy)
            Text(text = title, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
        }
    }
}
