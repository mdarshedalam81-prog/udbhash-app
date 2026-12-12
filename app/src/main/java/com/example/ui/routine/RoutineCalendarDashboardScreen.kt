package com.example.ui.routine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CalendarEventRecord
import com.example.model.RoutineSlotRecord
import com.example.model.SchoolUserProfile
import com.example.model.UdbhashRoutineScheduleConstants
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnAccentDark
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr

@Composable
fun RoutineCalendarDashboardScreen(
    userRole: UserRole = UserRole.SCHOOL_ADMIN,
    profile: SchoolUserProfile = SchoolUserProfile(
        fullName = "",
        schoolCode = "UD-101",
        role = userRole.name
    ),
    initialTab: Int = 0,
    viewModel: RoutineCalendarViewModel = viewModel(
        key = "routine_vm_${profile.userId}_${userRole.name}",
        factory = RoutineCalendarViewModel.Factory(LocalContext.current, userRole, profile)
    ),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedTab by remember(userRole, initialTab) { mutableIntStateOf(initialTab) }
    var displayMode by remember { mutableStateOf(RoutineDisplayMode.WEEKLY_TIMETABLE) }
    var showSlotEditor by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<RoutineSlotRecord?>(null) }
    var showEventEditor by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventRecord?>(null) }

    LaunchedEffect(initialTab) {
        selectedTab = initialTab
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("routine_calendar_dashboard"),
        containerColor = UdbhashCanvas
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoutineCalendarHeader(
                userRole = userRole,
                uiState = uiState,
                onDownloadPdf = { viewModel.exportCurrentRoutinePdf(context) },
                onOpenPdf = { result ->
                    result.contentUri?.let { uri ->
                        runCatching {
                            context.startActivity(AndroidRoutinePdfExporter.openPdfIntent(context, uri))
                        }
                    }
                }
            )

            // Status / Feedback banner
            uiState.feedbackMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_feedback_banner"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.isErrorFeedback) UdbhashDangerBg else UdbhashSuccessBg,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.isErrorFeedback) UdbhashDangerRed else UdbhashSuccessGreen
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = if (uiState.isErrorFeedback) UdbhashDangerRed else UdbhashNavy,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = viewModel::clearFeedback,
                            modifier = Modifier.testTag("routine_dismiss_feedback_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss feedback",
                                tint = UdbhashNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_error_state"),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashDangerBg,
                    border = BorderStroke(1.dp, UdbhashDangerRed)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = UdbhashDangerRed)
                        Text(
                            text = uiState.errorMessage ?: tr("তথ্য লোড করা যায়নি।", "Failed to load data."),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashDangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("routine_loading_indicator"),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = UdbhashRoyalBlue)
                }
            } else if (userRole == UserRole.STAFF) {
                StaffReadOnlyCalendarView(
                    uiState = uiState,
                    onCategorySelected = viewModel::selectCalendarCategory
                )
            } else if (uiState.isAdmin) {
                val adminTabs = listOf(
                    tr("ক্লাস রুটিন", "Class Routine"),
                    tr("আজ ও পরবর্তী", "Today & Upcoming"),
                    tr("একাডেমিক ক্যালেন্ডার", "Academic Calendar"),
                    tr("বিজ্ঞপ্তি (${uiState.scopedNotifications.size})", "Notices (${uiState.scopedNotifications.size})")
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedTab.coerceIn(0, adminTabs.lastIndex),
                    containerColor = UdbhashPureWhite,
                    contentColor = UdbhashRoyalBlue,
                    edgePadding = 4.dp
                ) {
                    adminTabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.testTag("routine_admin_tab_$idx")
                        )
                    }
                }

                when (selectedTab) {
                    0 -> AdminRoutineManagementContent(
                        uiState = uiState,
                        displayMode = displayMode,
                        onDisplayModeChange = { displayMode = it },
                        onSelectYear = viewModel::selectAcademicYear,
                        onSelectClass = viewModel::selectClassName,
                        onSelectSection = viewModel::selectSectionName,
                        onSelectWeekday = viewModel::selectWeekdayFilter,
                        onAddSlotClick = {
                            editingSlot = null
                            showSlotEditor = true
                        },
                        onPublishAndNotifyClick = viewModel::publishFilteredRoutineAndNotify,
                        onEditSlot = { slot ->
                            editingSlot = slot
                            showSlotEditor = true
                        },
                        onDeleteSlot = viewModel::deleteRoutineSlot
                    )

                    1 -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 48.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { TodayAndUpcomingSection(uiState = uiState) }
                        items(
                            uiState.todayClasses,
                            key = { it.id.ifBlank { "${it.weekday}_${it.periodOrder}_${it.className}" } }
                        ) { slot ->
                            RoutineSlotCard(
                                slot = slot,
                                showClassSectionLabel = true,
                                canEdit = true,
                                onEdit = {
                                    editingSlot = slot
                                    showSlotEditor = true
                                },
                                onDelete = { viewModel.deleteRoutineSlot(slot.id) }
                            )
                        }
                    }

                    2 -> AcademicCalendarPanel(
                        uiState = uiState,
                        onCategorySelected = viewModel::selectCalendarCategory,
                        onAddEventClick = {
                            editingEvent = null
                            showEventEditor = true
                        },
                        onEditEventClick = { ev ->
                            editingEvent = ev
                            showEventEditor = true
                        },
                        onDeleteEventClick = viewModel::deleteCalendarEvent,
                        onSyncRemindersClick = viewModel::syncUpcomingEventReminders
                    )

                    else -> RoutineNotificationsPanel(notifications = uiState.scopedNotifications)
                }
            } else {
                // Teacher, Student, Guardian View
                val viewerTabs = listOf(
                    tr("রুটিন ও সময়সূচি", "Routine & Schedule"),
                    tr("একাডেমিক ক্যালেন্ডার", "Academic Calendar"),
                    tr("বিজ্ঞপ্তি (${uiState.scopedNotifications.size})", "Notices (${uiState.scopedNotifications.size})")
                )
                TabRow(
                    selectedTabIndex = selectedTab.coerceIn(0, viewerTabs.lastIndex),
                    containerColor = UdbhashPureWhite,
                    contentColor = UdbhashRoyalBlue
                ) {
                    viewerTabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("routine_viewer_tab_$idx")
                        )
                    }
                }

                when (selectedTab) {
                    0 -> RoleScopedRoutineViewerContent(
                        userRole = userRole,
                        uiState = uiState,
                        displayMode = displayMode,
                        onDisplayModeChange = { displayMode = it },
                        onSelectWeekday = viewModel::selectWeekdayFilter,
                        onSelectChild = viewModel::selectGuardianChild
                    )

                    1 -> AcademicCalendarPanel(
                        uiState = uiState,
                        onCategorySelected = viewModel::selectCalendarCategory,
                        onAddEventClick = {},
                        onEditEventClick = {},
                        onDeleteEventClick = {},
                        onSyncRemindersClick = {}
                    )

                    else -> RoutineNotificationsPanel(notifications = uiState.scopedNotifications)
                }
            }
        }
    }

    if (showSlotEditor && uiState.canManageRoutines) {
        RoutineSlotEditorDialog(
            initialSlot = editingSlot,
            uiState = uiState,
            onCheckConflict = viewModel::checkCandidateConflicts,
            onDismiss = { showSlotEditor = false },
            onSave = { slot ->
                viewModel.saveRoutineSlot(slot) {
                    showSlotEditor = false
                }
            }
        )
    }

    if (showEventEditor && uiState.canManageCalendar) {
        CalendarEventEditorDialog(
            initialEvent = editingEvent,
            academicYearDefault = uiState.selectedAcademicYear,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showEventEditor = false },
            onSave = { event ->
                viewModel.saveCalendarEvent(event) {
                    showEventEditor = false
                }
            }
        )
    }
}

