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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.model.CalendarEventCategory
import com.example.model.CalendarEventRecord
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr

@Composable
fun AcademicCalendarPanel(
    uiState: RoutineCalendarUiState,
    onCategorySelected: (CalendarEventCategory?) -> Unit,
    onAddEventClick: () -> Unit,
    onEditEventClick: (CalendarEventRecord) -> Unit,
    onDeleteEventClick: (String) -> Unit,
    onSyncRemindersClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = isBengali()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("academic_calendar_panel"),
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Admin Action Bar
        if (uiState.canManageCalendar) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddEventClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("calendar_add_event_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("নতুন ইভেন্ট", "New Event"), fontFamily = BengaliFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onSyncRemindersClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashAccentInk),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("calendar_sync_reminders_button")
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr("রিমাইন্ডার পাঠান", "Send Reminders"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = UdbhashAccentInk
                        )
                    }
                }
            }
        } else {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = UdbhashAccentInk)
                        Text(
                            text = tr(
                                "প্রাতিষ্ঠানিক একাডেমিক ক্যালেন্ডার (শিক্ষাবর্ষ ${uiState.selectedAcademicYear}) • শুধুমাত্র পাঠযোগ্য",
                                "Institutional Academic Calendar (Session ${uiState.selectedAcademicYear}) • Read-only"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            color = UdbhashNavy
                        )
                    }
                }
            }
        }

        // Upcoming important events highlight
        if (uiState.upcomingImportantEvents.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_upcoming_highlights"),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashWarningBg,
                    border = BorderStroke(1.dp, UdbhashWarningAmber.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = UdbhashWarningAmber)
                            Text(
                                text = tr(
                                    "আসন্ন গুরুত্বপূর্ণ ইভেন্ট (আগামী ১৪ দিন)",
                                    "Upcoming Important Events (Next 14 Days)"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = UdbhashNavy
                            )
                        }
                        uiState.upcomingImportantEvents.take(3).forEach { ev ->
                            Text(
                                text = "• ${ev.eventDate}: ${ev.title} (${ev.resolvedCategory.localizedTitle(isBn)})",
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedCalendarCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = {
                        Text(
                            tr("সকল ইভেন্ট (${uiState.allEvents.size})", "All Events (${uiState.allEvents.size})"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                        selectedLabelColor = UdbhashAccentInk
                    ),
                    modifier = Modifier.testTag("calendar_filter_ALL")
                )
                CalendarEventCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = uiState.selectedCalendarCategory == cat,
                        onClick = { onCategorySelected(cat) },
                        label = { Text(cat.localizedTitle(isBn), fontFamily = BengaliFontFamily, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UdbhashAccentInk.copy(alpha = 0.14f),
                            selectedLabelColor = UdbhashAccentInk
                        ),
                        modifier = Modifier.testTag("calendar_filter_${cat.name}")
                    )
                }
            }
        }

        if (uiState.filteredEvents.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_empty_state"),
                    shape = RoundedCornerShape(14.dp),
                    color = UdbhashPureWhite,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Event,
                            contentDescription = null,
                            tint = UdbhashCyan,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = tr(
                                "নির্বাচিত ক্যাটাগরিতে কোনো একাডেমিক ইভেন্ট নেই",
                                "No academic events found in this category"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = UdbhashNavy
                        )
                        if (uiState.canManageCalendar) {
                            Text(
                                text = tr(
                                    "উপরের 'নতুন ইভেন্ট' বাটনে ট্যাপ করে ছুটি, পরীক্ষা বা শিক্ষাবর্ষের তারিখ যুক্ত করুন।",
                                    "Tap 'New Event' above to add holidays, exams, or academic dates."
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }
            }
        } else {
            items(uiState.filteredEvents, key = { it.id.ifBlank { "${it.title}_${it.eventDate}" } }) { event ->
                CalendarEventCard(
                    event = event,
                    canManage = uiState.canManageCalendar,
                    onEdit = { onEditEventClick(event) },
                    onDelete = { onDeleteEventClick(event.id) }
                )
            }
        }
    }
}

@Composable
private fun CalendarEventCard(
    event: CalendarEventRecord,
    canManage: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val category = event.resolvedCategory
    val (badgeBg, badgeText) = when (category) {
        CalendarEventCategory.HOLIDAY -> UdbhashDangerBg to UdbhashDangerRed
        CalendarEventCategory.EXAM -> UdbhashWarningBg to UdbhashWarningAmber
        CalendarEventCategory.ACADEMIC_YEAR -> UdbhashSuccessBg to UdbhashSuccessGreen
        else -> UdbhashSoftSurface to UdbhashAccentInk
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("calendar_event_card_${event.id.ifBlank { event.title }}"),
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = category.localizedTitle(isBengali()),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val dateLabel = if (event.endDate.isNotBlank()) {
                        "${event.eventDate} – ${event.endDate}"
                    } else {
                        event.eventDate
                    }
                    Text(
                        text = dateLabel,
                        fontFamily = BrandDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk
                    )
                    if (canManage && event.id.isNotBlank()) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("calendar_edit_${event.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit event",
                                tint = UdbhashAccentInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("calendar_delete_${event.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete event",
                                tint = UdbhashDangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = event.title,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = UdbhashNavy
            )

            if (event.description.isNotBlank()) {
                Text(
                    text = event.description,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
            }
        }
    }
}
