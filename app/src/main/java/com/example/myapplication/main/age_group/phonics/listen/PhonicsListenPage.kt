package com.example.myapplication.main.age_group.phonics.listen

import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.PhonicsStatPill
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.animation.core.VisibilityThreshold
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.listen.view_model.ListenSegment
import com.example.myapplication.main.age_group.phonics.listen.view_model.ListenWord
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenUiState
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PhonicsStandIn
import com.example.myapplication.main.common.PlayGardenBackdrop
import com.example.myapplication.main.age_group.phonics.sound_groups.SoundBackdrop
import com.example.myapplication.main.age_group.phonics.sound_groups.rememberPicture
import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.playBob
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens32
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.PI
import kotlin.math.sin

// the garden board look: one warm orange for the buttons (it stands out on the grass), wood for the boards
private val ListenAccent = Color(0xFFFF8A3D)
private val ListenShadow = Color(0xFFD9661F)
private val Wood = Color(0xFFC58B52)
private val WoodEdge = Color(0xFF8A5A30)
private val Cream = Color(0xFFFFF4DC)

/** One colour per sound, so a blend or digraph reads as one unit. */
private val SoundPalette = listOf(Color(0xFFFF6F91), Color(0xFF2FA3E6), Color(0xFF3CCF6E), Color(0xFFFFB020), Color(0xFF9C6BFF), Color(0xFFFF8A3D))
private fun soundTint(seg: Int): Color = SoundPalette[maxOf(0, seg) % SoundPalette.size]
private fun darker(c: Color, f: Float = 0.1f) = lerp(c, Color.Black, f)
private fun lipOf(c: Color) = lerp(c, Color.White, 0.1f)

/** A springy press: squishes a little under the finger and pops back. Same as iOS PlayTapBounce. */
@Composable
private fun Modifier.pressBounce(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.94f else 1f, spring(dampingRatio = 0.5f, stiffness = 900f), label = "press")
    return this
        .graphicsLayer { scaleX = s; scaleY = s }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

/**
 * Listen screen for every phonics level. The word is the toy: big coloured letters with a sound button under each
 * sound (a dot for one letter, a bar for two letters that make one sound). Tap it and the letters hop and say their
 * sound; once every sound is heard the whole word celebrates. "Hear It!" plays the sounds in turn, the picture (or
 * sound orb) says the whole word. Same as iOS PhonicsListenView.
 */
@Composable
fun PhonicsListenPage(
    navController: NavController,
    viewModel: PhonicsListenViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val accent = ListenAccent
    val shadow = ListenShadow
    var celebrate by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) { onDispose { viewModel.stop() } }
    LaunchedEffect(uiState.wordDone) { if (uiState.wordDone) celebrate += 1 }

    Box(modifier = Modifier.fillMaxSize()) {
        val theme = viewModel.config.theme
        if (theme != null) SoundBackdrop(theme) else PlayGardenBackdrop()

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
                .padding(bottom = Dimens16)
        ) {
            ListenHeaderRow(
                title = viewModel.config.title,
                wordIndex = viewModel.wordIndex,
                totalWords = viewModel.totalWords,
                listenedCount = viewModel.listenedCount,
                accent = Wood,
                onBack = { navController.popBackStack() }
            )

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            // ~70dp of the stage (chips, hint, lip) never shrinks, the other ~220dp scales to what is left
            val portrait = maxHeight > maxWidth
            // upright, the picture sits above the word card, so the stage is about 470dp tall and 440dp wide
            val fit = if (portrait) minOf((maxHeight - 120.dp) / 400.dp, maxWidth / 440.dp).coerceIn(0.5f, 1f)
                      else ((maxHeight - 90.dp) / 240.dp).coerceIn(0.5f, 1f)
            ListenStage(
                index = viewModel.wordIndex,
                words = viewModel.config.words,
                uiState = uiState,
                accent = accent,
                shadow = shadow,
                useFallback = viewModel.currentWordUsesFallback,
                fit = fit,
                portrait = portrait,
                onSegmentTap = { i -> if (!uiState.isPlaying) viewModel.onSegmentTap(i) },
                onHearWord = { viewModel.hearWord() }
            )
            }

            ListenControls(
                uiState = uiState,
                canPrev = viewModel.wordIndex > 0,
                canNext = viewModel.wordIndex < viewModel.totalWords - 1,
                accent = accent,
                shadow = shadow,
                onPrev = { viewModel.prevWord() },
                onNext = { viewModel.nextWord() },
                onPlayPause = { if (uiState.isPlaying) viewModel.pauseAutoPlay() else viewModel.startAutoPlay() }
            )
        }

        // a new key per word: stepping to another word drops any confetti / badge at once
        key(viewModel.wordIndex) {
            PlayReactionLayer(
                isCorrect = if (celebrate == 0) null else true,
                token = "${viewModel.wordIndex}-$celebrate",
                badgeTop = 14.dp
            )
        }
    }
}

