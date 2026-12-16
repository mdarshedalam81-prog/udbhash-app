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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.tr
import kotlinx.coroutines.launch

@Composable
fun AdmStudentsScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: com.example.ui.student.StudentManagementViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = com.example.ui.student.StudentManagementViewModel.Factory.forContext(context)
    )
    var currentSubScreen by remember { mutableStateOf("DIRECTORY") }
    var selectedStudent by remember { mutableStateOf<com.example.model.StudentRecord?>(null) }

    when (currentSubScreen) {
        "ADMISSION" -> com.example.ui.student.StudentAdmissionScreen(
            viewModel = viewModel,
            onBack = { currentSubScreen = "DIRECTORY" },
            modifier = modifier
        )
        "PROFILE" -> selectedStudent?.let { student ->
            com.example.ui.student.StudentProfileScreen(
                student = student,
                viewModel = viewModel,
                onBack = { currentSubScreen = "DIRECTORY" },
                modifier = modifier
            )
        } ?: com.example.ui.student.StudentDirectoryScreen(
            viewModel = viewModel,
            onNavigateToAdmission = { currentSubScreen = "ADMISSION" },
            onNavigateToProfile = { student ->
                selectedStudent = student
                currentSubScreen = "PROFILE"
            },
            onNavigateToPromotion = { currentSubScreen = "PROMOTION" },
            modifier = modifier
        )
        "PROMOTION" -> com.example.ui.student.StudentPromotionScreen(
            viewModel = viewModel,
            onBack = { currentSubScreen = "DIRECTORY" },
            modifier = modifier
        )
        else -> com.example.ui.student.StudentDirectoryScreen(
            viewModel = viewModel,
            onNavigateToAdmission = { currentSubScreen = "ADMISSION" },
            onNavigateToProfile = { student ->
                selectedStudent = student
                currentSubScreen = "PROFILE"
            },
            onNavigateToPromotion = { currentSubScreen = "PROMOTION" },
            modifier = modifier
        )
    }
}


@Composable
fun AdmTeachersScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: com.example.ui.teacher.TeacherManagementViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = com.example.ui.teacher.TeacherManagementViewModel.Factory.forContext(context)
    )
    var currentSubScreen by remember { mutableStateOf("DIRECTORY") }
    var selectedTeacher by remember { mutableStateOf<com.example.model.TeacherRecord?>(null) }

    when (currentSubScreen) {
        "ADMISSION" -> com.example.ui.teacher.TeacherAdmissionScreen(
            viewModel = viewModel,
            onBack = { currentSubScreen = "DIRECTORY" },
            modifier = modifier
        )
        "PROFILE" -> selectedTeacher?.let { teacher ->
            com.example.ui.teacher.TeacherProfileScreen(
                teacher = teacher,
                viewModel = viewModel,
                onBack = { currentSubScreen = "DIRECTORY" },
                modifier = modifier
            )
        } ?: com.example.ui.teacher.TeacherDirectoryScreen(
            viewModel = viewModel,
            onNavigateToAdmission = { currentSubScreen = "ADMISSION" },
            onNavigateToProfile = { teacher ->
                selectedTeacher = teacher
                currentSubScreen = "PROFILE"
            },
            modifier = modifier
        )
        else -> com.example.ui.teacher.TeacherDirectoryScreen(
            viewModel = viewModel,
            onNavigateToAdmission = { currentSubScreen = "ADMISSION" },
            onNavigateToProfile = { teacher ->
                selectedTeacher = teacher
                currentSubScreen = "PROFILE"
            },
            modifier = modifier
        )
    }
}


@Composable
fun AdmStaffScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: com.example.ui.staff.StaffManagementViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = com.example.ui.staff.StaffManagementViewModel.Factory.forContext(context)
    )
    var currentSubScreen by remember { mutableStateOf("DIRECTORY") }
    var selectedStaff by remember { mutableStateOf<com.example.model.StaffRecord?>(null) }

    when (currentSubScreen) {
        "ADMISSION" -> com.example.ui.staff.StaffAdmissionScreen(
            viewModel = viewModel,
            onBack = { currentSubScreen = "DIRECTORY" },
            modifier = modifier
        )
        "PROFILE" -> selectedStaff?.let { staff ->
            com.example.ui.staff.StaffProfileScreen(
                staff = staff,
                viewModel = viewModel,
                onBack = { currentSubScreen = "DIRECTORY" },
                modifier = modifier
            )
        } ?: com.example.ui.staff.StaffDirectoryScreen(
            viewModel = viewModel,
            onNavigateToAdmission = { currentSubScreen = "ADMISSION" },
            onNavigateToProfile = { staff ->
                selectedStaff = staff
                currentSubScreen = "PROFILE"
            },
            modifier = modifier
        )
        else -> com.example.ui.staff.StaffDirectoryScreen(
            viewModel = viewModel,
            onNavigateToAdmission = { currentSubScreen = "ADMISSION" },
            onNavigateToProfile = { staff ->
                selectedStaff = staff
                currentSubScreen = "PROFILE"
            },
            modifier = modifier
        )
    }
}


