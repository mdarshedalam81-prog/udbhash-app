package com.example.ui.routine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Room
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RoutineCalendarNotification
import com.example.model.RoutineNotificationType
import com.example.model.RoutineSlotRecord
import com.example.model.RoutineStatus
import com.example.model.UdbhashRoutineScheduleConstants
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerRed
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
import com.example.ui.theme.isBengali
import com.example.ui.theme.localizeClass
import com.example.ui.theme.localizeSection
import com.example.ui.theme.tr

enum class RoutineDisplayMode {
    WEEKLY_TIMETABLE,
    DAILY_LIST
}

@Composable
fun RoutineDisplayModeToggle(
    mode: RoutineDisplayMode,
    onModeChange: (RoutineDisplayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = mode == RoutineDisplayMode.WEEKLY_TIMETABLE,
            onClick = { onModeChange(RoutineDisplayMode.WEEKLY_TIMETABLE) },
            label = {
                Text(
                    text = tr("সাপ্তাহিক সময়সূচি", "Weekly Timetable"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)
            ),
            modifier = Modifier.testTag("routine_mode_weekly_chip")
        )
        FilterChip(
            selected = mode == RoutineDisplayMode.DAILY_LIST,
            onClick = { onModeChange(RoutineDisplayMode.DAILY_LIST) },
            label = {
                Text(
                    text = tr("দৈনিক তালিকা", "Daily List"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = UdbhashRoyalBlue.copy(alpha = 0.14f)
            ),
            modifier = Modifier.testTag("routine_mode_daily_chip")
        )
    }
}

@Composable
fun TodayAndUpcomingSection(
    uiState: RoutineCalendarUiState,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val currentDayLabel = UdbhashRoutineScheduleConstants.localizeWeekday(uiState.currentWeekdayBn, isBn)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("routine_today_upcoming_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isFridayHoliday) Icons.Rounded.Weekend else Icons.Rounded.Upcoming,
                        contentDescription = null,
                        tint = UdbhashRoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (uiState.isFridayHoliday) {
                            tr("শুক্রবার (সাপ্তাহিক ছুটি) • পরবর্তী ক্লাস", "Friday (Weekly Off) • Upcoming Classes")
                        } else {
                            tr("আজকের ও পরবর্তী ক্লাস ($currentDayLabel)", "Today & Upcoming ($currentDayLabel)")
                        },
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UdbhashNavy
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = UdbhashSoftSurface
                ) {
                    Text(
                        text = tr("${uiState.todayClasses.size} টি আজ", "${uiState.todayClasses.size} today"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = UdbhashRoyalBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            val previewSlots = if (uiState.isFridayHoliday) {
                uiState.upcomingClasses.take(3)
            } else {
                uiState.upcomingClasses.ifEmpty { uiState.todayClasses }.take(3)
            }

            if (previewSlots.isEmpty()) {
                Text(
                    text = tr(
                        "আজ বা আসন্ন কর্মদিবসে কোনো প্রকাশিত ক্লাস নির্ধারিত নেই।",
                        "No published classes scheduled for today or upcoming school days."
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            } else {
                previewSlots.forEach { slot ->
                    val slotDay = UdbhashRoutineScheduleConstants.localizeWeekday(slot.weekday, isBn)
                    val subjectDisplay = if (slot.isBreakPeriod) {
                        UdbhashRoutineScheduleConstants.localizeBreakSubject(slot.subjectName, isBn)
                    } else {
                        slot.subjectName
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$slotDay • $subjectDisplay",
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = UdbhashNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${localizeClass(slot.className)} (${localizeSection(slot.sectionName)})" +
                                    if (slot.teacherName.isNotBlank()) " • ${slot.teacherName}" else "",
                                fontFamily = BengaliFontFamily,
                                fontSize = 11.sp,
                                color = UdbhashSlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = UdbhashSoftSurface
                        ) {
                            Text(
                                text = "${slot.startTime} - ${slot.endTime}",
                                fontFamily = BrandDisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                color = UdbhashRoyalBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyTimetableMatrix(
    slots: List<RoutineSlotRecord>,
    showClassSectionLabel: Boolean,
    canEdit: Boolean,
    onEditSlot: (RoutineSlotRecord) -> Unit,
    onDeleteSlot: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (slots.isEmpty()) {
        RoutineEmptyStateCard(
            title = tr("সাপ্তাহিক সময়সূচিতে কোনো ক্লাস নেই", "No Classes in Weekly Timetable"),
            subtitle = tr(
                "নির্বাচিত শ্রেণি, শাখা বা ভূমিকার জন্য প্রকাশিত রুটিন পাওয়া যায়নি।",
                "No published routine found for the selected class, section, or role."
            )
        )
        return
    }

    val isBn = isBengali()
    val groupedByDay = UdbhashRoutineScheduleConstants.WEEKDAYS_BN.mapNotNull { day ->
        val daySlots = slots
            .filter { it.weekday.equals(day, ignoreCase = true) }
            .sortedWith(compareBy<RoutineSlotRecord> { it.startMinutes }.thenBy { it.periodOrder })
        if (daySlots.isNotEmpty()) day to daySlots else null
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("weekly_timetable_matrix"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        groupedByDay.forEach { (day, daySlots) ->
            Surface(
                modifier = Modifier
                    .width(248.dp)
                    .testTag("weekly_day_column_$day"),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = UdbhashBrandDark,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = UdbhashRoutineScheduleConstants.localizeWeekday(day, isBn),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = UdbhashWhiteText
                            )
                            Text(
                                text = tr("${daySlots.size} পিরিয়ড", "${daySlots.size} periods"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 11.sp,
                                color = UdbhashCyanBright
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        daySlots.forEach { slot ->
                            WeeklyTimetableCell(
                                slot = slot,
                                showClassSectionLabel = showClassSectionLabel,
                                canEdit = canEdit,
                                onEdit = { onEditSlot(slot) },
                                onDelete = { onDeleteSlot(slot.id) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun WeeklyTimetableCell(
    slot: RoutineSlotRecord,
    showClassSectionLabel: Boolean,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = when {
        slot.isBreakPeriod -> UdbhashWarningBg
        slot.resolvedStatus == RoutineStatus.DRAFT -> UdbhashSoftSurface
        else -> UdbhashSoftSurface
    }
    val borderColor = when {
        slot.isBreakPeriod -> UdbhashWarningAmber.copy(alpha = 0.45f)
        slot.resolvedStatus == RoutineStatus.DRAFT -> UdbhashRoyalBlue.copy(alpha = 0.4f)
        else -> UdbhashCardBorder
    }

    val isBn = isBengali()
    val periodDisplay = UdbhashRoutineScheduleConstants.localizePeriod(slot.periodName, isBn)
    val subjectDisplay = if (slot.isBreakPeriod) {
        val bSub = UdbhashRoutineScheduleConstants.localizeBreakSubject(slot.subjectName, isBn)
        tr("বিরতি: $bSub", "Break: $bSub")
    } else {
        slot.subjectName
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_cell_${slot.id.ifBlank { "${slot.weekday}_${slot.periodOrder}" }}"),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = periodDisplay,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (slot.isBreakPeriod) UdbhashWarningAmber else UdbhashRoyalBlue
                )
                Text(
                    text = "${slot.startTime}–${slot.endTime}",
                    fontFamily = BrandDisplayFontFamily,
                    fontSize = 10.sp,
                    color = UdbhashSlateText
                )
            }

            Text(
                text = subjectDisplay,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = UdbhashNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!slot.isBreakPeriod && slot.teacherName.isNotBlank()) {
                Text(
                    text = tr("শিক্ষক: ${slot.teacherName}", "Teacher: ${slot.teacherName}"),
                    fontFamily = BengaliFontFamily,
                    fontSize = 11.sp,
                    color = UdbhashSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val metaParts = buildList {
                if (showClassSectionLabel) add("${localizeClass(slot.className)} (${localizeSection(slot.sectionName)})")
                if (slot.roomNumber.isNotBlank()) add(slot.roomNumber)
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" • "),
                    fontFamily = BengaliFontFamily,
                    fontSize = 10.sp,
                    color = UdbhashRoyalBlue
                )
            }

            if (canEdit && slot.id.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadgePill(slot = slot)
                    Row {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("edit_slot_matrix_${slot.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit routine slot",
                                tint = UdbhashRoyalBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("delete_slot_matrix_${slot.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete routine slot",
                                tint = UdbhashDangerRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoutineSlotCard(
    slot: RoutineSlotRecord,
    showClassSectionLabel: Boolean,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    val dayDisplay = UdbhashRoutineScheduleConstants.localizeWeekday(slot.weekday, isBn)
    val periodDisplay = UdbhashRoutineScheduleConstants.localizePeriod(slot.periodName, isBn)
    val subjectDisplay = if (slot.isBreakPeriod) {
        val bSub = UdbhashRoutineScheduleConstants.localizeBreakSubject(slot.subjectName, isBn)
        tr("বিরতি: $bSub", "Break: $bSub")
    } else {
        slot.subjectName
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("routine_slot_card_${slot.id.ifBlank { "${slot.weekday}_${slot.periodOrder}" }}"),
        shape = RoundedCornerShape(14.dp),
        color = if (slot.isBreakPeriod) UdbhashWarningBg else UdbhashPureWhite,
        border = BorderStroke(
            1.dp,
            if (slot.isBreakPeriod) UdbhashWarningAmber.copy(alpha = 0.4f) else UdbhashCardBorder
        )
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (slot.isBreakPeriod) Icons.Rounded.Coffee else Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (slot.isBreakPeriod) UdbhashWarningAmber else UdbhashRoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$dayDisplay • $periodDisplay",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
                Text(
                    text = "${slot.startTime} - ${slot.endTime}",
                    fontFamily = BrandDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = UdbhashRoyalBlue
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = subjectDisplay,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    if (!slot.isBreakPeriod && slot.teacherName.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = UdbhashSlateText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = tr("শিক্ষক: ${slot.teacherName}", "Teacher: ${slot.teacherName}"),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showClassSectionLabel) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = UdbhashRoyalBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${localizeClass(slot.className)} (${localizeSection(slot.sectionName)})",
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 11.sp,
                                    color = UdbhashRoyalBlue
                                )
                            }
                        }
                        if (slot.roomNumber.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Room,
                                    contentDescription = null,
                                    tint = UdbhashCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = slot.roomNumber,
                                    fontFamily = BrandDisplayFontFamily,
                                    fontSize = 11.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                    }
                }

                if (canEdit && slot.id.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusBadgePill(slot = slot)
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("edit_slot_${slot.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit routine slot",
                                tint = UdbhashRoyalBlue
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_slot_${slot.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete routine slot",
                                tint = UdbhashDangerRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(slot: RoutineSlotRecord) {
    val isDraft = slot.resolvedStatus == RoutineStatus.DRAFT
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isDraft) UdbhashWarningBg else UdbhashSuccessBg
    ) {
        Text(
            text = slot.resolvedStatus.localizedTitle(isBengali()),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = if (isDraft) UdbhashWarningAmber else UdbhashSuccessGreen,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun RoutineNotificationsPanel(
    notifications: List<RoutineCalendarNotification>,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("routine_notifications_panel"),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (notifications.isEmpty()) {
            item {
                RoutineEmptyStateCard(
                    title = tr("কোনো রুটিন বা ক্যালেন্ডার বিজ্ঞপ্তি নেই", "No Routine or Calendar Notices"),
                    subtitle = tr(
                        "রুটিন প্রকাশিত হলে বা গুরুত্বপূর্ণ ইভেন্ট যুক্ত হলে এখানে স্বয়ংক্রিয়ভাবে প্রদর্শিত হবে।",
                        "Routine updates and important calendar announcements will appear here automatically."
                    )
                )
            }
        } else {
            items(notifications, key = { it.id.ifBlank { it.dedupeKey } }) { notif ->
                val isCalendar = notif.resolvedType == RoutineNotificationType.CALENDAR_EVENT
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("routine_notification_item_${notif.id.ifBlank { notif.dedupeKey }}"),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = if (isCalendar) UdbhashWarningAmber else UdbhashRoyalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isCalendar) UdbhashWarningBg else UdbhashSoftSurface
                                ) {
                                    Text(
                                        text = notif.resolvedType.localizedTitle(isBn),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isCalendar) UdbhashWarningAmber else UdbhashRoyalBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            if (notif.relatedEventDate.isNotBlank()) {
                                Text(
                                    text = notif.relatedEventDate,
                                    fontFamily = BrandDisplayFontFamily,
                                    fontSize = 11.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                        Text(
                            text = notif.title,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                        Text(
                            text = notif.message,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashSlateText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoutineEmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("routine_empty_state"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = UdbhashCyan,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )
            Text(
                text = subtitle,
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                color = UdbhashSlateText
            )
        }
    }
}
