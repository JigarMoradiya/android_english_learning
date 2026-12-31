package com.example.myapplication.main.age_group.phonics.compare

import com.example.myapplication.main.common.wallFace
import com.example.myapplication.main.common.SplitPanels
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.AppDimens
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.progress.PhonicsSessionRecorder
import com.example.myapplication.main.age_group.from_3_to_5.phonics_reading.FREE_PHONICS_LEVELS
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.phonicsPressBounce
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

// ComparisonDetailPage.kt
// Reusable "Compare & Choose" detail — detective rule card + level link,
// team zones to learn from, and a Sort-It! quiz at the bottom.
// One template renders all comparisons; content comes from ComparisonData.
// Keep identical to iOS ComparisonDetailView.

// ── ViewModel ────────────────────────────────────────────────────────────────

data class ComparisonDetailUiState(
    val currentIndex: Int = 0,
    val score: Int = 0,
    val wrongCount: Int = 0,
    val answeredTeam: Int? = null,   // team tapped for the current question
    val isFinished: Boolean = false,
    val shakeWrong: Boolean = false,
    /** Quiz words that landed in each zone — they "fly in" as the kid sorts them. */
    val solvedWords: List<List<ComparisonWord>> = emptyList(),
)

@HiltViewModel
class ComparisonDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val audioManager: AudioPhonicsManager,
    private val phonicsSessions: PhonicsSessionRecorder,
) : ViewModel() {

    val comparison: PhonicsComparison =
        phonicsComparison(savedStateHandle.get<String>("comparisonId").orEmpty())
            ?: phonicsComparisons.first()

    var uiState by mutableStateOf(
        ComparisonDetailUiState(solvedWords = List(comparison.teams.size) { emptyList() })
    ); private set

    private var quizItems = makeComparisonQuizRound(comparison)
    private var sessionStartMs = System.currentTimeMillis()
    private var recordedPractice = false
    private val wrongWords = mutableListOf<String>()
    private val correctWords = mutableListOf<String>()

    val currentItem: ComparisonQuizItem? get() = quizItems.getOrNull(uiState.currentIndex)
    val totalQuestions: Int get() = quizItems.size

    fun playWord(audio: String) {
        // Letter sounds (sound_c, letter_k) live in their own folder; the rest are words/blends.
        val folder = if (audio.startsWith("letter_") || audio.startsWith("sound_")) "phonics_letter" else "phonics_word"
        audioManager.playPhonicsSound("$folder/$audio")
    }

    fun answer(team: Int) {
        if (uiState.answeredTeam != null) return
        val item = currentItem ?: return
        val correct = team == item.answerTeam
        uiState = uiState.copy(answeredTeam = team)
        if (correct) {
            correctWords.add(item.word)
            audioManager.playPhonicsSound("phonics_word/${item.word}")
            uiState = uiState.copy(
                score = uiState.score + 1,
                solvedWords = uiState.solvedWords.mapIndexed { index, list ->
                    if (index == item.answerTeam) list + ComparisonWord(item.word) else list
                },
            )
        } else {
            wrongWords.add(item.word)
            AudioPlayerManager.playSoundWrongAnswer()
            uiState = uiState.copy(wrongCount = uiState.wrongCount + 1, shakeWrong = true)
            viewModelScope.launch {
                delay(600)
                uiState = uiState.copy(shakeWrong = false)
            }
        }
        viewModelScope.launch {
            delay(if (correct) 1000 else 1600)
            advance()
        }
    }

    fun restart() {
        quizItems = makeComparisonQuizRound(comparison)
        uiState = ComparisonDetailUiState(solvedWords = List(comparison.teams.size) { emptyList() })
        wrongWords.clear(); correctWords.clear()
        sessionStartMs = System.currentTimeMillis()
        recordedPractice = false
    }

    /** If the kid leaves without finishing the quiz, still count the time as learning. */
    fun recordLearnTimeIfNeeded() {
        if (recordedPractice) return
        val seconds = ((System.currentTimeMillis() - sessionStartMs) / 1000).toInt()
        phonicsSessions.recordLearning(
            title = "Compare: ${comparison.shortTitle}", mode = "LEARN", durationSeconds = seconds)
    }

    private fun advance() {
        val next = uiState.currentIndex + 1
        if (next >= quizItems.size) {
            uiState = uiState.copy(isFinished = true)
            recordedPractice = true
            phonicsSessions.recordPractice(
                title = "Compare: ${comparison.shortTitle}",
                score = uiState.score, total = quizItems.size,
                durationSeconds = ((System.currentTimeMillis() - sessionStartMs) / 1000).toInt(),
                wrongItems = wrongWords.toList(), correctItems = correctWords.toList(),
            )
        } else {
            uiState = uiState.copy(currentIndex = next, answeredTeam = null)
        }
    }
}

