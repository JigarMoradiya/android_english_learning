package com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image.components.PlayPictureRow
import com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image.components.drawThickDrag
import com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image.components.drawThickMatched
import com.example.myapplication.main.age_group.from_3_to_5.match_letter_with_image.view_model.MatchLetterWithImageViewModel
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens3
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.MatchLetterBoxSize
import com.example.myapplication.ui.theme.AppDimens.isLargeTablet
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.kidsColors

// Content first: big letter tiles on top, big picture cards below, a thick coloured line between them.
// The page behind is a quiet notebook sheet, so nothing competes with the letters and pictures.
@Composable
fun MatchContent(
    viewModel: MatchLetterWithImageViewModel,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState

    // Root coordinate holder: all line endpoints are measured in this box
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val shuffledColors = remember(uiState.batchLetters) { kidsColors.shuffled() }
    fun colorOf(letter: String): Color {
        val i = uiState.batchLetters.indexOfFirst { it.first == letter }.coerceAtLeast(0)
        return shuffledColors[i % shuffledColors.size]
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { rootCoords = it }
    ) {
        val portrait = isPortraitNow()
        val n = uiState.batchLetters.size.coerceAtLeast(1)
        val usableH = maxHeight - 56.dp // the header sits above the letters
        val gapRatio = 0.3f
        val byWidth = maxWidth * 0.94f / (n + gapRatio * (n - 1))
        // Upright: the letters are a column on the left and the pictures a column on the right, one pair per line
        // (so each is big), with the line drawn across between them. The header is two lines tall here.
        val portraitTop = 118.dp
        val rowH = (maxHeight - portraitTop - 8.dp) / n
        // Phones: smaller letter tiles, so the space between letters and pictures (where the line is drawn) is taller
        val tile = if (portrait) minOf(rowH * 0.86f, maxWidth * 0.3f) else minOf(usableH * (if (isTablet) 0.34f else 0.27f), byWidth)
        val card = if (portrait) minOf(rowH / 1.3f, maxWidth * 0.3f) else minOf(usableH * 0.36f, byWidth)
        val tileGap = tile * gapRatio
        val cardGap = card * gapRatio

        // Lines
        Canvas(modifier = Modifier.matchParentSize()) {
            drawThickMatched(
                matchedOrder = uiState.matchedOrder,
                letterPositions = uiState.letterPositions,
                imagePositions = uiState.imagePositions,
                colorOf = { colorOf(it) }
            )
            val dragging = uiState.draggingLetter
            drawThickDrag(
                start = viewModel.dragStart,
                end = viewModel.dragEnd,
                color = if (dragging != null) colorOf(dragging) else Color.Black
            )
        }

        @Composable
        fun LetterTile(letter: String) {
            val tileColor = colorOf(letter)
            val isMatched = uiState.matchedLetters.contains(letter)
            val isDragging = uiState.draggingLetter == letter

            Box(modifier = Modifier.size(tile), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shadow(elevation = if (isDragging) 12.dp else 6.dp, shape = RoundedCornerShape(tile * 0.2f))
                        .clip(RoundedCornerShape(tile * 0.2f))
                        .background(tileColor)
                        .graphicsLayer { alpha = if (isMatched) 0.55f else 1f }
                        .onGloballyPositioned { coords ->
                            val root = rootCoords ?: return@onGloballyPositioned
                            val pos = root.localPositionOf(coords, Offset.Zero)
                            val sz = coords.size
                            viewModel.updateLetterPosition(
                                letter,
                                if (portrait) Offset(pos.x + sz.width, pos.y + sz.height / 2f)
                                else Offset(pos.x + sz.width / 2f, pos.y + sz.height.toFloat())
                            )
                        }
                        .pointerInput(letter, isMatched) {
                            if (isMatched) return@pointerInput // matched letters can't be dragged again
                            detectDragGestures(
                                onDragStart = {
                                    val start = viewModel.uiState.letterPositions[letter]
                                        ?: return@detectDragGestures
                                    viewModel.startDrag(letter, start)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    viewModel.updateDrag(dragAmount)
                                },
                                onDragEnd = { viewModel.endDrag() },
                                onDragCancel = { viewModel.endDrag() }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = (tile.value * 0.74f).sp,
                            shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(2f, 3f), 4f)
                        ),
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                // Start dot of the line
                Box(
                    modifier = Modifier
                        .align(if (portrait) Alignment.CenterEnd else Alignment.BottomCenter)
                        .offset(x = if (portrait) 4.dp else 0.dp, y = if (portrait) 0.dp else 4.dp)
                        .size(10.dp)
                        .background(Color(0xFF5B4B3A), CircleShape)
                )
            }
        }

        if (portrait) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = portraitTop, bottom = 8.dp, start = maxWidth * 0.06f, end = maxWidth * 0.06f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Letters
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    uiState.batchLetters.forEach { (letter, _) -> LetterTile(letter) }
                }

                // Pictures
                PlayPictureRow(
                    images = uiState.shuffledImages,
                    matchedLetters = uiState.matchedLetters,
                    hintedLetters = uiState.hintedLetters,
                    size = card,
                    gap = cardGap,
                    rootCoords = rootCoords,
                    onUpdateImagePosition = viewModel::updateImagePosition,
                    onUpdateImageRect = viewModel::updateImageRect,
                    vertical = true
                )
            }
        } else
        Column(
            modifier = Modifier.fillMaxSize().padding(top = 56.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Letters
            Row(horizontalArrangement = Arrangement.spacedBy(tileGap)) {
                uiState.batchLetters.forEach { (letter, _) -> LetterTile(letter) }
            }

            // Pictures
            PlayPictureRow(
                images = uiState.shuffledImages,
                matchedLetters = uiState.matchedLetters,
                hintedLetters = uiState.hintedLetters,
                size = card,
                gap = cardGap,
                rootCoords = rootCoords,
                onUpdateImagePosition = viewModel::updateImagePosition,
                onUpdateImageRect = viewModel::updateImageRect
            )
        }
    }
}
