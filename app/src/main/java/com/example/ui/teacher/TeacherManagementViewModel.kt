package com.example.ui.teacher

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseTeacherRepository
import com.example.data.TeacherRepository
import com.example.data.UnconfiguredTeacherRepository
import com.example.model.TeacherRecord
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TeacherManagementViewModel(
    private val repository: TeacherRepository = UnconfiguredTeacherRepository()
) : ViewModel() {

    private val _teachers = MutableStateFlow<List<TeacherRecord>>(emptyList())
    val teachers: StateFlow<List<TeacherRecord>> = _teachers

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedTeacher = MutableStateFlow<TeacherRecord?>(null)
    val selectedTeacher: StateFlow<TeacherRecord?> = _selectedTeacher

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    init {
        loadTeachers()
    }

    private fun loadTeachers() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getTeachersFlow()
                .catch { error ->
                    _isLoading.value = false
                    _feedbackMessage.value = trStatic(
                        "শিক্ষক তালিকা লোড করতে সমস্যা: ${error.message}",
                        "Failed to load teachers: ${error.message}"
                    )
                }
                .collect { list ->
                    _teachers.value = list
                    _isLoading.value = false
                }
        }
    }

    val filteredTeachers: StateFlow<List<TeacherRecord>> = combine(
        _teachers,
        _searchQuery
    ) { list, query ->
        list.filter { teacher ->
            val matches = query.isBlank() ||
                teacher.fullName.contains(query, ignoreCase = true) ||
                teacher.teacherId.contains(query, ignoreCase = true) ||
                teacher.subjectSpecialization.contains(query, ignoreCase = true) ||
                teacher.designation.contains(query, ignoreCase = true)

            matches && teacher.employmentStatus != "DEACTIVATED"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTeacher(teacher: TeacherRecord?) {
        _selectedTeacher.value = teacher
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun addTeacher(
        fullName: String,
        designation: String,
        qualifications: String,
        subjectSpecialization: String,
        mobileNumber: String,
        joiningDate: String,
        assignedClasses: String,
        salaryAmount: Double,
        photoUrl: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val teacherId = "TCH-2026-${(100..999).random()}"
            val newTeacher = TeacherRecord(
                teacherId = teacherId,
                fullName = fullName,
                photoUrl = photoUrl?.trim()?.takeIf { it.isNotEmpty() },
                designation = designation,
                qualifications = qualifications,
                subjectSpecialization = subjectSpecialization,
                mobileNumber = mobileNumber,
                joiningDate = joiningDate,
                assignedClasses = assignedClasses,
                salaryAmount = salaryAmount,
                employmentStatus = "ACTIVE"
            )

            val result = repository.addTeacher(newTeacher)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে নতুন শিক্ষক যুক্ত করা হয়েছে।",
                    "New teacher added successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "শিক্ষক যুক্ত করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to add teacher: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun deactivateTeacher(teacherId: String) {
        viewModelScope.launch {
            val result = repository.deactivateTeacher(teacherId)
            _feedbackMessage.value = if (result.isSuccess) {
                trStatic(
                    "শিক্ষকের অ্যাকাউন্ট ডিঅ্যাক্টিভেট করা হয়েছে।",
                    "Teacher account has been deactivated."
                )
            } else {
                trStatic(
                    "ডিঅ্যাক্টিভেট করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to deactivate teacher: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun uploadTeacherPhoto(context: Context, teacherId: String, uri: android.net.Uri, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            val helper = com.example.data.ProfilePhotoStorageHelper(context)
            val uploadResult = helper.uploadTeacherPhoto(teacherId, uri)
            if (uploadResult.isSuccess) {
                val url = uploadResult.getOrNull()
                val updateResult = repository.updateTeacherPhoto(teacherId, url)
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

    fun removeTeacherPhoto(teacherId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            val updateResult = repository.updateTeacherPhoto(teacherId, null)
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
        private val repository: TeacherRepository = UnconfiguredTeacherRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TeacherManagementViewModel(repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseTeacherRepository(appContext)
                } else {
                    UnconfiguredTeacherRepository()
                }
                return Factory(repo)
            }
        }
    }
}
