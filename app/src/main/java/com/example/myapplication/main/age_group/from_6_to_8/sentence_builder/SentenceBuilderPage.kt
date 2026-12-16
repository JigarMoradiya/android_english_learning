package com.example.myapplication.main.age_group.from_6_to_8.sentence_builder

import com.example.myapplication.main.common.PlayReactionLayer
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryWordTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.TextStyle
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitHeaderRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.SentenceLevel
import com.example.myapplication.data.model.SentenceUnit
import com.example.myapplication.main.age_group.from_6_to_8.sentence_builder.view_model.SentenceBuilderViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.ui.theme.AppDimens.Dimens1
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@Composable
fun SentenceBuilderPage(
    unit: SentenceUnit,
    level: SentenceLevel,
    navController: NavController,
    viewModel: SentenceBuilderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.setData(unit, level)
    }

    // Upright layout: roomier tiles scaled to the screen height; the scroll state lives here so rotating keeps it.
    val portrait = isPortraitNow()
    val fit = if (portrait) (LocalConfiguration.current.screenHeightDp / 700f).coerceIn(0.9f, 1.35f) else 1f
    val portraitScroll = rememberScrollState()
    val tileStyle: TextStyle? = if (portrait) {
        MaterialTheme.typography.titleLarge.scaled().let { it.copy(fontSize = it.fontSize * fit) }.baloo()
    } else null
    val tileH = if (portrait) 18.dp else 14.dp
    val tileV = if (portrait) 9.dp * fit else 6.dp

    Box(modifier = Modifier.fillMaxSize()) {

        PlayWallBackdrop(top = Color(0xFFE4F7E9), bottom = Color(0xFFC4EBCB))
        PlayReactionLayer(isCorrect = uiState.isCorrect, token = "${uiState.currentIndex}-${uiState.isCorrect}")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

            // HEADER
            if (portrait) {
                // upright: the title gets the whole line, the progress pill sits under it
                BackButtonWithText(
                    title = stringResource(R.string.sentenceBuilder),
                    onBackClick = { navController.popBackStack() }
                )
            } else Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                BackButtonWithText(
                    title = stringResource(R.string.sentenceBuilder),
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )

                StoryProgressPill(
                    current = uiState.currentIndex,
                    total = uiState.questions.size,
                    modifier = Modifier.padding(end = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp, top = DeviceInfo.screenTopPadding())
                )
            }

            Spacer(Modifier.weight(1f))
            // CONTENT
            val bankLips = listOf(Color(0xFFFF6F91), Color(0xFFFF8A3D), Color(0xFF2FA3E6), Color(0xFF9C5BD6), Color(0xFF3CCF6E))
            val trayLip = when (uiState.isCorrect) {
                true -> Color(0xFF3CCF6E)
                false -> Color(0xFFE5484D)
                null -> Color(0xFF17B8A6)
            }
            val trayFace = if (uiState.isCorrect == false) listOf(Color(0xFFFF8A80), Color(0xFFE5484D)) else listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (portrait) Modifier.verticalScroll(portraitScroll) else Modifier)
                    .padding(horizontal = if (portrait) 16.dp else maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (portrait) 18.dp * fit else 14.dp)
            ) {

                if (portrait) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    StoryProgressPill(current = uiState.currentIndex, total = uiState.questions.size)
                }
                // no picture on this page: a module icon stands in for it (upright only)
                if (portrait) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { com.example.myapplication.main.age_group.from_6_to_8.common.ModuleIconCard("🧩", side = (110.dp * fit)) }

                // SENTENCE TRAY (the words you have placed)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .flashCard(trayLip, corner = 22.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .heightIn(min = if (portrait) 110.dp * fit else 70.dp)
                ) {
                    if (uiState.arrangedWords.isEmpty()) {
                        Text("Tap the words in the right order", color = PlayPalette.Ink.copy(alpha = 0.4f), style = MaterialTheme.typography.bodyLarge.scaled().baloo())
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        uiState.arrangedWords.forEach { word ->
                            StoryWordTile(
                                text = word,
                                lip = trayLip,
                                face = trayFace,
                                textColor = Color.White,
                                hPad = tileH,
                                vPad = tileV,
                                textStyle = tileStyle,
                                onClick = if (uiState.isCorrect == null) ({ viewModel.removeWord(word) }) else null
                            )
                        }
                    }
                }

                // WORD BANK
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(if (portrait) 12.dp else 6.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = if (portrait) 120.dp * fit else 56.dp)
                ) {
                    uiState.shuffledWords.forEachIndexed { i, word ->
                        StoryWordTile(
                            text = word,
                            lip = bankLips[i % bankLips.size],
                            hPad = tileH,
                            vPad = tileV,
                            textStyle = tileStyle,
                            onClick = if (uiState.isCorrect == null) ({ viewModel.addWord(word) }) else null
                        )
                    }
                }

                // RESULT + NEXT
                if (portrait) {
                    // upright: the verdict card takes the full width, NEXT sits centred under it
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(Modifier.fillMaxWidth().heightIn(min = 84.dp)) {
                            val verdict = uiState.isCorrect
                            if (verdict != null) {
                                BuilderResultCard(
                                    result = verdict,
                                    feedbackTextRes = uiState.feedbackTextRes,
                                    correctSentence = uiState.currentQuestion?.correctSentence,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        StoryNextButton(
                            text = stringResource(R.string.next),
                            enabled = uiState.isCorrect != null,
                            onClick = { viewModel.next() }
                        )
                    }
                } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    val result = uiState.isCorrect
                    if (result != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 5.dp)
                                .flashCard(if (result) Color(0xFF3CCF6E) else Color(0xFFFF8A3D), corner = 18.dp, lipSize = 5.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(if (result) "✓" else "!", color = if (result) Color(0xFF2E9E5B) else Color(0xFFFF8A3D), fontSize = 26.sp)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (result) {
                                    Text(stringResource(uiState.feedbackTextRes), color = Color(0xFF2E9E5B), style = MaterialTheme.typography.titleSmall.scaled().baloo())
                                } else {
                                    Text(stringResource(R.string.its_wrong), color = Color(0xFFC23B3B), style = MaterialTheme.typography.titleSmall.scaled().baloo())
                                    uiState.currentQuestion?.let {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(SpanStyle(color = Color(0xFF2E9E5B), fontWeight = FontWeight.Bold)) {
                                                    append(stringResource(R.string.correct_sentence_is))
                                                }
                                                append(it.correctSentence)
                                            },
                                            style = MaterialTheme.typography.labelLarge.scaled(),
                                            color = PlayPalette.Ink
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    StoryNextButton(
                        text = stringResource(R.string.next),
                        enabled = uiState.isCorrect != null,
                        onClick = { viewModel.next() }
                    )
                }
            }

            Spacer(Modifier.weight(1f))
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

/** The "Correct!" / "Not quite" card shown under the tray after checking (upright layout; landscape draws the same inline). */
@Composable
private fun BuilderResultCard(result: Boolean, feedbackTextRes: Int, correctSentence: String?, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .padding(bottom = 5.dp)
            .flashCard(if (result) Color(0xFF3CCF6E) else Color(0xFFFF8A3D), corner = 18.dp, lipSize = 5.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(if (result) "✓" else "!", color = if (result) Color(0xFF2E9E5B) else Color(0xFFFF8A3D), fontSize = 26.sp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            if (result) {
                Text(stringResource(feedbackTextRes), color = Color(0xFF2E9E5B), style = MaterialTheme.typography.titleSmall.scaled().baloo())
            } else {
                Text(stringResource(R.string.its_wrong), color = Color(0xFFC23B3B), style = MaterialTheme.typography.titleSmall.scaled().baloo())
                if (correctSentence != null) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFF2E9E5B), fontWeight = FontWeight.Bold)) {
                                append(stringResource(R.string.correct_sentence_is))
                            }
                            append(correctSentence)
                        },
                        style = MaterialTheme.typography.labelLarge.scaled().let { it.copy(fontSize = (it.fontSize.value - 1.5f).sp) },
                        color = PlayPalette.Ink
                    )
                }
            }
        }
    }
}
