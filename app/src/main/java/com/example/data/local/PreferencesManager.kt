package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "zaytoun_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val ACTIVE_USER_ID = longPreferencesKey("active_user_id")
        val SELECTED_WILAYA_CODE = stringPreferencesKey("selected_wilaya_code")
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE_ENABLED] ?: false
    }

    val activeUserId: Flow<Long?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.ACTIVE_USER_ID]
        if (id != null && id > 0L) id else null
    }

    val selectedWilayaCode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_WILAYA_CODE] ?: "16"
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setActiveUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(Keys.ACTIVE_USER_ID)
            } else {
                prefs[Keys.ACTIVE_USER_ID] = userId
            }
        }
    }

    suspend fun setSelectedWilayaCode(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_WILAYA_CODE] = code
        }
    }
}
