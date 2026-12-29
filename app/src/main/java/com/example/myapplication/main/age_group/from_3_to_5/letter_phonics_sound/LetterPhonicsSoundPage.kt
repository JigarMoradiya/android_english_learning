package com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound

import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound.view_model.LetterPhonicsSoundItem
import com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound.view_model.LetterPhonicsSoundViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.LetterRecognitionLetterSize
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.ui.theme.PrimaryOrange
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.delay
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.VolumeNudge
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.ui.theme.AppDimens.FillBlankLetterBoxSize
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle

@Composable
fun LetterPhonicsSoundPage(
    navController: NavController,
    viewModel: LetterPhonicsSoundViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState

    DisposableEffect(Unit) {
        onDispose { viewModel.stopAudio() }
    }

    @Composable
    fun LetterCell(item: LetterPhonicsSoundItem, boxSize: androidx.compose.ui.unit.Dp) {
            val isSelected = uiState.selectedLetter == item.letter

            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.15f else 1f,
                label = "letterScale"
            )

            Box(
                modifier = Modifier
                    .size(boxSize)
                    .graphicsLayer { scaleX = scale; scaleY = scale },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 5.dp)
                        .phonicsTile(phonicsCandyFor(item.letter), Dimens12)
                        .then(if (isSelected) Modifier.border(3.dp, Color.White, RoundedCornerShape(Dimens12)) else Modifier)
                        .clickable { viewModel.onLetterTap(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.letter,
                        style = MaterialTheme.typography.headlineLarge.baloo().copy(
                            fontSize = (boxSize.value * 0.6).sp,
                        ),
                        color = Color.White
                    )
                }
            }
    }

    @Composable
    fun DetailArea() {
        val item = uiState.selectedItem
        if (item != null) {
            PhonicsDetailPanel(
                item = item,
                animateObjectImage = uiState.animateObjectImage,
                phonicsAnimationTrigger = uiState.phonicsAnimationTrigger,
                positionMs = viewModel::audioPositionMs,
                onAnimationEnd = { viewModel.setAnimateObjectImage(true) },
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier.padding(end = if (isPortraitNow()) 0.dp else Dimens16).phonicsCard(24.dp).padding(horizontal = Dimens24, vertical = Dimens16)
            ) {
                Text(
                    // the grid is ABOVE the card when held upright, so the hand points up instead of left
                    text = stringResource(R.string.tap_a_letter).let { if (isPortraitNow()) it.replace("👈", "👆") else it },
                    style = MaterialTheme.typography.headlineLarge.scaled(),
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color(0xFF546E7A))) { append("Every letter has its own ") }
                        withStyle(SpanStyle(color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)) { append("SOUND") }
                        withStyle(SpanStyle(color = Color(0xFF546E7A))) { append(" — its name and its sound are ") }
                        withStyle(SpanStyle(color = Color(0xFFC62828), fontWeight = FontWeight.Bold)) { append("different") }
                        withStyle(SpanStyle(color = Color(0xFF546E7A))) { append("!") }
                    },
                    style = MaterialTheme.typography.labelMedium.scaled()
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // The sound stage: an indigo-to-sky scene with sound rings and music notes
        PhonicsSoundBackdrop()

        if (isPortraitNow()) Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {
            BackButtonWithText(
                title = stringResource(R.string.menu_letter_phonics_sound),
                onBackClick = { navController.popBackStack() }
            )
            // the 26 letters, six to a row, across the top. The grid keeps a small inner margin so the picked
            // letter (it grows) is never clipped by the grid's edge - the outer padding is reduced by the same amount.
            val gridEdge = 6.dp
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens16 - gridEdge).padding(top = 14.dp - gridEdge)) {
                val cols = 6
                val rows = (uiState.letters.size + cols - 1) / cols
                val spacing = Dimens8
                val boxSize = (maxWidth - gridEdge * 2 - spacing * (cols - 1)) / cols
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    verticalArrangement = Arrangement.spacedBy(spacing),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    contentPadding = PaddingValues(gridEdge),
                    userScrollEnabled = false,
                    modifier = Modifier.fillMaxWidth().height(boxSize * rows + spacing * (rows - 1) + gridEdge * 2)
                ) {
                    itemsIndexed(uiState.letters) { _, item -> LetterCell(item, boxSize) }
                }
            }
            // the sound card for the picked letter fills the rest
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(start = Dimens16, end = Dimens16, top = 32.dp, bottom = Dimens8),
                contentAlignment = Alignment.TopCenter
            ) { DetailArea() }
        } else Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {

            // ── LEFT: back button + letter grid ──────────────────────────────
            Column(modifier = Modifier.weight(1f)) {

                BackButtonWithText(
                    title = stringResource(R.string.menu_letter_phonics_sound),
                    onBackClick = { navController.popBackStack() }
                )

                Spacer(modifier = Modifier)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    BoxWithConstraints(
                        // 10.dp less, because the grid keeps its own 10.dp inner margin (edgeH below)
                        modifier = Modifier.padding(start = maxOf(DeviceInfo.screenHorizontalPadding() - 10.dp, 0.dp))
                    ) {
                        val totalCols = if (isTablet) 6 else 7
                        val totalRows = if (isTablet) 5 else 4
                        val spacing = Dimens8
                        // inner margin all round, so the picked letter (it grows) is never clipped at the grid's edge
                        val edgeH = 10.dp
                        val edgeV = Dimens24

                        val boxSize = min(
                            (maxWidth - edgeH * 2 - spacing * (totalCols - 1)) / totalCols,
                            (maxHeight - edgeV * 2 - spacing * (totalRows - 1)) / totalRows
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(totalCols),
                            verticalArrangement = Arrangement.spacedBy(spacing),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            contentPadding = PaddingValues(horizontal = edgeH, vertical = edgeV),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(uiState.letters) { _, item ->

                                LetterCell(item, boxSize)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier)
            }

            // ── RIGHT: phonics detail or hint ─────────────────────────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = Dimens24, end = Dimens16),   // a gap from the grid, and a margin on the right
                contentAlignment = Alignment.Center
            ) {
                DetailArea()
            }
        }

        VolumeNudge()
    }
}

