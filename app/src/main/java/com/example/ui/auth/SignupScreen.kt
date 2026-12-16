package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupervisedUserCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PublicAccountRole
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashBlue
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashPurple
import com.example.ui.theme.UdbhashRed
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashTeal
import com.example.ui.theme.localizedString
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashIsDarkMode

@Composable
fun SignupScreen(
    state: SignupFormState,
    onFullNameChange: (String) -> Unit,
    onSchoolCodeChange: (String) -> Unit,
    onMobileChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onRoleSelected: (PublicAccountRole) -> Unit,
    onSubmitClick: () -> Unit,
    onGoogleSignInClick: () -> Unit = {},
    onAddGoogleAccountClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var bannerOffsetY by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.errorMessage, state.infoMessage, state.successMessage) {
        if ((state.errorMessage != null || state.infoMessage != null || state.successMessage != null) && bannerOffsetY > 0) {
            scrollState.animateScrollTo((bannerOffsetY - 40).coerceAtLeast(0))
        }
    }

    BackHandler(onBack = onNavigateToLogin)

    UdbhashAuthScaffold(
        modifier = modifier.testTag("signup_screen"),
        scrollState = scrollState
    ) {
        UdbhashAuthBrandHeader(
            title = localizedString(id = R.string.signup_title),
            subtitle = localizedString(id = R.string.signup_subtitle)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = localizedString(id = R.string.signup_account_type_label),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            color = UdbhashNavy,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        // Only Student, Teacher, Guardian, and Staff are allowed during public signup.
        PublicRoleSelector(
            selectedRole = state.selectedRole,
            enabled = !state.isLoading,
            onRoleSelected = onRoleSelected
        )

        Spacer(modifier = Modifier.height(14.dp))

        UdbhashTextField(
            value = state.fullName,
            onValueChange = onFullNameChange,
            label = localizedString(id = R.string.signup_full_name_label),
            leadingIcon = Icons.Rounded.Person,
            errorText = state.fullNameError,
            testTag = "signup_full_name_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = state.schoolCode,
            onValueChange = onSchoolCodeChange,
            label = localizedString(id = R.string.signup_school_code_label),
            placeholder = "SCH-DHK-001",
            leadingIcon = Icons.Rounded.Apartment,
            errorText = state.schoolCodeError,
            testTag = "signup_school_code_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = state.mobileNumber,
            onValueChange = onMobileChange,
            label = localizedString(id = R.string.signup_mobile_label),
            leadingIcon = Icons.Rounded.PhoneAndroid,
            errorText = state.mobileError,
            testTag = "signup_mobile_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            ),
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = localizedString(id = R.string.signup_email_label),
            placeholder = localizedString(id = R.string.login_identifier_hint),
            leadingIcon = Icons.Rounded.Email,
            errorText = state.emailError,
            testTag = "signup_email_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = localizedString(id = R.string.signup_password_label),
            leadingIcon = Icons.Rounded.Lock,
            errorText = state.passwordError,
            testTag = "signup_password_input",
            isPassword = true,
            passwordVisible = state.isPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashTextField(
            value = state.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = localizedString(id = R.string.signup_confirm_password_label),
            leadingIcon = Icons.Rounded.Lock,
            errorText = state.confirmPasswordError,
            testTag = "signup_confirm_password_input",
            isPassword = true,
            passwordVisible = state.isConfirmPasswordVisible,
            onTogglePasswordVisibility = onToggleConfirmPasswordVisibility,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    if (!state.isLoading) onSubmitClick()
                }
            ),
            enabled = !state.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))

        UdbhashStatusBanner(
            message = localizedString(id = R.string.signup_admin_notice),
            tone = BannerTone.INFO
        )

        state.infoMessage?.let { info ->
            Spacer(modifier = Modifier.height(12.dp))
            UdbhashStatusBanner(
                message = info,
                tone = BannerTone.INFO,
                modifier = Modifier
                    .testTag("signup_info_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
        }

        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            UdbhashStatusBanner(
                message = error,
                tone = BannerTone.ERROR,
                modifier = Modifier
                    .testTag("signup_error_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
            if (state.showAddGoogleAccountAction) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAddGoogleAccountClick,
                    enabled = !state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("signup_add_google_account_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UdbhashRoyalBlue.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = UdbhashPureWhite,
                        contentColor = UdbhashNavy
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = com.example.ui.theme.UdbhashAccentInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            "ফোনে Google অ্যাকাউন্ট যোগ করুন",
                            "Add Google Account on Device"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UdbhashNavy
                    )
                }
            }
        }

        state.successMessage?.let { success ->
            Spacer(modifier = Modifier.height(12.dp))
            UdbhashStatusBanner(
                message = success,
                tone = BannerTone.SUCCESS,
                modifier = Modifier
                    .testTag("signup_success_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                onSubmitClick()
            },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("signup_submit_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 1.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = UdbhashOnPrimary,
                    strokeWidth = 2.5.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.HowToReg,
                    contentDescription = null,
                    tint = UdbhashOnPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedString(id = R.string.signup_submit_button),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashOnPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = UdbhashCardBorder)
            Text(
                text = localizedString(id = R.string.auth_or_divider),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = UdbhashNavy
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = UdbhashCardBorder)
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = {
                focusManager.clearFocus()
                onGoogleSignInClick()
            },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("signup_google_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UdbhashCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = UdbhashPureWhite,
                contentColor = UdbhashNavy
            )
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_google_logo),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = localizedString(id = R.string.auth_google_sign_in),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UdbhashNavy
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = localizedString(id = R.string.signup_have_account),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
            TextButton(
                onClick = onNavigateToLogin,
                enabled = !state.isLoading,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("signup_login_link")
            ) {
                Text(
                    text = localizedString(id = R.string.signup_login_link),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (udbhashIsDarkMode) UdbhashCyanBright else UdbhashBlue
                )
            }
        }
    }
}

@Composable
fun PublicRoleSelector(
    selectedRole: PublicAccountRole,
    enabled: Boolean,
    onRoleSelected: (PublicAccountRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PublicAccountRole.entries.chunked(2).forEach { rowRoles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowRoles.forEach { role ->
                    val selected = role == selectedRole
                    val (icon, unselectedIconColor) = when (role) {
                        PublicAccountRole.EDUCATION_ENTHUSIAST -> Icons.Rounded.School to UdbhashBlue
                        PublicAccountRole.GUARDIAN -> Icons.Rounded.FamilyRestroom to UdbhashPurple
                        PublicAccountRole.CLASS_TEACHER -> Icons.Rounded.SupervisedUserCircle to UdbhashTeal
                        PublicAccountRole.SUBJECT_TEACHER -> Icons.Rounded.Person to UdbhashCyanBright
                        PublicAccountRole.STAFF -> Icons.Rounded.Badge to UdbhashRed
                        PublicAccountRole.SMC_MEMBER -> Icons.Rounded.Apartment to UdbhashNavy
                    }
                    Surface(
                        onClick = { if (enabled) onRoleSelected(role) },
                        enabled = enabled,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("signup_role_${role.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) UdbhashRoyalBlue else UdbhashPureWhite,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) UdbhashRoyalBlue else UdbhashCardBorder
                        ),
                        shadowElevation = if (selected) 2.dp else 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tr(role.titleBn, role.titleEn),
                                tint = if (selected) UdbhashOnPrimary else unselectedIconColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(role.titleBn, role.titleEn),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selected) UdbhashOnPrimary else UdbhashNavy,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (rowRoles.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
