package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "fitlife_prefs")

class PreferencesStore(private val context: Context) {
    private val keyLang = stringPreferencesKey("language")
    private val keyTheme = stringPreferencesKey("theme_mode")
    private val keyVoiceCoach = booleanPreferencesKey("voice_coach_enabled")
    private val keyGroceryChecked = stringSetPreferencesKey("grocery_checked")

    val languageFlow: Flow<String> = context.dataStore.data.map { it[keyLang] ?: "fa" }
    val themeModeFlow: Flow<String> = context.dataStore.data.map { it[keyTheme] ?: "dark" }
    val voiceCoachFlow: Flow<Boolean> = context.dataStore.data.map { it[keyVoiceCoach] ?: true }
    val groceryCheckedFlow: Flow<Set<String>> = context.dataStore.data.map { it[keyGroceryChecked] ?: emptySet() }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[keyLang] = if (lang == "en") "en" else "fa" }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[keyTheme] = mode }
    }

    suspend fun setVoiceCoachEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyVoiceCoach] = enabled }
    }

    suspend fun toggleGroceryItem(item: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[keyGroceryChecked]?.toMutableSet() ?: mutableSetOf()
            if (item in current) current.remove(item) else current.add(item)
            prefs[keyGroceryChecked] = current
        }
    }
}
