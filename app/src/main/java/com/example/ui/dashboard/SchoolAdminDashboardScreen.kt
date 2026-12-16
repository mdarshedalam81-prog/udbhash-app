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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EscalatorWarning
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupervisorAccount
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
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashAmber
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDarkLight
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
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolAdminDashboardScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    onOpenRoutineCalendar: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenExamsResults: () -> Unit = {},
    onOpenFees: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    onOpenAiHub: () -> Unit = {},
    onOpenAdmissions: () -> Unit = {},
    activeNoticesCount: Int? = null,
    activeExamsCount: Int? = null,
    activeRoutineSlotsCount: Int? = null,
    showTopBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isHeadTeacher = profile.resolvedRole == com.example.model.UserRole.HEAD_TEACHER
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("school_admin_dashboard_screen"),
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
                                    text = if (isHeadTeacher) {
                                        tr("উদ্ভাস — প্রধান শিক্ষক ড্যাশবোর্ড", "UDBHASH — Head Teacher Dashboard")
                                    } else {
                                        tr("উদ্ভাস — স্কুল অ্যাডমিন ড্যাশবোর্ড", "UDBHASH — School Admin Dashboard")
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয় • কোড: ${profile.schoolCode}", "Ujangram Secondary School • Code: ${profile.schoolCode}"),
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
                            modifier = Modifier.testTag("school_admin_sign_out_button")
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
                                                imageVector = Icons.Rounded.SupervisorAccount,
                                                contentDescription = null,
                                                tint = com.example.ui.theme.IconOrange,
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
                                            text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয়", "Ujangram Secondary School"),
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
                                        text = if (isHeadTeacher) {
                                            tr("প্রধান শিক্ষক", "HEAD TEACHER")
                                        } else {
                                            tr("অ্যাডমিন পোর্টাল", "ADMIN PORTAL")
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
                Text(
                    text = tr("বিদ্যালয় কার্যক্রম ও লাইভ সংক্ষিপ্ত বিবরণ", "School Operations & Live Summary"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminMetricCard(
                        title = tr("ক্লাস রুটিন", "Routine Slots"),
                        value = activeRoutineSlotsCount?.toString() ?: "—",
                        icon = Icons.Rounded.School,
                        color = com.example.ui.theme.IconBlue,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = tr("চলমান পরীক্ষা", "Active Exams"),
                        value = activeExamsCount?.toString() ?: "—",
                        icon = Icons.Rounded.Badge,
                        color = com.example.ui.theme.IconPurple,
                        modifier = Modifier.weight(1f)
                    )
                    AdminMetricCard(
                        title = tr("সক্রিয় নোটিশ", "Active Notices"),
                        value = activeNoticesCount?.toString() ?: "—",
                        icon = Icons.Rounded.Campaign,
                        color = com.example.ui.theme.IconTeal,
                        modifier = Modifier.weight(1f)
                    )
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                modifier = Modifier.size(38.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = com.example.ui.theme.IconGreen.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.IconGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Text(
                                text = tr("নিবন্ধন ও অনুমোদন নিয়ন্ত্রণ", "Registration & Approval Control"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = UdbhashNavy
                            )
                        }
                        Text(
                            text = tr(
                                "নতুন শিক্ষক, স্টাফ, অভিভাবক ও শিক্ষার্থীদের নিবন্ধন আবেদন যাচাই ও অনুমোদন করতে নিচের বাটনে ট্যাপ করুন।",
                                "Review and approve new Teacher, Staff, Guardian, and Student registration requests."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashSlateText
                        )
                        androidx.compose.material3.OutlinedButton(
                            onClick = onOpenAdmissions,
                            border = BorderStroke(1.dp, UdbhashCardBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_dashboard_open_admissions_button")
                        ) {
                            Text(
                                text = tr("নিবন্ধন আবেদন পর্যালোচনা করুন", "Review Registration Requests"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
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
                        .testTag("admin_dashboard_open_routine_button")
                ) {
                    Text(
                        text = tr("ক্লাস রুটিন ও একাডেমিক ক্যালেন্ডার পরিচালনা করুন", "Manage Class Routine & Academic Calendar"),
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
                        .testTag("admin_dashboard_open_attendance_button")
                ) {
                    Text(
                        text = tr("স্মার্ট উপস্থিতি ও অডিট ড্যাশবোর্ড খুলুন", "Open Smart Attendance & Audit Dashboard"),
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
                        .testTag("admin_dashboard_open_exams_button")
                ) {
                    Text(
                        text = tr("পরীক্ষা, নম্বর এন্ট্রি ও ফলাফল পরিচালনা", "Manage Exams, Marks Entry & Results"),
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
                        .testTag("admin_dashboard_open_fees_button")
                ) {
                    Text(
                        text = tr("টিউশন ফি, ইনভয়েস ও পেমেন্ট ম্যানেজমেন্ট", "Tuition Fees, Invoices & Payment Management"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashOnPrimary
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenLibrary,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_dashboard_open_library_button")
                ) {
                    Text(
                        text = tr("ডিজিটাল লাইব্রেরি ও বুক ইস্যু ম্যানেজমেন্ট", "Digital Library & Book Issue Management"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }

            item {
                androidx.compose.material3.OutlinedButton(
                    onClick = onOpenAiHub,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_dashboard_open_ai_hub_button")
                ) {
                    Text(
                        text = tr("এআই লার্নিং, কুইজ ও ডাউট সলভার", "AI Learning, Quiz & Doubt Solver"),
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
private fun AdminMetricCard(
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