// ── Header ────────────────────────────────────────────────────────────────────

@Composable
private fun ListenHeaderRow(title: String, wordIndex: Int, totalWords: Int, listenedCount: Int, accent: Color, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = if (isPortraitNow()) Alignment.CenterVertically else Alignment.Top
    ) {
        // the title shrinks when space is short, so the counter keeps its one line
        BackButtonWithText(title = title, expandWidth = false, modifier = Modifier.weight(1f, fill = false), onBackClick = onBack)
        PhonicsStatPill("🎧", "${wordIndex + 1} / $totalWords", "⭐ $listenedCount", accent)
    }
}

// ── Stage: picture + word ─────────────────────────────────────────────────────

@Composable
private fun ListenStage(
    index: Int,
    words: List<ListenWord>,
    uiState: PhonicsListenUiState,
    accent: Color,
    shadow: Color,
    useFallback: Boolean,
    fit: Float,
    portrait: Boolean,
    onSegmentTap: (Int) -> Unit,
    onHearWord: () -> Unit
) {
    if (portrait) Column(
        // the picture bobs up and the stage clips at its edges, so leave it room above
        modifier = Modifier.fillMaxWidth().padding(start = Dimens16, end = Dimens16, top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp * fit)
    ) {
        HeroCard(index, words, uiState.isPlaying, accent, shadow, fit, onHearWord)
        WordCard(index, words, uiState, accent, useFallback, fit, portrait, onSegmentTap, Modifier.fillMaxWidth())
    } else Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens32),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeroCard(index, words, uiState.isPlaying, accent, shadow, fit, onHearWord)
        WordCard(index, words, uiState, accent, useFallback, fit, portrait, onSegmentTap, Modifier.weight(1f))
    }
}

/** The picture (or, with no picture, a sound orb): tap it to hear the whole word. */
@Composable
private fun HeroCard(index: Int, words: List<ListenWord>, playing: Boolean, accent: Color, shadow: Color, fit: Float, onClick: () -> Unit) {
    val ctx = LocalContext.current
    Box(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .playBob(4.dp, 3400)
            .pressBounce(onClick = onClick)
    ) {
        // a wooden picture frame
        Box(
            modifier = Modifier
                .size(180.dp * fit)
                .contactShadow()
                .drawBehind { drawRoundRect(WoodEdge, Offset(0f, 6.dp.toPx()), size, CornerRadius(24.dp.toPx())) }
                .clip(RoundedCornerShape(24.dp))
                .background(Wood)
                .padding(10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Cream),
            contentAlignment = Alignment.Center
        ) {
            // the new picture pops into its frame; only the letters slide
            AnimatedContent(
                targetState = index,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    (scaleIn(spring(dampingRatio = 0.6f, stiffness = 320f), initialScale = 0.4f) + fadeIn(tween(150)))
                        .togetherWith(fadeOut(tween(90)))
                },
                label = "picture"
            ) { i ->
                val word = words.getOrNull(i)?.word ?: return@AnimatedContent
                val imgId = remember(word) { ctx.resources.getIdentifier(PhonicsStandIn.drawableName(word), "drawable", ctx.packageName) }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    when {
                        imgId != 0 -> rememberPicture(imgId)?.let { Image(it, null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(14.dp)) }
                        PhonicsStandIn.has(word) -> Text(PhonicsStandIn.of(word), fontSize = (84 * fit).sp)
                        else -> SoundOrb(playing, accent, shadow, fit)
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(10.dp, 10.dp)
                .size(38.dp)
                .background(accent, CircleShape)
                .border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
private fun SoundOrb(playing: Boolean, accent: Color, shadow: Color, fit: Float) {
    val t = rememberInfiniteTransition(label = "orb")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "orbPhase")
    val pulse by t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(800, easing = LinearEasing)), label = "orbPulse")
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(160.dp * fit)) {
            for (k in 0 until 3) {
                val p = (phase + k / 3f) % 1f
                drawCircle(accent.copy(alpha = (0.45f * (1 - p)) * (if (playing) 1f else 0.4f)), ((35.dp.toPx() + 40.dp.toPx() * p) * fit), style = Stroke(5.dp.toPx()))
            }
            val s = 1f + if (playing) 0.06f * sin(pulse) else 0f
            drawCircle(Brush.verticalGradient(listOf(accent, shadow)), 42.dp.toPx() * fit * s)
        }
        Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(40.dp))
    }
}

