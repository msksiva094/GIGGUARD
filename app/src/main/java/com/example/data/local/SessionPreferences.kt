package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "gigguard_session_prefs")

data class SessionState(
    val isAuthenticated: Boolean = false,
    val isDemoMode: Boolean = true,
    val languageCode: String = "en",
    val accountEmail: String = "arun.demo@gigguard.local"
)

class SessionPreferences(private val context: Context) {

    private object Keys {
        val IS_AUTHENTICATED = booleanPreferencesKey("is_authenticated")
        val IS_DEMO_MODE = booleanPreferencesKey("is_demo_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val ACCOUNT_EMAIL = stringPreferencesKey("account_email")
    }

    val sessionState: Flow<SessionState> = context.sessionDataStore.data.map { prefs ->
        SessionState(
            isAuthenticated = prefs[Keys.IS_AUTHENTICATED] ?: false,
            isDemoMode = prefs[Keys.IS_DEMO_MODE] ?: true,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            accountEmail = prefs[Keys.ACCOUNT_EMAIL] ?: "arun.demo@gigguard.local"
        )
    }

    suspend fun setAuthenticated(
        authenticated: Boolean,
        isDemoMode: Boolean,
        accountEmail: String = "arun.demo@gigguard.local"
    ) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.IS_AUTHENTICATED] = authenticated
            prefs[Keys.IS_DEMO_MODE] = isDemoMode
            prefs[Keys.ACCOUNT_EMAIL] = accountEmail
        }
    }

    suspend fun setLanguage(code: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = code
        }
    }

    suspend fun signOut() {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.IS_AUTHENTICATED] = false
        }
    }
}
