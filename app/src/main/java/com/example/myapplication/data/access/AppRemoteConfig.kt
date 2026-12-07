package com.example.myapplication.data.access

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings

/**
 * Single owner of the app's Firebase Remote Config defaults.
 *
 * `setDefaultsAsync` replaces the WHOLE defaults map rather than merging per key,
 * so every key the app reads from Remote Config (force-update's "android_version"
 * plus the daily free-activity limit) must be registered in this one call — a
 * second independent `setDefaultsAsync` call elsewhere would silently wipe
 * whichever key it doesn't mention. Call [registerDefaults] once, as early as
 * possible (MyApplication.onCreate), before anything reads a Remote Config value.
 */
object AppRemoteConfig {

    const val KEY_ANDROID_VERSION = "android_version"
    const val KEY_DAILY_ACTIVITY_LIMIT = "daily_free_activity_limit"
    const val DEFAULT_DAILY_ACTIVITY_LIMIT = 3L

    const val KEY_NEW_MODEL_ENABLED = "new_access_model_enabled"
    const val KEY_FIRST_WINDOW_HOURS = "free_first_window_hours"
    const val KEY_WINDOW_HOURS = "free_window_hours"
    const val KEY_CLAIM_AFTER_SECONDS = "claim_after_seconds"

    private const val MIN_FETCH_INTERVAL_SECONDS = 3600L

    fun registerDefaults() {
        FirebaseRemoteConfig.getInstance().apply {
            setConfigSettingsAsync(
                remoteConfigSettings {
                    minimumFetchIntervalInSeconds = MIN_FETCH_INTERVAL_SECONDS
                }
            )
            setDefaultsAsync(
                mapOf(
                    KEY_ANDROID_VERSION to 0L,
                    KEY_DAILY_ACTIVITY_LIMIT to DEFAULT_DAILY_ACTIVITY_LIMIT,
                    KEY_NEW_MODEL_ENABLED to true,
                    KEY_FIRST_WINDOW_HOURS to 24L,
                    KEY_WINDOW_HOURS to 24L,
                    KEY_CLAIM_AFTER_SECONDS to 30L,
                )
            )
        }
    }

    /** Same daily free-activity limit for every user, guest or signed-in. */
    val dailyActivityLimit: Int
        get() {
            val value = FirebaseRemoteConfig.getInstance().getLong(KEY_DAILY_ACTIVITY_LIMIT)
            return if (value > 0) value.toInt() else DEFAULT_DAILY_ACTIVITY_LIMIT.toInt()
        }

    /** Kill switch: false falls back to the old "N activities per day" model. */
    val newAccessModelEnabled: Boolean
        get() = FirebaseRemoteConfig.getInstance().getBoolean(KEY_NEW_MODEL_ENABLED)

    fun freeWindowConfig(): com.example.myapplication.data.access.freewindow.FreeWindowConfig {
        val rc = FirebaseRemoteConfig.getInstance()
        fun hours(key: String, default: Long) = rc.getLong(key).takeIf { it > 0 } ?: default
        val dbg = com.example.myapplication.data.access.freewindow.FreeWindowDebug
        return com.example.myapplication.data.access.freewindow.FreeWindowConfig(
            firstWindowSeconds = dbg.secondsOverride("first") ?: (hours(KEY_FIRST_WINDOW_HOURS, 24) * 3600),
            windowSeconds = dbg.secondsOverride("window") ?: (hours(KEY_WINDOW_HOURS, 24) * 3600),
            claimAfterSeconds = dbg.secondsOverride("claim") ?: hours(KEY_CLAIM_AFTER_SECONDS, 30),
        )
    }
}
