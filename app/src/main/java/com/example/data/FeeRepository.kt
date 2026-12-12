package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ClassFeeSummary
import com.example.model.FeeAnalyticsSummary
import com.example.model.FeeCategory
import com.example.model.FeeFrequency
import com.example.model.FeeHeadStructure
import com.example.model.FeeInvoice
import com.example.model.FeeReminder
import com.example.model.FeeWaiver
import com.example.model.InvoiceItem
import com.example.model.PaymentMethod
import com.example.model.PaymentStatus
import com.example.model.PaymentTransaction
import com.example.model.StudentRecord
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface FeeRepository {
    fun observeFeeStructures(schoolCode: String): Flow<List<FeeHeadStructure>>
    suspend fun saveFeeStructure(structure: FeeHeadStructure): Result<Unit>
    suspend fun deleteFeeStructure(id: String): Result<Unit>

    fun observeInvoices(
        schoolCode: String,
        academicYear: String = "2026",
        className: String? = null,
        monthKey: String? = null
    ): Flow<List<FeeInvoice>>

    fun observeStudentInvoices(studentId: String): Flow<List<FeeInvoice>>
    fun observeGuardianInvoices(guardianMobile: String): Flow<List<FeeInvoice>>

    suspend fun generateInvoicesForClass(
        schoolCode: String,
        academicYear: String,
        className: String,
        sectionName: String,
        monthKey: String,
        monthNameBn: String,
        dueDate: String
    ): Result<Int>

    suspend fun recordPayment(transaction: PaymentTransaction): Result<PaymentTransaction>

    fun observeTransactions(
        schoolCode: String,
        invoiceId: String? = null,
        studentId: String? = null
    ): Flow<List<PaymentTransaction>>

    fun observeStudentTransactions(studentId: String): Flow<List<PaymentTransaction>>
    fun observeGuardianTransactions(guardianMobile: String): Flow<List<PaymentTransaction>>

    fun observeWaivers(schoolCode: String): Flow<List<FeeWaiver>>
    suspend fun saveWaiver(waiver: FeeWaiver): Result<Unit>
    suspend fun deleteWaiver(waiverId: String): Result<Unit>

    suspend fun sendFeeReminder(reminder: FeeReminder): Result<Unit>
    fun observeReminders(schoolCode: String): Flow<List<FeeReminder>>

    fun observeAnalyticsSummary(schoolCode: String, academicYear: String): Flow<FeeAnalyticsSummary>
}

fun computeFeeAnalyticsSummary(invoices: List<FeeInvoice>): FeeAnalyticsSummary {
    val totalExpected = invoices.sumOf { it.totalPayable }
    val totalCollected = invoices.sumOf { it.paidAmount }
    val totalOutstanding = invoices.sumOf { it.dueAmount }
    val totalWaivers = invoices.sumOf { it.totalWaiverDiscount }
    val totalLateFine = invoices.sumOf { it.totalLateFine }
    val rate = if (totalExpected > 0) (totalCollected / totalExpected) * 100.0 else 0.0

    val headMap = mutableMapOf<String, Double>()
    invoices.forEach { inv ->
        inv.items.forEach { item ->
            val prev = headMap[item.headNameBn] ?: 0.0
            headMap[item.headNameBn] = prev + item.netPayable
        }
    }

    val classSummary = invoices.groupBy { it.className }.map { (className, list) ->
        val billed = list.sumOf { it.totalPayable }
        val coll = list.sumOf { it.paidAmount }
        val due = list.sumOf { it.dueAmount }
        val cRate = if (billed > 0) (coll / billed) * 100.0 else 0.0
        ClassFeeSummary(
            className = className,
            totalStudents = list.map { it.studentId }.distinct().size,
            totalBilled = billed,
            totalCollected = coll,
            totalDue = due,
            collectionRate = cRate
        )
    }.sortedByDescending { it.totalBilled }

    return FeeAnalyticsSummary(
        totalExpected = totalExpected,
        totalCollected = totalCollected,
        totalOutstandingDue = totalOutstanding,
        totalWaiversGranted = totalWaivers,
        totalLateFinesCollected = totalLateFine,
        collectionPercentage = rate,
        totalInvoicesCount = invoices.size,
        paidInvoicesCount = invoices.count { it.status == PaymentStatus.PAID },
        partialInvoicesCount = invoices.count { it.status == PaymentStatus.PARTIAL },
        overdueInvoicesCount = invoices.count { it.isOverdue },
        headWiseCollection = headMap,
        classWiseSummary = classSummary
    )
}

class FirebaseFeeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : FeeRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val structuresCol = db.collection("feeStructures")
    private val invoicesCol = db.collection("feeInvoices")
    private val transactionsCol = db.collection("feeTransactions")
    private val waiversCol = db.collection("feeWaivers")
    private val remindersCol = db.collection("feeReminders")
    private val studentsCol = db.collection("students")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to manage fee records.")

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

    override fun observeFeeStructures(schoolCode: String): Flow<List<FeeHeadStructure>> =
        structuresCol
            .whereEqualTo("schoolCode", schoolCode.trim())
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { FeeHeadStructure.fromSnapshot(it) }
                    .sortedByDescending { it.updatedAt }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeStructures", OperationType.LIST)
            }

    override suspend fun saveFeeStructure(structure: FeeHeadStructure): Result<Unit> {
        val targetId = structure.id.ifBlank { "FEE-HEAD-${UUID.randomUUID().toString().take(8).uppercase()}" }
        val docRef = structuresCol.document(targetId)
        val finalStructure = structure.copy(id = targetId, updatedAt = System.currentTimeMillis())
        return try {
            val uid = requireSignedInUid()
            docRef.set(finalStructure.toFirestoreMap(uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.WRITE))
        }
    }

    override suspend fun deleteFeeStructure(id: String): Result<Unit> {
        if (id.isBlank()) return Result.failure(IllegalArgumentException("Fee structure ID is required."))
        val docRef = structuresCol.document(id)
        return try {
            requireSignedInUid()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.DELETE))
        }
    }

    override fun observeInvoices(
        schoolCode: String,
        academicYear: String,
        className: String?,
        monthKey: String?
    ): Flow<List<FeeInvoice>> =
        invoicesCol
            .whereEqualTo("schoolCode", schoolCode.trim())
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { FeeInvoice.fromSnapshot(it) }
                    .filter { invoice ->
                        (academicYear.isEmpty() || invoice.academicYear == academicYear) &&
                            (className.isNullOrBlank() || className == "ALL" || invoice.className == className) &&
                            (monthKey.isNullOrBlank() || invoice.monthKey == monthKey)
                    }
                    .sortedByDescending { it.createdAt }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeInvoices", OperationType.LIST)
            }

    override fun observeStudentInvoices(studentId: String): Flow<List<FeeInvoice>> {
        val cleanId = studentId.trim()
        if (cleanId.isBlank()) return flowOf(emptyList())
        return invoicesCol
            .whereEqualTo("studentId", cleanId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { FeeInvoice.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeInvoices", OperationType.LIST)
            }
    }

    override fun observeGuardianInvoices(guardianMobile: String): Flow<List<FeeInvoice>> {
        val cleanMobile = guardianMobile.trim()
        if (cleanMobile.isBlank()) return flowOf(emptyList())
        return invoicesCol
            .whereEqualTo("guardianMobile", cleanMobile)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { FeeInvoice.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeInvoices", OperationType.LIST)
            }
    }

    override suspend fun generateInvoicesForClass(
        schoolCode: String,
        academicYear: String,
        className: String,
        sectionName: String,
        monthKey: String,
        monthNameBn: String,
        dueDate: String
    ): Result<Int> {
        return try {
            val uid = requireSignedInUid()
            val cleanSchoolCode = schoolCode.trim()

            val structureDocs = structuresCol
                .whereEqualTo("schoolCode", cleanSchoolCode)
                .get()
                .await()
            val applicableHeads = structureDocs.documents
                .mapNotNull { FeeHeadStructure.fromSnapshot(it) }
                .filter { head ->
                    head.isActive &&
                        (academicYear.isBlank() || head.academicYear == academicYear) &&
                        (head.className == "ALL" || head.className == className) &&
                        (head.sectionName == "ALL" || head.sectionName == sectionName)
                }

            if (applicableHeads.isEmpty()) {
                return Result.failure(
                    Exception(
                        trStatic(
                            "কোনো ফি কাঠামো নির্ধারিত নেই। অনুগ্রহ করে প্রথমে ফি কাঠামো যোগ করুন।",
                            "No fee structure configured. Please add a fee structure first."
                        )
                    )
                )
            }

            val studentSnapshots = studentsCol.get().await()
            val students = studentSnapshots.toObjects(
                StudentRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).filter { s ->
                s.status.uppercase() != "ARCHIVED" &&
                    (className == "ALL" || s.className == className) &&
                    (sectionName == "ALL" || s.section == sectionName)
            }

            if (students.isEmpty()) {
                return Result.failure(
                    Exception(
                        trStatic(
                            "নির্বাচিত শ্রেণিতে কোনো সক্রিয় শিক্ষার্থী পাওয়া যায়নি।",
                            "No active students found in the selected class."
                        )
                    )
                )
            }

            val existingIds = invoicesCol
                .whereEqualTo("schoolCode", cleanSchoolCode)
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()

            val activeWaivers = waiversCol
                .whereEqualTo("schoolCode", cleanSchoolCode)
                .get()
                .await()
                .documents
                .mapNotNull { FeeWaiver.fromSnapshot(it) }
                .filter { it.isActive }

            val nowStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
            val generated = mutableListOf<FeeInvoice>()

            for (student in students) {
                val cleanStudentId = student.studentId.ifBlank { student.id }
                val invoiceId = "INV-${academicYear}-${monthKey.takeLast(2)}-${cleanStudentId.takeLast(4)}"
                if (invoiceId in existingIds) continue

                val studentWaivers = activeWaivers.filter { it.studentId == cleanStudentId }

                val items = applicableHeads.map { head ->
                    var discount = 0.0
                    studentWaivers.forEach { waiver ->
                        if (waiver.applicableCategory == null || waiver.applicableCategory == head.category) {
                            if (waiver.waiverType == "PERCENTAGE") {
                                discount += (head.amount * waiver.waiverValue) / 100.0
                            } else {
                                discount += waiver.waiverValue
                            }
                        }
                    }
                    discount = discount.coerceAtMost(head.amount)
                    val net = (head.amount - discount).coerceAtLeast(0.0)

                    InvoiceItem(
                        headId = head.id,
                        headNameBn = head.headNameBn,
                        headNameEn = head.headNameEn,
                        category = head.category,
                        amount = head.amount,
                        waiverDiscount = discount,
                        fineAmount = 0.0,
                        netPayable = net
                    )
                }

                val subTotal = items.sumOf { it.amount }
                val totalDiscount = items.sumOf { it.waiverDiscount }
                val netPayable = (subTotal - totalDiscount).coerceAtLeast(0.0)

                generated.add(
                    FeeInvoice(
                        invoiceId = invoiceId,
                        schoolCode = cleanSchoolCode,
                        academicYear = academicYear,
                        monthYear = monthNameBn,
                        monthKey = monthKey,
                        studentId = cleanStudentId,
                        studentName = student.fullName,
                        studentRoll = student.rollNumber,
                        className = student.className,
                        sectionName = student.section,
                        guardianName = student.guardianName,
                        guardianMobile = student.guardianMobile,
                        items = items,
                        subTotal = subTotal,
                        totalWaiverDiscount = totalDiscount,
                        totalLateFine = 0.0,
                        previousArrears = 0.0,
                        totalPayable = netPayable,
                        paidAmount = 0.0,
                        dueAmount = netPayable,
                        status = if (netPayable == 0.0) PaymentStatus.WAIVED else PaymentStatus.UNPAID,
                        issueDate = nowStr,
                        dueDate = dueDate,
                        receiptIds = emptyList()
                    )
                )
            }

            if (generated.isNotEmpty()) {
                val batch = db.batch()
                for (inv in generated) {
                    batch.set(invoicesCol.document(inv.invoiceId), inv.toFirestoreMap(uid))
                }
                batch.commit().await()
            }

            Result.success(generated.size)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, "feeInvoices", OperationType.CREATE))
        }
    }

    override suspend fun recordPayment(transaction: PaymentTransaction): Result<PaymentTransaction> {
        if (transaction.invoiceId.isBlank()) {
            return Result.failure(IllegalArgumentException(trStatic("ইনভয়েস আইডি পাওয়া যায়নি।", "Invoice ID missing.")))
        }
        if (transaction.amountPaid <= 0.0) {
            return Result.failure(IllegalArgumentException(trStatic("সঠিক পরিমাণ লিখুন।", "Please enter a valid payment amount.")))
        }

        val receiptNo = transaction.receiptNumber.ifBlank {
            "UDB-REC-2026-${UUID.randomUUID().toString().take(6).uppercase()}"
        }
        val invoiceRef = invoicesCol.document(transaction.invoiceId)
        val txRef = transactionsCol.document(receiptNo)

        return try {
            val uid = requireSignedInUid()
            val verifiedTx = db.runTransaction { tx ->
                val invSnap = tx.get(invoiceRef)
                val invoice = FeeInvoice.fromSnapshot(invSnap)
                    ?: throw IllegalStateException(trStatic("ইনভয়েস পাওয়া যায়নি।", "Invoice not found."))

                val newPaidTotal = invoice.paidAmount + transaction.amountPaid
                val newDue = (invoice.totalPayable - newPaidTotal).coerceAtLeast(0.0)
                val newStatus = when {
                    newDue <= 0.0 -> PaymentStatus.PAID
                    newPaidTotal > 0.0 -> PaymentStatus.PARTIAL
                    else -> PaymentStatus.UNPAID
                }
                val updatedReceiptIds = invoice.receiptIds + receiptNo

                tx.update(
                    invoiceRef,
                    mapOf(
                        "paidAmount" to newPaidTotal,
                        "dueAmount" to newDue,
                        "status" to newStatus.name,
                        "lastPaymentDate" to transaction.formattedDate,
                        "receiptIds" to updatedReceiptIds,
                        "updatedAt" to System.currentTimeMillis(),
                        "updatedBy" to uid,
                        "serverUpdatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val finalTx = transaction.copy(
                    receiptNumber = receiptNo,
                    schoolCode = transaction.schoolCode.ifBlank { invoice.schoolCode },
                    academicYear = transaction.academicYear.ifBlank { invoice.academicYear },
                    studentId = transaction.studentId.ifBlank { invoice.studentId },
                    studentName = transaction.studentName.ifBlank { invoice.studentName },
                    guardianMobile = transaction.guardianMobile.ifBlank { invoice.guardianMobile },
                    remainingDueAfterPayment = newDue,
                    isVerified = true
                )
                tx.set(txRef, finalTx.toCreateMap(uid))
                finalTx
            }.await()

            Result.success(verifiedTx)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, invoiceRef.path, OperationType.UPDATE))
        }
    }

    override fun observeTransactions(
        schoolCode: String,
        invoiceId: String?,
        studentId: String?
    ): Flow<List<PaymentTransaction>> =
        transactionsCol
            .whereEqualTo("schoolCode", schoolCode.trim())
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { PaymentTransaction.fromSnapshot(it) }
                    .filter { tx ->
                        (invoiceId.isNullOrBlank() || tx.invoiceId == invoiceId) &&
                            (studentId.isNullOrBlank() || tx.studentId == studentId)
                    }
                    .sortedByDescending { it.paymentTimestamp }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeTransactions", OperationType.LIST)
            }

    override fun observeStudentTransactions(studentId: String): Flow<List<PaymentTransaction>> {
        val cleanId = studentId.trim()
        if (cleanId.isBlank()) return flowOf(emptyList())
        return transactionsCol
            .whereEqualTo("studentId", cleanId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { PaymentTransaction.fromSnapshot(it) }
                    .sortedByDescending { it.paymentTimestamp }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeTransactions", OperationType.LIST)
            }
    }

    override fun observeGuardianTransactions(guardianMobile: String): Flow<List<PaymentTransaction>> {
        val cleanMobile = guardianMobile.trim()
        if (cleanMobile.isBlank()) return flowOf(emptyList())
        return transactionsCol
            .whereEqualTo("guardianMobile", cleanMobile)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { PaymentTransaction.fromSnapshot(it) }
                    .sortedByDescending { it.paymentTimestamp }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeTransactions", OperationType.LIST)
            }
    }

    override fun observeWaivers(schoolCode: String): Flow<List<FeeWaiver>> =
        waiversCol
            .whereEqualTo("schoolCode", schoolCode.trim())
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { FeeWaiver.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeWaivers", OperationType.LIST)
            }

    override suspend fun saveWaiver(waiver: FeeWaiver): Result<Unit> {
        val targetId = waiver.waiverId.ifBlank { "WAIVER-${UUID.randomUUID().toString().take(8).uppercase()}" }
        val docRef = waiversCol.document(targetId)
        val finalWaiver = waiver.copy(waiverId = targetId)
        return try {
            val uid = requireSignedInUid()
            docRef.set(finalWaiver.toFirestoreMap(uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.WRITE))
        }
    }

    override suspend fun deleteWaiver(waiverId: String): Result<Unit> {
        if (waiverId.isBlank()) return Result.failure(IllegalArgumentException("Waiver ID is required."))
        val docRef = waiversCol.document(waiverId)
        return try {
            requireSignedInUid()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.DELETE))
        }
    }

    override suspend fun sendFeeReminder(reminder: FeeReminder): Result<Unit> {
        val targetId = reminder.id.ifBlank { "REM-${UUID.randomUUID().toString().take(8).uppercase()}" }
        val docRef = remindersCol.document(targetId)
        val finalReminder = reminder.copy(id = targetId, sentAt = System.currentTimeMillis())
        return try {
            val uid = requireSignedInUid()
            docRef.set(finalReminder.toFirestoreMap(uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.CREATE))
        }
    }

    override fun observeReminders(schoolCode: String): Flow<List<FeeReminder>> =
        remindersCol
            .whereEqualTo("schoolCode", schoolCode.trim())
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { FeeReminder.fromSnapshot(it) }
                    .sortedByDescending { it.sentAt }
            }
            .catch { error ->
                throw unwrapFailure(error, "feeReminders", OperationType.LIST)
            }

    override fun observeAnalyticsSummary(schoolCode: String, academicYear: String): Flow<FeeAnalyticsSummary> =
        observeInvoices(schoolCode, academicYear).map { computeFeeAnalyticsSummary(it) }
}

