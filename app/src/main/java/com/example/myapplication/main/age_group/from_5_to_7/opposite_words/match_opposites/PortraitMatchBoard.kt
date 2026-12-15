package com.example.myapplication.main.age_group.from_5_to_7.opposite_words.match_opposites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.colorList
import com.example.myapplication.utils.extensions.scaled

/**
 * Upright version of the "drag a word to its partner" boards (opposites, singular/plural): the
 * draggable words stand in a column on the left, the drop targets in a column on the right, and the
 * connecting lines run sideways between them. The chips are as tall as the screen allows, so a short
 * list never leaves the board half empty. Touch logic is the same as the landscape board; only the
 * anchor points (right edge of a word, left edge of a target) differ. The frames are written into
 * [leftFrames] / [rightFrames] in the coordinate space of [rootCoords], exactly like the landscape code.
 */
@Composable
fun PortraitMatchBoard(
    leftWords: List<String>,
    rightWords: List<String>,
    isLeftMatched: (String) -> Boolean,
    isRightMatched: (String) -> Boolean,
    rootCoords: () -> LayoutCoordinates?,
    leftFrames: SnapshotStateMap<String, Rect>,
    rightFrames: SnapshotStateMap<String, Rect>,
    onDragStart: (word: String, anchor: Offset) -> Unit,
    onDrag: (delta: Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val count = maxOf(leftWords.size, rightWords.size).coerceAtLeast(1)
        // chip height: share the height between the chips, leaving room for gaps and the lip under each card
        val chipHeight = ((maxHeight - Dimens16 * 2) / count - 22.dp).coerceIn(48.dp, 88.dp)
        val chipFont = if (chipHeight >= 64.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens16, vertical = Dimens16),
            horizontalArrangement = Arrangement.spacedBy(56.dp)
        ) {
            // ── LEFT: the words to drag ─────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                leftWords.forEachIndexed { index, word ->
                    val isMatched = isLeftMatched(word)
                    Box(contentAlignment = Alignment.CenterEnd) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chipHeight)
                                // A flash card in the pair's colour
                                .flashCard(colorList[index % colorList.size], Dimens12)
                                .border(
                                    2.dp,
                                    if (isMatched) Color(0xFF2E7D32) else Color.Transparent,
                                    RoundedCornerShape(Dimens12)
                                )
                                .alpha(if (isMatched) 0.5f else 1f)
                                .onGloballyPositioned { coords ->
                                    val root = rootCoords() ?: return@onGloballyPositioned
                                    val pos = root.localPositionOf(coords, Offset.Zero)
                                    val sz = coords.size
                                    leftFrames[word] = Rect(
                                        left = pos.x,
                                        top = pos.y,
                                        right = pos.x + sz.width,
                                        bottom = pos.y + sz.height
                                    )
                                }
                                .pointerInput(word, isMatched) {
                                    if (isMatched) return@pointerInput
                                    detectDragGestures(
                                        onDragStart = { _ ->
                                            val f = leftFrames[word] ?: return@detectDragGestures
                                            onDragStart(word, Offset(f.right, f.center.y))
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            onDrag(dragAmount)
                                        },
                                        onDragEnd = { onDragEnd() },
                                        onDragCancel = { onDragCancel() }
                                    )
                                }
                                .padding(horizontal = Dimens8, vertical = Dimens8)
                        ) {
                            Text(
                                text = word,
                                style = chipFont.scaled(),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = Color.Black,
                                maxLines = 1
                            )
                        }
                        // Right-edge dot connector anchor
                        Box(
                            Modifier
                                .size(8.dp)
                                .offset(x = 4.dp)
                                .clip(CircleShape)
                                .background(Color.DarkGray)
                        )
                    }
                }
            }

            // ── RIGHT: the drop targets ─────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                rightWords.forEachIndexed { index, opp ->
                    val isMatched = isRightMatched(opp)
                    Box(contentAlignment = Alignment.CenterStart) {
                        // Left-edge dot connector anchor
                        Box(
                            Modifier
                                .size(8.dp)
                                .offset(x = (-4).dp)
                                .clip(CircleShape)
                                .background(Color.DarkGray)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(chipHeight)
                                // A flash card in the pair's colour
                                .flashCard(colorList[index % colorList.size], Dimens12)
                                .border(
                                    2.dp,
                                    if (isMatched) Color(0xFF2E7D32) else Color.Transparent,
                                    RoundedCornerShape(Dimens12)
                                )
                                .alpha(if (isMatched) 0.5f else 1f)
                                .onGloballyPositioned { coords ->
                                    val root = rootCoords() ?: return@onGloballyPositioned
                                    val pos = root.localPositionOf(coords, Offset.Zero)
                                    val sz = coords.size
                                    rightFrames[opp] = Rect(
                                        left = pos.x,
                                        top = pos.y,
                                        right = pos.x + sz.width,
                                        bottom = pos.y + sz.height
                                    )
                                }
                                .padding(horizontal = Dimens8, vertical = Dimens8)
                        ) {
                            Text(
                                text = opp,
                                style = chipFont.scaled(),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = Color.Black,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
