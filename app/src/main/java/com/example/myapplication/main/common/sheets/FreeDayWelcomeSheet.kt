package com.example.myapplication.main.common.sheets

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.ShadowOffsetText
import com.example.myapplication.ui.theme.AppDimens.SheetDividerHeight
import com.example.myapplication.ui.theme.AppDimens.SheetDividerWidth
import com.example.myapplication.ui.theme.AppDimens.SheetIconCircle
import com.example.myapplication.ui.theme.AppDimens.SheetIconSizeLg
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled

/**
 * One-time explainer on the first Home: day one is fully free, then 1 activity per 24 hours, or subscribe.
 * Informational only: no purchase button, so it never offers a purchase to a child unprompted.
 */
@Composable
fun FreeDayWelcomeSheet(onDismiss: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        SheetCloseButton(onDismiss = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(Dimens12))

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens16, vertical = Dimens8),
            horizontalArrangement = Arrangement.spacedBy(Dimens16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Left: illustration ──────────────────────────────────
            Column(
                modifier = Modifier.weight(0.30f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(SheetIconCircle)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFD9F5E5), Color(0xFF8EE3B2)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🎁", fontSize = SheetIconSizeLg)
                }
                Spacer(modifier = Modifier.height(Dimens6))
                Text(text = "⭐ ⭐ ⭐", style = MaterialTheme.typography.labelLarge.scaled())
            }

            Box(
                modifier = Modifier
                    .width(SheetDividerWidth)
                    .height(SheetDividerHeight)
                    .background(Color(0xFFE6DFFF))
            )

            // ── Right: message + button ─────────────────────────────
            Column(
                modifier = Modifier.weight(0.70f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Box {
                    Text(
                        text = "Welcome! Your first day is free",
                        color = Color.Black.copy(alpha = 0.2f),
                        style = MaterialTheme.typography.headlineSmall.scaled(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.offset(ShadowOffsetText, ShadowOffsetText)
                    )
                    Text(
                        text = "Welcome! Your first day is free",
                        color = Color(0xFF1FA765),
                        style = MaterialTheme.typography.headlineSmall.scaled(),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(Dimens8))

                Text(
                    text = "Today everything is free, so you can try any activity.\n" +
                        "After that, 1 activity is free every 24 hours.\n" +
                        "Grown-ups: subscribe for unlimited access.",
                    color = Color(0xFF6B5FA8),
                    style = MaterialTheme.typography.bodyMedium.scaled()
                )

                Spacer(modifier = Modifier.height(Dimens12))

                KidsActionButton(text = "Let's play!", type = ButtonType.GREEN, onClick = onDismiss)
            }
        }
    }
}