/**
 * Pure in-memory repository for unit/Robolectric testing and non-Firebase builds.
 */
class UnconfiguredFeeRepository : FeeRepository {
    private val structures = MutableStateFlow(SeedFeeData.initialFeeStructures)
    private val invoices = MutableStateFlow(SeedFeeData.initialInvoices)
    private val transactions = MutableStateFlow(SeedFeeData.initialTransactions)
    private val waivers = MutableStateFlow(SeedFeeData.initialWaivers)
    private val reminders = MutableStateFlow(SeedFeeData.initialReminders)

    override fun observeFeeStructures(schoolCode: String): Flow<List<FeeHeadStructure>> =
        structures.asStateFlow()

    override suspend fun saveFeeStructure(structure: FeeHeadStructure): Result<Unit> {
        val targetId = structure.id.ifBlank { UUID.randomUUID().toString() }
        val finalStructure = structure.copy(id = targetId, updatedAt = System.currentTimeMillis())
        val current = structures.value.toMutableList()
        val index = current.indexOfFirst { it.id == targetId }
        if (index >= 0) current[index] = finalStructure else current.add(0, finalStructure)
        structures.value = current
        return Result.success(Unit)
    }

    override suspend fun deleteFeeStructure(id: String): Result<Unit> {
        structures.value = structures.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override fun observeInvoices(
        schoolCode: String,
        academicYear: String,
        className: String?,
        monthKey: String?
    ): Flow<List<FeeInvoice>> = invoices.map { list ->
        list.filter { invoice ->
            (invoice.schoolCode.isEmpty() || invoice.schoolCode == schoolCode) &&
                (academicYear.isEmpty() || invoice.academicYear == academicYear) &&
                (className.isNullOrBlank() || className == "ALL" || invoice.className == className) &&
                (monthKey.isNullOrBlank() || invoice.monthKey == monthKey)
        }
    }

    override fun observeStudentInvoices(studentId: String): Flow<List<FeeInvoice>> =
        invoices.map { list -> list.filter { it.studentId == studentId } }

    override fun observeGuardianInvoices(guardianMobile: String): Flow<List<FeeInvoice>> =
        invoices.map { list ->
            list.filter {
                it.guardianMobile.contains(guardianMobile.takeLast(8)) ||
                    guardianMobile.contains(it.guardianMobile.takeLast(8))
            }
        }

    override suspend fun generateInvoicesForClass(
        schoolCode: String,
        academicYear: String,
        className: String,
        sectionName: String,
        monthKey: String,
        monthNameBn: String,
        dueDate: String
    ): Result<Int> {
        val applicableHeads = structures.value.filter { head ->
            head.isActive &&
                (head.className == "ALL" || head.className == className) &&
                (head.sectionName == "ALL" || head.sectionName == sectionName)
        }
        if (applicableHeads.isEmpty()) {
            return Result.failure(
                Exception(
                    trStatic(
                        "কোনো ফি কাঠামো নির্ধারিত নেই। অনুগ্রহ করে প্রথমে ফি কাঠামো যোগ করুন।",
                        "No fee structure configured. Please add a fee structure first."
                    )
                )
            )
        }

        val students = SeedFeeData.sampleStudents.filter { s ->
            (className == "ALL" || s.className == className) &&
                (sectionName == "ALL" || s.section == sectionName)
        }

        val nowStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        val generated = mutableListOf<FeeInvoice>()

        for (student in students) {
            val invoiceId = "INV-${academicYear}-${monthKey.takeLast(2)}-${student.studentId.takeLast(4)}"
            if (invoices.value.any { it.invoiceId == invoiceId }) continue

            val studentWaivers = waivers.value.filter { it.isActive && it.studentId == student.studentId }
            val items = applicableHeads.map { head ->
                var discount = 0.0
                studentWaivers.forEach { waiver ->
                    if (waiver.applicableCategory == null || waiver.applicableCategory == head.category) {
                        discount += if (waiver.waiverType == "PERCENTAGE") {
                            (head.amount * waiver.waiverValue) / 100.0
                        } else {
                            waiver.waiverValue
                        }
                    }
                }
                discount = discount.coerceAtMost(head.amount)
                val net = (head.amount - discount).coerceAtLeast(0.0)
                InvoiceItem(
                    headId = head.id,
                    headNameBn = head.headNameBn,
                    headNameEn = head.headNameEn,
                    category = head.category,
                    amount = head.amount,
                    waiverDiscount = discount,
                    fineAmount = 0.0,
                    netPayable = net
                )
            }

            val subTotal = items.sumOf { it.amount }
            val totalDiscount = items.sumOf { it.waiverDiscount }
            val netPayable = (subTotal - totalDiscount).coerceAtLeast(0.0)

            generated.add(
                FeeInvoice(
                    invoiceId = invoiceId,
                    schoolCode = schoolCode,
                    academicYear = academicYear,
                    monthYear = monthNameBn,
                    monthKey = monthKey,
                    studentId = student.studentId,
                    studentName = student.name,
                    studentRoll = student.roll,
                    className = student.className,
                    sectionName = student.section,
                    guardianName = student.guardianName,
                    guardianMobile = student.guardianMobile,
                    items = items,
                    subTotal = subTotal,
                    totalWaiverDiscount = totalDiscount,
                    totalLateFine = 0.0,
                    previousArrears = 0.0,
                    totalPayable = netPayable,
                    paidAmount = 0.0,
                    dueAmount = netPayable,
                    status = if (netPayable == 0.0) PaymentStatus.WAIVED else PaymentStatus.UNPAID,
                    issueDate = nowStr,
                    dueDate = dueDate,
                    receiptIds = emptyList()
                )
            )
        }

        if (generated.isNotEmpty()) {
            val updated = invoices.value.toMutableList()
            updated.addAll(0, generated)
            invoices.value = updated
        }

        return Result.success(generated.size)
    }

    override suspend fun recordPayment(transaction: PaymentTransaction): Result<PaymentTransaction> {
        val invoiceList = invoices.value.toMutableList()
        val invIndex = invoiceList.indexOfFirst { it.invoiceId == transaction.invoiceId }
        if (invIndex < 0) {
            return Result.failure(Exception(trStatic("ইনভয়েস পাওয়া যায়নি।", "Invoice not found.")))
        }

        val invoice = invoiceList[invIndex]
        val newPaidTotal = invoice.paidAmount + transaction.amountPaid
        val newDue = (invoice.totalPayable - newPaidTotal).coerceAtLeast(0.0)
        val newStatus = when {
            newDue <= 0.0 -> PaymentStatus.PAID
            newPaidTotal > 0.0 -> PaymentStatus.PARTIAL
            else -> PaymentStatus.UNPAID
        }

        invoiceList[invIndex] = invoice.copy(
            paidAmount = newPaidTotal,
            dueAmount = newDue,
            status = newStatus,
            lastPaymentDate = transaction.formattedDate,
            receiptIds = invoice.receiptIds + transaction.receiptNumber,
            updatedAt = System.currentTimeMillis()
        )
        invoices.value = invoiceList

        val verifiedTx = transaction.copy(remainingDueAfterPayment = newDue, isVerified = true)
        transactions.value = listOf(verifiedTx) + transactions.value
        return Result.success(verifiedTx)
    }

    override fun observeTransactions(
        schoolCode: String,
        invoiceId: String?,
        studentId: String?
    ): Flow<List<PaymentTransaction>> = transactions.map { list ->
        list.filter { tx ->
            (invoiceId.isNullOrBlank() || tx.invoiceId == invoiceId) &&
                (studentId.isNullOrBlank() || tx.studentId == studentId)
        }
    }

    override fun observeStudentTransactions(studentId: String): Flow<List<PaymentTransaction>> =
        transactions.map { list -> list.filter { it.studentId == studentId } }

    override fun observeGuardianTransactions(guardianMobile: String): Flow<List<PaymentTransaction>> =
        transactions.map { list ->
            list.filter {
                it.guardianMobile.contains(guardianMobile.takeLast(8)) ||
                    guardianMobile.contains(it.guardianMobile.takeLast(8))
            }
        }

    override fun observeWaivers(schoolCode: String): Flow<List<FeeWaiver>> = waivers.asStateFlow()

    override suspend fun saveWaiver(waiver: FeeWaiver): Result<Unit> {
        val id = waiver.waiverId.ifBlank { UUID.randomUUID().toString() }
        val target = waiver.copy(waiverId = id)
        val current = waivers.value.toMutableList()
        val index = current.indexOfFirst { it.waiverId == id }
        if (index >= 0) current[index] = target else current.add(0, target)
        waivers.value = current
        return Result.success(Unit)
    }

    override suspend fun deleteWaiver(waiverId: String): Result<Unit> {
        waivers.value = waivers.value.filterNot { it.waiverId == waiverId }
        return Result.success(Unit)
    }

    override suspend fun sendFeeReminder(reminder: FeeReminder): Result<Unit> {
        val id = reminder.id.ifBlank { UUID.randomUUID().toString() }
        reminders.value = listOf(reminder.copy(id = id, sentAt = System.currentTimeMillis())) + reminders.value
        return Result.success(Unit)
    }

    override fun observeReminders(schoolCode: String): Flow<List<FeeReminder>> = reminders.asStateFlow()

    override fun observeAnalyticsSummary(schoolCode: String, academicYear: String): Flow<FeeAnalyticsSummary> =
        invoices.map { computeFeeAnalyticsSummary(it) }
}

/**
 * Seed data powering offline demo and real testing scenarios.
 */
object SeedFeeData {
    data class SimpleStudent(
        val studentId: String,
        val name: String,
        val roll: Int,
        val className: String,
        val section: String,
        val guardianName: String,
        val guardianMobile: String
    )

