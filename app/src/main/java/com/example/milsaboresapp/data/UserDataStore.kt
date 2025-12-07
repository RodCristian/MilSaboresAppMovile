package com.example.milsaboresapp.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extensión de Context para DataStore
private val Context.userDataStore by preferencesDataStore(name = "user_prefs")

class UserDataStore(private val context: Context) {

    // Referencia interna al DataStore
    private val dataStore = context.userDataStore

    // Claves
    companion object {
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val USER_TOKEN = stringPreferencesKey("user_token")
        private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    // Flows públicos (ya vienen con valor por defecto, NO null)
    val userName: Flow<String> = dataStore.data.map { prefs ->
        prefs[USER_NAME] ?: ""
    }

    val userEmail: Flow<String> = dataStore.data.map { prefs ->
        prefs[USER_EMAIL] ?: ""
    }

    val userToken: Flow<String> = dataStore.data.map { prefs ->
        prefs[USER_TOKEN] ?: ""
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[IS_LOGGED_IN] ?: false
    }

    // Guardar una sesión al hacer login
    suspend fun saveSession(
        name: String?,
        email: String?,
        token: String?
    ) {
        dataStore.edit { prefs ->
            prefs[USER_NAME] = name ?: ""
            prefs[USER_EMAIL] = email ?: ""
            prefs[USER_TOKEN] = token ?: ""
            prefs[IS_LOGGED_IN] = true
        }
    }

    // Limpiar todo al cerrar sesión
    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs[USER_NAME] = ""
            prefs[USER_EMAIL] = ""
            prefs[USER_TOKEN] = ""
            prefs[IS_LOGGED_IN] = false
        }
    }
}
