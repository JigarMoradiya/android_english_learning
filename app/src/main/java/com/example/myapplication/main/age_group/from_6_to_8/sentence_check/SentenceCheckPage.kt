package com.example.myapplication.main.age_group.from_6_to_8.sentence_check

import com.example.myapplication.main.common.PlayReactionLayer
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryQuestionCard
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.QuizHero
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionState
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitQuizStage
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitHeaderRow
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitStoryNext
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.example.myapplication.data.generation.loader.SentenceBuilderLogic
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.SentenceLevel
import com.example.myapplication.data.model.SentenceUnit
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.age_group.from_6_to_8.sentence_check.view_model.SentenceCheckViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import androidx.compose.ui.text.style.TextAlign
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.AppDimens.listenAndAnswerOptionsHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@Composable
fun SentenceCheckPage(
    unit : SentenceUnit,
    level : SentenceLevel,
    navController: NavController,
    viewModel: SentenceCheckViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.setData(unit, level)
    }
    Box(modifier = Modifier.fillMaxSize()) {

        PlayWallBackdrop(top = Color(0xFFFFF6CC), bottom = Color(0xFFFFE49C))
        PlayReactionLayer(isCorrect = uiState.selectedAnswer?.let { sel -> viewModel.backgroundType(sel) == ButtonType.GREEN }, token = "${uiState.currentIndex}-${uiState.selectedAnswer?.let { sel -> viewModel.backgroundType(sel) == ButtonType.GREEN }}")
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            // HEADER
            if (isPortraitNow()) {
                BackButtonWithText(
                    title = stringResource(R.string.sentenceCheck),
                    onBackClick = { navController.popBackStack() }
                )
                
            } else Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButtonWithText(
                    title = stringResource(R.string.sentenceCheck),
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )
                val headerMod = Modifier.padding(end = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp, top = DeviceInfo.screenTopPadding())
                // a picture is the page's hero; without one the icon + progress block stands in for it
                if (getImageResForSentence(uiState.currentQuestion?.imageName) != null) StoryProgressPill(
                    current = uiState.currentIndex,
                    total = uiState.questions.size,
                    modifier = headerMod
                ) else QuizHero(
                    emoji = "🔍",
                    index = uiState.currentIndex,
                    total = uiState.questions.size,
                    portrait = false,
                    modifier = headerMod
                )
            }

            if (isPortraitNow()) {
                if (!uiState.showResult) {
                    val photoRes = getImageResForSentence(uiState.currentQuestion?.imageName)
                    // upright: photo on top, the statement, TRUE / FALSE as two big tiles side by side, the note, NEXT
                    PortraitQuizStage(
                        modifier = Modifier.weight(1f),
                        bottomBar = { PortraitStoryNext(
                                enabled = uiState.selectedAnswer != null,
                                onClick = { viewModel.next() }
                            ) },
                        scrollToEndKey = uiState.selectedAnswer,
                        top = { if (photoRes != null) StoryProgressPill(
                        current = uiState.currentIndex,
                        total = uiState.questions.size,
                    ) else QuizHero("🔍", uiState.currentIndex, uiState.questions.size, portrait = true) },
                        hasImage = photoRes != null,
                        belowImage = { 110.dp + 92.dp + 112.dp + 66.dp },
                        image = { side ->
                            if (photoRes != null) {
                                StoryPhotoFrame(modifier = Modifier.size(side)) {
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
                            StoryQuestionCard(text = currentQuestion.statement, tint = Color(0xFF2FA3E6))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                uiState.options.forEachIndexed { i, word ->
                                    val state = when {
                                        uiState.selectedAnswer == null -> StoryOptionState.Idle
                                        viewModel.backgroundType(word) == ButtonType.GREEN -> StoryOptionState.Right
                                        viewModel.backgroundType(word) == ButtonType.RED -> StoryOptionState.Wrong
                                        else -> StoryOptionState.Dim
                                    }
                                    val isTrue = word.lowercase().startsWith("t")
                                    StoryOptionTile(
                                        text = word.uppercase(),
                                        state = state,
                                        index = i,
                                        enabled = uiState.selectedAnswer == null,
                                        lipColor = if (isTrue) Color(0xFF3CCF6E) else Color(0xFFE5484D),
                                        idleIcon = if (isTrue) "✓" else "✕",
                                        onClick = { viewModel.selectAnswer(word) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 76.dp)
                                    )
                                }
                            }

                            // Explanation shown after answering. (item 3.2)
                            currentQuestion.explanation
                                ?.takeIf { it.isNotEmpty() && uiState.selectedAnswer != null }
                                ?.let { explanation ->
                                    CheckExplanationCard(
                                        explanation = explanation,
                                        isCorrect = uiState.selectedAnswer.equals(uiState.correctAnswer, ignoreCase = true)
                                    )
                                }

                            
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
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Dimens16)
                        .padding(bottom = Dimens16)
                ) {
                    // IMAGE
                    getImageResForSentence(uiState.currentQuestion?.imageName)?.let { resId ->
                        val modifier: Modifier = if (isTablet) {
                            val screenHeight = with(LocalDensity.current) {
                                LocalWindowInfo.current.containerSize.height.toDp()
                            }
                            Modifier.size(screenHeight * 0.5f)
                        } else {
                            Modifier.padding(top = 14.dp).aspectRatio(1f)  // keeps the tape clear of the header
                        }
                        StoryPhotoFrame(modifier = modifier) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    if (!uiState.showResult) {
                        // Tighter gaps + scroll safety net: a two-line explanation used to squash NEXT.
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            uiState.currentQuestion?.let { currentQuestion ->

                                StoryQuestionCard(text = currentQuestion.statement, tint = Color(0xFF2FA3E6))

                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    uiState.options.forEachIndexed { i, word ->
                                        val state = when {
                                            uiState.selectedAnswer == null -> StoryOptionState.Idle
                                            viewModel.backgroundType(word) == ButtonType.GREEN -> StoryOptionState.Right
                                            viewModel.backgroundType(word) == ButtonType.RED -> StoryOptionState.Wrong
                                            else -> StoryOptionState.Dim
                                        }
                                        val isTrue = word.lowercase().startsWith("t")
                                        StoryOptionTile(
                                            text = word.uppercase(),
                                            state = state,
                                            index = i,
                                            enabled = uiState.selectedAnswer == null,
                                            lipColor = if (isTrue) Color(0xFF3CCF6E) else Color(0xFFE5484D),
                                            idleIcon = if (isTrue) "✓" else "✕",
                                            onClick = { viewModel.selectAnswer(word) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                // Explanation shown after answering. (item 3.2)
                                currentQuestion.explanation
                                    ?.takeIf { it.isNotEmpty() && uiState.selectedAnswer != null }
                                    ?.let { explanation ->
                                        // Bold + green the corrected sentence after the shared prefix. (item 3.2)
                                        val prefix = SentenceBuilderLogic.CORRECT_SENTENCE_PREFIX
                                        val styled = if (explanation.startsWith(prefix)) {
                                            buildAnnotatedString {
                                                withStyle(SpanStyle(color = Color.Black)) { append(prefix) }
                                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))) {
                                                    append(explanation.removePrefix(prefix))
                                                }
                                            }
                                        } else {
                                            buildAnnotatedString { withStyle(SpanStyle(color = Color.Black)) { append(explanation) } }
                                        }
                                        val isCorrect = uiState.selectedAnswer.equals(uiState.correctAnswer, ignoreCase = true)
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 5.dp)
                                                .flashCard(if (isCorrect) Color(0xFF3CCF6E) else Color(0xFFFF8A3D), corner = 18.dp, lipSize = 5.dp)
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            Text(if (isCorrect) "✓" else "!", color = if (isCorrect) Color(0xFF2E9E5B) else Color(0xFFFF8A3D), fontSize = 26.sp)
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = if (isCorrect) "Correct!" else "Not quite.",
                                                    style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                                                    color = if (isCorrect) Color(0xFF2E9E5B) else Color(0xFFC23B3B)
                                                )
                                                Text(
                                                    text = styled,
                                                    style = MaterialTheme.typography.bodyLarge.scaled()
                                                )
                                            }
                                        }
                                    }

                                Row {
                                    Spacer(Modifier.weight(1f))
                                    StoryNextButton(
                                        text = stringResource(R.string.next),
                                        enabled = uiState.selectedAnswer != null,
                                        onClick = { viewModel.next() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showResult) {
            val accuracy = if (uiState.questions.isEmpty()) 0.0
                else uiState.score.toDouble() / uiState.questions.size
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

/** The "Correct! / Not quite." note with the corrected sentence (upright layout; landscape draws the same inline). */
@Composable
private fun CheckExplanationCard(explanation: String, isCorrect: Boolean) {
    val prefix = SentenceBuilderLogic.CORRECT_SENTENCE_PREFIX
    val styled = if (explanation.startsWith(prefix)) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = Color.Black)) { append(prefix) }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))) {
                append(explanation.removePrefix(prefix))
            }
        }
    } else {
        buildAnnotatedString { withStyle(SpanStyle(color = Color.Black)) { append(explanation) } }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp)
            .flashCard(if (isCorrect) Color(0xFF3CCF6E) else Color(0xFFFF8A3D), corner = 18.dp, lipSize = 5.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(if (isCorrect) "✓" else "!", color = if (isCorrect) Color(0xFF2E9E5B) else Color(0xFFFF8A3D), fontSize = 26.sp)
        Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = if (isCorrect) "Correct!" else "Not quite.",
                style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                color = if (isCorrect) Color(0xFF2E9E5B) else Color(0xFFC23B3B)
            )
            Text(
                text = styled,
                style = MaterialTheme.typography.bodyLarge.scaled().let { it.copy(fontSize = (it.fontSize.value - 1.5f).sp) }
            )
        }
    }
}
