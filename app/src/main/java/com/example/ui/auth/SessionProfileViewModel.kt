package com.example.ui.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DuplicateRegistrationException
import com.example.data.PendingRegistrationDraftStore
import com.example.data.SchoolUserRepository
import com.example.data.SharedPendingRegistrationDraftStore
import com.example.model.PublicAccountRole
import com.example.model.SchoolUserProfile
import com.example.ui.theme.trStatic
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionProfileUiState {
    data object Loading : SessionProfileUiState
    data object ProfileRequired : SessionProfileUiState
    data class Loaded(val profile: SchoolUserProfile) : SessionProfileUiState
    data class Error(val message: String) : SessionProfileUiState
}

data class CompleteProfileFormState(
    val fullName: String = "",
    val schoolCode: String = "",
    val mobileNumber: String = "",
    val selectedRole: PublicAccountRole = PublicAccountRole.STUDENT,
    val fullNameError: String? = null,
    val schoolCodeError: String? = null,
    val mobileError: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class SessionProfileViewModel(
    private val userRepository: SchoolUserRepository,
    private val currentUserId: String,
    initialDisplayName: String = "",
    private val pendingDraftStore: PendingRegistrationDraftStore = SharedPendingRegistrationDraftStore
) : ViewModel() {

    private var adminBootstrapAttempted = false
    private var draftSubmitAttempted = false
    private val retryTrigger = MutableStateFlow(0)

    private val _completeForm = MutableStateFlow(
        CompleteProfileFormState(fullName = initialDisplayName)
    )
    val completeForm: StateFlow<CompleteProfileFormState> = _completeForm.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val profileState: StateFlow<SessionProfileUiState> =
        retryTrigger.flatMapLatest {
            userRepository.observeUserProfile(currentUserId)
                .map { profile ->
                    if (profile == null) {
                        if (userRepository.isBootstrapAdminEligible()) {
                            pendingDraftStore.clear()
                            if (!adminBootstrapAttempted) {
                                adminBootstrapAttempted = true
                                val bootstrapped = userRepository.ensureAdminBootstrapIfEligible()
                                if (bootstrapped) {
                                    return@map SessionProfileUiState.Loading
                                }
                            }
                            return@map SessionProfileUiState.Error(
                                trStatic(
                                    "অ্যাডমিন প্রোফাইল তৈরি বা লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।",
                                    "Could not initialize admin profile. Please check your connection and try again."
                                )
                            )
                        }
                        if (!draftSubmitAttempted) {
                            val draft = pendingDraftStore.consumeDraft()
                            if (draft != null) {
                                draftSubmitAttempted = true
                                val result = userRepository.submitPendingRegistration(
                                    fullName = draft.fullName,
                                    schoolCode = draft.schoolCode,
                                    mobileNumber = draft.mobileNumber,
                                    role = draft.role
                                )
                                if (result.isSuccess) {
                                    return@map SessionProfileUiState.Loading
                                }
                                val failure = result.exceptionOrNull()
                                if (failure is DuplicateRegistrationException) {
                                    return@map SessionProfileUiState.Error(
                                        failure.message ?: trStatic(
                                            "এই অ্যাকাউন্টের জন্য ইতিমধ্যে নিবন্ধন অনুরোধ জমা রয়েছে।",
                                            "A registration request already exists for this account."
                                        )
                                    )
                                }
                                _completeForm.update {
                                    it.copy(
                                        fullName = draft.fullName,
                                        schoolCode = draft.schoolCode,
                                        mobileNumber = draft.mobileNumber,
                                        selectedRole = draft.role,
                                        errorMessage = trStatic(
                                            "নিবন্ধন অনুরোধ স্বয়ংক্রিয়ভাবে জমা দেওয়া যায়নি। তথ্য যাচাই করে আবার জমা দিন।",
                                            "Could not auto-submit registration request. Please verify details and submit again."
                                        )
                                    )
                                }
                            }
                        }
                        SessionProfileUiState.ProfileRequired
                    } else {
                        pendingDraftStore.clear()
                        SessionProfileUiState.Loaded(profile)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing profile", rootError)
                    emit(
                        SessionProfileUiState.Error(
                            trStatic(
                                "প্রোফাইল তথ্য লোড করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                                "Failed to load profile information. Please try again."
                            )
                        )
                    )
                }
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = SessionProfileUiState.Loading
            )

    fun retryLoadProfile() {
        adminBootstrapAttempted = false
        draftSubmitAttempted = false
        retryTrigger.value += 1
    }

    fun onFullNameChange(value: String) {
        _completeForm.update { it.copy(fullName = value, fullNameError = null, errorMessage = null) }
    }

    fun onSchoolCodeChange(value: String) {
        _completeForm.update { it.copy(schoolCode = value, schoolCodeError = null, errorMessage = null) }
    }

    fun onMobileChange(value: String) {
        _completeForm.update { it.copy(mobileNumber = value, mobileError = null, errorMessage = null) }
    }

    fun onRoleSelected(role: PublicAccountRole) {
        _completeForm.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun submitProfileCompletion() {
        val current = _completeForm.value
        val name = current.fullName.trim()
        val schoolCode = current.schoolCode.trim()
        val mobile = current.mobileNumber.trim()
        val mobileDigits = mobile.filter { it.isDigit() }

        val nameErr = when {
            name.length < 2 -> trStatic("কমপক্ষে ২ অক্ষরের পূর্ণ নাম লিখুন", "Enter your full name (min 2 characters)")
            name.length > 100 -> trStatic("নাম ১০০ অক্ষরের বেশি হতে পারবে না", "Name cannot exceed 100 characters")
            else -> null
        }
        val schoolErr = when {
            schoolCode.length < 2 -> trStatic("সঠিক স্কুল আইডি বা কোড লিখুন", "Enter a valid school ID or code")
            schoolCode.length > 40 -> trStatic("স্কুল কোড ৪০ অক্ষরের বেশি হতে পারবে না", "School code cannot exceed 40 characters")
            else -> null
        }
        val mobileErr = when {
            mobileDigits.length < 10 || mobileDigits.length > 15 || mobile.length !in 6..20 ->
                trStatic("সঠিক মোবাইল নম্বর লিখুন (১০-১৫ সংখ্যা)", "Enter a valid mobile number (10–15 digits)")
            else -> null
        }

        if (nameErr != null || schoolErr != null || mobileErr != null) {
            _completeForm.update {
                it.copy(
                    fullNameError = nameErr,
                    schoolCodeError = schoolErr,
                    mobileError = mobileErr
                )
            }
            return
        }

        viewModelScope.launch {
            _completeForm.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = userRepository.submitPendingRegistration(
                fullName = name,
                schoolCode = schoolCode,
                mobileNumber = mobile,
                role = current.selectedRole
            )
            _completeForm.update { state ->
                result.fold(
                    onSuccess = { state.copy(isSubmitting = false) },
                    onFailure = { error ->
                        val msg = when {
                            error is DuplicateRegistrationException -> error.message ?: trStatic(
                                "এই অ্যাকাউন্টের জন্য ইতিমধ্যে নিবন্ধন অনুরোধ জমা রয়েছে।",
                                "A registration request already exists for this account."
                            )
                            error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
                                trStatic(
                                    "ইন্টারনেট সংযোগ পাওয়া যাচ্ছে না। সংযোগ যাচাই করে আবার চেষ্টা করুন।",
                                    "Network unavailable. Please check your connection and try again."
                                )
                            else -> trStatic(
                                "নিবন্ধন অনুরোধ জমা দেওয়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
                                "Failed to submit registration request. Please try again."
                            )
                        }
                        state.copy(
                            isSubmitting = false,
                            errorMessage = msg
                        )
                    }
                )
            }
        }
    }

    class Factory(
        private val userRepository: SchoolUserRepository,
        private val currentUserId: String,
        private val initialDisplayName: String,
        private val pendingDraftStore: PendingRegistrationDraftStore = SharedPendingRegistrationDraftStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SessionProfileViewModel::class.java)) {
                return SessionProfileViewModel(
                    userRepository = userRepository,
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    pendingDraftStore = pendingDraftStore
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    private companion object {
        const val TAG = "SessionProfileVM"
    }
}
