package dev.afdroid.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "afdroid_prefs")

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val store = context.dataStore

    // ── Theme ─────────────────────────────────────────────────────────────────

    val darkTheme: Flow<Boolean> = store.data.map { it[Keys.DARK_THEME] ?: false }
    val useDynamicColor: Flow<Boolean> = store.data.map { it[Keys.DYNAMIC_COLOR] ?: true }

    suspend fun setDarkTheme(enabled: Boolean) = store.edit { it[Keys.DARK_THEME] = enabled }
    suspend fun setDynamicColor(enabled: Boolean) = store.edit { it[Keys.DYNAMIC_COLOR] = enabled }

    // ── Updates ───────────────────────────────────────────────────────────────

    val autoUpdateCheck: Flow<Boolean> = store.data.map { it[Keys.AUTO_UPDATE_CHECK] ?: true }
    val updateCheckInterval: Flow<String> = store.data.map { it[Keys.UPDATE_CHECK_INTERVAL] ?: "daily" }
    val unstableUpdates: Flow<Boolean> = store.data.map { it[Keys.UNSTABLE_UPDATES] ?: false }

    suspend fun setAutoUpdateCheck(enabled: Boolean) = store.edit { it[Keys.AUTO_UPDATE_CHECK] = enabled }
    suspend fun setUpdateCheckInterval(interval: String) = store.edit { it[Keys.UPDATE_CHECK_INTERVAL] = interval }
    suspend fun setUnstableUpdates(enabled: Boolean) = store.edit { it[Keys.UNSTABLE_UPDATES] = enabled }

    // ── Sync ──────────────────────────────────────────────────────────────────

    val lastFullSync: Flow<Long> = store.data.map { it[Keys.LAST_FULL_SYNC] ?: 0L }
    suspend fun setLastFullSync(timestamp: Long) = store.edit { it[Keys.LAST_FULL_SYNC] = timestamp }

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AUTO_UPDATE_CHECK = booleanPreferencesKey("auto_update_check")
        val UPDATE_CHECK_INTERVAL = stringPreferencesKey("update_check_interval")
        val LAST_FULL_SYNC = longPreferencesKey("last_full_sync")
        val UNSTABLE_UPDATES = booleanPreferencesKey("unstable_updates")
    }
}
