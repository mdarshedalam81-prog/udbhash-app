package com.example.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.HolidayItem
import com.example.model.OfficialDocument
import com.example.model.SchoolNotice
import com.example.model.SchoolUserProfile
import com.example.model.StaffAdminMessage
import com.example.model.StaffAssignedDuty
import com.example.model.StaffAttendanceRecord
import com.example.model.StaffCategory
import com.example.model.StaffLeaveRequest
import com.example.model.StaffSalaryRecord
import com.example.ui.auth.BannerTone
import com.example.ui.auth.UdbhashStatusBanner
import com.example.ui.branding.DynamicHeroBannerSection
import com.example.ui.branding.LocalAppBranding
import com.example.ui.branding.UdbhashBrandImage
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashActionSuccess
import com.example.ui.theme.UdbhashAmber
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDarkLight
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessBorder
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffDashboardScreen(
    profile: SchoolUserProfile,
    viewModel: StaffViewModel,
    onSignOutClick: () -> Unit,
    calendarEvents: List<com.example.model.CalendarEventRecord> = emptyList(),
    onOpenCalendarClick: () -> Unit = {},
    showTopBar: Boolean = true,
    showBottomBar: Boolean = true,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showMessageDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("staff_dashboard_screen"),
        topBar = {
            if (showTopBar) {
                StaffTopBar(
                    profile = profile,
                    onSignOutClick = onSignOutClick
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                StaffBottomNavBar(
                    selectedTab = uiState.selectedTab,
                    onTabSelect = viewModel::selectTab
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            if (!showBottomBar) {
                StaffSectionChipBar(
                    selectedTab = uiState.selectedTab,
                    onTabSelect = viewModel::selectTab
                )
            }
            // Status banners
            uiState.errorMessage?.let { error ->
                UdbhashStatusBanner(
                    message = error,
                    tone = BannerTone.ERROR,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            uiState.infoMessage?.let { info ->
                UdbhashStatusBanner(
                    message = info,
                    tone = BannerTone.SUCCESS,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            when (uiState.selectedTab) {
                StaffDashboardTab.OVERVIEW -> {
                    StaffOverviewTab(
                        profile = profile,
                        uiState = uiState,
                        onCheckInClick = { viewModel.checkIn() },
                        onCheckOutClick = { uiState.todayAttendance?.id?.let { viewModel.checkOut(it) } },
                        onApplyLeaveClick = { showLeaveDialog = true },
                        onGoToDuties = { viewModel.selectTab(StaffDashboardTab.DUTIES) },
                        onDutyStatusChange = viewModel::updateDutyStatus
                    )
                }

                StaffDashboardTab.ATTENDANCE_LEAVE -> {
                    StaffAttendanceLeaveTab(
                        uiState = uiState,
                        onCheckInClick = { viewModel.checkIn() },
                        onCheckOutClick = { uiState.todayAttendance?.id?.let { viewModel.checkOut(it) } },
                        onApplyLeaveClick = { showLeaveDialog = true }
                    )
                }

                StaffDashboardTab.DUTIES -> {
                    StaffDutiesTab(
                        duties = uiState.duties,
                        onUpdateDutyStatus = viewModel::updateDutyStatus
                    )
                }

                StaffDashboardTab.PAYROLL_DOCS -> {
                    StaffPayrollAndDocsTab(
                        salaryRecords = uiState.salaryRecords,
                        documents = uiState.officialDocuments
                    )
                }

                StaffDashboardTab.ADMIN_NOTICES -> {
                    StaffAdminAndNoticesTab(
                        notices = uiState.schoolNotices,
                        holidays = uiState.holidays,
                        calendarEvents = calendarEvents,
                        onOpenCalendarClick = onOpenCalendarClick,
                        messages = uiState.adminMessages,
                        onSendMessageClick = { showMessageDialog = true }
                    )
                }
            }
        }
        }
    }

    if (showLeaveDialog) {
        StaffLeaveApplicationDialog(
            isSubmitting = uiState.isSubmittingLeave,
            onDismiss = { showLeaveDialog = false },
            onSubmit = { leaveType, start, end, days, reason ->
                viewModel.submitLeaveRequest(leaveType, start, end, days, reason)
                showLeaveDialog = false
            }
        )
    }

    if (showMessageDialog) {
        StaffSendMessageDialog(
            isSending = uiState.isSendingMessage,
            onDismiss = { showMessageDialog = false },
            onSubmit = { category, subject, message ->
                viewModel.sendAdminMessage(subject, message, category)
                showMessageDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffTopBar(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit
) {
    val branding = LocalAppBranding.current
    val bengali = isBengali()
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
                        text = "${branding.resolvedAppName(bengali)} — ${tr("স্টাফ ড্যাশবোর্ড", "Staff Dashboard")}",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "${profile.fullName} • ${branding.resolvedSchoolName(bengali)}",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = UdbhashCyan.copy(alpha = 0.12f),
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Text(
                    text = profile.schoolCode.ifBlank { "UD-SCH" },
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashAccentInk,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            IconButton(
                onClick = onSignOutClick,
                modifier = Modifier.testTag("staff_sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = localizedString(id = R.string.sign_out_button),
                    tint = UdbhashNavy
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = UdbhashPureWhite
        )
    )
}

@Composable
private fun StaffBottomNavBar(
    selectedTab: StaffDashboardTab,
    onTabSelect: (StaffDashboardTab) -> Unit
) {
    Column {
        HorizontalDivider(color = UdbhashCardBorder)
        NavigationBar(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("staff_bottom_nav"),
            containerColor = UdbhashPureWhite,
            tonalElevation = 0.dp
        ) {
        NavigationBarItem(
            selected = selectedTab == StaffDashboardTab.OVERVIEW,
            onClick = { onTabSelect(StaffDashboardTab.OVERVIEW) },
            icon = { Icon(Icons.Rounded.Work, contentDescription = null) },
            label = { Text(localizedString(id = R.string.staff_nav_overview), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("staff_tab_overview"),
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UdbhashAccentInk,
                selectedTextColor = UdbhashAccentInk,
                indicatorColor = UdbhashAccentInk.copy(alpha = 0.14f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == StaffDashboardTab.ATTENDANCE_LEAVE,
            onClick = { onTabSelect(StaffDashboardTab.ATTENDANCE_LEAVE) },
            icon = { Icon(Icons.Rounded.EventAvailable, contentDescription = null) },
            label = { Text(localizedString(id = R.string.staff_nav_attendance), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("staff_tab_attendance"),
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UdbhashAccentInk,
                selectedTextColor = UdbhashAccentInk,
                indicatorColor = UdbhashAccentInk.copy(alpha = 0.14f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == StaffDashboardTab.DUTIES,
            onClick = { onTabSelect(StaffDashboardTab.DUTIES) },
            icon = { Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null) },
            label = { Text(localizedString(id = R.string.staff_nav_duties), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("staff_tab_duties"),
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UdbhashAccentInk,
                selectedTextColor = UdbhashAccentInk,
                indicatorColor = UdbhashAccentInk.copy(alpha = 0.14f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == StaffDashboardTab.PAYROLL_DOCS,
            onClick = { onTabSelect(StaffDashboardTab.PAYROLL_DOCS) },
            icon = { Icon(Icons.Rounded.AccountBalance, contentDescription = null) },
            label = { Text(localizedString(id = R.string.staff_nav_payroll), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("staff_tab_payroll"),
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UdbhashAccentInk,
                selectedTextColor = UdbhashAccentInk,
                indicatorColor = UdbhashAccentInk.copy(alpha = 0.14f)
            )
        )
        NavigationBarItem(
            selected = selectedTab == StaffDashboardTab.ADMIN_NOTICES,
            onClick = { onTabSelect(StaffDashboardTab.ADMIN_NOTICES) },
            icon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
            label = { Text(localizedString(id = R.string.staff_nav_communication), fontFamily = BengaliFontFamily, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.testTag("staff_tab_communication"),
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = UdbhashAccentInk,
                selectedTextColor = UdbhashAccentInk,
                indicatorColor = UdbhashAccentInk.copy(alpha = 0.14f)
            )
        )
    }
    }
}

@Composable
private fun StaffSectionChipBar(
    selectedTab: StaffDashboardTab,
    onTabSelect: (StaffDashboardTab) -> Unit
) {
    val tabs = listOf(
        Triple(StaffDashboardTab.OVERVIEW, localizedString(id = R.string.staff_nav_overview), "staff_tab_overview"),
        Triple(StaffDashboardTab.ATTENDANCE_LEAVE, localizedString(id = R.string.staff_nav_attendance), "staff_tab_attendance"),
        Triple(StaffDashboardTab.DUTIES, localizedString(id = R.string.staff_nav_duties), "staff_tab_duties"),
        Triple(StaffDashboardTab.PAYROLL_DOCS, localizedString(id = R.string.staff_nav_payroll), "staff_tab_payroll"),
        Triple(StaffDashboardTab.ADMIN_NOTICES, localizedString(id = R.string.staff_nav_communication), "staff_tab_communication")
    )
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("staff_section_chip_bar"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tabs) { (tab, label, tag) ->
            val selected = selectedTab == tab
            FilterChip(
                selected = selected,
                onClick = { onTabSelect(tab) },
                label = {
                    Text(
                        text = label,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = UdbhashRoyalBlue,
                    selectedLabelColor = UdbhashOnPrimary,
                    containerColor = UdbhashPureWhite,
                    labelColor = UdbhashNavy
                ),
                border = BorderStroke(1.dp, if (selected) UdbhashRoyalBlue else UdbhashCardBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

// ---------------- TAB 1: OVERVIEW ----------------
@Composable
private fun StaffOverviewTab(
    profile: SchoolUserProfile,
    uiState: StaffDashboardUiState,
    onCheckInClick: () -> Unit,
    onCheckOutClick: () -> Unit,
    onApplyLeaveClick: () -> Unit,
    onGoToDuties: () -> Unit,
    onDutyStatusChange: (String, String) -> Unit
) {
    val overviewBranding = LocalAppBranding.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("staff_overview_content"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (overviewBranding.heroImages.isNotEmpty()) {
            item {
                DynamicHeroBannerSection(branding = overviewBranding)
            }
        }
        item {
            StaffProfileWelcomeCard(profile = profile)
        }

        item {
            StaffTodayAttendanceCard(
                todayRecord = uiState.todayAttendance,
                isCheckingIn = uiState.isCheckingIn,
                isCheckingOut = uiState.isCheckingOut,
                onCheckInClick = onCheckInClick,
                onCheckOutClick = onCheckOutClick
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = tr("মাসিক উপস্থিতি", "Monthly Attendance"),
                    value = tr("${uiState.monthlyPresentDays} দিন", "${uiState.monthlyPresentDays} days"),
                    icon = Icons.Rounded.EventAvailable,
                    color = com.example.ui.theme.IconGreen,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = tr("চলমান দায়িত্ব", "Active Duties"),
                    value = tr("${uiState.pendingDutiesCount} টি", "${uiState.pendingDutiesCount}"),
                    icon = Icons.Rounded.PendingActions,
                    color = com.example.ui.theme.IconOrange,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = tr("ছুটির আবেদন", "Leave Requests"),
                    value = tr("${uiState.pendingLeaveCount} টি", "${uiState.pendingLeaveCount}"),
                    icon = Icons.Rounded.HourglassBottom,
                    color = com.example.ui.theme.IconPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("গুরুত্বপূর্ণ দায়িত্বসমূহ", "Important Duties"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
                TextButton(onClick = onGoToDuties) {
                    Text(tr("সব দেখুন", "View All"), fontFamily = BengaliFontFamily, color = UdbhashAccentInk)
                }
            }
        }

        val topDuties = uiState.duties.take(3)
        if (topDuties.isEmpty()) {
            item {
                EmptyStateCard(
                    message = tr("বর্তমানে কোনো অনিষ্পন্ন দায়িত্ব নেই", "No pending duties at the moment"),
                    icon = Icons.Rounded.CheckCircle
                )
            }
        } else {
            items(topDuties) { duty ->
                DutyItemCard(duty = duty, onStatusChange = onDutyStatusChange)
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("সাম্প্রতিক নোটিশ ও বিজ্ঞপ্তি", "Recent Notices & Announcements"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
            }
        }

        val latestNotice = uiState.schoolNotices.firstOrNull()
        if (latestNotice != null) {
            item {
                NoticeCard(notice = latestNotice)
            }
        } else {
            item {
                EmptyStateCard(
                    message = tr("কোনো নতুন নোটিশ নেই", "No new notices"),
                    icon = Icons.Rounded.Notifications
                )
            }
        }
    }
}

// ---------------- TAB 2: ATTENDANCE & LEAVE ----------------
@Composable
private fun StaffAttendanceLeaveTab(
    uiState: StaffDashboardUiState,
    onCheckInClick: () -> Unit,
    onCheckOutClick: () -> Unit,
    onApplyLeaveClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("staff_attendance_leave_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            StaffTodayAttendanceCard(
                todayRecord = uiState.todayAttendance,
                isCheckingIn = uiState.isCheckingIn,
                isCheckingOut = uiState.isCheckingOut,
                onCheckInClick = onCheckInClick,
                onCheckOutClick = onCheckOutClick
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("ছুটি ব্যবস্থাপনা", "Leave Management"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
                Button(
                    onClick = onApplyLeaveClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary),
                    modifier = Modifier.testTag("staff_apply_leave_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = localizedString(id = R.string.staff_apply_leave),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp
                    )
                }
            }
        }

        val leaves = uiState.leaveRequests
        if (leaves.isEmpty()) {
            item {
                EmptyStateCard(
                    message = tr("কোনো ছুটির আবেদন রেকর্ড করা হয়নি", "No leave requests recorded"),
                    icon = Icons.Rounded.Event
                )
            }
        } else {
            items(leaves) { leave ->
                LeaveRequestCard(leave = leave)
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = tr("দৈনিক উপস্থিতি রেকর্ড", "Daily Attendance Log"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = UdbhashNavy
            )
        }

        val attendance = uiState.attendanceList
        if (attendance.isEmpty()) {
            item {
                EmptyStateCard(
                    message = tr("কোনো পূর্ববর্তী উপস্থিতি তথ্য পাওয়া যায়নি", "No previous attendance records found"),
                    icon = Icons.Rounded.Schedule
                )
            }
        } else {
            items(attendance) { record ->
                AttendanceRecordCard(record = record)
            }
        }
    }
}

// ---------------- TAB 3: ASSIGNED DUTIES ----------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StaffDutiesTab(
    duties: List<StaffAssignedDuty>,
    onUpdateDutyStatus: (String, String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredDuties = remember(duties, selectedFilter) {
        when (selectedFilter) {
            "PENDING" -> duties.filter { it.status == "PENDING" }
            "IN_PROGRESS" -> duties.filter { it.status == "IN_PROGRESS" }
            "COMPLETED" -> duties.filter { it.status == "COMPLETED" }
            else -> duties
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("staff_duties_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = localizedString(id = R.string.staff_duties_title),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr("প্রশাসন থেকে অর্পিত দৈনন্দিন কাজ ও দায়িত্ব পর্যবেক্ষণ করুন", "Track daily tasks and duties assigned by administration"),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { selectedFilter = "ALL" },
                    label = { Text(tr("সকল কাজ (${duties.size})", "All (${duties.size})"), fontFamily = BengaliFontFamily) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.12f), selectedLabelColor = UdbhashAccentInk)
                )
                FilterChip(
                    selected = selectedFilter == "PENDING",
                    onClick = { selectedFilter = "PENDING" },
                    label = { Text(tr("চলমান (${duties.count { it.status == "PENDING" }})", "Pending (${duties.count { it.status == "PENDING" }})"), fontFamily = BengaliFontFamily) }
                )
                FilterChip(
                    selected = selectedFilter == "IN_PROGRESS",
                    onClick = { selectedFilter = "IN_PROGRESS" },
                    label = { Text(tr("প্রক্রিয়াধীন (${duties.count { it.status == "IN_PROGRESS" }})", "In Progress (${duties.count { it.status == "IN_PROGRESS" }})"), fontFamily = BengaliFontFamily) }
                )
                FilterChip(
                    selected = selectedFilter == "COMPLETED",
                    onClick = { selectedFilter = "COMPLETED" },
                    label = { Text(tr("সম্পন্ন (${duties.count { it.status == "COMPLETED" }})", "Completed (${duties.count { it.status == "COMPLETED" }})"), fontFamily = BengaliFontFamily) }
                )
            }
        }

        if (filteredDuties.isEmpty()) {
            item {
                EmptyStateCard(
                    message = tr("এই ফিল্টারে কোনো দায়িত্ব পাওয়া যায়নি", "No duties match this filter"),
                    icon = Icons.Rounded.TaskAlt
                )
            }
        } else {
            items(filteredDuties) { duty ->
                DutyItemCard(duty = duty, onStatusChange = onUpdateDutyStatus)
            }
        }
    }
}

// ---------------- TAB 4: PAYROLL & DOCUMENTS ----------------
@Composable
private fun StaffPayrollAndDocsTab(
    salaryRecords: List<StaffSalaryRecord>,
    documents: List<OfficialDocument>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("staff_payroll_docs_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashSoftSurface,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = localizedString(id = R.string.staff_salary_title),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "বেতন প্রদান বিদ্যালয় প্রশাসনের হিসাব বিভাগ দ্বারা কঠোরভাবে নিয়ন্ত্রিত ও সুরক্ষিত।",
                                "Salary disbursement is strictly managed and secured by the school accounts department."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        }

        if (salaryRecords.isEmpty()) {
            item {
                EmptyStateCard(
                    message = tr("বর্তমানে কোনো বেতন স্লিপ পাওয়া যায়নি", "No salary slips available currently"),
                    icon = Icons.Rounded.AccountBalance
                )
            }
        } else {
            items(salaryRecords) { salary ->
                SalarySlipCard(salary = salary)
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = localizedString(id = R.string.staff_official_docs_title),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr("বিদ্যালয়ের নীতিমালা, নির্দেশিকা ও অফিস সার্কুলার", "School policies, guidelines, and office circulars"),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }

        if (documents.isEmpty()) {
            item {
                EmptyStateCard(
                    message = tr("কোনো প্রাতিষ্ঠানিক ডকুমেন্ট আপলোড করা হয়নি", "No official documents uploaded yet"),
                    icon = Icons.Rounded.Description
                )
            }
        } else {
            items(documents) { doc ->
                OfficialDocumentCard(document = doc)
            }
        }
    }
}

// ---------------- TAB 5: ADMIN CONNECT & NOTICES ----------------
@Composable
private fun StaffAdminAndNoticesTab(
    notices: List<SchoolNotice>,
    holidays: List<HolidayItem>,
    calendarEvents: List<com.example.model.CalendarEventRecord>,
    onOpenCalendarClick: () -> Unit,
    messages: List<StaffAdminMessage>,
    onSendMessageClick: () -> Unit
) {
    var selectedSubSection by remember { mutableStateOf("NOTICES") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("staff_communication_content")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSubSection == "NOTICES",
                onClick = { selectedSubSection = "NOTICES" },
                label = { Text(tr("নোটিশ বোর্ড (${notices.size})", "Notices (${notices.size})"), fontFamily = BengaliFontFamily) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.12f), selectedLabelColor = UdbhashAccentInk)
            )
            FilterChip(
                selected = selectedSubSection == "MESSAGES",
                onClick = { selectedSubSection = "MESSAGES" },
                label = { Text(tr("প্রশাসন যোগাযোগ (${messages.size})", "Admin Connect (${messages.size})"), fontFamily = BengaliFontFamily) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.12f), selectedLabelColor = UdbhashAccentInk)
            )
            FilterChip(
                selected = selectedSubSection == "HOLIDAYS",
                onClick = { selectedSubSection = "HOLIDAYS" },
                label = { Text(tr("ছুটির তালিকা", "Holidays"), fontFamily = BengaliFontFamily) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.12f), selectedLabelColor = UdbhashAccentInk)
            )
        }

        when (selectedSubSection) {
            "NOTICES" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (notices.isEmpty()) {
                        item {
                            EmptyStateCard(message = tr("কোনো বিজ্ঞপ্তি পাওয়া যায়নি", "No notices found"), icon = Icons.Rounded.Notifications)
                        }
                    } else {
                        items(notices) { notice ->
                            NoticeCard(notice = notice)
                        }
                    }
                }
            }

            "MESSAGES" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = onSendMessageClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("staff_open_message_dialog_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr("প্রশাসনের কাছে বার্তা / ইনকোয়ারি পাঠান", "Send Message / Inquiry to Administration"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (messages.isEmpty()) {
                        item {
                            EmptyStateCard(
                                message = tr("প্রশাসনের সাথে যোগাযোগের কোনো বার্তা নেই", "No messages with administration yet"),
                                icon = Icons.AutoMirrored.Rounded.Send
                            )
                        }
                    } else {
                        items(messages) { msg ->
                            AdminMessageCard(message = msg)
                        }
                    }
                }
            }

            "HOLIDAYS" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = onOpenCalendarClick,
                            colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("staff_open_full_calendar_button")
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr("সম্পূর্ণ একাডেমিক ক্যালেন্ডার দেখুন", "View Full Academic Calendar"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (calendarEvents.isNotEmpty()) {
                        items(calendarEvents) { ev ->
                            HolidayCard(
                                holiday = HolidayItem(
                                    date = ev.eventDate,
                                    titleBn = ev.title,
                                    titleEn = ev.resolvedCategory.titleEn,
                                    duration = ev.endDate.ifBlank { if (isBengali()) ev.resolvedCategory.titleBn else ev.resolvedCategory.titleEn }
                                )
                            )
                        }
                    }
                    items(holidays) { item ->
                        HolidayCard(holiday = item)
                    }
                }
            }
        }
    }
}

// ---------------- UI COMPONENTS ----------------

@Composable
private fun StaffProfileWelcomeCard(profile: SchoolUserProfile) {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = com.example.ui.theme.IconTeal.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = com.example.ui.theme.IconTeal,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        val cardBranding = LocalAppBranding.current
                        val cardBengali = isBengali()
                        Column {
                            Text(
                                text = "${cardBranding.resolvedAppName(cardBengali)} ${tr("ডিজিটাল ক্যাম্পাস", "Digital Campus")}",
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = com.example.ui.theme.IconTeal
                            )
                            Text(
                                text = profile.fullName,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = cardBranding.resolvedSchoolName(cardBengali),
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
                            text = if (isBengali()) profile.resolvedCategory.titleBn else profile.resolvedCategory.titleEn,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = UdbhashRoyalBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(
                    color = UdbhashCardBorder,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr(
                            "স্টাফ আইডি: ${profile.studentOrStaffId ?: profile.userId.take(8).uppercase()}",
                            "Staff ID: ${profile.studentOrStaffId ?: profile.userId.take(8).uppercase()}"
                        ),
                        fontFamily = BrandDisplayFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                    Text(
                        text = tr(
                            "বিভাগ: ${profile.department ?: "সাধারণ প্রশাসন"}",
                            "Dept: ${profile.department ?: "General Admin"}"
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

@Composable
private fun StaffTodayAttendanceCard(
    todayRecord: StaffAttendanceRecord?,
    isCheckingIn: Boolean,
    isCheckingOut: Boolean,
    onCheckInClick: () -> Unit,
    onCheckOutClick: () -> Unit
) {
    val todayFormatted = SimpleDateFormat("dd MMMM yyyy, EEEE", Locale.getDefault()).format(Date())

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        tint = UdbhashAccentInk
                    )
                    Text(
                        text = localizedString(id = R.string.staff_attendance_today),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                }

                Text(
                    text = todayFormatted,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }

            when {
                todayRecord == null -> {
                    Text(
                        text = tr(
                            "আজকের হাজিরা এখনও সম্পন্ন হয়নি। অনুগ্রহ করে কাজের শুরুতে চেক-ইন করুন।",
                            "Today's attendance is not yet recorded. Please check in to start your shift."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                    Button(
                        onClick = onCheckInClick,
                        enabled = !isCheckingIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("staff_check_in_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        )
                    ) {
                        if (isCheckingIn) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = UdbhashOnPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = localizedString(id = R.string.staff_check_in),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                todayRecord.checkOutTime == null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tr("চেক-ইন সময়: ${todayRecord.checkInTime}", "Check-in Time: ${todayRecord.checkInTime}"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = UdbhashSuccessGreen
                            )
                            Text(
                                text = tr("অবস্থা: কর্মক্ষেত্রে উপস্থিত", "Status: Active on Duty"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }

                        Button(
                            onClick = onCheckOutClick,
                            enabled = !isCheckingOut,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashActionDanger,
                                contentColor = UdbhashWhiteText
                            ),
                            modifier = Modifier.testTag("staff_check_out_button")
                        ) {
                            if (isCheckingOut) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = UdbhashWhiteText, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = localizedString(id = R.string.staff_check_out),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                else -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashSuccessBg,
                        border = BorderStroke(1.dp, UdbhashSuccessBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashSuccessGreen)
                            Column {
                                Text(
                                    text = tr("আজকের দায়িত্ব সম্পন্ন", "Check-out Completed"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = UdbhashSuccessGreen
                                )
                                Text(
                                    text = tr(
                                        "প্রবেশ: ${todayRecord.checkInTime} • প্রস্থান: ${todayRecord.checkOutTime}",
                                        "In: ${todayRecord.checkInTime} • Out: ${todayRecord.checkOutTime}"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                }
            }
            Text(
                text = value,
                fontFamily = BrandDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = UdbhashNavy
            )
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashSlateText
            )
        }
    }
}

@Composable
private fun DutyItemCard(
    duty: StaffAssignedDuty,
    onStatusChange: (String, String) -> Unit
) {
    val (priorityColor, priorityText) = when (duty.priority.uppercase()) {
        "HIGH" -> UdbhashDangerRed to tr("জরুরি", "High")
        "LOW" -> UdbhashAccentInk to tr("সাধারণ", "Low")
        else -> UdbhashWarningAmber to tr("মধ্যম", "Medium")
    }

    val (statusColor, statusText) = when (duty.status) {
        "COMPLETED" -> UdbhashSuccessGreen to tr("সম্পন্ন", "Completed")
        "IN_PROGRESS" -> UdbhashAccentInk to tr("চলমান", "In Progress")
        else -> UdbhashMutedText to tr("অপেক্ষমান", "Pending")
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = priorityColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = priorityText,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = priorityColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = statusText,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = duty.title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = UdbhashNavy
            )

            if (duty.description.isNotBlank()) {
                Text(
                    text = duty.description,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = UdbhashSlateText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("শেষ সময়: ${duty.dueDate} • নির্দেশক: ${duty.assignedBy}", "Due: ${duty.dueDate} • By: ${duty.assignedBy}"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashMutedText,
                    modifier = Modifier.weight(1f)
                )

                if (duty.status != "COMPLETED") {
                    TextButton(
                        onClick = {
                            val next = if (duty.status == "PENDING") "IN_PROGRESS" else "COMPLETED"
                            onStatusChange(duty.id, next)
                        },
                        modifier = Modifier.testTag("staff_duty_status_toggle")
                    ) {
                        Text(
                            text = if (duty.status == "PENDING") tr("শুরু করুন", "Start") else tr("সম্পন্ন করুন", "Complete"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = UdbhashAccentInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaveRequestCard(leave: StaffLeaveRequest) {
    val (statusColor, statusBg, statusText) = when (leave.status.uppercase()) {
        "APPROVED" -> Triple(UdbhashSuccessGreen, UdbhashSuccessBg, tr("অনুমোদিত", "Approved"))
        "REJECTED" -> Triple(UdbhashDangerRed, UdbhashDangerBg, tr("বাতিল", "Rejected"))
        else -> Triple(UdbhashWarningAmber, UdbhashWarningBg, tr("অপেক্ষমান", "Pending"))
    }

    val localizedLeaveType = when (leave.leaveType.uppercase()) {
        "CASUAL" -> tr("নৈমিত্তিক ছুটি", "Casual Leave")
        "MEDICAL" -> tr("চিকিৎসা ছুটি", "Medical Leave")
        "ANNUAL" -> tr("বার্ষিক ছুটি", "Annual Leave")
        else -> leave.leaveType
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("ছুটির ধরন: $localizedLeaveType", "Leave Type: $localizedLeaveType"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UdbhashNavy
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg
                ) {
                    Text(
                        text = statusText,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = tr(
                    "মেয়াদ: ${leave.startDate} হতে ${leave.endDate} (${leave.daysCount} দিন)",
                    "Duration: ${leave.startDate} to ${leave.endDate} (${leave.daysCount} days)"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashAccentInk
            )

            Text(
                text = tr("কারণ: ${leave.reason}", "Reason: ${leave.reason}"),
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashSlateText
            )

            leave.adminRemarks?.let { remarks ->
                Text(
                    text = tr("প্রশাসনের মন্তব্য: $remarks", "Admin Remarks: $remarks"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = UdbhashSuccessGreen
                )
            }
        }
    }
}

@Composable
private fun AttendanceRecordCard(record: StaffAttendanceRecord) {
    val localizedStatus = when (record.status.uppercase()) {
        "PRESENT" -> tr("উপস্থিত", "Present")
        "ABSENT" -> tr("অনুপস্থিত", "Absent")
        "LATE" -> tr("বিলম্বিত", "Late")
        else -> record.status
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = record.date,
                    fontFamily = BrandDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "প্রবেশ: ${record.checkInTime} • প্রস্থান: ${record.checkOutTime ?: "—"}",
                        "In: ${record.checkInTime} • Out: ${record.checkOutTime ?: "—"}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = UdbhashSuccessBg
            ) {
                Text(
                    text = localizedStatus,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = UdbhashSuccessGreen,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun SalarySlipCard(salary: StaffSalaryRecord) {
    val localizedPayStatus = when (salary.paymentStatus.uppercase()) {
        "PAID" -> tr("পরিশোধিত", "PAID")
        "PENDING" -> tr("প্রক্রিয়াধীন", "PENDING")
        else -> salary.paymentStatus
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = salary.month,
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr("পেমেন্ট মাধ্যম: ${salary.paymentMethod}", "Method: ${salary.paymentMethod}"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UdbhashSuccessBg
                ) {
                    Text(
                        text = localizedPayStatus,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashSuccessGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = UdbhashCardBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = tr("মূল বেতন:", "Basic Salary:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(text = "৳${salary.basicSalary.toInt()}", fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashNavy)
                }
                Column {
                    Text(text = tr("ভাতা:", "Allowance:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(text = "+ ৳${salary.allowance.toInt()}", fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashSuccessGreen)
                }
                Column {
                    Text(text = tr("কর্তন:", "Deductions:"), fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                    Text(text = "- ৳${salary.deductions.toInt()}", fontFamily = BengaliFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = UdbhashDangerRed)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = UdbhashSoftSurface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("সর্বমোট প্রদত্ত বেতন:", "Net Salary Paid:"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "৳${salary.netSalary.toInt()}",
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = UdbhashAccentInk
                    )
                }
            }

            if (salary.transactionRef.isNotBlank()) {
                Text(
                    text = tr("ট্রানজ্যাকশন আইডি: ${salary.transactionRef}", "Transaction Ref: ${salary.transactionRef}"),
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashMutedText
                )
            }
        }
    }
}

@Composable
private fun OfficialDocumentCardPreviewDialog(
    document: OfficialDocument,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        title = {
            Text(
                text = document.title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${document.fileType} • ${document.fileSize} • ${document.category}",
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashAccentInk
                )
                if (document.description.isNotBlank()) {
                    Text(
                        text = document.description,
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = tr("বন্ধ করুন", "Close"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashNavy
                )
            }
        }
    )
}

@Composable
private fun OfficialDocumentCard(document: OfficialDocument) {
    var showPreview by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showPreview = true },
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashDangerBg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = UdbhashDangerRed)
                    }
                }
                Column {
                    Text(
                        text = document.title,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "${document.fileType} • ${document.fileSize} • ${document.category}",
                        fontFamily = BrandDisplayFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashMutedText
                    )
                }
            }

            IconButton(onClick = { showPreview = true }) {
                Icon(Icons.Rounded.Download, contentDescription = localizedString(id = R.string.staff_view_doc), tint = UdbhashAccentInk)
            }
        }
    }
    if (showPreview) {
        OfficialDocumentCardPreviewDialog(document = document, onDismiss = { showPreview = false })
    }
}

@Composable
private fun NoticeCard(notice: SchoolNotice) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = UdbhashAccentInk.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = notice.category,
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = notice.publishedDate,
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashMutedText
                )
            }
            Text(
                text = notice.title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = UdbhashNavy
            )
            Text(
                text = notice.content,
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = UdbhashSlateText
            )
        }
    }
}

@Composable
private fun AdminMessageCard(message: StaffAdminMessage) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = message.subject,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = UdbhashNavy,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (message.status == "RESOLVED") UdbhashSuccessBg else UdbhashWarningBg
                ) {
                    Text(
                        text = if (message.status == "RESOLVED") tr("সমাধানকৃত", "Resolved") else tr("অপেক্ষমান", "Pending"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (message.status == "RESOLVED") UdbhashSuccessGreen else UdbhashWarningAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = message.message,
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )

            message.adminReply?.let { reply ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashSoftSurface
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = tr("প্রশাসনের উত্তর:", "Admin Reply:"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = UdbhashAccentInk
                        )
                        Text(
                            text = reply,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayCard(holiday: HolidayItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = if (holiday.isNational) UdbhashDangerRed else UdbhashAccentInk,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = if (isBengali()) holiday.titleBn else holiday.titleEn,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = holiday.duration,
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = UdbhashAccentInk.copy(alpha = 0.1f)
            ) {
                Text(
                    text = holiday.date,
                    fontFamily = BrandDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = UdbhashAccentInk,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyStateCard(message: String, icon: ImageVector) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashSoftSurface,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = UdbhashMutedText, modifier = Modifier.size(24.dp))
            Text(
                text = message,
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }
    }
}

// ---------------- DIALOGS ----------------

@Composable
private fun StaffLeaveApplicationDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Long, String) -> Unit
) {
    var leaveType by remember { mutableStateOf("CASUAL") }
    var startDate by remember { mutableStateOf("2026-12-18") }
    var endDate by remember { mutableStateOf("2026-12-19") }
    var daysCount by remember { mutableStateOf(2L) }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = localizedString(id = R.string.staff_apply_leave),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("ছুটির প্রকার নির্বাচন করুন:", "Select Leave Type:"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "CASUAL" to tr("নৈমিত্তিক", "Casual"),
                        "MEDICAL" to tr("চিকিৎসা", "Medical"),
                        "ANNUAL" to tr("বার্ষিক", "Annual")
                    ).forEach { (type, label) ->
                        FilterChip(
                            selected = leaveType == type,
                            onClick = { leaveType = type },
                            label = { Text(label, fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text(tr("শুরুর তারিখ (YYYY-MM-DD)", "Start Date (YYYY-MM-DD)"), fontFamily = BengaliFontFamily, fontSize = 13.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text(tr("শেষের তারিখ (YYYY-MM-DD)", "End Date (YYYY-MM-DD)"), fontFamily = BengaliFontFamily, fontSize = 13.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(tr("ছুটির সুনির্দিষ্ট কারণ লিখুন", "Enter Reason for Leave"), fontFamily = BengaliFontFamily, fontSize = 13.sp) },
                    minLines = 2,
                    maxLines = 4,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("staff_leave_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(leaveType, startDate, endDate, daysCount, reason) },
                enabled = !isSubmitting && reason.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("staff_submit_leave_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = UdbhashOnPrimary)
                } else {
                    Text(localizedString(id = R.string.staff_submit_leave_btn), fontFamily = BengaliFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun StaffSendMessageDialog(
    isSending: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var category by remember { mutableStateOf("GENERAL") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = tr("প্রশাসনের কাছে বার্তা পাঠান", "Send Message to Administration"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "GENERAL" to tr("সাধারণ", "General"),
                        "FACILITY" to tr("সরঞ্জাম", "Facilities"),
                        "PAYROLL" to tr("বেতন সংক্রান্ত", "Payroll")
                    ).forEach { (cat, label) ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(label, fontFamily = BengaliFontFamily, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(tr("বিষয়", "Subject"), fontFamily = BengaliFontFamily, fontSize = 13.sp) },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("staff_admin_subject_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(tr("বার্তা লিখুন", "Write Message"), fontFamily = BengaliFontFamily, fontSize = 13.sp) },
                    minLines = 3,
                    maxLines = 5,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 100.dp)
                        .testTag("staff_admin_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(category, subject, message) },
                enabled = !isSending && subject.isNotBlank() && message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("staff_send_message_button")
            ) {
                if (isSending) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = UdbhashOnPrimary)
                } else {
                    Text(localizedString(id = R.string.staff_send_message_btn), fontFamily = BengaliFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
