package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.sentence_builder

import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitBody
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitPhotoWithBadge
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryWordTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.loader.AdvBuildWord
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.sentence_builder.view_model.GrammarSentenceBuilderViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.mixGrammarMediumBucketMinHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PrimaryGreen
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarSentenceBuilderPage(
    navController: NavController,
    viewModel: GrammarSentenceBuilderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFE3F3FF), bottom = Color(0xFFBFE3FA))
        PlayReactionLayer(isCorrect = if (uiState.showNext) uiState.isAnswerCorrect else null, token = "${uiState.currentIndex}-${if (uiState.showNext) uiState.isAnswerCorrect else null}")

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

            // ── Header ────────────────────────────────────────────────────────
            val portrait = isPortraitNow()
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    title = stringResource(R.string.sentence_builder),
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )

                StoryProgressPill(
                    current = uiState.currentIndex,
                    total = uiState.questions.size,
                    modifier = Modifier.padding(end = 12.dp)
                )

                // upright, the Next button sits under the question instead (there is no room for it up here)
                if (!portrait) {
                    StoryNextButton(
                        text = if (uiState.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next),
                        enabled = uiState.showNext,
                        onClick = { viewModel.moveToNextQuestion() }
                    )
                    Spacer(Modifier.width(maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp)))
                }
            }

            // ── Body ──────────────────────────────────────────────────────────
            uiState.currentQuestion?.let { q ->

                    if (portrait) {
                        // Upright: picture + instruction on top, then the answer tray, the word pool, feedback and Next
                        // (placed / available words live in the view model, so rotating keeps the half-built sentence)
                        GrammarPortraitBody(Modifier.weight(1f)) { w, h ->
                            GrammarPortraitPhotoWithBadge(
                                resId = getImageResForSentence(q.imageName),
                                width = w,
                                height = h,
                                reserved = 480.dp
                            ) { SbInstructionBadge() }

                            AnswerArea(
                                placedWords = uiState.placedWords,
                                isSubmitted = uiState.isAnswerSubmitted,
                                isCorrect = uiState.isAnswerCorrect,
                                correctSentence = if (uiState.isAnswerSubmitted && !uiState.isAnswerCorrect)
                                    q.sentence else null,
                                chipColor = { index -> viewModel.placedChipColor(index) },
                                onRemove = { word -> viewModel.removeWord(word) }
                            )

                            if (!uiState.isAnswerSubmitted) {
                                WordPool(
                                    availableWords = uiState.availableWords,
                                    isSubmitted = uiState.isAnswerSubmitted,
                                    onPlace = { word -> viewModel.placeWord(word) }
                                )
                            }

                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) },
                                subtitle = uiState.feedbackSubTitleRes?.let { stringResource(it) },
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.isAnswerSubmitted
                            )

                            StoryNextButton(
                                text = if (uiState.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next),
                                enabled = uiState.showNext,
                                onClick = { viewModel.moveToNextQuestion() }
                            )
                        }
                    } else
                    // HStack: Left 40% | Right 60% (mirrors iOS)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {

                        // ── Left Panel: Image + Instruction Badge (40%) ───────
                        Column(
                            modifier = Modifier
                                .weight(0.4f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Spacer(Modifier.weight(1f))

                            // Image
                            getImageResForSentence(q.imageName)?.let { resId ->
                                StoryPhotoFrame(modifier = Modifier.fillMaxHeight(0.65f).aspectRatio(1f)) {
                                    Image(
                                        painter = painterResource(resId),
                                        contentDescription = q.imageName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(Modifier.height(Dimens16))

                            // Instruction badge — blue (#1565C0)
                            SbInstructionBadge()

                            Spacer(Modifier.weight(1f))
                        }

                        // ── Right Panel: Answer Area + Word Pool + Feedback (60%) ─
                        Column(
                            modifier = Modifier
                                .weight(0.6f)
                                .fillMaxHeight()
                                .padding(horizontal = Dimens16),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens16)
                        ) {
                            Spacer(Modifier.weight(1f))

                            // Answer area — placed words
                            AnswerArea(
                                placedWords = uiState.placedWords,
                                isSubmitted = uiState.isAnswerSubmitted,
                                isCorrect = uiState.isAnswerCorrect,
                                correctSentence = if (uiState.isAnswerSubmitted && !uiState.isAnswerCorrect)
                                    q.sentence else null,
                                chipColor = { index -> viewModel.placedChipColor(index) },
                                onRemove = { word -> viewModel.removeWord(word) }
                            )

                            // Hide word pool once answer submitted (mirrors iOS)
                            if (!uiState.isAnswerSubmitted) {
                                HorizontalDivider(
                                    color = Color.Gray.copy(alpha = 0.2f),
                                    modifier = Modifier.padding(horizontal = Dimens24)
                                )

                                // Word pool chips
                                WordPool(
                                    availableWords = uiState.availableWords,
                                    isSubmitted = uiState.isAnswerSubmitted,
                                    onPlace = { word -> viewModel.placeWord(word) }
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            // Feedback
                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) },
                                subtitle = uiState.feedbackSubTitleRes?.let { stringResource(it) },
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.isAnswerSubmitted
                            )
                        }
                    }
                }
        }

        if (uiState.isCompleted) {
            val accuracy = if (uiState.questions.isNotEmpty())
                uiState.score.toDouble() / uiState.questions.size else 0.0
            ActivityCompletePopup(
                stars = when {
                    accuracy >= 0.8 -> 3
                    accuracy >= 0.5 -> 2
                    else -> 1
                },
                score = uiState.score,
                total = uiState.questions.size,
                scoreLabel = stringResource(R.string.correct_answers),
                feedbackTextRes = when {
                    accuracy >= 0.8 -> R.string.feedbackPhrases_1
                    accuracy >= 0.5 -> R.string.feedbackPhrases_2
                    else -> R.string.feedbackPhrases_3
                },
                onNext = { viewModel.restart() },
                nextLabel = stringResource(R.string.want_to_continue),
                dismissLabel = stringResource(R.string.go_back),
                onClose = { navController.popBackStack() }
            )
        }
    }
}

