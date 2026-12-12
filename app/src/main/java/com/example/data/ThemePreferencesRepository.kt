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

enum class AppThemeMode(
    val code: String,
    val titleBn: String,
    val titleEn: String,
    val shortBn: String,
    val shortEn: String
) {
    LIGHT(
        code = "light",
        titleBn = "ইন্ডিগো-স্ল্যাট লাইট",
        titleEn = "Indigo-Slate Light",
        shortBn = "লাইট",
        shortEn = "Light"
    ),
    DARK(
        code = "dark",
        titleBn = "সম্পূর্ণ ডার্ক মোড",
        titleEn = "Full Dark Mode",
        shortBn = "ডার্ক",
        shortEn = "Dark"
    );

    companion object {
        fun fromCode(code: String?): AppThemeMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: LIGHT
        }
    }
}

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "udbhash_theme_prefs"
)

interface ThemePreferencesRepository {
    val selectedThemeMode: Flow<AppThemeMode>
    suspend fun setThemeMode(mode: AppThemeMode)
}

class DataStoreThemePreferencesRepository(
    private val context: Context
) : ThemePreferencesRepository {

    override val selectedThemeMode: Flow<AppThemeMode> =
        context.themeDataStore.data.map { preferences ->
            AppThemeMode.fromCode(preferences[KEY_APP_THEME_MODE])
        }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        context.themeDataStore.edit { preferences ->
            preferences[KEY_APP_THEME_MODE] = mode.code
        }
    }

    private companion object {
        val KEY_APP_THEME_MODE = stringPreferencesKey("app_theme_mode_code")
    }
}

class InMemoryThemePreferencesRepository(
    initialMode: AppThemeMode = AppThemeMode.LIGHT
) : ThemePreferencesRepository {
    private val state = MutableStateFlow(initialMode)
    override val selectedThemeMode: Flow<AppThemeMode> = state

    override suspend fun setThemeMode(mode: AppThemeMode) {
        state.value = mode
    }
}
