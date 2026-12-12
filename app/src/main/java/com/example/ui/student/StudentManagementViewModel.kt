package com.example.ui.student

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseStudentRepository
import com.example.data.StudentRepository
import com.example.data.UnconfiguredStudentRepository
import com.example.model.StudentRecord
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentManagementViewModel(
    private val repository: StudentRepository = UnconfiguredStudentRepository()
) : ViewModel() {

    private val _students = MutableStateFlow<List<StudentRecord>>(emptyList())
    val students: StateFlow<List<StudentRecord>> = _students

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedClassFilter = MutableStateFlow("সব শ্রেণি")
    val selectedClassFilter: StateFlow<String> = _selectedClassFilter

    private val _selectedSectionFilter = MutableStateFlow("সব শাখা")
    val selectedSectionFilter: StateFlow<String> = _selectedSectionFilter

    private val _selectedStudent = MutableStateFlow<StudentRecord?>(null)
    val selectedStudent: StateFlow<StudentRecord?> = _selectedStudent

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage

    init {
        loadStudents()
    }

    private fun loadStudents() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getStudentsFlow()
                .catch { error ->
                    _isLoading.value = false
                    _feedbackMessage.value = trStatic(
                        "শিক্ষার্থী তালিকা লোড করতে সমস্যা: ${error.message}",
                        "Failed to load students: ${error.message}"
                    )
                }
                .collect { list ->
                    _students.value = list
                    _isLoading.value = false
                }
        }
    }

    val filteredStudents: StateFlow<List<StudentRecord>> = combine(
        _students,
        _searchQuery,
        _selectedClassFilter,
        _selectedSectionFilter
    ) { list, query, cls, sec ->
        list.filter { student ->
            val matchesQuery = query.isBlank() ||
                student.fullName.contains(query, ignoreCase = true) ||
                student.studentId.contains(query, ignoreCase = true) ||
                student.admissionNumber.contains(query, ignoreCase = true) ||
                student.guardianMobile.contains(query, ignoreCase = true)

            val matchesClass = cls == "সব শ্রেণি" || student.className == cls
            val matchesSection = sec == "সব শাখা" || student.section == sec

            matchesQuery && matchesClass && matchesSection && student.status != "ARCHIVED"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setClassFilter(cls: String) {
        _selectedClassFilter.value = cls
    }

    fun setSectionFilter(sec: String) {
        _selectedSectionFilter.value = sec
    }

    fun selectStudent(student: StudentRecord?) {
        _selectedStudent.value = student
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun addStudent(
        admissionNumber: String,
        fullName: String,
        dateOfBirth: String,
        gender: String,
        bloodGroup: String?,
        address: String,
        admissionDate: String,
        academicYear: String,
        className: String,
        section: String,
        rollNumber: Int,
        guardianName: String,
        guardianMobile: String,
        previousSchool: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            if (_students.value.any { it.admissionNumber.equals(admissionNumber, ignoreCase = true) }) {
                _feedbackMessage.value = trStatic(
                    "ত্রুটি: এই ভর্তি নম্বরটি ইতিমধ্যে বিদ্যমান!",
                    "Error: This admission number already exists!"
                )
                _isLoading.value = false
                return@launch
            }

            val studentId = "STU-${academicYear}-${(100..999).random()}"
            val newStudent = StudentRecord(
                studentId = studentId,
                admissionNumber = admissionNumber,
                fullName = fullName,
                dateOfBirth = dateOfBirth,
                gender = gender,
                bloodGroup = bloodGroup,
                address = address,
                admissionDate = admissionDate,
                academicYear = academicYear,
                className = className,
                section = section,
                rollNumber = rollNumber,
                guardianName = guardianName,
                guardianMobile = guardianMobile,
                previousSchool = previousSchool,
                status = "ACTIVE"
            )

            val result = repository.addStudent(newStudent)
            _isLoading.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = trStatic(
                    "সফলভাবে নতুন শিক্ষার্থী ভর্তি সম্পন্ন হয়েছে!",
                    "New student admission completed successfully!"
                )
                onSuccess()
            } else {
                _feedbackMessage.value = trStatic(
                    "ভর্তি করতে সমস্যা হয়েছে: ${result.exceptionOrNull()?.message ?: "আবার চেষ্টা করুন।"}",
                    "Failed to complete admission: ${result.exceptionOrNull()?.message ?: "Please try again."}"
                )
            }
        }
    }

    fun promoteStudentGroup(studentIds: List<String>, nextClass: String, nextSection: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.promoteStudents(studentIds, nextClass, nextSection)
            _isLoading.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                trStatic(
                    "নির্বাচিত শিক্ষার্থীদের পরবর্তী শ্রেণিতে সফলভাবে প্রমোশন দেওয়া হয়েছে।",
                    "Selected students have been promoted to the next class successfully."
                )
            } else {
                trStatic(
                    "প্রমোশন ব্যর্থ হয়েছে: ${result.exceptionOrNull()?.message}",
                    "Promotion failed: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    fun archiveStudentRecord(studentId: String) {
        viewModelScope.launch {
            val result = repository.archiveStudent(studentId)
            _feedbackMessage.value = if (result.isSuccess) {
                trStatic(
                    "শিক্ষার্থীর রেকর্ড সফলভাবে আর্কাইভ করা হয়েছে।",
                    "Student record has been archived successfully."
                )
            } else {
                trStatic(
                    "আর্কাইভ ব্যর্থ হয়েছে: ${result.exceptionOrNull()?.message}",
                    "Archive failed: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    class Factory(
        private val repository: StudentRepository = UnconfiguredStudentRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudentManagementViewModel(repository) as T
        }

        companion object {
            fun forContext(context: Context): Factory {
                val appContext = context.applicationContext
                val repo = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseStudentRepository(appContext)
                } else {
                    UnconfiguredStudentRepository()
                }
                return Factory(repo)
            }
        }
    }
}