@Composable
fun AdmAdmissionsScreen(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val userRepository = remember(context) { com.example.data.FirebaseSchoolUserRepository(context.applicationContext) }
    val requestsFlow = remember(userRepository) { userRepository.observeRegistrationRequests() }
    val allRequests by requestsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var selectedFilter by remember { mutableStateOf("PENDING") }
    var busyUserId by remember { mutableStateOf<String?>(null) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val filteredRequests = remember(allRequests, selectedFilter) {
        when (selectedFilter) {
            "PENDING" -> allRequests.filter { it.status.equals("PENDING", ignoreCase = true) }
            "APPROVED" -> allRequests.filter { it.status.equals("APPROVED", ignoreCase = true) }
            else -> allRequests
        }
    }
    val pendingCount = allRequests.count { it.status.equals("PENDING", ignoreCase = true) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_adm_admissions"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("নিবন্ধন ও অ্যাকাউন্ট অনুমোদন", "Registration & Account Approvals"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(
                    "শিক্ষক, স্টাফ, অভিভাবক ও শিক্ষার্থীরা Gmail দিয়ে সাইন-ইন করলে এখানে আবেদনগুলো দেখা যাবে।",
                    "Teacher, Staff, Guardian, and Student Gmail sign-in requests appear here for approval."
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.FilterChip(
                    selected = selectedFilter == "PENDING",
                    onClick = { selectedFilter = "PENDING" },
                    modifier = Modifier.testTag("adm_admissions_filter_pending"),
                    label = {
                        Text(
                            text = tr("অপেক্ষমান ($pendingCount)", "Pending ($pendingCount)"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                )
                androidx.compose.material3.FilterChip(
                    selected = selectedFilter == "APPROVED",
                    onClick = { selectedFilter = "APPROVED" },
                    modifier = Modifier.testTag("adm_admissions_filter_approved"),
                    label = {
                        Text(
                            text = tr("অনুমোদিত", "Approved"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                )
                androidx.compose.material3.FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { selectedFilter = "ALL" },
                    modifier = Modifier.testTag("adm_admissions_filter_all"),
                    label = {
                        Text(
                            text = tr("সকল (${allRequests.size})", "All (${allRequests.size})"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }

        feedbackMessage?.let { msg ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashAccentInk.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = msg,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (filteredRequests.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr("এই তালিকায় কোনো আবেদন নেই", "No registration requests in this view"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = tr(
                                "নতুন শিক্ষক, স্টাফ, অভিভাবক বা শিক্ষার্থী Gmail দিয়ে সাইন-ইন করে প্রোফাইল জমা দিলে সাথে সাথে এখানে চলে আসবে।",
                                "When a new Teacher, Staff, Guardian, or Student signs in with Gmail and submits their profile, it will appear here automatically."
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        } else {
            items(filteredRequests, key = { it.userId }) { req ->
                val resolvedRole = com.example.model.UserRole.fromRaw(req.role)
                val resolvedStatus = com.example.model.AccountStatus.fromRaw(req.status)
                val isBusy = busyUserId == req.userId
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = req.fullName,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr(
                                        "${resolvedRole.titleBn} • কোড: ${req.schoolCode} • ${req.mobileNumber}",
                                        "${resolvedRole.titleEn} • Code: ${req.schoolCode} • ${req.mobileNumber}"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (resolvedStatus) {
                                    com.example.model.AccountStatus.APPROVED -> com.example.ui.theme.UdbhashSuccessBg
                                    com.example.model.AccountStatus.REJECTED -> com.example.ui.theme.UdbhashDangerBg
                                    else -> com.example.ui.theme.UdbhashWarningBg
                                }
                            ) {
                                Text(
                                    text = when (resolvedStatus) {
                                        com.example.model.AccountStatus.APPROVED -> tr("অনুমোদিত", "Approved")
                                        com.example.model.AccountStatus.REJECTED -> tr("প্রত্যাখ্যাত", "Rejected")
                                        else -> tr("অপেক্ষমান", "Pending")
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = when (resolvedStatus) {
                                        com.example.model.AccountStatus.APPROVED -> com.example.ui.theme.UdbhashSuccessGreen
                                        com.example.model.AccountStatus.REJECTED -> com.example.ui.theme.UdbhashDangerRed
                                        else -> com.example.ui.theme.UdbhashWarningAmber
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (resolvedStatus == com.example.model.AccountStatus.PENDING) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        busyUserId = req.userId
                                        feedbackMessage = null
                                        scope.launch {
                                            val result = userRepository.updateRegistrationStatus(
                                                req.userId,
                                                com.example.model.AccountStatus.APPROVED
                                            )
                                            busyUserId = null
                                            feedbackMessage = if (result.isSuccess) {
                                                com.example.ui.theme.trStatic("${req.fullName}-এর অ্যাকাউন্ট অনুমোদিত হয়েছে।", "${req.fullName}'s account has been approved.")
                                            } else {
                                                com.example.ui.theme.trStatic("অনুমোদন সম্পন্ন করা যায়নি। আবার চেষ্টা করুন।", "Could not approve account. Please try again.")
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.UdbhashSuccessGreen),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("adm_approve_${req.userId}")
                                ) {
                                    Text(
                                        text = tr("অনুমোদন করুন", "Approve"),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Color.White
                                    )
                                }
                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        busyUserId = req.userId
                                        feedbackMessage = null
                                        scope.launch {
                                            val result = userRepository.updateRegistrationStatus(
                                                req.userId,
                                                com.example.model.AccountStatus.REJECTED
                                            )
                                            busyUserId = null
                                            feedbackMessage = if (result.isSuccess) {
                                                com.example.ui.theme.trStatic("${req.fullName}-এর আবেদন প্রত্যাখ্যান করা হয়েছে।", "${req.fullName}'s request has been rejected.")
                                            } else {
                                                com.example.ui.theme.trStatic("প্রত্যাখ্যান সম্পন্ন করা যায়নি। আবার চেষ্টা করুন।", "Could not reject request. Please try again.")
                                            }
                                        }
                                    },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("adm_reject_${req.userId}")
                                ) {
                                    Text(
                                        text = tr("প্রত্যাখ্যান", "Reject"),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = com.example.ui.theme.UdbhashDangerRed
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
fun AdmClassesSectionsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.SCHOOL_ADMIN.name),
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel? = null,
    initialMode: Int = 0,
    modifier: Modifier = Modifier
) {
    var mode by remember(initialMode) { androidx.compose.runtime.mutableIntStateOf(initialMode) }

    androidx.activity.compose.BackHandler(enabled = mode != 0) {
        mode = 0
    }

    Column(modifier = modifier.fillMaxSize().testTag("nav_screen_adm_classes")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.material3.FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = {
                    Text(
                        text = tr("একাডেমিক কাঠামো", "Academic Structure"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                },
                modifier = Modifier.testTag("adm_classes_structure_tab")
            )
            androidx.compose.material3.FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = {
                    Text(
                        text = tr("ক্লাস রুটিন ও ক্যালেন্ডার", "Class Routine & Calendar"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                },
                modifier = Modifier.testTag("adm_classes_routine_tab")
            )
        }

        if (mode == 0) {
            com.example.ui.academic.AcademicStructureDashboardScreen(modifier = Modifier.fillMaxSize())
        } else if (routineViewModel != null) {
            com.example.ui.routine.RoutineCalendarDashboardScreen(
                userRole = com.example.model.UserRole.SCHOOL_ADMIN,
                profile = profile,
                viewModel = routineViewModel,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            com.example.ui.routine.RoutineCalendarDashboardScreen(
                userRole = com.example.model.UserRole.SCHOOL_ADMIN,
                profile = profile,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


@Composable
fun AdmAttendanceScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.SCHOOL_ADMIN.name),
    attendanceViewModel: com.example.ui.attendance.AttendanceViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_adm_attendance")
    ) {
        com.example.ui.attendance.AttendanceDashboardScreen(
            userRole = com.example.model.UserRole.SCHOOL_ADMIN,
            profile = profile,
            viewModel = attendanceViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AdmExamsResultsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.SCHOOL_ADMIN.name),
    examViewModel: com.example.ui.exam.ExamViewModel? = null,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_adm_exams")
    ) {
        com.example.ui.exam.ExamResultDashboardScreen(
            userRole = com.example.model.UserRole.SCHOOL_ADMIN,
            profile = profile,
            viewModel = examViewModel,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AdmFeesPaymentsScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.SCHOOL_ADMIN.name),
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_adm_fees")
    ) {
        com.example.ui.fee.FeeDashboardScreen(
            userRole = com.example.model.UserRole.SCHOOL_ADMIN,
            profile = profile,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AdmNoticesScreen(
    profile: com.example.model.SchoolUserProfile = com.example.model.SchoolUserProfile(role = com.example.model.UserRole.SCHOOL_ADMIN.name),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_adm_${profile.userId}",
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
            .testTag("nav_screen_adm_notices")
    ) {
        com.example.ui.communication.NoticeBoardScreen(viewModel = resolvedViewModel)
    }
}

@Composable
fun AdmReportsScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("nav_screen_adm_reports"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr("প্রাতিষ্ঠানিক প্রতিবেদন ও অডিট রিপোর্ট", "Institutional Reports & Audit Summary"),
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
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tr("বার্ষিক প্রাতিষ্ঠানিক পর্যালোচনা ২০২৬", "Annual Institutional Review 2026"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "একাডেমিক সাফল্য, শিক্ষক-শিক্ষার্থী অনুপাত এবং অবকাঠামোগত উন্নয়ন সূচক বিশ্লেষিত হয়েছে।",
                            "Academic achievements, teacher-student ratio, and infrastructure growth metrics have been analyzed."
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