// ── The word ──────────────────────────────────────────────────────────────────

@Composable
private fun WordCard(
    index: Int,
    words: List<ListenWord>,
    st: PhonicsListenUiState,
    accent: Color,
    useFallback: Boolean,
    fit: Float,
    portrait: Boolean,
    onSegmentTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp * fit),
        modifier = modifier
            .padding(bottom = if (portrait) 34.dp else 8.dp)
            .drawBehind {
                // upright the board stands on two posts in the grass
                if (portrait) {
                    val post = Size(16.dp.toPx(), 40.dp.toPx())
                    val top = size.height - 6.dp.toPx()
                    listOf(34.dp.toPx(), size.width - 34.dp.toPx() - post.width).forEach { x ->
                        drawRoundRect(WoodEdge, Offset(x, top), post, CornerRadius(5.dp.toPx()))
                    }
                }
            }
            .contactShadow()
            .drawBehind { drawRoundRect(WoodEdge, Offset(0f, 7.dp.toPx()), size, CornerRadius(26.dp.toPx())) }
            .clip(RoundedCornerShape(26.dp))
            .background(Wood)
            // four little nail heads in the corners of the wooden rim
            .drawBehind {
                val r = 3.5.dp.toPx()
                val inset = 8.5.dp.toPx()
                listOf(inset, size.width - inset).forEach { x ->
                    listOf(inset, size.height - inset).forEach { y -> drawCircle(WoodEdge, r, Offset(x, y)) }
                }
            }
            .padding(10.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Cream)
            .padding(horizontal = 24.dp, vertical = 14.dp * fit)
    ) {
        WordSlide(index, Modifier.fillMaxWidth()) { i ->
            val word = words.getOrNull(i) ?: return@WordSlide
            val arcSeg = word.segments.firstOrNull { it.indices.size >= 2 && (it.indices.max() - it.indices.min()) > (it.indices.size - 1) }
            val arcIdx = if (arcSeg != null) word.segments.indexOf(arcSeg) else -1
            // one card per sound: letters that make one sound together (ff, ck, sh) share a card.
            // A split sound (a_e) keeps its letters apart and is joined by the arc instead.
            val tiles = remember(word.id) {
                val out = mutableListOf<List<Int>>()
                word.word.indices.forEach { i ->
                    val seg = word.segments.indexOfFirst { i in it.indices }
                    val last = out.lastOrNull()
                    if (seg >= 0 && last != null && last.last() == i - 1 && i - 1 in word.segments[seg].indices) out[out.lastIndex] = last + i
                    else out.add(listOf(i))
                }
                out
            }
            val n = maxOf(1, tiles.size)
            val letters = maxOf(1, word.word.length)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp * fit),
                modifier = Modifier.fillMaxWidth()
            ) {
                // above the hint, so the speaking sound's ring is never hidden under it
                BoxWithConstraints(Modifier.fillMaxWidth().height(200.dp * fit).zIndex(1f)) {
                    val gap = if (letters > 6) 6.dp else 14.dp
                    // u is the room one letter gets: as big as the card allows
                    val u = minOf(88.dp * fit, (maxWidth - gap * (n - 1)) / letters, (maxHeight - (if (useFallback) 62.dp else 40.dp) * fit) / 1.9f)
                    val d = (u * 0.44f).coerceIn(17.dp, 32.dp)
                    val blockH = u * 1.3f + 6.dp + (if (useFallback) 39.dp else d + 5.dp)
                    val rowW = u * letters + gap * (n - 1)
            val lift = u * topBlank(word.word, arcSeg != null) // so it looks centred above the hint
                    if (arcSeg != null) {
                        val arcColor = soundTint(arcIdx).copy(alpha = if (st.segmentIndex == arcIdx || st.wordDone) 1f else 0.55f)
                        Canvas(Modifier.fillMaxSize().offset(y = -lift)) {
                            val startX = (this.size.width - rowW.toPx()) / 2f
                            // centre of the column that holds letter i
                            fun cx(i: Int): Float {
                                var x = startX
                                for (column in tiles) {
                                    val wide = u.toPx() * column.size
                                    if (i in column) return x + wide / 2f
                                    x += wide + gap.toPx()
                                }
                                return x
                            }
                            // the ends sit just above the small letters; the top still clears a tall one between (cake, hole)
                            val columnTop = (this.size.height - blockH.toPx()) / 2f
                            val y = columnTop + u.toPx() * (if (word.word[arcSeg.indices.min()] == 'i') 0.18f else 0.36f) // higher for the dot of an i
                            val path = Path().apply {
                                moveTo(cx(arcSeg.indices.min()), y)
                                quadraticTo((cx(arcSeg.indices.min()) + cx(arcSeg.indices.max())) / 2f, columnTop - u.toPx() * 0.12f, cx(arcSeg.indices.max()), y)
                            }
                            drawPath(path, arcColor, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))))
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                        modifier = Modifier.fillMaxSize().offset(y = -lift)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally), verticalAlignment = Alignment.Top) {
                            tiles.forEach { column ->
                                SoundColumn(column.joinToString("") { word.word[it].toString() }, column, u, d, word, st, !useFallback) { segIdx -> onSegmentTap(segIdx) }
                            }
                        }
                        // words without separate letter sounds get one bar under the whole word
                        if (useFallback) Box(Modifier.pressBounce { onSegmentTap(0) }.padding(bottom = 5.dp)) {
                            SoundButton(u * letters * 0.8f, 34.dp, accent, st.segmentIndex == 0 && !st.wordDone, st.wordDone, false)
                        }
                    }
                }

                Text(
                    text = if (st.wordDone) "You heard it! Tap Next ➜" else if (st.isPlaying) "Listen…" else "Tap a letter to hear its sound",
                    style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                    color = if (st.wordDone) Color(0xFF2E9E5B) else Color(0xFF6B7A8C)
                )
            }
        }
    }
}

