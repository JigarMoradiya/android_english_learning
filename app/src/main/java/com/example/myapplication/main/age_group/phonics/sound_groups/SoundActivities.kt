package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.foundation.layout.wrapContentSize
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.LetterMode
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.helper.letterRow
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.helper.getStrokesForLetter
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation.TracingPaper
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation.canvas.GuidelineCanvas
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation.canvas.TracingCanvas
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.AlphabetTracingViewModel
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The four activities inside a sound's lesson. Same as iOS SoundActivities.

@Composable
internal fun PromptPill(text: String, k: Float, onTap: (() -> Unit)? = null) {
    Row(
        modifier = (if (onTap != null) Modifier.tapBounce(onClick = onTap) else Modifier).lip(Wood, 4.dp, 50.dp)
            .background(Color.White, RoundedCornerShape(50)).padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // a speaker only when a tap says something; otherwise a pointing hand
        if (onTap != null) Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFFFF8A3D))
        else Text("👆", fontSize = (17 * k).sp)
        Text(text, style = soundText((17 * k).sp), textAlign = TextAlign.Center)
    }
}

/** A picture in the group's frame; a green tick once it is right. */
@Composable
internal fun PictureCard(name: String, size: Dp, theme: SoundTheme, modifier: Modifier = Modifier, ticked: Boolean = false, caption: String? = null) {
    Box(modifier) {
        Column(
            modifier = Modifier.size(size).woodBoard(size * 0.16f, theme.frame, theme.edge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SoundPicture(name, size * (if (caption == null) 0.74f else 0.6f))
            if (caption != null) Text(caption, style = soundText((size.value * 0.14f).sp), maxLines = 1)
        }
        if (ticked) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).offset(6.dp, (-6).dp).size(size * 0.24f).background(Color(0xFF3CCF6E), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.18f)) }
        }
    }
}

// ── 1. Hear it ───────────────────────────────────────────────────────────────

/** A word with a picture, and which of its letters to colour. */
internal data class PictureWord(val word: String, val marks: List<Int>)

@Composable
internal fun MeetActivity(
    words: List<PictureWord>, theme: SoundTheme, portrait: Boolean, k: Float,
    ask: () -> Unit, player: SoundLessonViewModel, onDone: () -> Unit
) {
    var heard by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var popped by remember { mutableStateOf<String?>(null) }
    var completed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(popped) { if (popped != null) { delay(300); popped = null } }
    LaunchedEffect(heard) {
        if (!completed && heard.size == words.size) { delay(1100); completed = true; onDone() }
    }
    fun tap(name: String) {
        player.word(name)
        popped = name
        if (name !in heard) heard = heard + name
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp * k)) {
        PromptPill("Tap each picture", k, ask)
        if (portrait) {
            val many = words.size > 3
            Column(verticalArrangement = Arrangement.spacedBy((if (many) 12.dp else 16.dp) * k)) {
                words.forEach { item ->
                    val scale by animateFloatAsState(if (popped == item.word) 1.06f else 1f, spring(dampingRatio = 0.5f), label = "pop")
                    PictureRow(item, theme, k, item.word in heard, many, Modifier.scale(scale).tapBounce { tap(item.word) })
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp * k)) {
                words.forEach { item ->
                    val scale by animateFloatAsState(if (popped == item.word) 1.06f else 1f, spring(dampingRatio = 0.5f), label = "pop")
                    PictureCard(
                        item.word, 150.dp * k, theme, modifier = Modifier.scale(scale).tapBounce { tap(item.word) },
                        ticked = item.word in heard, caption = if (item.word in heard) item.word else null
                    )
                }
            }
        }
    }
}

/** The word with the sound's letters in colour. */
internal fun markedWord(word: String, marks: List<Int>) = buildAnnotatedString {
    word.forEachIndexed { index, letter ->
        if (index in marks) withStyle(SpanStyle(color = Color(0xFFFF5C83))) { append(letter) } else append(letter)
    }
}

