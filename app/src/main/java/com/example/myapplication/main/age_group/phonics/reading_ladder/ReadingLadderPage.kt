package com.example.myapplication.main.age_group.phonics.reading_ladder

import androidx.compose.foundation.layout.height
import com.example.myapplication.main.common.wallFace
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.width
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.draw.shadow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.progress.PhonicsSessionRecorder
import com.example.myapplication.main.age_group.from_3_to_5.phonics_reading.FREE_PHONICS_LEVELS
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.phonicsPressBounce
import com.example.myapplication.main.common.playBob
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.PlayPalette
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.main.common.kidsGlassCard
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.ui.theme.AppDimens.Dimens1
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens14
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens40
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

// ReadingLadderPage.kt
// "The Reading Ladder" — the capstone decoding strategy page.
// A kid meets a NEW word: which rule do I try first? Five tappable rungs,
// each with a listen-able example word and a link into its full level.
// Keep identical to iOS ReadingLadderView.

// ── Data ─────────────────────────────────────────────────────────────────────

private data class LadderRung(
    val step: Int,
    val emoji: String,
    val question: String,      // **marked** words get bold + tinted
    val hint: String,          // what to do on YES — **marked** too
    val examples: List<String>, // tappable word chips (audio file = word)
    val color: Color,
    val levelNumber: Int,
    val levelLabel: String,    // "L12 · Magic E"
    val route: String,
)

private val ladderRungs = listOf(
    LadderRung(1, "✨",
        "Does it end with **Magic E**?",
        "YES → the vowel says its **name**, the e stays silent!",
        listOf("cake"), Color(0xFF880E4F),
        12, "L12 · Magic E", RouteNavigation.MagicEIntro.route),
    LadderRung(2, "🤝",
        "Are **two vowels** walking together?",
        "YES → the **first one talks**! (ai · ee · oa)",
        listOf("rain"), Color(0xFFEF6C00),
        13, "L13 · Vowel Teams", RouteNavigation.VowelTeamsIntro.route),
    LadderRung(3, "🌀",
        "Is a **Bossy R** after the vowel?",
        "YES → r changes the sound: **ar · or · er · ir · ur**!",
        listOf("bird"), Color(0xFF1A237E),
        15, "L15 · R-Controlled", RouteNavigation.RControlledIntro.route),
    LadderRung(4, "🔓",
        "Is the syllable **open** or **closed**?",
        "**Open** ends in a vowel → long sound! **Closed** → short!",
        listOf("go", "cat"), Color(0xFF6A1B9A),
        11, "L11 · Open Syllable", RouteNavigation.OpenSyllableIntro.route),
    LadderRung(5, "🔤",
        "No pattern? **Sound it out**!",
        "Say every sound, then **blend** them fast!",
        listOf("sun"), Color(0xFFAD1457),
        4, "L4 · CVC Words", RouteNavigation.CvcWordsIntro.route),
)

// ── ViewModel ────────────────────────────────────────────────────────────────

@HiltViewModel
class ReadingLadderViewModel @Inject constructor(
    private val audioManager: AudioPhonicsManager,
    private val phonicsSessions: PhonicsSessionRecorder,
) : ViewModel() {

    private val sessionStartMs = System.currentTimeMillis()
    private var recorded = false

    fun playWord(word: String) = audioManager.playPhonicsSound("phonics_word/$word")

    fun recordLearnTimeIfNeeded() {
        if (recorded) return
        recorded = true
        phonicsSessions.recordLearning(
            title = "Reading Ladder", mode = "LEARN",
            durationSeconds = ((System.currentTimeMillis() - sessionStartMs) / 1000).toInt())
    }
}


// ── Page ─────────────────────────────────────────────────────────────────────

private val LadderGreen = Color(0xFF3CCF6E)