// ── Instruction Badge ─────────────────────────────────────────────────────────

@Composable
private fun SbInstructionBadge() {
    val blue = Color(0xFF1565C0)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .padding(horizontal = Dimens16)
            .padding(bottom = 4.dp)
            .flashCard(Color(0xFF2FA3E6), corner = 14.dp, lipSize = 4.dp)
            .padding(horizontal = Dimens12, vertical = Dimens8)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
            contentDescription = null,
            tint = blue,
            modifier = Modifier.size(Dimens16)
        )
        Text(
            text = AnnotatedString.fromHtml(stringResource(R.string.tap_words_to_build_the_sentence)),
            style = MaterialTheme.typography.bodySmall.scaled(),
            color = Color.Black.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
    }
}

// ── Answer Area ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnswerArea(
    placedWords: List<AdvBuildWord>,
    isSubmitted: Boolean,
    isCorrect: Boolean,
    correctSentence: String?,
    chipColor: (Int) -> Color,
    onRemove: (AdvBuildWord) -> Unit
) {
    val trayLip = when {
        isSubmitted && isCorrect  -> Color(0xFF2E9E5B)
        isSubmitted && !isCorrect -> Color(0xFFC23B3B)
        else                      -> Color(0xFF1795A0)
    }

    Column(verticalArrangement = Arrangement.spacedBy(Dimens8)) {
        Text(
            text = stringResource(R.string.your_sentence),
            style = MaterialTheme.typography.labelMedium.scaled(),
            color = Color.Black.copy(alpha = 0.5f),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = mixGrammarMediumBucketMinHeight)
                .padding(bottom = 5.dp)
                .drawBehind { drawRoundRect(trayLip, Offset(0f, 5.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
                .background(Color.White, RoundedCornerShape(20.dp))
                .padding(Dimens20),
            contentAlignment = Alignment.Center
        ) {
            if (placedWords.isEmpty()) {
                Text(
                    text = stringResource(R.string.tap_words_below_to_build_your_sentence),
                    style = MaterialTheme.typography.bodyMedium.scaled().baloo(),
                    color = PlayPalette.Ink.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimens8),
                    textAlign = TextAlign.Center
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens16), horizontalAlignment = Alignment.CenterHorizontally) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens6,Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(Dimens6)
                    ) {
                        placedWords.forEachIndexed { index, word ->
                            PlacedWordChip(
                                word = word,
                                index = index,
                                isSubmitted = isSubmitted,
                                color = chipColor(index),
                                onRemove = onRemove
                            )
                        }
                    }

                    // Show correct sentence when wrong (mirrors iOS)
                    if (!correctSentence.isNullOrEmpty()) {
                        Column {
                            Text(
                                text = stringResource(R.string.correct_sentence),
                                style = MaterialTheme.typography.labelLarge.scaled(),
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = correctSentence,
                                style = MaterialTheme.typography.bodyMedium.scaled(),
                                color = Color.Black,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens12),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Placed Word Chip ──────────────────────────────────────────────────────────

@Composable
private fun PlacedWordChip(
    word: AdvBuildWord,
    index: Int,
    isSubmitted: Boolean,
    color: Color,
    onRemove: (AdvBuildWord) -> Unit
) {
    val good = isSubmitted && color == Color(0xFF388E3C)
    val lip = when { !isSubmitted -> Color(0xFF2FA3E6); good -> Color(0xFF3CCF6E); else -> Color(0xFFE5484D) }
    val face = when {
        !isSubmitted -> listOf(Color(0xFF6CC4F5), Color(0xFF2FA3E6))
        good -> listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E))
        else -> listOf(Color(0xFFFF8A80), Color(0xFFE5484D))
    }
    StoryWordTile(
        text = if (index == 0) word.text.replaceFirstChar { it.uppercase() } else word.text.lowercase(),
        lip = lip,
        face = face,
        textColor = Color.White,
        onClick = if (!isSubmitted) ({ onRemove(word) }) else null
    )
}

// ── Word Pool ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordPool(
    availableWords: List<AdvBuildWord>,
    isSubmitted: Boolean,
    onPlace: (AdvBuildWord) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens8)) {
        Text(
            text = stringResource(R.string.word_pool),
            style = MaterialTheme.typography.labelMedium.scaled(),
            color = Color.Black.copy(alpha = 0.5f),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (availableWords.isEmpty() && !isSubmitted) {
            Text(
                text = "✓ All words placed!",
                style = MaterialTheme.typography.bodyMedium.scaled(),
                color = Color(0xFF1565C0),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier.fillMaxWidth()
            ) {
                availableWords.forEach { word ->
                    PoolWordChip(word = word, onClick = { onPlace(word) })
                }
            }
        }
    }
}

// ── Pool Word Chip ────────────────────────────────────────────────────────────

@Composable
private fun PoolWordChip(word: AdvBuildWord, onClick: () -> Unit) {
    StoryWordTile(text = word.text.lowercase(), lip = Color(0xFFFF8A3D), onClick = onClick)
}
