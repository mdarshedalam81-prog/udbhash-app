package com.example.ui.academic

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicRepository
import com.example.data.FirebaseAcademicRepository
import com.example.data.UnconfiguredAcademicRepository
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.SectionRecord
import com.example.model.SubjectRecord
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademicManagementViewModel(
    private val repository: AcademicRepository = UnconfiguredAcademicRepository()
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    val academicYears: StateFlow<List<AcademicYearRecord>> = repository.getAcademicYearsFlow()
        .catch { e ->
            _feedbackMessage.value = trStatic("শিক্ষাবর্ষ লোড ত্রুটি: ${e.message}", "Failed to load years: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val classes: StateFlow<List<ClassRecord>> = repository.getClassesFlow()
        .catch { e ->
            _feedbackMessage.value = trStatic("শ্রেণি লোড ত্রুটি: ${e.message}", "Failed to load classes: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sections: StateFlow<List<SectionRecord>> = repository.getSectionsFlow()
        .catch { e ->
            _feedbackMessage.value = trStatic("শাখা লোড ত্রুটি: ${e.message}", "Failed to load sections: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subjects: StateFlow<List<SubjectRecord>> = repository.getSubjectsFlow()
        .catch { e ->
            _feedbackMessage.value = trStatic("বিষয় লোড ত্রুটি: ${e.message}", "Failed to load subjects: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun addClass(className: String, level: String, teacherName: String, year: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            if (classes.value.any { it.className.equals(className, ignoreCase = true) && it.academicYear == year }) {
                _feedbackMessage.value = trStatic(
                    "ত্রুটি: এই শিক্ষাবর্ষে এই শ্রেণিটি ইতিমধ্যে বিদ্যমান!",
                    "Error: This class already exists in the selected academic year!"
                )
                _isLoading.value = false
                return@launch
            }
            val newClass = ClassRecord(
                className = className,
                classLevel = level,
                classTeacherName = teacherName,
                academicYear = year,
                enrolledCount = 0,
                status = "ACTIVE"
            )
            val result = repository.addClass(newClass)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে নতুন শ্রেণি তৈরি করা হয়েছে।",
                    "New class created successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "শ্রেণি তৈরি ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to create class: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun archiveClass(classId: String) {
        viewModelScope.launch {
            val result = repository.archiveClass(classId)
            _feedbackMessage.value = if (result.isSuccess) {
                trStatic(
                    "শ্রেণির রেকর্ড সফলভাবে আর্কাইভ করা হয়েছে।",
                    "Class record archived successfully."
                )
            } else {
                trStatic(
                    "আর্কাইভ ব্যর্থ হয়েছে: ${result.exceptionOrNull()?.message}",
                    "Failed to archive class: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun addSection(classId: String, sectionName: String, teacherName: String, year: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            if (sections.value.any { it.classId == classId && it.sectionName.equals(sectionName, ignoreCase = true) && it.academicYear == year }) {
                _feedbackMessage.value = trStatic(
                    "ত্রুটি: একই শ্রেণি ও শিক্ষাবর্ষে এই শাখার নামটি ইতিমধ্যে বিদ্যমান!",
                    "Error: This section already exists for this class and academic year!"
                )
                _isLoading.value = false
                return@launch
            }
            val newSec = SectionRecord(
                classId = classId,
                sectionName = sectionName,
                sectionTeacherName = teacherName,
                academicYear = year
            )
            val result = repository.addSection(newSec)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে শাখা যুক্ত করা হয়েছে।",
                    "Section added successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "শাখা যুক্ত করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to add section: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun addSubject(nameBn: String, nameEn: String, code: String, isCompulsory: Boolean, className: String, teacherName: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            if (subjects.value.any { it.subjectCode.equals(code, ignoreCase = true) }) {
                _feedbackMessage.value = trStatic(
                    "ত্রুটি: এই সাবজেক্ট কোডটি ইতিমধ্যে বিদ্যমান!",
                    "Error: This subject code already exists!"
                )
                _isLoading.value = false
                return@launch
            }
            val newSub = SubjectRecord(
                subjectNameBn = nameBn,
                subjectNameEn = nameEn,
                subjectCode = code,
                isCompulsory = isCompulsory,
                className = className,
                assignedTeacherName = teacherName
            )
            val result = repository.addSubject(newSub)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে বিষয় যুক্ত করা হয়েছে।",
                    "Subject added successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "বিষয় যুক্ত করতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to add subject: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun addAcademicYear(yearName: String, start: String, end: String, isActive: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val newYear = AcademicYearRecord(
                yearName = yearName,
                startDate = start,
                endDate = end,
                isActive = isActive
            )
            val result = repository.addAcademicYear(newYear)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে নতুন শিক্ষাবর্ষ তৈরি করা হয়েছে।",
                    "New academic year created successfully."
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "শিক্ষাবর্ষ তৈরি ব্যর্থ: ${result.exceptionOrNull()?.message}",
                    "Failed to create academic year: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    class Factory(
        private val repository: AcademicRepository = UnconfiguredAcademicRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AcademicManagementViewModel(repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseAcademicRepository(appContext)
                } else {
                    UnconfiguredAcademicRepository()
                }
                return Factory(repo)
            }
        }
    }
}
