package com.example.ui.smc

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseSmcMemberRepository
import com.example.data.InMemorySmcMemberRepository
import com.example.data.ProfilePhotoStorageHelper
import com.example.data.SmcMemberRepository
import com.example.model.SmcMemberRecord
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SmcMemberViewModel(
    private val repository: SmcMemberRepository = InMemorySmcMemberRepository()
) : ViewModel() {

    private val _members = MutableStateFlow<List<SmcMemberRecord>>(emptyList())
    val members: StateFlow<List<SmcMemberRecord>> = _members

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    init {
        loadMembers()
    }

    private fun loadMembers() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getSmcMembersFlow()
                .catch { error ->
                    _isLoading.value = false
                    _feedbackMessage.value = trStatic(
                        "এসএমসি সদস্য তালিকা লোড করতে সমস্যা: ${error.message}",
                        "Failed to load SMC members: ${error.message}"
                    )
                }
                .collect { list ->
                    _members.value = list
                    _isLoading.value = false
                }
        }
    }

    val filteredMembers: StateFlow<List<SmcMemberRecord>> = combine(
        _members,
        _searchQuery
    ) { list, query ->
        list.filter { member ->
            query.isBlank() ||
                member.fullName.contains(query, ignoreCase = true) ||
                member.memberCode.contains(query, ignoreCase = true) ||
                member.designation.contains(query, ignoreCase = true) ||
                member.occupationOrDetails.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun addSmcMember(
        fullName: String,
        designation: String,
        committeeCategory: String,
        mobileNumber: String,
        termPeriod: String,
        occupationOrDetails: String,
        photoUrl: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val code = "SMC-2026-${(100..999).random()}"
            val member = SmcMemberRecord(
                memberCode = code,
                fullName = fullName.trim(),
                photoUrl = photoUrl?.trim()?.takeIf { it.isNotEmpty() },
                designation = designation.trim(),
                committeeCategory = committeeCategory.trim().uppercase(),
                mobileNumber = mobileNumber.trim(),
                termPeriod = termPeriod.trim(),
                occupationOrDetails = occupationOrDetails.trim(),
                memberStatus = "ACTIVE"
            )
            val result = repository.addSmcMember(member)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "নতুন এসএমসি সদস্য সফলভাবে যুক্ত হয়েছেন।",
                    "New SMC member added successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "এসএমসি সদস্য যুক্ত করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to add SMC member: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun updateSmcMember(
        existing: SmcMemberRecord,
        fullName: String,
        designation: String,
        committeeCategory: String,
        mobileNumber: String,
        termPeriod: String,
        occupationOrDetails: String,
        photoUrl: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val updated = existing.copy(
                fullName = fullName.trim(),
                designation = designation.trim(),
                committeeCategory = committeeCategory.trim().uppercase(),
                mobileNumber = mobileNumber.trim(),
                termPeriod = termPeriod.trim(),
                occupationOrDetails = occupationOrDetails.trim(),
                photoUrl = photoUrl?.trim()?.takeIf { it.isNotEmpty() }
            )
            val result = repository.updateSmcMember(updated)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "এসএমসি সদস্যের তথ্য ও ছবি আপডেট হয়েছে।",
                    "SMC member details & photo updated."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "তথ্য আপডেট করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to update SMC member: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun deleteSmcMember(memberId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteSmcMember(memberId)
            _isLoading.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                trStatic("এসএমসি সদস্য তালিকা থেকে মুছে ফেলা হয়েছে।", "SMC member removed.")
            } else {
                trStatic(
                    "সদস্য মুছতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to remove SMC member: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun uploadSmcPhoto(context: Context, memberId: String, uri: Uri, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            val helper = ProfilePhotoStorageHelper(context)
            val compressedResult = helper.uploadSmcMemberPhoto(memberId, uri)
            if (compressedResult.isSuccess) {
                val dataUrl = compressedResult.getOrNull()
                val updateResult = repository.updateSmcMemberPhoto(memberId, dataUrl)
                _isLoading.value = false
                if (updateResult.isSuccess) {
                    _feedbackMessage.value = trStatic(
                        "এসএমসি সদস্যের ছবি সফলভাবে সেভ হয়েছে।",
                        "SMC member photo updated successfully."
                    )
                    onSuccess()
                } else {
                    _feedbackMessage.value = trStatic(
                        "ছবি সংরক্ষণ করতে ব্যর্থ: ${updateResult.exceptionOrNull()?.message}",
                        "Failed to save photo: ${updateResult.exceptionOrNull()?.message}"
                    )
                }
            } else {
                _isLoading.value = false
                _feedbackMessage.value = trStatic(
                    "ছবি প্রসেস করতে ব্যর্থ: ${compressedResult.exceptionOrNull()?.message}",
                    "Photo compression failed: ${compressedResult.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun removeSmcPhoto(memberId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.updateSmcMemberPhoto(memberId, null)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "এসএমসি সদস্যের ছবি মুছে ফেলা হয়েছে।",
                    "SMC member photo deleted."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "ছবি মুছতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to delete photo: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    class Factory(
        private val repository: SmcMemberRepository = InMemorySmcMemberRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SmcMemberViewModel(repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo: SmcMemberRepository = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseSmcMemberRepository(appContext)
                } else {
                    InMemorySmcMemberRepository()
                }
                return Factory(repo)
            }
        }
    }
}
