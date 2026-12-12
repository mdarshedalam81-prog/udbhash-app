package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PublicAccountRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "udbhash_auth_prefs"
)

data class RememberedLoginState(
    val rememberMe: Boolean = false,
    val rememberedIdentifier: String = ""
)

data class PendingRegistrationDraft(
    val fullName: String,
    val schoolCode: String,
    val mobileNumber: String,
    val role: PublicAccountRole
)

interface PendingRegistrationDraftStore {
    fun setDraft(draft: PendingRegistrationDraft)
    fun peekDraft(): PendingRegistrationDraft?
    fun consumeDraft(): PendingRegistrationDraft?
    fun clear()
}

open class InMemoryPendingRegistrationDraftStore : PendingRegistrationDraftStore {
    @Volatile
    private var currentDraft: PendingRegistrationDraft? = null

    override fun setDraft(draft: PendingRegistrationDraft) {
        currentDraft = draft
    }

    override fun peekDraft(): PendingRegistrationDraft? = currentDraft

    @Synchronized
    override fun consumeDraft(): PendingRegistrationDraft? {
        val draft = currentDraft
        currentDraft = null
        return draft
    }

    override fun clear() {
        currentDraft = null
    }
}

object SharedPendingRegistrationDraftStore : InMemoryPendingRegistrationDraftStore()

interface AuthPreferencesRepository {
    val rememberedLoginState: Flow<RememberedLoginState>
    suspend fun saveRememberedIdentifier(rememberMe: Boolean, identifier: String)
}

class DataStoreAuthPreferencesRepository(
    private val context: Context
) : AuthPreferencesRepository {

    override val rememberedLoginState: Flow<RememberedLoginState> =
        context.authDataStore.data.map { preferences ->
            val remember = preferences[KEY_REMEMBER_ME] ?: false
            val identifier = if (remember) preferences[KEY_REMEMBERED_IDENTIFIER] ?: "" else ""
            RememberedLoginState(
                rememberMe = remember,
                rememberedIdentifier = identifier
            )
        }

    // Never store passwords locally; only store non-sensitive login identifier when Remember Me is enabled.
    override suspend fun saveRememberedIdentifier(rememberMe: Boolean, identifier: String) {
        context.authDataStore.edit { preferences ->
            preferences[KEY_REMEMBER_ME] = rememberMe
            if (rememberMe && identifier.isNotBlank()) {
                preferences[KEY_REMEMBERED_IDENTIFIER] = identifier.trim()
            } else {
                preferences.remove(KEY_REMEMBERED_IDENTIFIER)
            }
        }
    }

    private companion object {
        val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")
        val KEY_REMEMBERED_IDENTIFIER = stringPreferencesKey("remembered_identifier")
    }
}
