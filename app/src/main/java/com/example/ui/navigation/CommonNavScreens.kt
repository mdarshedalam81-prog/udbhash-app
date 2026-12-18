package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccountStatus
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.SettingsLanguageSelectorCard
import com.example.ui.theme.SettingsThemeSelectorCard
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashBrandDark
import com.example.ui.theme.UdbhashBrandDivider
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr

@Composable
fun ProfileScreen(
    profile: SchoolUserProfile,
    modifier: Modifier = Modifier
) {
    val statusLabel = when (profile.resolvedStatus) {
        AccountStatus.APPROVED -> tr("অনুমোদিত ও সক্রিয়", "Approved & Active")
        AccountStatus.PENDING -> tr("অনুমোদনের অপেক্ষায়", "Pending Approval")
        AccountStatus.REJECTED -> tr("প্রত্যাখ্যাত", "Rejected")
        AccountStatus.SUSPENDED -> tr("স্থগিত", "Suspended")
    }
    val statusColor = when (profile.resolvedStatus) {
        AccountStatus.APPROVED -> UdbhashSuccessGreen
        AccountStatus.PENDING -> UdbhashWarningAmber
        AccountStatus.REJECTED, AccountStatus.SUSPENDED -> UdbhashActionDanger
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_profile"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashBrandDark,
                border = BorderStroke(1.dp, UdbhashBrandDivider)
            ) {
                Box(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = UdbhashCyanBright.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = UdbhashCyanBright,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = profile.fullName,
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = UdbhashWhiteText
                            )
                            Text(
                                text = tr(profile.resolvedRole.titleBn, profile.resolvedRole.titleEn),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.sp,
                                color = UdbhashCyanBright
                            )
                            Text(
                                text = tr(
                                    "প্রতিষ্ঠান কোড: ${profile.schoolCode}",
                                    "School Code: ${profile.schoolCode}"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = UdbhashWhiteText.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = tr("ব্যক্তিগত ও প্রাতিষ্ঠানিক তথ্য", "Personal & Institutional Info"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    ProfileDataRow(
                        label = tr("আইডি নম্বর", "ID Number"),
                        value = profile.studentOrStaffId ?: profile.userId.take(10).uppercase().ifBlank { tr("প্রযোজ্য নয়", "N/A") }
                    )
                    HorizontalDivider(color = UdbhashCardBorder)
                    ProfileDataRow(
                        label = tr("মোবাইল নম্বর", "Mobile Number"),
                        value = profile.mobileNumber.ifBlank { tr("প্রদত্ত নয়", "Not provided") }
                    )
                    HorizontalDivider(color = UdbhashCardBorder)
                    ProfileDataRow(
                        label = tr("অ্যাকাউন্ট অবস্থা", "Account Status"),
                        value = statusLabel,
                        valueColor = statusColor
                    )
                    HorizontalDivider(color = UdbhashCardBorder)
                    ProfileDataRow(
                        label = tr("পদবী / বিভাগ", "Designation / Dept"),
                        value = profile.designation?.takeIf { it.isNotBlank() }
                            ?: profile.department?.takeIf { it.isNotBlank() }
                            ?: tr(profile.resolvedRole.titleBn, profile.resolvedRole.titleEn)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDataRow(label: String, value: String, valueColor: Color = UdbhashNavy) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = BengaliFontFamily,
            fontSize = 13.5.sp,
            color = UdbhashSlateText,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
fun NotificationsScreen(
    role: UserRole,
    routineNotifications: List<com.example.model.RoutineCalendarNotification> = emptyList(),
    attendanceNotifications: List<com.example.model.AttendanceNotificationRecord> = emptyList(),
    examNotifications: List<com.example.model.ExamNotificationRecord> = emptyList(),
    homeworkNotifications: List<com.example.model.HomeworkNotificationRecord> = emptyList(),
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    onNavigateDeepLink: (route: String, relatedEntityId: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_notif_${role.name}",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = com.example.data.UnconfiguredCommunicationRepository(),
            fileGateway = com.example.data.NoOpCommunicationFileGateway(),
            preferencesRepository = com.example.data.InMemoryNotificationPreferencesRepository(),
            userProfile = SchoolUserProfile(role = role.name)
        )
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_notifications")
    ) {
        com.example.ui.communication.NotificationCenterScreen(
            viewModel = resolvedViewModel,
            onNavigateDeepLink = onNavigateDeepLink
        )
    }
}

@Composable
fun MessagesScreen(
    profile: SchoolUserProfile,
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    modifier: Modifier = Modifier
) {
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_msg_${profile.userId}_${profile.role}",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = com.example.data.UnconfiguredCommunicationRepository(),
            fileGateway = com.example.data.NoOpCommunicationFileGateway(),
            preferencesRepository = com.example.data.InMemoryNotificationPreferencesRepository(),
            userProfile = profile
        )
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_messages")
    ) {
        com.example.ui.communication.MessagingHubScreen(viewModel = resolvedViewModel)
    }
}

@Composable
fun HelpSupportScreen(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_help_support"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(16.dp),
                color = UdbhashPureWhite,
                border = BorderStroke(1.dp, UdbhashCardBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.Help, contentDescription = null, tint = UdbhashAccentInk)
                        Text(
                            text = tr("উদ্ভাস হেল্পডেস্ক ও গ্রাহক সহায়তা", "Udbhash Helpdesk & Customer Support"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = UdbhashNavy
                        )
                    }
                    Text(
                        text = tr(
                            "সফটওয়্যার ব্যবহার, লগইন সংক্রান্ত জটিলতা বা অ্যাকাউন্ট অনুমোদনে সহায়তার জন্য আমাদের সাথে যোগাযোগ করুন।",
                            "Contact our support team for assistance with app usage, login issues, or account verification."
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                    HorizontalDivider(color = UdbhashCardBorder)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(16.dp))
                        Text(
                            text = tr(
                                "হটলাইন: +880 9612-UDBHASH (সকাল ৯টা হতে বিকাল ৫টা)",
                                "Hotline: +880 9612-UDBHASH (9:00 AM - 5:00 PM)"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(16.dp))
                        Text(
                            text = tr("ইমেইল: support@udbhash.school", "Email: support@udbhash.school"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 13.sp,
                            color = UdbhashNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    communicationViewModel: com.example.ui.communication.CommunicationViewModel? = null,
    profile: SchoolUserProfile = SchoolUserProfile(),
    appUpdateViewModel: com.example.ui.update.AppUpdateViewModel? = null,
    appBrandingViewModel: com.example.ui.branding.AppBrandingViewModel? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resolvedViewModel = communicationViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_comm_settings",
        factory = com.example.ui.communication.CommunicationViewModel.Factory(
            repository = com.example.data.UnconfiguredCommunicationRepository(),
            fileGateway = com.example.data.NoOpCommunicationFileGateway(),
            preferencesRepository = com.example.data.InMemoryNotificationPreferencesRepository(),
            userProfile = profile
        )
    )
    val resolvedUpdateViewModel = appUpdateViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_update_settings",
        factory = com.example.ui.update.AppUpdateViewModel.Factory(
            repository = com.example.data.NoOpAppUpdateRepository()
        )
    )
    val resolvedBrandingViewModel = appBrandingViewModel ?: androidx.lifecycle.viewmodel.compose.viewModel(
        key = "fallback_branding_settings",
        factory = com.example.ui.branding.AppBrandingViewModel.Factory(
            repository = com.example.data.InMemoryAppBrandingRepository()
        )
    )
    val state by resolvedViewModel.uiState.collectAsStateWithLifecycle()
    val updateState by resolvedUpdateViewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("nav_screen_settings"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = tr("অ্যাপ ও অ্যাকাউন্ট সেটিংস", "App & Account Settings"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UdbhashNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            )
        }

        item {
            SettingsThemeSelectorCard(modifier = Modifier.widthIn(max = 720.dp))
        }

        item {
            SettingsLanguageSelectorCard(modifier = Modifier.widthIn(max = 720.dp))
        }

        if (profile.resolvedRole == UserRole.ADMIN) {
            item {
                com.example.ui.branding.AdminAppBrandingEditorCard(
                    actorProfile = profile,
                    viewModel = resolvedBrandingViewModel,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        item {
            com.example.ui.update.AppVersionAndUpdateCard(
                uiState = updateState,
                onCheckForUpdates = resolvedUpdateViewModel::checkForUpdatesManually,
                onOpenUpdateDialog = resolvedUpdateViewModel::reopenUpdateDialog,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }

        if (profile.resolvedRole == UserRole.ADMIN) {
            item {
                com.example.ui.update.AdminAppReleaseManagerCard(
                    uiState = updateState,
                    actorProfile = profile,
                    viewModel = resolvedUpdateViewModel,
                    modifier = Modifier.widthIn(max = 720.dp)
                )
            }
        }

        item {
            com.example.ui.communication.CommunicationPreferencesCard(
                preferences = state.notificationPreferences,
                onUpdatePreferences = resolvedViewModel::updateNotificationPreferences,
                modifier = Modifier.widthIn(max = 720.dp)
            )
        }
    }
}
