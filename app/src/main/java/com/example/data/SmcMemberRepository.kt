package com.example.data

import android.content.Context
import com.example.R
import com.example.model.SmcMemberRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface SmcMemberRepository {
    fun getSmcMembersFlow(): Flow<List<SmcMemberRecord>>
    suspend fun addSmcMember(member: SmcMemberRecord): Result<Unit>
    suspend fun updateSmcMember(member: SmcMemberRecord): Result<Unit>
    suspend fun deleteSmcMember(memberId: String): Result<Unit>
    suspend fun updateSmcMemberPhoto(memberId: String, photoUrl: String?): Result<Unit>
}

class FirebaseSmcMemberRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : SmcMemberRepository {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val collection = db.collection("smc_members")

    private fun requireSignedInUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Authentication required to manage SMC members.")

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

    override fun getSmcMembersFlow(): Flow<List<SmcMemberRecord>> =
        collection
            .orderBy("memberCode", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SmcMemberRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                throw unwrapFailure(error, "smc_members", OperationType.LIST)
            }

    override suspend fun addSmcMember(member: SmcMemberRecord): Result<Unit> {
        val docRef = if (member.id.isNotBlank()) {
            collection.document(member.id)
        } else {
            collection.document()
        }
        return try {
            requireSignedInUid()
            docRef.set(member.copy(id = docRef.id).toCreateMap()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.CREATE)
            Result.failure(root)
        }
    }

    override suspend fun updateSmcMember(member: SmcMemberRecord): Result<Unit> {
        if (member.id.isBlank()) {
            return Result.failure(IllegalArgumentException("SMC Member document ID is required for update."))
        }
        val docRef = collection.document(member.id)
        return try {
            requireSignedInUid()
            docRef.set(member.toUpdateMap(member.createdAt)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }

    override suspend fun deleteSmcMember(memberId: String): Result<Unit> {
        if (memberId.isBlank()) {
            return Result.failure(IllegalArgumentException("SMC Member ID is required."))
        }
        val docRef = collection.document(memberId)
        return try {
            requireSignedInUid()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.DELETE)
            Result.failure(root)
        }
    }

    override suspend fun updateSmcMemberPhoto(memberId: String, photoUrl: String?): Result<Unit> {
        if (memberId.isBlank()) {
            return Result.failure(IllegalArgumentException("SMC Member ID is required."))
        }
        val docRef = collection.document(memberId)
        return try {
            requireSignedInUid()
            docRef.update(
                mapOf(
                    "photoUrl" to (photoUrl ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            val root = unwrapFailure(e, docRef.path, OperationType.UPDATE)
            Result.failure(root)
        }
    }
}

class InMemorySmcMemberRepository(
    initial: List<SmcMemberRecord> = listOf(
        SmcMemberRecord(
            id = "smc_01",
            memberCode = "SMC-2026-001",
            fullName = "আলহাজ্ব আবুল কালাম আজাদ",
            designation = "সভাপতি",
            committeeCategory = "EXECUTIVE",
            mobileNumber = "01711223344",
            termPeriod = "২০২৫ - ২০২৭",
            occupationOrDetails = "বিশিষ্ট সমাজসেবক ও শিক্ষানুরাগী",
            memberStatus = "ACTIVE"
        )
    )
) : SmcMemberRepository {
    private val store = MutableStateFlow(initial)

    override fun getSmcMembersFlow(): Flow<List<SmcMemberRecord>> = store.asStateFlow()

    override suspend fun addSmcMember(member: SmcMemberRecord): Result<Unit> {
        val docId = member.id.ifBlank { "smc_${System.currentTimeMillis()}" }
        store.value = store.value + member.copy(id = docId)
        return Result.success(Unit)
    }

    override suspend fun updateSmcMember(member: SmcMemberRecord): Result<Unit> {
        store.value = store.value.map { if (it.id == member.id) member else it }
        return Result.success(Unit)
    }

    override suspend fun deleteSmcMember(memberId: String): Result<Unit> {
        store.value = store.value.filterNot { it.id == memberId }
        return Result.success(Unit)
    }

    override suspend fun updateSmcMemberPhoto(memberId: String, photoUrl: String?): Result<Unit> {
        store.value = store.value.map { if (it.id == memberId) it.copy(photoUrl = photoUrl) else it }
        return Result.success(Unit)
    }
}
