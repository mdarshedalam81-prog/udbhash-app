package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.SchoolUserProfile
import com.example.ui.dashboard.StaffViewModel
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StaffDutiesScreen(
    viewModel: StaffViewModel,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) { viewModel.ensureLoaded() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_stf_duties"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("আমার অর্পিত দায়িত্ব ও কার্যতালিকা", "My Assigned Duties & Checklist"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr(
                    "বিদ্যালয় প্রশাসন কর্তৃক অর্পিত দৈনন্দিন কাজ তদারকি করুন",
                    "Track daily tasks assigned by the school administration"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }

        if (uiState.duties.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Text(
                        text = tr(
                            "এই মুহূর্তে কোনো অর্পিত দায়িত্ব তালিকাভুক্ত নেই।",
                            "No assigned duties listed at the moment."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.duties, key = { it.id }) { duty ->
                val isCompleted = duty.status.equals("COMPLETED", ignoreCase = true)
                val isInProgress = duty.status.equals("IN_PROGRESS", ignoreCase = true)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = duty.title,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isCompleted) UdbhashSuccessBg else UdbhashWarningBg
                            ) {
                                Text(
                                    text = when {
                                        isCompleted -> tr("সম্পন্ন", "Completed")
                                        isInProgress -> tr("চলমান", "In Progress")
                                        else -> tr("অপেক্ষমান", "Pending")
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCompleted) UdbhashSuccessGreen else UdbhashWarningAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (duty.description.isNotBlank()) {
                            Text(text = duty.description, fontFamily = BengaliFontFamily, fontSize = 12.5.sp, color = UdbhashSlateText)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr("শেষ সময়: ${duty.dueDate}", "Due: ${duty.dueDate}"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                            if (!isCompleted) {
                                TextButton(
                                    onClick = {
                                        val next = if (isInProgress) "COMPLETED" else "IN_PROGRESS"
                                        viewModel.updateDutyStatus(duty.id, next)
                                    }
                                ) {
                                    Text(
                                        text = if (isInProgress) tr("সম্পন্ন করুন", "Mark Completed") else tr("শুরু করুন", "Start Task"),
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
        }
    }
}

@Composable
fun StaffAttendanceScreen(
    viewModel: StaffViewModel,
    profile: SchoolUserProfile = SchoolUserProfile(role = com.example.model.UserRole.STAFF.name),
    attendanceViewModel: com.example.ui.attendance.AttendanceViewModel? = null,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) { viewModel.ensureLoaded() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val todayAtt = uiState.todayAttendance
    val isCheckedIn = todayAtt != null
    val isCheckedOut = todayAtt?.checkOutTime != null
    var selectedSection by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stf_attendance")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.FilterChip(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                label = { Text(tr("দৈনিক চেক-ইন", "Daily Check-In"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("staff_att_checkin_tab")
            )
            androidx.compose.material3.FilterChip(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                label = { Text(tr("মাসিক হাজিরা রেকর্ড", "Monthly Attendance Log"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("staff_att_history_tab")
            )
        }

        if (selectedSection == 1) {
            com.example.ui.attendance.AttendanceDashboardScreen(
                userRole = com.example.model.UserRole.STAFF,
                profile = profile,
                viewModel = attendanceViewModel,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = tr("দৈনিক স্টাফ হাজিরা ও কর্মঘণ্টা", "Daily Staff Attendance & Working Hours"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = UdbhashNavy
                    )
                }
                uiState.infoMessage?.let { info ->
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashSuccessBg
                        ) {
                            Text(
                                text = info,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSuccessGreen,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                uiState.errorMessage?.let { err ->
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashDangerBg
                        ) {
                            Text(
                                text = err,
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashDangerRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = when {
                                    isCheckedOut -> tr("আজকের দায়িত্ব সম্পন্ন (চেক-আউট হয়েছে)", "Today's Duty Completed (Checked Out)")
                                    isCheckedIn -> tr("আজকের হাজিরা: কর্মক্ষেত্রে উপস্থিত", "Today's Attendance: Active on Duty")
                                    else -> tr("আজকের হাজিরা এখনও দেওয়া হয়নি", "Today's attendance has not been marked yet")
                                },
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isCheckedIn) UdbhashSuccessGreen else UdbhashWarningAmber
                            )
                            Text(
                                text = if (todayAtt != null) {
                                    tr(
                                        "চেক-ইন: ${todayAtt.checkInTime} | চেক-আউট: ${todayAtt.checkOutTime ?: "চলমান"}",
                                        "Check-in: ${todayAtt.checkInTime} | Check-out: ${todayAtt.checkOutTime ?: "Active"}"
                                    )
                                } else {
                                    tr(
                                        "অফিস সময়: সকাল ০৯:০০ - বিকাল ০৫:০০",
                                        "Office Hours: 09:00 AM - 05:00 PM"
                                    )
                                },
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                            if (!isCheckedOut) {
                                Button(
                                    onClick = {
                                        if (!isCheckedIn) {
                                            viewModel.checkIn()
                                        } else {
                                            todayAtt?.id?.let { viewModel.checkOut(it) }
                                        }
                                    },
                                    enabled = !uiState.isCheckingIn && !uiState.isCheckingOut,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCheckedIn) UdbhashActionDanger else UdbhashRoyalBlue,
                                        contentColor = if (isCheckedIn) UdbhashWhiteText else UdbhashOnPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("nav_staff_attendance_toggle_btn")
                                ) {
                                    Icon(
                                        if (isCheckedIn) Icons.AutoMirrored.Rounded.Logout else Icons.AutoMirrored.Rounded.Login,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isCheckedIn) tr("চেক-আউট সম্পন্ন করুন", "Complete Check-Out") else tr("চেক-ইন করুন", "Check-In"),
                                        fontFamily = BengaliFontFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffLeaveScreen(
    viewModel: StaffViewModel,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) { viewModel.ensureLoaded() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var reason by remember { mutableStateOf("") }
    var daysStr by remember { mutableStateOf("1") }
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_stf_leave"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("ছুটির আবেদন ও স্ট্যাটাস", "Leave Application & Status"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("নতুন ছুটির আবেদন তৈরি করুন:", "Create New Leave Request:"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = daysStr,
                        onValueChange = { daysStr = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text(tr("দিনের সংখ্যা", "Number of Days"), fontFamily = BengaliFontFamily, fontSize = 13.sp) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        placeholder = { Text(tr("ছুটির কারণ লিখুন...", "Enter leave reason..."), fontFamily = BengaliFontFamily, fontSize = 14.sp, color = UdbhashSlateText) },
                        textStyle = udbhashInputTextStyle(),
                        colors = udbhashInputColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .imePadding()
                    )
                    Button(
                        onClick = {
                            if (reason.isNotBlank()) {
                                viewModel.submitLeaveRequest(
                                    leaveType = "CASUAL",
                                    startDate = todayDate,
                                    endDate = todayDate,
                                    daysCount = daysStr.toLongOrNull()?.coerceAtLeast(1L) ?: 1L,
                                    reason = reason
                                )
                                reason = ""
                            }
                        },
                        enabled = !uiState.isSubmittingLeave && reason.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(text = tr("আবেদন জমা দিন", "Submit Application"), fontFamily = BengaliFontFamily)
                    }
                    uiState.infoMessage?.let { info ->
                        Text(
                            text = info,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSuccessGreen
                        )
                    }
                    uiState.errorMessage?.let { err ->
                        Text(
                            text = err,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashDangerRed
                        )
                    }
                }
            }
        }
        items(uiState.leaveRequests, key = { it.id }) { leave ->
            val statusColor = when (leave.status.uppercase()) {
                "APPROVED" -> UdbhashSuccessGreen
                "REJECTED" -> UdbhashDangerRed
                else -> UdbhashWarningAmber
            }
            val statusBg = when (leave.status.uppercase()) {
                "APPROVED" -> UdbhashSuccessBg
                "REJECTED" -> UdbhashDangerBg
                else -> UdbhashWarningBg
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${leave.startDate} (${leave.daysCount}d)",
                            fontFamily = BrandDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                        Surface(shape = RoundedCornerShape(6.dp), color = statusBg) {
                            Text(
                                text = leave.status,
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(text = leave.reason, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                }
            }
        }
    }
}

@Composable
fun StaffSalaryScreen(
    viewModel: StaffViewModel,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) { viewModel.ensureLoaded() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_stf_salary"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("বেতন ও পেমেন্ট হিস্ট্রি (রিড-অনলি)", "Salary & Payment History (Read-Only)"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = UdbhashNavy
            )
            Text(
                text = tr(
                    "প্রশাসন ও হিসাব বিভাগ কর্তৃক প্রদত্ত অফিশিয়াল পে-স্লিপ",
                    "Official payslips issued by the administration and accounts department"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }
        if (uiState.salaryRecords.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Text(
                        text = tr(
                            "এখনো কোনো বেতন বা পে-স্লিপ রেকর্ড প্রকাশিত হয়নি।",
                            "No salary or payslip records have been issued yet."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.salaryRecords, key = { it.id }) { salary ->
                val isPaid = salary.paymentStatus.equals("PAID", ignoreCase = true)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = salary.month,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = UdbhashNavy
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isPaid) UdbhashSuccessBg else UdbhashWarningBg
                            ) {
                                Text(
                                    text = if (isPaid) tr("পরিশোধিত", "PAID") else tr("প্রক্রিয়াধীন", "PENDING"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isPaid) UdbhashSuccessGreen else UdbhashWarningAmber,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = UdbhashCardBorder)
                        Text(
                            text = tr(
                                "মূল বেতন: ৳${salary.basicSalary.toInt()} | ভাতা: ৳${salary.allowance.toInt()} | কর্তন: ৳${salary.deductions.toInt()}",
                                "Basic: BDT ${salary.basicSalary.toInt()} | Allowances: BDT ${salary.allowance.toInt()} | Deductions: BDT ${salary.deductions.toInt()}"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                        Text(
                            text = tr(
                                "মোট প্রদত্ত বেতন: ৳${salary.netSalary.toInt()} (${salary.paymentMethod})",
                                "Net Paid Salary: BDT ${salary.netSalary.toInt()} (${salary.paymentMethod})"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashAccentInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaffNoticesScreen(
    viewModel: StaffViewModel,
    profile: SchoolUserProfile = SchoolUserProfile(role = com.example.model.UserRole.STAFF.name),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_stf_${profile.userId}",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = com.example.data.UnconfiguredCommunicationRepository(),
            fileGateway = com.example.data.NoOpCommunicationFileGateway(),
            preferencesRepository = com.example.data.InMemoryNotificationPreferencesRepository(),
            userProfile = profile
        )
    )
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_stf_notices")
    ) {
        com.example.ui.communication.NoticeBoardScreen(viewModel = resolvedViewModel)
    }
}

@Composable
fun StaffScheduleScreen(
    viewModel: StaffViewModel,
    profile: SchoolUserProfile = SchoolUserProfile(role = com.example.model.UserRole.STAFF.name),
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel? = null,
    modifier: Modifier = Modifier
) {
    var tab by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize().testTag("nav_screen_stf_schedule")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                label = { Text(tr("কর্মঘণ্টা ও শিফট", "Working Hours & Shifts"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("staff_shift_tab")
            )
            androidx.compose.material3.FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                label = { Text(tr("একাডেমিক ক্যালেন্ডার", "Academic Calendar"), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                modifier = Modifier.testTag("staff_calendar_tab")
            )
        }

        if (tab == 1) {
            if (routineViewModel != null) {
                com.example.ui.routine.RoutineCalendarDashboardScreen(
                    userRole = com.example.model.UserRole.STAFF,
                    profile = profile,
                    viewModel = routineViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                com.example.ui.routine.RoutineCalendarDashboardScreen(
                    userRole = com.example.model.UserRole.STAFF,
                    profile = profile,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val shifts = listOf(
                Triple(
                    tr("রবিবার - বৃহস্পতিবার", "Sunday - Thursday"),
                    tr("সকাল ০৯:০০ - বিকাল ০৫:০০", "09:00 AM - 05:00 PM"),
                    tr("নিয়মিত অফিস শিফট", "Regular Office Shift")
                ),
                Triple(
                    tr("শনিবার", "Saturday"),
                    tr("সকাল ১০:০০ - দুপুর ০২:০০", "10:00 AM - 02:00 PM"),
                    tr("বিশেষ ডিউটি ও প্রস্তুতি", "Special Duty & Preparation")
                ),
                Triple(
                    tr("শুক্রবার", "Friday"),
                    tr("সাপ্তাহিক ছুটি", "Weekly Holiday"),
                    tr("বন্ধ", "Closed")
                )
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = tr("কর্মঘণ্টা ও সাপ্তাহিক সময়সূচি", "Working Hours & Weekly Schedule"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = UdbhashNavy
                    )
                }
                items(shifts) { (day, time, desc) ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(text = day, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashNavy)
                                Text(text = desc, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
                            }
                            Text(text = time, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = UdbhashAccentInk)
                        }
                    }
                }
            }
        }
    }
}
