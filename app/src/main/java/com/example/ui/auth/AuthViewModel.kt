package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AuthPreferencesRepository
import com.example.data.DuplicateRegistrationException
import com.example.data.PendingRegistrationDraft
import com.example.data.PendingRegistrationDraftStore
import com.example.data.SchoolServerAuthClient
import com.example.data.SchoolUserRepository
import com.example.data.ServerAuthOutcome
import com.example.data.ServerPasswordResetOutcome
import com.example.data.ServerRegistrationOutcome
import com.example.data.SharedPendingRegistrationDraftStore
import com.example.model.PublicAccountRole
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthRoute {
    LOGIN,
    SIGNUP,
    FORGOT_PASSWORD
}

data class LoginFormState(
    val identifier: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val isServerAuthConfigured: Boolean = true,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

data class SignupFormState(
    val fullName: String = "",
    val schoolCode: String = "",
    val mobileNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val selectedRole: PublicAccountRole = PublicAccountRole.STUDENT,
    val fullNameError: String? = null,
    val schoolCodeError: String? = null,
    val mobileError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isServerAuthConfigured: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val successMessage: String? = null
)

data class ForgotPasswordFormState(
    val identifier: String = "",
    val schoolCode: String = "",
    val mobileNumber: String = "",
    val identifierError: String? = null,
    val schoolCodeError: String? = null,
    val mobileError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

data class AuthUiState(
    val currentRoute: AuthRoute = AuthRoute.LOGIN,
    val login: LoginFormState = LoginFormState(),
    val signup: SignupFormState = SignupFormState(),
    val forgotPassword: ForgotPasswordFormState = ForgotPasswordFormState()
)

class AuthViewModel(
    private val userRepository: SchoolUserRepository,
    private val serverAuthClient: SchoolServerAuthClient,
    private val authPreferencesRepository: AuthPreferencesRepository,
    private val pendingDraftStore: PendingRegistrationDraftStore = SharedPendingRegistrationDraftStore
) : ViewModel() {

    private val serverEndpointConfigured = serverAuthClient.isServerEndpointConfigured()

    private val _uiState = MutableStateFlow(
        AuthUiState(
            login = LoginFormState(
                isServerAuthConfigured = serverEndpointConfigured
            ),
            signup = SignupFormState(
                isServerAuthConfigured = serverEndpointConfigured
            )
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _googleSignInRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val googleSignInRequests: SharedFlow<Unit> = _googleSignInRequests.asSharedFlow()

    init {
        viewModelScope.launch {
            val saved = authPreferencesRepository.rememberedLoginState.first()
            if (saved.rememberMe && saved.rememberedIdentifier.isNotBlank()) {
                _uiState.update { state ->
                    state.copy(
                        login = state.login.copy(
                            rememberMe = true,
                            identifier = saved.rememberedIdentifier
                        )
                    )
                }
            }
        }
    }

    fun navigateTo(route: AuthRoute) {
        if (route == AuthRoute.LOGIN) {
            pendingDraftStore.clear()
        }
        _uiState.update { state ->
            state.copy(
                currentRoute = route,
                login = state.login.copy(errorMessage = null, infoMessage = null),
                signup = state.signup.copy(errorMessage = null, infoMessage = null, successMessage = null),
                forgotPassword = state.forgotPassword.copy(errorMessage = null, successMessage = null)
            )
        }
    }

    // --- Login Actions ---
    fun onLoginIdentifierChange(value: String) {
        _uiState.update {
            it.copy(login = it.login.copy(identifier = value, identifierError = null, errorMessage = null))
        }
    }

    fun onLoginPasswordChange(value: String) {
        _uiState.update {
            it.copy(login = it.login.copy(password = value, passwordError = null, errorMessage = null))
        }
    }

    fun toggleLoginPasswordVisibility() {
        _uiState.update {
            it.copy(login = it.login.copy(isPasswordVisible = !it.login.isPasswordVisible))
        }
    }

    fun onRememberMeChange(checked: Boolean) {
        _uiState.update {
            it.copy(login = it.login.copy(rememberMe = checked))
        }
    }

    fun submitLogin() {
        val current = _uiState.value.login
        val identifier = current.identifier.trim()
        val password = current.password

        if (!serverEndpointConfigured) {
            pendingDraftStore.clear()
            if (identifier.isNotBlank()) {
                viewModelScope.launch {
                    authPreferencesRepository.saveRememberedIdentifier(current.rememberMe, identifier)
                }
            }
            onGoogleSignInStarted()
            _googleSignInRequests.tryEmit(Unit)
            return
        }

        val identifierError = when {
            identifier.isEmpty() -> trStatic("স্কুল আইডি, শিক্ষার্থী আইডি অথবা মোবাইল নম্বর লিখুন", "Enter your school ID, student ID, or mobile number")
            identifier.length < 4 -> trStatic("সঠিক আইডি অথবা মোবাইল নম্বর দিন", "Enter a valid ID or mobile number")
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> trStatic("পাসওয়ার্ড লিখুন", "Enter your password")
            password.length < 6 -> trStatic("পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে", "Password must be at least 6 characters")
            else -> null
        }

        if (identifierError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    login = it.login.copy(
                        identifierError = identifierError,
                        passwordError = passwordError
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(login = it.login.copy(isLoading = true, errorMessage = null, infoMessage = null))
            }
            authPreferencesRepository.saveRememberedIdentifier(current.rememberMe, identifier)

            when (val outcome = serverAuthClient.loginWithCredentials(identifier, password)) {
                is ServerAuthOutcome.AuthenticatedWithCustomToken -> {
                    val firebaseResult = userRepository.signInWithCustomToken(outcome.customToken)
                    _uiState.update { state ->
                        if (firebaseResult.isSuccess) {
                            state.copy(login = state.login.copy(isLoading = false, password = ""))
                        } else {
                            state.copy(
                                login = state.login.copy(
                                    isLoading = false,
                                    errorMessage = trStatic(
                                        "সেশন যাচাই করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                                        "Unable to verify session. Please try again."
                                    )
                                )
                            )
                        }
                    }
                }
                is ServerAuthOutcome.PendingApproval -> {
                    _uiState.update {
                        it.copy(login = it.login.copy(isLoading = false, infoMessage = outcome.message))
                    }
                }
                is ServerAuthOutcome.EndpointNotConfigured -> {
                    _uiState.update {
                        it.copy(
                            login = it.login.copy(
                                isLoading = false,
                                errorMessage = trStatic(
                                    "আইডি ও পাসওয়ার্ড লগইনের জন্য স্কুল সার্ভার সংযোগ এখনো সেট করা হয়নি। এখন গুগল দিয়ে প্রবেশ করুন।",
                                    "School server login endpoint is not configured yet. Please sign in with Google."
                                )
                            )
                        )
                    }
                }
                is ServerAuthOutcome.Failure -> {
                    _uiState.update {
                        it.copy(login = it.login.copy(isLoading = false, errorMessage = outcome.userMessage))
                    }
                }
            }
        }
    }

    fun onGoogleSignInStarted() {
        _uiState.update { state ->
            val onSignup = state.currentRoute == AuthRoute.SIGNUP
            state.copy(
                login = state.login.copy(
                    isGoogleLoading = !onSignup,
                    errorMessage = null,
                    infoMessage = null
                ),
                signup = state.signup.copy(
                    isLoading = if (onSignup) true else state.signup.isLoading,
                    errorMessage = null,
                    infoMessage = null,
                    successMessage = null
                )
            )
        }
    }

    fun onGoogleSignInCancelled() {
        val cancelMsg = trStatic(
            "গুগল সাইন-ইন বাতিল হয়েছে বা সম্পন্ন হয়নি। আবার গুগল বাটনে চাপ দিয়ে একটি Gmail অ্যাকাউন্ট নির্বাচন করুন (এমুলেটরে 'Sign in with ease' আসলে বামের 'SKIP' বাটনে চাপ দিন)।",
            "Google Sign-In was cancelled or did not complete. Tap the Google button again and select a Gmail account (on an emulator, tap 'SKIP' on 'Sign in with ease')."
        )
        _uiState.update { state ->
            val onSignup = state.currentRoute == AuthRoute.SIGNUP
            state.copy(
                login = state.login.copy(
                    isGoogleLoading = false,
                    infoMessage = if (!onSignup) cancelMsg else state.login.infoMessage
                ),
                signup = state.signup.copy(
                    isLoading = false,
                    infoMessage = if (onSignup) cancelMsg else state.signup.infoMessage
                )
            )
        }
    }

    fun onGoogleSignInError(userMessage: String) {
        _uiState.update { state ->
            val onSignup = state.currentRoute == AuthRoute.SIGNUP
            state.copy(
                login = state.login.copy(
                    isGoogleLoading = false,
                    errorMessage = if (!onSignup) userMessage else state.login.errorMessage
                ),
                signup = state.signup.copy(
                    isLoading = false,
                    errorMessage = if (onSignup) userMessage else state.signup.errorMessage
                )
            )
        }
    }

    fun signInWithGoogleIdToken(idToken: String) {
        viewModelScope.launch {
            val result = userRepository.signInWithGoogleIdToken(idToken)
            _uiState.update { state ->
                val onSignup = state.currentRoute == AuthRoute.SIGNUP
                if (result.isSuccess) {
                    state.copy(
                        login = state.login.copy(
                            isGoogleLoading = false,
                            errorMessage = null,
                            infoMessage = null
                        ),
                        signup = state.signup.copy(
                            isLoading = false,
                            errorMessage = null,
                            infoMessage = null
                        )
                    )
                } else {
                    val failure = result.exceptionOrNull()
                    android.util.Log.e("AuthViewModel", "Firebase signInWithCredential failed", failure)
                    val authCode = (failure as? FirebaseAuthException)?.errorCode
                    val msg = when {
                        failure is FirebaseNetworkException -> trStatic(
                            "ইন্টারনেট সংযোগ পাওয়া যাচ্ছে না। Wi-Fi বা মোবাইল ডেটা চালু করে আবার চেষ্টা করুন।",
                            "Network unavailable. Please turn on Wi-Fi or mobile data and try again."
                        )
                        authCode == "ERROR_USER_DISABLED" -> trStatic(
                            "এই গুগল অ্যাকাউন্টটি নিষ্ক্রিয় করা হয়েছে। বিদ্যালয় প্রশাসনের সাথে যোগাযোগ করুন।",
                            "This Google account has been disabled. Please contact school administration."
                        )
                        authCode == "ERROR_OPERATION_NOT_ALLOWED" -> trStatic(
                            "সার্ভারে Google Sign-In এখনো সক্রিয় করা হয়নি। Firebase Authentication-এ Google provider চালু করুন।",
                            "Google Sign-In is not enabled on Firebase Authentication yet."
                        )
                        authCode == "ERROR_INVALID_CREDENTIAL" -> trStatic(
                            "গুগল টোকেন যাচাই করা যায়নি। ডিভাইসের তারিখ ও সময় সঠিক আছে কি না দেখে আবার চেষ্টা করুন।",
                            "Could not verify Google token. Please ensure device date and time are accurate and try again."
                        )
                        authCode == "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> trStatic(
                            "এই ইমেইলের সাথে ভিন্ন লগইন পদ্ধতি যুক্ত আছে।",
                            "An account already exists with this email using a different sign-in method."
                        )
                        else -> trStatic(
                            "গুগল সাইন-ইন সম্পন্ন করা যায়নি। ইন্টারনেট সংযোগ ও গুগল প্লে সার্ভিস যাচাই করে আবার চেষ্টা করুন।",
                            "Could not complete Google Sign-In. Please check your connection and Google Play Services, then try again."
                        )
                    }
                    state.copy(
                        login = state.login.copy(
                            isGoogleLoading = false,
                            errorMessage = if (!onSignup) msg else state.login.errorMessage
                        ),
                        signup = state.signup.copy(
                            isLoading = false,
                            errorMessage = if (onSignup) msg else state.signup.errorMessage
                        )
                    )
                }
            }
        }
    }

    // --- Signup Actions ---
    fun onSignupFullNameChange(value: String) {
        _uiState.update {
            it.copy(signup = it.signup.copy(fullName = value, fullNameError = null, errorMessage = null))
        }
    }

    fun onSignupSchoolCodeChange(value: String) {
        _uiState.update {
            it.copy(signup = it.signup.copy(schoolCode = value, schoolCodeError = null, errorMessage = null))
        }
    }

    fun onSignupMobileChange(value: String) {
        _uiState.update {
            it.copy(signup = it.signup.copy(mobileNumber = value, mobileError = null, errorMessage = null))
        }
    }

    fun onSignupPasswordChange(value: String) {
        _uiState.update {
            it.copy(signup = it.signup.copy(password = value, passwordError = null, errorMessage = null))
        }
    }

    fun onSignupConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                signup = it.signup.copy(
                    confirmPassword = value,
                    confirmPasswordError = null,
                    errorMessage = null
                )
            )
        }
    }

    fun toggleSignupPasswordVisibility() {
        _uiState.update {
            it.copy(signup = it.signup.copy(isPasswordVisible = !it.signup.isPasswordVisible))
        }
    }

    fun toggleSignupConfirmPasswordVisibility() {
        _uiState.update {
            it.copy(
                signup = it.signup.copy(
                    isConfirmPasswordVisible = !it.signup.isConfirmPasswordVisible
                )
            )
        }
    }

    fun onSignupRoleSelected(role: PublicAccountRole) {
        _uiState.update {
            it.copy(signup = it.signup.copy(selectedRole = role, errorMessage = null))
        }
    }

    fun submitSignup() {
        val current = _uiState.value.signup
        val fullName = current.fullName.trim()
        val schoolCode = current.schoolCode.trim()
        val mobile = current.mobileNumber.trim()
        val password = current.password
        val confirmPassword = current.confirmPassword
        val currentFirebaseUser = userRepository.currentFirebaseUser()
        val requiresServerPassword = serverEndpointConfigured && currentFirebaseUser == null

        val fullNameError = when {
            fullName.isEmpty() -> trStatic("পূর্ণ নাম লিখুন", "Enter your full name")
            fullName.length < 2 -> trStatic("নাম কমপক্ষে ২ অক্ষরের হতে হবে", "Name must be at least 2 characters")
            fullName.length > 100 -> trStatic("নাম ১০০ অক্ষরের বেশি হতে পারবে না", "Name cannot exceed 100 characters")
            else -> null
        }
        val schoolCodeError = when {
            schoolCode.isEmpty() -> trStatic("স্কুল আইডি বা রেজিস্ট্রেশন কোড লিখুন", "Enter school ID or registration code")
            schoolCode.length < 2 -> trStatic("সঠিক স্কুল কোড দিন", "Enter a valid school code")
            schoolCode.length > 40 -> trStatic("স্কুল কোড ৪০ অক্ষরের বেশি হতে পারবে না", "School code cannot exceed 40 characters")
            else -> null
        }
        val mobileDigits = mobile.filter { it.isDigit() }
        val mobileError = when {
            mobile.isEmpty() -> trStatic("মোবাইল নম্বর লিখুন", "Enter mobile number")
            mobileDigits.length < 10 || mobileDigits.length > 15 || mobile.length !in 6..20 ->
                trStatic("সঠিক মোবাইল নম্বর দিন (১০-১৫ সংখ্যা)", "Enter a valid mobile number (10–15 digits)")
            else -> null
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        val passwordError = if (!requiresServerPassword) null else when {
            password.isEmpty() -> trStatic("পাসওয়ার্ড লিখুন", "Enter a password")
            password.length < 8 -> trStatic("পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে", "Password must be at least 8 characters")
            !hasLetter || !hasDigit -> trStatic("পাসওয়ার্ডে অন্তত একটি অক্ষর এবং একটি সংখ্যা থাকতে হবে", "Password must include at least one letter and one digit")
            else -> null
        }
        val confirmPasswordError = if (!requiresServerPassword) null else when {
            confirmPassword.isEmpty() -> trStatic("পাসওয়ার্ড পুনরায় লিখুন", "Confirm your password")
            confirmPassword != password -> trStatic("পাসওয়ার্ড দুটি মেলেনি", "Passwords do not match")
            else -> null
        }

        if (fullNameError != null ||
            schoolCodeError != null ||
            mobileError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            _uiState.update {
                it.copy(
                    signup = it.signup.copy(
                        fullNameError = fullNameError,
                        schoolCodeError = schoolCodeError,
                        mobileError = mobileError,
                        passwordError = passwordError,
                        confirmPasswordError = confirmPasswordError
                    )
                )
            }
            return
        }

        // When no separate school auth server is configured and user is not yet signed in,
        // carry the validated signup form across Google Sign-In so registration submits automatically.
        if (!serverEndpointConfigured && currentFirebaseUser == null) {
            pendingDraftStore.setDraft(
                PendingRegistrationDraft(
                    fullName = fullName,
                    schoolCode = schoolCode,
                    mobileNumber = mobile,
                    role = current.selectedRole
                )
            )
            _uiState.update {
                it.copy(
                    signup = it.signup.copy(
                        isLoading = true,
                        errorMessage = null,
                        infoMessage = null,
                        successMessage = null
                    )
                )
            }
            _googleSignInRequests.tryEmit(Unit)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    signup = it.signup.copy(
                        isLoading = true,
                        errorMessage = null,
                        infoMessage = null,
                        successMessage = null
                    )
                )
            }

            // If user already has an authenticated Firebase session (e.g. via Google Sign-In),
            // submit directly to Firestore pending registration collection with duplicate check.
            if (currentFirebaseUser != null) {
                val firestoreResult = userRepository.submitPendingRegistration(
                    fullName = fullName,
                    schoolCode = schoolCode,
                    mobileNumber = mobile,
                    role = current.selectedRole
                )
                _uiState.update { state ->
                    firestoreResult.fold(
                        onSuccess = {
                            state.copy(
                                signup = state.signup.copy(
                                    isLoading = false,
                                    password = "",
                                    confirmPassword = "",
                                    successMessage = trStatic(
                                        "নিবন্ধন অনুরোধ সফলভাবে জমা হয়েছে! বিদ্যালয় প্রশাসনের অনুমোদনের পর আপনার অ্যাকাউন্ট সক্রিয় হবে।",
                                        "Registration request submitted! Your account will be activated after school admin approval."
                                    )
                                )
                            )
                        },
                        onFailure = { error ->
                            val msg = if (error is DuplicateRegistrationException) {
                                error.message ?: trStatic(
                                    "এই অ্যাকাউন্টের জন্য ইতিমধ্যে নিবন্ধন অনুরোধ জমা রয়েছে।",
                                    "A registration request already exists for this account."
                                )
                            } else {
                                trStatic(
                                    "নিবন্ধন অনুরোধ জমা দেওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                                    "Could not submit registration request. Please try again."
                                )
                            }
                            state.copy(
                                signup = state.signup.copy(
                                    isLoading = false,
                                    errorMessage = msg
                                )
                            )
                        }
                    )
                }
                return@launch
            }

            // Otherwise submit through the server-side authentication endpoint (never stores plain-text password on client)
            when (
                val outcome = serverAuthClient.submitRegistration(
                    fullName = fullName,
                    schoolCode = schoolCode,
                    mobileNumber = mobile,
                    password = password,
                    role = current.selectedRole
                )
            ) {
                is ServerRegistrationOutcome.SubmittedPending -> {
                    _uiState.update {
                        it.copy(
                            signup = it.signup.copy(
                                isLoading = false,
                                password = "",
                                confirmPassword = "",
                                successMessage = outcome.message
                            )
                        )
                    }
                }
                is ServerRegistrationOutcome.DuplicateAccount -> {
                    _uiState.update {
                        it.copy(
                            signup = it.signup.copy(
                                isLoading = false,
                                errorMessage = outcome.userMessage
                            )
                        )
                    }
                }
                is ServerRegistrationOutcome.EndpointNotConfigured -> {
                    pendingDraftStore.setDraft(
                        PendingRegistrationDraft(
                            fullName = fullName,
                            schoolCode = schoolCode,
                            mobileNumber = mobile,
                            role = current.selectedRole
                        )
                    )
                    _googleSignInRequests.tryEmit(Unit)
                }
                is ServerRegistrationOutcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            signup = it.signup.copy(
                                isLoading = false,
                                errorMessage = outcome.userMessage
                            )
                        )
                    }
                }
            }
        }
    }

    // --- Forgot Password Actions ---
    fun onForgotIdentifierChange(value: String) {
        _uiState.update {
            it.copy(
                forgotPassword = it.forgotPassword.copy(
                    identifier = value,
                    identifierError = null,
                    errorMessage = null
                )
            )
        }
    }

    fun onForgotSchoolCodeChange(value: String) {
        _uiState.update {
            it.copy(
                forgotPassword = it.forgotPassword.copy(
                    schoolCode = value,
                    schoolCodeError = null,
                    errorMessage = null
                )
            )
        }
    }

    fun onForgotMobileChange(value: String) {
        _uiState.update {
            it.copy(
                forgotPassword = it.forgotPassword.copy(
                    mobileNumber = value,
                    mobileError = null,
                    errorMessage = null
                )
            )
        }
    }

    fun submitForgotPassword() {
        val current = _uiState.value.forgotPassword
        val identifier = current.identifier.trim()
        val schoolCode = current.schoolCode.trim()
        val mobile = current.mobileNumber.trim()
        val mobileDigits = mobile.filter { it.isDigit() }

        val identifierError = if (identifier.length < 3) trStatic("সঠিক স্কুল বা শিক্ষার্থী আইডি দিন", "Enter a valid school or student ID") else null
        val schoolCodeError = if (schoolCode.length < 2) trStatic("সঠিক স্কুল কোড দিন", "Enter a valid school code") else null
        val mobileError =
            if (mobileDigits.length < 10 || mobileDigits.length > 15) trStatic("নিবন্ধিত মোবাইল নম্বর দিন", "Enter your registered mobile number") else null

        if (identifierError != null || schoolCodeError != null || mobileError != null) {
            _uiState.update {
                it.copy(
                    forgotPassword = it.forgotPassword.copy(
                        identifierError = identifierError,
                        schoolCodeError = schoolCodeError,
                        mobileError = mobileError
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    forgotPassword = it.forgotPassword.copy(
                        isLoading = true,
                        errorMessage = null,
                        successMessage = null
                    )
                )
            }

            when (val outcome = serverAuthClient.requestPasswordReset(identifier, schoolCode, mobile)) {
                is ServerPasswordResetOutcome.Submitted -> {
                    _uiState.update {
                        it.copy(
                            forgotPassword = it.forgotPassword.copy(
                                isLoading = false,
                                successMessage = outcome.message
                            )
                        )
                    }
                }
                is ServerPasswordResetOutcome.EndpointNotConfigured -> {
                    _uiState.update {
                        it.copy(
                            forgotPassword = it.forgotPassword.copy(
                                isLoading = false,
                                errorMessage = trStatic(
                                    "পাসওয়ার্ড রিসেট সার্ভার সংযুক্ত না থাকায় অনুগ্রহ করে বিদ্যালয় প্রশাসনের সাথে যোগাযোগ করুন অথবা গুগল অ্যাকাউন্ট দিয়ে প্রবেশ করুন।",
                                    "Password reset server is unavailable. Please contact school administration or sign in with Google."
                                )
                            )
                        )
                    }
                }
                is ServerPasswordResetOutcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            forgotPassword = it.forgotPassword.copy(
                                isLoading = false,
                                errorMessage = outcome.userMessage
                            )
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val userRepository: SchoolUserRepository,
        private val serverAuthClient: SchoolServerAuthClient,
        private val authPreferencesRepository: AuthPreferencesRepository,
        private val pendingDraftStore: PendingRegistrationDraftStore = SharedPendingRegistrationDraftStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(
                    userRepository = userRepository,
                    serverAuthClient = serverAuthClient,
                    authPreferencesRepository = authPreferencesRepository,
                    pendingDraftStore = pendingDraftStore
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
