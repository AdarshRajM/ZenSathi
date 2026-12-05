package com.example.studyzen.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ZenSathi_user_prefs")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_GAMIFICATION_ENABLED = booleanPreferencesKey("gamification_enabled")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    val isGuestMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_GUEST_MODE] ?: false
    }

    val userEmail: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_EMAIL]
    }

    val userName: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_NAME]
    }

    val userRole: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_ROLE]
    }

    val isGamificationEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_GAMIFICATION_ENABLED] ?: true
    }

    suspend fun setGamificationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_GAMIFICATION_ENABLED] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun saveUserSession(email: String, name: String, role: String, isGuest: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = !isGuest
            prefs[KEY_IS_GUEST_MODE] = isGuest
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_NAME] = name
            prefs[KEY_USER_ROLE] = role
        }
    }

    suspend fun clearUserSession() {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs[KEY_IS_GUEST_MODE] = false
            prefs[KEY_USER_EMAIL] = ""
            prefs[KEY_USER_NAME] = ""
            prefs[KEY_USER_ROLE] = ""
        }
    }

    suspend fun resetPreferences() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
