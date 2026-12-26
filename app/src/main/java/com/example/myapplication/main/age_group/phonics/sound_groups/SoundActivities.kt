package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.R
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
private fun PromptPill(text: String, sound: String, k: Float, player: SoundLessonViewModel) {
    Row(
        modifier = Modifier.tapBounce { player.sound(sound) }.lip(Wood, 4.dp, 50.dp)
            .background(Color.White, RoundedCornerShape(50)).padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFFFF8A3D))
        Text(text, style = soundText((17 * k).sp), textAlign = TextAlign.Center)
    }
}

/** A picture in a wooden frame; a green tick once it is right. */
@Composable
private fun PictureCard(name: String, size: Dp, modifier: Modifier = Modifier, ticked: Boolean = false, caption: String? = null) {
    Box(modifier) {
        Column(
            modifier = Modifier.size(size).woodBoard(size * 0.16f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painterResource(SoundGroupsData.drawable(name)), contentDescription = name,
                modifier = Modifier.size(size * 0.74f, size * (if (caption == null) 0.74f else 0.6f))
            )
            if (caption != null) Text(caption, style = soundText((size.value * 0.14f).sp))
        }
        if (ticked) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).offset(6.dp, (-6).dp).size(size * 0.24f).background(Color(0xFF3CCF6E), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.18f)) }
        }
    }
}

// ── 1. Meet the sound ────────────────────────────────────────────────────────

@Composable
internal fun MeetActivity(sound: String, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    val pictures = SoundGroupsData.pictures[sound].orEmpty()
    var heard by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var popped by remember { mutableStateOf<String?>(null) }
    var completed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(popped) { if (popped != null) { delay(300); popped = null } }
    LaunchedEffect(heard) {
        if (!completed && pictures.isNotEmpty() && heard.size == pictures.size) { delay(1100); completed = true; onDone() }
    }
    fun tap(name: String) {
        player.word(name)
        popped = name
        if (name !in heard) heard = heard + name
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp * k)) {
        PromptPill("Tap each picture", sound, k, player)
        if (portrait) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp * k)) {
                pictures.forEach { name ->
                    val scale by animateFloatAsState(if (popped == name) 1.06f else 1f, spring(dampingRatio = 0.5f), label = "pop")
                    PictureRow(name, sound, k, name in heard, Modifier.scale(scale).tapBounce { tap(name) })
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp * k)) {
                pictures.forEach { name ->
                    val scale by animateFloatAsState(if (popped == name) 1.06f else 1f, spring(dampingRatio = 0.5f), label = "pop")
                    PictureCard(
                        name, 150.dp * k, modifier = Modifier.scale(scale).tapBounce { tap(name) },
                        ticked = name in heard, caption = if (name in heard) name else null
                    )
                }
            }
        }
    }
}

/** Upright: the picture with its word beside it, the sound it starts with picked out in colour. */
@Composable
private fun PictureRow(name: String, sound: String, k: Float, ticked: Boolean, modifier: Modifier) {
    Box(modifier) {
        Row(
            modifier = Modifier.size(350.dp * k, 146.dp * k).woodBoard(26.dp).padding(horizontal = 22.dp * k),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp * k)
        ) {
            Image(painterResource(SoundGroupsData.drawable(name)), contentDescription = null, modifier = Modifier.size(118.dp * k))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFFF5C83))) { append(name.take(sound.length)) }
                    append(name.drop(sound.length))
                },
                style = soundText((46 * k).sp, weight = FontWeight.ExtraBold), maxLines = 1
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

// ── 2. Write the letter ──────────────────────────────────────────────────────

@Composable
internal fun WriteActivity(
    sound: String,
    screenWidth: Dp,
    screenHeight: Dp,
    k: Float,
    player: SoundLessonViewModel,
    tracing: AlphabetTracingViewModel = hiltViewModel(),
    onDone: () -> Unit
) {
    val portrait = screenHeight > screenWidth
    var ready by remember { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(sound) { tracing.practiceLetter(sound.first()); ready = true }
    LaunchedEffect(tracing.uiState.strokeIndex, ready) {
        if (ready && !completed && tracing.isLetterCompleted) { completed = true; onDone() }
    }
    // letters that hang below the line grow upwards, so the tail stays on the sheet
    val hasTail = sound in listOf("g", "j", "p", "q", "y")
    // upright the sheet stops short of the fence
    val side = if (portrait) minOf(screenWidth - 28.dp, screenHeight * 0.52f) else minOf(screenHeight - 90.dp, screenWidth - 260.dp)
    val sheet: @Composable () -> Unit = {
        Box(Modifier.size(side).woodBoard(28.dp).padding(8.dp).clip(RoundedCornerShape(20.dp))) {
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = if (hasTail) 1.45f else 1.55f
                    scaleY = scaleX
                    transformOrigin = TransformOrigin(0.5f, if (hasTail) 1f else 0.5f)
                },
                contentAlignment = Alignment.Center
            ) {
                TracingPaper(Modifier.fillMaxSize()) { GuidelineCanvas(tracing.uiState.mode) }
                if (ready) TracingCanvas(tracing)
            }
        }
    }
    if (portrait) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp * k)) {
            PromptPill("Write $sound", sound, k, player)
            sheet()
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp * k)) {
            PromptPill("Write $sound", sound, k, player)
            sheet()
        }
    }
}