/** A new word's letters slide in from the side it came from; the boards stay. */
@Composable
private fun WordSlide(index: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    AnimatedContent(
        targetState = index,
        modifier = modifier,
        transitionSpec = {
            val slideSpec = spring(dampingRatio = 0.75f, stiffness = 250f, visibilityThreshold = IntOffset.VisibilityThreshold)
            val fadeSpec = spring<Float>(dampingRatio = 0.75f, stiffness = 250f)
            val exitNow = fadeOut(animationSpec = snap())
            val dir = if (targetState > initialState) 1 else -1
            (slideInHorizontally(slideSpec) { it * dir } + fadeIn(fadeSpec)).togetherWith(exitNow).using(SizeTransform(clip = false))
        },
        label = "word"
    ) { i -> content(i) }
}

/**
 * Half the empty room above the tallest thing in the word, as a share of a letter's width: small letters leave more
 * of it than tall ones, so the block moves up by this to sit in the middle of the board.
 */
private fun topBlank(word: String, arc: Boolean): Float = when {
    arc -> 0.06f
    word.any { it in "bdfhkl" || it.isUpperCase() } -> 0.1f
    word.any { it in "tij" } -> 0.14f
    else -> 0.21f
}

/** The letters of one sound with their sound button underneath. The whole column is the tap target. */
@Composable
private fun SoundColumn(
    text: String, column: List<Int>, u: Dp, d: Dp, word: ListenWord, st: PhonicsListenUiState,
    buttons: Boolean, onTap: (Int) -> Unit
) {
    val idx = column.first()
    val segIdx = word.segments.indexOfFirst { idx in it.indices }
    val seg = word.segments.getOrNull(segIdx)
    val silent = seg?.isSilent ?: false
    val color = if (silent) Color(0xFFB0BEC5) else soundTint(maxOf(0, segIdx))
    val active = segIdx >= 0 && st.segmentIndex == segIdx
    val heard = segIdx >= 0 && segIdx in st.playedSegments
    // a split sound (a_e) has one button, under its first letter
    val hasButton = seg?.indices?.minOrNull() == idx
    val scale by animateFloatAsState(if (active) 1.16f else 1f, spring(0.55f, 600f), label = "letterScale")
    val lift by animateFloatAsState(if (st.wordDone) -6f else 0f, spring(0.5f, 500f), label = "columnLift")
    val rise by animateFloatAsState(if (active) -6f else 0f, spring(0.55f, 600f), label = "letterRise")
    val width = u * column.size

    // 👆 shows under the first sound that has not been heard yet, until the kid taps something
    val firstUnheard = word.segments.indices.firstOrNull { it !in st.playedSegments && !word.segments[it].isSilent }
    val hint = !st.isPlaying && !st.wordDone && segIdx >= 0 && segIdx == firstUnheard && hasButton
    val hop = rememberInfiniteTransition(label = "hint")
    val hy by hop.animateFloat(0f, 1f, infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse), label = "hintY")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .zIndex(if (active) 1f else 0f)
            .graphicsLayer { translationY = lift.dp.toPx() }
            .pressBounce(enabled = segIdx >= 0) { onTap(segIdx) }
    ) {
        Box(Modifier.size(width, u * 1.3f), contentAlignment = Alignment.Center) {
            val letter = MaterialTheme.typography.displaySmall.baloo()
            val font = with(androidx.compose.ui.platform.LocalDensity.current) { (u * 1.08f).toSp() }
            Box(Modifier.graphicsLayer { translationY = rise.dp.toPx(); scaleX = scale; scaleY = scale }) {
                // a darker copy just below gives the letter its raised, toy-like edge
                if (!silent) Text(text, style = letter, fontSize = font, lineHeight = font, maxLines = 1, softWrap = false,
                    color = darker(color, 0.25f).copy(alpha = 0.55f), modifier = Modifier.offset(y = 3.dp))
                Text(text, style = letter, fontSize = font, lineHeight = font, maxLines = 1, softWrap = false, color = color,
                    textDecoration = if (silent) TextDecoration.LineThrough else null)
            }
        }
        if (buttons) Box(Modifier.padding(bottom = 5.dp), contentAlignment = Alignment.TopCenter) {
            if (hasButton) SoundButton(if (column.size > 1) width * 0.82f else d, d, color, active, heard || st.wordDone, silent)
            else Box(Modifier.size(d))
            if (hint) {
                // below the button, fingertip pointing UP at it
                Text("👆", fontSize = 28.sp, modifier = Modifier.wrapContentSize(unbounded = true).offset(y = d * 0.95f - (6 * hy).dp))
            }
        }
    }
}

