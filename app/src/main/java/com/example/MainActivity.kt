package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppBrandingRepository
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.DataStoreAuthPreferencesRepository
import com.example.data.DataStoreLanguagePreferencesRepository
import com.example.data.DataStoreOnboardingPreferencesRepository
import com.example.data.DataStoreThemePreferencesRepository
import com.example.data.DataStoreVoicePreferencesRepository
import com.example.data.FirebaseAppBrandingRepository
import com.example.data.FirebaseSchoolUserRepository
import com.example.data.InMemoryAppBrandingRepository
import com.example.data.RetrofitSchoolServerAuthClient
import com.example.data.SharedPendingRegistrationDraftStore
import com.example.messaging.UdbhashNotificationManager
import com.example.model.AppBrandingConfig
import com.example.model.CommunicationDeepLink
import com.example.security.configureAppCheck
import com.example.ui.auth.AuthFlowScreen
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.SessionGateScreen
import com.example.ui.auth.SessionProfileViewModel
import com.example.ui.branding.LocalAppBranding
import com.example.ui.navigation.StartupNavigationViewModel
import com.example.ui.navigation.StartupRoute
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.splash.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val pendingDeepLinkState = mutableStateOf<CommunicationDeepLink?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    UdbhashNotificationManager.ensureChannels(applicationContext)
    pendingDeepLinkState.value = UdbhashNotificationManager.extractDeepLinkFromIntent(intent)

    val appContext = applicationContext
    val onboardingRepository = DataStoreOnboardingPreferencesRepository(appContext)
    val authPreferencesRepository = DataStoreAuthPreferencesRepository(appContext)
    val languagePreferencesRepository = DataStoreLanguagePreferencesRepository(appContext)
    val themePreferencesRepository = DataStoreThemePreferencesRepository(appContext)
    val voicePreferencesRepository = DataStoreVoicePreferencesRepository(appContext)
    val userRepository = FirebaseSchoolUserRepository(appContext)
    val brandingRepository: AppBrandingRepository = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
      FirebaseAppBrandingRepository(appContext)
    } else {
      InMemoryAppBrandingRepository()
    }

    setContent {
      val selectedLanguage by languagePreferencesRepository.selectedLanguage
        .collectAsStateWithLifecycle(initialValue = AppLanguage.BENGALI)
      val selectedThemeMode by themePreferencesRepository.selectedThemeMode
        .collectAsStateWithLifecycle(initialValue = AppThemeMode.LIGHT)
      val appBranding by brandingRepository.observeBranding()
        .collectAsStateWithLifecycle(initialValue = AppBrandingConfig.DEFAULT)
      val coroutineScope = rememberCoroutineScope()

      MyApplicationTheme(
        themeMode = selectedThemeMode,
        onThemeModeChange = { newMode ->
          coroutineScope.launch {
            themePreferencesRepository.setThemeMode(newMode)
          }
        },
        appLanguage = selectedLanguage,
        onLanguageChange = { newLanguage ->
          coroutineScope.launch {
            languagePreferencesRepository.setLanguage(newLanguage)
          }
        }
      ) {
        CompositionLocalProvider(LocalAppBranding provides appBranding) {
        val startupViewModel: StartupNavigationViewModel = viewModel(
          factory = StartupNavigationViewModel.Factory(
            onboardingRepository = onboardingRepository,
            userRepository = userRepository
          )
        )
        val startupRoute by startupViewModel.startupRoute.collectAsStateWithLifecycle()
        val credentialManager = remember { CredentialManager.create(this@MainActivity) }

        AnimatedContent(
          targetState = startupRoute,
          contentKey = { route -> route.routeKey },
          transitionSpec = {
            when {
              initialState is StartupRoute.Splash -> {
                fadeIn(animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)) togetherWith
                  fadeOut(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))
              }

              initialState is StartupRoute.Onboarding && targetState is StartupRoute.Login -> {
                (fadeIn(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)) +
                  slideInHorizontally(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                  (fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                    slideOutHorizontally(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) { -it / 6 })
              }

              else -> {
                fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) togetherWith
                  fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
              }
            }
          },
          label = "udbhash_startup_navigation"
        ) { route ->
          when (route) {
            is StartupRoute.Splash -> {
              SplashScreen(
                onSplashFinished = startupViewModel::onSplashFinished,
                voicePreferencesRepository = voicePreferencesRepository
              )
            }

            is StartupRoute.Onboarding -> {
              OnboardingScreen(
                onOnboardingCompleted = startupViewModel::completeOnboarding
              )
            }

            is StartupRoute.Login -> {
              val serverAuthClient = remember { RetrofitSchoolServerAuthClient() }
              val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModel.Factory(
                  userRepository = userRepository,
                  serverAuthClient = serverAuthClient,
                  authPreferencesRepository = authPreferencesRepository,
                  pendingDraftStore = SharedPendingRegistrationDraftStore
                )
              )
              AuthFlowScreen(viewModel = authViewModel)
            }

            is StartupRoute.AuthenticatedSession -> {
              key(route.userId) {
                val sessionViewModel: SessionProfileViewModel = viewModel(
                  key = route.userId,
                  factory = SessionProfileViewModel.Factory(
                    userRepository = userRepository,
                    currentUserId = route.userId,
                    initialDisplayName = route.displayName,
                    pendingDraftStore = SharedPendingRegistrationDraftStore
                  )
                )
                SessionGateScreen(
                  viewModel = sessionViewModel,
                  deepLink = pendingDeepLinkState.value,
                  onDeepLinkConsumed = { pendingDeepLinkState.value = null },
                  onSignOutClick = {
                    SharedPendingRegistrationDraftStore.clear()
                    coroutineScope.launch {
                      userRepository.signOut(credentialManager)
                    }
                  }
                )
              }
            }
          }
        }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    pendingDeepLinkState.value = UdbhashNotificationManager.extractDeepLinkFromIntent(intent)
  }
}
