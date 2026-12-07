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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    isTrialEligible: Boolean = false
) {
    Box(modifier = Modifier.fillMaxSize()) {

        // ── Close button ─────────────────────────────────────────────
        SheetCloseButton(onDismiss = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(Dimens12))

        // ── Main content — landscape: left icon + divider + right text ─
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens16, vertical = Dimens8),
            horizontalArrangement = Arrangement.spacedBy(Dimens16),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ── Left: icon illustration ─────────────────────────────
            Column(
                modifier = Modifier.weight(0.30f),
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

            // Vertical divider
            Box(
                modifier = Modifier
                    .width(SheetDividerWidth)
                    .height(SheetDividerHeight)
                    .background(Color(0xFFE6DFFF))
            )

            // ── Right: text + single CTA ────────────────────────────
            Column(
                modifier = Modifier.weight(0.70f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {

                // Title with shadow
                Box {
                    Text(
                        text = "Great job today!",
                        color = Color.Black.copy(alpha = 0.2f),
                        style = MaterialTheme.typography.headlineSmall.scaled().baloo(),
                        modifier = Modifier.offset(ShadowOffsetText, ShadowOffsetText)
                    )
                    Text(
                        text = "Great job today!",
                        color = Color(0xFFE65100),
                        style = MaterialTheme.typography.headlineSmall.scaled(),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(Dimens8))

                Text(
                    text = "You finished your ${AppRemoteConfig.dailyActivityLimit} free activities. " +
                        "New ones are ready tomorrow!\n" +
                        if (isTrialEligible) "Grown-ups: try everything free, no limits." else "Grown-ups: unlock everything, no limits.",
                    color = Color(0xFF6B5FA8),
                    style = MaterialTheme.typography.bodyMedium.scaled()
                )

                Spacer(modifier = Modifier.height(Dimens12))

                Row(horizontalArrangement = Arrangement.spacedBy(Dimens12), verticalAlignment = Alignment.CenterVertically) {
                    KidsActionButton(
                        text = if (isTrialEligible) "Grown-ups: Try Free" else "Grown-ups: Unlock",
                        type = ButtonType.ORANGE,
                        onClick = onPremiumClick
                    )
                    KidsActionButton(
                        text = "See you tomorrow",
                        type = ButtonType.BLUE,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}
