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
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.School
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
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    onOpenRoutineCalendar: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenExamsResults: () -> Unit = {},
    onOpenHomework: () -> Unit = {},
    onOpenLearningMaterials: () -> Unit = {},
    todayClassesCount: Int? = null,
    homeworkCount: Int? = null,
    examsCount: Int? = null,
    latestHomeworkTitle: String? = null,
    latestHomeworkSubtitle: String? = null,
    showTopBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isEnthusiast = profile.resolvedRole == com.example.model.UserRole.EDUCATION_ENTHUSIAST
    val branding = LocalAppBranding.current
    val bengali = isBengali()
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_dashboard_screen"),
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
                                color = UdbhashPureWhite,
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
                                    text = if (isEnthusiast) {
                                        "${branding.resolvedAppName(bengali)} — ${tr("শিক্ষা অনুরাগী পোর্টাল", "Education Enthusiast")}"
                                    } else {
                                        "${branding.resolvedAppName(bengali)} — ${tr("শিক্ষার্থী ড্যাশবোর্ড", "Student Dashboard")}"
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = "${branding.resolvedSchoolName(bengali)} • ${tr("কোড", "Code")}: ${profile.schoolCode.ifBlank { "UDB-001" }}",
                                    fontFamily = BrandDisplayFontFamily,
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
                            modifier = Modifier.testTag("student_sign_out_button")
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
                                        color = com.example.ui.theme.IconBlue.copy(alpha = 0.12f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = com.example.ui.theme.IconBlue,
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
                                            color = com.example.ui.theme.IconBlue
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
                                        text = if (isEnthusiast) {
                                            tr("শিক্ষা অনুরাগী", "ENTHUSIAST")
                                        } else {
                                            tr("শিক্ষার্থী", "STUDENT")
                                        },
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
                    StudentMetricCard(
                        title = tr("আজকের ক্লাস", "Today's Classes"),
                        value = todayClassesCount?.toString() ?: "—",
                        icon = Icons.Rounded.DateRange,
                        color = com.example.ui.theme.IconGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StudentMetricCard(
                        title = tr("বাড়ির কাজ", "Homework"),
                        value = homeworkCount?.toString() ?: "—",
                        icon = Icons.AutoMirrored.Rounded.Assignment,
                        color = com.example.ui.theme.IconOrange,
                        modifier = Modifier.weight(1f)
                    )
                    StudentMetricCard(
                        title = tr("পরীক্ষা", "Exams"),
                        value = examsCount?.toString() ?: "—",
                        icon = Icons.Rounded.Grade,
                        color = com.example.ui.theme.IconAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = tr("সাম্প্রতিক শিক্ষা ও পাঠ আপডেট", "Recent Learning & Academic Updates"),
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
                        if (!latestHomeworkTitle.isNullOrBlank()) {
                            Text(
                                text = latestHomeworkTitle,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            if (!latestHomeworkSubtitle.isNullOrBlank()) {
                                Text(
                                    text = latestHomeworkSubtitle,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        } else {
                            Text(
                                text = tr("ডিজিটাল শিক্ষা ও রুটিন", "Digital Learning & Routine"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "নিচের বাটনসমূহ থেকে ক্লাস রুটিন, উপস্থিতি, প্রকাশিত ফলাফল ও পাঠ উপকরণ দেখুন।",
                                    "Use the shortcuts below to view class routine, attendance, published results, and study materials."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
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
                        .testTag("student_dashboard_open_routine_button")
                ) {
                    Text(
                        text = tr("আমার ক্লাস রুটিন ও একাডেমিক ক্যালেন্ডার দেখুন", "View My Class Routine & Academic Calendar"),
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
                        .testTag("student_dashboard_open_attendance_button")
                ) {
                    Text(
                        text = tr("আমার উপস্থিতি ও শতাংশ বিবরণ দেখুন", "View My Attendance & Percentage Details"),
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
                        .testTag("student_dashboard_open_exams_button")
                ) {
                    Text(
                        text = tr("প্রকাশিত পরীক্ষার ফলাফল ও নম্বরপত্র ডাউনলোড", "Published Exam Results & Marksheet Download"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }

            item {
                androidx.compose.material3.Button(
                    onClick = onOpenHomework,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("student_dashboard_open_homework_button")
                ) {
                    Text(
                        text = tr("আমার বাড়ির কাজ ও অনলাইন জমা", "My Homework & Online Submission"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashOnPrimary
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenLearningMaterials,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("student_dashboard_open_materials_button")
                ) {
                    Text(
                        text = tr("অধ্যায়ভিত্তিক ডিজিটাল পাঠ ও নোটস", "Chapter-Wise Digital Lessons & Notes"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun StudentMetricCard(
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
