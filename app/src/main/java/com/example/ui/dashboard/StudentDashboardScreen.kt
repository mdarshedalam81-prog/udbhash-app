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
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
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
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWhiteText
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
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_dashboard_screen"),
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
                                text = tr("উদ্ভাস — শিক্ষার্থী ড্যাশবোর্ড", "UDBHASH — Student Dashboard"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr(
                                    "উজানগ্রাম মাধ্যমিক বিদ্যালয় • আইডি: ${profile.studentOrStaffId ?: "STU-2026-001"}",
                                    "Ujangram Secondary School • ID: ${profile.studentOrStaffId ?: "STU-2026-001"}"
                                ),
                                fontFamily = BrandDisplayFontFamily,
                                fontSize = 11.sp,
                                color = UdbhashRoyalBlue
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
        },
        containerColor = UdbhashCanvas
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = UdbhashCyanBright,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = tr("উদ্ভাস ডিজিটাল ক্যাম্পাস", "UDBHASH Digital Campus"),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = UdbhashCyanBright
                                        )
                                        Text(
                                            text = profile.fullName,
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = UdbhashWhiteText
                                        )
                                        Text(
                                            text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয়", "Ujangram Secondary School"),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 11.sp,
                                            color = UdbhashWhiteText.copy(alpha = 0.88f)
                                        )
                                    }
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = UdbhashRoyalBlue) {
                                    Text(
                                        text = tr("শিক্ষার্থী", "STUDENT"),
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
                    StudentMetricCard(
                        title = tr("উপস্থিতি হার", "Attendance Rate"),
                        value = tr("৯৬%", "96%"),
                        icon = Icons.Rounded.DateRange,
                        color = UdbhashCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StudentMetricCard(
                        title = tr("বাড়ির কাজ", "Homework"),
                        value = tr("২ টি বাকি", "2 Due"),
                        icon = Icons.AutoMirrored.Rounded.Assignment,
                        color = UdbhashAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StudentMetricCard(
                        title = tr("টার্ম গ্রেড", "Term Grade"),
                        value = tr("জিপিএ ৫.০০", "GPA 5.00"),
                        icon = Icons.Rounded.Grade,
                        color = UdbhashRoyalBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = tr("আজকের বাড়ির কাজ ও ডিজিটাল পাঠ", "Today's Homework & Digital Lessons"),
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
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = tr("উচ্চতর গণিত • ত্রিকোণমিতি অনুশীলনী ৮.২", "Higher Math • Trigonometry Ex. 8.2"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = tr("আগামীকাল জমা", "Due Tomorrow"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = UdbhashWarningAmber
                            )
                        }
                        Text(
                            text = tr("প্রশ্ন ১ থেকে ৫ সমাধান করে ক্লাসে নিয়ে আসতে হবে।", "Solve questions 1 to 5 and bring them to class."),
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
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("student_dashboard_open_routine_button")
                ) {
                    Text(
                        text = tr("আমার ক্লাস রুটিন ও একাডেমিক ক্যালেন্ডার দেখুন", "View My Class Routine & Academic Calendar"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenAttendance,
                    border = BorderStroke(1.dp, UdbhashRoyalBlue),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("student_dashboard_open_attendance_button")
                ) {
                    Text(
                        text = tr("আমার উপস্থিতি ও শতাংশ বিবরণ দেখুন", "View My Attendance & Percentage Details"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashRoyalBlue
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenExamsResults,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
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
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenHomework,
                    border = BorderStroke(1.dp, UdbhashRoyalBlue),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("student_dashboard_open_homework_button")
                ) {
                    Text(
                        text = tr("আমার বাড়ির কাজ ও অনলাইন জমা", "My Homework & Online Submission"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashRoyalBlue
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenLearningMaterials,
                    border = BorderStroke(1.dp, UdbhashCyan),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("student_dashboard_open_materials_button")
                ) {
                    Text(
                        text = tr("অধ্যায়ভিত্তিক ডিজিটাল পাঠ ও নোটস", "Chapter-Wise Digital Lessons & Notes"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashCyan
                    )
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
            Text(text = value, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = UdbhashNavy)
            Text(text = title, fontFamily = BengaliFontFamily, fontSize = 11.sp, color = UdbhashSlateText)
        }
    }
}
