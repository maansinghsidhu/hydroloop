package com.northfield.hydroloop.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.hydroLoopDataStore: DataStore<Preferences> by preferencesDataStore(name = "hydroloop_prefs")

data class UserPreferencesState(
    val activeProjectId: String = "default_nordic_slab",
    val proUnlockedByBilling: Boolean = false,
    val isProPreviewEnabled: Boolean = false,
    val useDynamicColor: Boolean = false,
    val cloudSyncEnabled: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
) {
    val hasProAccess: Boolean
        get() = proUnlockedByBilling || isProPreviewEnabled
}

class AppPreferences(private val context: Context) {

    private object Keys {
        val ACTIVE_PROJECT_ID = stringPreferencesKey("active_project_id")
        val PRO_UNLOCKED_BILLING = booleanPreferencesKey("pro_unlocked_billing")
        val PRO_PREVIEW_ENABLED = booleanPreferencesKey("pro_preview_enabled")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
    }

    val preferencesFlow: Flow<UserPreferencesState> =
        context.hydroLoopDataStore.data.map { prefs ->
            UserPreferencesState(
                activeProjectId = prefs[Keys.ACTIVE_PROJECT_ID] ?: "default_nordic_slab",
                proUnlockedByBilling = prefs[Keys.PRO_UNLOCKED_BILLING] ?: false,
                isProPreviewEnabled = prefs[Keys.PRO_PREVIEW_ENABLED] ?: false,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                cloudSyncEnabled = prefs[Keys.CLOUD_SYNC_ENABLED] ?: false,
                lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L,
            )
        }

    suspend fun getSnapshot(): UserPreferencesState = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveProjectId(projectId: String) = withContext(Dispatchers.IO) {
        context.hydroLoopDataStore.edit { it[Keys.ACTIVE_PROJECT_ID] = projectId }
    }

    suspend fun setProUnlockedByBilling(unlocked: Boolean) = withContext(Dispatchers.IO) {
        context.hydroLoopDataStore.edit { it[Keys.PRO_UNLOCKED_BILLING] = unlocked }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.hydroLoopDataStore.edit { it[Keys.PRO_PREVIEW_ENABLED] = enabled }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.hydroLoopDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.hydroLoopDataStore.edit { it[Keys.CLOUD_SYNC_ENABLED] = enabled }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        context.hydroLoopDataStore.edit { it[Keys.LAST_SYNC_EPOCH_MS] = epochMs }
    }
}
