package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SchoolUserProfile
import com.example.ui.dashboard.StaffViewModel
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr

@Composable
fun StaffDutiesScreen(
    viewModel: StaffViewModel,
    modifier: Modifier = Modifier
) {
    val dutiesList = listOf(
        Triple(
            tr("ভর্তি ফরম যাচাই ও ডিজিটালাইজেশন", "Admission Form Verification & Digitization"),
            tr("নতুন শিক্ষাবর্ষের আবেদন ফরম ডাটাবেজে এন্ট্রি সম্পন্ন করুন।", "Complete entering new academic year application forms into the database."),
            "IN_PROGRESS"
        ),
        Triple(
            tr("কম্পিউটার ল্যাব সরঞ্জাম ইনভেন্টরি চেক", "Computer Lab Equipment Inventory Check"),
            tr("ল্যাব ০১ ও ০২ এর কিবোর্ড, মাউস ও ইউপিএস নিরীক্ষা রিপোর্ট।", "Audit report for keyboards, mice, and UPS units in Labs 01 and 02."),
            "PENDING"
        ),
        Triple(
            tr("লাইব্রেরি রেজিস্টার বই ক্যাটালগিং", "Library Register Book Cataloging"),
            tr("নতুন প্রাপ্ত বইসমূহের এন্ট্রি ও বারকোড ট্যাগ লাগানো।", "Entry and barcode tagging of newly received books."),
            "COMPLETED"
        )
    )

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

        items(dutiesList) { (title, desc, status) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = title, fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UdbhashNavy, modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (status == "COMPLETED") UdbhashSuccessBg else UdbhashWarningBg
                        ) {
                            Text(
                                text = when (status) {
                                    "COMPLETED" -> tr("সম্পন্ন", "Completed")
                                    "IN_PROGRESS" -> tr("চলমান", "In Progress")
                                    else -> tr("অপেক্ষমান", "Pending")
                                },
                                fontFamily = BengaliFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (status == "COMPLETED") UdbhashSuccessGreen else UdbhashWarningAmber,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(text = desc, fontFamily = BengaliFontFamily, fontSize = 12.sp, color = UdbhashSlateText)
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
    var isCheckedIn by remember { mutableStateOf(true) }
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
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isCheckedIn) {
                                    tr("আজকের হাজিরা: কর্মক্ষেত্রে উপস্থিত", "Today's Attendance: Active on Duty")
                                } else {
                                    tr("আজকের হাজিরা এখনও দেওয়া হয়নি", "Today's attendance has not been marked yet")
                                },
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isCheckedIn) UdbhashSuccessGreen else UdbhashWarningAmber
                            )
                            Text(
                                text = tr(
                                    "চেক-ইন সময়: সকাল ০৮:৪০ | অফিস সময়: সকাল ০৯:০০ - বিকাল ০৫:০০",
                                    "Check-in: 08:40 AM | Office Hours: 09:00 AM - 05:00 PM"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                            Button(
                                onClick = { isCheckedIn = !isCheckedIn },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCheckedIn) UdbhashActionDanger else UdbhashRoyalBlue,
                                    contentColor = UdbhashWhiteText
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("nav_staff_attendance_toggle_btn")
                            ) {
                                Icon(if (isCheckedIn) Icons.AutoMirrored.Rounded.Logout else Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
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

@Composable
fun StaffLeaveScreen(
    viewModel: StaffViewModel,
    modifier: Modifier = Modifier
) {
    var reason by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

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
                        value = reason,
                        onValueChange = { reason = it },
                        placeholder = { Text(tr("ছুটির কারণ ও মেয়াদ লিখুন...", "Enter leave reason and duration..."), fontFamily = BengaliFontFamily) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { if (reason.isNotBlank()) { submitted = true; reason = "" } },
                        colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = tr("আবেদন জমা দিন", "Submit Application"), fontFamily = BengaliFontFamily)
                    }
                    if (submitted) {
                        Text(
                            text = tr(
                                "ছুটির আবেদনটি বিদ্যালয় প্রশাসনে পাঠানো হয়েছে (অনুমোদন অপেক্ষমান)।",
                                "Leave request has been sent to school administration (Pending Approval)."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSuccessGreen
                        )
                    }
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
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tr("মাসিক বেতন — ডিসেম্বর ২০২৬", "Monthly Salary — December 2026"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                        Surface(shape = RoundedCornerShape(8.dp), color = UdbhashSuccessBg) {
                            Text(
                                text = tr("পরিশোধিত", "PAID"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = UdbhashSuccessGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = tr(
                            "মূল বেতন: ৳২০,০০০ | বাড়িভাড়া ও ভাতা: ৳৫,০০০ | কর্তন: ৳৫০০",
                            "Basic: BDT 20,000 | Allowances: BDT 5,000 | Deductions: BDT 500"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashSlateText
                    )
                    Text(
                        text = tr(
                            "মোট প্রদত্ত বেতন: ৳২৪,৫০০ (ব্যাংক ট্রান্সফার)",
                            "Net Paid Salary: BDT 24,500 (Bank Transfer)"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashRoyalBlue
                    )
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
                            Text(text = time, fontFamily = BrandDisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = UdbhashRoyalBlue)
                        }
                    }
                }
            }
        }
    }
}
