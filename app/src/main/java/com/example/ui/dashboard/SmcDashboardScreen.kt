package com.example.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SchoolUserProfile
import com.example.ui.branding.DynamicHeroBannerSection
import com.example.ui.branding.LocalAppBranding
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.IconAmber
import com.example.ui.theme.IconBlue
import com.example.ui.theme.IconGreen
import com.example.ui.theme.IconPurple
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr

@Composable
fun SmcDashboardScreen(
    profile: SchoolUserProfile,
    noticesCount: Int = 0,
    upcomingEventsCount: Int = 0,
    onOpenReports: () -> Unit = {},
    onOpenNotices: () -> Unit = {},
    onOpenClassTeachers: () -> Unit = {},
    onOpenSubjectTeachers: () -> Unit = {},
    onOpenSmcMembers: () -> Unit = {},
    onOpenAiHub: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val branding = LocalAppBranding.current
    val bengali = isBengali()
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .testTag("smc_dashboard_screen"),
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
                Box(modifier = Modifier.padding(18.dp)) {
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
                                color = IconPurple.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalance,
                                        contentDescription = null,
                                        tint = IconPurple,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = tr("এসএমসি গভর্নেন্স ও পর্যালোচনা", "SMC Governance & Oversight"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IconPurple
                                )
                                Text(
                                    text = profile.fullName.ifBlank { tr("এসএমসি সদস্য", "SMC Member") },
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
                                text = tr("এসএমসি সদস্য", "SMC MEMBER"),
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SmcMetricCard(
                    title = tr("বিদ্যালয় নোটিশ", "School Notices"),
                    value = noticesCount.toString(),
                    icon = Icons.Rounded.Campaign,
                    color = IconBlue,
                    modifier = Modifier.weight(1f)
                )
                SmcMetricCard(
                    title = tr("আসন্ন কার্যক্রম", "Calendar Events"),
                    value = upcomingEventsCount.toString(),
                    icon = Icons.Rounded.BarChart,
                    color = IconGreen,
                    modifier = Modifier.weight(1f)
                )
                SmcMetricCard(
                    title = tr("দায়িত্বের পরিধি", "Access Scope"),
                    value = tr("পর্যালোচনা", "Oversight"),
                    icon = Icons.Rounded.SupervisorAccount,
                    color = IconAmber,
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr("বিদ্যালয় পরিচালনা কমিটির পর্যালোচনা", "School Managing Committee Review"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "প্রতিষ্ঠানের বার্ষিক প্রতিবেদন, শ্রেণি ও বিষয় শিক্ষক বিন্যাস এবং আনুষ্ঠানিক নোটিশসমূহ এখান থেকে পর্যালোচনা করুন।",
                            "Review institutional reports, class and subject teacher allocations, and official notices from this panel."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }

        item {
            Button(
                onClick = onOpenReports,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("smc_dashboard_open_reports_button")
            ) {
                Text(
                    text = tr("প্রাতিষ্ঠানিক ও উন্নয়ন প্রতিবেদন দেখুন", "View Institutional & Development Reports"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashOnPrimary
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenNotices,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("smc_dashboard_open_notices_button")
            ) {
                Text(
                    text = tr("অফিসিয়াল নোটিশ বোর্ড দেখুন", "View Official Notice Board"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenClassTeachers,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("smc_dashboard_open_class_teachers_button")
                ) {
                    Text(
                        text = tr("শ্রেণি শিক্ষক প্যানেল", "Class Teachers"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashNavy
                    )
                }
                OutlinedButton(
                    onClick = onOpenSubjectTeachers,
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("smc_dashboard_open_subject_teachers_button")
                ) {
                    Text(
                        text = tr("বিষয় শিক্ষক প্যানেল", "Subject Teachers"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenSmcMembers,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("smc_dashboard_open_members_button")
            ) {
                Text(
                    text = tr("এসএমসি সদস্যবৃন্দ ও ছবি তালিকা", "SMC Members & Photo Directory"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenAiHub,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = UdbhashPureWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("smc_dashboard_open_ai_hub_button")
            ) {
            Text(
                    text = tr("এআই সহায়ক ও তথ্য সারসংক্ষেপ", "AI Assistant & Info Summary"),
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

@Composable
private fun SmcMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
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
