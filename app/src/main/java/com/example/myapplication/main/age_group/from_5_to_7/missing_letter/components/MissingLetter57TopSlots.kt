package com.example.myapplication.main.age_group.from_5_to_7.missing_letter.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.myapplication.main.age_group.from_5_to_7.missing_letter.view_model.MissingLetterViewModel57
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.DragLetterBoxSize
import com.example.myapplication.ui.theme.AppDimens.DragLetterBoxSizeTop
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.ui.theme.PrimaryGreenLight
import com.example.myapplication.utils.AudioPlayerManager


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordTopSlots(viewModel: MissingLetterViewModel57, boxTop: Dp = DragLetterBoxSizeTop, wrapPerRow: Int = 0) {

    val dropped = viewModel.dropped
    val fixed = viewModel.fixedIndices

    val items: @Composable () -> Unit = {

        dropped.forEachIndexed { index, item ->

            val isFixed = fixed.contains(index)

            var boxPos by remember { mutableStateOf(Offset.Zero) }
            val isDragging = viewModel.dragging == item
            val showError = viewModel.uiState.showError
            val isWrongSlot = viewModel.uiState.wrongSlots.contains(index)

            val shakeAnim = remember { Animatable(0f) }
            LaunchedEffect(showError) {
                if (showError && isWrongSlot && item != null) {
                    repeat(3) {
                        shakeAnim.animateTo(8f, animationSpec = tween(65))
                        shakeAnim.animateTo(-8f, animationSpec = tween(65))
                    }
                }
                shakeAnim.snapTo(0f)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier){
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset { IntOffset(shakeAnim.value.toInt(), 0) }

                        // ⭐ keep position tracking
                        .onGloballyPositioned {
                            boxPos = it.positionInRoot()
                            viewModel.updateSlotRect(index, it.boundsInRoot())
                        }

                        // ⭐ drag movement (same logic)
                        .offset {
                            if (isDragging && viewModel.dragPosition != null) {
                                IntOffset(
                                    (viewModel.dragPosition!!.x - boxPos.x - 20).toInt(),
                                    (viewModel.dragPosition!!.y - boxPos.y - 20).toInt()
                                )
                            } else IntOffset.Zero
                        }

                        .zIndex(if (isDragging) 1f else 0f)

                        // ⭐ DRAG ENABLE
                        .pointerInput(item, isFixed, viewModel.uiState.showSuccess) {

                            if (item != null && !isFixed && !viewModel.uiState.showSuccess) {

                                detectDragGestures(

                                    onDragStart = { touch ->
                                        viewModel.dragging = item
                                        viewModel.dragPosition = boxPos + touch
                                        viewModel.dragFromIndex = index
                                        viewModel.removeError()
                                    },

                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        viewModel.dragPosition = (viewModel.dragPosition ?: Offset.Zero) + dragAmount
                                    },

                                    onDragEnd = {
                                        AudioPlayerManager.playSoundDragItem()
                                        val end = viewModel.dragPosition ?: Offset.Zero

                                        val targetIndex =
                                            viewModel.slotRects.entries.firstOrNull { entry ->
                                                val rect = entry.value.inflate(20f)   // 👈 increase touch area
                                                rect.contains(end)
                                            }?.key
                                        if (targetIndex != null && targetIndex != index) {
                                            // ❌ TARGET FILLED → RETURN BACK
                                            if (viewModel.dropped[targetIndex] != null) {

                                                val fromIndex = viewModel.dragFromIndex

                                                if (fromIndex != null) {
                                                    // just restore (no place)
                                                    viewModel.restoreToSlot(item, fromIndex)
                                                } else {
                                                    viewModel.returnToPool(item, index)
                                                }
                                            }

                                            // ✅ TARGET EMPTY → MOVE
                                            else {
                                                viewModel.clearSlot(index)
                                                viewModel.place(item, targetIndex)
                                                viewModel.validate()
                                            }

                                        } else {
                                            viewModel.returnToPool(item, index)
                                        }

                                        viewModel.clearDrag()
                                    }
                                )
                            }
                        }
                        .background(if (isFixed) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.45f), RoundedCornerShape(Dimens12))
                        .size(boxTop)
                ) {

                    // 🔤 LETTER
                    Text(
                        text = item?.letter ?: "",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = (boxTop.value * 0.75).sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isFixed -> Color.DarkGray
                            isWrongSlot && item != null -> Color.Red
                            else -> PrimaryBlue
                        }
                    )

                }

                Spacer(modifier = Modifier.height(Dimens2))

                // ➖ UNDERLINE (MAIN UI CHANGE)
                if (!isFixed){
                    Box(
                        modifier = Modifier
                            .width(boxTop)
                            .height(Dimens2)
                            .background(Color(0xFF8A5A3C))
                    )
                }
            }

        }
    }

    if (wrapPerRow > 0) {
        // Upright: a long word wraps onto a second line, centred
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            maxItemsInEachRow = wrapPerRow
        ) { items() }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens12),
            verticalAlignment = Alignment.CenterVertically
        ) { items() }
    }
}
