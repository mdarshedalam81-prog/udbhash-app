package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BookCategory
import com.example.model.BookIssueRecord
import com.example.model.BookIssueStatus
import com.example.model.BookItem
import com.example.model.LibraryDashboardSummary
import com.example.model.LibraryMember
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

object SeedLibraryData {
    val initialBooks = listOf(
        BookItem(
            id = "bk-001",
            schoolCode = "UDB-001",
            titleBn = "উচ্চতর গণিত একাদশ-দ্বাদশ শ্রেণি",
            titleEn = "Higher Mathematics XI-XII",
            authorBn = "ড. প্রমোদ রঞ্জন চৌধুরী",
            authorEn = "Dr. Promod Ranjan Chowdhury",
            publisher = "উদ্ভাস পাবলিকেশনস",
            isbn = "978-984-33-1234-1",
            category = BookCategory.TEXTBOOK,
            publicationYear = "2025",
            totalCopies = 12,
            availableCopies = 9,
            shelfNumber = "Shelf-A1",
            location = "Science Section Floor 1"
        ),
        BookItem(
            id = "bk-002",
            schoolCode = "UDB-001",
            titleBn = "পদার্থবিজ্ঞান প্রথম পত্র",
            titleEn = "Physics Paper I for College",
            authorBn = "সৈয়দ শাহাদাত হোসেন",
            authorEn = "Syed Shahadat Hossain",
            publisher = "রওশন প্রকাশনী",
            isbn = "978-984-33-5678-2",
            category = BookCategory.TEXTBOOK,
            publicationYear = "2025",
            totalCopies = 15,
            availableCopies = 11,
            shelfNumber = "Shelf-A2",
            location = "Science Section Floor 1"
        )
    )

    val initialMembers = listOf(
        LibraryMember(
            id = "mem-01",
            schoolCode = "UDB-001",
            memberId = "STU-2026-01",
            nameBn = "রাকিব হাসান",
            nameEn = "Rakib Hasan",
            role = "STUDENT",
            mobile = "01712345678",
            email = "rakib@udbhash.edu",
            maxAllowedBooks = 3,
            currentlyIssuedCount = 1
        )
    )

    val initialIssues = listOf(
        BookIssueRecord(
            id = "iss-001",
            schoolCode = "UDB-001",
            bookId = "bk-001",
            bookTitle = "উচ্চতর গণিত একাদশ-দ্বাদশ শ্রেণি",
            memberId = "STU-2026-01",
            memberName = "রাকিব হাসান",
            memberRole = "STUDENT",
            issueDate = "2026-05-01",
            dueDate = "2026-05-15",
            returnDate = "",
            status = BookIssueStatus.ISSUED,
            fineAmount = 0.0,
            finePaid = false,
            issuedBy = "Librarian Nazmul",
            auditLog = "Issued via Digital Library Portal"
        )
    )
}

interface LibraryRepository {
    fun observeBooks(schoolCode: String): Flow<List<BookItem>>
    suspend fun saveBook(book: BookItem): Result<Unit>
    suspend fun deleteBook(bookId: String): Result<Unit>

    fun observeIssues(schoolCode: String): Flow<List<BookIssueRecord>>
    suspend fun issueBook(record: BookIssueRecord): Result<Unit>
    suspend fun returnBook(issueId: String, returnDate: String, finePaid: Boolean): Result<Unit>

    fun observeMembers(schoolCode: String): Flow<List<LibraryMember>>
    suspend fun saveMember(member: LibraryMember): Result<Unit>

    fun observeDashboardSummary(schoolCode: String): Flow<LibraryDashboardSummary>
}

class FirebaseLibraryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : LibraryRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val booksCol = db.collection("library_books")
    private val issuesCol = db.collection("library_issues")
    private val membersCol = db.collection("library_members")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to access digital library.")

    private fun unwrapFailure(error: Throwable, path: String, op: OperationType): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val root = firestoreError ?: error
        handleFirestoreError(root, op, path)
        return root
    }

    override fun observeBooks(schoolCode: String): Flow<List<BookItem>> =
        booksCol.whereEqualTo("schoolCode", schoolCode)
            .snapshots()
            .map { snapshot -> snapshot.documents.mapNotNull { BookItem.fromSnapshot(it) } }
            .catch { error ->
                throw unwrapFailure(error, "library_books", OperationType.LIST)
            }

    override suspend fun saveBook(book: BookItem): Result<Unit> {
        val id = if (book.id.isBlank()) booksCol.document().id else book.id
        val docRef = booksCol.document(id)
        return try {
            val uid = requireSignedInUid()
            docRef.set(book.copy(id = id).toFirestoreMap(uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.WRITE))
        }
    }

    override suspend fun deleteBook(bookId: String): Result<Unit> {
        if (bookId.isBlank()) return Result.failure(IllegalArgumentException("Book ID is required."))
        val docRef = booksCol.document(bookId)
        return try {
            requireSignedInUid()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.DELETE))
        }
    }

    override fun observeIssues(schoolCode: String): Flow<List<BookIssueRecord>> =
        issuesCol.whereEqualTo("schoolCode", schoolCode)
            .snapshots()
            .map { snapshot -> snapshot.documents.mapNotNull { BookIssueRecord.fromSnapshot(it) } }
            .catch { error ->
                throw unwrapFailure(error, "library_issues", OperationType.LIST)
            }

    override suspend fun issueBook(record: BookIssueRecord): Result<Unit> {
        val issueId = if (record.id.isBlank()) "iss-${System.currentTimeMillis()}" else record.id
        val issueRef = issuesCol.document(issueId)
        val bookRef = booksCol.document(record.bookId)
        return try {
            val uid = requireSignedInUid()
            db.runTransaction { tx ->
                val bookSnap = tx.get(bookRef)
                if (bookSnap.exists()) {
                    val available = bookSnap.getLong("availableCopies")?.toInt() ?: 0
                    if (available <= 0) {
                        throw IllegalStateException("No available copies remaining for this book.")
                    }
                    tx.update(
                        bookRef,
                        mapOf(
                            "availableCopies" to (available - 1),
                            "updatedBy" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    issueRef,
                    record.copy(id = issueId, status = BookIssueStatus.ISSUED).toFirestoreMap(uid)
                )
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, issueRef.path, OperationType.WRITE))
        }
    }

    override suspend fun returnBook(issueId: String, returnDate: String, finePaid: Boolean): Result<Unit> {
        if (issueId.isBlank()) return Result.failure(IllegalArgumentException("Issue ID is required."))
        val issueRef = issuesCol.document(issueId)
        return try {
            val uid = requireSignedInUid()
            db.runTransaction { tx ->
                val issueSnap = tx.get(issueRef)
                val issue = BookIssueRecord.fromSnapshot(issueSnap)
                    ?: throw IllegalStateException("Book issue record not found.")
                val bookRef = if (issue.bookId.isNotBlank()) booksCol.document(issue.bookId) else null
                val bookSnap = bookRef?.let { tx.get(it) }

                val updatedIssue = issue.copy(
                    returnDate = returnDate,
                    status = BookIssueStatus.RETURNED,
                    finePaid = finePaid,
                    auditLog = "Returned on $returnDate. Fine settled: $finePaid"
                )
                tx.set(issueRef, updatedIssue.toFirestoreMap(uid))

                if (bookRef != null && bookSnap != null && bookSnap.exists()) {
                    val total = bookSnap.getLong("totalCopies")?.toInt() ?: 0
                    val available = bookSnap.getLong("availableCopies")?.toInt() ?: 0
                    tx.update(
                        bookRef,
                        mapOf(
                            "availableCopies" to (available + 1).coerceAtMost(total),
                            "updatedBy" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, issueRef.path, OperationType.UPDATE))
        }
    }

    override fun observeMembers(schoolCode: String): Flow<List<LibraryMember>> =
        membersCol.whereEqualTo("schoolCode", schoolCode)
            .snapshots()
            .map { snapshot -> snapshot.documents.mapNotNull { LibraryMember.fromSnapshot(it) } }
            .catch { error ->
                throw unwrapFailure(error, "library_members", OperationType.LIST)
            }

    override suspend fun saveMember(member: LibraryMember): Result<Unit> {
        val id = if (member.id.isBlank()) membersCol.document().id else member.id
        val docRef = membersCol.document(id)
        return try {
            val uid = requireSignedInUid()
            docRef.set(member.copy(id = id).toFirestoreMap(uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.WRITE))
        }
    }

    override fun observeDashboardSummary(schoolCode: String): Flow<LibraryDashboardSummary> {
        return combine(
            observeBooks(schoolCode),
            observeIssues(schoolCode),
            observeMembers(schoolCode)
        ) { books, issues, members ->
            val totalBooks = books.sumOf { it.totalCopies }
            val availableBooks = books.sumOf { it.availableCopies }
            val issuedBooks = issues.count { it.status == BookIssueStatus.ISSUED }
            val overdueBooks = issues.count { it.status == BookIssueStatus.OVERDUE }
            val pendingReturns = issuedBooks + overdueBooks
            val totalMembers = members.size
            val recentActivities = issues.take(5).map { issue ->
                val book = books.find { it.id == issue.bookId }
                val member = members.find { it.memberId == issue.memberId }
                val bookTitle = if (book != null) trStatic(book.titleBn, book.titleEn.ifBlank { book.titleBn }) else issue.bookTitle
                val memberName = if (member != null) trStatic(member.nameBn, member.nameEn.ifBlank { member.nameBn }) else issue.memberName
                val statusText = trStatic(issue.status.titleBn, issue.status.titleEn)
                "$memberName (${issue.memberId}) - $bookTitle [$statusText]"
            }
            LibraryDashboardSummary(
                totalBooks = totalBooks,
                availableBooks = availableBooks,
                issuedBooks = issuedBooks,
                pendingReturns = pendingReturns,
                overdueBooks = overdueBooks,
                totalMembers = totalMembers,
                recentActivities = recentActivities
            )
        }
    }
}

class UnconfiguredLibraryRepository : LibraryRepository {
    private val books = MutableStateFlow(SeedLibraryData.initialBooks)
    private val issues = MutableStateFlow(SeedLibraryData.initialIssues)
    private val members = MutableStateFlow(SeedLibraryData.initialMembers)

    override fun observeBooks(schoolCode: String): Flow<List<BookItem>> = books.asStateFlow()
    override suspend fun saveBook(book: BookItem): Result<Unit> {
        val id = book.id.ifBlank { "bk-${System.currentTimeMillis()}" }
        val target = book.copy(id = id)
        books.value = books.value.filterNot { it.id == id } + target
        return Result.success(Unit)
    }

    override suspend fun deleteBook(bookId: String): Result<Unit> {
        books.value = books.value.filterNot { it.id == bookId }
        return Result.success(Unit)
    }

    override fun observeIssues(schoolCode: String): Flow<List<BookIssueRecord>> = issues.asStateFlow()
    override suspend fun issueBook(record: BookIssueRecord): Result<Unit> {
        val target = record.copy(id = "iss-${System.currentTimeMillis()}", status = BookIssueStatus.ISSUED)
        issues.value = listOf(target) + issues.value
        return Result.success(Unit)
    }

    override suspend fun returnBook(issueId: String, returnDate: String, finePaid: Boolean): Result<Unit> {
        issues.value = issues.value.map {
            if (it.id == issueId) it.copy(returnDate = returnDate, status = BookIssueStatus.RETURNED, finePaid = finePaid) else it
        }
        return Result.success(Unit)
    }

    override fun observeMembers(schoolCode: String): Flow<List<LibraryMember>> = members.asStateFlow()
    override suspend fun saveMember(member: LibraryMember): Result<Unit> {
        val id = member.id.ifBlank { "mem-${System.currentTimeMillis()}" }
        val target = member.copy(id = id)
        members.value = members.value.filterNot { it.id == id } + target
        return Result.success(Unit)
    }

    override fun observeDashboardSummary(schoolCode: String): Flow<LibraryDashboardSummary> =
        combine(books, issues, members) { b, i, m ->
            LibraryDashboardSummary(
                totalBooks = b.sumOf { it.totalCopies },
                availableBooks = b.sumOf { it.availableCopies },
                issuedBooks = i.count { it.status == BookIssueStatus.ISSUED },
                overdueBooks = i.count { it.status == BookIssueStatus.OVERDUE },
                pendingReturns = i.count { it.status == BookIssueStatus.ISSUED || it.status == BookIssueStatus.OVERDUE },
                totalMembers = m.size,
                recentActivities = emptyList()
            )
        }
}
