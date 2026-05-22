package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    companion object {
        val VAULT_SETUP_COMPLETE = booleanPreferencesKey("vault_setup_complete")
        val VAULT_PASSWORD = stringPreferencesKey("vault_password")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
    }

    val isVaultSetupComplete: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[VAULT_SETUP_COMPLETE] ?: false
    }

    val vaultPassword: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[VAULT_PASSWORD]
    }
    
    val selectedTheme: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_THEME]
    }

    suspend fun setVaultPassword(password: String) {
        context.dataStore.edit { preferences ->
            preferences[VAULT_PASSWORD] = password
            preferences[VAULT_SETUP_COMPLETE] = true
        }
    }
    
    suspend fun setSelectedTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_THEME] = theme
        }
    }
}
