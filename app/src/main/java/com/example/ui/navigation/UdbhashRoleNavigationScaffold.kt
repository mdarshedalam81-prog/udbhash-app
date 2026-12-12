package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.dashboard.GuardianDashboardScreen
import com.example.ui.dashboard.SchoolAdminDashboardScreen
import com.example.ui.dashboard.StaffDashboardScreen
import com.example.ui.dashboard.StaffViewModel
import com.example.ui.dashboard.StudentDashboardScreen
import com.example.ui.dashboard.SuperAdminDashboardScreen
import com.example.ui.dashboard.TeacherDashboardScreen
import com.example.ui.theme.ActiveThemeStatusBadge
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.LanguageTogglePill
import com.example.ui.theme.ThemeTogglePill
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDarkLight
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UdbhashRoleNavigationScaffold(
    profile: SchoolUserProfile,
    staffViewModel: StaffViewModel,
    onSignOutClick: () -> Unit,
    routineRepository: com.example.data.RoutineCalendarRepository? = null,
    attendanceRepository: com.example.data.AttendanceRepository? = null,
    examRepository: com.example.data.ExamRepository? = null,
    homeworkRepository: com.example.data.HomeworkRepository? = null,
    communicationRepository: com.example.data.CommunicationRepository? = null,
    communicationFileGateway: com.example.data.CommunicationFileGateway? = null,
    notificationPreferencesRepository: com.example.data.NotificationPreferencesRepository? = null,
    deepLink: com.example.model.CommunicationDeepLink? = null,
    onDeepLinkConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var currentRole by remember(profile.resolvedRole) { mutableStateOf(profile.resolvedRole) }
    var currentRoute by remember(currentRole) { mutableStateOf(UdbhashNavigationRegistry.DASHBOARD.route) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val isFirebaseInitialized = remember(context) {
        com.google.firebase.FirebaseApp.getApps(context.applicationContext).isNotEmpty()
    }

    val resolvedRoutineRepo = remember(context, routineRepository, isFirebaseInitialized) {
        routineRepository ?: if (isFirebaseInitialized) {
            com.example.data.FirebaseRoutineCalendarRepository(context.applicationContext)
        } else {
            UnconfiguredRoutineRepository()
        }
    }

    val resolvedAttendanceRepo = remember(context, attendanceRepository, isFirebaseInitialized) {
        attendanceRepository ?: if (isFirebaseInitialized) {
            com.example.data.FirebaseAttendanceRepository(context.applicationContext)
        } else {
            com.example.ui.attendance.UnconfiguredAttendanceRepository()
        }
    }

    val routineViewModel: com.example.ui.routine.RoutineCalendarViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        key = "nav_routine_vm_${profile.userId}_${currentRole.name}",
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return com.example.ui.routine.RoutineCalendarViewModel(
                    repository = resolvedRoutineRepo,
                    userRole = currentRole,
                    profile = profile
                ) as T
            }
        }
    )
    val routineUiState by routineViewModel.uiState.collectAsStateWithLifecycle()

    val attendanceViewModel: com.example.ui.attendance.AttendanceViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        key = "nav_attendance_vm_${profile.userId}_${currentRole.name}",
        factory = com.example.ui.attendance.AttendanceViewModel.Factory(
            repository = resolvedAttendanceRepo,
            userRole = currentRole,
            profile = profile
        )
    )
    val attendanceUiState by attendanceViewModel.uiState.collectAsStateWithLifecycle()

    val resolvedExamRepo = remember(context, examRepository, isFirebaseInitialized) {
        examRepository ?: if (isFirebaseInitialized) {
            com.example.data.FirebaseExamRepository(context.applicationContext)
        } else {
            com.example.ui.exam.UnconfiguredExamRepository()
        }
    }

    val examViewModel: com.example.ui.exam.ExamViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        key = "nav_exam_vm_${profile.userId}_${currentRole.name}",
        factory = com.example.ui.exam.ExamViewModel.Factory(
            repository = resolvedExamRepo,
            userRole = currentRole,
            profile = profile
        )
    )
    val examUiState by examViewModel.uiState.collectAsStateWithLifecycle()

    val resolvedHomeworkRepo = remember(context, homeworkRepository, isFirebaseInitialized) {
        homeworkRepository ?: if (isFirebaseInitialized) {
            com.example.data.FirebaseHomeworkRepository(context.applicationContext)
        } else {
            com.example.ui.homework.UnconfiguredHomeworkRepository()
        }
    }

    val homeworkViewModel: com.example.ui.homework.HomeworkViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        key = "nav_homework_vm_${profile.userId}_${currentRole.name}",
        factory = com.example.ui.homework.HomeworkViewModel.Factory(
            repository = resolvedHomeworkRepo,
            userRole = currentRole,
            profile = profile,
            appContext = context.applicationContext
        )
    )
    val homeworkUiState by homeworkViewModel.uiState.collectAsStateWithLifecycle()

    val resolvedCommRepo = remember(context, communicationRepository, isFirebaseInitialized) {
        communicationRepository ?: if (isFirebaseInitialized) {
            com.example.data.FirebaseCommunicationRepository(context.applicationContext)
        } else {
            com.example.data.UnconfiguredCommunicationRepository()
        }
    }

    val resolvedFileGateway = remember(context, communicationFileGateway, isFirebaseInitialized) {
        communicationFileGateway ?: if (isFirebaseInitialized) {
            com.example.data.FirebaseCommunicationFileGateway(context.applicationContext)
        } else {
            com.example.data.NoOpCommunicationFileGateway()
        }
    }

    val resolvedPrefsRepo = remember(context, notificationPreferencesRepository, isFirebaseInitialized) {
        notificationPreferencesRepository ?: if (isFirebaseInitialized) {
            com.example.data.DataStoreNotificationPreferencesRepository(context.applicationContext)
        } else {
            com.example.data.InMemoryNotificationPreferencesRepository()
        }
    }

    val activeProfileForRole = remember(profile, currentRole) {
        if (currentRole == profile.resolvedRole) profile else profile.copy(role = currentRole.name)
    }

    val communicationViewModel: com.example.ui.communication.CommunicationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        key = "nav_comm_vm_${profile.userId}_${currentRole.name}",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = resolvedCommRepo,
            fileGateway = resolvedFileGateway,
            preferencesRepository = resolvedPrefsRepo,
            userProfile = activeProfileForRole,
            initialNoticeId = deepLink?.noticeId.orEmpty(),
            initialThreadId = deepLink?.threadId.orEmpty(),
            onLocalNotificationDispatch = { item, prefs ->
                if (isFirebaseInitialized) {
                    com.example.messaging.UdbhashNotificationManager.dispatchLocalNotificationIfEligible(
                        context = context.applicationContext,
                        dedupeKey = item.dedupeKey,
                        title = item.title,
                        body = item.message,
                        eventType = item.eventType,
                        priority = item.priority,
                        deepLink = com.example.model.CommunicationDeepLink(
                            route = item.deepLinkRoute.ifBlank {
                                com.example.model.NoticeExpiryHelper.defaultRouteForEvent(
                                    role = currentRole,
                                    eventType = item.eventType
                                )
                            },
                            noticeId = if (item.category == com.example.model.NotificationCenterFilter.NOTICE || item.category == com.example.model.NotificationCenterFilter.URGENT) item.relatedEntityId else "",
                            threadId = if (item.category == com.example.model.NotificationCenterFilter.MESSAGE) item.relatedEntityId else ""
                        ),
                        preferences = prefs
                    )
                }
            }
        )
    )
    val communicationUiState by communicationViewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(deepLink, currentRole) {
        if (deepLink != null) {
            val targetRoute = when {
                deepLink.threadId.isNotBlank() -> UdbhashNavigationRegistry.MESSAGES.route
                deepLink.noticeId.isNotBlank() && deepLink.route.isBlank() ->
                    com.example.model.NoticeExpiryHelper.noticeRouteForRole(currentRole)
                deepLink.route.isNotBlank() -> deepLink.route
                else -> UdbhashNavigationRegistry.NOTIFICATIONS.route
            }
            currentRoute = targetRoute
            communicationViewModel.setDeepLinkTargets(
                noticeId = deepLink.noticeId,
                threadId = deepLink.threadId
            )
            onDeepLinkConsumed()
        }
    }

    // Intercept Back button:
    // 1. If drawer is open, close it.
    // 2. If on sub-screen, go back to role dashboard.
    BackHandler(enabled = drawerState.isOpen || currentRoute != UdbhashNavigationRegistry.DASHBOARD.route) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else if (currentRoute != UdbhashNavigationRegistry.DASHBOARD.route) {
            currentRoute = UdbhashNavigationRegistry.DASHBOARD.route
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = UdbhashPureWhite,
                modifier = Modifier
                    .width(320.dp)
                    .fillMaxHeight()
                    .testTag("app_navigation_drawer")
            ) {
                DrawerHeaderSection(profile = profile, activeRole = currentRole)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = localizedString(id = R.string.nav_section_modules),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashRoyalBlue,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    // Role-specific items
                    val roleItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(currentRole)
                    for (item in roleItems) {
                        val isSelected = currentRoute == item.route
                        val itemTitle = localizedString(id = item.titleRes)
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = itemTitle,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = itemTitle,
                                    tint = if (isSelected) UdbhashRoyalBlue else UdbhashSlateText
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                currentRoute = item.route
                                coroutineScope.launch { drawerState.close() }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.12f),
                                unselectedContainerColor = Color.Transparent,
                                selectedTextColor = UdbhashRoyalBlue,
                                unselectedTextColor = UdbhashNavy
                            ),
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag(item.testTag)
                        )
                    }

                    HorizontalDivider(
                        color = UdbhashCardBorder,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Text(
                        text = localizedString(id = R.string.nav_section_common),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = UdbhashCyan,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )

                    // Common navigation items
                    val commonItems = UdbhashNavigationRegistry.getCommonDrawerItems()
                    for (item in commonItems) {
                        val isSelected = currentRoute == item.route
                        val itemTitle = localizedString(id = item.titleRes)
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = itemTitle,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = itemTitle,
                                    tint = if (isSelected) UdbhashRoyalBlue else UdbhashSlateText
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                currentRoute = item.route
                                coroutineScope.launch { drawerState.close() }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.12f),
                                unselectedContainerColor = Color.Transparent,
                                selectedTextColor = UdbhashRoyalBlue,
                                unselectedTextColor = UdbhashNavy
                            ),
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag(item.testTag)
                        )
                    }

                    HorizontalDivider(
                        color = UdbhashCardBorder,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Logout item
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = localizedString(id = R.string.nav_logout),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashDangerRed
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = localizedString(id = R.string.nav_logout),
                                tint = UdbhashDangerRed
                            )
                        },
                        selected = false,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            showLogoutDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = UdbhashDangerBg.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .testTag("nav_drawer_logout_item")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = tr("উজানগ্রাম মা. বি. • উদ্ভাস ১.০", "Ujangram High School • UDBHASH 1.0"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.sp,
                        color = UdbhashSlateText,
                        modifier = Modifier.padding(start = 16.dp, bottom = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .testTag("role_navigation_scaffold"),
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = UdbhashPureWhite,
                                    border = BorderStroke(1.dp, UdbhashCardBorder)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.udbhash_app_icon_1796696575306),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Column {
                                    Text(
                                        text = resolveScreenTitle(currentRoute, currentRole),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = UdbhashNavy,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয়", "Ujangram Secondary School"),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UdbhashRoyalBlue
                                        )
                                        Text(
                                            text = "•",
                                            fontSize = 10.sp,
                                            color = UdbhashSlateText
                                        )
                                        Text(
                                            text = tr(currentRole.titleBn, currentRole.titleEn),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 10.sp,
                                            color = UdbhashSlateText
                                        )
                                    }
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { coroutineScope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("nav_drawer_toggle_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = tr("মেনু খুলুন", "Open Navigation Menu"),
                                    tint = UdbhashNavy
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { currentRoute = UdbhashNavigationRegistry.ADM_AI_HUB.route },
                                modifier = Modifier.testTag("top_bar_ai_chatbot_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SmartToy,
                                    contentDescription = tr("উদ্ভাস এআই চ্যাটবট", "UDBHASH AI Chatbot"),
                                    tint = if (currentRoute == UdbhashNavigationRegistry.ADM_AI_HUB.route) UdbhashCyan else UdbhashNavy
                                )
                            }

                            IconButton(
                                onClick = { currentRoute = UdbhashNavigationRegistry.NOTIFICATIONS.route },
                                modifier = Modifier.testTag("top_bar_notifications_button")
                            ) {
                                val liveCount = communicationUiState.unreadNotificationsCount
                                BadgedBox(
                                    badge = {
                                        if (liveCount > 0) {
                                            Badge(containerColor = UdbhashActionDanger) {
                                                Text(
                                                    text = if (liveCount > 99) "99+" else liveCount.toString(),
                                                    fontSize = 9.sp,
                                                    color = UdbhashWhiteText
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = localizedString(id = R.string.nav_notifications),
                                        tint = UdbhashNavy
                                    )
                                }
                            }

                            IconButton(
                                onClick = { currentRoute = UdbhashNavigationRegistry.MESSAGES.route },
                                modifier = Modifier.testTag("top_bar_messages_button")
                            ) {
                                val msgCount = communicationUiState.unreadMessagesCount
                                BadgedBox(
                                    badge = {
                                        if (msgCount > 0) {
                                            Badge(containerColor = UdbhashRoyalBlue) {
                                                Text(
                                                    text = if (msgCount > 99) "99+" else msgCount.toString(),
                                                    fontSize = 9.sp,
                                                    color = UdbhashWhiteText
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Chat,
                                        contentDescription = localizedString(id = R.string.nav_messages),
                                        tint = UdbhashNavy
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showLogoutDialog = true },
                                modifier = Modifier.testTag("top_bar_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = localizedString(id = R.string.nav_logout),
                                    tint = UdbhashNavy
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = UdbhashPureWhite)
                    )

                    // Role Switcher + Instant Theme & Language Switcher Strip
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = UdbhashBrandDark,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("role_preview_selector"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeTogglePill(
                                darkSurface = true,
                                testTag = "scaffold_theme_toggle"
                            )

                            LanguageTogglePill(
                                darkSurface = true,
                                testTag = "scaffold_language_toggle"
                            )

                            Text(
                                text = tr("ভূমিকা:", "Role:"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 11.sp,
                                color = UdbhashWhiteText.copy(alpha = 0.88f),
                                modifier = Modifier.padding(start = 4.dp, end = 2.dp)
                            )

                            for (role in UserRole.entries) {
                                val isSelected = role == currentRole
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        currentRole = role
                                        currentRoute = UdbhashNavigationRegistry.DASHBOARD.route
                                    },
                                    label = {
                                        Text(
                                            text = tr(role.titleBn, role.titleEn),
                                            fontFamily = BengaliFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = UdbhashRoyalBlue,
                                        selectedLabelColor = UdbhashWhiteText,
                                        containerColor = UdbhashBrandDarkLight,
                                        labelColor = UdbhashWhiteText
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) UdbhashCyanBright else UdbhashBrandDivider
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("role_preview_${role.name}")
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                val bottomItems = UdbhashNavigationRegistry.getBottomNavItems(currentRole)
                Column {
                    HorizontalDivider(color = UdbhashCardBorder)
                    NavigationBar(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("app_bottom_nav_bar"),
                        containerColor = UdbhashPureWhite,
                        tonalElevation = 0.dp
                    ) {
                        for (item in bottomItems) {
                            val isSelected = currentRoute == item.route
                            val itemTitle = localizedString(id = item.titleRes)
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentRoute = item.route },
                                icon = { Icon(imageVector = item.icon, contentDescription = itemTitle) },
                                label = {
                                    Text(
                                        text = itemTitle,
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = UdbhashRoyalBlue,
                                    selectedTextColor = UdbhashRoyalBlue,
                                    unselectedIconColor = UdbhashSlateText,
                                    unselectedTextColor = UdbhashSlateText,
                                    indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier.testTag("bottom_nav_${item.route}")
                            )
                        }
                    }
                }
            },
            containerColor = UdbhashCanvas
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = Pair(currentRoute, currentRole),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "navigation_crossfade"
                ) { (route, role) ->
                    RenderNavigationDestination(
                        route = route,
                        role = role,
                        profile = activeProfileForRole,
                        staffViewModel = staffViewModel,
                        routineViewModel = routineViewModel,
                        routineUiState = routineUiState,
                        attendanceViewModel = attendanceViewModel,
                        attendanceUiState = attendanceUiState,
                        examViewModel = examViewModel,
                        examUiState = examUiState,
                        homeworkViewModel = homeworkViewModel,
                        homeworkUiState = homeworkUiState,
                        communicationViewModel = communicationViewModel,
                        onNavigateRoute = { currentRoute = it },
                        onSignOutClick = { showLogoutDialog = true }
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = UdbhashPureWhite,
            title = {
                Text(
                    text = localizedString(id = R.string.logout_dialog_title),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = UdbhashNavy
                )
            },
            text = {
                Text(
                    text = localizedString(id = R.string.logout_dialog_message),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashSlateText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashActionDanger,
                        contentColor = UdbhashWhiteText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("logout_dialog_confirm_button")
                ) {
                    Text(
                        text = localizedString(id = R.string.logout_dialog_confirm),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    modifier = Modifier.testTag("logout_dialog_cancel_button")
                ) {
                    Text(
                        text = localizedString(id = R.string.logout_dialog_cancel),
                        fontFamily = BengaliFontFamily,
                        color = UdbhashSlateText
                    )
                }
            }
        )
    }
}

@Composable
private fun DrawerHeaderSection(
    profile: SchoolUserProfile,
    activeRole: UserRole
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = UdbhashBrandDark
    ) {
        Box(
            modifier = Modifier
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashWhiteText,
                            border = BorderStroke(1.dp, UdbhashCardBorder)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.udbhash_app_icon_1796696575306),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Column {
                            Text(
                                text = tr("উদ্ভাস", "UDBHASH"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = UdbhashWhiteText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tr("উজানগ্রাম মাধ্যমিক বিদ্যালয়", "Ujangram Secondary School"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = UdbhashCyanBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemeTogglePill(
                        darkSurface = true,
                        testTag = "drawer_theme_toggle"
                    )
                    LanguageTogglePill(
                        darkSurface = true,
                        testTag = "drawer_language_toggle"
                    )
                }

                ActiveThemeStatusBadge(onDarkSurface = true)

                HorizontalDivider(color = UdbhashWhiteText.copy(alpha = 0.15f))

                // Profile snippet
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = UdbhashCyanBright.copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = UdbhashCyanBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = profile.fullName,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashWhiteText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = UdbhashRoyalBlue
                            ) {
                                Text(
                                    text = tr(activeRole.titleBn, activeRole.titleEn),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = UdbhashWhiteText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = tr("কোড: ${profile.schoolCode}", "Code: ${profile.schoolCode}"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 10.sp,
                                color = UdbhashWhiteText.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderNavigationDestination(
    route: String,
    role: UserRole,
    profile: SchoolUserProfile,
    staffViewModel: StaffViewModel,
    routineViewModel: com.example.ui.routine.RoutineCalendarViewModel,
    routineUiState: com.example.ui.routine.RoutineCalendarUiState,
    attendanceViewModel: com.example.ui.attendance.AttendanceViewModel,
    attendanceUiState: com.example.ui.attendance.AttendanceUiState,
    examViewModel: com.example.ui.exam.ExamViewModel,
    examUiState: com.example.ui.exam.ExamUiState,
    homeworkViewModel: com.example.ui.homework.HomeworkViewModel,
    homeworkUiState: com.example.ui.homework.HomeworkUiState,
    communicationViewModel: com.example.ui.communication.CommunicationViewModel,
    onNavigateRoute: (String) -> Unit,
    onSignOutClick: () -> Unit
) {
    when (route) {
        "dashboard" -> {
            when (role) {
                UserRole.STAFF -> StaffDashboardScreen(
                    profile = profile,
                    viewModel = staffViewModel,
                    onSignOutClick = onSignOutClick,
                    calendarEvents = routineUiState.filteredEvents,
                    onOpenCalendarClick = { onNavigateRoute("staff_calendar_only") },
                    modifier = Modifier.testTag("active_dashboard_STAFF")
                )
                UserRole.SUPER_ADMIN -> SuperAdminDashboardScreen(
                    profile = profile,
                    onSignOutClick = onSignOutClick,
                    onOpenNoticeBoard = { onNavigateRoute("sa_notices") },
                    modifier = Modifier.testTag("active_dashboard_SUPER_ADMIN")
                )
                UserRole.SCHOOL_ADMIN -> SchoolAdminDashboardScreen(
                    profile = profile,
                    onSignOutClick = onSignOutClick,
                    onOpenRoutineCalendar = { onNavigateRoute("adm_routine") },
                    onOpenAttendance = { onNavigateRoute("adm_attendance") },
                    onOpenExamsResults = { onNavigateRoute("adm_exams") },
                    onOpenLibrary = { onNavigateRoute("adm_library") },
                    onOpenAiHub = { onNavigateRoute("adm_ai_hub") },
                    modifier = Modifier.testTag("active_dashboard_SCHOOL_ADMIN")
                )
                UserRole.TEACHER -> TeacherDashboardScreen(
                    profile = profile,
                    onSignOutClick = onSignOutClick,
                    onOpenRoutineCalendar = { onNavigateRoute("tea_routine") },
                    onOpenAttendance = { onNavigateRoute("tea_attendance") },
                    onOpenExamsResults = { onNavigateRoute("tea_exams") },
                    onOpenHomework = { onNavigateRoute("tea_homework") },
                    onOpenLearningMaterials = { onNavigateRoute("tea_materials") },
                    modifier = Modifier.testTag("active_dashboard_TEACHER")
                )
                UserRole.STUDENT -> StudentDashboardScreen(
                    profile = profile,
                    onSignOutClick = onSignOutClick,
                    onOpenRoutineCalendar = { onNavigateRoute("stu_routine") },
                    onOpenAttendance = { onNavigateRoute("stu_attendance") },
                    onOpenExamsResults = { onNavigateRoute("stu_results") },
                    onOpenHomework = { onNavigateRoute("stu_homework") },
                    onOpenLearningMaterials = { onNavigateRoute("stu_materials") },
                    modifier = Modifier.testTag("active_dashboard_STUDENT")
                )
                UserRole.GUARDIAN -> GuardianDashboardScreen(
                    profile = profile,
                    onSignOutClick = onSignOutClick,
                    onOpenRoutineCalendar = { onNavigateRoute("gua_children_routine") },
                    onOpenAttendance = { onNavigateRoute("gua_attendance") },
                    onOpenExamsResults = { onNavigateRoute("gua_results") },
                    onOpenHomework = { onNavigateRoute("gua_homework") },
                    modifier = Modifier.testTag("active_dashboard_GUARDIAN")
                )
            }
        }

        // Common destinations
        "profile" -> ProfileScreen(profile = profile)
        "notifications" -> NotificationsScreen(
            role = role,
            routineNotifications = routineUiState.scopedNotifications,
            attendanceNotifications = attendanceUiState.attendanceNotifications,
            examNotifications = examUiState.examNotifications,
            homeworkNotifications = homeworkUiState.homeworkNotifications,
            communicationViewModel = communicationViewModel,
            onNavigateDeepLink = { targetRoute, relatedEntityId ->
                onNavigateRoute(targetRoute)
                if (targetRoute.endsWith("notices")) {
                    communicationViewModel.setDeepLinkTargets(noticeId = relatedEntityId)
                } else if (targetRoute == "messages") {
                    communicationViewModel.setDeepLinkTargets(threadId = relatedEntityId)
                }
            }
        )
        "messages" -> MessagesScreen(
            profile = profile,
            communicationViewModel = communicationViewModel
        )
        "help_support" -> HelpSupportScreen()
        "settings" -> SettingsScreen(communicationViewModel = communicationViewModel)

        // Super Admin destinations
        "sa_schools" -> SaSchoolManagementScreen()
        "sa_admins" -> SaAdministratorsScreen()
        "sa_system" -> SaSystemOverviewScreen()
        "sa_reports" -> SaGlobalReportsScreen()
        "sa_settings" -> SaSystemSettingsScreen()
        "sa_notices" -> Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("nav_screen_sa_notices")
        ) {
            com.example.ui.communication.NoticeBoardScreen(viewModel = communicationViewModel)
        }

        // School Admin destinations
        "adm_students" -> AdmStudentsScreen()
        "adm_teachers" -> AdmTeachersScreen()
        "adm_staff" -> AdmStaffScreen()
        "adm_admissions" -> AdmAdmissionsScreen()
        "adm_classes" -> AdmClassesSectionsScreen(
            profile = profile,
            routineViewModel = routineViewModel
        )
        "adm_routine" -> com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = role,
            profile = profile,
            viewModel = routineViewModel
        )
        "adm_attendance" -> AdmAttendanceScreen(
            profile = profile,
            attendanceViewModel = attendanceViewModel
        )
        "adm_exams" -> AdmExamsResultsScreen(
            profile = profile,
            examViewModel = examViewModel
        )
        "adm_fees" -> AdmFeesPaymentsScreen(profile = profile)
        "adm_library" -> com.example.ui.library.LibraryMainScreen(
            schoolCode = profile.schoolCode.ifBlank { "UDB-001" }
        )
        "adm_ai_hub" -> {
            val commUiState by communicationViewModel.uiState.collectAsStateWithLifecycle()
            val aiContext = com.example.model.SchoolAiContext(
                role = role,
                fullName = profile.fullName,
                schoolCode = profile.schoolCode,
                assignedClasses = profile.resolvedAssignedClasses,
                assignedSubjects = profile.resolvedAssignedSubjects,
                todayClassesSummary = routineUiState.todayClasses
                    .filter { !it.isBreakPeriod }
                    .map { "${it.subjectName} (${it.startTime})" },
                recentNoticesTitles = commUiState.notices.take(3).map { it.title },
                upcomingExamsTitles = examUiState.examinations.take(3).map { it.examName }
            )
            com.example.ui.ai.AiHubMainScreen(schoolContext = aiContext)
        }
        "adm_notices" -> AdmNoticesScreen(
            profile = profile,
            communicationViewModel = communicationViewModel
        )
        "adm_reports" -> AdmReportsScreen()

        // Teacher destinations
        "tea_classes" -> TeaClassesScreen()
        "tea_routine" -> TeaRoutineScreen(
            profile = profile,
            routineViewModel = routineViewModel
        )
        "tea_attendance" -> TeaAttendanceScreen(
            profile = profile,
            attendanceViewModel = attendanceViewModel
        )
        "tea_homework" -> TeaHomeworkScreen(
            profile = profile,
            homeworkViewModel = homeworkViewModel
        )
        "tea_exams" -> TeaExamsMarksScreen(
            profile = profile,
            examViewModel = examViewModel
        )
        "tea_materials" -> TeaStudyMaterialsScreen(
            profile = profile,
            homeworkViewModel = homeworkViewModel
        )
        "tea_notices" -> TeaNoticesScreen(
            profile = profile,
            communicationViewModel = communicationViewModel
        )

        // Student destinations
        "stu_routine" -> StuRoutineScreen(
            profile = profile,
            routineViewModel = routineViewModel
        )
        "stu_attendance" -> StuAttendanceScreen(
            profile = profile,
            attendanceViewModel = attendanceViewModel
        )
        "stu_results" -> StuResultsScreen(
            profile = profile,
            examViewModel = examViewModel
        )
        "stu_homework" -> StuHomeworkScreen(
            profile = profile,
            homeworkViewModel = homeworkViewModel
        )
        "stu_materials" -> StuMaterialsScreen(
            profile = profile,
            homeworkViewModel = homeworkViewModel
        )
        "stu_notices" -> StuNoticesScreen(
            profile = profile,
            communicationViewModel = communicationViewModel
        )
        "stu_calendar" -> StuCalendarScreen(
            profile = profile,
            routineViewModel = routineViewModel
        )
        "stu_fees" -> StuFeesScreen(profile = profile)

        // Guardian destinations
        "gua_children" -> GuaChildrenScreen(
            profile = profile,
            routineViewModel = routineViewModel
        )
        "gua_children_routine" -> GuaChildrenScreen(
            profile = profile,
            routineViewModel = routineViewModel,
            initialSection = 1
        )
        "gua_homework" -> GuaHomeworkScreen(
            profile = profile,
            homeworkViewModel = homeworkViewModel
        )
        "gua_attendance" -> GuaAttendanceScreen(
            profile = profile,
            attendanceViewModel = attendanceViewModel
        )
        "gua_results" -> GuaResultsScreen(
            profile = profile,
            examViewModel = examViewModel
        )
        "gua_fees" -> GuaFeesScreen(profile = profile)
        "gua_teachers" -> GuaTeachersScreen(
            profile = profile,
            communicationViewModel = communicationViewModel
        )
        "gua_notices" -> GuaNoticesScreen(
            profile = profile,
            communicationViewModel = communicationViewModel
        )

        // Staff destinations
        "stf_duties" -> StaffDutiesScreen(viewModel = staffViewModel)
        "stf_attendance" -> StaffAttendanceScreen(
            viewModel = staffViewModel,
            profile = profile,
            attendanceViewModel = attendanceViewModel
        )
        "stf_leave" -> StaffLeaveScreen(viewModel = staffViewModel)
        "stf_salary" -> StaffSalaryScreen(viewModel = staffViewModel)
        "stf_notices" -> StaffNoticesScreen(
            viewModel = staffViewModel,
            profile = profile,
            communicationViewModel = communicationViewModel
        )
        "stf_schedule" -> StaffScheduleScreen(
            viewModel = staffViewModel,
            profile = profile,
            routineViewModel = routineViewModel
        )
        "staff_calendar_only" -> com.example.ui.routine.RoutineCalendarDashboardScreen(
            userRole = UserRole.STAFF,
            profile = profile,
            viewModel = routineViewModel
        )

        else -> {
            ProfileScreen(profile = profile)
        }
    }
}

@Composable
private fun resolveScreenTitle(route: String, role: UserRole): String {
    return when (route) {
        "dashboard" -> tr("${role.titleBn} ড্যাশবোর্ড", "${role.titleEn} Dashboard")
        "profile" -> localizedString(id = R.string.nav_profile)
        "notifications" -> localizedString(id = R.string.comm_notification_center_title)
        "messages" -> localizedString(id = R.string.comm_messaging_hub_title)
        "help_support" -> localizedString(id = R.string.nav_help)
        "settings" -> localizedString(id = R.string.nav_settings)
        "sa_schools" -> localizedString(id = R.string.nav_sa_school_mgmt)
        "sa_admins" -> localizedString(id = R.string.nav_sa_admins)
        "sa_system" -> localizedString(id = R.string.nav_sa_system_overview)
        "sa_reports" -> localizedString(id = R.string.nav_sa_global_reports)
        "sa_settings" -> localizedString(id = R.string.nav_sa_system_settings)
        "sa_notices" -> localizedString(id = R.string.comm_sa_notice_board_title)
        "adm_students" -> localizedString(id = R.string.nav_adm_students)
        "adm_teachers" -> localizedString(id = R.string.nav_adm_teachers)
        "adm_staff" -> localizedString(id = R.string.nav_adm_staff)
        "adm_admissions" -> localizedString(id = R.string.nav_adm_admissions)
        "adm_classes" -> localizedString(id = R.string.nav_adm_classes)
        "adm_routine" -> localizedString(id = R.string.nav_tea_routine)
        "adm_attendance" -> localizedString(id = R.string.nav_adm_attendance)
        "adm_exams" -> localizedString(id = R.string.nav_adm_exams)
        "adm_fees" -> localizedString(id = R.string.nav_adm_fees)
        "adm_library" -> localizedString(id = R.string.nav_library)
        "adm_ai_hub" -> localizedString(id = R.string.nav_ai_hub)
        "adm_notices" -> localizedString(id = R.string.nav_adm_notices)
        "adm_reports" -> localizedString(id = R.string.nav_adm_reports)
        "tea_classes" -> localizedString(id = R.string.nav_tea_classes)
        "tea_routine" -> localizedString(id = R.string.nav_tea_routine)
        "tea_attendance" -> localizedString(id = R.string.nav_tea_attendance)
        "tea_homework" -> localizedString(id = R.string.nav_tea_homework)
        "tea_exams" -> localizedString(id = R.string.nav_tea_exams)
        "tea_materials" -> localizedString(id = R.string.nav_tea_materials)
        "tea_notices" -> localizedString(id = R.string.nav_tea_notices)
        "stu_routine" -> localizedString(id = R.string.nav_stu_routine)
        "stu_attendance" -> localizedString(id = R.string.nav_stu_attendance)
        "stu_results" -> localizedString(id = R.string.nav_stu_results)
        "stu_homework" -> localizedString(id = R.string.nav_stu_homework)
        "stu_materials" -> localizedString(id = R.string.nav_stu_materials)
        "stu_notices" -> localizedString(id = R.string.nav_stu_notices)
        "stu_calendar" -> localizedString(id = R.string.nav_stu_calendar)
        "stu_fees" -> localizedString(id = R.string.nav_gua_fees)
        "gua_children" -> localizedString(id = R.string.nav_gua_children)
        "gua_children_routine" -> tr("সন্তানের রুটিন ও ক্যালেন্ডার", "Child Routine & Calendar")
        "gua_homework" -> localizedString(id = R.string.nav_gua_homework)
        "gua_attendance" -> localizedString(id = R.string.nav_gua_attendance)
        "gua_results" -> localizedString(id = R.string.nav_gua_results)
        "gua_fees" -> localizedString(id = R.string.nav_gua_fees)
        "gua_teachers" -> localizedString(id = R.string.nav_gua_teachers)
        "gua_notices" -> localizedString(id = R.string.nav_gua_notices)
        "stf_duties" -> localizedString(id = R.string.nav_stf_duties)
        "stf_attendance" -> localizedString(id = R.string.nav_stf_attendance)
        "stf_leave" -> localizedString(id = R.string.nav_stf_leave)
        "stf_salary" -> localizedString(id = R.string.nav_stf_salary)
        "stf_notices" -> localizedString(id = R.string.nav_stf_notices)
        "stf_schedule" -> localizedString(id = R.string.nav_stf_schedule)
        "staff_calendar_only" -> localizedString(id = R.string.nav_stu_calendar)
        else -> tr("উদ্ভাস স্কুল ম্যানেজমেন্ট", "Udbhash School Management")
    }
}

private class UnconfiguredRoutineRepository : com.example.data.RoutineCalendarRepository {
    override fun getRoutinesFlow(includeDrafts: Boolean) = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.RoutineSlotRecord>())
    override fun getCalendarEventsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.CalendarEventRecord>())
    override fun getNotificationsFlow(viewerRoleName: String, isAdminViewer: Boolean) = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.RoutineCalendarNotification>())
    override fun getAcademicYearsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.AcademicYearRecord>())
    override fun getClassesFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.ClassRecord>())
    override fun getSectionsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.SectionRecord>())
    override fun getSubjectsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.SubjectRecord>())
    override fun getTeachersFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.TeacherRecord>())
    override fun getStudentsFlow() = kotlinx.coroutines.flow.flowOf(emptyList<com.example.model.StudentRecord>())
    override suspend fun addRoutineSlot(slot: com.example.model.RoutineSlotRecord) = Result.failure<String>(IllegalStateException("Firebase not initialized"))
    override suspend fun updateRoutineSlot(slot: com.example.model.RoutineSlotRecord) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun deleteRoutineSlot(routineId: String) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun publishRoutineSlots(slotIds: List<String>) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun addCalendarEvent(event: com.example.model.CalendarEventRecord) = Result.failure<String>(IllegalStateException("Firebase not initialized"))
    override suspend fun updateCalendarEvent(event: com.example.model.CalendarEventRecord) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun deleteCalendarEvent(eventId: String) = Result.failure<Unit>(IllegalStateException("Firebase not initialized"))
    override suspend fun createNotificationIfAbsent(notification: com.example.model.RoutineCalendarNotification) = Result.failure<Boolean>(IllegalStateException("Firebase not initialized"))
}
