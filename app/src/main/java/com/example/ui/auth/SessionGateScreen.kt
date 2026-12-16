package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AccountStatus
import com.example.model.SchoolUserProfile
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BrandDisplayFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyan
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FirebaseStaffRepository
import com.example.data.StaffRepository
import com.example.model.UserRole
import com.example.ui.dashboard.StaffViewModel
import com.example.ui.navigation.UdbhashRoleNavigationScaffold

import kotlinx.coroutines.tasks.await

@Composable
fun SessionGateScreen(
    viewModel: SessionProfileViewModel,
    onSignOutClick: () -> Unit,
    deepLink: com.example.model.CommunicationDeepLink? = null,
    onDeepLinkConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val completeForm by viewModel.completeForm.collectAsStateWithLifecycle()
    val emailVerificationState by viewModel.emailVerificationState.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is SessionProfileUiState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("session_loading"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = UdbhashAccentInk)
            }
        }

        is SessionProfileUiState.ProfileRequired -> {
            CompleteSchoolProfileScreen(
                form = completeForm,
                onFullNameChange = viewModel::onFullNameChange,
                onSchoolCodeChange = viewModel::onSchoolCodeChange,
                onMobileChange = viewModel::onMobileChange,
                onRoleSelected = viewModel::onRoleSelected,
                onSubmitClick = viewModel::submitProfileCompletion,
                onSignOutClick = onSignOutClick,
                modifier = modifier
            )
        }

        is SessionProfileUiState.Error -> {
            UdbhashAuthScaffold(modifier = modifier.testTag("session_error")) {
                UdbhashAuthBrandHeader(
                    title = localizedString(id = R.string.brand_name_bengali),
                    subtitle = localizedString(id = R.string.brand_tagline)
                )
                Spacer(modifier = Modifier.height(24.dp))
                UdbhashStatusBanner(message = state.message, tone = BannerTone.ERROR)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = viewModel::retryLoadProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("session_retry_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    )
                ) {
                    Text(
                        text = localizedString(id = R.string.retry_button),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("session_sign_out_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UdbhashCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = UdbhashPureWhite,
                        contentColor = UdbhashNavy
                    )
                ) {
                    Text(
                        text = localizedString(id = R.string.sign_out_button),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = UdbhashNavy
                    )
                }
            }
        }

        is SessionProfileUiState.Loaded -> {
            when (state.profile.resolvedStatus) {
                AccountStatus.PENDING -> PendingApprovalScreen(
                    profile = state.profile,
                    emailVerificationState = emailVerificationState,
                    onResendVerification = viewModel::resendVerificationEmail,
                    onRefreshVerification = viewModel::refreshEmailVerificationStatus,
                    onSignOutClick = onSignOutClick,
                    modifier = modifier
                )

                AccountStatus.REJECTED, AccountStatus.SUSPENDED -> RestrictedAccountScreen(
                    profile = state.profile,
                    onSignOutClick = onSignOutClick,
                    modifier = modifier
                )

                AccountStatus.APPROVED -> {
                    if (!state.profile.isAccountActive) {
                        RestrictedAccountScreen(
                            profile = state.profile,
                            onSignOutClick = onSignOutClick,
                            modifier = modifier
                        )
                    } else {
                        ApprovedRoleHomeScreen(
                            profile = state.profile,
                            onSignOutClick = onSignOutClick,
                            deepLink = deepLink,
                            onDeepLinkConsumed = onDeepLinkConsumed,
                            modifier = modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompleteSchoolProfileScreen(
    form: CompleteProfileFormState,
    onFullNameChange: (String) -> Unit,
    onSchoolCodeChange: (String) -> Unit,
    onMobileChange: (String) -> Unit,
    onRoleSelected: (com.example.model.PublicAccountRole) -> Unit,
    onSubmitClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    UdbhashAuthScaffold(modifier = modifier.testTag("complete_profile_screen")) {
        UdbhashAuthBrandHeader(
            title = localizedString(id = R.string.complete_profile_title),
            subtitle = localizedString(id = R.string.complete_profile_subtitle)
        )

        Spacer(modifier = Modifier.height(18.dp))

        form.errorMessage?.let {
            UdbhashStatusBanner(message = it, tone = BannerTone.ERROR)
            Spacer(modifier = Modifier.height(12.dp))
        }

        PublicRoleSelector(
            selectedRole = form.selectedRole,
            enabled = !form.isSubmitting,
            onRoleSelected = onRoleSelected
        )

        Spacer(modifier = Modifier.height(14.dp))

        UdbhashTextField(
            value = form.fullName,
            onValueChange = onFullNameChange,
            label = localizedString(id = R.string.signup_full_name_label),
            leadingIcon = Icons.Rounded.Person,
            errorText = form.fullNameError,
            testTag = "complete_profile_name_input",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            enabled = !form.isSubmitting
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = form.schoolCode,
            onValueChange = onSchoolCodeChange,
            label = localizedString(id = R.string.signup_school_code_label),
            placeholder = "SCH-DHK-001",
            leadingIcon = Icons.Rounded.Apartment,
            errorText = form.schoolCodeError,
            testTag = "complete_profile_school_input",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            enabled = !form.isSubmitting
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = form.mobileNumber,
            onValueChange = onMobileChange,
            label = localizedString(id = R.string.signup_mobile_label),
            leadingIcon = Icons.Rounded.PhoneAndroid,
            errorText = form.mobileError,
            testTag = "complete_profile_mobile_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            ),
            enabled = !form.isSubmitting
        )

        Spacer(modifier = Modifier.height(14.dp))

        UdbhashStatusBanner(
            message = localizedString(id = R.string.signup_admin_notice),
            tone = BannerTone.INFO
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSubmitClick,
            enabled = !form.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("complete_profile_submit_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary
            )
        ) {
            if (form.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = UdbhashOnPrimary,
                    strokeWidth = 2.5.dp
                )
            } else {
                Icon(Icons.Rounded.HowToReg, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedString(id = R.string.signup_submit_button),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSignOutClick,
            enabled = !form.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("complete_profile_sign_out_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UdbhashCardBorder)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = localizedString(id = R.string.sign_out_button),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PendingApprovalScreen(
    profile: SchoolUserProfile,
    emailVerificationState: EmailVerificationBannerState,
    onResendVerification: () -> Unit,
    onRefreshVerification: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    UdbhashAuthScaffold(modifier = modifier.testTag("pending_approval_screen")) {
        UdbhashAuthBrandHeader(
            title = localizedString(id = R.string.pending_title),
            subtitle = localizedString(id = R.string.pending_subtitle)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = UdbhashPureWhite,
            border = BorderStroke(1.dp, UdbhashCardBorder),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    color = UdbhashAccentInk.copy(alpha = 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.HourglassTop,
                            contentDescription = null,
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = profile.fullName,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = UdbhashNavy,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = tr(
                        "ভূমিকা: ${profile.resolvedRole.titleBn} • স্কুল কোড: ${profile.schoolCode}",
                        "Role: ${profile.resolvedRole.titleEn} • School Code: ${profile.schoolCode}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashSlateText,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (emailVerificationState.showBanner || emailVerificationState.feedbackMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            val bannerMessage = emailVerificationState.feedbackMessage ?: tr(
                "আপনার ইমেইল (${emailVerificationState.email.orEmpty()}) এখনো ভেরিফাই হয়নি। ইনবক্স বা স্প্যাম ফোল্ডারের লিংকে ট্যাপ করে ভেরিফাই করুন।",
                "Your email (${emailVerificationState.email.orEmpty()}) is not verified yet. Please tap the verification link in your inbox or spam folder."
            )
            val bannerTone = when {
                emailVerificationState.isFeedbackError -> BannerTone.ERROR
                emailVerificationState.isEmailVerified -> BannerTone.SUCCESS
                else -> BannerTone.INFO
            }
            UdbhashStatusBanner(
                message = bannerMessage,
                tone = bannerTone,
                modifier = Modifier.testTag("pending_verification_banner")
            )

            if (!emailVerificationState.isEmailVerified) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onResendVerification,
                        enabled = !emailVerificationState.isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pending_resend_verification_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = UdbhashPureWhite,
                            contentColor = UdbhashNavy
                        )
                    ) {
                        Text(
                            text = tr("ইমেইল আবার পাঠান", "Resend Email"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UdbhashNavy,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = onRefreshVerification,
                        enabled = !emailVerificationState.isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pending_refresh_verification_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        )
                    ) {
                        if (emailVerificationState.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = UdbhashOnPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = tr("ভেরিফিকেশন যাচাই করুন", "Check Verification"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = onSignOutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pending_sign_out_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UdbhashCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = UdbhashPureWhite,
                contentColor = UdbhashNavy
            )
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                tint = UdbhashNavy,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = localizedString(id = R.string.sign_out_button),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy
            )
        }
    }
}

@Composable
private fun RestrictedAccountScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    UdbhashAuthScaffold(modifier = modifier.testTag("restricted_account_screen")) {
        UdbhashAuthBrandHeader(
            title = localizedString(id = R.string.rejected_title),
            subtitle = localizedString(id = R.string.rejected_subtitle)
        )
        Spacer(modifier = Modifier.height(20.dp))
        UdbhashStatusBanner(
            message = tr(
                "${profile.fullName} — বর্তমান অবস্থা: ${profile.accountStatus}",
                "${profile.fullName} — Current Status: ${profile.accountStatus}"
            ),
            tone = BannerTone.ERROR
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedButton(
            onClick = onSignOutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("restricted_sign_out_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UdbhashCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = UdbhashPureWhite,
                contentColor = UdbhashNavy
            )
        ) {
            Icon(
                Icons.Rounded.Block,
                contentDescription = null,
                tint = UdbhashNavy,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = localizedString(id = R.string.sign_out_button),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy
            )
        }
    }
}

@Composable
private fun ApprovedRoleHomeScreen(
    profile: SchoolUserProfile,
    onSignOutClick: () -> Unit,
    deepLink: com.example.model.CommunicationDeepLink? = null,
    onDeepLinkConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val staffRepository: StaffRepository = remember { FirebaseStaffRepository(context) }
    val routineRepository: com.example.data.RoutineCalendarRepository = remember {
        com.example.data.FirebaseRoutineCalendarRepository(context)
    }
    val attendanceRepository: com.example.data.AttendanceRepository = remember {
        com.example.data.FirebaseAttendanceRepository(context)
    }
    val examRepository: com.example.data.ExamRepository = remember {
        com.example.data.FirebaseExamRepository(context)
    }
    val homeworkRepository: com.example.data.HomeworkRepository = remember {
        com.example.data.FirebaseHomeworkRepository(context)
    }
    val communicationRepository: com.example.data.CommunicationRepository = remember {
        com.example.data.FirebaseCommunicationRepository(context.applicationContext)
    }
    val staffViewModel: StaffViewModel = viewModel(
        key = "staff_vm_${profile.userId}",
        factory = StaffViewModel.Factory(
            staffRepository = staffRepository,
            userId = profile.userId,
            staffFullName = profile.fullName,
            autoLoad = (profile.resolvedRole == UserRole.STAFF)
        )
    )

    androidx.compose.runtime.LaunchedEffect(profile.userId) {
        if (com.google.firebase.FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
            runCatching {
                val token = com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
                if (!token.isNullOrBlank()) {
                    communicationRepository.syncFcmToken(token)
                }
            }
        }
    }

    UdbhashRoleNavigationScaffold(
        profile = profile,
        staffViewModel = staffViewModel,
        routineRepository = routineRepository,
        attendanceRepository = attendanceRepository,
        examRepository = examRepository,
        homeworkRepository = homeworkRepository,
        communicationRepository = communicationRepository,
        deepLink = deepLink,
        onDeepLinkConsumed = onDeepLinkConsumed,
        onSignOutClick = onSignOutClick,
        modifier = modifier.testTag("main_destination_screen")
    )
}