    val sampleStudents = listOf(
        SimpleStudent("STU-2026-0042", "আরিয়ান আহমেদ", 4, "নবম শ্রেণি", "শাখা ক", "মোঃ রফিকুল আহমেদ", "01712345678"),
        SimpleStudent("STU-2026-0012", "আফরিন আহমেদ", 12, "ষষ্ঠ শ্রেণি", "শাখা খ", "মোঃ রফিকুল আহমেদ", "01712345678"),
        SimpleStudent("STU-2026-0089", "তানভীর হাসান", 1, "দশম শ্রেণি", "শাখা ক", "আবুল হোসেন", "01823456789"),
        SimpleStudent("STU-2026-0056", "সাদিয়া জাহান", 3, "নবম শ্রেণি", "শাখা ক", "জাহাঙ্গীর আলম", "01934567890"),
        SimpleStudent("STU-2026-0071", "নাবিল মাহমুদ", 7, "অষ্টম শ্রেণি", "শাখা ক", "মাহমুদুল হাসান", "01545678901"),
        SimpleStudent("STU-2026-0099", "নুসরাত ফাতেমা", 2, "সপ্তম শ্রেণি", "শাখা ক", "আব্দুল কাদের", "01656789012")
    )

    val initialFeeStructures = listOf(
        FeeHeadStructure(
            id = "FEE-HEAD-01",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "নবম শ্রেণি",
            sectionName = "ALL",
            category = FeeCategory.TUITION,
            headNameBn = "মাসিক বেতন (টিউশন ফি) - নবম শ্রেণি",
            headNameEn = "Monthly Tuition - Class 9",
            amount = 2200.0,
            frequency = FeeFrequency.MONTHLY,
            dueDayOfMonth = 10,
            lateFineDaily = 10.0,
            lateFineGraceDays = 5,
            isMandatory = true
        ),
        FeeHeadStructure(
            id = "FEE-HEAD-02",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "দশম শ্রেণি",
            sectionName = "ALL",
            category = FeeCategory.TUITION,
            headNameBn = "মাসিক বেতন (টিউশন ফি) - দশম শ্রেণি",
            headNameEn = "Monthly Tuition - Class 10",
            amount = 2500.0,
            frequency = FeeFrequency.MONTHLY,
            dueDayOfMonth = 10,
            lateFineDaily = 10.0,
            lateFineGraceDays = 5,
            isMandatory = true
        ),
        FeeHeadStructure(
            id = "FEE-HEAD-03",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "ষষ্ঠ শ্রেণি",
            sectionName = "ALL",
            category = FeeCategory.TUITION,
            headNameBn = "মাসিক বেতন (টিউশন ফি) - ষষ্ঠ শ্রেণি",
            headNameEn = "Monthly Tuition - Class 6",
            amount = 1800.0,
            frequency = FeeFrequency.MONTHLY,
            dueDayOfMonth = 10,
            lateFineDaily = 10.0,
            lateFineGraceDays = 5,
            isMandatory = true
        ),
        FeeHeadStructure(
            id = "FEE-HEAD-04",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "ALL",
            sectionName = "ALL",
            category = FeeCategory.EXAMINATION,
            headNameBn = "অর্ধবার্ষিক পরীক্ষা ফি ২০২৬",
            headNameEn = "Half-Yearly Exam Fee 2026",
            amount = 800.0,
            frequency = FeeFrequency.TERM_WISE,
            dueDayOfMonth = 20,
            lateFineDaily = 15.0,
            lateFineGraceDays = 3,
            isMandatory = true
        ),
        FeeHeadStructure(
            id = "FEE-HEAD-05",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "ALL",
            sectionName = "ALL",
            category = FeeCategory.LABORATORY,
            headNameBn = "বিজ্ঞানাগার ও কম্পিউটার ল্যাব ফি",
            headNameEn = "Science & Computer Lab Fee",
            amount = 300.0,
            frequency = FeeFrequency.MONTHLY,
            dueDayOfMonth = 10,
            lateFineDaily = 5.0,
            lateFineGraceDays = 5,
            isMandatory = false
        ),
        FeeHeadStructure(
            id = "FEE-HEAD-06",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "ALL",
            sectionName = "ALL",
            category = FeeCategory.SESSION_CHARGE,
            headNameBn = "বার্ষিক সেশন চার্জ ২০২৬",
            headNameEn = "Annual Session Charge 2026",
            amount = 3500.0,
            frequency = FeeFrequency.YEARLY,
            dueDayOfMonth = 31,
            lateFineDaily = 20.0,
            lateFineGraceDays = 10,
            isMandatory = true
        ),
        FeeHeadStructure(
            id = "FEE-HEAD-07",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            className = "ALL",
            sectionName = "ALL",
            category = FeeCategory.LIBRARY,
            headNameBn = "ডিজিটাল লাইব্রেরি ও পাঠাগার ফি",
            headNameEn = "Digital Library Fee",
            amount = 150.0,
            frequency = FeeFrequency.MONTHLY,
            dueDayOfMonth = 10,
            lateFineDaily = 5.0,
            lateFineGraceDays = 5,
            isMandatory = false
        )
    )

