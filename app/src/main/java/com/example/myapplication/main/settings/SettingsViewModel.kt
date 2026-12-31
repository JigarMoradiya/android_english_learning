package com.example.myapplication.main.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.access.AccessManager
import com.example.myapplication.data.access.DailyLimitManager
import com.example.myapplication.data.access.ReviewManager
import com.example.myapplication.utilities.pref.AppPreferencesHelper
import com.example.myapplication.data.access.UserAccessState
import com.example.myapplication.data.progress.SessionRepository
import com.example.myapplication.data.purchase.PurchaseManager
import com.example.myapplication.data.purchase.RevenueCatManager
import com.example.myapplication.utilities.BGMusicManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

// ── Subscription info shown in the user status card ───────────────────────────
data class SubscriptionInfo(
    val planName: String,    // "Monthly Plan" / "Yearly Plan"
    val renewalDate: String, // "Renews Jun 21, 2026" / "Active"
    val price: String = ""   // "$3.99" / "₹299" etc.
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val purchaseManager: PurchaseManager,
    private val accessManager: AccessManager,
    private val revenueCatManager: RevenueCatManager,
    private val bgMusicManager: BGMusicManager,
    private val dailyLimitManager: DailyLimitManager,
    private val reviewManager: ReviewManager,
    private val streakRepository: com.example.myapplication.data.progress.StreakRepository,
    private val sessionRepository: SessionRepository,
    private val appPrefs: AppPreferencesHelper,
) : ViewModel() {

    val userState: StateFlow<UserAccessState> = accessManager.userState

    // ── Subscription info (only populated for premium users) ─────────────────
    private val _subscriptionInfo = MutableStateFlow<SubscriptionInfo?>(null)
    val subscriptionInfo: StateFlow<SubscriptionInfo?> = _subscriptionInfo.asStateFlow()

    // True when the store has a free trial on offer → the Settings pill says "Try Free".
    private val _isTrialEligible = MutableStateFlow(false)
    val isTrialEligible: StateFlow<Boolean> = _isTrialEligible.asStateFlow()

    init {
        viewModelScope.launch {
            accessManager.userState.collect { state ->
                if (state.hasPhonics) {
                    loadSubscriptionInfo()
                } else {
                    _subscriptionInfo.value = null
                    _isTrialEligible.value = revenueCatManager.isEligibleForIntroOffer()
                }
            }
        }
    }

    private suspend fun loadSubscriptionInfo() {
        val info = revenueCatManager.getCustomerInfo() ?: return
        val entitlement = info.entitlements[RevenueCatManager.ENTITLEMENT_ID]?.takeIf { it.isActive }
            ?: info.entitlements[RevenueCatManager.PHONICS_ENTITLEMENT_ID]
            ?: return

        val productId = entitlement.productIdentifier
        // A plan granted from the RevenueCat dashboard has ids like rc_promo_premium_monthly, so it reads like a normal purchase.
        val id = productId.lowercase()
        val planName = when {
            "monthly" in id -> "Monthly Plan"
            "lifetime" in id -> "Lifetime Plan"
            "yearly" in id || "annual" in id -> "Yearly Plan"
            else -> "Premium Plan"
        }

        val renewalDate = entitlement.expirationDate?.let {
            (if (entitlement.willRenew) "Renews " else "Active until ") +
                SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(it)
        } ?: "Active"

        // Price must come from offerings, not entitlement
        val price = purchaseManager.getOfferings()
            ?.let { o -> o.current?.availablePackages.orEmpty() +
                o.all[RevenueCatManager.PHONICS_OFFERING_ID]?.availablePackages.orEmpty() }
            ?.firstOrNull { it.product.purchasingData.productId == productId }
            ?.product?.price?.formatted
            ?: ""

        _subscriptionInfo.value = SubscriptionInfo(planName, renewalDate, price)
    }

    var musicVolume by mutableFloatStateOf(bgMusicManager.getVolume())
        private set

    fun updateMusicVolume(volume: Float) {
        bgMusicManager.setVolume(volume)
        musicVolume = volume
    }

    fun openSupportEmail(context: Context) = revenueCatManager.openSupportEmail(context)

    fun clearTodayActivityCount() {
        viewModelScope.launch { dailyLimitManager.clearTodayCount() }
    }

    fun clearActivityMilestone(count: Int) {
        reviewManager.clearActivityMilestone(count)
    }

    fun clearTrialOfferFlags() {
        appPrefs.clearTrialOfferFlags()
    }

    fun clearAllPreferences(context: Context) {
        viewModelScope.launch {
            dailyLimitManager.clearAll()   // DataStore
            sessionRepository.clearAll()   // in-memory cache + SharedPreferences
            appPrefs.clearPref()           // remaining SharedPreferences
            // Restart so all in-memory singletons reinitialize from clean storage
            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK) }
            context.startActivity(intent)
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    fun simulateSixDayStreak() {
        streakRepository.simulateSixDayStreak()
        reviewManager.bootstrapStreakMilestones(6) // mark 3-day as already passed
        reviewManager.clearStreakMilestone(7)      // allow 7-day to fire fresh
    }

    suspend fun requestNativeReview(activity: Activity) {
        reviewManager.requestNativeReview(activity)
    }

    fun openFeedbackEmail(context: android.content.Context) {
        reviewManager.openFeedbackEmail(context)
    }

    // ── Parental gate ─────────────────────────────────────────────────────────

    enum class ParentalAction { Restore, ParentProgress }

    private val _showParentalGate = MutableStateFlow(false)
    val showParentalGate: StateFlow<Boolean> = _showParentalGate.asStateFlow()

    private val _navigateToParentProgress = MutableStateFlow(false)
    val navigateToParentProgress: StateFlow<Boolean> = _navigateToParentProgress.asStateFlow()

    fun consumeParentProgressNavigation() { _navigateToParentProgress.value = false }

    private var pendingAction: ParentalAction = ParentalAction.Restore

    fun requestParentalGate(action: ParentalAction) {
        pendingAction = action
        _showParentalGate.value = true
    }

    fun dismissParentalGate() {
        _showParentalGate.value = false
    }

    // ── Restore feedback ──────────────────────────────────────────────────────

    private val _isRestoring = MutableStateFlow(false)
    val isRestoring: StateFlow<Boolean> = _isRestoring.asStateFlow()

    private val _restoreMessage = MutableStateFlow<String?>(null)
    val restoreMessage: StateFlow<String?> = _restoreMessage.asStateFlow()

    fun executeAction() {
        _showParentalGate.value = false
        when (pendingAction) {
            ParentalAction.ParentProgress -> _navigateToParentProgress.value = true
            ParentalAction.Restore -> viewModelScope.launch {
                _isRestoring.value = true
                _restoreMessage.value = null
                val restored = purchaseManager.restorePurchases()
                _isRestoring.value = false
                if (restored == true) {
                    _restoreMessage.value = "Subscription restored!"
                    loadSubscriptionInfo()
                } else {
                    _restoreMessage.value = if (restored == null) "Could not check. Connect to the internet." else "No active subscription found."
                    delay(4000)
                    _restoreMessage.value = null
                }
            }
        }
    }
}
