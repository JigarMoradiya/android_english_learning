package com.example.myapplication.main.age_group.from_6_to_8.grammar_drill

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.loader.GrammarDrillType
import com.example.myapplication.main.age_group.from_6_to_8.grammar_drill.view_model.GrammarDrillViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.listenAndAnswerOptionsHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarDrillPage(
    type: GrammarDrillType,
    navController: NavController,
    viewModel: GrammarDrillViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.setType(type) }

    val portrait = isPortraitNow()
    Box(modifier = Modifier.fillMaxSize()) {
        KidsGradientBackground(gradient = KidsGradient.skyLavender, shape = KidsFloatingShape.diamonds)

        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    title = uiState.title,
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                if (!uiState.showResult) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val viewportHeight = maxHeight
                    val nextButton: @Composable () -> Unit = {
                        KidsActionButton(
                            text = stringResourceNext(),
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            type = if (uiState.selectedAnswer == null) ButtonType.DISABLE else ButtonType.ORANGE,
                            isIconStart = false,
                            onClick = { if (uiState.selectedAnswer != null) viewModel.next() }
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = viewportHeight)
                            .padding(Dimens16)
                            // upright: the group sits a little above the middle (extra room below), not spread over the screen
                            .padding(bottom = if (portrait) 64.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(if (portrait) 28.dp else Dimens16, Alignment.CenterVertically)
                    ) {
                        uiState.currentQuestion?.let { q ->
                            GrammarDrillHero(
                                emoji = if (uiState.type == GrammarDrillType.HAS_HAVE) "🎒" else "🙋",
                                index = uiState.currentIndex,
                                total = uiState.questions.size,
                                portrait = portrait,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Text(
                                text = q.promptWithBlank,
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .fillMaxWidth(if (portrait) 1f else 0.7f)
                                    .candyCard(Color(0xFFC9B8FF), corner = 24.dp, lipSize = 6.dp)
                                    .padding(horizontal = Dimens16, vertical = Dimens16),
                                style = MaterialTheme.typography.headlineLarge.scaled().baloo(),
                                color = Color(0xFF2A1B6B),
                                textAlign = TextAlign.Center
                            )

                            val blankAtStart = q.promptWithBlank.startsWith("___")
                            if (portrait) {
                                // Upright: big answer buttons, two to a line, wrapping if there are more
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(Dimens12),
                                    maxItemsInEachRow = 2
                                ) {
                                    q.options.forEach { option ->
                                        KidsOptionButton(
                                            text = displayOption(option, blankAtStart),
                                            type = viewModel.backgroundType(option),
                                            fontSize = listenAndAnswerOptionsHeight.value.sp * 0.7,
                                            onClick = { viewModel.selectAnswer(option) },
                                            enabled = uiState.selectedAnswer == null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(listenAndAnswerOptionsHeight * 1.6f)
                                        )
                                    }
                                }
                            } else
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                q.options.forEach { option ->
                                    KidsOptionButton(
                                        text = displayOption(option, blankAtStart),
                                        type = viewModel.backgroundType(option),
                                        fontSize = listenAndAnswerOptionsHeight.value.sp * 0.45,
                                        onClick = { viewModel.selectAnswer(option) },
                                        enabled = uiState.selectedAnswer == null,
                                        modifier = Modifier
                                            .width(140.dp)
                                            .height(listenAndAnswerOptionsHeight)
                                    )
                                }
                            }

                            if (uiState.selectedAnswer != null) {
                                val isCorrect = uiState.selectedAnswer == uiState.correctAnswer
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .candyCard(Color(0xFFC9B8FF), corner = 20.dp, lipSize = 5.dp)
                                        .padding(Dimens16),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(Dimens12)
                                ) {
                                    Text(
                                        text = if (isCorrect) "🎉 Correct!" else "🤔 Not quite.",
                                        style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                                        color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                    )
                                    Text(
                                        text = styledRule(q.explanation, uiState.type),
                                        style = MaterialTheme.typography.bodyLarge.scaled().baloo(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            // upright: Next ends the column; landscape: it is pinned to the bottom-right (below)
                            if (portrait) Row {
                                Spacer(Modifier.weight(1f))
                                nextButton()
                            }
                        }
                    }
                    // Landscape is short: with the explanation showing the column would push Next off the screen, so it stays pinned
                    if (!portrait) Box(modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens16)) { nextButton() }
                    }
                }
            }
        }

        if (uiState.showResult) {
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
                scoreLabel = androidx.compose.ui.res.stringResource(R.string.correct_answers),
                feedbackTextRes = when {
                    accuracy >= 0.8 -> R.string.feedbackPhrases_1
                    accuracy >= 0.5 -> R.string.feedbackPhrases_2
                    else -> R.string.feedbackPhrases_3
                },
                onNext = { viewModel.restart() },
                nextLabel = androidx.compose.ui.res.stringResource(R.string.want_to_continue),
                dismissLabel = androidx.compose.ui.res.stringResource(R.string.go_back),
                onClose = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun stringResourceNext(): String =
    androidx.compose.ui.res.stringResource(R.string.next)

// Options show lowercase; first letter capitalised only when the blank is the
// first word of the sentence (so casing never reveals the answer).
private fun displayOption(option: String, capitalizeFirst: Boolean): String {
    val lower = option.lowercase()
    return if (capitalizeFirst && lower.isNotEmpty())
        lower.replaceFirstChar { it.uppercase() } else lower
}

// Explanation with key words bold + coloured (each keyword its own colour).
private fun styledRule(text: String, type: GrammarDrillType): AnnotatedString {
    val keywords: Map<String, Color> = when (type) {
        GrammarDrillType.HAS_HAVE -> mapOf("HAS" to Color(0xFF2E7D32), "HAVE" to Color(0xFF2563EB))
        GrammarDrillType.SUBJECT_VERB_AGREEMENT -> mapOf("-S" to Color(0xFF2563EB))
    }
    return buildAnnotatedString {
        val tokens = text.split(" ")
        tokens.forEachIndexed { i, token ->
            val cleaned = token.trim('.', ',', '!', '?', ';', ':').uppercase()
            val color = keywords[cleaned]
            if (color != null) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = color)) { append(token) }
            } else {
                withStyle(SpanStyle(color = Color(0xFF2A1B6B))) { append(token) }
            }
            if (i < tokens.size - 1) append(" ")
        }
    }
}

