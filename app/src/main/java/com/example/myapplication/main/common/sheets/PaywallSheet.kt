package com.example.myapplication.main.common.sheets

import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import android.content.Intent
import com.example.myapplication.utils.AudioPlayerManager
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.example.myapplication.main.common.candyBox
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens18
import com.example.myapplication.ui.theme.AppDimens.Dimens32
import com.example.myapplication.ui.theme.AppDimens.Dimens40
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.ShadowOffsetText
import com.example.myapplication.ui.theme.AppDimens.SheetDividerHeight
import com.example.myapplication.ui.theme.AppDimens.SheetDividerWidth
import com.example.myapplication.ui.theme.AppDimens.SheetIconCircle
import com.example.myapplication.ui.theme.AppDimens.SheetIconSizeLg
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import com.revenuecat.purchases.Package

/**
 * Paywall bottom sheet — landscape layout.
 * Left: branding (crown icon + title + subtitle).
 * Right: vertical plan rows (monthly + yearly).
 */
private fun trialPeriodLabel(pkg: Package?): String? {
    val freePhase = pkg?.product?.defaultOption?.freePhase ?: return null
    val period = freePhase.billingPeriod
    val count = period.value
    return when (period.unit) {
        com.revenuecat.purchases.models.Period.Unit.DAY   -> "$count Day${if (count == 1) "" else "s"} Free"
        com.revenuecat.purchases.models.Period.Unit.WEEK  -> "$count Week${if (count == 1) "" else "s"} Free"
        com.revenuecat.purchases.models.Period.Unit.MONTH -> "$count Month${if (count == 1) "" else "s"} Free"
        com.revenuecat.purchases.models.Period.Unit.YEAR  -> "$count Year${if (count == 1) "" else "s"} Free"
        else -> null
    }
}

/** Whole-number percent saved by paying yearly instead of 12 monthly payments, or null if it is not a saving. */
private fun yearlySavingsPercent(monthly: Package?, yearly: Package?): Int? {
    val m = monthly?.product?.price?.amountMicros ?: return null
    val y = yearly?.product?.price?.amountMicros ?: return null
    if (m <= 0L || y <= 0L) return null
    val pct = ((1.0 - y.toDouble() / (m * 12.0)) * 100).toInt()
    return pct.takeIf { it >= 5 }
}

/** "≈ ₹83 / month" for a yearly plan, in the store's own currency. */
private fun perMonthLabel(yearly: Package?): String? {
    val price = yearly?.product?.price ?: return null
    if (price.amountMicros <= 0L) return null
    return runCatching {
        val fmt = java.text.NumberFormat.getCurrencyInstance().apply {
            currency = java.util.Currency.getInstance(price.currencyCode)
        }
        "≈ ${fmt.format(price.amountMicros / 12.0 / 1_000_000.0)} / month"
    }.getOrNull()
}

