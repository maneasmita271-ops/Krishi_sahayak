package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.krushiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "krushi_sahayak_prefs"
)

class PreferencesManager(context: Context) {
    private val dataStore = context.applicationContext.krushiDataStore

    val languageFlow: Flow<AppLanguage> = dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[KEY_LANGUAGE])
    }

    val languageSelectedOnceFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE_CHOSEN] ?: false
    }

    val darkModeFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: false
    }

    val alertsEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_ALERTS_ENABLED] ?: true
    }

    suspend fun setLanguage(language: AppLanguage, markChosen: Boolean = true) {
        dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
            if (markChosen) {
                prefs[KEY_LANGUAGE_CHOSEN] = true
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun setAlertsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ALERTS_ENABLED] = enabled
        }
    }

    private companion object {
        val KEY_LANGUAGE = stringPreferencesKey("preferred_language")
        val KEY_LANGUAGE_CHOSEN = booleanPreferencesKey("language_chosen_once")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
    }
}
