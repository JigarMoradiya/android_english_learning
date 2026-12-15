package com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.components


import com.example.myapplication.main.common.waterBob
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.jigsawColorFor
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.jigsawTile
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.view_model.DragDropWordViewModel57
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.DragLetterBoxSize
import com.example.myapplication.ui.theme.AppDimens.DragLetterBoxSizeTop
import com.example.myapplication.ui.theme.PrimaryOrangeLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DragDrop57BottomPool(viewModel: DragDropWordViewModel57, box: Dp = DragLetterBoxSize, wrapPerRow: Int = 0) {

    val letters = viewModel.letters
    val dragging = viewModel.dragging
    val dragPos = viewModel.dragPosition

    val items: @Composable () -> Unit = {

        letters.forEach { item ->

            var boxPos by remember { mutableStateOf(Offset.Zero) }

            val isDragging = dragging == item

            Box(
                modifier = Modifier
                    .size(box)

                    .onGloballyPositioned {
                        boxPos = it.positionInRoot()
                    }

                    // ⭐ MOVE ORIGINAL ITEM
                    .offset {
                        if (isDragging && dragPos != null) {
                            IntOffset(
                                (dragPos.x - boxPos.x - box.value/2).toInt(),
                                (dragPos.y - boxPos.y - box.value/2).toInt()
                            )
                        } else {
                            IntOffset.Zero
                        }
                    }

                    .zIndex(if (isDragging) 1f else 0f)

                    // upright, the spare letters float like on water (landscape stays still)
                    .waterBob(letters.indexOf(item), enabled = isPortraitNow() && !isDragging)

                    .jigsawTile(jigsawColorFor(item.letter))

                    .pointerInput(item) {
                        detectDragGestures(

                            onDragStart = { touch ->
                                viewModel.dragging = item
                                viewModel.dragPosition = boxPos + touch
                                viewModel.removeError()
                            },

                            onDrag = { change, dragAmount ->
                                change.consume()

                                viewModel.dragPosition =
                                    (viewModel.dragPosition ?: Offset.Zero) + dragAmount
                            },

                            onDragEnd = {
                                val end = viewModel.dragPosition ?: Offset.Zero

                                val targetIndex =
                                    viewModel.slotRects.entries.firstOrNull { entry ->
                                        val rect = entry.value.inflate(20f)   // 👈 increase touch area
                                        rect.contains(end)
                                    }?.key

                                if (targetIndex != null) {
                                    // ⭐ CHECK IF SLOT IS EMPTY
                                    val isEmpty = viewModel.dropped[targetIndex] == null
                                    if (isEmpty) {
                                        viewModel.place(item, targetIndex)
                                        viewModel.validate()
                                    } else {
                                        // ❌ SLOT ALREADY FILLED
                                        viewModel.fallbackReturn(item)
                                    }
                                } else {
                                    viewModel.fallbackReturn(item)
                                }

                                viewModel.clearDrag()
                            }
                        )
                    },

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = item.letter,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = (box.value * 0.75).sp,
                    ),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (wrapPerRow > 0) {
        // Upright: the letters wrap onto a second line, centred
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            maxItemsInEachRow = wrapPerRow
        ) { items() }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens12),
            modifier = Modifier.height(box)
        ) { items() }
    }
}