@Composable
fun PaywallSheet(
    packages: List<Package>,
    isLoading: Boolean,
    isTrialEligible: Boolean = false,
    isWinback: Boolean = false,
    phonicsPackages: List<Package> = emptyList(),
    startOnPhonics: Boolean = false,
    pricesFailed: Boolean = false,
    onRetry: () -> Unit = {},
    onPurchase: (Package) -> Unit,
    onRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    // Two sets of plans once the phonics offering exists: everything, or phonics only
    var phonicsTab by remember(startOnPhonics) { mutableStateOf(startOnPhonics) }
    val phonics = phonicsTab && phonicsPackages.isNotEmpty()
    @Suppress("NAME_SHADOWING")
    val packages = if (phonics) phonicsPackages else packages
    val monthlyPackage = packages.firstOrNull {
        it.identifier.contains("monthly", ignoreCase = true) ||
        it.packageType.name.contains("MONTHLY", ignoreCase = true)
    }
    val yearlyPackage = packages.firstOrNull {
        it.identifier.contains("yearly", ignoreCase = true) ||
        it.identifier.contains("annual", ignoreCase = true) ||
        it.packageType.name.contains("ANNUAL", ignoreCase = true)
    }
    val lifetimePackage = packages.firstOrNull {
        it.packageType == com.revenuecat.purchases.PackageType.LIFETIME ||
        it.identifier.contains("lifetime", ignoreCase = true)
    }
    val savePct = yearlySavingsPercent(monthlyPackage, yearlyPackage)
    // each plan shows its own trial: a trial on one plan must not be promised on the other
    val monthlyTrial = if (isTrialEligible && !phonics) trialPeriodLabel(monthlyPackage) else null
    val yearlyTrial = if (isTrialEligible && !phonics) trialPeriodLabel(yearlyPackage) else null
    val trialLabel = yearlyTrial ?: monthlyTrial

    Column (modifier = Modifier.fillMaxSize()) {

        // ── Close button ─────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (phonicsPackages.isEmpty()) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                // The tabs share the close button's row, so the sheet does not get taller
                Row(
                    modifier = Modifier.weight(1f).padding(start = Dimens12 + 34.dp),
                    horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally)
                ) {
                    PlanTab("All activities", selected = !phonics) { phonicsTab = false }
                    PlanTab("Phonics only", selected = phonics) { phonicsTab = true }
                }
            }

            SheetCloseButton(onDismiss = onDismiss, modifier = Modifier.padding(end = Dimens12))
        }

        // ── Main landscape layout ────────────────────────────────────
        val portrait = LocalSheetPortrait.current
        // Branding and the plan rows are shared: side by side in landscape, stacked in portrait.
        val brandingHalf: @Composable (Modifier) -> Unit = { modifier ->
                Column(
                    modifier = modifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(SheetIconCircle)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFE9C2), Color(0xFFFFC970)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👑", fontSize = SheetIconSizeLg)
                    }

                    Spacer(modifier = Modifier.height(Dimens6))

                    Box {
                        Text(
                            text = if (phonics) "Phonics Plan" else if (isWinback) "Welcome back!" else if (trialLabel != null) "Try Free!" else "Go Premium!",
                            color = Color.Black.copy(alpha = 0.2f),
                            style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.offset(ShadowOffsetText, ShadowOffsetText)
                        )
                        Text(
                            text = if (phonics) "Phonics Plan" else if (isWinback) "Welcome back!" else if (trialLabel != null) "Try Free!" else "Go Premium!",
                            color = Color(0xFFE65100),
                            style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimens6))

                    Text(
                        text = if (phonics)
                            "All 28 phonics levels\nand Sound Groups\nNo daily limits"
                        else if (isWinback)
                            "A special price\njust for you!"
                        else if (trialLabel != null)
                            "Free trial, then\nunlimited access!"
                        else
                            "28 phonics levels\nAll ages 3-8 activities\nNo daily limits",
                        color = Color(0xFF6B5FA8),
                        style = MaterialTheme.typography.bodySmall.scaled(),
                        textAlign = TextAlign.Center
                    )
                }
        }
        val plansHalf: @Composable (Modifier) -> Unit = { modifier ->
                Column(
                    modifier = modifier
                        .verticalScroll(rememberScrollState())
                        .padding(top = 20.dp), // room for the "Best Value / Save %" badge that overhangs the Yearly card
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color(0xFF5532D2),
                            modifier = Modifier.size(Dimens40)
                        )
                    } else {
                        // Yearly first: it is the plan we want most people on
                        PlanRowCard(
                            emoji = "🏆",
                            title = "Yearly",
                            price = yearlyPackage?.product?.price?.formatted ?: "--",
                            period = "/ year",
                            trialLabel = yearlyTrial,
                            isHighlighted = true,
                            badge = if (isWinback && !phonics) "Welcome back!" else savePct?.let { "Save $it%" } ?: "Best Value!",
                            extra = perMonthLabel(yearlyPackage),
                            pkg = yearlyPackage,
                            onPurchase = onPurchase
                        )

                        Spacer(modifier = Modifier.height(Dimens16))

                        PlanRowCard(
                            emoji = "📅",
                            title = "Monthly",
                            price = monthlyPackage?.product?.price?.formatted ?: "--",
                            period = "/ month",
                            trialLabel = monthlyTrial,
                            isHighlighted = false,
                            badge = null,
                            extra = null,
                            pkg = monthlyPackage,
                            onPurchase = onPurchase
                        )

                        // One-time purchase: only appears once a lifetime package exists in the RevenueCat offering
                        if (lifetimePackage != null) {
                            Spacer(modifier = Modifier.height(Dimens16))
                            PlanRowCard(
                                emoji = "♾️",
                                title = "Lifetime",
                                price = lifetimePackage.product.price.formatted,
                                period = "one time",
                                trialLabel = null,
                                isHighlighted = false,
                                badge = "Pay once",
                                extra = null,
                                pkg = lifetimePackage,
                                onPurchase = onPurchase
                            )
                        }

                        if (trialLabel != null) {
                            Spacer(modifier = Modifier.height(Dimens6))
                            Text(
                                text = "No payment today · Cancel anytime",
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.labelSmall.scaled(),
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (pricesFailed) {
                            Spacer(modifier = Modifier.height(Dimens6))
                            Text(
                                text = "Plans unavailable. Check your connection.",
                                color = Color(0xFFE65100),
                                style = MaterialTheme.typography.labelSmall.scaled(),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Try again",
                                color = Color(0xFF5532D2),
                                style = MaterialTheme.typography.labelMedium.scaled(),
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier.clickable { onRetry() }.padding(Dimens6)
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimens6))
                        Text(
                            text = "Renews automatically. Cancel anytime in Google Play.",
                            color = Color(0xFF6D6591),
                            style = MaterialTheme.typography.labelSmall.scaled(),
                            textAlign = TextAlign.Center
                        )

                        // The sheet is only reached through the parental gate, so these may leave the app
                        val context = LocalContext.current
                        Row(horizontalArrangement = Arrangement.spacedBy(Dimens16), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.restore_purchases),
                                color = Color(0xFF5532D2),
                                style = MaterialTheme.typography.bodySmall.scaled().baloo(),
                                modifier = Modifier
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) { onRestore() }
                                    .padding(Dimens8)
                            )
                            Text(
                                text = "Privacy Policy",
                                color = Color(0xFF5532D2),
                                style = MaterialTheme.typography.bodySmall.scaled().baloo(),
                                modifier = Modifier
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, com.example.myapplication.utils.AppConstants.PRIVACY_POLICY.toUri()))
                                        }
                                    }
                                    .padding(Dimens8)
                            )
                        }
                    }
                }
        }

        if (portrait) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens16, vertical = Dimens8),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center // branding and plans sit together in the middle of the panel
            ) {
                brandingHalf(Modifier)
                Spacer(modifier = Modifier.height(Dimens12))
                plansHalf(Modifier.weight(1f, fill = false).fillMaxWidth())
            }
        } else
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens16, vertical = Dimens8),
            horizontalArrangement = Arrangement.spacedBy(Dimens16),
            verticalAlignment = Alignment.CenterVertically
        ) {

            brandingHalf(Modifier.weight(0.32f))
            // Vertical divider
            Box(
                modifier = Modifier
                    .width(SheetDividerWidth)
                    .height(SheetDividerHeight)
                    .background(Color(0xFFE6DFFF))
            )

            plansHalf(Modifier.weight(0.68f).fillMaxHeight())
        }
    }
}

