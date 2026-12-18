package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.SchoolUserProfile
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.tr

@Composable
fun SaSchoolManagementScreen(modifier: Modifier = Modifier) {
    val schools = listOf(
        Triple(
            tr("ঢাকা রেসিডেনসিয়াল মডেল স্কুল (UD-101)", "Dhaka Residential Model School (UD-101)"),
            tr("মোহাম্মদপুর, ঢাকা • শিক্ষার্থী: ১২৫০ জন", "Mohammadpur, Dhaka • Students: 1,250"),
            tr("অনুমোদিত ও সক্রিয়", "Approved & Active") to true
        ),
        Triple(
            tr("চট্টগ্রাম কলেজিয়েট স্কুল (UD-102)", "Chattogram Collegiate School (UD-102)"),
            tr("চকবাজার, চট্টগ্রাম • শিক্ষার্থী: ৯৮০ জন", "Chawkbazar, Chattogram • Students: 980"),
            tr("অনুমোদিত ও সক্রিয়", "Approved & Active") to true
        ),
        Triple(
            tr("রাজশাহী গভ. ল্যাবরেটরি হাই স্কুল (UD-103)", "Rajshahi Govt. Laboratory High School (UD-103)"),
            tr("হেতেম খাঁ, রাজশাহী • শিক্ষার্থী: ৮৪০ জন", "Hetem Khan, Rajshahi • Students: 840"),
            tr("অনুমোদিত ও সক্রিয়", "Approved & Active") to true
        ),
        Triple(
            tr("সিলেট মডেল স্কুল অ্যান্ড কলেজ (UD-104)", "Sylhet Model School & College (UD-104)"),
            tr("আম্বরখানা, সিলেট • শিক্ষার্থী: ৭২০ জন", "Ambarkhana, Sylhet • Students: 720"),
            tr("অনুমোদন প্রক্রিয়াধীন", "Pending Approval") to false
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_sa_schools"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("বিদ্যালয় নেটওয়ার্ক ও ব্রাঞ্চ ব্যবস্থাপনা", "School Network & Branch Management"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr(
                    "উদ্ভাস সেন্ট্রাল প্ল্যাটফর্মে নিবন্ধিত সকল শিক্ষা প্রতিষ্ঠানের তালিকা",
                    "List of all educational institutions registered on the Udbhash central platform"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }
        items(schools) { (name, details, statusPair) ->
            val (status, isActive) = statusPair
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = name, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = UdbhashNavy)
                        Text(text = details, fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashSlateText)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) UdbhashSuccessBg else UdbhashWarningBg
                    ) {
                        Text(
                            text = status,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isActive) UdbhashSuccessGreen else UdbhashWarningAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SaAdministratorsScreen(modifier: Modifier = Modifier) {
    val admins = listOf(
        Pair(
            tr("ড. আহমেদ কামাল", "Dr. Ahmed Kamal"),
            tr("প্রধান শিক্ষক • ঢাকা রেসিডেনসিয়াল মডেল স্কুল", "Head Teacher • Dhaka Residential Model School")
        ),
        Pair(
            tr("মোছা. রোকেয়া সুলতানা", "Mrs. Rokeya Sultana"),
            tr("অধ্যক্ষ • চট্টগ্রাম কলেজিয়েট স্কুল", "Principal • Chattogram Collegiate School")
        ),
        Pair(
            tr("মোঃ হাবিবুর রহমান", "Md. Habibur Rahman"),
            tr("প্রধান শিক্ষক • রাজশাহী গভ. ল্যাবরেটরি হাই স্কুল", "Head Teacher • Rajshahi Govt. Laboratory High School")
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_sa_admins"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("বিদ্যালয় প্রশাসকবৃন্দ", "School Administrators"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr(
                    "প্রতিষ্ঠানভিত্তিক অনুমোদিত অ্যাডমিন অ্যাকাউন্ট ও অ্যাক্সেস কন্ট্রোল",
                    "Institution-wise approved admin accounts & access control"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }
        items(admins) { (name, desig) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = UdbhashAccentInk)
                    Column {
                        Text(text = name, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashNavy)
                        Text(text = desig, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    }
                }
            }
        }
    }
}

