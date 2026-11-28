package com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.pronouns.practice

import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionState
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_6_to_8.common.BlankSentenceView
import com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.pronouns.practice.view_model.PronounPracticeViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.grammarBasicOptionsHeight
import com.example.myapplication.ui.theme.AppDimens.grammarBasicPronounOptionsWidth
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import kotlin.collections.chunked
import kotlin.collections.forEach
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@Composable
fun PronounPracticePage(
    navController: NavController,
    viewModel: PronounPracticeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        PlayWallBackdrop(top = Color(0xFFE3F3FF), bottom = Color(0xFFBFE3FA))
        PlayReactionLayer(isCorrect = if (uiState.showNext) uiState.isAnswerCorrect else null, token = "${uiState.currentIndex}-${if (uiState.showNext) uiState.isAnswerCorrect else null}")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                BackButtonWithText(
                    title = stringResource(R.string.practice_pronouns),
                    onBackClick = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.weight(1f)
                )

                StoryProgressPill(
                    current = uiState.currentIndex,
                    total = uiState.questions.size,
                    modifier = Modifier.padding(end = 12.dp)
                )

                StoryNextButton(
                    text = if (uiState.selectedAnswer != null && viewModel.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next_sentence),
                    enabled = uiState.selectedAnswer != null,
                    onClick = { viewModel.moveToNextQuestion() }
                )
                Spacer(Modifier.width(maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp)))
            }

            Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Dimens8)
                    ) {
                        Spacer(modifier = Modifier.weight(1f))

                        uiState.currentQuestion?.let { question ->
                            BlankSentenceView(
                                sentence = question.question,
                                correctAnswer = question.correctAnswer,
                                selectedAnswer = uiState.selectedAnswer,
                                isAnswerCorrect = uiState.isAnswerCorrect,
                                options = question.options,
                                modifier = Modifier
                                    .padding(horizontal = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp)
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .flashCard(Color(0xFF2FA3E6), corner = 22.dp)
                                    .padding(horizontal = 24.dp, vertical = 12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimens8))

                        val correctWord = uiState.currentQuestion?.correctAnswer
                        uiState.shuffledOptions.chunked(2).forEachIndexed { rowIdx, rowItems ->

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(0.7f)
                            ) {
                                rowItems.forEachIndexed { colIdx, word ->
                                    val state = when {
                                        uiState.selectedAnswer == null -> StoryOptionState.Idle
                                        word == correctWord -> StoryOptionState.Right
                                        word == uiState.selectedAnswer -> StoryOptionState.Wrong
                                        else -> StoryOptionState.Dim
                                    }
                                    StoryOptionTile(
                                        text = word,
                                        state = state,
                                        index = rowIdx * 2 + colIdx,
                                        enabled = !uiState.showNext,
                                        onClick = { viewModel.selectAnswer(word) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Text(
                            text = AnnotatedString.fromHtml(stringResource(R.string.tap_the_correct_pronoun)),
                            style = MaterialTheme.typography.bodyLarge.scaled(),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        FeedbackText(
                            title = uiState.feedbackTextRes?.let { stringResource(it) }?:"",
                            subtitle = uiState.feedbackSubTextRes?.let { stringResource(it) }?:"",
                            isSuccess = uiState.isAnswerCorrect,
                            isVisible = uiState.showNext
                        )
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