/**
 * A raised candy sound button: a dot for one letter, a bar for two. It rings while its sound plays and keeps a star
 * once heard.
 */
@Composable
private fun SoundButton(width: Dp, height: Dp, color: Color, active: Boolean, heard: Boolean, silent: Boolean) {
    val scale by animateFloatAsState(if (active) 1.18f else 1f, spring(0.55f, 600f), label = "buttonScale")
    val ring = rememberInfiniteTransition(label = "ring")
    val rp by ring.animateFloat(0f, 1f, infiniteRepeatable(tween(660, easing = LinearEasing)), label = "ringP")
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .size(width, height)
            .drawBehind {
                val round = CornerRadius(size.height / 2f)
                drawRoundRect(darker(color, 0.22f).copy(alpha = if (silent) 0.4f else 1f), Offset(0f, 5.dp.toPx()), size, round)
                if (active) {
                    val grow = rp * size.height * 0.4f
                    drawRoundRect(
                        color.copy(alpha = 0.7f * (1 - rp)), Offset(-grow, -grow),
                        Size(size.width + grow * 2, size.height + grow * 2), CornerRadius(size.height / 2f + grow), style = Stroke(4.dp.toPx())
                    )
                }
            }
            .background(
                if (silent) Brush.verticalGradient(listOf(Color(0xFFECEFF1), Color(0xFFECEFF1)))
                else Brush.verticalGradient(listOf(lerp(color, Color.White, 0.22f), color)),
                RoundedCornerShape(50)
            )
    ) {
        val icon = height * 0.55f
        when {
            silent -> Icon(Icons.AutoMirrored.Filled.VolumeOff, null, tint = Color(0xFF9AA9B0), modifier = Modifier.size(icon))
            active -> Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(icon))
            heard -> Icon(Icons.Filled.Star, null, tint = Color.White, modifier = Modifier.size(height * 0.66f))
            // a shine, so an untapped dot still looks pressable
            else -> Box(
                Modifier.offset(x = -width * 0.16f, y = -height * 0.24f)
                    .size(minOf(width, height) * 0.36f, height * 0.17f)
                    .background(Color.White.copy(alpha = 0.55f), CircleShape)
            )
        }
    }
}

