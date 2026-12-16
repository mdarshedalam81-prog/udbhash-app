package com.example.ui.auth

import android.util.Log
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
import com.example.data.SharedPendingRegistrationDraftStore
import com.example.model.PublicAccountRole
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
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
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val showAddGoogleAccountAction: Boolean = false
)

data class SignupFormState(
    val fullName: String = "",
    val schoolCode: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val selectedRole: PublicAccountRole = PublicAccountRole.EDUCATION_ENTHUSIAST,
    val fullNameError: String? = null,
    val schoolCodeError: String? = null,
    val mobileError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val successMessage: String? = null,
    val showAddGoogleAccountAction: Boolean = false
)

data class ForgotPasswordFormState(
    val email: String = "",
    val emailError: String? = null,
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
    private val serverAuthClient: SchoolServerAuthClient? = null,
    private val authPreferencesRepository: AuthPreferencesRepository,
    private val pendingDraftStore: PendingRegistrationDraftStore = SharedPendingRegistrationDraftStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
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
                login = state.login.copy(
                    errorMessage = null,
                    infoMessage = null,
                    showAddGoogleAccountAction = false
                ),
                signup = state.signup.copy(
                    errorMessage = null,
                    infoMessage = null,
                    successMessage = null,
                    showAddGoogleAccountAction = false
                ),
                forgotPassword = state.forgotPassword.copy(
                    email = if (route == AuthRoute.FORGOT_PASSWORD && state.forgotPassword.email.isBlank()) {
                        state.login.identifier.trim().takeIf { EMAIL_REGEX.matches(it) }.orEmpty()
                    } else {
                        state.forgotPassword.email
                    },
                    emailError = null,
                    errorMessage = null,
                    successMessage = null
                )
            )
        }
    }

    // --- Login Actions ---
    fun onLoginIdentifierChange(value: String) {
        _uiState.update {
            it.copy(
                login = it.login.copy(
                    identifier = value,
                    identifierError = null,
                    errorMessage = null,
                    infoMessage = null
                )
            )
        }
    }

    fun onLoginPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                login = it.login.copy(
                    password = value,
                    passwordError = null,
                    errorMessage = null,
                    infoMessage = null
                )
            )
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
        if (current.isLoading || current.isGoogleLoading) return

        val identifier = current.identifier.trim()
        val password = current.password
        val isEmail = EMAIL_REGEX.matches(identifier)
        val canUseServerAuth = serverAuthClient?.isServerEndpointConfigured() == true

        val identifierError = when {
            identifier.isEmpty() -> if (canUseServerAuth) {
                trStatic(
                    "আপনার ইমেইল, স্কুল/শিক্ষার্থী আইডি বা মোবাইল নম্বর লিখুন",
                    "Enter your email, School/Student ID, or mobile number"
                )
            } else {
                trStatic(
                    "আপনার ইমেইল ঠিকানা লিখুন",
                    "Enter your email address"
                )
            }
            isEmail -> null
            !canUseServerAuth -> trStatic(
                "সঠিক ইমেইল ঠিকানা লিখুন (যেমন: name@example.com)",
                "Enter a valid email address (e.g. name@example.com)"
            )
            identifier.length < 3 || identifier.any { it.isWhitespace() } -> trStatic(
                "সঠিক ইমেইল, স্কুল/শিক্ষার্থী আইডি বা মোবাইল নম্বর লিখুন",
                "Enter a valid email, School/Student ID, or mobile number"
            )
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> trStatic("পাসওয়ার্ড লিখুন", "Enter your password")
            password.length < 6 -> trStatic(
                "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে",
                "Password must be at least 6 characters"
            )
            else -> null
        }

        if (identifierError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    login = it.login.copy(
                        identifierError = identifierError,
                        passwordError = passwordError,
                        errorMessage = null,
                        infoMessage = null
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    login = it.login.copy(
                        isLoading = true,
                        errorMessage = null,
                        infoMessage = null
                    )
                )
            }
            authPreferencesRepository.saveRememberedIdentifier(current.rememberMe, identifier)

            if (isEmail) {
                val result = userRepository.signInWithEmailAndPassword(identifier, password)
                _uiState.update { state ->
                    result.fold(
                        onSuccess = {
                            state.copy(
                                login = state.login.copy(
                                    isLoading = false,
                                    password = "",
                                    errorMessage = null,
                                    infoMessage = null
                                )
                            )
                        },
                        onFailure = { error ->
                            Log.w(TAG, "Email login error: ${safeErrorTag(error)}")
                            state.copy(
                                login = state.login.copy(
                                    isLoading = false,
                                    errorMessage = mapFirebaseAuthError(
                                        error = error,
                                        fallbackBn = "লগইন সম্পন্ন করা যায়নি। ইমেইল, পাসওয়ার্ড ও ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।",
                                        fallbackEn = "Could not complete sign in. Check your email, password, and connection, then try again."
                                    )
                                )
                            )
                        }
                    )
                }
            } else {
                val client = serverAuthClient
                if (client == null || !client.isServerEndpointConfigured()) {
                    _uiState.update { state ->
                        state.copy(
                            login = state.login.copy(
                                isLoading = false,
                                errorMessage = trStatic(
                                    "স্কুল আইডি লগইন সার্ভার কনফিগার করা নেই। ইমেইল বা গুগল দিয়ে প্রবেশ করুন।",
                                    "School ID login server is not configured. Please sign in with Email or Google."
                                )
                            )
                        )
                    }
                    return@launch
                }

                when (val outcome = client.loginWithCredentials(identifier, password)) {
                    is ServerAuthOutcome.AuthenticatedWithCustomToken -> {
                        val tokenResult = userRepository.signInWithCustomToken(outcome.customToken)
                        _uiState.update { state ->
                            tokenResult.fold(
                                onSuccess = {
                                    state.copy(
                                        login = state.login.copy(
                                            isLoading = false,
                                            password = "",
                                            errorMessage = null,
                                            infoMessage = null
                                        )
                                    )
                                },
                                onFailure = { error ->
                                    Log.w(TAG, "Custom token sign-in error: ${safeErrorTag(error)}")
                                    state.copy(
                                        login = state.login.copy(
                                            isLoading = false,
                                            errorMessage = mapFirebaseAuthError(
                                                error = error,
                                                fallbackBn = "সার্ভার টোকেন যাচাই করা যায়নি। আবার চেষ্টা করুন।",
                                                fallbackEn = "Could not verify server authentication token. Please try again."
                                            )
                                        )
                                    )
                                }
                            )
                        }
                    }

                    is ServerAuthOutcome.PendingApproval -> {
                        _uiState.update { state ->
                            state.copy(
                                login = state.login.copy(
                                    isLoading = false,
                                    errorMessage = null,
                                    infoMessage = outcome.message
                                )
                            )
                        }
                    }

                    is ServerAuthOutcome.EndpointNotConfigured -> {
                        _uiState.update { state ->
                            state.copy(
                                login = state.login.copy(
                                    isLoading = false,
                                    errorMessage = trStatic(
                                        "স্কুল আইডি লগইন সার্ভার কনফিগার করা নেই। ইমেইল বা গুগল দিয়ে প্রবেশ করুন।",
                                        "School ID login server is not configured. Please sign in with Email or Google."
                                    )
                                )
                            )
                        }
                    }

                    is ServerAuthOutcome.Failure -> {
                        _uiState.update { state ->
                            state.copy(
                                login = state.login.copy(
                                    isLoading = false,
                                    errorMessage = outcome.userMessage
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun requestGoogleSignIn() {
        val state = _uiState.value
        val busy = when (state.currentRoute) {
            AuthRoute.SIGNUP -> state.signup.isLoading
            else -> state.login.isLoading || state.login.isGoogleLoading
        }
        if (busy) return
        onGoogleSignInStarted()
        _googleSignInRequests.tryEmit(Unit)
    }

    fun onGoogleSignInStarted() {
        _uiState.update { state ->
            val onSignup = state.currentRoute == AuthRoute.SIGNUP
            state.copy(
                login = state.login.copy(
                    isGoogleLoading = if (!onSignup) true else state.login.isGoogleLoading,
                    errorMessage = null,
                    infoMessage = null,
                    showAddGoogleAccountAction = false
                ),
                signup = state.signup.copy(
                    isLoading = if (onSignup) true else state.signup.isLoading,
                    errorMessage = null,
                    infoMessage = null,
                    successMessage = null,
                    showAddGoogleAccountAction = false
                )
            )
        }
    }

    fun onGoogleSignInCancelled() {
        val cancelMsg = trStatic(
            "গুগল সাইন-ইন বাতিল হয়েছে বা সম্পন্ন হয়নি। আবার 'গুগল দিয়ে প্রবেশ করুন' বাটনে চাপ দিয়ে একটি Gmail অ্যাকাউন্ট নির্বাচন করুন।",
            "Google Sign-In was cancelled or did not complete. Tap 'Continue with Google' again and select a Gmail account."
        )
        _uiState.update { state ->
            val onSignup = state.currentRoute == AuthRoute.SIGNUP
            state.copy(
                login = state.login.copy(
                    isGoogleLoading = false,
                    infoMessage = if (!onSignup) cancelMsg else state.login.infoMessage,
                    showAddGoogleAccountAction = false
                ),
                signup = state.signup.copy(
                    isLoading = false,
                    infoMessage = if (onSignup) cancelMsg else state.signup.infoMessage,
                    showAddGoogleAccountAction = false
                )
            )
        }
    }

    fun onGoogleSignInError(userMessage: String, suggestAddGoogleAccount: Boolean = false) {
        _uiState.update { state ->
            val onSignup = state.currentRoute == AuthRoute.SIGNUP
            state.copy(
                login = state.login.copy(
                    isGoogleLoading = false,
                    errorMessage = if (!onSignup) userMessage else state.login.errorMessage,
                    showAddGoogleAccountAction = if (!onSignup) suggestAddGoogleAccount else state.login.showAddGoogleAccountAction
                ),
                signup = state.signup.copy(
                    isLoading = false,
                    errorMessage = if (onSignup) userMessage else state.signup.errorMessage,
                    showAddGoogleAccountAction = if (onSignup) suggestAddGoogleAccount else state.signup.showAddGoogleAccountAction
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
                            infoMessage = null,
                            showAddGoogleAccountAction = false
                        ),
                        signup = state.signup.copy(
                            isLoading = false,
                            errorMessage = null,
                            infoMessage = null,
                            showAddGoogleAccountAction = false
                        )
                    )
                } else {
                    val failure = result.exceptionOrNull()
                    Log.e(TAG, "Firebase Google credential error: ${safeErrorTag(failure)}")
                    val msg = mapFirebaseAuthError(
                        error = failure,
                        fallbackBn = "গুগল সাইন-ইন সম্পন্ন করা যায়নি। ইন্টারনেট সংযোগ ও Google Play Services যাচাই করে আবার চেষ্টা করুন।",
                        fallbackEn = "Could not complete Google Sign-In. Please check your connection and Google Play Services, then try again."
                    )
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

    fun onSignupEmailChange(value: String) {
        _uiState.update {
            it.copy(signup = it.signup.copy(email = value, emailError = null, errorMessage = null))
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
        if (current.isLoading) return

        val fullName = current.fullName.trim()
        val schoolCode = current.schoolCode.trim()
        val mobile = current.mobileNumber.trim()
        val email = current.email.trim()
        val password = current.password
        val confirmPassword = current.confirmPassword
        val currentFirebaseUser = userRepository.currentFirebaseUser()
        val requiresEmailAndPassword = currentFirebaseUser == null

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
        val emailError = if (!requiresEmailAndPassword) null else when {
            email.isEmpty() -> trStatic("ইমেইল ঠিকানা লিখুন", "Enter your email address")
            !EMAIL_REGEX.matches(email) -> trStatic(
                "সঠিক ইমেইল ঠিকানা লিখুন (যেমন: name@example.com)",
                "Enter a valid email address (e.g. name@example.com)"
            )
            else -> null
        }
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        val passwordError = if (!requiresEmailAndPassword) null else when {
            password.isEmpty() -> trStatic("পাসওয়ার্ড লিখুন", "Enter a password")
            password.length < 8 -> trStatic("পাসওয়ার্ড কমপক্ষে ৮ অক্ষরের হতে হবে", "Password must be at least 8 characters")
            !hasLetter || !hasDigit -> trStatic(
                "পাসওয়ার্ডে অন্তত একটি অক্ষর এবং একটি সংখ্যা থাকতে হবে",
                "Password must include at least one letter and one digit"
            )
            else -> null
        }
        val confirmPasswordError = if (!requiresEmailAndPassword) null else when {
            confirmPassword.isEmpty() -> trStatic("পাসওয়ার্ড পুনরায় লিখুন", "Confirm your password")
            confirmPassword != password -> trStatic("পাসওয়ার্ড দুটি মেলেনি", "Passwords do not match")
            else -> null
        }

        if (fullNameError != null ||
            schoolCodeError != null ||
            mobileError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            _uiState.update {
                it.copy(
                    signup = it.signup.copy(
                        fullNameError = fullNameError,
                        schoolCodeError = schoolCodeError,
                        mobileError = mobileError,
                        emailError = emailError,
                        passwordError = passwordError,
                        confirmPasswordError = confirmPasswordError,
                        errorMessage = null
                    )
                )
            }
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

            val draft = PendingRegistrationDraft(
                fullName = fullName,
                schoolCode = schoolCode,
                mobileNumber = mobile,
                role = current.selectedRole
            )
            val result = userRepository.registerWithEmailAndPassword(
                email = email,
                password = password,
                fullName = fullName,
                schoolCode = schoolCode,
                mobileNumber = mobile,
                role = current.selectedRole
            )

            _uiState.update { state ->
                result.fold(
                    onSuccess = { outcome ->
                        if (!outcome.profilePersisted) {
                            pendingDraftStore.setDraft(draft)
                        } else {
                            pendingDraftStore.clear()
                        }
                        val successMsg = when {
                            !outcome.profilePersisted -> null
                            outcome.verificationEmailSent -> trStatic(
                                "অ্যাকাউন্ট তৈরি হয়েছে এবং আপনার ইমেইলে ভেরিফিকেশন লিংক পাঠানো হয়েছে। বিদ্যালয় প্রশাসনের অনুমোদনের পর ড্যাশবোর্ড চালু হবে।",
                                "Account created and verification email sent! Your dashboard will unlock after school admin approval."
                            )
                            else -> trStatic(
                                "অ্যাকাউন্ট তৈরি ও নিবন্ধন অনুরোধ জমা হয়েছে। বিদ্যালয় প্রশাসনের অনুমোদনের পর ড্যাশবোর্ড চালু হবে।",
                                "Account created and registration request submitted! Your dashboard will unlock after school admin approval."
                            )
                        }
                        val profileErrorMsg = if (!outcome.profilePersisted) {
                            trStatic(
                                "অ্যাকাউন্ট তৈরি হয়েছে, কিন্তু প্রোফাইল সংরক্ষণ সম্পন্ন হয়নি। অনুগ্রহ করে আবার জমা দিন।",
                                "Account created, but profile saving failed. Please submit your profile details again."
                            )
                        } else {
                            null
                        }
                        state.copy(
                            signup = state.signup.copy(
                                isLoading = false,
                                password = "",
                                confirmPassword = "",
                                successMessage = successMsg,
                                errorMessage = profileErrorMsg
                            )
                        )
                    },
                    onFailure = { error ->
                        Log.w(TAG, "Email signup error: ${safeErrorTag(error)}")
                        state.copy(
                            signup = state.signup.copy(
                                isLoading = false,
                                errorMessage = mapFirebaseAuthError(
                                    error = error,
                                    fallbackBn = "নিবন্ধন সম্পন্ন করা যায়নি। তথ্য ও ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।",
                                    fallbackEn = "Could not complete registration. Check your details and internet connection, then try again."
                                )
                            )
                        )
                    }
                )
            }
        }
    }

    // --- Forgot Password Actions ---
    fun onForgotEmailChange(value: String) {
        _uiState.update {
            it.copy(
                forgotPassword = it.forgotPassword.copy(
                    email = value,
                    emailError = null,
                    errorMessage = null,
                    successMessage = null
                )
            )
        }
    }

    fun submitForgotPassword() {
        val current = _uiState.value.forgotPassword
        if (current.isLoading) return

        val email = current.email.trim()
        val canUseServerAuth = serverAuthClient?.isServerEndpointConfigured() == true
        if (canUseServerAuth && email.isNotEmpty() && !EMAIL_REGEX.matches(email) &&
            email.length >= 3 && email.none { it.isWhitespace() }
        ) {
            _uiState.update {
                it.copy(
                    forgotPassword = it.forgotPassword.copy(
                        emailError = null,
                        errorMessage = trStatic(
                            "স্কুল/শিক্ষার্থী আইডি বা মোবাইল নম্বর ব্যবহারকারীদের পাসওয়ার্ড রিসেট করতে নিবন্ধিত ইমেইল দিন অথবা বিদ্যালয় প্রশাসনের সাথে যোগাযোগ করুন।",
                            "To reset a School/Student ID or mobile password, enter your registered email or contact your school administrator."
                        ),
                        successMessage = null
                    )
                )
            }
            return
        }

        val emailError = when {
            email.isEmpty() -> trStatic("নিবন্ধিত ইমেইল ঠিকানা লিখুন", "Enter your registered email address")
            !EMAIL_REGEX.matches(email) -> trStatic(
                "সঠিক ইমেইল ঠিকানা লিখুন (যেমন: name@example.com)",
                "Enter a valid email address (e.g. name@example.com)"
            )
            else -> null
        }

        if (emailError != null) {
            _uiState.update {
                it.copy(
                    forgotPassword = it.forgotPassword.copy(
                        emailError = emailError,
                        errorMessage = null,
                        successMessage = null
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

            val result = userRepository.sendPasswordResetEmail(email)
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            forgotPassword = state.forgotPassword.copy(
                                isLoading = false,
                                successMessage = trStatic(
                                    "পাসওয়ার্ড রিসেট ইমেইল পাঠানো হয়েছে। আপনার ইমেইলের ইনবক্স ও স্প্যাম ফোল্ডার পরীক্ষা করুন।",
                                    "Password reset email sent. Please check your inbox and spam folder."
                                )
                            )
                        )
                    },
                    onFailure = { error ->
                        Log.w(TAG, "Password reset error: ${safeErrorTag(error)}")
                        state.copy(
                            forgotPassword = state.forgotPassword.copy(
                                isLoading = false,
                                errorMessage = mapFirebaseAuthError(
                                    error = error,
                                    fallbackBn = "পাসওয়ার্ড রিসেট ইমেইল পাঠানো যায়নি। সঠিক ইমেইল ও ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করুন।",
                                    fallbackEn = "Could not send password reset email. Verify the email and your connection, then try again."
                                )
                            )
                        )
                    }
                )
            }
        }
    }

    private fun safeErrorTag(error: Throwable?): String {
        if (error == null) return "unknown"
        val authCode = (error as? FirebaseAuthException)?.errorCode
        return if (authCode != null) "${error::class.java.simpleName}($authCode)" else error::class.java.simpleName
    }

    private fun mapFirebaseAuthError(
        error: Throwable?,
        fallbackBn: String,
        fallbackEn: String
    ): String {
        val authCode = (error as? FirebaseAuthException)?.errorCode
        return when {
            error is FirebaseNetworkException -> trStatic(
                "ইন্টারনেট সংযোগ পাওয়া যাচ্ছে না। Wi-Fi বা মোবাইল ডেটা চালু করে আবার চেষ্টা করুন।",
                "Network unavailable. Please turn on Wi-Fi or mobile data and try again."
            )
            error is FirebaseTooManyRequestsException || authCode == "ERROR_TOO_MANY_REQUESTS" -> trStatic(
                "অনেকবার ভুল চেষ্টার কারণে সাময়িকভাবে ব্লক করা হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করুন।",
                "Too many attempts. Please wait a while and try again."
            )
            error is FirebaseAuthUserCollisionException || authCode == "ERROR_EMAIL_ALREADY_IN_USE" -> trStatic(
                "এই ইমেইল দিয়ে ইতিমধ্যে একটি অ্যাকাউন্ট রয়েছে। অনুগ্রহ করে লগইন করুন অথবা পাসওয়ার্ড পুনরুদ্ধার ব্যবহার করুন।",
                "An account already exists with this email. Please sign in or reset your password."
            )
            error is FirebaseAuthWeakPasswordException || authCode == "ERROR_WEAK_PASSWORD" -> trStatic(
                "পাসওয়ার্ডটি যথেষ্ট শক্তিশালী নয়। কমপক্ষে ৮ অক্ষরের (অক্ষর ও সংখ্যা সহ) পাসওয়ার্ড ব্যবহার করুন।",
                "Password is too weak. Use at least 8 characters with letters and numbers."
            )
            error is FirebaseAuthInvalidUserException -> when (authCode) {
                "ERROR_USER_DISABLED" -> trStatic(
                    "এই অ্যাকাউন্টটি নিষ্ক্রিয় করা হয়েছে। বিদ্যালয় প্রশাসনের সাথে যোগাযোগ করুন।",
                    "This account has been disabled. Please contact school administration."
                )
                "ERROR_USER_NOT_FOUND" -> trStatic(
                    "এই ইমেইল ঠিকানায় কোনো অ্যাকাউন্ট খুঁজে পাওয়া যায়নি। নতুন অ্যাকাউন্ট তৈরি করুন অথবা সঠিক ইমেইল দিন।",
                    "No account found for this email address. Create a new account or check the email."
                )
                else -> trStatic(fallbackBn, fallbackEn)
            }
            error is FirebaseAuthInvalidCredentialsException -> when (authCode) {
                "ERROR_INVALID_EMAIL" -> trStatic(
                    "সঠিক ইমেইল ঠিকানা লিখুন।",
                    "Please enter a valid email address."
                )
                else -> trStatic(
                    "ইমেইল অথবা পাসওয়ার্ড সঠিক নয়। অনুগ্রহ করে যাচাই করে আবার চেষ্টা করুন।",
                    "Incorrect email or password. Please verify and try again."
                )
            }
            authCode == "ERROR_USER_DISABLED" -> trStatic(
                "এই অ্যাকাউন্টটি নিষ্ক্রিয় করা হয়েছে। বিদ্যালয় প্রশাসনের সাথে যোগাযোগ করুন।",
                "This account has been disabled. Please contact school administration."
            )
            authCode == "ERROR_USER_NOT_FOUND" -> trStatic(
                "এই ইমেইল ঠিকানায় কোনো অ্যাকাউন্ট খুঁজে পাওয়া যায়নি।",
                "No account found for this email address."
            )
            authCode == "ERROR_WRONG_PASSWORD" || authCode == "ERROR_INVALID_CREDENTIAL" -> trStatic(
                "ইমেইল অথবা পাসওয়ার্ড সঠিক নয়। অনুগ্রহ করে আবার চেষ্টা করুন।",
                "Incorrect email or password. Please try again."
            )
            authCode == "ERROR_INVALID_EMAIL" -> trStatic(
                "সঠিক ইমেইল ঠিকানা লিখুন।",
                "Please enter a valid email address."
            )
            authCode == "ERROR_OPERATION_NOT_ALLOWED" -> trStatic(
                "Firebase Authentication-এ এই লগইন পদ্ধতি সক্রিয় করা নেই। Firebase Console থেকে সক্রিয় করুন।",
                "This sign-in method is not enabled in Firebase Authentication yet."
            )
            authCode == "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> trStatic(
                "এই ইমেইলের সাথে ভিন্ন লগইন পদ্ধতি যুক্ত আছে। Email/Password অথবা Google ব্যবহার করে দেখুন।",
                "An account already exists with this email using a different sign-in method."
            )
            else -> trStatic(fallbackBn, fallbackEn)
        }
    }

    class Factory(
        private val userRepository: SchoolUserRepository,
        private val serverAuthClient: SchoolServerAuthClient? = null,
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

    companion object {
        private const val TAG = "AuthViewModel"
        internal val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