@Composable
fun ReadingLadderPage(
    navController: NavController,
    viewModel: ReadingLadderViewModel = hiltViewModel(),
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        onDispose { viewModel.recordLearnTimeIfNeeded() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFF1DE), bottom = Color(0xFFFFD9B0))

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
                .padding(bottom = 14.dp)
        ) {
            val detectiveButton: @Composable (Modifier) -> Unit = { modifier ->
                PlayDetectiveButton(
                    onTap = {
                        AudioPlayerManager.playSoundMenuClick()
                        // Word Detective is a game — gated by the daily-activity limit (like Super Quiz).
                        scope.launch {
                            if (accessVM.checkAccess(ModuleID.PHONICS_READING)) {
                                navController.navigate(RouteNavigation.WordDetective.route)
                            }
                        }
                    },
                    modifier = modifier,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = if (isPortraitNow()) Alignment.CenterVertically else Alignment.Top,
            ) {
                BackButtonWithText(
                    title = "Reading Ladder",
                    expandWidth = false,
                    onBackClick = { navController.popBackStack() },
                )
                if (!isPortraitNow()) detectiveButton(Modifier.padding(top = 12.dp, end = 16.dp))
            }
            if (isPortraitNow()) detectiveButton(Modifier.align(Alignment.End).padding(top = 4.dp, end = 16.dp))

            Text(
                text = styled("You meet a **NEW word**… try the rules in **this order** 👉", Color(0xFFE5518A)),
                style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                color = PlayPalette.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
            )

            if (isPortraitNow()) Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ladderRungs.forEachIndexed { index, rung ->
                    RungCardPortrait(
                        rung = rung,
                        onWordTap = { viewModel.playWord(it) },
                        onLevelTap = {
                            AudioPlayerManager.playSoundMenuClick()
                            if (rung.levelNumber > FREE_PHONICS_LEVELS) {
                                scope.launch {
                                    val allowed = accessVM.checkAccess(ModuleID.PHONICS_READING_PREMIUM)
                                    if (allowed) navController.navigate(rung.route)
                                }
                            } else {
                                navController.navigate(rung.route)
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                    if (index < ladderRungs.lastIndex) {
                        androidx.compose.foundation.layout.Box(Modifier.height(12.dp), contentAlignment = Alignment.Center) {
                            Text("⬇", fontSize = 10.sp, lineHeight = 10.sp, color = Color(0xFFE5518A))
                        }
                    }
                }
            } else Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ladderRungs.forEachIndexed { index, rung ->
                    RungCard(
                        rung = rung,
                        onWordTap = { viewModel.playWord(it) },
                        onLevelTap = {
                            AudioPlayerManager.playSoundMenuClick()
                            if (rung.levelNumber > FREE_PHONICS_LEVELS) {
                                scope.launch {
                                    val allowed = accessVM.checkAccess(ModuleID.PHONICS_READING_PREMIUM)
                                    if (allowed) navController.navigate(rung.route)
                                }
                            } else {
                                navController.navigate(rung.route)
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    if (index < ladderRungs.lastIndex) {
                        Text("➜", fontSize = 16.sp, color = Color(0xFFE5518A))
                    }
                }
            }
        }
    }
}

// ── Play button — the ladder's game mode ─────────────────────────────────────

@Composable
private fun PlayDetectiveButton(onTap: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .phonicsPressBounce(onClick = onTap)
            .padding(bottom = 5.dp)
            .drawBehind { drawRoundRect(Color(0xFF2E9E5B), Offset(0f, 5.dp.toPx()), size, CornerRadius(50.dp.toPx())) }
            .background(Brush.verticalGradient(listOf(Color(0xFF5BDB8A), LadderGreen)), RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("👾", fontSize = 19.sp, modifier = Modifier.playBob(3.dp, 1800))
        Column {
            Text(
                "Play Word Detective!",
                style = MaterialTheme.typography.titleSmall.scaled().baloo().copy(fontSize = 12.sp),
                color = Color.White,
                maxLines = 1,
            )
            Text(
                "Solve alien words",
                style = MaterialTheme.typography.labelSmall.scaled().copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
            )
        }
        Icon(Icons.Default.PlayCircle, null, tint = Color.White, modifier = Modifier.size(21.dp))
    }
}

// ── Rung card ────────────────────────────────────────────────────────────────

@Composable
private fun RungCard(
    rung: LadderRung,
    onWordTap: (String) -> Unit,
    onLevelTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val face = Brush.verticalGradient(listOf(lerp(rung.color, Color.White, 0.12f), rung.color))
    Column(
        modifier = modifier
            .padding(bottom = 7.dp)
            .contactShadow()
            .drawBehind { drawRoundRect(lerp(rung.color, Color.Black, 0.3f), Offset(0f, 7.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
            .clip(RoundedCornerShape(22.dp))
            .background(wallFace()),
    ) {
        // Coloured top: step number + emoji
        Row(
            modifier = Modifier.fillMaxWidth().background(face).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier.size(28.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("${rung.step}", style = MaterialTheme.typography.titleSmall.baloo(), color = rung.color)
            }
            Text(rung.emoji, fontSize = 28.sp)
        }

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = styled(rung.question, rung.color),
                style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                color = PlayPalette.Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = styled(rung.hint, rung.color),
                style = MaterialTheme.typography.labelSmall.scaled(),
                color = Color(0xFF6B7A8C),
                textAlign = TextAlign.Center,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rung.examples.forEach { word ->
                    LadderWordChip(word = word, color = rung.color, compact = rung.examples.size > 1, onTap = { onWordTap(word) })
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(rung.color.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLevelTap,
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "📖 Level ${rung.levelNumber}",
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = rung.color,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Upright version of a rung: a coloured step strip on the left, the question in the middle, examples on the right. */
@Composable
private fun RungCardPortrait(
    rung: LadderRung,
    onWordTap: (String) -> Unit,
    onLevelTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val face = Brush.verticalGradient(listOf(lerp(rung.color, Color.White, 0.12f), rung.color))
    Row(
        modifier = modifier
            .padding(bottom = 6.dp)
            .contactShadow()
            .drawBehind { drawRoundRect(lerp(rung.color, Color.Black, 0.3f), Offset(0f, 6.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
            .clip(RoundedCornerShape(20.dp))
            .background(wallFace()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(58.dp).fillMaxHeight().background(face),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Box(modifier = Modifier.size(28.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Text("${rung.step}", style = MaterialTheme.typography.titleSmall.baloo(), color = rung.color)
            }
            Text(rung.emoji, fontSize = 26.sp)
        }
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = styled(rung.question, rung.color),
                style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                color = PlayPalette.Ink,
            )
            Text(
                text = styled(rung.hint, rung.color),
                style = MaterialTheme.typography.labelSmall.scaled(),
                color = Color(0xFF6B7A8C),
            )
        }
        Column(
            modifier = Modifier.padding(end = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
        ) {
            rung.examples.forEach { word ->
                LadderWordChip(word = word, color = rung.color, compact = true, onTap = { onWordTap(word) })
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(rung.color.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLevelTap,
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "📖 Level ${rung.levelNumber}",
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = rung.color,
                    maxLines = 1,
                )
            }
        }
    }
}

// ── Example word chip — candy button, plays the word ─────────────────────────

@Composable
private fun LadderWordChip(word: String, color: Color, compact: Boolean = false, onTap: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .phonicsPressBounce(onClick = onTap)
            .padding(bottom = 3.dp)
            .drawBehind { drawRoundRect(lerp(color, Color.Black, 0.3f), Offset(0f, 3.dp.toPx()), size, CornerRadius(50.dp.toPx())) }
            .background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.12f), color)), RoundedCornerShape(50))
            .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 5.dp),
    ) {
        if (!compact) Text("🔊", fontSize = 14.sp)
        Text(word, style = MaterialTheme.typography.titleSmall.scaled().baloo(), color = Color.White, maxLines = 1)
    }
}

// ── Helpers ──────────────────────────────────────────────────────────────────

/** Bold-keyword rendering: **marked** parts get bold + tinted (** split pattern). */
private fun styled(text: String, tint: Color) = buildAnnotatedString {
    text.split("**").forEachIndexed { index, part ->
        if (index % 2 == 1) {
            withStyle(SpanStyle(color = tint, fontWeight = FontWeight.Bold)) { append(part) }
        } else {
            append(part)
        }
    }
}

/** Tight glyph-centered style so the step number sits dead-center in its circle. */
private fun centeredGlyph(base: TextStyle) = base.copy(
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both,
    ),
)