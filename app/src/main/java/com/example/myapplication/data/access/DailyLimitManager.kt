package com.example.myapplication.data.access

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dailyLimitDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "daily_limits")

/**
 * Tracks how many FREE_LIMITED activities the user has played today.
 *
 * Storage key (date-scoped, auto-reset each new day):
 *   "global_count_<yyyy-MM-dd>" → Int — total FREE_LIMITED plays today
 *
 * Limit: same for every user, guest or signed-in — sourced from Firebase Remote
 * Config (see AppRemoteConfig, default 3) so it can be tuned without a release.
 * Same activity CAN be replayed (each replay costs 1 slot).
 */

private const val TAG = "DailyLimitManager"

@Singleton
class DailyLimitManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // ── Public API ────────────────────────────────────────────────────

    /** Returns true if the user still has activity slots remaining today. */
    suspend fun hasAttemptsLeft(): Boolean {
        val limit = AppRemoteConfig.dailyActivityLimit
        Log.d(TAG, "hasAttemptsLeft → limit = $limit")
        Log.d(TAG, "hasAttemptsLeft → globalCount = ${globalCount()}")
        return globalCount() < limit
    }

    /** Returns how many activity slots are left today (minimum 0). */
    suspend fun remainingAttempts(): Int {
        return maxOf(0, AppRemoteConfig.dailyActivityLimit - globalCount())
    }

    /** Clears today's count. For testing only. */
    suspend fun clearTodayCount() {
        val countKey = intPreferencesKey("global_count_${today()}")
        context.dailyLimitDataStore.edit { prefs ->
            prefs.remove(countKey)
        }
    }

    /** Wipes the entire DataStore. For dev testing only. */
    suspend fun clearAll() {
        context.dailyLimitDataStore.edit { it.clear() }
    }

    /** Increments the global daily count. Called once per completed FREE_LIMITED session. */
    suspend fun recordModulePlayed(moduleId: String) {
        val countKey = intPreferencesKey("global_count_${today()}")
        context.dailyLimitDataStore.edit { prefs ->
            prefs[countKey] = (prefs[countKey] ?: 0) + 1
        }
    }

    // ── Private helpers ───────────────────────────────────────────────

    private suspend fun globalCount(): Int {
        val key = intPreferencesKey("global_count_${today()}")
        return context.dailyLimitDataStore.data.first()[key] ?: 0
    }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
