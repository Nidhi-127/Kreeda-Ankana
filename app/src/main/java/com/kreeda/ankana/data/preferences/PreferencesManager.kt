package com.kreeda.ankana.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kreeda.ankana.data.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kreeda_prefs")

class PreferencesManager(private val context: Context) {
    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("language")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val HERITAGE_BADGE_KEY = booleanPreferencesKey("heritage_badge_earned")
        val PROFILE_SETUP_DONE = booleanPreferencesKey("profile_setup_done")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_ADMIN = booleanPreferencesKey("is_admin")
    }

    val language: Flow<Language> = context.dataStore.data.map { prefs ->
        val langStr = prefs[LANGUAGE_KEY] ?: Language.ENGLISH.name
        Language.valueOf(langStr)
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_DARK_THEME] ?: false
    }

    val heritageBadgeEarned: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HERITAGE_BADGE_KEY] ?: false
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_LOGGED_IN] ?: false
    }

    val isAdmin: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_ADMIN] ?: false
    }

    suspend fun setLanguage(language: Language) {
        context.dataStore.edit { prefs ->
            prefs[LANGUAGE_KEY] = language.name
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_DARK_THEME] = isDark
        }
    }

    suspend fun setHeritageBadgeEarned(earned: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[HERITAGE_BADGE_KEY] = earned
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_LOGGED_IN] = loggedIn
        }
    }

    suspend fun setAdmin(admin: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_ADMIN] = admin
        }
    }
}
