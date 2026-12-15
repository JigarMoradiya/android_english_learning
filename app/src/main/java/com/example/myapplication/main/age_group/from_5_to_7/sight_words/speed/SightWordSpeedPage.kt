package com.example.myapplication.main.age_group.from_5_to_7.sight_words.speed

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_5_to_7.sight_words.speed.view_model.SightWordSpeedViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.GameTimerBar
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.age_group.from_5_to_7.sight_words.SightWordsBackdrop
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.SightWordFont
import com.example.myapplication.ui.theme.AppDimens.grammarBasicOptionsWidth

/**
 * Speed reading mode: sight words flash one at a time, starting slow
 * and getting faster — the child reads each word aloud before it disappears.
 */
@Composable
fun SightWordSpeedPage(
    navController: NavController,
    viewModel: SightWordSpeedViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val portrait = isPortraitNow()
    // Upright, the font follows the word length so the card always fits the screen width
    val portraitFont = minOf(SightWordFont.value, (LocalConfiguration.current.screenWidthDp - 32 - 64) / (uiState.currentWord.length.coerceAtLeast(1) * 0.62f)).coerceAtLeast(36f)

    Box(Modifier.fillMaxSize()) {
        // A wall of speech bubbles
        SightWordsBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    title = stringResource(R.string.speed_mode_title),
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )

                KidsLabel(txt = "${minOf(uiState.index + 1, uiState.words.size)}/${uiState.words.size}")

                if (!portrait) IconButton(onClick = { viewModel.togglePause() }) {
                    Icon(
                        imageVector = if (uiState.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (uiState.isPaused) "Play" else "Pause",
                        tint = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens16),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens20)
            ) {
                // Upright, pause sits above the content as a round candy button (it was a bare icon in the corner)
                if (portrait) {
                    val face = if (uiState.isPaused) Color(0xFF3CCF6E) else Color(0xFFFFA726)
                    val lip = if (uiState.isPaused) Color(0xFF22A04D) else Color(0xFFE67639)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .size(72.dp)
                            .drawBehind { drawCircle(lip, size.minDimension / 2, androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2 + 5.dp.toPx())) }
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(face)
                            .border(3.dp, Color.White.copy(alpha = 0.85f), androidx.compose.foundation.shape.CircleShape)
                            .clickable { viewModel.togglePause() }
                    ) {
                        Icon(
                            imageVector = if (uiState.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (uiState.isPaused) "Play" else "Pause",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.speed_mode_prompt),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF6B4F42),
                    textAlign = TextAlign.Center
                )

                // The word flashes on a big flash card
                Box(
                    Modifier
                        .padding(bottom = 8.dp)
                        .flashCard(Color(0xFFFF6F91), 32.dp, 8.dp)
                        .padding(horizontal = if (portrait) 32.dp else 56.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = uiState.currentWord,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = if (portrait) portraitFont.sp else SightWordFont),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E1F5E),
                        maxLines = if (portrait) 1 else Int.MAX_VALUE,
                        softWrap = !portrait
                    )
                }

                GameTimerBar(
                    progress = uiState.progress,
                    modifier = if (portrait) Modifier.fillMaxWidth(0.8f) else Modifier.width(grammarBasicOptionsWidth * 1.6f)
                )

                Text(
                    text = viewModel.currentDurationLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            Spacer(Modifier.weight(1f))
        }

        if (uiState.showComplete) {
            ActivityCompletePopup(
                stars = 3,
                score = uiState.words.size,
                total = uiState.words.size,
                scoreLabel = "speed reader 🚀",
                feedbackText = stringResource(R.string.your_result),
                onNext = { viewModel.restart() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
