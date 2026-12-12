package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

enum class AppLanguage(
    val code: String,
    val shortBadge: String,
    val nativeTitle: String,
    val englishTitle: String
) {
    BENGALI(
        code = "bn",
        shortBadge = "বাংলা",
        nativeTitle = "বাংলা",
        englishTitle = "Bengali"
    ),
    ENGLISH(
        code = "en",
        shortBadge = "EN",
        nativeTitle = "English",
        englishTitle = "English"
    );

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BENGALI
        }
    }
}

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "udbhash_language_prefs"
)

interface LanguagePreferencesRepository {
    val selectedLanguage: Flow<AppLanguage>
    suspend fun setLanguage(language: AppLanguage)
}

class DataStoreLanguagePreferencesRepository(
    private val context: Context
) : LanguagePreferencesRepository {

    override val selectedLanguage: Flow<AppLanguage> =
        context.languageDataStore.data.map { preferences ->
            AppLanguage.fromCode(preferences[KEY_APP_LANGUAGE])
        }

    override suspend fun setLanguage(language: AppLanguage) {
        context.languageDataStore.edit { preferences ->
            preferences[KEY_APP_LANGUAGE] = language.code
        }
    }

    private companion object {
        val KEY_APP_LANGUAGE = stringPreferencesKey("app_language_code")
    }
}

class InMemoryLanguagePreferencesRepository(
    initialLanguage: AppLanguage = AppLanguage.BENGALI
) : LanguagePreferencesRepository {
    private val state = MutableStateFlow(initialLanguage)
    override val selectedLanguage: Flow<AppLanguage> = state

    override suspend fun setLanguage(language: AppLanguage) {
        state.value = language
    }
}
