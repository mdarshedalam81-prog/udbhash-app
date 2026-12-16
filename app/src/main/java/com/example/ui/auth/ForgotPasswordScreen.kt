package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.localizedString

@Composable
fun ForgotPasswordScreen(
    state: ForgotPasswordFormState,
    onEmailChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var bannerOffsetY by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        if ((state.errorMessage != null || state.successMessage != null) && bannerOffsetY > 0) {
            scrollState.animateScrollTo((bannerOffsetY - 40).coerceAtLeast(0))
        }
    }

    BackHandler(onBack = onBackToLogin)

    UdbhashAuthScaffold(
        modifier = modifier.testTag("forgot_password_screen"),
        scrollState = scrollState
    ) {
        UdbhashAuthBrandHeader(
            title = localizedString(id = R.string.forgot_title),
            subtitle = localizedString(id = R.string.forgot_subtitle)
        )

        Spacer(modifier = Modifier.height(20.dp))

        UdbhashTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = localizedString(id = R.string.login_identifier_label),
            placeholder = localizedString(id = R.string.login_identifier_hint),
            leadingIcon = Icons.Rounded.Email,
            errorText = state.emailError,
            testTag = "forgot_identifier_input",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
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

        state.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(14.dp))
            UdbhashStatusBanner(
                message = error,
                tone = BannerTone.ERROR,
                modifier = Modifier
                    .testTag("forgot_error_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
        }

        state.successMessage?.let { success ->
            Spacer(modifier = Modifier.height(14.dp))
            UdbhashStatusBanner(
                message = success,
                tone = BannerTone.SUCCESS,
                modifier = Modifier
                    .testTag("forgot_success_banner")
                    .onGloballyPositioned { bannerOffsetY = it.positionInParent().y.toInt() }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                focusManager.clearFocus()
                onSubmitClick()
            },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("forgot_submit_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UdbhashRoyalBlue,
                contentColor = UdbhashOnPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = UdbhashOnPrimary,
                    strokeWidth = 2.5.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.LockReset,
                    contentDescription = null,
                    tint = UdbhashOnPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = localizedString(id = R.string.forgot_submit_button),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = UdbhashOnPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(
            onClick = onBackToLogin,
            enabled = !state.isLoading,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("forgot_back_to_login_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = UdbhashAccentInk,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = localizedString(id = R.string.auth_back_to_login),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UdbhashAccentInk
            )
        }
    }
}
