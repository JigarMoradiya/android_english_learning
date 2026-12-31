package com.example.myapplication.data.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Thin wrapper over Firebase Analytics for the purchase funnel.
 *
 * Events carry only app-level facts (which module, which plan, which screen) - never anything
 * about the child. Call [init] once from MyApplication.onCreate().
 *
 * Funnel, in order:
 *   limit_reached / locked_tap / upgrade_card_tap / trial_tile_tap   (a reason to upgrade appeared)
 *   -> parental_gate_passed                                          (a grown-up is looking)
 *   -> paywall_view                                                  (plans shown)
 *   -> purchase_start -> purchase_success | purchase_cancel | purchase_error
 */
object Analytics {

    private var fa: FirebaseAnalytics? = null

    fun init(context: Context) {
        fa = FirebaseAnalytics.getInstance(context.applicationContext)
    }

    /** Lets Firebase A/B results be sliced by which daily limit this user had. */
    fun setDailyLimitProperty(limit: Int) {
        fa?.setUserProperty("daily_limit", limit.toString())
    }

    fun log(name: String, vararg params: Pair<String, String>) {
        val bundle = Bundle()
        params.forEach { (k, v) -> bundle.putString(k, v.take(100)) }
        fa?.logEvent(name, bundle)
    }

    object Event {
        const val LIMIT_REACHED = "limit_reached"
        const val LOCKED_TAP = "locked_tap"
        const val UPGRADE_CARD_TAP = "upgrade_card_tap"
        const val TRIAL_TILE_TAP = "trial_tile_tap"
        const val PARENTAL_GATE_PASSED = "parental_gate_passed"
        const val PAYWALL_VIEW = "paywall_view"
        const val PURCHASE_START = "purchase_start"
        const val PURCHASE_SUCCESS = "purchase_success"
        const val PURCHASE_CANCEL = "purchase_cancel"
        const val PURCHASE_ERROR = "purchase_error"
        const val WINBACK_SHOWN = "winback_shown"
        const val PRICES_FAILED = "prices_failed"
        const val RESTORE_RESULT = "restore_result"
    }
}
