package com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.myapplication.main.age_group.from_3_to_5.drag_and_drop_word.view_model.DragDropWordViewModel35
import com.example.myapplication.main.age_group.from_3_to_5.missing_letter.view_model.LetterItem
import com.example.myapplication.main.common.BlockState
import com.example.myapplication.main.common.CubbyState
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay

// Drag & Drop Word (3-5) on a rose wall and a wooden table: the picture card stands on the table at the
// left, the word is built in carved grooves in the table, and chunky candy letter tiles wait below.
// The drag logic (hit-testing, snapping back, validating) lives in [DragDropWordViewModel35].
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DragDrop35Room(viewModel: DragDropWordViewModel35, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight
        val w = maxWidth
        val n = viewModel.dropped.size.coerceAtLeast(1)
        if (isPortraitNow()) {
            // Upright: the picture card leans on the wall in the middle, the word grooves sit in the table under it
            // (wrapped to two lines when the word is long) and the letter tiles wait at the bottom of the table.
            // Everything is sized from the measured width and height; the drag logic is the same.
            val headerH = 118.dp
            val slotsPerRow = if (n <= 5) n else (n + 1) / 2
            val slotRows = (n + slotsPerRow - 1) / slotsPerRow
            val slotP = minOf(h * 0.13f, w * 0.88f / (slotsPerRow + 0.22f * (slotsPerRow - 1)))
            val tileCount = n  // as many tiles as the word has letters (the pool shrinks as tiles are placed, the tile size must not)
            val tilesPerRow = if (tileCount <= 5) tileCount else (tileCount + 1) / 2
            val tileP = minOf(h * 0.14f, w * 0.88f / (tilesPerRow + 0.22f * (tilesPerRow - 1)))
            val picP = minOf(w * 0.58f, h * 0.5f - headerH - 12.dp).coerceAtLeast(80.dp)
            val imageP = getImageResFromWord(viewModel.targetWord)

            if (imageP != null) {
                Box(
                    Modifier
                        .offset(x = (w - picP) / 2, y = h * 0.52f - picP)
                        .size(picP)
                        .rotate(-2.5f)
                        .contactShadow()
                        .drawBehind {
                            drawRoundRect(Color(0xFFE0568B).compositeOver(Color(0x66000000)), Offset(0f, 8.dp.toPx()), size, CornerRadius(picP.toPx() * 0.14f))
                        }
                        .background(Color.White, RoundedCornerShape(picP * 0.14f))
                        .border(3.dp, Color(0xFFFFC9DA), RoundedCornerShape(picP * 0.14f))
                        .padding(picP * 0.07f),
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(imageP), contentDescription = null, modifier = Modifier.fillMaxSize())
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(slotP * 0.22f, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(slotP * 0.22f),
                maxItemsInEachRow = slotsPerRow,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .offset(y = h * 0.605f - (slotP * slotRows + slotP * 0.22f * (slotRows - 1)) / 2)
            ) {
                viewModel.dropped.forEachIndexed { index, item ->
                    SlotCubby(viewModel, index, item, slotP)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(tileP * 0.22f, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(tileP * 0.22f),
                maxItemsInEachRow = tilesPerRow,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .offset(y = -(h * 0.04f))
            ) {
                viewModel.letters.forEachIndexed { i, item ->
                    PoolBlock(viewModel, item, i, tileP)
                }
            }
            return@BoxWithConstraints
        }
        val slot = minOf(h * 0.21f, w * 0.56f / (n + 0.22f * (n - 1)))
        val tile = minOf(h * 0.19f, w * 0.1f)
        val image = getImageResFromWord(viewModel.targetWord)
        val pic = minOf(h * 0.36f, w * 0.2f)

        // Picture card, standing on the table and leaning on the wall
        if (image != null) {
            Box(
                Modifier
                    .offset(x = w * 0.2f - pic / 2, y = h * 0.67f - pic)
                    .size(pic)
                    .rotate(-2.5f)
                    .contactShadow()
                    .drawBehind {
                        drawRoundRect(Color(0xFFE0568B).compositeOver(Color(0x66000000)), Offset(0f, 8.dp.toPx()), size, CornerRadius(pic.toPx() * 0.14f))
                    }
                    .background(Color.White, RoundedCornerShape(pic * 0.14f))
                    .border(3.dp, Color(0xFFFFC9DA), RoundedCornerShape(pic * 0.14f))
                    .padding(pic * 0.07f),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(image), contentDescription = null, modifier = Modifier.fillMaxSize())
            }
        }

        // Word grooves, carved into the table at the right
        Row(
            horizontalArrangement = Arrangement.spacedBy(slot * 0.22f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = w * 0.17f, y = h * 0.6f - slot / 2)
        ) {
            viewModel.dropped.forEachIndexed { index, item ->
                SlotCubby(viewModel, index, item, slot)
            }
        }

        // Letter tiles waiting on the table, along the bottom
        Row(
            horizontalArrangement = Arrangement.spacedBy(tile * 0.22f),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .height(tile * 1.15f)
                .offset(y = -(h * 0.045f))
        ) {
            viewModel.letters.forEachIndexed { i, item ->
                PoolBlock(viewModel, item, i, tile)
            }
        }
    }
}

private val CandyPalette = listOf(
    Color(0xFFFF6F91), Color(0xFF4DA3FF), Color(0xFFFFB02E), Color(0xFF3CCF6E), Color(0xFF9C5BD6), Color(0xFFFF8A3D)
)

private fun Color.compositeOver(bg: Color): Color {
    val a = bg.alpha
    return Color(red * (1 - a) + bg.red * a, green * (1 - a) + bg.green * a, blue * (1 - a) + bg.blue * a, 1f)
}

/** A candy letter tile: lit gradient face, a darker lip underneath and a white letter. */
@Composable
private fun CandyLetter(letter: String, size: Dp, colorIndex: Int, state: BlockState = BlockState.Normal) {
    val base = when (state) {
        BlockState.Wrong -> Color(0xFFFF6B5E)
        BlockState.Right -> Color(0xFF3CCF6E)
        BlockState.Normal -> CandyPalette[colorIndex.mod(CandyPalette.size)]
    }
    val lip = base.compositeOver(Color(0x66000000))
    val shape = RoundedCornerShape(size * 0.2f)
    Box(
        Modifier
            .size(size)
            .contactShadow()
            .drawBehind { drawRoundRect(lip, Offset(0f, size.toPx() * 0.09f), this.size, CornerRadius(size.toPx() * 0.2f)) }
            .clip(shape)
            .background(Brush.verticalGradient(listOf(base.compositeOver(Color(0x55FFFFFF)), base))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = (size.value * 0.58f).sp,
            color = Color.White
        )
    }
}

/** A bouncing coral arrow above a tile, pointing down toward the tile pool. */
@Composable
private fun DownArrowHint(size: Dp, modifier: Modifier = Modifier) {
    val bounce by rememberInfiniteTransition(label = "hint").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "bounce"
    )
    val a = size * 0.42f
    Canvas(
        modifier
            .offset(y = -(a * 1.05f) + a * 0.25f * bounce)
            .size(a, a * 1.1f)
    ) {
        val w = this.size.width
        val h = this.size.height
        val arrow = Path().apply {
            moveTo(w * 0.32f, 0f); lineTo(w * 0.68f, 0f); lineTo(w * 0.68f, h * 0.48f)
            lineTo(w, h * 0.48f); lineTo(w * 0.5f, h); lineTo(0f, h * 0.48f); lineTo(w * 0.32f, h * 0.48f); close()
        }
        drawPath(arrow, Color.White, style = Stroke(w * 0.2f, join = StrokeJoin.Round))
        drawPath(arrow, Color(0xFFFF5A4D))
        drawPath(arrow, Color(0xFFFF5A4D), style = Stroke(w * 0.06f, join = StrokeJoin.Round))
    }
}

