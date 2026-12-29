package com.example.myapplication.main.age_group.from_3_to_5.missing_letter.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.LetterItem
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.MissingLetterViewModel35
import com.example.myapplication.main.common.PartyBalloon
import com.example.myapplication.main.common.PartyPennant
import com.example.myapplication.main.common.PennantState
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.rememberSceneTime
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.flow.first
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// Missing Letter on the shared "balloon party" look: the word hangs as pennant flags on a bunting
// string, the letters are balloons. The drag logic itself (hit-testing, snapping back, validating)
// is unchanged and lives in [MissingLetterViewModel35].
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MissingLetter35Party(viewModel: MissingLetterViewModel35, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val time by rememberSceneTime()
    // Each balloon on screen gets its own colour: red, blue, purple, yellow, pink (green is lost on the grass)
    val balloonColors = remember { mutableMapOf<String, Int>() }
    fun colorOf(item: LetterItem) = balloonColors.getOrPut(item.id) { listOf(0, 1, 4, 2, 5)[balloonColors.size % 5] }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight
        val w = maxWidth
        val flag = minOf(h * 0.26f, w * 0.115f)
        val balloon = minOf(h * 0.2f, w * 0.095f)
        val image = getImageResFromWord(viewModel.targetWord)

        if (isPortraitNow()) {
            // Upright: the picture in its frame, the word as pennant flags (two strings when the word is long) and
            // the balloons wrapped in rows underneath, all spread over the height under the header.
            val headerH = 118.dp
            val n = viewModel.dropped.size.coerceAtLeast(1)
            val perRow = if (n <= 5) n else (n + 1) / 2
            val flagP = minOf(h * 0.12f, w * 0.9f / (perRow + 0.14f * (perRow - 1)))
            // the pool shrinks as balloons are used, so its size must not depend on how many are left
            val balloonP = minOf(h * 0.115f, w * 0.23f)
            val picP = minOf(w * 0.52f, (h - headerH) * 0.3f)

            Column(
                Modifier.fillMaxSize().padding(top = headerH, bottom = h * 0.03f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Picture in a photo frame, tilted a little
                if (image != null) {
                    Box(
                        Modifier
                            .rotate(-4f)
                            .shadow(8.dp, RoundedCornerShape(14.dp))
                            .background(Color.White, RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Image(
                            painter = painterResource(image),
                            contentDescription = null,
                            modifier = Modifier.size(picP)
                        )
                    }
                }

                // Word as pennant flags on a string
                Column(verticalArrangement = Arrangement.spacedBy(flagP * 0.2f)) {
                    viewModel.dropped.withIndex().toList().chunked(perRow).forEach { rowItems ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            Canvas(Modifier.fillMaxWidth().height(flagP * 0.5f)) {
                                val sag = size.height * 0.5f
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(size.width * 0.02f, 0f)
                                    quadraticBezierTo(size.width * 0.5f, sag, size.width * 0.98f, 0f)
                                }
                                drawPath(path, Color(0xFF8A5A33), style = androidx.compose.ui.graphics.drawscope.Stroke(size.height * 0.06f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(flagP * 0.14f), verticalAlignment = Alignment.Top) {
                                rowItems.forEach { (index, item) ->
                                    SlotPennant(viewModel, index, item, flagP)
                                }
                            }
                        }
                    }
                }

                // Letters as balloons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(balloonP * 0.28f, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(balloonP * 0.1f),
                    maxItemsInEachRow = 3,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                ) {
                    viewModel.letters.forEachIndexed { i, item ->
                        key(item.id) { PoolBalloon(viewModel, item, i, balloonP, time, colorOf(item)) }
                    }
                }
            }
            return@BoxWithConstraints
        }

        Row(Modifier.fillMaxSize().padding(top = h * 0.16f), verticalAlignment = Alignment.Top) {
            // Picture in a photo frame, tilted a little
            if (image != null) {
                Box(Modifier.weight(0.28f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    Box(
                        Modifier
                            .padding(top = h * 0.06f)
                            .rotate(-4f)
                            .shadow(8.dp, RoundedCornerShape(14.dp))
                            .background(Color.White, RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Image(
                            painter = painterResource(image),
                            contentDescription = null,
                            modifier = Modifier.size(minOf(h * 0.42f, w * 0.2f))
                        )
                    }
                }
            }

            Column(
                Modifier.weight(if (image != null) 0.72f else 1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Word as pennant flags on a string ─────────────────────────────
                Box(Modifier.fillMaxWidth().padding(top = h * 0.03f), contentAlignment = Alignment.TopCenter) {
                    Canvas(Modifier.fillMaxWidth().height(flag * 0.5f)) {
                        val sag = size.height * 0.5f
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.02f, 0f)
                            quadraticBezierTo(size.width * 0.5f, sag, size.width * 0.98f, 0f)
                        }
                        drawPath(path, Color(0xFF8A5A33), style = androidx.compose.ui.graphics.drawscope.Stroke(size.height * 0.06f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(flag * 0.14f), verticalAlignment = Alignment.Top) {
                        viewModel.dropped.forEachIndexed { index, item ->
                            SlotPennant(viewModel, index, item, flag)
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── Letters as balloons ───────────────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(balloon * 0.28f),
                    modifier = Modifier.padding(bottom = h * 0.06f)
                ) {
                    viewModel.letters.forEachIndexed { i, item ->
                        key(item.id) { PoolBalloon(viewModel, item, i, balloon, time, colorOf(item)) }
                    }
                }
            }
        }
        // Keep `density` referenced so recomposition tracks density changes
        if (density.density < 0f) Spacer(Modifier)
    }
}

@Composable
private fun SlotPennant(viewModel: MissingLetterViewModel35, index: Int, item: LetterItem?, flag: androidx.compose.ui.unit.Dp) {
    val density = LocalDensity.current
    var boxPos by remember { mutableStateOf(Offset.Zero) }
    val isFixed = viewModel.fixedIndices.contains(index)
    val isDragging = viewModel.dragging == item && item != null
    val showError = viewModel.uiState.showError
    val isWrong = viewModel.uiState.wrongSlots.contains(index) && item != null
    val flagPx = with(density) { flag.toPx() }

    val shake = remember { Animatable(0f) }
    LaunchedEffect(showError) {
        if (showError && isWrong) {
            repeat(3) {
                shake.animateTo(8f, tween(65))
                shake.animateTo(-8f, tween(65))
            }
        }
        shake.snapTo(0f)
    }

    val state = when {
        item == null -> PennantState.Empty
        isFixed -> PennantState.Fixed
        viewModel.uiState.showSuccess -> PennantState.Right
        isWrong -> PennantState.Wrong
        else -> PennantState.Filled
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
                if (isDragging && dp != null) IntOffset((dp.x - boxPos.x - flagPx / 2).toInt(), (dp.y - boxPos.y - flagPx / 2).toInt())
                else IntOffset.Zero
            }
            .zIndex(if (isDragging) 2f else 0f)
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
                            val target = viewModel.slotRects.entries.firstOrNull { it.value.inflate(20f).contains(end) }?.key
                            if (target != null && target != index) {
                                if (viewModel.dropped[target] != null) {
                                    val from = viewModel.dragFromIndex
                                    if (from != null) viewModel.restoreToSlot(item, from) else viewModel.returnToPool(item, index)
                                } else {
                                    viewModel.clearSlot(index)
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
        PartyPennant(item?.letter, flag, state)
    }
}

@Composable
private fun PoolBalloon(
    viewModel: MissingLetterViewModel35,
    item: LetterItem,
    index: Int,
    balloon: androidx.compose.ui.unit.Dp,
    time: Float,
    colorIndex: Int
) {
    val density = LocalDensity.current
    var boxPos by remember { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val isDragging = viewModel.dragging == item
    val balloonPx = with(density) { balloon.toPx() }

    // A wrong letter that was sent back from its flag: it flies from the flag down to this spot in the tray, then
    // wiggles and pops a little so the child sees where it went.
    val from = remember(item.id) { viewModel.returnFrom[item.id] }
    val fly = remember(item.id) { Animatable(if (from != null) 1f else 0f) }
    val pulse = remember(item.id) { Animatable(0f) }
    var shown by remember(item.id) { mutableStateOf(from == null) }
    LaunchedEffect(item.id) {
        if (from == null) return@LaunchedEffect
        viewModel.clearReturn(item.id)
        snapshotFlow { boxSize }.first { it != IntSize.Zero } // wait until the tray has placed it
        shown = true
        fly.animateTo(0f, tween(650, easing = FastOutSlowInEasing))
        repeat(2) {
            pulse.animateTo(1f, tween(130))
            pulse.animateTo(-1f, tween(130))
        }
        pulse.animateTo(0f, tween(100))
    }

    Box(
        Modifier
            .onGloballyPositioned {
                boxPos = it.positionInRoot()
                boxSize = it.size
            }
            .offset {
                val dp = viewModel.dragPosition
                if (isDragging && dp != null) {
                    IntOffset((dp.x - boxPos.x - balloonPx / 2).toInt(), (dp.y - boxPos.y - balloonPx / 2).toInt())
                } else {
                    // Floats gently while waiting to be picked
                    var x = 0
                    var y = (sin(time * 1.6f + index * 1.3f) * 5.dp.toPx()).toInt()
                    if (from != null && fly.value > 0f) {
                        val cx = boxPos.x + boxSize.width / 2f
                        val cy = boxPos.y + boxSize.height / 2f
                        x += ((from.x - cx) * fly.value).toInt()
                        y += ((from.y - cy) * fly.value - sin(fly.value * PI.toFloat()) * 36.dp.toPx()).toInt()
                    }
                    IntOffset(x, y)
                }
            }
            .zIndex(if (isDragging || fly.value > 0f) 2f else 0f)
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
                            viewModel.place(item, target)
                            viewModel.validate()
                        } else {
                            viewModel.fallbackReturn(item)
                        }
                        viewModel.clearDrag()
                    }
                )
            }
            .graphicsLayer {
                alpha = if (shown) 1f else 0f
                val pop = 1f + 0.2f * abs(pulse.value)
                scaleX = pop
                scaleY = pop
                rotationZ = pulse.value * 9f
            }
    ) {
        PartyBalloon(item.letter, balloon, colorIndex = colorIndex)
    }
}
