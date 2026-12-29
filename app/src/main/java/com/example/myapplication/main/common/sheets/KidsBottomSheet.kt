package com.example.myapplication.main.common.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.DragHandleHeight
import com.example.myapplication.ui.theme.AppDimens.DragHandleWidth
import com.example.myapplication.ui.theme.AppDimens.SheetHeightFraction
import com.example.myapplication.ui.theme.AppDimens.PaywallSheetHeightFraction
import com.example.myapplication.ui.theme.AppDimens.SheetMaxWidth
import com.example.myapplication.ui.theme.AppDimens.SheetWidthFraction

/**
 * Reusable animated bottom sheet container for the kids app.
 *
 * - Slides up from the bottom with a fade-in scrim.
 * - Tapping the scrim dismisses the sheet.
 * - Rounded top corners, white background.
 * - Landscape-friendly: fills 82% of screen height.
 */
@Composable
fun KidsBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    heightFraction: Float = SheetHeightFraction,
    wrapContent: Boolean = false,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(200)),
        exit  = fadeOut(animationSpec = tween(200))
    ) {
        // Phone Back closes the sheet, not the page behind it. Declared inside, so it is
        // registered when the sheet opens and wins over the navigation's own Back.
        BackHandler(enabled = visible) { onDismiss() }
        // Scrim — tap to dismiss
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onDismiss() }
        ) {
            val portrait = maxHeight > maxWidth
            // Sheet panel — slides up independently
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(320)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(260)
                ),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = SheetMaxWidth)
                        .fillMaxWidth(if (portrait) 0.94f else SheetWidthFraction)
                        .then(
                            if (wrapContent) Modifier.wrapContentHeight()
                            // Upright the screen is tall, so the usual 58% would leave a big empty sheet around a short
                            // message: the standard sheets get a height that fits their content (taller ones, like the paywall, keep theirs)
                            else if (portrait && heightFraction == SheetHeightFraction) Modifier.height(maxOf(maxHeight * 0.34f, 340.dp).coerceAtMost(maxHeight * 0.8f))
                            // the paywall holds two plan cards: taller than the others, but still fitted to its content
                            else if (portrait && heightFraction == PaywallSheetHeightFraction) Modifier.height(maxOf(maxHeight * 0.5f, 465.dp).coerceAtMost(maxHeight * 0.85f))
                            else Modifier.fillMaxHeight(heightFraction)
                        )
                        .drawBehind {
                            drawRoundRect(Color(0xFFC9B8FF), Offset(0f, -6.dp.toPx()), size, CornerRadius(32.dp.toPx()))
                        }
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFEFE9FF), Color(0xFFFFF1E2)))) // soft lavender to peach, not plain white
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { /* consume */ }
                ) {
                    SheetPlayBackdrop(Modifier.matchParentSize())
                    Column(
                        modifier = if (wrapContent) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Drag handle
                        Spacer(modifier = Modifier.height(Dimens8))
                        Box(
                            modifier = Modifier
                                .width(DragHandleWidth)
                                .height(DragHandleHeight)
                                .clip(RoundedCornerShape(100f))
                                .background(Color(0xFFD5CBF7))
                        )
                        Spacer(modifier = Modifier.height(Dimens4))

                        // Sheet content
                        CompositionLocalProvider(LocalSheetPortrait provides portrait) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

/** Round candy close button used by the access sheets. */
@Composable
fun SheetCloseButton(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { com.example.myapplication.utils.AudioPlayerManager.playSoundBtnBack(); onDismiss() }
            .padding(bottom = 3.dp)
            .drawBehind { drawCircle(Color(0xFFC9B8FF), radius = size.minDimension / 2f, center = Offset(size.width / 2f, size.height / 2f + 3.dp.toPx())) }
            .background(Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = Color(0xFF5532D2),
            modifier = Modifier.size(18.dp)
        )
    }
}

private data class SheetDoodle(val text: String, val x: Float, val y: Float, val size: Int, val rot: Float, val color: Long)

// Soft learning doodles (letters, numbers, a star, a plus) scattered around the edges of the sheet, behind the text
private val SheetDoodles = listOf(
    SheetDoodle("A", -0.86f, -0.50f, 46, -14f, 0xFFFFC970),
    SheetDoodle("B", -0.7f, 0.86f, 40, 10f, 0xFFB9A6FF),
    SheetDoodle("1", 0.9f, 0.66f, 44, 12f, 0xFF8EE3B2),
    SheetDoodle("2", -0.93f, 0.66f, 36, -8f, 0xFF8ED0FF),
    SheetDoodle("★", 0.92f, 0.9f, 40, 16f, 0xFFFFD84D),
    SheetDoodle("+", 0.55f, -0.62f, 34, 0f, 0xFFFF9EC0),
    SheetDoodle("abc", 0.12f, 0.93f, 30, -6f, 0xFF8ED0FF),
    SheetDoodle("C", 0.45f, 0.95f, 34, 14f, 0xFFFF9EC0),
    SheetDoodle("3", -0.35f, -0.88f, 32, 8f, 0xFFB9A6FF),
)

@Composable
private fun SheetPlayBackdrop(modifier: Modifier = Modifier) {
    Box(modifier) {
        SheetDoodles.forEach { d ->
            Text(
                text = d.text,
                style = TextStyle(fontSize = d.size.sp, color = Color(d.color).copy(alpha = 0.26f)).baloo(),
                modifier = Modifier
                    .align(BiasAlignment(d.x, d.y))
                    .graphicsLayer { rotationZ = d.rot }
            )
        }
    }
}