@Composable
fun SaSystemOverviewScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_sa_system"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("সিস্টেম ও সার্ভার টেলিমেট্রি", "System & Server Telemetry"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Dns, contentDescription = null, tint = UdbhashAccentInk)
                        Text(
                            text = tr("ক্লাউড ডাটাবেজ স্ট্যাটাস: অপটিমাল ও সক্রিয়", "Cloud Database Status: Optimal & Active"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                    }
                    Text(
                        text = tr(
                            "রিসপন্স টাইম: ১২ মি.সে. • আপটাইম: ৯৯.৯৯% • দৈনিক ট্রানজ্যাকশন: ৪২,০০০+",
                            "Response Time: 12ms • Uptime: 99.99% • Daily Transactions: 42,000+"
                        ),
                        fontFamily = BrandDisplayFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }
    }
}

@Composable
fun SaGlobalReportsScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_sa_reports"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("সার্বিক নেটওয়ার্ক প্রতিবেদন", "Global Network Reports"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr(
                    "সকল প্রতিষ্ঠানের সম্মিলিত উপস্থিতি, ফলাফল ও অ্যাকাডেমিক পারফরম্যান্স মেট্রিক",
                    "Combined attendance, exam results & academic performance metrics across all schools"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("অ্যাকাডেমিক ২০২৬ সারাংশ:", "Academic 2026 Summary:"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr("• গড় উপস্থিতি হার: ৯৪.২%", "• Average Attendance Rate: 94.2%"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                    Text(
                        text = tr("• টার্ম পরীক্ষায় পাশের হার: ৯৮.৫%", "• Term Exam Pass Rate: 98.5%"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                    Text(
                        text = tr("• ফি পরিশোধ হার: ৯২.১%", "• Fee Collection Rate: 92.1%"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }
    }
}

@Composable
fun SaSystemSettingsScreen(
    profile: SchoolUserProfile = SchoolUserProfile(),
    appUpdateViewModel: com.example.ui.update.AppUpdateViewModel? = null,
    appBrandingViewModel: com.example.ui.branding.AppBrandingViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedUpdateViewModel = appUpdateViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_sa_update_settings",
        factory = com.example.ui.update.AppUpdateViewModel.Factory(
            repository = com.example.data.NoOpAppUpdateRepository()
        )
    )
    val resolvedBrandingViewModel = appBrandingViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_sa_branding_settings",
        factory = com.example.ui.branding.AppBrandingViewModel.Factory(
            repository = com.example.data.InMemoryAppBrandingRepository()
        )
    )
    val updateState by resolvedUpdateViewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_sa_settings"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("সিস্টেম ও গ্লোবাল কনফিগারেশন", "System & Global Configuration"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            )
        }
        item {
            com.example.ui.branding.AdminAppBrandingEditorCard(
                actorProfile = profile,
                viewModel = resolvedBrandingViewModel,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
        item {
            com.example.ui.update.AdminAppReleaseManagerCard(
                uiState = updateState,
                actorProfile = profile,
                viewModel = resolvedUpdateViewModel,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
        item {
            com.example.ui.update.AppVersionAndUpdateCard(
                uiState = updateState,
                onCheckForUpdates = resolvedUpdateViewModel::checkForUpdatesManually,
                onOpenUpdateDialog = resolvedUpdateViewModel::reopenUpdateDialog,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = UdbhashSuccessGreen)
                        Text(
                            text = tr("জিরো-ট্রাস্ট সিকিউরিটি রুলস এনফোর্সড", "Zero-Trust Security Rules Enforced"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                    }
                    Text(
                        text = tr(
                            "সকল রিকোয়েস্টে ব্যাকএন্ড রোল ভেরিফিকেশন প্রযোজ্য। সুপার অ্যাডমিন ছাড়া সিস্টেম কনফিগারেশন পরিবর্তনযোগ্য নয়।",
                            "Backend role verification applies to all requests. System configuration cannot be modified except by a Super Admin."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        }
    }
}