/** A groove carved into the table: dark inside with a soft top shadow, a dashed cream outline while empty. */
@Composable
private fun TableGroove(size: Dp, empty: Boolean) {
    Canvas(Modifier.size(size)) {
        val r = CornerRadius(size.toPx() * 0.2f)
        drawRoundRect(Color(0x40FFF4DA), Offset(0f, 2.dp.toPx()), this.size, r) // lit lower edge
        drawRoundRect(Color(0xFF9A6234), Offset.Zero, this.size, r)
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent), 0f, this.size.height * 0.5f),
            Offset.Zero, this.size, r
        )
        if (empty) {
            val inset = size.toPx() * 0.12f
            drawRoundRect(
                Color(0xB3FFF4DA), Offset(inset, inset), Size(this.size.width - 2 * inset, this.size.height - 2 * inset), CornerRadius(size.toPx() * 0.12f),
                style = Stroke(size.toPx() * 0.035f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(size.toPx() * 0.1f, size.toPx() * 0.07f)))
            )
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

    // Hint: the whole word is in but wrong and the child has done nothing for a few seconds. Every wrong
    // letter gets a bouncing arrow that points down to the tiles, meaning "move me back down".
    var hintOn by remember { mutableStateOf(false) }
    LaunchedEffect(showError) {
        hintOn = false
        if (showError) {
            delay(3000)
            hintOn = true
        }
    }
    val isWrongLetter = item != null && item.letter != viewModel.targetWord.getOrNull(index)?.toString()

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
        Box(contentAlignment = Alignment.Center) {
            TableGroove(cubby, empty = item == null)
            if (item != null) {
                CandyLetter(
                    item.letter, cubby * 0.9f, item.letter.firstOrNull()?.code ?: index,
                    if (state == CubbyState.Wrong) BlockState.Wrong else if (state == CubbyState.Right) BlockState.Right else BlockState.Normal
                )
            }
            if (hintOn && isWrongLetter && showError && !isDragging) {
                DownArrowHint(cubby, Modifier.align(Alignment.TopCenter))
            }
        }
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
        CandyLetter(item.letter, block, item.letter.firstOrNull()?.code ?: index)
    }
}
