package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.StaffRepository
import com.example.model.HolidayItem
import com.example.model.OfficialDocument
import com.example.model.SchoolNotice
import com.example.model.StaffAdminMessage
import com.example.model.StaffAssignedDuty
import com.example.model.StaffAttendanceRecord
import com.example.model.StaffLeaveRequest
import com.example.model.StaffSalaryRecord
import com.example.ui.theme.trStatic
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StaffDashboardTab {
    OVERVIEW,
    ATTENDANCE_LEAVE,
    DUTIES,
    PAYROLL_DOCS,
    ADMIN_NOTICES
}

data class StaffDashboardUiState(
    val selectedTab: StaffDashboardTab = StaffDashboardTab.OVERVIEW,
    val attendanceList: List<StaffAttendanceRecord> = emptyList(),
    val leaveRequests: List<StaffLeaveRequest> = emptyList(),
    val duties: List<StaffAssignedDuty> = emptyList(),
    val salaryRecords: List<StaffSalaryRecord> = emptyList(),
    val adminMessages: List<StaffAdminMessage> = emptyList(),
    val schoolNotices: List<SchoolNotice> = emptyList(),
    val officialDocuments: List<OfficialDocument> = emptyList(),
    val holidays: List<HolidayItem> = emptyList(),
    val isCheckingIn: Boolean = false,
    val isCheckingOut: Boolean = false,
    val isSubmittingLeave: Boolean = false,
    val isSendingMessage: Boolean = false,
    val infoMessage: String? = null,
    val errorMessage: String? = null
) {
    val todayAttendance: StaffAttendanceRecord?
        get() {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            return attendanceList.firstOrNull { it.date == todayStr }
        }

    val pendingDutiesCount: Int
        get() = duties.count { it.status != "COMPLETED" }

    val completedDutiesCount: Int
        get() = duties.count { it.status == "COMPLETED" }

    val monthlyPresentDays: Int
        get() = attendanceList.count { it.status.equals("PRESENT", ignoreCase = true) }

    val pendingLeaveCount: Int
        get() = leaveRequests.count { it.status.equals("PENDING", ignoreCase = true) }
}