    val initialWaivers = listOf(
        FeeWaiver(
            waiverId = "WAIVER-001",
            schoolCode = "SCH-DHK-001",
            studentId = "STU-2026-0089",
            studentName = "তানভীর হাসান",
            className = "দশম শ্রেণি",
            sectionName = "শাখা ক",
            titleBn = "মেধাভিত্তিক বিশেষ পূর্ণ বৃত্তি (১০০%)",
            titleEn = "Merit Scholarship (100%)",
            waiverType = "PERCENTAGE",
            waiverValue = 100.0,
            applicableCategory = FeeCategory.TUITION,
            approvedBy = trStatic("প্রধান শিক্ষক", "Headmaster"),
            reason = trStatic(
                "বার্ষিক পরীক্ষায় প্রথম স্থান অধিকার করায় একাডেমিক বোর্ড কর্তৃক অনুমোদিত।",
                "Approved by Academic Board for achieving 1st position in Annual Exam."
            )
        ),
        FeeWaiver(
            waiverId = "WAIVER-002",
            schoolCode = "SCH-DHK-001",
            studentId = "STU-2026-0042",
            studentName = "আরিয়ান আহমেদ",
            className = "নবম শ্রেণি",
            sectionName = "শাখা ক",
            titleBn = "সহোদর ছাড় (২০%)",
            titleEn = "Sibling Concession (20%)",
            waiverType = "PERCENTAGE",
            waiverValue = 20.0,
            applicableCategory = FeeCategory.TUITION,
            approvedBy = trStatic("অধ্যক্ষ", "Principal"),
            reason = trStatic(
                "একই অভিভাবকের দুই সন্তান একই প্রতিষ্ঠানে অধ্যয়নরত থাকায় ছাড়।",
                "Sibling discount as two children of the same guardian study at the school."
            )
        )
    )

