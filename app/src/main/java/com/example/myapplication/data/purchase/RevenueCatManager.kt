package com.example.myapplication.data.purchase

import android.content.Context
import com.example.myapplication.data.access.AccessManager
import com.example.myapplication.data.access.UserAccessState
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.restorePurchasesWith
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Wraps the RevenueCat SDK.
 *
 * Responsibilities:
 *  - Initialize SDK on app start (anonymous RevenueCat ID — there is no sign-in)
 *  - Keep [AccessManager] in sync with the premium entitlement
 *  - Restore purchases
 */
@Singleton
class RevenueCatManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val accessManager: AccessManager
) {

    companion object {
        private const val REVENUECAT_API_KEY = "goog_DSMibbramxekSjRRSlUGKCoeplf"

        // Must match the Entitlement identifier in RevenueCat Dashboard
        const val ENTITLEMENT_ID = "premium"

        // Phonics-only plan: its own entitlement and offering. The offering must NOT be the current
        // one, and its products must not be attached to the premium entitlement.
        const val PHONICS_ENTITLEMENT_ID = "phonics"
        const val PHONICS_OFFERING_ID = "phonics"
    }

    // ── Initialization ────────────────────────────────────────────────

    /**
     * Call once from MyApplication.onCreate().
     * Sets up the RevenueCat SDK, then keeps the app's Premium state in sync:
     * the listener fires with cached info on launch and again whenever
     * entitlements change (purchase, restore, renewal, expiry).
     */
    fun initialize() {
        val debuggable = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        Purchases.logLevel = if (debuggable) LogLevel.DEBUG else LogLevel.ERROR
        Purchases.configure(
            PurchasesConfiguration.Builder(context, REVENUECAT_API_KEY).build()
        )
        Purchases.sharedInstance.updatedCustomerInfoListener =
            UpdatedCustomerInfoListener { info -> applyCustomerInfo(info) }
        Purchases.sharedInstance.getCustomerInfoWith(
            onError   = { },
            onSuccess = { info -> applyCustomerInfo(info) }
        )
    }

    /** Pushes the entitlement in [info] into [AccessManager]. */
    fun applyCustomerInfo(info: CustomerInfo) {
        accessManager.updateUserState(
            when {
                info.isPremiumActive() -> UserAccessState.Premium
                info.isPhonicsActive() -> UserAccessState.Phonics
                else -> UserAccessState.Free
            }
        )
    }

    // ── Entitlement check ─────────────────────────────────────────────

    /**
     * Returns true if the user has an active premium entitlement.
     * Always fetches fresh from RevenueCat server.
     */
    suspend fun isPremium(): Boolean =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getCustomerInfoWith(
                onError   = { cont.resume(false) },
                onSuccess = { info -> cont.resume(info.isPremiumActive()) }
            )
        }

    /**
     * Returns the full CustomerInfo object for advanced use cases.
     * Returns null if the fetch fails.
     */
    suspend fun getCustomerInfo(): CustomerInfo? =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getCustomerInfoWith(
                onError   = { cont.resume(null) },
                onSuccess = { cont.resume(it) }
            )
        }

    /** True when the user once had the premium entitlement and it has since expired (a winback candidate). */
    suspend fun isLapsedSubscriber(): Boolean {
        val entitlement = getCustomerInfo()?.entitlements?.all?.get(ENTITLEMENT_ID) ?: return false
        return !entitlement.isActive
    }

    // ── Support email ─────────────────────────────────────────────────

    /** The anonymous RevenueCat ID of this customer. Support looks it up in the dashboard to grant a plan. */
    val appUserId: String get() = Purchases.sharedInstance.appUserID

    /** Opens an email to support, pre-filled with the RevenueCat ID. */
    fun openSupportEmail(activityContext: Context) {
        val body = "RevenueCat ID: $appUserId\nApp: Android ${com.example.myapplication.BuildConfig.VERSION_NAME}\n\n" +
            "Please write your message below (keep the lines above):\n\n"
        fun intent() = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
            data = android.net.Uri.parse("mailto:")
            putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("vedaavienglish@gmail.com"))
            putExtra(android.content.Intent.EXTRA_SUBJECT, "Need Help - Vedaavi English")
            putExtra(android.content.Intent.EXTRA_TEXT, body)
        }
        try {
            activityContext.startActivity(intent().setPackage("com.google.android.gm"))   // Gmail directly, no chooser
        } catch (_: Exception) {
            try { activityContext.startActivity(intent()) } catch (_: Exception) { }
        }
    }

    // ── Intro offer eligibility ───────────────────────────────────────

    /**
     * Returns true if the current offering has a free trial on any package.
     * On Android, Google Play enforces user-level eligibility at purchase time —
     * we just check whether the product has a trial offer configured.
     */
    suspend fun isEligibleForIntroOffer(): Boolean =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getOfferingsWith(
                onError = { cont.resume(false) },
                onSuccess = { offerings ->
                    val packages = offerings.current?.availablePackages ?: emptyList()
                    val hasTrial = packages.any { pkg ->
                        pkg.product.defaultOption?.freePhase != null
                    }
                    cont.resume(hasTrial)
                }
            )
        }

    // ── Restore purchases ─────────────────────────────────────────────

    /**
     * Restores purchases tied to the device's Play account (e.g. after a
     * reinstall or on a new device) and updates [AccessManager].
     * Returns true if any entitlement was restored, null if the store could not be asked (offline).
     */
    suspend fun restorePurchases(): Boolean? =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.restorePurchasesWith(
                onError   = { cont.resume(null) },
                onSuccess = { info ->
                    applyCustomerInfo(info)
                    cont.resume(info.isPremiumActive() || info.isPhonicsActive())
                }
            )
        }

    // ── Helper ────────────────────────────────────────────────────────

    private fun CustomerInfo.isPremiumActive(): Boolean =
        entitlements[ENTITLEMENT_ID]?.isActive == true

    private fun CustomerInfo.isPhonicsActive(): Boolean =
        entitlements[PHONICS_ENTITLEMENT_ID]?.isActive == true
}
