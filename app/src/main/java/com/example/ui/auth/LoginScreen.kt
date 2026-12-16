package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashBlue
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.localizedString
import com.example.ui.theme.udbhashIsDarkMode

@Composable
fun LoginScreen(
    state: LoginFormState,
    onIdentifierChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onAddGoogleAccountClick: () -> Unit = {},
    onCreateAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val busy = state.isLoading || state.isGoogleLoading
    val scrollState = rememberScrollState()
    var bannerOffsetY by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.errorMessage, state.infoMessage) {
        if ((state.errorMessage != null || state.infoMessage != null) && bannerOffsetY > 0) {
            scrollState.animateScrollTo((bannerOffsetY - 40).coerceAtLeast(0))
        }
    }

    UdbhashAuthScaffold(
        modifier = modifier.testTag("login_screen"),
        scrollState = scrollState
    ) {
        UdbhashAuthBrandHeader(
            title = localizedString(id = R.string.login_welcome_title),
            subtitle = localizedString(id = R.string.login_welcome_subtitle)
        )

        Spacer(modifier = Modifier.height(20.dp))

        UdbhashTextField(
            value = state.identifier,
            onValueChange = onIdentifierChange,
            label = localizedString(id = R.string.login_identifier_label),
            placeholder = localizedString(id = R.string.login_identifier_hint),
            leadingIcon = Icons.Rounded.Email,
            errorText = state.identifierError,
            testTag = "login_identifier_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            enabled = !busy
        )

        Spacer(modifier = Modifier.height(14.dp))

        UdbhashTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = localizedString(id = R.string.login_password_label),
            leadingIcon = Icons.Rounded.Lock,
            errorText = state.passwordError,
            testTag = "login_password_input",
            isPassword = true,
            passwordVisible = state.isPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    if (!busy) onLoginClick()
                }
            ),
            enabled = !busy
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(enabled = !busy) { onRememberMeChange(!state.rememberMe) }
                    .padding(end = 8.dp)
                    .testTag("login_remember_me")
            ) {
                Checkbox(
                    checked = state.rememberMe,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = UdbhashRoyalBlue,
                        checkmarkColor = UdbhashOnPrimary,
                        uncheckedColor = UdbhashSlateText
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = localizedString(id = R.string.login_remember_me),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
            }

            TextButton(
                onClick = onForgotPasswordClick,
                enabled = !busy,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("login_forgot_password_button"),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = localizedString(id = R.string.login_forgot_password),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (udbhashIsDarkMode) UdbhashCyanBright else UdbhashBlue
                )
            }
        }

        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(10.dp))
            UdbhashStatusBanner(
                message = error,
                tone = BannerTone.ERROR,
                modifier = Modifier
                    .testTag("login_error_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
            if (state.showAddGoogleAccountAction) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAddGoogleAccountClick,
                    enabled = !busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_add_google_account_button"),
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
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = com.example.ui.theme.tr(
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

        state.infoMessage?.let { info ->
            Spacer(modifier = Modifier.height(10.dp))
            UdbhashStatusBanner(
                message = info,
                tone = BannerTone.INFO,
                modifier = Modifier
                    .testTag("login_info_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                onLoginClick()
            },
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button"),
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
                    imageVector = Icons.AutoMirrored.Rounded.Login,
                    contentDescription = null,
                    tint = UdbhashOnPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedString(id = R.string.login_primary_button),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashOnPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onGoogleSignInClick,
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_google_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, UdbhashCardBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = UdbhashPureWhite,
                contentColor = UdbhashNavy
            )
        ) {
            if (state.isGoogleLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = UdbhashAccentInk,
                    strokeWidth = 2.5.dp
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_google_logo),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = localizedString(id = R.string.auth_google_sign_in),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashNavy
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = localizedString(id = R.string.login_no_account),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = UdbhashNavy
            )
            TextButton(
                onClick = onCreateAccountClick,
                enabled = !busy,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("login_create_account_button")
            ) {
                Text(
                    text = localizedString(id = R.string.login_create_account),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (udbhashIsDarkMode) UdbhashCyanBright else UdbhashBlue
                )
            }
        }
    }
}
