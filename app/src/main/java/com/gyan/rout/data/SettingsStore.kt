package com.gyan.rout.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.routDataStore: DataStore<Preferences> by preferencesDataStore(name = "rout_settings")

/** Small settings kept in DataStore Preferences: user name + default model. */
class SettingsStore(context: Context) {

    private val dataStore = context.routDataStore

    companion object {
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_DEFAULT_MODEL = stringPreferencesKey("default_model_id")
        private val KEY_ACTIVE_PAL = stringPreferencesKey("active_pal_id")
    }

    val userName: Flow<String> = dataStore.data.map { it[KEY_USER_NAME] ?: "" }

    val defaultModelId: Flow<String> = dataStore.data.map { it[KEY_DEFAULT_MODEL] ?: "r1-pro" }

    /** Null means "no Pal — plain Rout". Stored as "" for null. */
    val activePalId: Flow<String?> = dataStore.data.map {
        it[KEY_ACTIVE_PAL]?.takeIf { id -> id.isNotEmpty() }
    }

    suspend fun setUserName(name: String) {
        dataStore.edit { it[KEY_USER_NAME] = name.trim() }
    }

    suspend fun setDefaultModelId(modelId: String) {
        dataStore.edit { it[KEY_DEFAULT_MODEL] = modelId }
    }

    suspend fun setActivePalId(palId: String?) {
        dataStore.edit { it[KEY_ACTIVE_PAL] = palId ?: "" }
    }
}
