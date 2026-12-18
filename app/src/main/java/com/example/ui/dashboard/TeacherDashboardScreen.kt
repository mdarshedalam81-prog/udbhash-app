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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.EventAvailable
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
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    onOpenRoutineCalendar: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenExamsResults: () -> Unit = {},
    onOpenHomework: () -> Unit = {},
    onOpenLearningMaterials: () -> Unit = {},
    todayClassesCount: Int? = null,
    activeHomeworkCount: Int? = null,
    activeExamsCount: Int? = null,
    nextClassTitle: String? = null,
    nextClassTime: String? = null,
    showTopBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isSubjectTeacher = profile.resolvedRole == com.example.model.UserRole.SUBJECT_TEACHER
    val branding = LocalAppBranding.current
    val bengali = isBengali()
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("teacher_dashboard_screen"),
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
                                    text = "${branding.resolvedAppName(bengali)} — ${tr("শিক্ষক ড্যাশবোর্ড", "Teacher Dashboard")}",
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = "${branding.resolvedSchoolName(bengali)} • ${tr("কোড", "Code")}: ${profile.schoolCode}",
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
                            modifier = Modifier.testTag("teacher_sign_out_button")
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
                                        color = com.example.ui.theme.IconPurple.copy(alpha = 0.12f)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = com.example.ui.theme.IconPurple,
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
                                            color = com.example.ui.theme.IconPurple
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
                                        text = if (isSubjectTeacher) {
                                            tr("বিষয় শিক্ষক", "SUBJECT TEACHER")
                                        } else {
                                            tr("শ্রেণি শিক্ষক", "CLASS TEACHER")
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
                    TeacherMetricCard(
                        title = tr("আজকের ক্লাস", "Today's Classes"),
                        value = todayClassesCount?.toString() ?: "—",
                        icon = Icons.Rounded.Class,
                        color = com.example.ui.theme.IconBlue,
                        modifier = Modifier.weight(1f)
                    )
                    TeacherMetricCard(
                        title = tr("বাড়ির কাজ", "Homework"),
                        value = activeHomeworkCount?.toString() ?: "—",
                        icon = Icons.Rounded.AssignmentTurnedIn,
                        color = com.example.ui.theme.IconAmber,
                        modifier = Modifier.weight(1f)
                    )
                    TeacherMetricCard(
                        title = tr("পরীক্ষা", "Exams"),
                        value = activeExamsCount?.toString() ?: "—",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        color = com.example.ui.theme.IconGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = tr("আজকের ক্লাস রুটিন ও উপস্থিতি", "Today's Routine & Attendance"),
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
                        if (!nextClassTitle.isNullOrBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = nextClassTitle,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = UdbhashNavy,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!nextClassTime.isNullOrBlank()) {
                                    Text(
                                        text = nextClassTime,
                                        fontFamily = BrandDisplayFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = com.example.ui.theme.IconBlue
                                    )
                                }
                            }
                            Text(
                                text = tr("নিচের বাটন থেকে রুটিন ও হাজিরা পরিচালনা করুন।", "Manage routine and attendance using the actions below."),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                color = UdbhashSlateText
                            )
                        } else {
                            Text(
                                text = tr("আজকের নির্ধারিত ক্লাস রুটিন", "Today's Scheduled Routine"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "আজকের জন্য নির্ধারিত কোনো ক্লাস স্লট পাওয়া যায়নি। সম্পূর্ণ সাপ্তাহিক রুটিন দেখতে নিচের বাটনে ট্যাপ করুন।",
                                    "No scheduled class slots found for today. Tap below to view the full weekly routine."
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
                        .testTag("teacher_dashboard_open_routine_button")
                ) {
                    Text(
                        text = tr("সাপ্তাহিক রুটিন ও একাডেমিক ক্যালেন্ডার দেখুন", "View Weekly Routine & Academic Calendar"),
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
                        .testTag("teacher_dashboard_open_attendance_button")
                ) {
                    Text(
                        text = tr("শিক্ষার্থী হাজিরা গ্রহণ ও আমার উপস্থিতি দেখুন", "Take Student Attendance & View My Attendance"),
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
                        .testTag("teacher_dashboard_open_exams_button")
                ) {
                    Text(
                        text = tr("পরীক্ষার নম্বর এন্ট্রি ও শ্রেণির ফলাফল দেখুন", "Enter Exam Marks & View Class Results"),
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
                        .testTag("teacher_dashboard_open_homework_button")
                ) {
                    Text(
                        text = tr("বাড়ির কাজ প্রদান ও মূল্যায়ন প্যানেল", "Homework Assignment & Evaluation Panel"),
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
                        .testTag("teacher_dashboard_open_materials_button")
                ) {
                    Text(
                        text = tr("ডিজিটাল পাঠ উপকরণ ও নোটস", "Digital Study Materials & Notes"),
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
private fun TeacherMetricCard(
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