// ── Page ─────────────────────────────────────────────────────────────────────

private val CmpAccent = Color(0xFFE5518A)
private fun cmpDark(c: Color, f: Float = 0.22f) = lerp(c, Color.Black, f)

@Composable
fun ComparisonDetailPage(
    navController: NavController,
    viewModel: ComparisonDetailViewModel = hiltViewModel(),
) {
    val comparison = viewModel.comparison
    val uiState = viewModel.uiState
    val item = viewModel.currentItem
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    var showWhy by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { viewModel.recordLearnTimeIfNeeded() }
    }

    val answered = uiState.answeredTeam
    val isCorrect: Boolean? = if (answered != null && item != null) answered == item.answerTeam else null

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFEAF0), bottom = Color(0xFFFFD3E0))

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
                .padding(bottom = 14.dp)
        ) {
            val portrait = isPortraitNow()
            val whyPill: @Composable () -> Unit = {
                Row(
                        modifier = Modifier
                            .phonicsPressBounce { showWhy = !showWhy }
                            .flashCard(Color(0xFF9C6BFF), corner = 20.dp, lipSize = 4.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (showWhy) "💡 Hide" else "💡 Why?",
                            style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                            color = Color(0xFF5532D2),
                        )
                    }
            }
            val progressPill: @Composable () -> Unit = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .flashCard(CmpAccent, corner = 20.dp, lipSize = 4.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text("🕵️", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${(uiState.currentIndex + 1).coerceAtMost(viewModel.totalQuestions)} / ${viewModel.totalQuestions}",
                        style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                        color = PlayPalette.Ink,
                    )
                    Text("⭐ ${uiState.score}", style = MaterialTheme.typography.labelLarge.scaled().baloo(), color = Color(0xFFC77700))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                BackButtonWithText(
                    title = comparison.shortTitle,
                    expandWidth = false,
                    onBackClick = { navController.popBackStack() },
                )
                if (!portrait) Row(
                    modifier = Modifier.padding(top = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    whyPill()
                    progressPill()
                }
            }

            // upright both pills get their own row: beside a long title the score was crushed
            if (portrait) Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                whyPill()
                progressPill()
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RuleStrip(
                    comparison = comparison,
                    showWhy = showWhy,
                    portrait = portrait,
                    onLevelTap = {
                        AudioPlayerManager.playSoundMenuClick()
                        if (comparison.linkedLevelNumber > FREE_PHONICS_LEVELS) {
                            scope.launch {
                                val allowed = accessVM.checkAccess(ModuleID.PHONICS_READING_PREMIUM)
                                if (allowed) navController.navigate(comparison.linkedRoute)
                            }
                        } else {
                            navController.navigate(comparison.linkedRoute)
                        }
                    },
                )

                SplitPanels(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    spacing = 18.dp,
                ) {
                    WordStage(
                        item = item,
                        answered = answered,
                        isCorrect = isCorrect,
                        shake = uiState.shakeWrong,
                        teamColor = item?.let { comparison.teams.getOrNull(it.answerTeam)?.let { t -> Color(t.colorHex) } },
                        onHear = { item?.let { viewModel.playWord(it.word) } },
                        // on an upright phone the word card is as tall as its content, so "Hear it" is never squeezed
                        modifier = Modifier.panelWeight(0.8f, if (AppDimens.isTablet) 0.7f else 0f),
                    )
                    Row(
                        modifier = Modifier.panelWeight(1.7f, 1.3f).fillMaxHeight(),
                        horizontalArrangement = Arrangement.spacedBy(if (portrait && !AppDimens.isTablet && comparison.teams.size > 2) 8.dp else 14.dp),
                    ) {
                        comparison.teams.forEachIndexed { index, team ->
                            TeamBin(
                                comparison = comparison,
                                team = team,
                                phonePortrait = portrait && !AppDimens.isTablet,
                                solvedWords = uiState.solvedWords.getOrElse(index) { emptyList() },
                                state = when {
                                    answered == null -> BinState.Waiting
                                    item?.answerTeam == index -> BinState.Right
                                    answered == index -> BinState.Wrong
                                    else -> BinState.Dim
                                },
                                shake = uiState.shakeWrong && answered == index,
                                onPick = { viewModel.answer(index) },
                                onWordTap = { viewModel.playWord(it) },
                                onMarkerTap = { viewModel.playWord(it) },
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }

        key(uiState.currentIndex) {
            PlayReactionLayer(isCorrect = isCorrect, token = "${uiState.currentIndex}-$answered", badgeTop = 14.dp)
        }

        if (uiState.isFinished) {
            val pct = if (viewModel.totalQuestions > 0) uiState.score * 100 / viewModel.totalQuestions else 0
            ActivityCompletePopup(
                stars = if (pct >= 100) 3 else if (pct >= 70) 2 else 1,
                score = uiState.score,
                total = viewModel.totalQuestions,
                scoreLabel = "correct 🎯",
                feedbackText = if (pct >= 70) "🕵️⭐ Detective Badge!" else "Good try! 💪",
                onNext = { viewModel.restart() },
                nextLabel = "Try Again",
                onClose = { navController.popBackStack() }
            )
        }
    }
}

// ── Detective rule strip (+ "Why?" explanation) ──────────────────────────────

@Composable
private fun RuleStrip(
    comparison: PhonicsComparison,
    showWhy: Boolean,
    portrait: Boolean,
    onLevelTap: () -> Unit,
) {
    // Level link — jump into the full lesson
    val levelLink: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .background(Color(0xFF5532D2).copy(alpha = 0.12f), RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onLevelTap,
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "📖 ${comparison.linkedLevelLabel}",
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5532D2),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF5532D2),
                modifier = Modifier.size(14.dp),
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .flashCard(Color(0xFF3949AB), corner = 20.dp, lipSize = 4.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("🕵️", style = MaterialTheme.typography.titleLarge.scaled())
            Text(
                text = "“${comparison.rule}”",
                style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                color = Color(0xFF1A237E),
                modifier = Modifier.weight(1f),
            )
            if (!portrait) levelLink()
        }
        // upright the link gets its own line, so the rule keeps the full width
        if (portrait) Box(Modifier.align(Alignment.End)) { levelLink() }
        AnimatedVisibility(visible = showWhy) {
            Text(
                text = highlightedExplanation(comparison.explanation),
                style = MaterialTheme.typography.labelMedium.scaled(),
                color = Color(0xFF455A64),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Explanation with the **marked** words rendered bold + tinted. */
private fun highlightedExplanation(text: String) = buildAnnotatedString {
    text.split("**").forEachIndexed { index, part ->
        if (index % 2 == 1) {
            withStyle(SpanStyle(color = Color(0xFF5532D2), fontWeight = FontWeight.Bold)) { append(part) }
        } else append(part)
    }
}

// ── The word to sort ─────────────────────────────────────────────────────────

@Composable
private fun WordStage(
    item: ComparisonQuizItem?,
    answered: Int?,
    isCorrect: Boolean?,
    shake: Boolean,
    teamColor: Color?,
    onHear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fill = when (isCorrect) { true -> Color(0xFF3CCF6E); false -> Color(0xFFFF6B5E); null -> Color(0xFFF1EEF9) }
    val lip = when (isCorrect) { true -> Color(0xFF2E9E5B); false -> Color(0xFFD84A3F); null -> Color(0xFFD9D3EC) }

    val wiggle = remember { Animatable(0f) }
    LaunchedEffect(shake) {
        if (shake) {
            for (dx in listOf(7f, -7f, 5f, -5f, 0f)) { wiggle.animateTo(dx, spring(stiffness = 900f)); delay(30) }
        } else wiggle.snapTo(0f)
    }

    Column(
        modifier = modifier
            .padding(bottom = 6.dp)
            .contactShadow()
            .drawBehind { drawRoundRect(lerp(CmpAccent, Color.White, 0.1f), Offset(0f, 7.dp.toPx()), size, CornerRadius(28.dp.toPx())) }
            .clip(RoundedCornerShape(28.dp))
            .background(wallFace())
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Text(
            "Which team?",
            style = MaterialTheme.typography.labelLarge.scaled().baloo(),
            color = Color(0xFF6B7A8C),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .graphicsLayer { translationX = wiggle.value.dp.toPx() }
                .padding(bottom = 6.dp)
                .widthIn(min = 120.dp)
                .drawBehind { drawRoundRect(lip, Offset(0f, 6.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
                .clip(RoundedCornerShape(22.dp))
                .background(fill)
                .padding(horizontal = 18.dp, vertical = 10.dp),
        ) {
            val word = when {
                item == null -> ""
                answered != null -> item.word
                else -> item.blanked
            }
            var fit by remember(word) { mutableStateOf(1f) }
            Text(
                text = word,
                style = MaterialTheme.typography.displaySmall.baloo(),
                fontSize = (46f * fit).sp,
                lineHeight = (56f * fit).sp,
                color = if (answered != null) Color.White else Color(0xFF3B3560),
                maxLines = 1,
                softWrap = false,
                onTextLayout = { if (it.didOverflowWidth) fit *= 0.92f },   // shrink until it really fits
            )
        }
        Row(
            modifier = Modifier
                .phonicsPressBounce(enabled = item != null, onClick = onHear)
                .background(Brush.verticalGradient(listOf(lerp(CmpAccent, Color.White, 0.12f), CmpAccent)), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("🔊", fontSize = 18.sp)
            Text("Hear it", style = MaterialTheme.typography.labelLarge.scaled().baloo(), color = Color.White)
        }
    }
}

// ── Team bins (tap one to sort the word) ─────────────────────────────────────

private enum class BinState { Waiting, Right, Wrong, Dim }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamBin(
    comparison: PhonicsComparison,
    team: ComparisonTeam,
    phonePortrait: Boolean,
    solvedWords: List<ComparisonWord>,
    state: BinState,
    shake: Boolean,
    onPick: () -> Unit,
    onWordTap: (String) -> Unit,
    onMarkerTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = Color(team.colorHex)
    val face = when (state) {
        BinState.Right -> Color(0xFF3CCF6E)
        BinState.Wrong -> Color(0xFFFF6B5E)
        else -> teamColor
    }
    val lip = cmpDark(face, 0.25f)
    val dim by animateFloatAsState(if (state == BinState.Dim) 0.55f else 1f, label = "binDim")
    val scale by animateFloatAsState(
        targetValue = if (state == BinState.Right) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        label = "binScale",
    )
    val wiggle = remember { Animatable(0f) }
    LaunchedEffect(shake) {
        if (shake) {
            for (dx in listOf(8f, -8f, 5f, -5f, 0f)) { wiggle.animateTo(dx, spring(stiffness = 900f)); delay(30) }
        } else wiggle.snapTo(0f)
    }

    Column(
        modifier = modifier
            .padding(bottom = 8.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = dim; translationX = wiggle.value.dp.toPx() }
            .contactShadow()
            .drawBehind { drawRoundRect(lip, Offset(0f, 8.dp.toPx()), size, CornerRadius(26.dp.toPx())) }
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(listOf(lerp(face, Color.White, 0.14f), face)))
            .phonicsPressBounce(enabled = state == BinState.Waiting, onClick = onPick)
            .padding(if (phonePortrait && comparison.teams.size > 2) 6.dp else 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header: emoji + big marker + 🔊 (hears the blend's own sound)
        val emoji: @Composable () -> Unit = { Text(team.zoneEmoji, fontSize = 26.sp) }
        val names: @Composable (Modifier, Alignment.Horizontal) -> Unit = { namesModifier, align ->
            Column(modifier = namesModifier, horizontalAlignment = align) {
                Text(
                    team.marker,
                    style = MaterialTheme.typography.headlineMedium.baloo(),
                    color = Color.White,
                    maxLines = 1,
                )
                Text(
                    team.zoneHint,
                    style = MaterialTheme.typography.labelSmall.scaled(),
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = if (align == Alignment.CenterHorizontally) TextAlign.Center else TextAlign.Start,
                    maxLines = 3,   // three narrow boxes: the hint may need more than one line
                )
            }
        }
        val speaker: @Composable () -> Unit = {
            if (team.markerAudio != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.28f), CircleShape)
                        .clip(CircleShape)
                        .clickable { onMarkerTap(team.markerAudio) },
                    contentAlignment = Alignment.Center,
                ) { Text("🔊", fontSize = 16.sp) }
            }
        }
        val narrow = phonePortrait && comparison.teams.size > 2
        if (narrow) {
            // three boxes on an upright phone: side by side there is no room left for the name
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) { emoji(); speaker() }
                names(Modifier.fillMaxWidth(), Alignment.CenterHorizontally)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                emoji()
                names(Modifier.weight(1f), Alignment.Start)
                speaker()
            }
        }

        // Landing zone for the sorted words
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
                .padding(if (narrow) 3.dp else 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (solvedWords.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    modifier = Modifier.graphicsLayer { alpha = 0.55f },
                ) {
                    Text("👆", fontSize = 26.sp)
                    Text(
                        "Tap to sort here",
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        color = teamColor,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                ) {
                    solvedWords.forEach { word ->
                        ComparisonWordCapsule(
                            word = word,
                            marker = team.highlightText,
                            teamColor = teamColor,
                            // on an upright phone the boxes are narrow: smaller chips, so a word never breaks in two
                            style = when {
                                !phonePortrait -> MaterialTheme.typography.headlineSmall
                                comparison.teams.size > 2 -> MaterialTheme.typography.titleSmall
                                else -> MaterialTheme.typography.titleMedium
                            },
                            sidePadding = if (phonePortrait) 6.dp else 18.dp,
                            onTap = { onWordTap(word.audio) },
                        )
                    }
                }
            }
        }
    }
}

// ── Sorted word capsule — audio + bounce + marker glow ───────────────────────

@Composable
private fun ComparisonWordCapsule(
    word: ComparisonWord,
    marker: String,
    teamColor: Color,
    style: TextStyle,
    sidePadding: Dp,
    onTap: () -> Unit,
) {
    var bounce by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scale by animateFloatAsState(
        targetValue = if (bounce) 1.15f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        label = "capsuleBounce",
    )

    val ink = Color(0xFF263238)
    val styledWord = buildAnnotatedString {
        val start = word.display.indexOf(marker)
        if (start < 0) {
            withStyle(SpanStyle(color = ink, fontWeight = FontWeight.Bold)) { append(word.display) }
        } else {
            withStyle(SpanStyle(color = ink, fontWeight = FontWeight.Bold)) { append(word.display.substring(0, start)) }
            withStyle(SpanStyle(color = teamColor, fontWeight = FontWeight.Bold)) { append(word.display.substring(start, start + marker.length)) }
            withStyle(SpanStyle(color = ink, fontWeight = FontWeight.Bold)) { append(word.display.substring(start + marker.length)) }
        }
    }

    Text(
        text = styledWord,
        style = style.scaled().baloo(),
        maxLines = 1,
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .background(Color.White, RoundedCornerShape(50))
            .border(2.dp, teamColor.copy(alpha = 0.55f), RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onTap()
                bounce = true
                scope.launch { delay(350); bounce = false }
            }
            .padding(horizontal = sidePadding, vertical = 8.dp),
    )
}
