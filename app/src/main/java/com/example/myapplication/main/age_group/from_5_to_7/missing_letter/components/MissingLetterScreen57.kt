package com.example.myapplication.main.age_group.from_5_to_7.missing_letter.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.ContentScale
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.DragLetterBoxSizeTop
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.res.stringResource
import com.example.myapplication.main.age_group.from_5_to_7.missing_letter.view_model.MissingLetterViewModel57
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens50

@Composable
fun MissingLetterScreen(
    viewModel: MissingLetterViewModel57,
    modifier: Modifier = Modifier
) {
    if (isPortraitNow()) {
        MissingLetterScreenPortrait(viewModel, modifier)
        return
    }
    Box(modifier = modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxSize()
        ) {

            // ── Left section: Image + Sentence (50%) ─────────────
            val image = getImageResFromWord(viewModel.targetWord)
            Column(
                modifier =
                    if (image == null) {
                        Modifier.fillMaxHeight()
                    } else {
                        Modifier.weight(0.3f).fillMaxHeight()
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                image?.let {
                    // The picture on a white card
                    Box(Modifier.fillMaxHeight(0.62f).padding(bottom = 5.dp).flashCard(Color(0xFF7C5CE0), 16.dp, 5.dp).padding(6.dp)) {
                        Image(
                            painter = painterResource(it),
                            contentDescription = null,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            }

            Column(
                modifier =
                    if (image == null) {
                        Modifier.weight(1f).fillMaxHeight()
                    } else {
                        Modifier.weight(0.7f).fillMaxHeight()
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ){
                Spacer(Modifier.weight(1f))

                // -------------------------
                // WORD SLOTS
                // -------------------------
                WordTopSlots(viewModel)

                Spacer(modifier = Modifier.height(Dimens50))

                // -------------------------
                // LETTER POOL
                // -------------------------
                LetterBottomPool(viewModel)

                Spacer(Modifier.weight(1f))

                FeedbackText(
                    title = stringResource(viewModel.uiState.feedbackTextRes),
                    subtitle = stringResource(viewModel.uiState.feedbackSubTextRes),
                    isSuccess = viewModel.uiState.showSuccess,
                    isVisible = viewModel.uiState.showError || viewModel.uiState.showSuccess
                )
            }
        }

    }
}

/**
 * Upright board: the picture on top, the word with its gaps under it, the spare letters below, and the
 * feedback line at the bottom. Tiles are sized from the measured width (one row if the word fits,
 * otherwise two) and the picture takes the height that is left. Touch logic is in the slot/pool components.
 */
@Composable
private fun MissingLetterScreenPortrait(
    viewModel: MissingLetterViewModel57,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val n = viewModel.dropped.size.coerceAtLeast(1)
        val avail = maxWidth - 32.dp
        val oneRow = (avail - Dimens12 * (n - 1)) / n >= 48.dp
        val perRow = if (oneRow) n else (n + 1) / 2
        val rows = if (oneRow) 1 else 2
        val slot = ((avail - Dimens12 * (perRow - 1)) / perRow).coerceAtMost(DragLetterBoxSizeTop * 1.15f)
        // the spare letters keep the same size ratio as in landscape (slot = 85% of a pool tile)
        val tile = slot / 0.85f
        val poolPerRow = ((avail + Dimens12) / (tile + Dimens12)).toInt().coerceAtLeast(1)
        val slotsHeight = (slot + 8.dp) * rows + 16.dp * (rows - 1)
        val poolHeight = tile + 8.dp
        val feedbackHeight = 84.dp
        val imageSide = (maxHeight - slotsHeight - poolHeight - feedbackHeight - 24.dp * 5)
            .coerceAtLeast(96.dp)
            .coerceAtMost(maxWidth * 0.65f)
        val image = getImageResFromWord(viewModel.targetWord)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            image?.let {
                // The picture on a white card
                Box(Modifier.size(imageSide).flashCard(Color(0xFF7C5CE0), 16.dp, 5.dp).padding(10.dp)) {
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
                WordTopSlots(viewModel, boxTop = slot, wrapPerRow = perRow)
            }

            // LETTER POOL (never shorter than one tile, so the board does not jump when it empties)
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = poolHeight),
                contentAlignment = Alignment.TopCenter
            ) {
                LetterBottomPool(viewModel, box = tile, wrapPerRow = poolPerRow)
            }

            FeedbackText(
                title = stringResource(viewModel.uiState.feedbackTextRes),
                subtitle = stringResource(viewModel.uiState.feedbackSubTextRes),
                isSuccess = viewModel.uiState.showSuccess,
                isVisible = viewModel.uiState.showError || viewModel.uiState.showSuccess
            )
        }
    }
}
