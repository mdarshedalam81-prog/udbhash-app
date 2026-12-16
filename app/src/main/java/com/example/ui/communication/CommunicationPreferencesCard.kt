package com.example.ui.communication

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.messaging.UdbhashNotificationManager
import com.example.model.NotificationPreferencesState
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashMutedText
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.tr

@Composable
fun CommunicationPreferencesCard(
    preferences: NotificationPreferencesState,
    onUpdatePreferences: (NotificationPreferencesState) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(UdbhashNotificationManager.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("notification_preferences_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = UdbhashAccentInk)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("বিজ্ঞপ্তি ও পুশ পছন্দসমূহ", "Notification & Push Preferences"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "কোন কোন বিষয়ে তাৎক্ষণিক অ্যালার্ট চান তা নির্ধারণ করুন",
                            "Choose which topics trigger instant alerts"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = UdbhashMutedText
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("prefs_request_notification_permission"),
                    colors = ButtonDefaults.buttonColors(containerColor = UdbhashRoyalBlue, contentColor = UdbhashOnPrimary)
                ) {
                    Text(tr("অ্যান্ড্রয়েড নোটিফিকেশন অনুমতি চালু করুন", "Enable Android Notification Permission"))
                }
            }

            PreferenceSwitchRow(
                title = tr("পুশ নোটিফিকেশন সক্রিয়", "Push Notifications Enabled"),
                subtitle = tr("অ্যাপ বন্ধ থাকলেও গুরুত্বপূর্ণ বার্তা ও নোটিশ দেখান", "Show important notices & chats even when app is closed"),
                checked = preferences.pushEnabled,
                testTag = "pref_switch_push",
                onCheckedChange = { onUpdatePreferences(preferences.copy(pushEnabled = it)) }
            )
            PreferenceSwitchRow(
                title = tr("নোটিফিকেশন সাউন্ড", "Notification Sound"),
                subtitle = tr("সাধারণ ও একাডেমিক বিজ্ঞপ্তিতে শব্দ বাজান", "Play alert sound for academic updates"),
                checked = preferences.soundEnabled,
                testTag = "pref_switch_sound",
                onCheckedChange = { onUpdatePreferences(preferences.copy(soundEnabled = it)) }
            )
            PreferenceSwitchRow(
                title = tr("জরুরি ঘোষণা সর্বদা প্রদর্শন", "Always Show Urgent Alerts"),
                subtitle = tr("অন্যান্য বিজ্ঞপ্তি বন্ধ থাকলেও জরুরি নোটিশ দেখান", "Deliver urgent announcements even if quiet mode is on"),
                checked = preferences.urgentOnlyBypass,
                testTag = "pref_switch_urgent_bypass",
                onCheckedChange = { onUpdatePreferences(preferences.copy(urgentOnlyBypass = it)) }
            )

            HorizontalDivider(color = UdbhashCardBorder)

            PreferenceSwitchRow(
                title = tr("স্মার্ট নোটিশ বোর্ড", "Smart Notice Board"),
                subtitle = tr("নতুন সাধারণ ও প্রাতিষ্ঠানিক নোটিশ", "New general & institutional announcements"),
                checked = preferences.noticeAlerts,
                testTag = "pref_switch_notices",
                onCheckedChange = { onUpdatePreferences(preferences.copy(noticeAlerts = it)) }
            )
            PreferenceSwitchRow(
                title = tr("সরাসরি বার্তা", "Direct Messaging"),
                subtitle = tr("শিক্ষক, অভিভাবক বা প্রশাসনের নতুন বার্তা", "New messages from teachers, guardians, or admin"),
                checked = preferences.messageAlerts,
                testTag = "pref_switch_messages",
                onCheckedChange = { onUpdatePreferences(preferences.copy(messageAlerts = it)) }
            )
            PreferenceSwitchRow(
                title = tr("পরীক্ষা ও ফলাফল", "Exams & Results"),
                subtitle = tr("পরীক্ষার সূচি এবং ফলাফল প্রকাশের সতর্কতা", "Exam schedule & result publication updates"),
                checked = preferences.examAlerts,
                testTag = "pref_switch_exams",
                onCheckedChange = { onUpdatePreferences(preferences.copy(examAlerts = it)) }
            )
            PreferenceSwitchRow(
                title = tr("রুটিন ও ক্যালেন্ডার", "Routine & Calendar"),
                subtitle = tr("ক্লাস রুটিন পরিবর্তন ও আসন্ন ইভেন্ট", "Routine changes & upcoming events"),
                checked = preferences.routineAlerts,
                testTag = "pref_switch_routine",
                onCheckedChange = { onUpdatePreferences(preferences.copy(routineAlerts = it)) }
            )
            PreferenceSwitchRow(
                title = tr("বাড়ির কাজ ও ডেডলাইন", "Homework & Deadlines"),
                subtitle = tr("নতুন অ্যাসাইনমেন্ট ও জমাদানের শেষ সময়", "New assignments & submission reminders"),
                checked = preferences.homeworkAlerts,
                testTag = "pref_switch_homework",
                onCheckedChange = { onUpdatePreferences(preferences.copy(homeworkAlerts = it)) }
            )
            PreferenceSwitchRow(
                title = tr("উপস্থিতি তথ্য", "Attendance Alerts"),
                subtitle = tr("দৈনিক হাজিরা ও অনুপস্থিতি বিজ্ঞপ্তি", "Daily attendance & absence alerts"),
                checked = preferences.attendanceAlerts,
                testTag = "pref_switch_attendance",
                onCheckedChange = { onUpdatePreferences(preferences.copy(attendanceAlerts = it)) }
            )
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = UdbhashNavy
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = UdbhashMutedText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