/** Upright: the picture with its word beside it, the letters of the sound picked out in colour. */
@Composable
private fun PictureRow(item: PictureWord, theme: SoundTheme, k: Float, ticked: Boolean, low: Boolean, modifier: Modifier) {
    Box(modifier) {
        Row(
            modifier = Modifier.size(350.dp * k, (if (low) 122.dp else 146.dp) * k).woodBoard(26.dp, theme.frame, theme.edge).padding(horizontal = 22.dp * k),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp * k)
        ) {
            SoundPicture(item.word, (if (low) 98.dp else 118.dp) * k)
            // a long word shrinks until all of it shows
            var shrink by remember(item.word, k) { mutableFloatStateOf(1f) }
            Text(
                markedWord(item.word, item.marks),
                style = soundText((46 * k * shrink).sp, weight = FontWeight.ExtraBold), maxLines = 1, softWrap = false,
                onTextLayout = { if (it.hasVisualOverflow && shrink > 0.55f) shrink -= 0.05f }
            )
        }
        if (ticked) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).offset(8.dp, (-8).dp).size(34.dp * k).background(Color(0xFF3CCF6E), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp * k)) }
        }
    }
}

// ── 2. Write the letters ─────────────────────────────────────────────────────

@Composable
internal fun WriteActivity(
    letters: String,
    theme: SoundTheme,
    screenWidth: Dp,
    screenHeight: Dp,
    k: Float,
    ask: () -> Unit,
    tracing: AlphabetTracingViewModel = hiltViewModel(),
    onDone: () -> Unit
) {
    val portrait = screenHeight > screenWidth
    // two or three letters go on one sheet, side by side, and are traced left to right
    val together = letters.length > 1
    var loaded by remember { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(letters) {
        if (together) tracing.practiceLetters(letters) else tracing.practiceLetter(letters[0])
        loaded = true
    }
    LaunchedEffect(tracing.uiState.strokeIndex, loaded) {
        if (!loaded || completed || !tracing.isLetterCompleted) return@LaunchedEffect
        completed = true
        onDone()
    }
    // the letter being written now: the first one whose strokes are not all traced
    val ends = remember(letters) { letters.map { getStrokesForLetter(it, LetterMode.LOWERCASE).size }.runningReduce(Int::plus) }
    val step = if (loaded) ends.count { tracing.uiState.strokeIndex >= it }.coerceAtMost(letters.length - 1) else 0
    // a letter with a tail grows upwards and a tall one downwards, so neither is cut by the sheet
    val hasTail = letters[0] in "gjpqy"
    val isTall = letters[0] in "bdfhkl"
    // upright the sheet stops short of the bottom of the screen
    val side = if (portrait) minOf(screenWidth - 28.dp, screenHeight * 0.52f) else minOf(screenHeight - 90.dp, screenWidth - 260.dp)
    val oneLetter: @Composable () -> Unit = {
        Box(Modifier.size(side).woodBoard(28.dp, theme.frame, theme.edge).padding(8.dp).clip(RoundedCornerShape(20.dp))) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = if (hasTail || isTall) 1.45f else 1.55f
                    scaleY = scaleX
                    transformOrigin = TransformOrigin(0.5f, if (hasTail) 1f else if (isTall) 0f else 0.5f)
                },
                contentAlignment = Alignment.Center
            ) {
                TracingPaper(Modifier.fillMaxSize()) { GuidelineCanvas(tracing.uiState.mode) }
                if (loaded) TracingCanvas(tracing)
            }
        }
    }
    // as big as the screen allows, showing from the tallest letter to the lowest tail
    val manyLetters: @Composable () -> Unit = {
        val row = remember(letters) { letterRow(letters, 1f) }
        val shown = (row.bottom - row.top + 0.2f).coerceIn(0.62f, 1f)
        val from = ((row.top + row.bottom - shown) / 2f).coerceIn(0f, 1f - shown)
        val roomWide = if (portrait) screenWidth - 44.dp else screenWidth - 276.dp
        val roomHigh = if (portrait) screenHeight * 0.52f else screenHeight - 106.dp
        val unit = minOf(roomWide / row.width, roomHigh / shown)
        Box(
            Modifier.size(unit * row.width + 16.dp, unit * shown + 16.dp)
                .woodBoard(28.dp, theme.frame, theme.edge).padding(8.dp).clip(RoundedCornerShape(20.dp))
        ) {
            Box(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).offset(y = -unit * from).size(unit * row.width, unit)) {
                TracingPaper(Modifier.fillMaxSize()) { GuidelineCanvas(LetterMode.LOWERCASE) }
                if (loaded && tracing.isWide) TracingCanvas(tracing)
            }
        }
    }
    val sheet = if (together) manyLetters else oneLetter
    val prompt: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp * k)) {
            PromptPill("Write $letters", k, ask)
            // which letter of the pair is being written now
            if (letters.length > 1) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                letters.forEachIndexed { index, letter ->
                    val colour = when {
                        index < step || completed -> Color(0xFF3CCF6E)
                        index == step -> Color(0xFFFF5C83)
                        else -> Color(0xFFB8B4C8)
                    }
                    Box(Modifier.size(42.dp * k).background(colour, CircleShape), contentAlignment = Alignment.Center) {
                        Text(letter.toString(), style = soundText((24 * k).sp, Color.White, FontWeight.ExtraBold))
                    }
                }
            }
        }
    }
    if (portrait) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp * k)) {
            prompt()
            sheet()
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp * k)) {
            prompt()
            sheet()
        }
    }
}