@Composable
private fun RoutineCalendarHeader(
    userRole: UserRole,
    uiState: RoutineCalendarUiState,
    onDownloadPdf: () -> Unit,
    onOpenPdf: (PdfExportResult) -> Unit
) {
    val titleText = when (userRole) {
        UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> tr("ক্লাস রুটিন ও একাডেমিক ক্যালেন্ডার", "Class Routine & Academic Calendar")
        UserRole.TEACHER -> tr("শিক্ষক রুটিন ও ক্যালেন্ডার", "Teacher Routine & Calendar")
        UserRole.STUDENT -> tr("আমার ক্লাস রুটিন ও ক্যালেন্ডার", "My Class Routine & Calendar")
        UserRole.GUARDIAN -> tr("সন্তানের ক্লাস রুটিন ও ক্যালেন্ডার", "Child's Routine & Calendar")
        UserRole.STAFF -> tr("প্রাতিষ্ঠানিক একাডেমিক ক্যালেন্ডার", "Institutional Academic Calendar")
    }
    val subText = when (userRole) {
        UserRole.SCHOOL_ADMIN, UserRole.SUPER_ADMIN -> tr(
            "সাপ্তাহিক সময়সূচি, শিক্ষক-কক্ষ সংঘাত যাচাই ও PDF প্রকাশনা",
            "Weekly timetable, conflict detection & PDF export"
        )
        UserRole.TEACHER -> tr(
            "নির্ধারিত শ্রেণির ক্লাস সময়সূচি ও আজকের রুটিন",
            "Assigned class schedules and today's classes"
        )
        UserRole.STUDENT -> tr(
            "শ্রেণি ও শাখাভিত্তিক সাপ্তাহিক রুটিন ও PDF ডাউনলোড",
            "Class & section weekly routine and PDF download"
        )
        UserRole.GUARDIAN -> tr(
            "সন্তানদের ক্লাস রুটিন, ছুটির তালিকা ও রুটিন আপডেট",
            "Children's routines, holiday list & schedule updates"
        )
        UserRole.STAFF -> tr(
            "শুধুমাত্র অনুমোদিত ছুটির তালিকা ও প্রাতিষ্ঠানিক তারিখ",
            "Approved institutional holiday list and academic dates"
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashBrandDark,
        border = BorderStroke(1.dp, UdbhashBrandDivider)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = UdbhashWhiteText
                    )
                    Text(
                        text = subText,
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.sp,
                        color = UdbhashWhiteText.copy(alpha = 0.78f)
                    )
                }

                if (uiState.canViewRoutines) {
                    Button(
                        onClick = onDownloadPdf,
                        enabled = !uiState.isExportingPdf,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashCyanBright,
                            contentColor = UdbhashOnAccentDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("export_routine_pdf_button")
                    ) {
                        if (uiState.isExportingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = UdbhashOnAccentDark,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Download Routine PDF",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PDF",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            uiState.lastExportedPdf?.let { pdf ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exported_pdf_banner"),
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashWhiteText.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = UdbhashCyanBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = pdf.fileName,
                                fontFamily = BrandDisplayFontFamily,
                                fontSize = 11.sp,
                                color = UdbhashWhiteText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (pdf.contentUri != null) {
                            TextButton(
                                onClick = { onOpenPdf(pdf) },
                                modifier = Modifier.testTag("open_exported_pdf_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = "Open PDF",
                                    tint = UdbhashCyanBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr("দেখুন", "Open"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = UdbhashCyanBright,
                                    fontSize = 12.sp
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
private fun StaffReadOnlyCalendarView(
    uiState: RoutineCalendarUiState,
    onCategorySelected: (com.example.model.CalendarEventCategory?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("staff_calendar_only_view"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = UdbhashRoyalBlue)
                Text(
                    text = tr(
                        "কর্মচারীদের জন্য শুধুমাত্র অনুমোদিত একাডেমিক ক্যালেন্ডার ও ছুটির তালিকা দৃশ্যমান।",
                        "Staff members have read-only access to the approved academic calendar and holiday list."
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashNavy
                )
            }
        }

        AcademicCalendarPanel(
            uiState = uiState,
            onCategorySelected = onCategorySelected,
            onAddEventClick = {},
            onEditEventClick = {},
            onDeleteEventClick = {},
            onSyncRemindersClick = {}
        )
    }
}

@Composable
private fun AdminRoutineManagementContent(
    uiState: RoutineCalendarUiState,
    displayMode: RoutineDisplayMode,
    onDisplayModeChange: (RoutineDisplayMode) -> Unit,
    onSelectYear: (String) -> Unit,
    onSelectClass: (String) -> Unit,
    onSelectSection: (String) -> Unit,
    onSelectWeekday: (String) -> Unit,
    onAddSlotClick: () -> Unit,
    onPublishAndNotifyClick: () -> Unit,
    onEditSlot: (RoutineSlotRecord) -> Unit,
    onDeleteSlot: (String) -> Unit
) {
    val yearOptions = remember(uiState.academicYears) {
        (uiState.academicYears.map { it.yearName } + listOf("2026", "2025"))
            .filter { it.isNotBlank() }
            .distinct()
    }
    val classOptions = remember(uiState.classes, uiState.allRoutines) {
        (listOf("ALL") + uiState.classes.map { it.className } + uiState.allRoutines.map { it.className } +
            listOf("শ্রেণি ১০", "শ্রেণি ৯", "শ্রেণি ৮"))
            .filter { it.isNotBlank() }
            .distinct()
    }
    val sectionOptions = remember(uiState.sections, uiState.allRoutines) {
        (listOf("ALL") + uiState.sections.map { it.sectionName } + uiState.allRoutines.map { it.sectionName } +
            listOf("শাখা ক", "শাখা খ"))
            .filter { it.isNotBlank() }
            .distinct()
    }

    val dayFilteredSlots = remember(uiState.scopedRoutines, uiState.selectedWeekdayFilter) {
        if (uiState.selectedWeekdayFilter == "ALL") {
            uiState.scopedRoutines
        } else {
            uiState.scopedRoutines.filter {
                it.weekday.equals(uiState.selectedWeekdayFilter, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_routine_management_content"),
        contentPadding = PaddingValues(bottom = 60.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Year & Class & Section Filters
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        yearOptions.forEach { yr ->
                            FilterChip(
                                selected = uiState.selectedAcademicYear == yr,
                                onClick = { onSelectYear(yr) },
                                label = { Text(tr("বর্ষ $yr", "Year $yr"), fontFamily = BengaliFontFamily, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f))
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        classOptions.forEach { cls ->
                            FilterChip(
                                selected = uiState.selectedClassName == cls,
                                onClick = { onSelectClass(cls) },
                                label = {
                                    Text(
                                        text = localizeClass(cls),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)),
                                modifier = Modifier.testTag("admin_filter_class_$cls")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        sectionOptions.forEach { sec ->
                            FilterChip(
                                selected = uiState.selectedSectionName == sec,
                                onClick = { onSelectSection(sec) },
                                label = {
                                    Text(
                                        text = localizeSection(sec),
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashCyan.copy(alpha = 0.16f)),
                                modifier = Modifier.testTag("admin_filter_section_$sec")
                            )
                        }
                    }
                }
            }
        }

        // Action Bar: Add Slot + Publish & Notify
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddSlotClick,
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_add_routine_slot_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("নতুন স্লট", "New Slot"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onPublishAndNotifyClick,
                    enabled = !uiState.isSubmitting && uiState.scopedRoutines.isNotEmpty(),
                    border = BorderStroke(1.dp, UdbhashRoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_publish_routine_button")
                ) {
                    Icon(Icons.Rounded.Publish, contentDescription = null, tint = UdbhashRoyalBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.draftSlotCountInScope > 0) {
                            tr("প্রকাশ (${uiState.draftSlotCountInScope})", "Publish (${uiState.draftSlotCountInScope})")
                        } else {
                            tr("প্রকাশ ও নোটিফাই", "Publish & Notify")
                        },
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = UdbhashRoyalBlue
                    )
                }
            }
        }

        item {
            RoutineDisplayModeToggle(
                mode = displayMode,
                onModeChange = onDisplayModeChange
            )
        }

        if (displayMode == RoutineDisplayMode.WEEKLY_TIMETABLE) {
            item {
                WeeklyTimetableMatrix(
                    slots = uiState.scopedRoutines,
                    showClassSectionLabel = uiState.selectedClassName == "ALL" || uiState.selectedSectionName == "ALL",
                    canEdit = true,
                    onEditSlot = onEditSlot,
                    onDeleteSlot = onDeleteSlot
                )
            }
        } else {
            item {
                WeekdayFilterStrip(
                    selectedWeekday = uiState.selectedWeekdayFilter,
                    onSelectWeekday = onSelectWeekday
                )
            }
            if (dayFilteredSlots.isEmpty()) {
                item {
                    RoutineEmptyStateCard(
                        title = tr("কোনো ক্লাস স্লট পাওয়া যায়নি", "No Class Slots Found"),
                        subtitle = tr(
                            "'নতুন স্লট' বাটনে ট্যাপ করে বিষয়, শিক্ষক ও সময়সূচি যুক্ত করুন।",
                            "Tap 'New Slot' above to add subjects, teachers, and schedules."
                        )
                    )
                }
            } else {
                items(dayFilteredSlots, key = { it.id.ifBlank { "${it.weekday}_${it.periodOrder}_${it.className}" } }) { slot ->
                    RoutineSlotCard(
                        slot = slot,
                        showClassSectionLabel = true,
                        canEdit = true,
                        onEdit = { onEditSlot(slot) },
                        onDelete = { onDeleteSlot(slot.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleScopedRoutineViewerContent(
    userRole: UserRole,
    uiState: RoutineCalendarUiState,
    displayMode: RoutineDisplayMode,
    onDisplayModeChange: (RoutineDisplayMode) -> Unit,
    onSelectWeekday: (String) -> Unit,
    onSelectChild: (Int) -> Unit
) {
    val dayFilteredSlots = remember(uiState.scopedRoutines, uiState.selectedWeekdayFilter) {
        if (uiState.selectedWeekdayFilter == "ALL") {
            uiState.scopedRoutines
        } else {
            uiState.scopedRoutines.filter {
                it.weekday.equals(uiState.selectedWeekdayFilter, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("role_routine_viewer_${userRole.name}"),
        contentPadding = PaddingValues(bottom = 60.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Role Context Card
        item {
            when (userRole) {
                UserRole.TEACHER -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("teacher_routine_context_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = UdbhashRoyalBlue)
                            Column {
                                Text(
                                    text = tr("শিক্ষক: ${uiState.profile.fullName}", "Teacher: ${uiState.profile.fullName}"),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = tr(
                                        "শুধুমাত্র আপনার নির্ধারিত শ্রেণির সাপ্তাহিক ও আজকের ক্লাস (${uiState.scopedRoutines.size} টি)",
                                        "Your assigned weekly and today's classes (${uiState.scopedRoutines.size})"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                    }
                }

                UserRole.STUDENT -> {
                    val st = uiState.enrolledStudent
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_routine_context_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (st != null) {
                                    tr(
                                        "ভর্তিকৃত শ্রেণি: ${st.className} (${st.section}) • রোল: ${st.rollNumber}",
                                        "Enrolled Class: ${localizeClass(st.className)} (${localizeSection(st.section)}) • Roll: ${st.rollNumber}"
                                    )
                                } else {
                                    tr("শিক্ষার্থী নিবন্ধন তথ্য পাওয়া যায়নি", "Student enrollment record not found")
                                },
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = if (st != null) {
                                    tr(
                                        "আইডি: ${st.studentId} • শিক্ষাবর্ষ: ${st.academicYear}",
                                        "ID: ${st.studentId} • Session: ${st.academicYear}"
                                    )
                                } else {
                                    val fallbackId = uiState.profile.studentOrStaffId ?: uiState.profile.fullName
                                    tr(
                                        "অনুগ্রহ করে স্কুল অফিসে আপনার শিক্ষার্থী আইডি ($fallbackId) যাচাই করুন।",
                                        "Please verify your student ID ($fallbackId) with the school office."
                                    )
                                },
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }

                UserRole.GUARDIAN -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guardian_routine_context_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = UdbhashPureWhite,
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.ChildCare, contentDescription = null, tint = UdbhashRoyalBlue)
                                Text(
                                    text = tr(
                                        "সংযুক্ত সন্তান নির্বাচন করুন (${uiState.linkedChildren.size})",
                                        "Select Linked Child (${uiState.linkedChildren.size})"
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = UdbhashNavy
                                )
                            }
                            if (uiState.linkedChildren.isEmpty()) {
                                Text(
                                    text = tr(
                                        "আপনার মোবাইল নম্বরের (${uiState.profile.mobileNumber}) সাথে কোনো শিক্ষার্থীর তথ্য যুক্ত পাওয়া যায়নি।",
                                        "No student record is linked to your mobile number (${uiState.profile.mobileNumber})."
                                    ),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.linkedChildren.forEachIndexed { idx, child ->
                                        FilterChip(
                                            selected = idx == uiState.selectedChildIndex,
                                            onClick = { onSelectChild(idx) },
                                            label = {
                                                Text(
                                                    text = "${child.fullName} (${localizeClass(child.className)} ${localizeSection(child.section)})",
                                                    fontFamily = BengaliFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier.testTag("guardian_child_chip_$idx")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> Unit
            }
        }

        item {
            TodayAndUpcomingSection(uiState = uiState)
        }

        item {
            RoutineDisplayModeToggle(
                mode = displayMode,
                onModeChange = onDisplayModeChange
            )
        }

        if (displayMode == RoutineDisplayMode.WEEKLY_TIMETABLE) {
            item {
                WeeklyTimetableMatrix(
                    slots = uiState.scopedRoutines,
                    showClassSectionLabel = userRole == UserRole.TEACHER,
                    canEdit = false,
                    onEditSlot = {},
                    onDeleteSlot = {}
                )
            }
        } else {
            item {
                WeekdayFilterStrip(
                    selectedWeekday = uiState.selectedWeekdayFilter,
                    onSelectWeekday = onSelectWeekday
                )
            }
            if (dayFilteredSlots.isEmpty()) {
                item {
                    RoutineEmptyStateCard(
                        title = tr("প্রকাশিত রুটিন পাওয়া যায়নি", "No Published Routine Found"),
                        subtitle = tr(
                            "স্কুল প্রশাসন কর্তৃক ক্লাস রুটিন প্রকাশিত হলে এখানে দেখা যাবে।",
                            "Published class routines will appear here once released by school administration."
                        )
                    )
                }
            } else {
                items(dayFilteredSlots, key = { it.id.ifBlank { "${it.weekday}_${it.periodOrder}_${it.className}" } }) { slot ->
                    RoutineSlotCard(
                        slot = slot,
                        showClassSectionLabel = userRole == UserRole.TEACHER,
                        canEdit = false,
                        onEdit = {},
                        onDelete = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekdayFilterStrip(
    selectedWeekday: String,
    onSelectWeekday: (String) -> Unit
) {
    val isBn = isBengali()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChip(
            selected = selectedWeekday == "ALL",
            onClick = { onSelectWeekday("ALL") },
            label = { Text(tr("সকল বার", "All Days"), fontFamily = BengaliFontFamily, fontSize = 11.sp) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)),
            modifier = Modifier.testTag("weekday_filter_ALL")
        )
        UdbhashRoutineScheduleConstants.WEEKDAYS_BN.forEach { day ->
            FilterChip(
                selected = selectedWeekday == day,
                onClick = { onSelectWeekday(day) },
                label = {
                    Text(
                        UdbhashRoutineScheduleConstants.localizeWeekday(day, isBn),
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)),
                modifier = Modifier.testTag("weekday_filter_$day")
            )
        }
    }
}
