package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

private val Context.voiceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "udbhash_voice_prefs"
)

interface VoicePreferencesRepository {
    val isWelcomeVoiceEnabled: Flow<Boolean>
    suspend fun setWelcomeVoiceEnabled(enabled: Boolean)
}

class DataStoreVoicePreferencesRepository(
    private val context: Context
) : VoicePreferencesRepository {

    override val isWelcomeVoiceEnabled: Flow<Boolean> =
        context.voiceDataStore.data.map { preferences ->
            preferences[KEY_VOICE_WELCOME_ENABLED] ?: true
        }

    override suspend fun setWelcomeVoiceEnabled(enabled: Boolean) {
        context.voiceDataStore.edit { preferences ->
            preferences[KEY_VOICE_WELCOME_ENABLED] = enabled
        }
    }

    private companion object {
        val KEY_VOICE_WELCOME_ENABLED = booleanPreferencesKey("voice_welcome_enabled")
    }
}

class InMemoryVoicePreferencesRepository(
    initialEnabled: Boolean = true
) : VoicePreferencesRepository {
    private val state = MutableStateFlow(initialEnabled)
    override val isWelcomeVoiceEnabled: Flow<Boolean> = state

    override suspend fun setWelcomeVoiceEnabled(enabled: Boolean) {
        state.value = enabled
    }
}
