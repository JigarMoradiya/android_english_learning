package com.example.myapplication.main.age_group.from_6_to_8.fill_the_missing_word

import com.example.myapplication.main.common.PlayReactionLayer
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryQuestionCard
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionState
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitQuizStage
import com.example.myapplication.main.age_group.from_6_to_8.common.QuizHero
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitHeaderRow
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitStoryOptionGrid
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitStoryNext
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.ReadSentenceItemNew
import com.example.myapplication.data.model.SentenceLevel
import com.example.myapplication.data.model.UnitSelectionScreen
import com.example.myapplication.main.age_group.from_6_to_8.fill_the_missing_word.view_model.FillTheMissingWordViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.AppDimens.listenAndAnswerOptionsHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import kotlin.collections.chunked
import kotlin.collections.forEach
import kotlin.text.replaceFirstChar
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
@Composable
fun FillTheMissingWordPage(
    screenType: UnitSelectionScreen,
    lessonData: ReadSentenceItemNew,
    level: SentenceLevel,
    navController: NavController,
    viewModel: FillTheMissingWordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.setScreenTypeAndLessonData(screenType, lessonData, level)
    }
    Box(modifier = Modifier.fillMaxSize()) {

        PlayWallBackdrop(top = Color(0xFFFFEAF0), bottom = Color(0xFFFFD3E0))
        PlayReactionLayer(isCorrect = uiState.selectedAnswer?.let { sel -> viewModel.backgroundType(sel) == ButtonType.GREEN }, token = "${uiState.currentIndex}-${uiState.selectedAnswer?.let { sel -> viewModel.backgroundType(sel) == ButtonType.GREEN }}")
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            // HEADER
            if (isPortraitNow()) {
                BackButtonWithText(
                    title = stringResource(R.string.fillTheMissingWord),
                    onBackClick = { navController.popBackStack() }
                )
                
            } else Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                BackButtonWithText(
                    title = stringResource(R.string.fillTheMissingWord),
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )

                val headerMod = Modifier.padding(end = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp, top = DeviceInfo.screenTopPadding())
                // a picture is the page's hero; without one the icon + progress block stands in for it
                if (getImageResForSentence(uiState.lessonData?.imageName) != null) StoryProgressPill(
                    current = uiState.currentIndex,
                    total = uiState.questions.size,
                    modifier = headerMod
                ) else QuizHero(
                    emoji = "✏️",
                    index = uiState.currentIndex,
                    total = uiState.questions.size,
                    portrait = false,
                    modifier = headerMod
                )
            }


            if (isPortraitNow()) {
                if (!uiState.showResult) {
                    val photoRes = getImageResForSentence(uiState.lessonData?.imageName)
                    // upright: the photo on top (as big as the height allows), question, answers two per line, NEXT centred
                    PortraitQuizStage(
                        modifier = Modifier.weight(1f),
                        bottomBar = { PortraitStoryNext(
                                enabled = uiState.selectedAnswer != null,
                                onClick = { viewModel.nextQuestion() }
                            ) },
                        scrollToEndKey = uiState.selectedAnswer,
                        top = { if (photoRes != null) StoryProgressPill(
                        current = uiState.currentIndex,
                        total = uiState.questions.size,
                    ) else QuizHero("✏️", uiState.currentIndex, uiState.questions.size, portrait = true) },
                        hasImage = photoRes != null,
                        belowImage = { 112.dp + 76.dp * ((uiState.options.size + 1) / 2) + 66.dp },
                        image = { side ->
                            if (photoRes != null) {
                                StoryPhotoFrame(modifier = Modifier.size(side), tilt = 1.2f) {
                                    Image(
                                        painter = painterResource(photoRes),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    ) {
                        uiState.currentQuestion?.let { currentQuestion ->
                            StoryQuestionCard(text = uiState.displaySentence, tint = Color(0xFFFF6F91), icon = "Aa")
                            PortraitStoryOptionGrid(
                                options = uiState.options,
                                typeOf = { viewModel.backgroundType(it) },
                                answered = uiState.selectedAnswer != null,
                                onPick = { viewModel.selectAnswer(it) }
                            )
                            
                        }
                    }
                }
            } else Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens16),
                    modifier = Modifier.fillMaxSize()
                        .padding(horizontal = Dimens16).padding(bottom = Dimens16)
                ) {

                    // 🟩 CENTER IMAGE
                    getImageResForSentence(uiState.lessonData?.imageName)?.let { resId ->
                        val modifier : Modifier = if (isTablet){
                            val screenHeight = with(LocalDensity.current) {
                                LocalWindowInfo.current.containerSize.height.toDp()
                            }
                            Modifier.size(screenHeight * 0.5f) // 50% of screen height
                        } else{
                            Modifier.padding(top = 14.dp).aspectRatio(1f)  // keeps the tape clear of the header // perfect square
                        }
                        StoryPhotoFrame(modifier = modifier, tilt = 1.2f) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (!uiState.showResult) {
                        Column(modifier = Modifier.weight(1f),verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            uiState.currentQuestion?.let{ currentQuestion ->

                                StoryQuestionCard(text = uiState.displaySentence, tint = Color(0xFFFF6F91), icon = "Aa")

                                // Split list into rows of 2
                                uiState.options.chunked(2).forEachIndexed { rowIdx, rowItems ->

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        rowItems.forEachIndexed { colIdx, word ->
                                            val state = when {
                                                uiState.selectedAnswer == null -> StoryOptionState.Idle
                                                viewModel.backgroundType(word) == ButtonType.GREEN -> StoryOptionState.Right
                                                viewModel.backgroundType(word) == ButtonType.RED -> StoryOptionState.Wrong
                                                else -> StoryOptionState.Dim
                                            }
                                            StoryOptionTile(
                                                text = word.replaceFirstChar { it.uppercase() },
                                                state = state,
                                                index = rowIdx * 2 + colIdx,
                                                enabled = uiState.selectedAnswer == null,
                                                onClick = { viewModel.selectAnswer(word) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        // 👇 Important: if odd items (safety)
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f) )
                                        }
                                    }
                                }

                                Row {
                                    Spacer(Modifier.weight(1f))
                                    StoryNextButton(
                                        text = stringResource(R.string.next),
                                        enabled = uiState.selectedAnswer != null,
                                        onClick = { viewModel.nextQuestion() }
                                    )
                                }
                            }

                        }
                    }
                }
            }

        }

        if (uiState.showResult) {
            val accuracy = if (uiState.questions.isNotEmpty()) uiState.score.toFloat() / uiState.questions.size else 0f
            ActivityCompletePopup(
                stars = when {
                    accuracy >= 0.8f -> 3
                    accuracy >= 0.5f -> 2
                    else -> 1
                },
                score = uiState.score,
                total = uiState.questions.size,
                scoreLabel = stringResource(R.string.correct_answers),
                feedbackTextRes = when {
                    accuracy >= 0.8f -> R.string.feedbackPhrases_1
                    accuracy >= 0.5f -> R.string.feedbackPhrases_2
                    else -> R.string.feedbackPhrases_3
                },
                onNext = null,
                dismissLabel = stringResource(R.string.go_back_to_lesson),
                dismissType = ButtonType.GREEN,
                onClose = { navController.popBackStack() }
            )
        }
    }
}