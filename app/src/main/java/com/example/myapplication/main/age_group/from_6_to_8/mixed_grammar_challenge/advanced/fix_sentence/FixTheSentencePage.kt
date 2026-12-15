package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.fix_sentence

import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitBody
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitPhotoWithBadge
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryWordTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.fix_sentence.view_model.FixOptionState
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced.fix_sentence.view_model.FixTheSentenceViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.mixGrammarAdvanceFixSentenceImageSize
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FixTheSentencePage(
    navController: NavController,
    viewModel: FixTheSentenceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFEAF0), bottom = Color(0xFFFFD3E0))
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
            val portrait = isPortraitNow()
            // ── Header ────────────────────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    title = stringResource(R.string.fix_the_sentence),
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
                        onClick = { viewModel.moveToNext() }
                    )
                    Spacer(Modifier.width(maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp)))
                }
            }

            // ── Body ──────────────────────────────────────────────────────────
            uiState.currentQuestion?.let { q ->
                    val typeColor = viewModel.typeColor(q.targetType)

                    if (portrait) {
                        // Upright: picture + instruction on top, the sentence wrapping full width, the choices
                        // wrapping underneath, feedback and Next at the bottom
                        GrammarPortraitBody(Modifier.weight(1f)) { w, h ->
                            GrammarPortraitPhotoWithBadge(
                                resId = getImageResForSentence(q.imageName),
                                width = w,
                                height = h,
                                reserved = 400.dp
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(Dimens8),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(bottom = 4.dp)
                                            .flashCard(Color(0xFFE5484D), corner = 14.dp, lipSize = 4.dp)
                                            .padding(horizontal = Dimens12, vertical = Dimens8),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Dimens6)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCut,
                                            contentDescription = null,
                                            tint = Color(0xFFC62828),
                                            modifier = Modifier.size(Dimens16)
                                        )
                                        Text(
                                            text = AnnotatedString.fromHtml(stringResource(R.string.tap_the_correct_word_to_replace_wrong_word)),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.Black.copy(alpha = 0.75f)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(Dimens6)
                                    ) {
                                        Icon(
                                            imageVector = viewModel.typeIcon(q.targetType),
                                            contentDescription = null,
                                            tint = typeColor,
                                            modifier = Modifier.size(Dimens16)
                                        )
                                        Text(
                                            text = buildAnnotatedString {
                                                append("Pick the correct ")
                                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                                    append(viewModel.typeLabel(q.targetType).lowercase())
                                                }
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = typeColor
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                q.displayWords.forEachIndexed { index, fixWord ->
                                    val displayText = if (index == 0)
                                        fixWord.text.replaceFirstChar { it.uppercaseChar() }
                                    else
                                        fixWord.text

                                    if (fixWord.isWrong) {
                                        Text(
                                            text = displayText,
                                            style = MaterialTheme.typography.titleLarge.baloo(),
                                            color = Color.White,
                                            modifier = Modifier
                                                .padding(start = 3.dp, end = 3.dp, top = 4.dp, bottom = 7.dp)
                                                .drawBehind { drawRoundRect(Color(0xFFB93636), Offset(0f, 3.dp.toPx()), size, CornerRadius(12.dp.toPx())) }
                                                .background(Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFE5484D))), RoundedCornerShape(12.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    } else {
                                        Text(
                                            text = displayText,
                                            style = MaterialTheme.typography.titleLarge.baloo(),
                                            color = PlayPalette.Ink,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(Dimens8),
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                q.options.forEach { option ->
                                    FixOptionChip(
                                        option = option,
                                        state = viewModel.optionState(option),
                                        enabled = !uiState.isAnswerSubmitted,
                                        onClick = { viewModel.selectOption(option) }
                                    )
                                }
                            }

                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) } ?: "",
                                subtitle = uiState.feedbackSubTitle ?: "",
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.isAnswerSubmitted
                            )

                            StoryNextButton(
                                text = if (uiState.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next),
                                enabled = uiState.showNext,
                                onClick = { viewModel.moveToNext() }
                            )
                        }
                    } else
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Dimens16),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(1f))

                        if (DeviceInfo.isTablet){
                            getImageResForSentence(q.imageName)?.let { resId ->
                                StoryPhotoFrame(modifier = Modifier.size(mixGrammarAdvanceFixSentenceImageSize * 1.6f)) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(Modifier.height(Dimens16))
                        }

                        // ── Image + instruction panel ─────────────────────────
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Image
                            if (!DeviceInfo.isTablet){
                                getImageResForSentence(q.imageName)?.let { resId ->
                                    StoryPhotoFrame(modifier = Modifier.size(mixGrammarAdvanceFixSentenceImageSize)) {
                                        Image(
                                            painter = painterResource(id = resId),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(Dimens16))

                            // Instruction badge + hint line
                            Column(
                                verticalArrangement = Arrangement.spacedBy(Dimens8),
                                horizontalAlignment = if (DeviceInfo.isTablet) {
                                    Alignment.CenterHorizontally
                                } else {
                                    Alignment.Start
                                }
                            ) {
                                // Instruction badge (scissors)
                                Row(
                                    modifier = Modifier
                                        .padding(bottom = 4.dp)
                                        .flashCard(Color(0xFFE5484D), corner = 14.dp, lipSize = 4.dp)
                                        .padding(horizontal = Dimens12, vertical = Dimens8),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens6)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCut,
                                        contentDescription = null,
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(Dimens16)
                                    )
                                    Text(
                                        text = AnnotatedString.fromHtml(stringResource(R.string.tap_the_correct_word_to_replace_wrong_word)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black.copy(alpha = 0.75f)
                                    )
                                }

                                // Hint line: "Pick the correct [noun/verb/...]"
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens6)
                                ) {
                                    Icon(
                                        imageVector = viewModel.typeIcon(q.targetType),
                                        contentDescription = null,
                                        tint = typeColor,
                                        modifier = Modifier.size(Dimens16)
                                    )
                                    Text(
                                        text = buildAnnotatedString {
                                            append("Pick the correct ")
                                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                                append(viewModel.typeLabel(q.targetType).lowercase())
                                            }
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = typeColor
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(Dimens24))

                        // ── Sentence word chips ───────────────────────────────
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            q.displayWords.forEachIndexed { index, fixWord ->
                                val displayText = if (index == 0)
                                    fixWord.text.replaceFirstChar { it.uppercaseChar() }
                                else
                                    fixWord.text

                                if (fixWord.isWrong) {
                                    Text(
                                        text = displayText,
                                        style = MaterialTheme.typography.titleMedium.baloo(),
                                        color = Color.White,
                                        modifier = Modifier
                                            .padding(start = 3.dp, end = 3.dp, top = 4.dp, bottom = 7.dp)
                                            .drawBehind { drawRoundRect(Color(0xFFB93636), Offset(0f, 3.dp.toPx()), size, CornerRadius(12.dp.toPx())) }
                                            .background(Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFE5484D))), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                } else {
                                    Text(
                                        text = displayText,
                                        style = MaterialTheme.typography.titleMedium.baloo(),
                                        color = PlayPalette.Ink,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(Dimens24))

                        // ── Option chips ──────────────────────────────────────
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            q.options.forEachIndexed { index, option ->
                                if (index > 0) Spacer(Modifier.width(Dimens12))
                                FixOptionChip(
                                    option = option,
                                    state = viewModel.optionState(option),
                                    enabled = !uiState.isAnswerSubmitted,
                                    onClick = { viewModel.selectOption(option) }
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        // ── Feedback ──────────────────────────────────────────
                        FeedbackText(
                            title = uiState.feedbackTitleRes?.let { stringResource(it) }?:"",
                            subtitle = uiState.feedbackSubTitle ?: "",
                            isSuccess = uiState.isAnswerCorrect,
                            isVisible = uiState.isAnswerSubmitted,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(Modifier.height(Dimens16))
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

// ── Option Chip ───────────────────────────────────────────────────────────────

@Composable
private fun FixOptionChip(
    option: String,
    state: FixOptionState,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val lip: Color
    val face: List<Color>?
    val fg: Color
    when (state) {
        FixOptionState.NORMAL -> { lip = Color(0xFF2FA3E6); face = null; fg = PlayPalette.Ink }
        FixOptionState.SELECTED -> { lip = Color(0xFFFF8A3D); face = listOf(Color(0xFFFFC233), Color(0xFFFF8A3D)); fg = Color.White }
        FixOptionState.CORRECT -> { lip = Color(0xFF3CCF6E); face = listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E)); fg = Color.White }
        FixOptionState.WRONG -> { lip = Color(0xFFE5484D); face = listOf(Color(0xFFFF8A80), Color(0xFFE5484D)); fg = Color.White }
    }
    StoryWordTile(
        text = option.lowercase(),
        lip = lip,
        face = face,
        textColor = fg,
        onClick = if (enabled) onClick else null
    )
}
