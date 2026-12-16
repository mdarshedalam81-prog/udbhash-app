package com.example.ui.fee

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FeeRepository
import com.example.data.FirebaseFeeRepository
import com.example.data.UnconfiguredFeeRepository
import com.example.data.computeFeeAnalyticsSummary
import com.example.model.FeeAnalyticsSummary
import com.example.model.FeeCategory
import com.example.model.FeeFrequency
import com.example.model.FeeHeadStructure
import com.example.model.FeeInvoice
import com.example.model.FeeReminder
import com.example.model.FeeWaiver
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import com.example.model.SchoolUserProfile
import com.example.model.UserRole
import com.example.ui.theme.localizeClassStatic
import com.example.ui.theme.localizeMonthYearStatic
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class FeeUiState(
    val isLoading: Boolean = false,
    val structures: List<FeeHeadStructure> = emptyList(),
    val invoices: List<FeeInvoice> = emptyList(),
    val filteredInvoices: List<FeeInvoice> = emptyList(),
    val transactions: List<PaymentTransaction> = emptyList(),
    val waivers: List<FeeWaiver> = emptyList(),
    val reminders: List<FeeReminder> = emptyList(),
    val analytics: FeeAnalyticsSummary = FeeAnalyticsSummary(),
    val selectedClass: String = "ALL",
    val selectedSection: String = "ALL",
    val selectedMonthKey: String = "2026-06",
    val selectedStatusFilter: PaymentStatus? = null,
    val searchQuery: String = "",
    val activeTab: Int = 0, // 0: Invoices, 1: Structure, 2: Waivers, 3: Reports / Receipts
    val selectedInvoiceForPayment: FeeInvoice? = null,
    val selectedReceiptForView: PaymentTransaction? = null,
    val userMessage: String? = null,
    val isSuccessMessage: Boolean = true
)