// ── Controls ──────────────────────────────────────────────────────────────────

@Composable
private fun ListenControls(
    uiState: PhonicsListenUiState,
    canPrev: Boolean,
    canNext: Boolean,
    accent: Color,
    shadow: Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit
) {
    val playing = uiState.isPlaying
    val ready = uiState.wordDone && canNext
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundArrow(false, canPrev, false, accent, shadow, onPrev)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .padding(bottom = 5.dp)
                .pressBounce(onClick = onPlayPause)
                .drawBehind { drawRoundRect(shadow, Offset(0f, 5.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                .background(Brush.verticalGradient(listOf(accent, shadow)), RoundedCornerShape(50))
                .padding(horizontal = 34.dp, vertical = 12.dp)
        ) {
            Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(26.dp))
            Text(if (playing) "Pause" else "Hear It!", style = MaterialTheme.typography.titleLarge.scaled().baloo(), color = Color.White)
        }

        RoundArrow(true, canNext, ready, accent, shadow, onNext)
    }
}

@Composable
private fun RoundArrow(forward: Boolean, enabled: Boolean, pulse: Boolean, accent: Color, shadow: Color, onClick: () -> Unit) {
    val t = rememberInfiniteTransition(label = "pulse")
    val ph by t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(1000, easing = LinearEasing)), label = "pulseP")
    val s = if (pulse) 1f + 0.08f * sin(ph) else 1f
    val plain = enabled && !pulse
    val face = if (!enabled) Color(0xFFE3E8EB) else if (pulse) Color(0xFFFFB020) else Color.White
    val lip = if (!enabled) Color(0xFFCFD6DA) else if (pulse) Color(0xFFD98A00) else Color(0xFFB9C7BE)
    Box(
        modifier = Modifier
            .padding(bottom = 5.dp)
            .graphicsLayer { scaleX = s; scaleY = s }
            .pressBounce(enabled = enabled, onClick = onClick)
            .size(58.dp)
            .drawBehind { drawCircle(lip, size.minDimension / 2f, Offset(size.width / 2f, size.height / 2f + 5.dp.toPx())) }
            .background(face, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(if (forward) Icons.Filled.KeyboardArrowRight else Icons.Filled.KeyboardArrowLeft, null, tint = if (plain) PlayPalette.Ink else if (enabled) Color.White else Color(0xFFB0BEC5), modifier = Modifier.size(34.dp))
    }
}
