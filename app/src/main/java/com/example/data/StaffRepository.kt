package com.example.data

import android.content.Context
import com.example.R
import com.example.model.HolidayItem
import com.example.model.OfficialDocument
import com.example.model.SchoolNotice
import com.example.model.StaffAdminMessage
import com.example.model.StaffAssignedDuty
import com.example.model.StaffAttendanceRecord
import com.example.model.StaffLeaveRequest
import com.example.model.StaffSalaryRecord
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface StaffRepository {
    fun observeAttendance(userId: String): Flow<List<StaffAttendanceRecord>>
    suspend fun checkInToday(userId: String, notes: String? = null): Result<Unit>
    suspend fun checkOutToday(userId: String, attendanceId: String): Result<Unit>

    fun observeLeaveRequests(userId: String): Flow<List<StaffLeaveRequest>>
    suspend fun submitLeaveRequest(
        userId: String,
        leaveType: String,
        startDate: String,
        endDate: String,
        daysCount: Long,
        reason: String
    ): Result<Unit>

    fun observeAssignedDuties(userId: String): Flow<List<StaffAssignedDuty>>
    suspend fun updateDutyStatus(userId: String, dutyId: String, status: String): Result<Unit>

    fun observeSalaryRecords(userId: String): Flow<List<StaffSalaryRecord>>

    fun observeAdminMessages(userId: String): Flow<List<StaffAdminMessage>>
    suspend fun sendAdminMessage(
        userId: String,
        senderName: String,
        subject: String,
        message: String,
        category: String
    ): Result<Unit>

    fun observeSchoolNotices(): Flow<List<SchoolNotice>>
    fun observeOfficialDocuments(): Flow<List<OfficialDocument>>
    fun getOfficialHolidays(): List<HolidayItem>
    suspend fun ensureInitialStaffDataSeeded(userId: String, staffName: String): Result<Unit>
}

class FirebaseStaffRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : StaffRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireMatchingUser(userId: String) {
        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException(
                trStatic("ব্যবহারকারী সাইন-ইন করা নেই।", "User not authenticated.")
            )
        check(currentUid == userId) {
            trStatic(
                "অননুমোদিত অ্যাকাউন্ট অ্যাক্সেসের চেষ্টা করা হয়েছে।",
                "Unauthorized cross-user access attempted."
            )
        }
    }

    override fun observeAttendance(userId: String): Flow<List<StaffAttendanceRecord>> {
        val path = "users/$userId/attendance"
        return db.collection("users").document(userId).collection("attendance")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffAttendanceRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.date }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    override suspend fun checkInToday(userId: String, notes: String?): Result<Unit> {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val docId = "att_$todayStr"
        val path = "users/$userId/attendance/$docId"

        return try {
            requireMatchingUser(userId)
            val docRef = db.collection("users").document(userId).collection("attendance").document(docId)
            val payload = StaffAttendanceRecord(
                userId = userId,
                date = todayStr,
                checkInTime = timeStr,
                status = "PRESENT",
                notes = notes
            ).toCreateMap()
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun checkOutToday(userId: String, attendanceId: String): Result<Unit> {
        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val path = "users/$userId/attendance/$attendanceId"

        return try {
            requireMatchingUser(userId)
            val docRef = db.collection("users").document(userId).collection("attendance").document(attendanceId)
            docRef.update(
                mapOf(
                    "checkOutTime" to timeStr,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override fun observeLeaveRequests(userId: String): Flow<List<StaffLeaveRequest>> {
        val path = "users/$userId/leaveRequests"
        return db.collection("users").document(userId).collection("leaveRequests")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffLeaveRequest::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.startDate }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    override suspend fun submitLeaveRequest(
        userId: String,
        leaveType: String,
        startDate: String,
        endDate: String,
        daysCount: Long,
        reason: String
    ): Result<Unit> {
        val path = "users/$userId/leaveRequests"
        return try {
            requireMatchingUser(userId)
            val docRef = db.collection("users").document(userId).collection("leaveRequests").document()
            val payload = StaffLeaveRequest(
                userId = userId,
                leaveType = leaveType,
                startDate = startDate,
                endDate = endDate,
                daysCount = daysCount,
                reason = reason,
                status = "PENDING"
            ).toCreateMap()
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override fun observeAssignedDuties(userId: String): Flow<List<StaffAssignedDuty>> {
        val path = "users/$userId/assignedDuties"
        return db.collection("users").document(userId).collection("assignedDuties")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffAssignedDuty::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.dueDate }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    override suspend fun updateDutyStatus(userId: String, dutyId: String, status: String): Result<Unit> {
        val path = "users/$userId/assignedDuties/$dutyId"
        return try {
            requireMatchingUser(userId)
            val docRef = db.collection("users").document(userId).collection("assignedDuties").document(dutyId)
            docRef.update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override fun observeSalaryRecords(userId: String): Flow<List<StaffSalaryRecord>> {
        val path = "users/$userId/salaryRecords"
        return db.collection("users").document(userId).collection("salaryRecords")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffSalaryRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.month }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    override fun observeAdminMessages(userId: String): Flow<List<StaffAdminMessage>> {
        val path = "users/$userId/adminMessages"
        return db.collection("users").document(userId).collection("adminMessages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StaffAdminMessage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    override suspend fun sendAdminMessage(
        userId: String,
        senderName: String,
        subject: String,
        message: String,
        category: String
    ): Result<Unit> {
        val path = "users/$userId/adminMessages"
        return try {
            requireMatchingUser(userId)
            val docRef = db.collection("users").document(userId).collection("adminMessages").document()
            val payload = StaffAdminMessage(
                userId = userId,
                senderName = senderName,
                subject = subject,
                message = message,
                category = category,
                status = "OPEN"
            ).toCreateMap()
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override fun observeSchoolNotices(): Flow<List<SchoolNotice>> {
        return db.collection("schoolNotices")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SchoolNotice::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "schoolNotices")
                throw error
            }
    }

    override fun observeOfficialDocuments(): Flow<List<OfficialDocument>> {
        return db.collection("officialDocuments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    OfficialDocument::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                handleFirestoreError(firestoreError ?: error, OperationType.LIST, "officialDocuments")
                throw error
            }
    }

    override fun getOfficialHolidays(): List<HolidayItem> = listOf(
        HolidayItem("16 Dec 2026", "মহান বিজয় দিবস", "Victory Day", "১ দিন (সাধারণ ছুটি)", isNational = true),
        HolidayItem("25 Dec 2026", "বড়দিন", "Christmas Day", "১ দিন (ধর্মীয় ছুটি)", isNational = true),
        HolidayItem("01 Jan 2027", "ইংরেজি নববর্ষ", "New Year Day", "১ দিন (বিদ্যালয় ছুটি)"),
        HolidayItem("21 Feb 2027", "শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস", "Language Movement Day", "১ দিন (জাতীয় দিবস)", isNational = true),
        HolidayItem("17 Mar 2027", "জাতির পিতার জন্মবার্ষিকী ও জাতীয় শিশু দিবস", "Children's Day", "১ দিন", isNational = true),
        HolidayItem("26 Mar 2027", "স্বাধীনতা ও জাতীয় দিবস", "Independence Day", "১ দিন (সাধারণ ছুটি)", isNational = true)
    )

    override suspend fun ensureInitialStaffDataSeeded(userId: String, staffName: String): Result<Unit> {
        return try {
            val dutiesRef = db.collection("users").document(userId).collection("assignedDuties")
            val existingDuties = dutiesRef.limit(1).get().await()
            if (existingDuties.isEmpty) {
                val sampleDuties = listOf(
                    StaffAssignedDuty(
                        userId = userId,
                        title = "শিক্ষার্থী ভর্তি নথি যাচাই ও ডিজিটালাইজেশন",
                        description = "নতুন শিক্ষাবর্ষের ভর্তি ফরম ও জন্মনিবন্ধন সনদ যাচাই করে সিস্টেমে এন্ট্রি করুন।",
                        priority = "HIGH",
                        dueDate = "2026-12-15",
                        status = "IN_PROGRESS",
                        assignedBy = "School Admin"
                    ),
                    StaffAssignedDuty(
                        userId = userId,
                        title = "ল্যাব ও আইসিটি সরঞ্জাম মাসিক নিরীক্ষা",
                        description = "কম্পিউটার ল্যাব ও বিজ্ঞান ল্যাবের যন্ত্রপাতি তালিকা মিলিয়ে রিপোর্ট তৈরি করুন।",
                        priority = "MEDIUM",
                        dueDate = "2026-12-20",
                        status = "PENDING",
                        assignedBy = "Vice Principal"
                    ),
                    StaffAssignedDuty(
                        userId = userId,
                        title = "লাইব্রেরি বই ক্যাটালগ ও রেজিস্টার আপডেট",
                        description = "নতুন প্রাপ্ত পাঠ্যপুস্তক ও রেফারেন্স বইগুলোর বারকোড ও ইনভেন্টরি আপডেট করুন।",
                        priority = "LOW",
                        dueDate = "2026-12-22",
                        status = "COMPLETED",
                        assignedBy = "Principal Office"
                    )
                )

                db.runBatch { batch ->
                    sampleDuties.forEach { duty ->
                        val doc = dutiesRef.document()
                        batch.set(doc, duty.toCreateMap())
                    }
                }.await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
