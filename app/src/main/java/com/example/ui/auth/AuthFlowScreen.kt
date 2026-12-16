package com.example.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Job

@Composable
fun AuthFlowScreen(
    viewModel: AuthViewModel,
    enableAutoSignIn: Boolean = true,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(enableAutoSignIn) {
        if (enableAutoSignIn) {
            autoSignInJob = attemptAutoGoogleSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onTokenReceived = { idToken ->
                    viewModel.signInWithGoogleIdToken(idToken)
                },
                onUnavailable = {}
            )
        }
    }

    LaunchedEffect(viewModel, context, credentialManager) {
        viewModel.googleSignInRequests.collect {
            autoSignInJob?.cancel()
            autoSignInJob = null
            launchInteractiveGoogleSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onTokenReceived = viewModel::signInWithGoogleIdToken,
                onCancelled = viewModel::onGoogleSignInCancelled,
                onError = { msg, suggestAddGoogleAccount ->
                    viewModel.onGoogleSignInError(msg, suggestAddGoogleAccount)
                }
            )
        }
    }

    AnimatedContent(
        targetState = uiState.currentRoute,
        modifier = modifier,
        transitionSpec = {
            fadeIn(tween(200)).togetherWith(fadeOut(tween(150)))
        },
        label = "auth_route_transition"
    ) { route ->
        when (route) {
            AuthRoute.LOGIN -> {
                LoginScreen(
                    state = uiState.login,
                    onIdentifierChange = viewModel::onLoginIdentifierChange,
                    onPasswordChange = viewModel::onLoginPasswordChange,
                    onTogglePasswordVisibility = viewModel::toggleLoginPasswordVisibility,
                    onRememberMeChange = viewModel::onRememberMeChange,
                    onForgotPasswordClick = { viewModel.navigateTo(AuthRoute.FORGOT_PASSWORD) },
                    onLoginClick = viewModel::submitLogin,
                    onGoogleSignInClick = {
                        if (!uiState.login.isLoading && !uiState.login.isGoogleLoading) {
                            autoSignInJob?.cancel()
                            autoSignInJob = null
                            viewModel.onGoogleSignInStarted()
                            launchInteractiveGoogleSignIn(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onTokenReceived = viewModel::signInWithGoogleIdToken,
                                onCancelled = viewModel::onGoogleSignInCancelled,
                                onError = { msg, suggestAddGoogleAccount ->
                                    viewModel.onGoogleSignInError(msg, suggestAddGoogleAccount)
                                }
                            )
                        }
                    },
                    onAddGoogleAccountClick = {
                        openAddGoogleAccountSettings(context)
                    },
                    onCreateAccountClick = { viewModel.navigateTo(AuthRoute.SIGNUP) }
                )
            }

            AuthRoute.SIGNUP -> {
                SignupScreen(
                    state = uiState.signup,
                    onFullNameChange = viewModel::onSignupFullNameChange,
                    onSchoolCodeChange = viewModel::onSignupSchoolCodeChange,
                    onMobileChange = viewModel::onSignupMobileChange,
                    onEmailChange = viewModel::onSignupEmailChange,
                    onPasswordChange = viewModel::onSignupPasswordChange,
                    onConfirmPasswordChange = viewModel::onSignupConfirmPasswordChange,
                    onTogglePasswordVisibility = viewModel::toggleSignupPasswordVisibility,
                    onToggleConfirmPasswordVisibility = viewModel::toggleSignupConfirmPasswordVisibility,
                    onRoleSelected = viewModel::onSignupRoleSelected,
                    onSubmitClick = viewModel::submitSignup,
                    onGoogleSignInClick = {
                        if (!uiState.signup.isLoading) {
                            autoSignInJob?.cancel()
                            autoSignInJob = null
                            viewModel.requestGoogleSignIn()
                        }
                    },
                    onAddGoogleAccountClick = {
                        openAddGoogleAccountSettings(context)
                    },
                    onNavigateToLogin = { viewModel.navigateTo(AuthRoute.LOGIN) }
                )
            }

            AuthRoute.FORGOT_PASSWORD -> {
                ForgotPasswordScreen(
                    state = uiState.forgotPassword,
                    onEmailChange = viewModel::onForgotEmailChange,
                    onSubmitClick = viewModel::submitForgotPassword,
                    onBackToLogin = { viewModel.navigateTo(AuthRoute.LOGIN) }
                )
            }
        }
    }
}
