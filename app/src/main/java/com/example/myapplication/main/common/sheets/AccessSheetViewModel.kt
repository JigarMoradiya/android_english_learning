package com.example.myapplication.main.common.sheets

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.access.AccessManager
import com.example.myapplication.data.access.AccessResult
import com.example.myapplication.data.access.DailyLimitManager
import com.example.myapplication.data.access.ReviewManager
import com.example.myapplication.data.access.UserAccessState
import com.example.myapplication.data.analytics.Analytics
import com.example.myapplication.data.analytics.Analytics.Event
import com.example.myapplication.data.purchase.PurchaseManager
import com.example.myapplication.data.purchase.RevenueCatManager
import com.example.myapplication.utilities.pref.AppPreferencesHelper
import com.google.gson.Gson
import com.revenuecat.purchases.Package
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.myapplication.data.access.freewindow.FreeWindowManager
import javax.inject.Inject

private const val TAG = "AccessSheetVM"

/** Optional RevenueCat offering shown to people whose subscription lapsed. Create it in the dashboard to switch winback on. */
private const val WINBACK_OFFERING_ID = "winback"

@HiltViewModel
class AccessSheetViewModel @Inject constructor(
    private val accessManager: AccessManager,
    private val purchaseManager: PurchaseManager,
    private val reviewManager: ReviewManager,
    private val revenueCatManager: RevenueCatManager,
    private val appPrefs: AppPreferencesHelper,
    private val dailyLimitManager: DailyLimitManager,
) : ViewModel() {

    // ── User access state (observable by UI) ─────────────────────────
    val userState: StateFlow<UserAccessState> = accessManager.userState

    /** Exposed so screens can hide lock badges while DEV_MODE bypasses gating. */
    val isDevMode: Boolean get() = accessManager.isDevMode

    /** True when no lock badges should show: dev bypass, or the new model where nothing is locked. */
    val locksHidden: Boolean get() = accessManager.isDevMode || accessManager.usesFreeWindow

    /** True while the new "free day, then one activity a day" model applies to this user. */
    val usesFreeWindow: Boolean get() = accessManager.usesFreeWindow
    fun freeDayRemainingSeconds(): Long = accessManager.freeDayRemainingSeconds()
    fun secondsUntilNextFree(): Long = accessManager.secondsUntilNextFree()
    fun claimedModuleId(): String? = accessManager.claimedModuleId()

    /** Where the parent opened the plans from; sent with the purchase funnel events. */
    private var paywallSource = "unknown"

    /**
     * Gate for an age-map tile. Tiles that open a picker page (see ModuleID.PICKER_TILES) are not blocked
     * here under the new model; the popup comes at the pick, via [checkPick].
     */
    suspend fun checkTile(moduleId: String): Boolean = when {
        moduleId.isEmpty() -> true
        accessManager.usesFreeWindow && moduleId in com.example.myapplication.data.access.ModuleID.PICKER_TILES -> true
        else -> checkAccess(moduleId)
    }

    /** Gate for the pick inside a picker page. Old model: the tile already gated, so nothing to do here. */
    suspend fun checkPick(moduleId: String): Boolean =
        if (accessManager.usesFreeWindow) checkAccess(moduleId) else true

    /** Leaving an activity before it counted (Home / age menu shown): nothing is used up. */
    fun cancelArmedFreeWindow() = accessManager.cancelArmedFreeWindow()

    /** True for activities that need a subscription (shown with a padlock to free users). */
    fun isPremiumModule(moduleId: String): Boolean =
        !accessManager.usesFreeWindow && !accessManager.isPhonicsUnlocked(moduleId) && moduleId.isNotEmpty() && com.example.myapplication.data.access.AccessConfig.get(moduleId)?.accessLevel ==
            com.example.myapplication.data.access.AccessLevel.PREMIUM

    // ── Sheet visibility state ────────────────────────────────────────

    private val _sheetState = MutableStateFlow<AccessSheetState>(AccessSheetState.Hidden)
    val sheetState: StateFlow<AccessSheetState> = _sheetState.asStateFlow()

    // ── Parental gate ─────────────────────────────────────────────────

    private val _showParentalGate = MutableStateFlow(false)
    val showParentalGate: StateFlow<Boolean> = _showParentalGate.asStateFlow()

    /** State waiting to be applied after parental gate passes. */
    private var pendingStateAfterGate: AccessSheetState = AccessSheetState.Hidden

    /**
     * Use this instead of setting _sheetState directly for the Paywall.
     * Intercepts with the parental gate; other states set directly.
     */
    fun requestState(newState: AccessSheetState) {
        // Dev mode skips locks and daily limits, but a parent's explicit "Try free" tap still opens the paywall
        if (accessManager.isDevMode && newState !is AccessSheetState.Paywall) return
        when (newState) {
            is AccessSheetState.Paywall -> {
                paywallSource = when {
                    _sheetState.value is AccessSheetState.DailyLimit -> "limit_popup"
                    newState.moduleId.isEmpty() -> "parent_report"
                    newState.moduleId.startsWith("upgrade_from_") -> newState.moduleId.removePrefix("upgrade_from_")
                    else -> "locked_activity"
                }
                pendingStateAfterGate = newState
                _showParentalGate.value = true
            }
            else -> _sheetState.value = newState
        }
    }

    fun parentalGatePassed() {
        _showParentalGate.value = false
        Analytics.log(Event.PARENTAL_GATE_PASSED, "source" to paywallSource)
        _sheetState.value = pendingStateAfterGate
        if (pendingStateAfterGate is AccessSheetState.Paywall) loadOfferings()
        pendingStateAfterGate = AccessSheetState.Hidden
    }

    fun parentalGateCancelled() {
        _showParentalGate.value = false
        pendingStateAfterGate = AccessSheetState.Hidden
    }

    // ── Loading (purchase / restore in progress) ──────────────────────

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ── One-shot toast messages ───────────────────────────────────────

    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message.asSharedFlow()

    // ── Available RevenueCat packages (loaded when paywall opens) ─────

    private val _packages = MutableStateFlow<List<Package>>(emptyList())
    val packages: StateFlow<List<Package>> = _packages.asStateFlow()

    /** The phonics-only plans; empty until the "phonics" offering exists, and for someone who already has it. */
    private val _phonicsPackages = MutableStateFlow<List<Package>>(emptyList())
    val phonicsPackages: StateFlow<List<Package>> = _phonicsPackages.asStateFlow()

    /** True when the store gave no plans (usually offline), so the paywall offers "Try again". */
    private val _pricesFailed = MutableStateFlow(false)
    val pricesFailed: StateFlow<Boolean> = _pricesFailed.asStateFlow()

    /** True when the paywall is showing the "winback" offering for a lapsed subscriber. */
    private val _isWinback = MutableStateFlow(false)
    val isWinback: StateFlow<Boolean> = _isWinback.asStateFlow()

    private val _isTrialEligible = MutableStateFlow(false)
    val isTrialEligible: StateFlow<Boolean> = _isTrialEligible.asStateFlow()

    init {
        viewModelScope.launch {
            _isTrialEligible.value = revenueCatManager.isEligibleForIntroOffer()
        }
    }

    // ── Access check entry point ──────────────────────────────────────

    /**
     * Called before navigating to a module.
     * Returns true if allowed (caller should navigate).
     * Returns false if a sheet was shown (caller should NOT navigate).
     */
    suspend fun checkAccess(moduleId: String): Boolean {
        if (accessManager.isDevMode) return true
        Log.d(TAG, "checkAccess → moduleId='$moduleId'")

        // New model: free day, then one activity per window.
        if (accessManager.usesFreeWindow) {
            return when (accessManager.checkAccess(moduleId)) {
                is AccessResult.Allowed -> { accessManager.armFreeWindow(moduleId); true }
                else -> {
                    Analytics.log(FreeWindowManager.EVENT_BLOCKED, "module" to moduleId)
                    Analytics.log(Event.LIMIT_REACHED, "module" to moduleId)
                    _sheetState.value = AccessSheetState.DailyLimit(moduleId = moduleId)
                    false
                }
            }
        }

        // Empty moduleId = unregistered free activity, still enforce daily limit for non-premium users
        if (moduleId.isEmpty()) {
            val state = accessManager.userState.value
            if (!state.isPremium) {
                if (!dailyLimitManager.hasAttemptsLeft()) {
                    Analytics.log(Event.LIMIT_REACHED, "module" to "unregistered")
                    _sheetState.value = AccessSheetState.DailyLimit(moduleId = moduleId)
                    return false
                }
                dailyLimitManager.recordModulePlayed(moduleId)
            }
            return true
        }

        val hasAccessResult = accessManager.checkAccess(moduleId)
        Log.d(TAG, "checkAccess → hasAccessResult='${Gson().toJson(hasAccessResult)}'")
        return when (hasAccessResult) {
            is AccessResult.Allowed -> true
            is AccessResult.DailyLimitReached -> {
                Analytics.log(Event.LIMIT_REACHED, "module" to moduleId)
                _sheetState.value = AccessSheetState.DailyLimit(moduleId = moduleId)
                false
            }
            is AccessResult.SubscribeRequired -> {
                Analytics.log(Event.LOCKED_TAP, "module" to moduleId)
                requestState(AccessSheetState.Paywall(moduleId))
                false
            }
        }
    }

    /**
     * Shows the one-time "first day is free" explainer. Informational only (no purchase button), so it is
     * safe for the Families policy. The free-window state loads asynchronously (Block Store), so wait a few
     * seconds for it; skipped for premium users, when the model is off, and once the free day is over.
     */
    suspend fun showFreeDayWelcomeIfNeeded() {
        if (appPrefs.isFreeDayWelcomeSeen()) return
        repeat(12) {
            if (usesFreeWindow && freeDayRemainingSeconds() > 0) {
                kotlinx.coroutines.delay(800)   // let the home screen settle first
                if (appPrefs.isFreeDayWelcomeSeen() || _sheetState.value !is AccessSheetState.Hidden) return
                appPrefs.setFreeDayWelcomeSeen(true)
                _sheetState.value = AccessSheetState.FreeDayWelcome
                return
            }
            kotlinx.coroutines.delay(500)
        }
    }

    fun dismiss() {
        _sheetState.value = AccessSheetState.Hidden
    }

    // ── Purchase ──────────────────────────────────────────────────────

    fun purchase(activity: Activity, packageToPurchase: Package) {
        doPurchase(activity, packageToPurchase)
    }

    private fun doPurchase(activity: Activity, packageToPurchase: Package) {
        viewModelScope.launch {
            Log.d(TAG, "doPurchase → package=${packageToPurchase.identifier}")
            _isLoading.value = true
            val offering = packageToPurchase.presentedOfferingContext.offeringIdentifier
            val plan = if (offering == RevenueCatManager.PHONICS_OFFERING_ID) "phonics_${packageToPurchase.identifier}"
                else packageToPurchase.identifier
            Analytics.log(Event.PURCHASE_START, "plan" to plan, "winback" to _isWinback.value.toString())
            when (val result = purchaseManager.purchase(activity, packageToPurchase)) {
                is PurchaseManager.PurchaseResult.Success   -> {
                    Analytics.log(Event.PURCHASE_SUCCESS, "plan" to plan, "winback" to _isWinback.value.toString())
                    _sheetState.value = AccessSheetState.PremiumCelebration
                }
                is PurchaseManager.PurchaseResult.Cancelled -> Analytics.log(Event.PURCHASE_CANCEL, "plan" to plan)
                is PurchaseManager.PurchaseResult.Error     -> {
                    Analytics.log(Event.PURCHASE_ERROR, "plan" to plan, "reason" to result.reason)
                    _message.emit(result.message)
                }
            }
            _isLoading.value = false
        }
    }

    // ── Premium celebration actions ───────────────────────────────────

    suspend fun rateNowAndDismiss(activity: Activity) {
        reviewManager.markBannerShown()
        dismiss()
        reviewManager.requestNativeReview(activity)
    }

    fun openFeedbackAndDismiss(context: android.content.Context) {
        reviewManager.markBannerShown()
        dismiss()
        reviewManager.openFeedbackEmail(context)
    }

    // ── Restore purchases ─────────────────────────────────────────────

    fun restorePurchases() {
        viewModelScope.launch {
            _isLoading.value = true
            val restored = purchaseManager.restorePurchases()
            Analytics.log(Event.RESTORE_RESULT, "result" to when (restored) { true -> "restored"; false -> "none"; null -> "error" })
            when (restored) {
                true -> dismiss()
                false -> _message.emit("No previous purchases found.")
                null -> _message.emit("Could not check. Please connect to the internet and try again.")
            }
            _isLoading.value = false
        }
    }

    /** Asks the store whether a free trial is on offer; the Home trial tile shows only after a yes. */
    fun refreshTrialEligibility() {
        viewModelScope.launch {
            _isTrialEligible.value = revenueCatManager.isEligibleForIntroOffer()
        }
    }

    // ── Private helpers ───────────────────────────────────────────────

    fun loadOfferings() {
        viewModelScope.launch {
            _pricesFailed.value = false
            val offerings = purchaseManager.getOfferings()
            // A lapsed subscriber sees the "winback" offering when one exists in RevenueCat;
            // everyone else sees the current offering.
            val winback = if (revenueCatManager.isLapsedSubscriber()) offerings?.all?.get(WINBACK_OFFERING_ID) else null
            _isWinback.value = winback != null
            val shown = winback ?: offerings?.current
            _packages.value = shown?.availablePackages ?: emptyList()
            _pricesFailed.value = _packages.value.isEmpty()
            _phonicsPackages.value = if (userState.value.hasPhonics) emptyList()
                else offerings?.all?.get(RevenueCatManager.PHONICS_OFFERING_ID)?.availablePackages ?: emptyList()
            _isTrialEligible.value = winback == null && revenueCatManager.isEligibleForIntroOffer()
            Analytics.log(Event.PAYWALL_VIEW, "offering" to (shown?.identifier ?: "none"), "source" to paywallSource)
            if (_pricesFailed.value) Analytics.log(Event.PRICES_FAILED)
            if (winback != null) Analytics.log(Event.WINBACK_SHOWN)
        }
    }

    // ── Proactive trial-offer paywalls removed for Google Families policy ──
    //
    // Families "Ad Format Requirements" treat purchase offers that are pushed to
    // children — unprompted, inside the content flow — as offers not clearly
    // distinguished from the app. The old first-launch and after-first-login trial
    // paywalls did exactly that. The paywall now appears ONLY when the user deliberately chooses to
    // upgrade (a premium module, the Daily-Limit "Unlock", or Settings), and every
    // such path goes through the parental gate via [requestState].
}