    val initialInvoices = listOf(
        FeeInvoice(
            invoiceId = "INV-2026-06-0042",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            monthYear = "জুন ২০২৬",
            monthKey = "2026-06",
            studentId = "STU-2026-0042",
            studentName = "আরিয়ান আহমেদ",
            studentRoll = 4,
            className = "নবম শ্রেণি",
            sectionName = "শাখা ক",
            guardianName = "মোঃ রফিকুল আহমেদ",
            guardianMobile = "01712345678",
            items = listOf(
                InvoiceItem("FEE-HEAD-01", "মাসিক বেতন (টিউশন ফি)", "Monthly Tuition", FeeCategory.TUITION, 2200.0, 440.0, 0.0, 1760.0),
                InvoiceItem("FEE-HEAD-05", "বিজ্ঞানাগার ও কম্পিউটার ল্যাব ফি", "Lab Fee", FeeCategory.LABORATORY, 300.0, 0.0, 0.0, 300.0),
                InvoiceItem("FEE-HEAD-07", "ডিজিটাল লাইব্রেরি ফি", "Library Fee", FeeCategory.LIBRARY, 150.0, 0.0, 0.0, 150.0)
            ),
            subTotal = 2650.0,
            totalWaiverDiscount = 440.0,
            totalLateFine = 0.0,
            previousArrears = 0.0,
            totalPayable = 2210.0,
            paidAmount = 2210.0,
            dueAmount = 0.0,
            status = PaymentStatus.PAID,
            issueDate = "01-06-2026",
            dueDate = "15-06-2026",
            lastPaymentDate = "08-06-2026",
            receiptIds = listOf("UDB-REC-2026-9812")
        ),
        FeeInvoice(
            invoiceId = "INV-2026-06-0012",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            monthYear = "জুন ২০২৬",
            monthKey = "2026-06",
            studentId = "STU-2026-0012",
            studentName = "আফরিন আহমেদ",
            studentRoll = 12,
            className = "ষষ্ঠ শ্রেণি",
            sectionName = "শাখা খ",
            guardianName = "মোঃ রফিকুল আহমেদ",
            guardianMobile = "01712345678",
            items = listOf(
                InvoiceItem("FEE-HEAD-03", "মাসিক বেতন (টিউশন ফি)", "Monthly Tuition", FeeCategory.TUITION, 1800.0, 0.0, 0.0, 1800.0),
                InvoiceItem("FEE-HEAD-05", "কম্পিউটার ল্যাব ফি", "Lab Fee", FeeCategory.LABORATORY, 200.0, 0.0, 0.0, 200.0)
            ),
            subTotal = 2000.0,
            totalWaiverDiscount = 0.0,
            totalLateFine = 0.0,
            previousArrears = 0.0,
            totalPayable = 2000.0,
            paidAmount = 1000.0,
            dueAmount = 1000.0,
            status = PaymentStatus.PARTIAL,
            issueDate = "01-06-2026",
            dueDate = "15-06-2026",
            lastPaymentDate = "10-06-2026",
            receiptIds = listOf("UDB-REC-2026-9825")
        ),
        FeeInvoice(
            invoiceId = "INV-2026-06-0056",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            monthYear = "জুন ২০২৬",
            monthKey = "2026-06",
            studentId = "STU-2026-0056",
            studentName = "সাদিয়া জাহান",
            studentRoll = 3,
            className = "নবম শ্রেণি",
            sectionName = "শাখা ক",
            guardianName = "জাহাঙ্গীর আলম",
            guardianMobile = "01934567890",
            items = listOf(
                InvoiceItem("FEE-HEAD-01", "মাসিক বেতন (টিউশন ফি)", "Monthly Tuition", FeeCategory.TUITION, 2200.0, 0.0, 0.0, 2200.0),
                InvoiceItem("FEE-HEAD-05", "বিজ্ঞানাগার ল্যাব ফি", "Lab Fee", FeeCategory.LABORATORY, 300.0, 0.0, 0.0, 300.0)
            ),
            subTotal = 2500.0,
            totalWaiverDiscount = 0.0,
            totalLateFine = 100.0,
            previousArrears = 0.0,
            totalPayable = 2600.0,
            paidAmount = 0.0,
            dueAmount = 2600.0,
            status = PaymentStatus.OVERDUE,
            issueDate = "01-05-2026",
            dueDate = "15-05-2026",
            receiptIds = emptyList()
        ),
        FeeInvoice(
            invoiceId = "INV-2026-06-0071",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            monthYear = "জুন ২০২৬",
            monthKey = "2026-06",
            studentId = "STU-2026-0071",
            studentName = "নাবিল মাহমুদ",
            studentRoll = 7,
            className = "অষ্টম শ্রেণি",
            sectionName = "শাখা ক",
            guardianName = "মাহমুদুল হাসান",
            guardianMobile = "01545678901",
            items = listOf(
                InvoiceItem("FEE-HEAD-01", "মাসিক বেতন (টিউশন ফি)", "Monthly Tuition", FeeCategory.TUITION, 2000.0, 0.0, 0.0, 2000.0)
            ),
            subTotal = 2000.0,
            totalWaiverDiscount = 0.0,
            totalLateFine = 0.0,
            previousArrears = 0.0,
            totalPayable = 2000.0,
            paidAmount = 0.0,
            dueAmount = 2000.0,
            status = PaymentStatus.UNPAID,
            issueDate = "01-06-2026",
            dueDate = "20-06-2026",
            receiptIds = emptyList()
        ),
        FeeInvoice(
            invoiceId = "INV-2026-06-0089",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            monthYear = "জুন ২০২৬",
            monthKey = "2026-06",
            studentId = "STU-2026-0089",
            studentName = "তানভীর হাসান",
            studentRoll = 1,
            className = "দশম শ্রেণি",
            sectionName = "শাখা ক",
            guardianName = "আবুল হোসেন",
            guardianMobile = "01823456789",
            items = listOf(
                InvoiceItem("FEE-HEAD-02", "মাসিক বেতন (টিউশন ফি)", "Monthly Tuition", FeeCategory.TUITION, 2500.0, 2500.0, 0.0, 0.0),
                InvoiceItem("FEE-HEAD-05", "বিজ্ঞানাগার ল্যাব ফি", "Lab Fee", FeeCategory.LABORATORY, 300.0, 0.0, 0.0, 300.0)
            ),
            subTotal = 2800.0,
            totalWaiverDiscount = 2500.0,
            totalLateFine = 0.0,
            previousArrears = 0.0,
            totalPayable = 300.0,
            paidAmount = 300.0,
            dueAmount = 0.0,
            status = PaymentStatus.PAID,
            issueDate = "01-06-2026",
            dueDate = "15-06-2026",
            lastPaymentDate = "05-06-2026",
            receiptIds = listOf("UDB-REC-2026-9799")
        )
    )