// ── Phonics detail panel ──────────────────────────────────────────────────────

@Composable
private fun PhonicsDetailPanel(
    item: LetterPhonicsSoundItem,
    animateObjectImage: Boolean,
    phonicsAnimationTrigger: Int,
    positionMs: () -> Int?,
    onAnimationEnd: () -> Unit,
) {
    var highlightedIndex by remember { mutableIntStateOf(-1) }

    // The highlight follows the player's own position, so a slow start or a busy phone cannot put it out of step
    LaunchedEffect(phonicsAnimationTrigger) {
        highlightedIndex = -1
        val startsMs = item.highlightTimings?.map { (it * 1000).toInt() } ?: return@LaunchedEffect
        var started = false
        var waits = 0
        while (true) {
            val position = positionMs()
            if (position != null) {
                started = true
                if (position >= startsMs.last() + 600) break
                highlightedIndex = startsMs.indexOfLast { it <= position }
            } else if (started || ++waits > 60) { // stopped, or there was nothing to play
                highlightedIndex = -1
                return@LaunchedEffect
            }
            delay(16)
        }
        highlightedIndex = -1
        onAnimationEnd()
    }

    // Infinite wiggle — only applied when animateObjectImage = true
    val infiniteTransition = rememberInfiniteTransition(label = "objectWiggle")
    val wiggleScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "wiggleScale",
    )
    val wiggleRotation by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "wiggleRotation",
    )

    val phonicsWords = remember(item.phonicsSoundText) { item.phonicsSoundText.split(" ") }

    // Small white pills and a picture card standing on the table, so the wall, garland and table stay in view
    val ink = Color.Black.copy(alpha = 0.8f)
    val lit = Color(0xFF7B1FA2)
    BoxWithConstraints(Modifier.fillMaxHeight()) {
        val imageH = maxHeight * 0.3f
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = Dimens16, vertical = Dimens8)
        ) {
            // "A says"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier.padding(bottom = 4.dp).phonicsCard(50.dp, 4.dp).padding(horizontal = Dimens24, vertical = 2.dp)
            ) {
                Text(
                    text = item.letter,
                    style = MaterialTheme.typography.displayLarge.baloo(),
                    fontSize = LetterRecognitionLetterSize * 0.7f,
                    color = if (highlightedIndex == 0) lit else PrimaryOrange,
                    modifier = Modifier.graphicsLayer {
                        scaleX = if (highlightedIndex == 0) 1.2f else 1f
                        scaleY = if (highlightedIndex == 0) 1.2f else 1f
                    }
                )
                Text(
                    text = "says",
                    style = MaterialTheme.typography.headlineMedium.scaled(),
                    fontWeight = FontWeight.Medium,
                    color = if (highlightedIndex == 1) lit else ink,
                )
            }

            // "aaa aaa aaa"
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens8),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp).phonicsCard(50.dp, 4.dp).padding(horizontal = Dimens24, vertical = 4.dp)
            ) {
                phonicsWords.forEachIndexed { index, word ->
                    val isHighlighted = highlightedIndex == 2 + index
                    Text(
                        text = word.lowercase(),
                        style = MaterialTheme.typography.displaySmall.scaled(),
                        fontWeight = FontWeight.SemiBold,
                        color = if (isHighlighted) lit else Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier.graphicsLayer {
                            scaleX = if (isHighlighted) 1.2f else 1f
                            scaleY = if (isHighlighted) 1.2f else 1f
                        }
                    )
                }
            }

            // Picture on a candy card
            getImageResFromWord(item.word)?.let { resId ->
                Box(Modifier.padding(bottom = 6.dp).phonicsCard(24.dp, 6.dp).padding(10.dp)) {
                    Image(
                        painter = painterResource(resId),
                        contentDescription = item.word,
                        modifier = Modifier
                            .height(imageH)
                            .graphicsLayer {
                                if (animateObjectImage) {
                                    scaleX = wiggleScale
                                    scaleY = wiggleScale
                                    rotationZ = wiggleRotation
                                }
                            }
                    )
                }
            }

            // "A for Ant"
            val startIndex = 2 + phonicsWords.size
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier.padding(bottom = 4.dp).phonicsCard(50.dp, 4.dp).padding(horizontal = Dimens24, vertical = 2.dp)
            ) {
                Text(
                    text = item.letter,
                    style = MaterialTheme.typography.displayLarge.baloo(),
                    fontSize = LetterRecognitionLetterSize * 0.45f,
                    color = if (highlightedIndex == startIndex) lit else PrimaryOrange,
                )
                Text(
                    text = "for",
                    style = MaterialTheme.typography.headlineSmall.scaled(),
                    fontWeight = FontWeight.Medium,
                    color = if (highlightedIndex == startIndex + 1) lit else ink,
                )
                Text(
                    text = item.word,
                    style = MaterialTheme.typography.headlineLarge.scaled(),
                    fontWeight = FontWeight.Medium,
                    color = if (highlightedIndex == startIndex + 2) lit else ink,
                )
            }
        }
    }
}
