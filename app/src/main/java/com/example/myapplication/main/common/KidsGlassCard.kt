package com.example.myapplication.main.common

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Replicates iOS `kidsGlassCard` in Compose:
 *   - White gradient background (92% → 80% alpha, top-left to bottom-right)
 *   - Gradient stroke border (strokeColor 75% → 28% → 8%)
 *   - Inner top-edge highlight line (pure white, subtle)
 *   - Soft elevation shadow
 *
 * Usage — as a modifier:
 *   Modifier.kidsGlassCard(cornerRadius = Dimens12, strokeColor = rule.color)
 *
 * Usage — as a wrapper composable:
 *   KidsGlassCardBox(cornerRadius = Dimens12, strokeColor = rule.color) { ... }
 */
fun Modifier.kidsGlassCard(
    cornerRadius: Dp = 12.dp,
    strokeColor: Color = Color.White,
    elevation: Dp = 3.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val lipSize = minOf(5.dp, maxOf(3.dp, cornerRadius * 0.3f))
    return this
        // Soft shadow
        .shadow(elevation = elevation, shape = shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.14f))
        // The lip in a softened accent colour, drawn under the card (outside the clip)
        .drawBehind {
            drawRoundRect(candyLip(strokeColor), Offset(0f, lipSize.toPx()), size, CornerRadius(cornerRadius.toPx()))
        }
        // White face
        .clip(shape)
        .drawBehind { drawRoundRect(Color.White, size = size, cornerRadius = CornerRadius(cornerRadius.toPx())) }
}

/** Capsule-shaped candy modifier: a white pill with a lip in the accent colour. Used for navigation and control buttons. */
fun Modifier.kidsGlassCapsule(
    strokeColor: Color = Color.White,
    elevation: Dp = 2.dp
): Modifier {
    val shape = RoundedCornerShape(50)
    return this
        .shadow(elevation = elevation, shape = shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.14f))
        .drawBehind {
            drawRoundRect(candyLip(strokeColor), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f))
        }
        .clip(shape)
        .drawBehind { drawRoundRect(Color.White, size = size, cornerRadius = CornerRadius(size.height / 2f)) }
}

/** A softer, lighter version of an accent colour for the lip under a candy card (dark accents are lifted). */
private fun candyLip(accent: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(accent.toArgb(), hsv)
    if (hsv[1] < 0.08f) return Color(0xFFD6D2E4)
    return Color(android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], minOf(1f, hsv[1] * 0.85f), maxOf(hsv[2], 0.78f))))
}

/**
 * Wrapper composable version — use when you need content padding built-in.
 */
@Composable
fun KidsGlassCardBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    strokeColor: Color = Color.White,
    elevation: Dp = 3.dp,
    contentPadding: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .kidsGlassCard(
                cornerRadius = cornerRadius,
                strokeColor = strokeColor,
                elevation = elevation
            )
            .padding(contentPadding),
        content = content
    )
}