    val initialTransactions = listOf(
        PaymentTransaction(
            receiptNumber = "UDB-REC-2026-9812",
            invoiceId = "INV-2026-06-0042",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            studentId = "STU-2026-0042",
            studentName = "আরিয়ান আহমেদ",
            studentRoll = 4,
            className = "নবম শ্রেণি",
            sectionName = "শাখা ক",
            guardianMobile = "01712345678",
            amountPaid = 2210.0,
            paymentMethod = PaymentMethod.BKASH,
            transactionId = "9K4M82PQX",
            senderPhoneNumber = "01712345678",
            collectedBy = "bKash Online Payment Gateway",
            paymentTimestamp = 1750000000000L,
            formattedDate = "08-06-2026, 11:24 AM",
            remainingDueAfterPayment = 0.0,
            remarks = "জুন ২০২৬ পূর্ণ বেতন ও লাইব্রেরি ফি পরিশোধ।"
        ),
        PaymentTransaction(
            receiptNumber = "UDB-REC-2026-9825",
            invoiceId = "INV-2026-06-0012",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            studentId = "STU-2026-0012",
            studentName = "আফরিন আহমেদ",
            studentRoll = 12,
            className = "ষষ্ঠ শ্রেণি",
            sectionName = "শাখা খ",
            guardianMobile = "01712345678",
            amountPaid = 1000.0,
            paymentMethod = PaymentMethod.NAGAD,
            transactionId = "NGD8823194B",
            senderPhoneNumber = "01712345678",
            collectedBy = "Nagad Direct Gateway",
            paymentTimestamp = 1750100000000L,
            formattedDate = "10-06-2026, 03:15 PM",
            remainingDueAfterPayment = 1000.0,
            remarks = "আংশিক পেমেন্ট (১ম কিস্তি)"
        ),
        PaymentTransaction(
            receiptNumber = "UDB-REC-2026-9799",
            invoiceId = "INV-2026-06-0089",
            schoolCode = "SCH-DHK-001",
            academicYear = "2026",
            studentId = "STU-2026-0089",
            studentName = "তানভীর হাসান",
            studentRoll = 1,
            className = "দশম শ্রেণি",
            sectionName = "শাখা ক",
            guardianMobile = "01823456789",
            amountPaid = 300.0,
            paymentMethod = PaymentMethod.CASH_COUNTER,
            transactionId = "CASH-CNTR-0912",
            collectedBy = "মোঃ রফিকুল ইসলাম (হিসাবরক্ষক)",
            paymentTimestamp = 1749800000000L,
            formattedDate = "05-06-2026, 10:05 AM",
            remainingDueAfterPayment = 0.0,
            remarks = "ল্যাব ফি নগদ জমা গ্রহণ করা হলো।"
        )
    )

    val initialReminders = listOf(
        FeeReminder(
            id = "REM-001",
            schoolCode = "SCH-DHK-001",
            targetClass = "নবম শ্রেণি",
            targetSection = "ALL",
            title = "জুন মাসের বেতন জমার জরুরি তাগিদ",
            message = "সম্মানিত অভিভাবক, আগামী ১৫ই জুনের মধ্যে আপনার সন্তানের চলতি মাসের বকেয়া টিউশন ফি পরিশোধ করার জন্য বিনীত অনুরোধ করা হচ্ছে। বিলম্বে জমা দিলে নির্ধারিত হারে বিলম্ব ফি যুক্ত হতে পারে।",
            dueDate = "15-06-2026",
            sentAt = System.currentTimeMillis() - 86400000L * 3,
            senderName = "হিসাব বিভাগ (Accounts Department)",
            recipientsCount = 38
        )
    )
}