class FeeViewModel(
    private val repository: FeeRepository,
    val userRole: UserRole,
    val profile: SchoolUserProfile
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeeUiState(isLoading = true))
    val uiState: StateFlow<FeeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val schoolCode = profile.schoolCode.ifBlank { "SCH-DHK-001" }
            val canManageFees = userRole in listOf(UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.STAFF)
            val isGuardian = userRole == UserRole.GUARDIAN

            val structuresFlow = if (canManageFees || isGuardian) {
                repository.observeFeeStructures(schoolCode)
            } else {
                flowOf(emptyList())
            }

            val invoicesFlow = when {
                isGuardian -> repository.observeGuardianInvoices(profile.mobileNumber)
                canManageFees -> repository.observeInvoices(schoolCode)
                else -> flowOf(emptyList())
            }

            val transactionsFlow = when {
                isGuardian -> repository.observeGuardianTransactions(profile.mobileNumber)
                canManageFees -> repository.observeTransactions(schoolCode)
                else -> flowOf(emptyList())
            }

            val waiversFlow = if (canManageFees) {
                repository.observeWaivers(schoolCode)
            } else {
                flowOf(emptyList())
            }

            val remindersFlow = if (canManageFees || isGuardian) {
                repository.observeReminders(schoolCode)
            } else {
                flowOf(emptyList())
            }

            val analyticsFlow = when {
                isGuardian -> invoicesFlow.map { computeFeeAnalyticsSummary(it) }
                canManageFees -> repository.observeAnalyticsSummary(schoolCode, "2026")
                else -> flowOf(FeeAnalyticsSummary())
            }

            combine(
                structuresFlow,
                invoicesFlow,
                transactionsFlow,
                waiversFlow,
                remindersFlow,
                analyticsFlow
            ) { args: Array<Any?> ->
                @Suppress("UNCHECKED_CAST")
                FeeDataBundle(
                    structures = args[0] as List<FeeHeadStructure>,
                    invoices = args[1] as List<FeeInvoice>,
                    transactions = args[2] as List<PaymentTransaction>,
                    waivers = args[3] as List<FeeWaiver>,
                    reminders = args[4] as List<FeeReminder>,
                    analytics = args[5] as FeeAnalyticsSummary
                )
            }.catch { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = trStatic(
                            "তথ্য লোড করতে সমস্যা: ${e.message}",
                            "Failed to load data: ${e.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }.collect { bundle ->
                _uiState.update { current ->
                    val filtered = applyFilters(
                        invoices = bundle.invoices,
                        selectedClass = current.selectedClass,
                        selectedSection = current.selectedSection,
                        selectedStatus = current.selectedStatusFilter,
                        searchQuery = current.searchQuery
                    )
                    current.copy(
                        isLoading = false,
                        structures = bundle.structures,
                        invoices = bundle.invoices,
                        filteredInvoices = filtered,
                        transactions = bundle.transactions,
                        waivers = bundle.waivers,
                        reminders = bundle.reminders,
                        analytics = bundle.analytics
                    )
                }
            }
        }
    }

    fun setTab(index: Int) {
        _uiState.update { it.copy(activeTab = index) }
    }

    fun setClassFilter(className: String) {
        _uiState.update { current ->
            val filtered = applyFilters(
                invoices = current.invoices,
                selectedClass = className,
                selectedSection = current.selectedSection,
                selectedStatus = current.selectedStatusFilter,
                searchQuery = current.searchQuery
            )
            current.copy(selectedClass = className, filteredInvoices = filtered)
        }
    }

    fun setStatusFilter(status: PaymentStatus?) {
        _uiState.update { current ->
            val filtered = applyFilters(
                invoices = current.invoices,
                selectedClass = current.selectedClass,
                selectedSection = current.selectedSection,
                selectedStatus = status,
                searchQuery = current.searchQuery
            )
            current.copy(selectedStatusFilter = status, filteredInvoices = filtered)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { current ->
            val filtered = applyFilters(
                invoices = current.invoices,
                selectedClass = current.selectedClass,
                selectedSection = current.selectedSection,
                selectedStatus = current.selectedStatusFilter,
                searchQuery = query
            )
            current.copy(searchQuery = query, filteredInvoices = filtered)
        }
    }

    private fun applyFilters(
        invoices: List<FeeInvoice>,
        selectedClass: String,
        selectedSection: String,
        selectedStatus: PaymentStatus?,
        searchQuery: String
    ): List<FeeInvoice> {
        return invoices.filter { invoice ->
            (selectedClass == "ALL" || invoice.className == selectedClass) &&
                (selectedSection == "ALL" || invoice.sectionName == selectedSection) &&
                (selectedStatus == null || invoice.status == selectedStatus) &&
                (searchQuery.isBlank() ||
                    invoice.studentName.contains(searchQuery, ignoreCase = true) ||
                    invoice.invoiceId.contains(searchQuery, ignoreCase = true) ||
                    invoice.studentRoll.toString() == searchQuery ||
                    invoice.guardianMobile.contains(searchQuery))
        }
    }

    fun selectInvoiceForPayment(invoice: FeeInvoice?) {
        _uiState.update { it.copy(selectedInvoiceForPayment = invoice) }
    }

    fun selectReceiptForView(receipt: PaymentTransaction?) {
        _uiState.update { it.copy(selectedReceiptForView = receipt) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    fun saveFeeStructure(
        id: String = "",
        category: FeeCategory,
        headNameBn: String,
        headNameEn: String,
        amount: Double,
        className: String,
        frequency: FeeFrequency,
        dueDay: Int,
        lateFine: Double
    ) {
        viewModelScope.launch {
            val structure = FeeHeadStructure(
                id = id.ifBlank { "FEE-HEAD-${System.currentTimeMillis() % 10000}" },
                schoolCode = profile.schoolCode.ifBlank { "SCH-DHK-001" },
                academicYear = "2026",
                className = className,
                sectionName = "ALL",
                category = category,
                headNameBn = headNameBn,
                headNameEn = headNameEn,
                amount = amount,
                frequency = frequency,
                dueDayOfMonth = dueDay,
                lateFineDaily = lateFine,
                isActive = true
            )
            val result = repository.saveFeeStructure(structure)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "ফি কাঠামো সফলভাবে সংরক্ষিত হয়েছে!",
                            "Fee structure saved successfully!"
                        ),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "সংরক্ষণে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                            "Failed to save: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    fun deleteFeeStructure(id: String) {
        viewModelScope.launch {
            val result = repository.deleteFeeStructure(id)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "ফি কাঠামো মুছে ফেলা হয়েছে।",
                            "Fee structure deleted."
                        ),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "মুছে ফেলতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                            "Failed to delete: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    fun generateInvoices(
        className: String,
        sectionName: String,
        monthKey: String,
        monthNameBn: String,
        dueDate: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.generateInvoicesForClass(
                schoolCode = profile.schoolCode.ifBlank { "SCH-DHK-001" },
                academicYear = "2026",
                className = className,
                sectionName = sectionName,
                monthKey = monthKey,
                monthNameBn = monthNameBn,
                dueDate = dueDate
            )
            _uiState.update { it.copy(isLoading = false) }
            if (result.isSuccess) {
                val count = result.getOrDefault(0)
                val classLabel = localizeClassStatic(className)
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "$classLabel - এর জন্য $count টি ইনভয়েস সফলভাবে তৈরি হয়েছে!",
                            "Successfully generated $count invoices for $classLabel!"
                        ),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "ইনভয়েস তৈরিতে ত্রুটি: ${result.exceptionOrNull()?.message}",
                            "Error generating invoices: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    fun processPayment(
        invoice: FeeInvoice,
        amount: Double,
        paymentMethod: PaymentMethod,
        trxId: String,
        senderNumber: String,
        bankName: String = "",
        remarks: String = ""
    ) {
        viewModelScope.launch {
            val receiptNo = "UDB-REC-2026-${(1000..9999).random()}"
            val nowStr = SimpleDateFormat("dd-MM-yyyy, hh:mm a", Locale.getDefault()).format(Date())

            val collector = when (userRole) {
                UserRole.ADMIN, UserRole.HEAD_TEACHER, UserRole.STAFF -> trStatic("${profile.fullName} (হিসাব শাখা)", "${profile.fullName} (Accounts Office)")
                UserRole.GUARDIAN -> trStatic("${paymentMethod.titleBn} ডিজিটাল পেমেন্ট গেটওয়ে", "${paymentMethod.titleEn} Digital Payment Gateway")
                else -> trStatic("অনলাইন পেমেন্ট গেটওয়ে", "Online Payment Gateway")
            }

            val tx = PaymentTransaction(
                receiptNumber = receiptNo,
                invoiceId = invoice.invoiceId,
                schoolCode = invoice.schoolCode,
                academicYear = invoice.academicYear,
                studentId = invoice.studentId,
                studentName = invoice.studentName,
                studentRoll = invoice.studentRoll,
                className = invoice.className,
                sectionName = invoice.sectionName,
                guardianMobile = invoice.guardianMobile,
                amountPaid = amount,
                paymentMethod = paymentMethod,
                transactionId = trxId.ifBlank { "TX-${UUID.randomUUID().toString().take(8).uppercase()}" },
                senderPhoneNumber = senderNumber.ifBlank { profile.mobileNumber },
                bankName = bankName,
                collectedBy = collector,
                paymentTimestamp = System.currentTimeMillis(),
                formattedDate = nowStr,
                remarks = remarks.ifBlank {
                    trStatic(
                        "${invoice.monthYear} ফি পরিশোধ",
                        "${localizeMonthYearStatic(invoice.monthYear)} fee payment"
                    )
                }
            )

            val result = repository.recordPayment(tx)
            if (result.isSuccess) {
                val savedTx = result.getOrNull()
                _uiState.update {
                    it.copy(
                        selectedInvoiceForPayment = null,
                        selectedReceiptForView = savedTx,
                        userMessage = trStatic(
                            "৳$amount পরিশোধ সফল! মানি রিসিট নং: $receiptNo",
                            "৳$amount payment successful! Receipt No: $receiptNo"
                        ),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "পেমেন্ট ব্যর্থ হয়েছে: ${result.exceptionOrNull()?.message}",
                            "Payment failed: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    fun addWaiver(
        studentId: String,
        studentName: String,
        className: String,
        sectionName: String,
        titleBn: String,
        waiverType: String,
        value: Double,
        category: FeeCategory?,
        reason: String
    ) {
        viewModelScope.launch {
            val waiver = FeeWaiver(
                waiverId = "WAIVER-${System.currentTimeMillis() % 10000}",
                schoolCode = profile.schoolCode.ifBlank { "SCH-DHK-001" },
                studentId = studentId,
                studentName = studentName,
                className = className,
                sectionName = sectionName,
                titleBn = titleBn,
                waiverType = waiverType,
                waiverValue = value,
                applicableCategory = category,
                approvedBy = profile.fullName,
                reason = reason
            )
            val result = repository.saveWaiver(waiver)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic("ফি ছাড় সফলভাবে অনুমোদিত হয়েছে!", "Fee waiver approved successfully!"),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "ছাড় সংরক্ষণে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                            "Failed to approve waiver: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    fun deleteWaiver(waiverId: String) {
        viewModelScope.launch {
            val result = repository.deleteWaiver(waiverId)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic("ফি ছাড় বাতিল করা হয়েছে।", "Fee waiver removed."),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "ছাড় বাতিলে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                            "Failed to remove waiver: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    fun sendReminder(
        targetClass: String,
        title: String,
        message: String,
        dueDate: String
    ) {
        viewModelScope.launch {
            val count = _uiState.value.invoices.count {
                (targetClass == "ALL" || it.className == targetClass) && it.isOverdue
            }
            val reminder = FeeReminder(
                schoolCode = profile.schoolCode.ifBlank { "SCH-DHK-001" },
                targetClass = targetClass,
                targetSection = "ALL",
                title = title,
                message = message,
                dueDate = dueDate,
                senderName = profile.fullName,
                recipientsCount = count
            )
            val result = repository.sendFeeReminder(reminder)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "বকেয়া তাগিদ নোটিশ অভিভাবকগণের নিকট সফলভাবে প্রেরিত হয়েছে! ($count জন প্রাপক)",
                            "Overdue fee reminder sent to guardians! ($count recipients)"
                        ),
                        isSuccessMessage = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        userMessage = trStatic(
                            "তাগিদ পাঠাতে ব্যর্থ: ${result.exceptionOrNull()?.message}",
                            "Failed to send reminder: ${result.exceptionOrNull()?.message}"
                        ),
                        isSuccessMessage = false
                    )
                }
            }
        }
    }

    private data class FeeDataBundle(
        val structures: List<FeeHeadStructure>,
        val invoices: List<FeeInvoice>,
        val transactions: List<PaymentTransaction>,
        val waivers: List<FeeWaiver>,
        val reminders: List<FeeReminder>,
        val analytics: FeeAnalyticsSummary
    )

    class Factory(
        private val repository: FeeRepository = UnconfiguredFeeRepository(),
        private val userRole: UserRole = UserRole.ADMIN,
        private val profile: SchoolUserProfile = SchoolUserProfile(role = userRole.name)
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FeeViewModel(repository, userRole, profile) as T
        }

        companion object {
            fun forContext(
                context: Context,
                userRole: UserRole,
                profile: SchoolUserProfile
            ): Factory {
                val appContext = context.applicationContext
                val repo = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseFeeRepository(appContext)
                } else {
                    UnconfiguredFeeRepository()
                }
                return Factory(repo, userRole, profile)
            }
        }
    }
}
