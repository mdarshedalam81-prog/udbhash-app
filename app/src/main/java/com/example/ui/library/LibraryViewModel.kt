package com.example.ui.library

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseLibraryRepository
import com.example.data.LibraryRepository
import com.example.data.UnconfiguredLibraryRepository
import com.example.model.BookCategory
import com.example.model.BookIssueRecord
import com.example.model.BookItem
import com.example.model.LibraryDashboardSummary
import com.example.model.LibraryMember
import com.example.ui.theme.trStatic
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val repository: LibraryRepository = UnconfiguredLibraryRepository(),
    private val schoolCode: String = "UDB-001"
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<BookCategory?>(null)
    val selectedCategory: StateFlow<BookCategory?> = _selectedCategory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val dashboardSummary: StateFlow<LibraryDashboardSummary> = repository.observeDashboardSummary(schoolCode)
        .catch { e ->
            _errorMessage.value = trStatic("লাইব্রেরি সারাংশ লোড ব্যর্থ: ${e.message}", "Failed to load summary: ${e.message}")
            emit(LibraryDashboardSummary())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryDashboardSummary())

    val books: StateFlow<List<BookItem>> = combine(
        repository.observeBooks(schoolCode),
        _searchQuery,
        _selectedCategory
    ) { bookList, query, cat ->
        bookList.filter { book ->
            val matchQuery = query.isBlank() ||
                book.titleBn.contains(query, ignoreCase = true) ||
                book.titleEn.contains(query, ignoreCase = true) ||
                book.authorBn.contains(query, ignoreCase = true) ||
                book.authorEn.contains(query, ignoreCase = true) ||
                book.isbn.contains(query, ignoreCase = true)
            val matchCat = cat == null || book.category == cat
            matchQuery && matchCat && !book.isArchived
        }
    }
        .catch { e ->
            _errorMessage.value = trStatic("বই তালিকা লোড ব্যর্থ: ${e.message}", "Failed to load books: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val issues: StateFlow<List<BookIssueRecord>> = repository.observeIssues(schoolCode)
        .catch { e ->
            _errorMessage.value = trStatic("ইস্যু রেকর্ড লোড ব্যর্থ: ${e.message}", "Failed to load issues: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val members: StateFlow<List<LibraryMember>> = repository.observeMembers(schoolCode)
        .catch { e ->
            _errorMessage.value = trStatic("সদস্য তালিকা লোড ব্যর্থ: ${e.message}", "Failed to load members: ${e.message}")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: BookCategory?) {
        _selectedCategory.value = category
    }

    fun saveBook(book: BookItem, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.saveBook(book.copy(schoolCode = schoolCode))
            _isLoading.value = false
            if (res.isFailure) {
                _errorMessage.value = res.exceptionOrNull()?.message ?: trStatic("বই সংরক্ষণ করতে ব্যর্থ হয়েছে", "Failed to save book")
                onComplete(false)
            } else {
                onComplete(true)
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            val res = repository.deleteBook(bookId)
            if (res.isFailure) {
                _errorMessage.value = res.exceptionOrNull()?.message ?: trStatic("বই মুছতে ব্যর্থ হয়েছে", "Failed to delete book")
            }
        }
    }

    fun issueBook(record: BookIssueRecord, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val res = repository.issueBook(record.copy(schoolCode = schoolCode))
            _isLoading.value = false
            if (res.isFailure) {
                _errorMessage.value = res.exceptionOrNull()?.message ?: trStatic("বই ইস্যু করতে ব্যর্থ হয়েছে", "Failed to issue book")
                onComplete(false)
            } else {
                onComplete(true)
            }
        }
    }

    fun returnBook(issueId: String, returnDate: String, finePaid: Boolean) {
        viewModelScope.launch {
            val res = repository.returnBook(issueId, returnDate, finePaid)
            if (res.isFailure) {
                _errorMessage.value = res.exceptionOrNull()?.message ?: trStatic("বই রিটার্ন করতে ব্যর্থ হয়েছে", "Failed to return book")
            }
        }
    }

    fun saveMember(member: LibraryMember, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = repository.saveMember(member.copy(schoolCode = schoolCode))
            if (res.isFailure) {
                _errorMessage.value = res.exceptionOrNull()?.message ?: trStatic("সদস্য সংরক্ষণে ব্যর্থ হয়েছে", "Failed to save member")
            }
            onComplete(res.isSuccess)
        }
    }

    class Factory(
        private val repository: LibraryRepository = UnconfiguredLibraryRepository(),
        private val schoolCode: String = "UDB-001"
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(repository, schoolCode) as T
        }

        companion object {
            fun forContext(context: Context, schoolCode: String = "UDB-001"): Factory {
                val appContext = context.applicationContext
                val repo = if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseLibraryRepository(appContext)
                } else {
                    UnconfiguredLibraryRepository()
                }
                return Factory(repo, schoolCode.ifBlank { "UDB-001" })
            }
        }
    }
}
