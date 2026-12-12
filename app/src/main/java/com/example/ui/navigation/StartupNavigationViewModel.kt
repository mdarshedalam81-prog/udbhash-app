package com.example.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.OnboardingPreferencesRepository
import com.example.data.SchoolUserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StartupRoute {
    val routeKey: String

    data object Splash : StartupRoute {
        override val routeKey: String = "splash"
    }

    data object Onboarding : StartupRoute {
        override val routeKey: String = "onboarding"
    }

    data object Login : StartupRoute {
        override val routeKey: String = "login"
    }

    data class AuthenticatedSession(
        val userId: String,
        val displayName: String
    ) : StartupRoute {
        override val routeKey: String = "session_$userId"
    }
}

data class StartupAuthSnapshot(
    val userId: String? = null,
    val displayName: String = ""
)

internal fun resolveStartupRoute(
    splashCompleted: Boolean,
    isOnboardingCompleted: Boolean?,
    authSnapshot: StartupAuthSnapshot
): StartupRoute {
    if (!splashCompleted) {
        return StartupRoute.Splash
    }

    val uid = authSnapshot.userId
    if (!uid.isNullOrBlank()) {
        return StartupRoute.AuthenticatedSession(
            userId = uid,
            displayName = authSnapshot.displayName
        )
    }

    return when (isOnboardingCompleted) {
        null -> StartupRoute.Splash
        false -> StartupRoute.Onboarding
        true -> StartupRoute.Login
    }
}

class StartupNavigationViewModel(
    private val onboardingRepository: OnboardingPreferencesRepository,
    authSnapshotFlow: Flow<StartupAuthSnapshot>
) : ViewModel() {

    private val splashCompleted = MutableStateFlow(false)
    private var onboardingCompletionInFlight = false

    val onboardingCompletedState: StateFlow<Boolean?> = onboardingRepository.isOnboardingCompleted
        .map<Boolean, Boolean?> { it }
        .catch { emit(false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    val startupRoute: StateFlow<StartupRoute> = combine(
        splashCompleted,
        onboardingCompletedState,
        authSnapshotFlow
    ) { splashDone, onboardingDone, auth ->
        resolveStartupRoute(
            splashCompleted = splashDone,
            isOnboardingCompleted = onboardingDone,
            authSnapshot = auth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = StartupRoute.Splash
    )

    fun onSplashFinished() {
        if (!splashCompleted.value) {
            splashCompleted.value = true
        }
    }

    fun completeOnboarding() {
        if (onboardingCompletionInFlight) return
        onboardingCompletionInFlight = true
        viewModelScope.launch {
            try {
                onboardingRepository.setOnboardingCompleted(true)
            } finally {
                onboardingCompletionInFlight = false
            }
        }
    }

    class Factory(
        private val onboardingRepository: OnboardingPreferencesRepository,
        private val userRepository: SchoolUserRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StartupNavigationViewModel::class.java)) {
                val initialAuth = userRepository.currentFirebaseUser().let { user ->
                    StartupAuthSnapshot(
                        userId = user?.uid,
                        displayName = user?.displayName.orEmpty()
                    )
                }
                val authSnapshots = userRepository.authStateFlow()
                    .map { user ->
                        StartupAuthSnapshot(
                            userId = user?.uid,
                            displayName = user?.displayName.orEmpty()
                        )
                    }
                    .onStart { emit(initialAuth) }
                return StartupNavigationViewModel(
                    onboardingRepository = onboardingRepository,
                    authSnapshotFlow = authSnapshots
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