// ── 3. Find the pictures that start with the sound ───────────────────────────

@Composable
internal fun FindActivity(sound: String, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    val pictures = SoundGroupsData.pictures[sound].orEmpty()
    val cards = rememberSaveable { (pictures + SoundGroupsData.others.shuffled().take(4 - pictures.size)).shuffled() }
    var found by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var shaking by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(found) {
        if (!completed && pictures.isNotEmpty() && found.size == pictures.size) { delay(1000); completed = true; onDone() }
    }
    val size = (if (portrait) 172.dp else 144.dp) * k
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp * k)) {
        PromptPill("Tap what starts with $sound", sound, k, player)
        Column(verticalArrangement = Arrangement.spacedBy(18.dp * k)) {
            cards.chunked(if (portrait) 2 else 4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp * k)) {
                    row.forEach { name ->
                        PictureCard(
                            name, size,
                            modifier = Modifier.offset(x = if (shaking == name) shake.value.dp else 0.dp).tapBounce {
                                player.word(name)
                                if (name in pictures) {
                                    if (name !in found) found = found + name
                                } else {
                                    shaking = name
                                    AudioPlayerManager.playSoundWrongAnswer()
                                    scope.launch {
                                        shake.snapTo(12f)
                                        shake.animateTo(0f, spring(dampingRatio = 0.2f, stiffness = 900f))
                                    }
                                }
                            },
                            ticked = name in found
                        )
                    }
                }
            }
        }
    }
}

// ── 4. Pop the balloons with the sound ───────────────────────────────────────

private val balloonArt = listOf(
    R.drawable.scene_veh_balloon0, R.drawable.scene_veh_balloon1, R.drawable.scene_veh_balloon2,
    R.drawable.scene_veh_balloon3, R.drawable.scene_veh_balloon4, R.drawable.scene_veh_balloon5
)

@Composable
internal fun PopActivity(sound: String, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    val letters = rememberSaveable {
        val others = SoundGroupsData.groups.first().sounds.filter { it != sound }
        (List(4) { sound } + others).shuffled()
    }
    var popped by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var wobble by remember { mutableStateOf<Int?>(null) }
    val float by rememberInfiniteTransition(label = "float").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )
    LaunchedEffect(wobble) { if (wobble != null) { delay(200); wobble = null } }
    LaunchedEffect(popped) {
        if (!completed && popped.size == letters.count { it == sound } && popped.isNotEmpty()) { delay(800); completed = true; onDone() }
    }
    val width = (if (portrait) 112.dp else 92.dp) * k
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp * k)) {
        PromptPill("Pop every $sound", sound, k, player)
        letters.indices.chunked(if (portrait) 3 else 5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp * k)) {
                row.forEach { i ->
                    val gone = i in popped
                    val grow by animateFloatAsState(if (gone) 1.6f else 1f, tween(250), label = "grow")
                    val fade by animateFloatAsState(if (gone) 0f else 1f, tween(250), label = "fade")
                    val tilt by animateFloatAsState(if (wobble == i) 14f else 0f, spring(dampingRatio = 0.3f, stiffness = 1200f), label = "tilt")
                    Box(
                        modifier = Modifier
                            .size(width, width * 1.3f)
                            .offset(y = (7 * float * (if (i % 2 == 0) 1 else -1)).dp)
                            .scale(grow).alpha(fade).rotate(tilt)
                            .tapBounce(enabled = !gone) {
                                player.sound(letters[i])
                                if (letters[i] == sound) popped = popped + i else wobble = i
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painterResource(balloonArt[i % balloonArt.size]), contentDescription = null, modifier = Modifier.fillMaxSize())
                        Text(
                            letters[i],
                            style = soundText((width.value * 0.48f).sp, Color.White, FontWeight.ExtraBold)
                                .copy(shadow = Shadow(Color.Black.copy(alpha = 0.35f), blurRadius = 4f)),
                            modifier = Modifier.offset(y = -width * 0.14f)
                        )
                    }
                }
            }
        }
    }
}
