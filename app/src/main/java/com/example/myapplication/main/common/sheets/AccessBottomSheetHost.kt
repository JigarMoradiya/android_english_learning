package com.example.myapplication.main.common.sheets

import com.example.myapplication.main.parent.ParentProgressViewModel
import com.example.myapplication.data.access.UserAccessState
import com.example.myapplication.data.access.ModuleID
import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.theme.AppDimens.PaywallSheetHeightFraction

/**
 * CompositionLocal that gives any screen access to [AccessSheetViewModel].
 *
 * Usage:
 * ```kotlin
 * val accessVM = LocalAccessSheetViewModel.current
 * val scope = rememberCoroutineScope()
 * KidsActivityCard(...) {
 *     scope.launch {
 *         val allowed = accessVM.checkAccess(ModuleID.FILL_THE_BLANK)
 *         if (allowed) navController.navigate(RouteNavigation.FillTheBlank.route)
 *     }
 * }
 * ```
 */
val LocalAccessSheetViewModel = compositionLocalOf<AccessSheetViewModel> {
    error("No AccessSheetViewModel provided. Wrap your NavGraph with AccessBottomSheetHost.")
}

/**
 * Wraps the entire NavGraph.
 * - Provides [LocalAccessSheetViewModel] to all children.
 * - Renders Daily Limit / Paywall / Premium Celebration sheets.
 * - Overlays the Parental Gate before the Paywall.
 */
@Composable
fun AccessBottomSheetHost(
    viewModel: AccessSheetViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val sheetState        by viewModel.sheetState.collectAsState()
    val phonicsPackages  by viewModel.phonicsPackages.collectAsState()
    val userState        by viewModel.userState.collectAsState()
    val isLoading         by viewModel.isLoading.collectAsState()
    val packages          by viewModel.packages.collectAsState()
    val isTrialEligible   by viewModel.isTrialEligible.collectAsState()
    val isWinback         by viewModel.isWinback.collectAsState()
    val pricesFailed by viewModel.pricesFailed.collectAsState()
    val showParentalGate  by viewModel.showParentalGate.collectAsState()
    val scope            = rememberCoroutineScope()

    // One-shot toast messages
    LaunchedEffect(Unit) {
        viewModel.message.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        CompositionLocalProvider(LocalAccessSheetViewModel provides viewModel) {
            content()
        }

        // ── Daily Limit Sheet ─────────────────────────────────────────
        KidsBottomSheet(
            visible = sheetState is AccessSheetState.DailyLimit,
            onDismiss = { viewModel.dismiss() }
        ) {
            val state = sheetState as? AccessSheetState.DailyLimit
            if (state != null) {
                DailyLimitSheet(
                    onPremiumClick = {
                        // Show paywall for the same module via parental gate
                        viewModel.requestState(AccessSheetState.Paywall(state.moduleId))
                    },
                    onDismiss = { viewModel.dismiss() },
                    isTrialEligible = isTrialEligible,
                    secondsUntilNextFree = if (viewModel.usesFreeWindow) ({ viewModel.secondsUntilNextFree() }) else null,
                    freePickName = viewModel.claimedModuleId()?.let { ParentProgressViewModel.moduleTitle(it) }
                )
            }
        }

        // ── Paywall Sheet — slightly taller to fit plan rows + restore link ──
        KidsBottomSheet(
            visible = sheetState is AccessSheetState.Paywall,
            onDismiss = { viewModel.dismiss() },
            heightFraction = PaywallSheetHeightFraction
        ) {
            val lockedModule = (sheetState as? AccessSheetState.Paywall)?.moduleId
            PaywallSheet(
                packages        = packages,
                phonicsPackages = phonicsPackages,
                startOnPhonics  = lockedModule in ModuleID.PHONICS_PLAN,
                // no plans yet and no failure = still asking the store: spinner, not "--"
                isLoading       = isLoading || (packages.isEmpty() && !pricesFailed),
                isTrialEligible = isTrialEligible,
                isWinback       = isWinback,
                pricesFailed    = pricesFailed,
                onRetry         = { viewModel.loadOfferings() },
                onPurchase      = { pkg -> activity?.let { viewModel.purchase(it, pkg) } },
                onRestore       = { viewModel.restorePurchases() },
                onDismiss       = { viewModel.dismiss() }
            )
        }

        // ── Premium Celebration Sheet ─────────────────────────────────
        KidsBottomSheet(
            visible = sheetState is AccessSheetState.PremiumCelebration,
            onDismiss = { viewModel.dismiss() },
            wrapContent = true
        ) {
            PremiumCelebrationSheet(
                phonicsOnly = userState is UserAccessState.Phonics,
                onLoveIt = {
                    val act = activity ?: return@PremiumCelebrationSheet
                    scope.launch { viewModel.rateNowAndDismiss(act) }
                },
                onNotReally = { viewModel.openFeedbackAndDismiss(context) }
            )
        }

        // Premium bought: balloons float up in front of the sheet
        if (sheetState is AccessSheetState.PremiumCelebration) com.example.myapplication.main.common.CelebrationBalloons()

        // ── Free-day welcome (one time) ───────────────────────────────
        KidsBottomSheet(
            visible = sheetState is AccessSheetState.FreeDayWelcome,
            onDismiss = { viewModel.dismiss() }
        ) {
            if (sheetState is AccessSheetState.FreeDayWelcome) {
                FreeDayWelcomeSheet(onDismiss = { viewModel.dismiss() })
            }
        }

        // ── Parental Gate — overlays everything ───────────────────────
        AnimatedVisibility(
            visible = showParentalGate,
            enter = fadeIn(animationSpec = tween(200)),
            exit  = fadeOut(animationSpec = tween(200))
        ) {
            ParentalGateDialog(
                onPassed    = { viewModel.parentalGatePassed() },
                onCancelled = { viewModel.parentalGateCancelled() }
            )
        }

    } // end Box
}
