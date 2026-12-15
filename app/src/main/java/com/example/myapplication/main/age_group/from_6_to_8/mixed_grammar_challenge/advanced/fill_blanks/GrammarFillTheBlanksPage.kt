package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.fill_blanks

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.TextFormat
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
import com.example.myapplication.data.generation.loader.FillBlankWord
import com.example.myapplication.data.generation.loader.FillSlotState
import com.example.myapplication.data.generation.loader.SentenceSegment
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.fill_blanks.view_model.GrammarFillTheBlanksViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PrimaryGreen
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarFillTheBlanksPage(
    navController: NavController,
    viewModel: GrammarFillTheBlanksViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFF1DE), bottom = Color(0xFFFFD9B0))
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
                    title = stringResource(R.string.fill_the_blanks),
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
                        // Upright: picture + instruction on top, the sentence with its blanks full width, the word pool
                        // wrapping underneath, feedback and Next (filled slots live in the view model, so rotating keeps them)
                        GrammarPortraitBody(Modifier.weight(1f)) { w, h ->
                            GrammarPortraitPhotoWithBadge(
                                resId = getImageResForSentence(q.imageName),
                                width = w,
                                height = h,
                                reserved = 440.dp,
                                tilt = 1.2f
                            ) { FbInstructionBadge() }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(
                                    Dimens6,
                                    Alignment.CenterHorizontally
                                ),
                                verticalArrangement = Arrangement.spacedBy(Dimens6),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                q.segments.forEachIndexed { index, segment ->
                                    when (segment) {
                                        is SentenceSegment.Word -> {
                                            Text(
                                                text = if (index == 0) segment.text.replaceFirstChar { it.uppercase() }
                                                       else segment.text.lowercase(),
                                                style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                                                color = PlayPalette.Ink
                                            )
                                        }
                                        is SentenceSegment.Blank -> {
                                            val slot = segment.slot
                                            val placed = uiState.slotAnswers[slot.id]
                                            val slotState = viewModel.slotState(slot)
                                            BlankSlotChip(
                                                index = index,
                                                placed = placed,
                                                slotState = slotState,
                                                isSubmitted = uiState.isAnswerSubmitted,
                                                onRemove = { viewModel.removeWordFromSlot(slot.id) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (uiState.isAnswerSubmitted && uiState.correctSentence.isNotEmpty()) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(Dimens4)
                                ) {
                                    Text(
                                        text = stringResource(R.string.correct_sentence),
                                        style = MaterialTheme.typography.labelLarge.scaled(),
                                        color = PrimaryGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = uiState.correctSentence.replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodyMedium.scaled(),
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = Dimens12)
                                    )
                                }
                            }

                            if (!uiState.isAnswerSubmitted) {
                                WordPoolSection(
                                    availableWords = uiState.availableWords,
                                    onPlace = { word -> viewModel.placeWord(word) }
                                )
                            }

                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) },
                                subtitle = uiState.feedbackSubTitleRes?.let { stringResource(it) },
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.isAnswerSubmitted && uiState.isAnswerCorrect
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
                                .weight(0.35f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Spacer(Modifier.weight(1f))

                            // Image
                            getImageResForSentence(q.imageName)?.let { resId ->
                                StoryPhotoFrame(modifier = Modifier.fillMaxHeight(0.6f).aspectRatio(1f), tilt = 1.2f) {
                                    Image(
                                        painter = painterResource(resId),
                                        contentDescription = q.imageName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(Modifier.height(Dimens16))

                            // Instruction badge — purple (#6A1B9A)
                            FbInstructionBadge()

                            Spacer(Modifier.weight(1f))
                        }

                        // ── Right Panel: Sentence + Word Pool + Feedback (60%) ─
                        Column(
                            modifier = Modifier
                                .weight(0.65f)
                                .fillMaxHeight()
                                .padding(horizontal = Dimens16),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens16)
                        ) {
                            Spacer(Modifier.weight(1f))

                            // Sentence with inline blank slots
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(
                                    Dimens6,
                                    Alignment.CenterHorizontally
                                ),
                                verticalArrangement = Arrangement.spacedBy(Dimens6),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens16)
                            ) {
                                q.segments.forEachIndexed { index, segment ->
                                    when (segment) {
                                        is SentenceSegment.Word -> {
                                            Text(
                                                text = if (index == 0) segment.text.replaceFirstChar { it.uppercase() }
                                                       else segment.text.lowercase(),
                                                style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                                                color = PlayPalette.Ink
                                            )
                                        }
                                        is SentenceSegment.Blank -> {
                                            val slot = segment.slot
                                            val placed = uiState.slotAnswers[slot.id]
                                            val slotState = viewModel.slotState(slot)
                                            BlankSlotChip(
                                                index = index,
                                                placed = placed,
                                                slotState = slotState,
                                                isSubmitted = uiState.isAnswerSubmitted,
                                                onRemove = { viewModel.removeWordFromSlot(slot.id) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Correct sentence shown when answer is wrong (mirrors iOS)
                            if (uiState.isAnswerSubmitted && uiState.correctSentence.isNotEmpty()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(Dimens4)
                                ) {
                                    Text(
                                        text = stringResource(R.string.correct_sentence),
                                        style = MaterialTheme.typography.labelLarge.scaled(),
                                        color = PrimaryGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = uiState.correctSentence.replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.bodyMedium.scaled(),
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = Dimens12)
                                    )
                                }
                            }

                            // Hide word pool once answer submitted (mirrors iOS)
                            if (!uiState.isAnswerSubmitted) {
                                HorizontalDivider(
                                    color = Color.Gray.copy(alpha = 0.2f),
                                    modifier = Modifier.padding(horizontal = Dimens24)
                                )

                                WordPoolSection(
                                    availableWords = uiState.availableWords,
                                    onPlace = { word -> viewModel.placeWord(word) }
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            // Feedback
                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) },
                                subtitle = uiState.feedbackSubTitleRes?.let { stringResource(it) },
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.isAnswerSubmitted && uiState.isAnswerCorrect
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
private fun FbInstructionBadge() {
    val purple = Color(0xFF6A1B9A)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens6),
        modifier = Modifier
            .padding(horizontal = Dimens16)
            .padding(bottom = 4.dp)
            .flashCard(Color(0xFFFF8A3D), corner = 14.dp, lipSize = 4.dp)
            .padding(horizontal = Dimens12, vertical = Dimens8)
    ) {
        Icon(
            imageVector = Icons.Filled.TextFormat,
            contentDescription = null,
            tint = purple,
            modifier = Modifier.size(Dimens16)
        )
        Text(
            text = AnnotatedString.fromHtml(stringResource(R.string.tap_a_word_to_place_it_in_the_blank)),
            style = MaterialTheme.typography.bodySmall.scaled(),
            color = Color.Black.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
    }
}

// ── Blank Slot Chip ───────────────────────────────────────────────────────────

@Composable
private fun BlankSlotChip(
    index: Int,
    placed: FillBlankWord?,
    slotState: FillSlotState,
    isSubmitted: Boolean,
    onRemove: () -> Unit
) {
    if (placed != null) {
        // A placed word: a candy tile (gold while checking, then green / red)
        val lip = when (slotState) { FillSlotState.CORRECT -> Color(0xFF3CCF6E); FillSlotState.WRONG -> Color(0xFFE5484D); else -> Color(0xFFFF8A3D) }
        val face = when (slotState) {
            FillSlotState.CORRECT -> listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E))
            FillSlotState.WRONG -> listOf(Color(0xFFFF8A80), Color(0xFFE5484D))
            else -> listOf(Color(0xFFFFC233), Color(0xFFFF8A3D))
        }
        val mark = if (isSubmitted) (if (slotState == FillSlotState.CORRECT) "✓ " else "✕ ") else ""
        StoryWordTile(
            text = mark + if (index == 0) placed.word.replaceFirstChar { it.uppercase() } else placed.word.lowercase(),
            lip = lip,
            face = face,
            textColor = Color.White,
            onClick = if (!isSubmitted) onRemove else null
        )
    } else {
        // Empty blank: a dashed slot
        Text(
            text = "_____",
            style = MaterialTheme.typography.titleLarge.scaled().baloo(),
            color = Color.Transparent,
            modifier = Modifier
                .padding(bottom = 5.dp)
                .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .dashedBorder(Color(0xFFFF8A3D), 14.dp)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

/** A dashed rounded outline. */
private fun Modifier.dashedBorder(color: Color, corner: androidx.compose.ui.unit.Dp): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(corner.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 2.5.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
        )
    )
}

// ── Word Pool ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordPoolSection(
    availableWords: List<FillBlankWord>,
    onPlace: (FillBlankWord) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens8)) {
        Text(
            text = "Word Pool",
            style = MaterialTheme.typography.labelMedium.scaled(),
            color = Color.Black.copy(alpha = 0.5f),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (availableWords.isEmpty()) {
            Text(
                text = "✓ All words placed!",
                style = MaterialTheme.typography.bodyMedium.scaled(),
                color = Color(0xFF6A1B9A),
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
                    FbPoolWordChip(word = word, onClick = { onPlace(word) })
                }
            }
        }
    }
}

// ── Pool Word Chip ────────────────────────────────────────────────────────────

@Composable
private fun FbPoolWordChip(word: FillBlankWord, onClick: () -> Unit) {
    StoryWordTile(text = word.word.lowercase(), lip = Color(0xFF2FA3E6), onClick = onClick)
}
