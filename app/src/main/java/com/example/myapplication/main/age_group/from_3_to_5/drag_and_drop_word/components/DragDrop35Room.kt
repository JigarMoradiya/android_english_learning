package com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word.view_model.DragDropWordViewModel35
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.LetterItem
import com.example.myapplication.main.common.BlockState
import com.example.myapplication.main.common.CubbyState
import com.example.myapplication.main.common.ShelfCubby
import com.example.myapplication.main.common.ToyBlock
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.utils.AudioPlayerManager

// Drag & Drop Word on the toy playroom look: the word is built in the cubby-holes of a wooden shelf,
// the letters are chunky alphabet blocks lying on the rug. The drag logic (hit-testing, snapping
// back, validating) is unchanged and lives in [DragDropWordViewModel35].
@Composable
fun DragDrop35Room(viewModel: DragDropWordViewModel35, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight
        val w = maxWidth
        val n = viewModel.dropped.size.coerceAtLeast(1)
        val cubby = minOf(h * 0.22f, w * 0.88f / (n + 0.25f * (n - 1)))
        val block = minOf(h * 0.2f, w * 0.11f)
        val image = getImageResFromWord(viewModel.targetWord)

        Column(Modifier.fillMaxSize().padding(top = h * 0.15f), horizontalAlignment = Alignment.CenterHorizontally) {
            // Picture hung on the wall in a frame, to the side of the shelf's top
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                if (image != null) {
                    Box(
                        Modifier
                            .rotate(3f)
                            .shadow(8.dp, RoundedCornerShape(12.dp))
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Image(painterResource(image), contentDescription = null, modifier = Modifier.size(minOf(h * 0.26f, w * 0.14f)))
                    }
                }
            }

            Spacer(Modifier.height(h * 0.03f))

            // ── Shelf: a plank under the cubby-holes ───────────────────────────────
            Box(contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier
                        .width(cubby * (n + 0.25f * (n - 1)) + 36.dp)
                        .height(cubby * 1.1f + 26.dp)
                        .shadow(6.dp, RoundedCornerShape(10.dp))
                        .background(Color(0xFFD9A15A), RoundedCornerShape(10.dp))
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(cubby * 0.25f),
                    modifier = Modifier.padding(bottom = 18.dp)
                ) {
                    viewModel.dropped.forEachIndexed { index, item ->
                        SlotCubby(viewModel, index, item, cubby)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // ── Blocks lying on the rug ────────────────────────────────────────────
            Row(
                horizontalArrangement = Arrangement.spacedBy(block * 0.25f),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(block * 1.2f).padding(bottom = h * 0.06f)
            ) {
                viewModel.letters.forEachIndexed { i, item ->
                    PoolBlock(viewModel, item, i, block)
                }
            }
        }
    }
}

@Composable
private fun SlotCubby(viewModel: DragDropWordViewModel35, index: Int, item: LetterItem?, cubby: Dp) {
    val density = LocalDensity.current
    var boxPos by remember { mutableStateOf(Offset.Zero) }
    val isDragging = viewModel.dragging == item && item != null
    val cubbyPx = with(density) { cubby.toPx() }
    val showError = viewModel.uiState.showError

    // Whole-word wrong: every block shakes
    val shake = remember { Animatable(0f) }
    LaunchedEffect(showError) {
        if (showError && item != null) {
            repeat(3) {
                shake.animateTo(8f, tween(65))
                shake.animateTo(-8f, tween(65))
            }
        }
        shake.snapTo(0f)
    }

    val state = when {
        item == null -> CubbyState.Empty
        viewModel.uiState.showSuccess -> CubbyState.Right
        showError -> CubbyState.Wrong
        else -> CubbyState.Filled
    }

    Box(
        Modifier
            .offset { IntOffset(shake.value.toInt(), 0) }
            .onGloballyPositioned {
                boxPos = it.positionInRoot()
                viewModel.updateSlotRect(index, it.boundsInRoot())
            }
            .offset {
                val dp = viewModel.dragPosition
                if (isDragging && dp != null) IntOffset((dp.x - boxPos.x - cubbyPx / 2).toInt(), (dp.y - boxPos.y - cubbyPx / 2).toInt())
                else IntOffset.Zero
            }
            .zIndex(if (isDragging) 2f else 0f)
            .pointerInput(item, viewModel.uiState.showSuccess) {
                if (item != null && !viewModel.uiState.showSuccess) {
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
                            val target = viewModel.slotRects.entries.firstOrNull { it.value.inflate(20f).contains(end) }?.key
                            if (target != null && target != index) {
                                if (viewModel.dropped[target] != null) {
                                    val from = viewModel.dragFromIndex
                                    if (from != null) viewModel.restoreToSlot(item, from) else viewModel.returnToPool(item, index)
                                } else {
                                    viewModel.clearSlot(index)
                                    AudioPlayerManager.playThemeSound("room_clack")
                                    viewModel.place(item, target)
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
    ) {
        ShelfCubby(item?.letter, cubby, state, colorIndex = item?.letter?.firstOrNull()?.code ?: index)
    }
}

@Composable
private fun PoolBlock(viewModel: DragDropWordViewModel35, item: LetterItem, index: Int, block: Dp) {
    val density = LocalDensity.current
    var boxPos by remember { mutableStateOf(Offset.Zero) }
    val isDragging = viewModel.dragging == item
    val blockPx = with(density) { block.toPx() }
    // Each block rests at its own slight angle, like it was tossed there
    val tilt = remember(item) { (((item.letter.firstOrNull()?.code ?: index) * 37 % 13) - 6).toFloat() }

    Box(
        Modifier
            .onGloballyPositioned { boxPos = it.positionInRoot() }
            .offset {
                val dp = viewModel.dragPosition
                if (isDragging && dp != null) IntOffset((dp.x - boxPos.x - blockPx / 2).toInt(), (dp.y - boxPos.y - blockPx / 2).toInt())
                else IntOffset.Zero
            }
            .rotate(if (isDragging) 0f else tilt)
            .zIndex(if (isDragging) 2f else 0f)
            .pointerInput(item) {
                detectDragGestures(
                    onDragStart = { touch ->
                        viewModel.dragging = item
                        viewModel.dragPosition = boxPos + touch
                        viewModel.removeError()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        viewModel.dragPosition = (viewModel.dragPosition ?: Offset.Zero) + dragAmount
                    },
                    onDragEnd = {
                        val end = viewModel.dragPosition ?: Offset.Zero
                        val target = viewModel.slotRects.entries.firstOrNull { it.value.inflate(20f).contains(end) }?.key
                        if (target != null && viewModel.dropped[target] == null) {
                            AudioPlayerManager.playSoundDragItem()
                            AudioPlayerManager.playThemeSound("room_clack")
                                    viewModel.place(item, target)
                            viewModel.validate()
                        } else {
                            viewModel.fallbackReturn(item)
                        }
                        viewModel.clearDrag()
                    }
                )
            }
    ) {
        ToyBlock(item.letter, block, colorIndex = item.letter.firstOrNull()?.code ?: index, state = BlockState.Normal)
    }
}
