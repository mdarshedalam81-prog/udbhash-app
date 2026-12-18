package com.example.ui.staff

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseStaffManagementRepository
import com.example.data.StaffManagementRepository
import com.example.data.UnconfiguredStaffManagementRepository
import com.example.model.StaffRecord
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StaffManagementViewModel(
    private val repository: StaffManagementRepository = UnconfiguredStaffManagementRepository()
) : ViewModel() {

    private val _staffList = MutableStateFlow<List<StaffRecord>>(emptyList())
    val staffList: StateFlow<List<StaffRecord>> = _staffList

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategoryFilter = MutableStateFlow("সব বিভাগ")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter

    private val _selectedStaff = MutableStateFlow<StaffRecord?>(null)
    val selectedStaff: StateFlow<StaffRecord?> = _selectedStaff

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    init {
        loadStaff()
    }

    private fun loadStaff() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getStaffFlow()
                .catch { error ->
                    _isLoading.value = false
                    _feedbackMessage.value = trStatic(
                        "স্টাফ তালিকা লোড করতে সমস্যা: ${error.message}",
                        "Failed to load staff: ${error.message}"
                    )
                }
                .collect { list ->
                    _staffList.value = list
                    _isLoading.value = false
                }
        }
    }

    val filteredStaff: StateFlow<List<StaffRecord>> = combine(
        _staffList,
        _searchQuery,
        _selectedCategoryFilter
    ) { list, query, category ->
        list.filter { staff ->
            val matchesQuery = query.isBlank() ||
                staff.fullName.contains(query, ignoreCase = true) ||
                staff.staffId.contains(query, ignoreCase = true) ||
                staff.designation.contains(query, ignoreCase = true) ||
                staff.department.contains(query, ignoreCase = true)

            val matchesCategory = category == "সব বিভাগ" || staff.department == category

            matchesQuery && matchesCategory && staff.employmentStatus != "DEACTIVATED"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun selectStaff(staff: StaffRecord?) {
        _selectedStaff.value = staff
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun addStaff(
        fullName: String,
        staffCategory: String,
        designation: String,
        department: String,
        mobileNumber: String,
        joiningDate: String,
        assignedDuty: String,
        salaryAmount: Double,
        photoUrl: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val staffId = "STF-2026-${(100..999).random()}"
            val newStaff = StaffRecord(
                staffId = staffId,
                fullName = fullName,
                photoUrl = photoUrl?.trim()?.takeIf { it.isNotEmpty() },
                staffCategory = staffCategory,
                designation = designation,
                department = department,
                mobileNumber = mobileNumber,
                joiningDate = joiningDate,
                assignedDuty = assignedDuty,
                salaryAmount = salaryAmount,
                employmentStatus = "ACTIVE"
            )

            val result = repository.addStaff(newStaff)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে নতুন স্টাফ সদস্য যুক্ত করা হয়েছে।",
                    "New staff member added successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "স্টাফ যুক্ত করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to add staff member: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun deactivateStaff(staffId: String) {
        viewModelScope.launch {
            val result = repository.deactivateStaff(staffId)
            _feedbackMessage.value = if (result.isSuccess) {
                trStatic(
                    "স্টাফ সদস্যের অ্যাকাউন্ট ডিঅ্যাক্টিভেট করা হয়েছে।",
                    "Staff member account has been deactivated."
                )
            } else {
                trStatic(
                    "ডিঅ্যাক্টিভেট করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to deactivate staff member: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun uploadStaffPhoto(context: Context, staffId: String, uri: android.net.Uri, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            val helper = com.example.data.ProfilePhotoStorageHelper(context)
            val uploadResult = helper.uploadStaffPhoto(staffId, uri)
            if (uploadResult.isSuccess) {
                val url = uploadResult.getOrNull()
                val updateResult = repository.updateStaffPhoto(staffId, url)
                _isLoading.value = false
                if (updateResult.isSuccess) {
                    _feedbackMessage.value = trStatic("প্রোফাইল ছবি সফলভাবে আপডেট করা হয়েছে।", "Profile photo updated successfully.")
                    onSuccess()
                } else {
                    _feedbackMessage.value = trStatic("ছবির লিংক সংরক্ষণ করতে ব্যর্থ: ${updateResult.exceptionOrNull()?.message}", "Failed to save photo URL: ${updateResult.exceptionOrNull()?.message}")
                }
            } else {
                _isLoading.value = false
                _feedbackMessage.value = trStatic("ছবি আপলোড ব্যর্থ: ${uploadResult.exceptionOrNull()?.message}", "Photo upload failed: ${uploadResult.exceptionOrNull()?.message}")
            }
        }
    }

    fun removeStaffPhoto(staffId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            val updateResult = repository.updateStaffPhoto(staffId, null)
            _isLoading.value = false
            if (updateResult.isSuccess) {
                _feedbackMessage.value = trStatic("প্রোফাইল ছবি মুছে ফেলা হয়েছে।", "Profile photo removed.")
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic("ছবি মুছতে ব্যর্থ: ${updateResult.exceptionOrNull()?.message}", "Failed to remove photo: ${updateResult.exceptionOrNull()?.message}")
            }
        }
    }

    class Factory(
        private val repository: StaffManagementRepository = UnconfiguredStaffManagementRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StaffManagementViewModel(repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseStaffManagementRepository(appContext)
                } else {
                    UnconfiguredStaffManagementRepository()
                }
                return Factory(repo)
            }
        }
    }
}
