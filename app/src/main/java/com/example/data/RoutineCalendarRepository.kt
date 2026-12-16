package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AcademicYearRecord
import com.example.model.CalendarEventRecord
import com.example.model.ClassRecord
import com.example.model.RoutineCalendarNotification
import com.example.model.RoutineSlotRecord
import com.example.model.RoutineStatus
import com.example.model.SectionRecord
import com.example.model.StudentRecord
import com.example.model.SubjectRecord
import com.example.model.TeacherRecord
import com.example.model.UdbhashRoutineScheduleConstants
import com.example.ui.theme.trStatic
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface RoutineCalendarRepository {
    fun getRoutinesFlow(includeDrafts: Boolean): Flow<List<RoutineSlotRecord>>
    fun getCalendarEventsFlow(): Flow<List<CalendarEventRecord>>
    fun getNotificationsFlow(viewerRoleName: String, isAdminViewer: Boolean): Flow<List<RoutineCalendarNotification>>

    fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>>
    fun getClassesFlow(): Flow<List<ClassRecord>>
    fun getSectionsFlow(): Flow<List<SectionRecord>>
    fun getSubjectsFlow(): Flow<List<SubjectRecord>>
    fun getTeachersFlow(): Flow<List<TeacherRecord>>
    fun getStudentsFlow(): Flow<List<StudentRecord>>
    fun getStudentsForGuardianFlow(guardianMobile: String): Flow<List<StudentRecord>> = getStudentsFlow()

    suspend fun addRoutineSlot(slot: RoutineSlotRecord): Result<String>
    suspend fun updateRoutineSlot(slot: RoutineSlotRecord): Result<Unit>
    suspend fun deleteRoutineSlot(routineId: String): Result<Unit>
    suspend fun publishRoutineSlots(slotIds: List<String>): Result<Unit>

    suspend fun addCalendarEvent(event: CalendarEventRecord): Result<String>
    suspend fun updateCalendarEvent(event: CalendarEventRecord): Result<Unit>
    suspend fun deleteCalendarEvent(eventId: String): Result<Unit>

    suspend fun createNotificationIfAbsent(notification: RoutineCalendarNotification): Result<Boolean>
}

class FirebaseRoutineCalendarRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : RoutineCalendarRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val routinesCol = db.collection("class_routines")
    private val eventsCol = db.collection("academic_calendar")
    private val notificationsCol = db.collection("routine_notifications")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException(
                trStatic(
                    "সময়সূচি পরিবর্তন করতে অনুগ্রহ করে লগইন করুন।",
                    "Authentication required to modify schedules."
                )
            )

    private fun unwrapFirestoreFailure(error: Throwable, path: String): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
        return firestoreError ?: error
    }

    override fun getRoutinesFlow(includeDrafts: Boolean): Flow<List<RoutineSlotRecord>> {
        val query = if (includeDrafts) {
            routinesCol
        } else {
            routinesCol.whereEqualTo("status", RoutineStatus.PUBLISHED.name)
        }
        return query.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    RoutineSlotRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<RoutineSlotRecord> { UdbhashRoutineScheduleConstants.weekdayOrder(it.weekday) }
                        .thenBy { it.startMinutes }
                        .thenBy { it.periodOrder }
                )
            }
            .catch { error ->
                throw unwrapFirestoreFailure(error, "class_routines")
            }
    }

    override fun getCalendarEventsFlow(): Flow<List<CalendarEventRecord>> =
        eventsCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CalendarEventRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<CalendarEventRecord> { it.eventDateMillis ?: Long.MAX_VALUE }
                        .thenBy { it.eventDate }
                )
            }
            .catch { error ->
                throw unwrapFirestoreFailure(error, "academic_calendar")
            }

    override fun getNotificationsFlow(
        viewerRoleName: String,
        isAdminViewer: Boolean
    ): Flow<List<RoutineCalendarNotification>> {
        val query = if (isAdminViewer) {
            notificationsCol
        } else {
            notificationsCol.whereArrayContains("targetRoles", viewerRoleName.uppercase())
        }
        return query.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    RoutineCalendarNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                throw unwrapFirestoreFailure(error, "routine_notifications")
            }
    }

    override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> =
        db.collection("academic_years").snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AcademicYearRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "academic_years")
                emit(emptyList())
            }

    override fun getClassesFlow(): Flow<List<ClassRecord>> =
        db.collection("classes").snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ClassRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "classes")
                emit(emptyList())
            }

    override fun getSectionsFlow(): Flow<List<SectionRecord>> =
        db.collection("sections").snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SectionRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "sections")
                emit(emptyList())
            }

    override fun getSubjectsFlow(): Flow<List<SubjectRecord>> =
        db.collection("subjects").snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SubjectRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "subjects")
                emit(emptyList())
            }

    override fun getTeachersFlow(): Flow<List<TeacherRecord>> =
        db.collection("teachers").snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TeacherRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "teachers")
                emit(emptyList())
            }

    override fun getStudentsFlow(): Flow<List<StudentRecord>> =
        db.collection("students").snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StudentRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "students")
                emit(emptyList())
            }

    override fun getStudentsForGuardianFlow(guardianMobile: String): Flow<List<StudentRecord>> {
        val cleanMobile = guardianMobile.trim()
        if (cleanMobile.length < 6) return flowOf(emptyList())
        return db.collection("students")
            .whereEqualTo("guardianMobile", cleanMobile)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    StudentRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                unwrapFirestoreFailure(error, "students")
                emit(emptyList())
            }
    }

    override suspend fun addRoutineSlot(slot: RoutineSlotRecord): Result<String> {
        val docRef = if (slot.id.isNotBlank()) {
            routinesCol.document(UdbhashRoutineScheduleConstants.sanitizeFirestoreId(slot.id))
        } else {
            routinesCol.document()
        }
        return try {
            val uid = requireSignedInUid()
            docRef.set(slot.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateRoutineSlot(slot: RoutineSlotRecord): Result<Unit> {
        if (slot.id.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("হালনাগাদের জন্য রুটিন স্লট আইডি আবশ্যক।", "Routine slot ID is required for update.")
                )
            )
        }
        val docRef = routinesCol.document(slot.id)
        return try {
            val uid = requireSignedInUid()
            docRef.update(slot.toUpdateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun deleteRoutineSlot(routineId: String): Result<Unit> {
        if (routineId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("রুটিন স্লট আইডি আবশ্যক।", "Routine slot ID is required.")
                )
            )
        }
        val docRef = routinesCol.document(routineId)
        return try {
            requireSignedInUid()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun publishRoutineSlots(slotIds: List<String>): Result<Unit> {
        if (slotIds.isEmpty()) return Result.success(Unit)
        return try {
            val uid = requireSignedInUid()
            val batch = db.batch()
            for (id in slotIds) {
                if (id.isNotBlank()) {
                    batch.update(
                        routinesCol.document(id),
                        mapOf(
                            "status" to RoutineStatus.PUBLISHED.name,
                            "updatedBy" to uid,
                            "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "class_routines")
            Result.failure(e)
        }
    }

    override suspend fun addCalendarEvent(event: CalendarEventRecord): Result<String> {
        val docRef = if (event.id.isNotBlank()) {
            eventsCol.document(UdbhashRoutineScheduleConstants.sanitizeFirestoreId(event.id))
        } else {
            eventsCol.document()
        }
        return try {
            val uid = requireSignedInUid()
            docRef.set(event.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateCalendarEvent(event: CalendarEventRecord): Result<Unit> {
        if (event.id.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("হালনাগাদের জন্য ইভেন্ট আইডি আবশ্যক।", "Calendar event ID is required for update.")
                )
            )
        }
        val docRef = eventsCol.document(event.id)
        return try {
            requireSignedInUid()
            docRef.update(event.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun deleteCalendarEvent(eventId: String): Result<Unit> {
        if (eventId.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    trStatic("ক্যালেন্ডার ইভেন্ট আইডি আবশ্যক।", "Calendar event ID is required.")
                )
            )
        }
        val docRef = eventsCol.document(eventId)
        return try {
            requireSignedInUid()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun createNotificationIfAbsent(notification: RoutineCalendarNotification): Result<Boolean> {
        val docId = UdbhashRoutineScheduleConstants.sanitizeFirestoreId(notification.dedupeKey)
        val docRef = notificationsCol.document(docId)
        return try {
            val uid = requireSignedInUid()
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(false)
            }
            docRef.set(notification.toCreateMap(uid)).await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }
}
