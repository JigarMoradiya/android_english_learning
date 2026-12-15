package com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.ContentScale
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.DragLetterBoxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.flashCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.view_model.DragDropWordViewModel57
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens50
import com.example.myapplication.utils.extensions.scaled

@Composable
fun DragDropScreen57(
    viewModel: DragDropWordViewModel57,
    modifier: Modifier = Modifier
) {
    if (isPortraitNow()) {
        DragDropScreen57Portrait(viewModel, modifier)
        return
    }
    Box(modifier = modifier.fillMaxSize()) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.weight(1f))

            getImageResFromWord(viewModel.targetWord)?.let {
                // The picture on a white card
                Box(Modifier.fillMaxHeight(0.2f).padding(bottom = 5.dp).flashCard(Color(0xFFFF5C8A), 16.dp, 5.dp).padding(6.dp)) {
                    Image(
                        painter = painterResource(it),
                        contentDescription = null,
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Spacer(modifier = Modifier.height(Dimens16.scaled()))
            }

            // -------------------------
            // WORD SLOTS
            // -------------------------
            DragDrop57TopSlots(viewModel)

            Spacer(modifier = Modifier.height(Dimens50))

            // -------------------------
            // LETTER POOL
            // -------------------------
            DragDrop57BottomPool(viewModel)

            Spacer(Modifier.weight(1f))
        }


    }
}

/**
 * Upright board: the picture on top, the empty word slots under it, the letter pool at the bottom.
 * The tiles are sized from the measured width (one row when the word fits, otherwise two), and the
 * picture takes whatever height is left, so the screen is filled on any phone. The touch logic lives
 * in the slot/pool components and is the same as in landscape.
 */
@Composable
private fun DragDropScreen57Portrait(
    viewModel: DragDropWordViewModel57,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val n = viewModel.dropped.size.coerceAtLeast(1)
        val avail = maxWidth - 32.dp
        val oneRow = (avail - Dimens12 * (n - 1)) / n >= 52.dp
        val perRow = if (oneRow) n else (n + 1) / 2
        val rows = if (oneRow) 1 else 2
        val tile = ((avail - Dimens12 * (perRow - 1)) / perRow).coerceAtMost(DragLetterBoxSize * 1.15f)
        val blockHeight = tile * rows + 16.dp * (rows - 1) + 8.dp
        // the success / hint text is drawn over the bottom of the page by DragDropWordPage57
        val reserveBottom = 84.dp
        val imageSide = (maxHeight - reserveBottom - blockHeight * 2 - 24.dp * 4)
            .coerceAtLeast(96.dp)
            .coerceAtMost(maxWidth * 0.7f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = reserveBottom),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            getImageResFromWord(viewModel.targetWord)?.let {
                // The picture on a white card
                Box(Modifier.size(imageSide).flashCard(Color(0xFFFF5C8A), 16.dp, 5.dp).padding(10.dp)) {
                    Image(
                        painter = painterResource(it),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // WORD SLOTS
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                DragDrop57TopSlots(viewModel, box = tile, wrapPerRow = perRow)
            }

            // LETTER POOL (its height is fixed so the board does not jump when the pool empties)
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(blockHeight),
                contentAlignment = Alignment.TopCenter
            ) {
                DragDrop57BottomPool(viewModel, box = tile, wrapPerRow = perRow)
            }
        }
    }
}