/** The icon, "Question n / N" and a progress bar above the content. Upright they stack and centre; in landscape they share one
 *  compact line so the prompt, answers and explanation keep their room. Same as iOS GrammarDrillHero. */
@Composable
private fun GrammarDrillHero(emoji: String, index: Int, total: Int, portrait: Boolean, modifier: Modifier = Modifier) {
    val accent = Color(0xFF7C5CE0)
    val shown = index + 1
    val progress by animateFloatAsState(
        targetValue = (shown.coerceAtMost(total).toFloat() / total.coerceAtLeast(1)),
        label = "drillProgress"
    )
    val badgeSize = if (portrait) 84.dp else 46.dp
    val barWidth = if (portrait) 220.dp else 200.dp
    val barHeight = if (portrait) 10.dp else 8.dp
    val label = "Question ${shown.coerceAtMost(total)} / $total"

    @Composable
    fun Badge() = Box(
        modifier = Modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.15f))
            .border(if (portrait) 3.dp else 2.dp, accent.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) { Text(text = emoji, fontSize = if (portrait) 44.sp else 24.sp) }

    @Composable
    fun Label() = Text(
        text = label,
        style = (if (portrait) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium).scaled().baloo(),
        color = Color(0xFF2A1B6B)
    )

    @Composable
    fun Bar() = Box(
        modifier = Modifier.width(barWidth).height(barHeight).clip(CircleShape).background(accent.copy(alpha = 0.18f))
    ) {
        Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(accent, CircleShape))
    }

    if (portrait) {
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Badge(); Label(); Bar()
        }
    } else {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Badge()
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) { Label(); Bar() }
        }
    }
}
