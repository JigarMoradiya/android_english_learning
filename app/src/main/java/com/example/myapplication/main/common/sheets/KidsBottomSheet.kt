package com.example.myapplication.main.common.sheets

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
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.DragHandleHeight
import com.example.myapplication.ui.theme.AppDimens.DragHandleWidth
import com.example.myapplication.ui.theme.AppDimens.SheetHeightFraction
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
                            else Modifier.fillMaxHeight(heightFraction)
                        )
                        .drawBehind {
                            drawRoundRect(Color(0xFFC9B8FF), Offset(0f, -6.dp.toPx()), size, CornerRadius(32.dp.toPx()))
                        }
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(Color.White)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { /* consume */ }
                ) {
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
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onDismiss() }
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
