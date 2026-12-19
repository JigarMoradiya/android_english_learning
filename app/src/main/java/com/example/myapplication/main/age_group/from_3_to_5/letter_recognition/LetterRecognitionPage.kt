package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.SplitPanels
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.ui.theme.baloo
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.view_model.LetterRecognitionSegment
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.view_model.LetterRecognitionViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.LetterRecognitionLetterSize
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.ui.theme.PrimaryOrange
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.ui.theme.AppDimens.Dimens20


@Composable
fun LetterRecognitionPage(
    navController: NavController,
    viewModel: LetterRecognitionViewModel = hiltViewModel()
) {

    val uiState = viewModel.uiState
    val letters = viewModel.lettersData

    val selectedItem = letters.find { it.first == uiState.selectedLetter }
    val blockColors = listOf(Color(0xFFFFB020), Color(0xFFFF6F91), Color(0xFF2FBF62), Color(0xFF3D94F0), Color(0xFF9C5BD6), Color(0xFFE67639))

    // Matches iOS's `.purple` and `.easeInOut(duration: 0.2)` so both platforms feel identical.
    // Lit up while that part is spoken: yellow, except on the warm yellow/orange cards where yellow would
    // vanish into the card, so those get a deep ink instead
    val litIndex = letters.indexOfFirst { it.first == uiState.selectedLetter }
    // The picked letter's details float on the table (no card behind them), so the text is ink, and the
    // part being spoken lights up in a deep shade of that letter's own colour
    val litBase = if (litIndex >= 0) blockColors[litIndex % blockColors.size] else Color(0xFF3674B5)
    val highlightPurple = lerp(litBase, Color.Black, 0.3f)
    val dimBlack = Color(0xFF3A4766).copy(alpha = 0.6f)
    val colorSpec = tween<Color>(durationMillis = 200, easing = FastOutSlowInEasing)
    val scaleSpec = tween<Float>(durationMillis = 200, easing = FastOutSlowInEasing)

    val letterColor by animateColorAsState(
        targetValue = if (uiState.spokenSegment == LetterRecognitionSegment.LETTER) highlightPurple else dimBlack,
        animationSpec = colorSpec,
        label = "letterColor"
    )
    val letterScale by animateFloatAsState(
        targetValue = if (uiState.spokenSegment == LetterRecognitionSegment.LETTER) 1.15f else 1f,
        animationSpec = scaleSpec,
        label = "letterScale"
    )
    val saysColor by animateColorAsState(
        targetValue = if (uiState.spokenSegment == LetterRecognitionSegment.SAYS) highlightPurple else dimBlack,
        animationSpec = colorSpec,
        label = "saysColor"
    )
    val saysScale by animateFloatAsState(
        targetValue = if (uiState.spokenSegment == LetterRecognitionSegment.SAYS) 1.15f else 1f,
        animationSpec = scaleSpec,
        label = "saysScale"
    )
    val soundColor by animateColorAsState(
        targetValue = if (uiState.spokenSegment == LetterRecognitionSegment.SOUND) highlightPurple else dimBlack,
        animationSpec = colorSpec,
        label = "soundColor"
    )
    val soundScale by animateFloatAsState(
        targetValue = if (uiState.spokenSegment == LetterRecognitionSegment.SOUND) 1.15f else 1f,
        animationSpec = scaleSpec,
        label = "soundScale"
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenH = maxHeight
        // A pale blue wall and a table for the big card to stand on (no garland: the letter grid needs the room)
        val portrait = isPortraitNow()
        PlayTableBackdrop(Modifier.fillMaxSize(), top = Color(0xFFEAF4FF), bottom = Color(0xFFD6E8FB), tableTop = if (portrait) 0.72f else 0.80f, garland = false)
        // Side by side when wide; upright the letter grid sits on top and the big card stands underneath it
        SplitPanels(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {

            // -------------------------------
            // LEFT SIDE → GRID
            // -------------------------------
            Column(modifier = Modifier.panelWeight(1f, 0.55f)) {
                BackButtonWithText(
                    title = stringResource(R.string.letter_recognition),
                    onBackClick = { navController.popBackStack() }
                )

                Spacer(modifier = Modifier)
                // THIS BOX WILL CENTER CONTENT
                Box(
                    modifier = Modifier
                        .weight(1f) // IMPORTANT
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    BoxWithConstraints(modifier = if (portrait) Modifier.padding(horizontal = 12.dp) else Modifier.padding(start = DeviceInfo.screenHorizontalPadding())) {

                        val totalCols = if (portrait) 6 else if (isTablet) 6 else 7
                        val totalRows = if (portrait) 5 else if (isTablet) 5 else 4

                        val spacing = Dimens8
                        // Room around the grid for the tapped block, which grows 15% (and has a lip under it):
                        // without it the first row is clipped at the top and the last row at the bottom
                        val padH = 8.dp
                        val padV = 12.dp

                        val boxSize = min(
                            (maxWidth - padH * 2 - spacing * (totalCols - 1)) / totalCols,
                            (maxHeight - padV * 2 - spacing * (totalRows - 1)) / totalRows
                        )

                        // The grid is exactly as big as its rows, so every row is on screen when the page opens
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(totalCols),
                            verticalArrangement = Arrangement.spacedBy(spacing),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            contentPadding = PaddingValues(horizontal = padH, vertical = padV),
                            userScrollEnabled = false,
                            modifier = Modifier
                                .width(boxSize * totalCols + spacing * (totalCols - 1) + padH * 2)
                                .height(boxSize * totalRows + spacing * (totalRows - 1) + padV * 2)
                        ) {

                            itemsIndexed(letters) { index, item ->

                                val isSelected = uiState.selectedLetter == item.first

                                val scale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.15f else 1f,
                                    label = "scale"
                                )

                                val blockColor = blockColors[index % blockColors.size]
                                Box(
                                    modifier = Modifier
                                        .size(boxSize) // FIXED SIZE (VERY IMPORTANT)
                                        .zIndex(if (isSelected) 1f else 0f) // the grown block draws over its neighbours
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .drawBehind {
                                            drawRoundRect(lerp(blockColor, Color.Black, 0.25f), Offset(0f, 4.dp.toPx()), size, CornerRadius(12.dp.toPx()))
                                        }
                                        .clip(RoundedCornerShape(Dimens12))
                                        .background(blockColor)
                                        .then(if (isSelected) Modifier.border(3.dp, Color.White, RoundedCornerShape(Dimens12)) else Modifier)
                                        .clickable {
                                            viewModel.onLetterClick(item.first, item.second)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {

                                    Text(
                                        text = item.first,
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontSize = (boxSize.value * 0.7).sp,
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier)
            }

            // -------------------------------
            // RIGHT SIDE → DETAILS, on a big candy card standing on the table
            // -------------------------------
            BoxWithConstraints(
                modifier = Modifier
                    .panelWeight(1f, 0.45f)
                    .fillMaxHeight(),
                // Upright the card hangs right under the grid with a gap, not pinned to the bottom of the screen
                contentAlignment = if (portrait) Alignment.TopCenter else Alignment.BottomCenter
            ) {
                val panelH = maxHeight
                val selIndex = letters.indexOfFirst { it.first == uiState.selectedLetter }
                val cardColor = if (selIndex >= 0) blockColors[selIndex % blockColors.size] else Color(0xFF3674B5)
                // Upright, the empty "Tap a Letter" card is a short banner; once a letter is picked it grows to hold the picture
                val cardH = if (portrait) (if (selIndex < 0) minOf(panelH * 0.9f, 170.dp) else panelH - 48.dp) else screenH * 0.74f
                // Sizes follow the card, not the phone's font-size setting, so the card never overflows
                val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
                Box(
                    modifier = Modifier
                        .padding(top = if (portrait) 28.dp else 0.dp, bottom = if (portrait) 0.dp else screenH * 0.1f)
                        .fillMaxWidth(0.9f)
                        .height(cardH)
                        // Only the empty "Tap a Letter" banner is a card; once a letter is picked its details float without it
                        .then(
                            if (selectedItem == null) Modifier
                                .contactShadow()
                                .drawBehind { drawRoundRect(lerp(cardColor, Color.Black, 0.28f), Offset(0f, 8.dp.toPx()), size, CornerRadius(28.dp.toPx())) }
                                .clip(RoundedCornerShape(28.dp))
                                .background(Brush.verticalGradient(listOf(lerp(cardColor, Color.White, 0.3f), cardColor)))
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedItem != null) {
                        val letter = selectedItem.first
                        val word = selectedItem.second
                        val sound = selectedItem.third
                        // Every part gets a fixed share of the card's height, so nothing can overflow
                        val inner = cardH - 24.dp
                        val letterH = inner * 0.40f
                        val saysH = inner * 0.13f
                        val picH = inner * 0.30f
                        val wordH = inner * 0.14f

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)
                        ) {
                            Box(Modifier.height(letterH), contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.titleLarge.baloo(),
                                    fontSize = (letterH.value * 0.72f / fontScale).sp,
                                    lineHeight = (letterH.value * 0.8f / fontScale).sp,
                                    color = letterColor,
                                    modifier = Modifier.graphicsLayer { scaleX = letterScale; scaleY = letterScale }
                                )
                            }
                            Row(Modifier.height(saysH), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "says",
                                    style = MaterialTheme.typography.titleLarge.baloo(),
                                    fontSize = (saysH.value * 0.62f / fontScale).sp,
                                    lineHeight = (saysH.value * 0.8f / fontScale).sp,
                                    color = saysColor,
                                    modifier = Modifier.graphicsLayer { scaleX = saysScale; scaleY = saysScale }
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = sound.lowercase(),
                                    style = MaterialTheme.typography.titleLarge.baloo(),
                                    fontSize = (saysH.value * 0.62f / fontScale).sp,
                                    lineHeight = (saysH.value * 0.8f / fontScale).sp,
                                    color = soundColor,
                                    modifier = Modifier.graphicsLayer { scaleX = soundScale; scaleY = soundScale }
                                )
                            }
                            Box(Modifier.height(picH), contentAlignment = Alignment.Center) {
                                getImageResFromWord(word)?.let {
                                    Box(
                                        Modifier.size(picH * 0.96f).clip(RoundedCornerShape(16.dp)).background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(painter = painterResource(id = it), contentDescription = word, modifier = Modifier.size(picH * 0.8f))
                                    }
                                }
                            }
                            Box(Modifier.height(wordH), contentAlignment = Alignment.Center) {
                                Text(
                                    text = word.replaceFirstChar { c -> c.uppercase() },
                                    style = MaterialTheme.typography.titleLarge.baloo(),
                                    fontSize = (wordH.value * 0.66f / fontScale).sp,
                                    lineHeight = (wordH.value * 0.8f / fontScale).sp,
                                    color = Color(0xFF3A4766)
                                )
                            }
                        }
                    } else {
                        if (portrait) {
                            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = stringResource(R.string.tap_a_letter).replace("👈", "👆"),
                                    style = MaterialTheme.typography.titleLarge.baloo(),
                                    fontSize = (30f / fontScale).sp,
                                    color = Color.White,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Text(
                                    text = stringResource(R.string.tap_a_letter_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = (16f / fontScale).sp,
                                    color = Color.White.copy(alpha = 0.92f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.tap_a_letter),
                                style = MaterialTheme.typography.titleLarge.baloo(),
                                fontSize = (cardH.value * 0.11f / fontScale).sp,
                                color = Color.White,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
