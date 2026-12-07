package com.example.myapplication.data.access.freewindow

import android.content.Context
import com.example.myapplication.BuildConfig

/**
 * Debug-build-only test switches (always off in release). Debug builds normally bypass all gating
 * (DEV_MODE); these let a tester run the real rules with short windows:
 *
 *   adb shell run-as <package> sh -c 'mkdir -p shared_prefs && cat > shared_prefs/fw_debug.xml' <<EOF
 *   <map><boolean name="force" value="true"/><long name="first" value="60"/>
 *   <long name="window" value="120"/><long name="claim" value="5"/></map>
 *   EOF
 *
 * Needs Application context set via [init] (MyApplication.onCreate).
 */
object FreeWindowDebug {
    private var prefs: android.content.SharedPreferences? = null

    fun init(context: Context) {
        if (BuildConfig.DEBUG) prefs = context.getSharedPreferences("fw_debug", Context.MODE_PRIVATE)
    }

    val forceRealRules: Boolean get() = BuildConfig.DEBUG && prefs?.getBoolean("force", false) == true

    /** Prints the stored state + decision for another activity to logcat (tag FWPROBE) at startup. */
    val probe: Boolean get() = BuildConfig.DEBUG && prefs?.getBoolean("probe", false) == true

    /** Module to claim at startup (probe only). */
    val claimModule: String? get() = if (BuildConfig.DEBUG) prefs?.getString("claim_module", null) else null

    fun secondsOverride(key: String): Long? =
        if (BuildConfig.DEBUG) prefs?.getLong(key, -1)?.takeIf { it > 0 } else null
}
