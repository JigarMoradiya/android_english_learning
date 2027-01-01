package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.beginner.multiple_choice

import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitBody
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitPhoto
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.grammarPhotoFit
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionState
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.beginner.multiple_choice.view_model.GrammarMultipleChoiceViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.grammarBasicBeginnerMultipleChoiceOptionsHeight
import com.example.myapplication.ui.theme.AppDimens.grammarBasicBeginnerMultipleChoiceOptionsWidth
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@Composable
fun GrammarMultipleChoicePage(
    navController: NavController,
    viewModel: GrammarMultipleChoiceViewModel = hiltViewModel()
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
                    title = "Multiple Choice",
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

                    val typeColor = viewModel.typeColor(q.targetType)
                    val typeLabel = viewModel.typeLabel(q.targetType)
                    val typeIcon  = viewModel.typeIcon(q.targetType)

                    if (portrait) {
                        // Upright: picture, sentence, badge, the three options full width, feedback, Next
                        GrammarPortraitBody(Modifier.weight(1f), bottomRoom = 8.dp) { w, h ->
                            getImageResForSentence(q.imageName)?.let {
                                GrammarPortraitPhoto(it, grammarPhotoFit(w, h, 510.dp), tilt = 1.2f)
                            }

                            Text(
                                text = q.sentence,
                                style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                                color = PlayPalette.Ink,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                                    .flashCard(Color(0xFFFF8A3D), corner = 16.dp, lipSize = 4.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            )

                            MultipleChoiceTypeBadge(
                                icon = typeIcon,
                                typeLabel = typeLabel,
                                typeColor = typeColor
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(Dimens10),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val answered = q.options.any { viewModel.optionType(it).let { t -> t == ButtonType.GREEN || t == ButtonType.RED } }
                                q.options.forEachIndexed { i, option ->
                                    val type = viewModel.optionType(option)
                                    val state = when {
                                        type == ButtonType.GREEN -> StoryOptionState.Right
                                        type == ButtonType.RED -> StoryOptionState.Wrong
                                        answered -> StoryOptionState.Dim
                                        else -> StoryOptionState.Idle
                                    }
                                    StoryOptionTile(
                                        text = option,
                                        state = state,
                                        index = i,
                                        enabled = !uiState.showNext,
                                        onClick = { viewModel.selectAnswer(option) },
                                        modifier = Modifier.fillMaxWidth(0.92f)
                                    )
                                }
                            }

                            val portraitSubtitle = if (uiState.showNext) {
                                if (uiState.isAnswerCorrect) {
                                    uiState.feedbackSubTitle?.let { stringResource(it) }
                                } else {
                                    stringResource(R.string.the_was_font_color_2e7d32_b_b_font, typeLabel.lowercase(), q.correctWord)
                                }
                            } else {
                                ""
                            }
                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) } ?: "",
                                subtitle = portraitSubtitle,
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.showNext,
                            )

                            StoryNextButton(
                                text = if (uiState.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next),
                                enabled = uiState.showNext,
                                onClick = { viewModel.moveToNextQuestion() }
                            )
                        }
                    } else
                    // HStack: Left 50% image+sentence | Right 50% badge+options+feedback
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {

                        // ── Left section: Image + Sentence (50%) ─────────────
                        Column(
                            modifier = Modifier
                                .weight(0.5f)
                                .fillMaxHeight()
                                .padding(horizontal = Dimens16),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Spacer(Modifier.weight(1f))

                            getImageResForSentence(q.imageName)?.let {
                                StoryPhotoFrame(modifier = Modifier.fillMaxHeight(0.62f).aspectRatio(1f), tilt = 1.2f) {
                                    Image(
                                        painter = painterResource(it),
                                        contentDescription = q.imageName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(Modifier.height(Dimens10))

                            Text(
                                text = q.sentence,
                                style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                                color = PlayPalette.Ink,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(bottom = 4.dp)
                                    .flashCard(Color(0xFFFF8A3D), corner = 16.dp, lipSize = 4.dp)
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )

                            Spacer(Modifier.weight(1f))
                        }

                        // ── Right section: Badge + Options + Feedback (50%) ───
                        Column(
                            modifier = Modifier
                                .weight(0.5f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens10)
                        ) {
                            Spacer(Modifier.weight(1f))

                            // Type badge: "Which word is the [VERB]?"
                            MultipleChoiceTypeBadge(
                                icon = typeIcon,
                                typeLabel = typeLabel,
                                typeColor = typeColor
                            )

                            // 3 option buttons stacked vertically
                            Column(
                                verticalArrangement = Arrangement.spacedBy(Dimens10),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                val answered = q.options.any { viewModel.optionType(it).let { t -> t == ButtonType.GREEN || t == ButtonType.RED } }
                                q.options.forEachIndexed { i, option ->
                                    val type = viewModel.optionType(option)
                                    val state = when {
                                        type == ButtonType.GREEN -> StoryOptionState.Right
                                        type == ButtonType.RED -> StoryOptionState.Wrong
                                        answered -> StoryOptionState.Dim
                                        else -> StoryOptionState.Idle
                                    }
                                    StoryOptionTile(
                                        text = option,
                                        state = state,
                                        index = i,
                                        enabled = !uiState.showNext,
                                        onClick = { viewModel.selectAnswer(option) },
                                        modifier = Modifier.width(grammarBasicBeginnerMultipleChoiceOptionsWidth + 40.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            // Feedback overlay pinned to bottom of right section
                            val subtitle = if (uiState.showNext){
                                if (uiState.isAnswerCorrect){
                                    uiState.feedbackSubTitle?.let { stringResource(it) }
                                }else{
                                    stringResource(R.string.the_was_font_color_2e7d32_b_b_font, typeLabel.lowercase(), q.correctWord)
                                }
                            }else{
                                ""
                            }

                            FeedbackText(
                                title = uiState.feedbackTitleRes?.let { stringResource(it) }?:"",
                                subtitle = subtitle,
                                isSuccess = uiState.isAnswerCorrect,
                                isVisible = uiState.showNext,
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

// ── Type Badge ────────────────────────────────────────────────────────────────
// "Which word is the [VERB]?"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultipleChoiceTypeBadge(
    icon: ImageVector,
    typeLabel: String,
    typeColor: Color
) {
    val parts: @Composable () -> Unit = {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = typeColor,
            modifier = Modifier.size(18.dp)
        )

        Text(
            text = "Which word is the",
            style = MaterialTheme.typography.bodyMedium.scaled(),
            color = Color.Black.copy(alpha = 0.7f)
        )

        Text(
            text = typeLabel,
            style = MaterialTheme.typography.bodyMedium.scaled(),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .background(typeColor, RoundedCornerShape(50.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )

        Text(
            text = "?",
            style = MaterialTheme.typography.bodyMedium.scaled(),
            color = Color.Black.copy(alpha = 0.7f)
        )
    }
    if (isPortraitNow()) {
        // wraps onto a second line on a narrow screen
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(bottom = 4.dp)
                .flashCard(typeColor, corner = 16.dp, lipSize = 4.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) { parts() }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(bottom = 4.dp)
                .flashCard(typeColor, corner = 16.dp, lipSize = 4.dp)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) { parts() }
    }
}
