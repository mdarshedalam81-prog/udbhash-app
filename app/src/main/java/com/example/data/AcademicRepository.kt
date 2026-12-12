package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AcademicYearRecord
import com.example.model.ClassRecord
import com.example.model.SectionRecord
import com.example.model.SubjectRecord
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface AcademicRepository {
    fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>>
    fun getClassesFlow(): Flow<List<ClassRecord>>
    fun getSectionsFlow(): Flow<List<SectionRecord>>
    fun getSubjectsFlow(): Flow<List<SubjectRecord>>

    suspend fun addAcademicYear(year: AcademicYearRecord): Result<Unit>
    suspend fun addClass(cls: ClassRecord): Result<Unit>
    suspend fun archiveClass(classId: String): Result<Unit>
    suspend fun addSection(sec: SectionRecord): Result<Unit>
    suspend fun addSubject(subj: SubjectRecord): Result<Unit>
}

class FirebaseAcademicRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : AcademicRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val yearsCol = db.collection("academic_years")
    private val classesCol = db.collection("classes")
    private val sectionsCol = db.collection("sections")
    private val subjectsCol = db.collection("subjects")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to manage academic structure.")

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

    override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> =
        yearsCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AcademicYearRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "academic_years", OperationType.LIST)
            }

    override fun getClassesFlow(): Flow<List<ClassRecord>> =
        classesCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ClassRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "classes", OperationType.LIST)
            }

    override fun getSectionsFlow(): Flow<List<SectionRecord>> =
        sectionsCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SectionRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "sections", OperationType.LIST)
            }

    override fun getSubjectsFlow(): Flow<List<SubjectRecord>> =
        subjectsCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SubjectRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "subjects", OperationType.LIST)
            }

    override suspend fun addAcademicYear(year: AcademicYearRecord): Result<Unit> {
        val docRef = if (year.id.isNotBlank()) yearsCol.document(year.id) else yearsCol.document()
        return try {
            requireSignedInUid()
            docRef.set(year.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.CREATE))
        }
    }

    override suspend fun addClass(cls: ClassRecord): Result<Unit> {
        val docRef = if (cls.id.isNotBlank()) classesCol.document(cls.id) else classesCol.document()
        return try {
            requireSignedInUid()
            docRef.set(cls.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.CREATE))
        }
    }

    override suspend fun archiveClass(classId: String): Result<Unit> {
        if (classId.isBlank()) return Result.failure(IllegalArgumentException("Class ID is required."))
        val docRef = classesCol.document(classId)
        return try {
            requireSignedInUid()
            docRef.update(
                mapOf(
                    "status" to "ARCHIVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.UPDATE))
        }
    }

    override suspend fun addSection(sec: SectionRecord): Result<Unit> {
        val docRef = if (sec.id.isNotBlank()) sectionsCol.document(sec.id) else sectionsCol.document()
        return try {
            requireSignedInUid()
            docRef.set(sec.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.CREATE))
        }
    }

    override suspend fun addSubject(subj: SubjectRecord): Result<Unit> {
        val docRef = if (subj.id.isNotBlank()) subjectsCol.document(subj.id) else subjectsCol.document()
        return try {
            requireSignedInUid()
            docRef.set(subj.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(unwrapFailure(e, docRef.path, OperationType.CREATE))
        }
    }
}

class UnconfiguredAcademicRepository : AcademicRepository {
    private val yearsStore = MutableStateFlow(
        listOf(
            AcademicYearRecord("yr_01", "2026", "01-01-2026", "31-12-2026", true),
            AcademicYearRecord("yr_02", "2025", "01-01-2025", "31-12-2025", false)
        )
    )
    private val classesStore = MutableStateFlow(
        listOf(
            ClassRecord("cls_09", "শ্রেণি ৯", "Secondary", "মোঃ আব্দুল্লাহ আল মামুন", "2026", 120, "ACTIVE"),
            ClassRecord("cls_10", "শ্রেণি ১০", "Secondary", "নাজমুন নাহার", "2026", 135, "ACTIVE")
        )
    )
    private val sectionsStore = MutableStateFlow(
        listOf(
            SectionRecord("sec_09_a", "cls_09", "শাখা ক", "মোঃ আব্দুল্লাহ আল মামুন", "2026"),
            SectionRecord("sec_10_a", "cls_10", "শাখা ক", "ফারহানা ইয়াসমিন", "2026")
        )
    )
    private val subjectsStore = MutableStateFlow(
        listOf(
            SubjectRecord("sub_01", "বাংলা প্রথম পত্র", "Bangla 1st Paper", "BNG-101", true, "শ্রেণি ১০", "রফিকুল ইসলাম"),
            SubjectRecord("sub_03", "সাধারণ গণিত", "General Mathematics", "MTH-101", true, "শ্রেণি ১০", "নাজমুন নাহার")
        )
    )

    override fun getAcademicYearsFlow(): Flow<List<AcademicYearRecord>> = yearsStore.asStateFlow()
    override fun getClassesFlow(): Flow<List<ClassRecord>> = classesStore.asStateFlow()
    override fun getSectionsFlow(): Flow<List<SectionRecord>> = sectionsStore.asStateFlow()
    override fun getSubjectsFlow(): Flow<List<SubjectRecord>> = subjectsStore.asStateFlow()

    override suspend fun addAcademicYear(year: AcademicYearRecord): Result<Unit> {
        yearsStore.value = yearsStore.value + year.copy(id = year.id.ifBlank { "yr_${System.currentTimeMillis()}" })
        return Result.success(Unit)
    }

    override suspend fun addClass(cls: ClassRecord): Result<Unit> {
        classesStore.value = classesStore.value + cls.copy(id = cls.id.ifBlank { "cls_${System.currentTimeMillis()}" })
        return Result.success(Unit)
    }

    override suspend fun archiveClass(classId: String): Result<Unit> {
        classesStore.value = classesStore.value.map { if (it.id == classId) it.copy(status = "ARCHIVED") else it }
        return Result.success(Unit)
    }

    override suspend fun addSection(sec: SectionRecord): Result<Unit> {
        sectionsStore.value = sectionsStore.value + sec.copy(id = sec.id.ifBlank { "sec_${System.currentTimeMillis()}" })
        return Result.success(Unit)
    }

    override suspend fun addSubject(subj: SubjectRecord): Result<Unit> {
        subjectsStore.value = subjectsStore.value + subj.copy(id = subj.id.ifBlank { "sub_${System.currentTimeMillis()}" })
        return Result.success(Unit)
    }
}