class StaffViewModel(
    private val staffRepository: StaffRepository,
    private val userId: String,
    private val staffFullName: String,
    private val autoLoad: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffDashboardUiState())
    val uiState: StateFlow<StaffDashboardUiState> = _uiState.asStateFlow()

    private var hasLoaded: Boolean = false

    init {
        if (autoLoad) {
            ensureLoaded()
        }
    }

    fun ensureLoaded() {
        if (hasLoaded) return
        hasLoaded = true
        loadData()
    }

    private fun loadData() {
        _uiState.update { it.copy(holidays = staffRepository.getOfficialHolidays()) }

        viewModelScope.launch {
            staffRepository.ensureInitialStaffDataSeeded(userId, staffFullName)
        }

        viewModelScope.launch {
            staffRepository.observeAttendance(userId)
                .catch { /* error handled by repository logger */ }
                .collect { records ->
                    _uiState.update { it.copy(attendanceList = records) }
                }
        }

        viewModelScope.launch {
            staffRepository.observeLeaveRequests(userId)
                .catch { }
                .collect { leaves ->
                    _uiState.update { it.copy(leaveRequests = leaves) }
                }
        }

        viewModelScope.launch {
            staffRepository.observeAssignedDuties(userId)
                .catch { }
                .collect { dutiesList ->
                    _uiState.update { it.copy(duties = dutiesList) }
                }
        }

        viewModelScope.launch {
            staffRepository.observeSalaryRecords(userId)
                .catch { }
                .collect { salaries ->
                    _uiState.update { it.copy(salaryRecords = salaries) }
                }
        }

        viewModelScope.launch {
            staffRepository.observeAdminMessages(userId)
                .catch { }
                .collect { messages ->
                    _uiState.update { it.copy(adminMessages = messages) }
                }
        }

        viewModelScope.launch {
            staffRepository.observeSchoolNotices()
                .catch { }
                .collect { notices ->
                    _uiState.update { it.copy(schoolNotices = notices) }
                }
        }

        viewModelScope.launch {
            staffRepository.observeOfficialDocuments()
                .catch { }
                .collect { docs ->
                    _uiState.update { it.copy(officialDocuments = docs) }
                }
        }
    }

    fun selectTab(tab: StaffDashboardTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun checkIn(notes: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingIn = true, errorMessage = null, infoMessage = null) }
            val result = staffRepository.checkInToday(userId, notes)
            _uiState.update {
                if (result.isSuccess) {
                    it.copy(isCheckingIn = false, infoMessage = trStatic("আজকের হাজিরা সফলভাবে গ্রহণ করা হয়েছে", "Today's check-in recorded successfully"))
                } else {
                    it.copy(isCheckingIn = false, errorMessage = result.exceptionOrNull()?.message ?: trStatic("চেক-ইন ব্যর্থ হয়েছে", "Check-in failed"))
                }
            }
        }
    }

    fun checkOut(attendanceId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingOut = true, errorMessage = null, infoMessage = null) }
            val result = staffRepository.checkOutToday(userId, attendanceId)
            _uiState.update {
                if (result.isSuccess) {
                    it.copy(isCheckingOut = false, infoMessage = trStatic("আজকের দায়িত্ব সমাপ্তি ও চেক-আউট সম্পন্ন হয়েছে", "Today's duty & check-out completed"))
                } else {
                    it.copy(isCheckingOut = false, errorMessage = result.exceptionOrNull()?.message ?: trStatic("চেক-আউট ব্যর্থ হয়েছে", "Check-out failed"))
                }
            }
        }
    }

    fun submitLeaveRequest(
        leaveType: String,
        startDate: String,
        endDate: String,
        daysCount: Long,
        reason: String
    ) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(errorMessage = trStatic("ছুটির কারণ অবশ্যই লিখতে হবে", "Leave reason is required")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingLeave = true, errorMessage = null, infoMessage = null) }
            val result = staffRepository.submitLeaveRequest(
                userId = userId,
                leaveType = leaveType,
                startDate = startDate,
                endDate = endDate,
                daysCount = daysCount,
                reason = reason
            )
            _uiState.update {
                if (result.isSuccess) {
                    it.copy(isSubmittingLeave = false, infoMessage = trStatic("ছুটির আবেদনটি বিদ্যালয় প্রশাসনে পাঠানো হয়েছে", "Leave application sent to administration"))
                } else {
                    it.copy(isSubmittingLeave = false, errorMessage = result.exceptionOrNull()?.message ?: trStatic("আবেদন জমা ব্যর্থ", "Submission failed"))
                }
            }
        }
    }

    fun updateDutyStatus(dutyId: String, newStatus: String) {
        viewModelScope.launch {
            staffRepository.updateDutyStatus(userId, dutyId, newStatus)
        }
    }

    fun sendAdminMessage(subject: String, message: String, category: String) {
        if (subject.isBlank() || message.isBlank()) {
            _uiState.update { it.copy(errorMessage = trStatic("বিষয় ও বার্তা উভয়ই পূরণ করুন", "Please fill in both subject and message")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true, errorMessage = null, infoMessage = null) }
            val result = staffRepository.sendAdminMessage(
                userId = userId,
                senderName = staffFullName,
                subject = subject,
                message = message,
                category = category
            )
            _uiState.update {
                if (result.isSuccess) {
                    it.copy(isSendingMessage = false, infoMessage = trStatic("প্রশাসনের কাছে বার্তা সফলভাবে পাঠানো হয়েছে", "Message sent to administration successfully"))
                } else {
                    it.copy(isSendingMessage = false, errorMessage = result.exceptionOrNull()?.message ?: trStatic("বার্তা পাঠানো ব্যর্থ", "Failed to send message"))
                }
            }
        }
    }

    fun dismissInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun dismissErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    class Factory(
        private val staffRepository: StaffRepository,
        private val userId: String,
        private val staffFullName: String,
        private val autoLoad: Boolean = true
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StaffViewModel(staffRepository, userId, staffFullName, autoLoad) as T
        }
    }
}
