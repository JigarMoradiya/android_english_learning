package com.example.myapplication.main.common.sheets

import androidx.compose.ui.graphics.Brush
import com.example.myapplication.ui.theme.baloo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.access.AppRemoteConfig
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens18
import com.example.myapplication.ui.theme.AppDimens.Dimens32
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.SheetDividerHeight
import com.example.myapplication.ui.theme.AppDimens.SheetDividerWidth
import com.example.myapplication.ui.theme.AppDimens.SheetIconCircle
import com.example.myapplication.ui.theme.AppDimens.SheetIconSizeLg
import com.example.myapplication.ui.theme.AppDimens.ShadowOffsetText
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled

/** Bottom sheet shown when a user hits their daily attempt limit. */
@Composable
fun DailyLimitSheet(
    onPremiumClick: () -> Unit,
    onDismiss: () -> Unit,
    isTrialEligible: Boolean = false,
    /** New model: seconds until the next free activity, re-read every 30s; null = old daily-limit copy. */
    secondsUntilNextFree: (() -> Long)? = null,
    /** Name of the activity that is today's free pick; it stays open until the next one. */
    freePickName: String? = null,
) {
    val newModel = secondsUntilNextFree != null
    val newTitle = if (freePickName != null) "$freePickName is free today!" else "Your free activity is open!"
    var nextFree by remember { mutableLongStateOf(secondsUntilNextFree?.invoke() ?: 0L) }
    LaunchedEffect(newModel) {
        while (newModel) { nextFree = secondsUntilNextFree?.invoke() ?: 0L; delay(30_000) }
    }
    Box(modifier = Modifier.fillMaxSize()) {

        // ── Close button ─────────────────────────────────────────────
        SheetCloseButton(onDismiss = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(Dimens12))

        // ── Main content — landscape: left icon + divider + right text ─
        val portrait = LocalSheetPortrait.current
        // The two halves are shared: side by side in landscape, stacked and centred in portrait.
        val iconHalf: @Composable (Modifier) -> Unit = { modifier ->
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
                        Text(text = "⏰", fontSize = SheetIconSizeLg)
                    }
                    Spacer(modifier = Modifier.height(Dimens6))
                    Text(text = "⭐ ⭐ ⭐", style = MaterialTheme.typography.labelLarge.scaled())
                }
        }
        val textHalf: @Composable (Modifier, Boolean) -> Unit = { modifier, centered ->
                Column(
                    modifier = modifier,
                    horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {

                    // Title with shadow
                    Box {
                        Text(
                            text = if (newModel) newTitle else "Great job today!",
                            color = Color.Black.copy(alpha = 0.2f),
                            style = MaterialTheme.typography.headlineSmall.scaled(),
                            fontWeight = FontWeight.Bold,
                            textAlign = if (centered) TextAlign.Center else TextAlign.Unspecified,
                            modifier = Modifier.offset(ShadowOffsetText, ShadowOffsetText)
                        )
                        Text(
                            text = if (newModel) newTitle else "Great job today!",
                            color = Color(0xFFE65100),
                            style = MaterialTheme.typography.headlineSmall.scaled(),
                            fontWeight = FontWeight.Bold,
                            textAlign = if (centered) TextAlign.Center else TextAlign.Unspecified
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimens8))

                    Text(
                        text = if (newModel) {
                            "That's your free activity for today.\n" +
                                "Play it as much as you like!\n" +
                                "Next pick in ${countdownText(nextFree)}."
                        } else {
                            "You finished your ${AppRemoteConfig.dailyActivityLimit} free activities. " +
                                "New ones are ready tomorrow!"
                        },
                        color = Color(0xFF6B5FA8),
                        style = MaterialTheme.typography.bodyMedium.scaled(),
                        textAlign = if (centered) TextAlign.Center else TextAlign.Unspecified
                    )

                    Spacer(modifier = Modifier.height(Dimens12))

                    // The only game-style button just closes the sheet. Play Families (code 19
                    // rejection): purchase offers must not look like the game, so the offer is a
                    // small, plainly labelled grown-ups link that opens the parental gate first.
                    KidsActionButton(
                        text = if (newModel) "OK" else "See you tomorrow",
                        type = ButtonType.BLUE,
                        onClick = onDismiss
                    )

                    Spacer(modifier = Modifier.height(Dimens8))

                    Text(
                        text = "For grown-ups: subscription options",
                        color = Color(0xFF8E8AA3),
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) { onPremiumClick() }
                            .padding(vertical = Dimens6)
                    )
                }
        }

        if (portrait) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens16, vertical = Dimens8),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterVertically)
            ) {
                iconHalf(Modifier)
                textHalf(Modifier, true)
            }
        } else
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens16, vertical = Dimens8),
            horizontalArrangement = Arrangement.spacedBy(Dimens16),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ── Left: icon illustration ─────────────────────────────
            iconHalf(Modifier.weight(0.30f))
            // Vertical divider
            Box(
                modifier = Modifier
                    .width(SheetDividerWidth)
                    .height(SheetDividerHeight)
                    .background(Color(0xFFE6DFFF))
            )

            // ── Right: text + single CTA ────────────────────────────
            textHalf(Modifier.weight(0.70f), false)
        }
    }
}

private fun countdownText(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600 + 59) / 60
    return when {
        h > 0 && m < 60 -> "${h}h ${m}m"
        h > 0 -> "${h + 1}h 0m"
        m > 0 -> "${m}m"
        else -> "under a minute"
    }
}