@Composable
private fun PlanTab(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (selected) Color.White else Color(0xFF5532D2),
        style = MaterialTheme.typography.labelMedium.scaled().baloo(),
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0xFF5532D2) else Color.White)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

// ── Horizontal plan row card ──────────────────────────────────────────

@Composable
private fun PlanRowCard(
    emoji: String,
    title: String,
    price: String,
    period: String,
    trialLabel: String?,
    isHighlighted: Boolean,
    badge: String?,
    extra: String? = null,
    pkg: Package?,
    onPurchase: (Package) -> Unit
) {
    val lipColor = if (isHighlighted) Color(0xFFFFB259) else Color(0xFFC9B8FF)
    val bgColor  = if (isHighlighted) Color(0xFFFFF8F0) else Color(0xFFF8F5FF)

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .candyCard(lipColor, face = bgColor, corner = 22.dp, lipSize = 5.dp)
                .padding(horizontal = Dimens12, vertical = Dimens10),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens8)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.headlineLarge.scaled())

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isHighlighted) Color(0xFFE65100) else PlayPalette.Ink,
                    style = MaterialTheme.typography.titleSmall.scaled().baloo()
                )
                if (trialLabel != null) {
                    Text(
                        text = trialLabel,
                        color = Color(0xFF2E7D32),
                        style = MaterialTheme.typography.bodyMedium.scaled().baloo()
                    )
                    Text(
                        text = "then $price $period",
                        color = Color(0xFF888888),
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = price + " " + period,
                        color = Color(0xFF5532D2),
                        style = MaterialTheme.typography.bodyMedium.scaled().baloo()
                    )
                }
                if (extra != null) {
                    Text(
                        text = extra,
                        color = Color(0xFF2E7D32),
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            KidsActionButton(
                text = if (trialLabel != null) "Start Free Trial" else if (period == "one time") "Buy" else "Subscribe",
                type = if (isHighlighted) ButtonType.ORANGE else ButtonType.BLUE,
                onClick = { pkg?.let { onPurchase(it) } },
                disable = pkg == null,
                isSmall = true
            )
        }

        // Best Value badge
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-8).dp, y = (-15).dp)
                    .candyBox(Color(0xFF23984C), Brush.verticalGradient(listOf(Color(0xFF66DE8F), Color(0xFF3CCF6E))), corner = 50.dp, lipSize = 3.dp)
                    .padding(horizontal = Dimens8, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.scaled().baloo()
                )
            }
        }
    }
}