// ── 3. Find the pictures with the sound ──────────────────────────────────────

@Composable
internal fun FindActivity(
    pictures: List<String>, deal: () -> List<String>, prompt: String, theme: SoundTheme, portrait: Boolean, k: Float,
    ask: () -> Unit, player: SoundLessonViewModel, onDone: () -> Unit
) {
    val cards = rememberSaveable { deal() }
    var found by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var shaking by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val miss = LocalMiss.current

    LaunchedEffect(found) {
        if (!completed && found.size == pictures.size) { delay(1000); completed = true; onDone() }
    }
    // six cards go in three rows upright, so they are a little smaller
    val six = cards.size > 4
    val size = (if (portrait) (if (six) 156.dp else 172.dp) else 144.dp) * k
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp * k)) {
        PromptPill(prompt, k, ask)
        Column(verticalArrangement = Arrangement.spacedBy(18.dp * k)) {
            cards.chunked(if (portrait) 2 else if (six) 3 else 4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp * k)) {
                    row.forEach { name ->
                        PictureCard(
                            name, size, theme,
                            modifier = Modifier.offset(x = if (shaking == name) shake.value.dp else 0.dp).tapBounce {
                                player.word(name)
                                if (name in pictures) {
                                    if (name !in found) found = found + name
                                } else {
                                    shaking = name
                                    miss(null)
                                    AudioPlayerManager.playSoundWrongAnswer()
                                    scope.launch {
                                        shake.snapTo(12f)
                                        shake.animateTo(0f, spring(dampingRatio = 0.2f, stiffness = 900f))
                                    }
                                }
                            },
                            ticked = name in found,
                            // a found picture says its name
                            caption = if (name in found) name else null
                        )
                    }
                }
            }
        }
    }
}

// ── 4. Pop the ones with the sound ───────────────────────────────────────────

@Composable
internal fun PopActivity(
    target: String, others: List<String>, label: (String) -> String, prompt: String, theme: SoundTheme,
    portrait: Boolean, k: Float, ask: () -> Unit, say: (String) -> Unit, onDone: () -> Unit
) {
    val pieces = rememberSaveable {
        val wrong = others.shuffled()
        (List(4) { target } + (wrong + wrong).take(5)).shuffled()
    }
    var popped by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var wobble by remember { mutableStateOf<Int?>(null) }
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )
    LaunchedEffect(wobble) { if (wobble != null) { delay(200); wobble = null } }
    LaunchedEffect(popped) {
        if (!completed && popped.isNotEmpty() && popped.size == pieces.count { it == target }) { delay(800); completed = true; onDone() }
    }
    val width = (if (portrait) 108.dp else 82.dp) * k
    val balloons = theme.pop == SoundPopStyle.BALLOON
    val miss = LocalMiss.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp * k)) {
        PromptPill(prompt, k, ask)
        // balloons need room for their strings between the rows
        Column(verticalArrangement = Arrangement.spacedBy((if (!balloons) 14.dp else if (portrait) 40.dp else 30.dp) * k)) {
            pieces.indices.chunked(if (portrait) 3 else 5).forEach { row ->
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.spacedBy(14.dp * k)
                ) {
                    row.forEach { i ->
                        val gone = i in popped
                        val grow by animateFloatAsState(if (gone) 1.6f else 1f, tween(250), label = "grow")
                        val fade by animateFloatAsState(if (gone) 0f else 1f, tween(250), label = "fade")
                        val tilt by animateFloatAsState(if (wobble == i) 14f else 0f, spring(dampingRatio = 0.3f, stiffness = 1200f), label = "tilt")
                        Box(
                            modifier = Modifier
                                .offset(y = (7 * float * (if (i % 2 == 0) 1 else -1)).dp)
                                .scale(grow).alpha(fade).rotate(tilt)
                                .tapBounce(enabled = !gone) {
                                    say(pieces[i])
                                    if (pieces[i] == target) popped = popped + i else {
                                        wobble = i
                                        miss(label(target))
                                    }
                                }
                        ) { SoundPopPiece(theme.pop, i, label(pieces[i]), width) }
                    }
                }
            }
        }
    }
}
