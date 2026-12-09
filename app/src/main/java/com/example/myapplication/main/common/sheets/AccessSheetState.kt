package com.example.myapplication.main.common.sheets

/**
 * Represents which bottom sheet is currently visible (or none).
 */
sealed class AccessSheetState {

    /** No sheet visible */
    object Hidden : AccessSheetState()

    /** User hit their daily attempt limit for [moduleId]. Only premium removes it. */
    data class DailyLimit(
        val moduleId: String
    ) : AccessSheetState()

    /** Content requires a premium subscription. */
    data class Paywall(val moduleId: String) : AccessSheetState()

    /** Shown immediately after a successful premium purchase. */
    object PremiumCelebration : AccessSheetState()

    /** One-time explainer: first day free, then 1 activity per 24h, or subscribe. Informational only. */
    object FreeDayWelcome : AccessSheetState()
}
