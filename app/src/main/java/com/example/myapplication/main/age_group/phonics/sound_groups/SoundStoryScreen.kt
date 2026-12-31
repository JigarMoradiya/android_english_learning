package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.border
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// A story book: a scene, one sentence under it, tap a word to hear it or let the page read itself
// with each word lighting up. Same as iOS SoundStoryView.

private fun cleaned(word: String) = word.filter { it.isLetter() }.lowercase()

@Composable
fun SoundStoryScreen(
    navController: NavController,
    group: Int,
    player: SoundLessonViewModel = hiltViewModel()
) {
    DisposableEffect(Unit) { onDispose { player.stop() } }
    val context = LocalContext.current
    val story = SoundStoryData.story(group)
    val theme = (SoundGroupsData.groups.firstOrNull { it.number == group } ?: SoundGroupsData.groups.first()).theme
    var index by rememberSaveable { mutableIntStateOf(0) }
    val page = story.pages[index.coerceIn(0, story.pages.lastIndex)]
    val words = page.text.split(" ")
    var lit by remember { mutableIntStateOf(-1) }
    var reading by remember { mutableIntStateOf(0) }
    var playingStory by remember { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var startedAt by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }

    fun stopReading() {
        reading = 0
        lit = -1
        playingStory = false
    }
    // The last page, by the tick or by "Play story": keep the star, then the celebration card.
    fun finish() {
        stopReading()
        SoundStars.readStory(context, group)
        player.recordLearning(SoundReport.group(group), "LISTEN", ((System.currentTimeMillis() - startedAt) / 1000).toInt())
        finished = true
    }

    // Reads the page on screen; "Play story" carries on through every page, turning them itself.
    LaunchedEffect(reading) {
        if (reading == 0) return@LaunchedEffect
        while (true) {
            val line = story.pages[index].text.split(" ")
            val recording = "${group}_${index + 1}"
            val starts = SoundStoryData.voice[recording]
            if (starts != null) {
                player.sentence(recording)
                while (true) {
                    val at = player.sentenceMs() ?: break
                    lit = starts.indexOfLast { it * 1000 <= at }
                    delay(30)
                }
            } else {
                line.forEachIndexed { i, word ->
                    lit = i
                    player.word(cleaned(word))
                    delay(player.wordLength(cleaned(word)) + 120)
                }
            }
            lit = -1
            if (!playingStory) break
            if (index >= story.pages.lastIndex) {
                delay(500)
                finish()
                break
            }
            delay(700)
            index += 1
            delay(350)
        }
        playingStory = false
    }
    fun turn(to: Int) {
        stopReading()
        player.stop()
        index = to
    }
    fun playStory() {
        if (playingStory) {
            stopReading()
            player.stop()
        } else {
            index = 0
            lit = -1
            playingStory = true
            reading += 1
        }
    }
    // The whole story must not keep talking once the app is left.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        stopReading()
        player.stop()
    }
    Box(Modifier.fillMaxSize()) {
        val art = page.art ?: story.art
        StoryRoom()
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val portrait = maxHeight > maxWidth
            val k = (if (portrait) minOf(maxWidth / 400.dp, (maxHeight - 60.dp) / 750.dp) else maxHeight / 390.dp).coerceIn(0.7f, 1.7f)
            val sceneWidth: Dp = if (portrait) minOf(maxWidth - 32.dp, (maxHeight - 60.dp) * 0.52f * 1.15f)
            else minOf(maxWidth * 0.52f, (maxHeight - 76.dp) * 1.15f)

            val sentence: @Composable (Modifier) -> Unit = { modifier ->
                Sentence(words, lit, theme, k, modifier) { i ->
                    stopReading()
                    player.word(cleaned(words[i]))
                }
            }
            // the picture, with one line for each page under it
            val picture: @Composable () -> Unit = {
                Column(Modifier.width(sceneWidth), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp * k)) {
                    Scene(page, art, theme, group, index, Modifier.fillMaxWidth())
                    PageLine(index, story.pages.size, k)
                }
            }
            val controls: @Composable () -> Unit = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp * k)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp * k)) {
                    RoundButton(Color.White, Color(0xFFC58B52), Color(0xFF5B4BD8), 56.dp * k, enabled = index > 0, icon = Icons.AutoMirrored.Rounded.ArrowBack) {
                        turn(index - 1)
                    }
                    Row(
                        modifier = Modifier.tapBounce { playingStory = false; lit = -1; reading += 1 }
                            .lip(Color(0xFFD9661F), 5.dp, 50.dp)
                            .background(Color(0xFFFF8A3D), RoundedCornerShape(50))
                            .padding(horizontal = 22.dp * k, vertical = 13.dp * k),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color.White)
                        Text("Read to me", style = soundText((18 * k).sp, Color.White), maxLines = 1)
                    }
                    val last = index == story.pages.lastIndex
                    RoundButton(
                        Color(0xFF3CCF6E), Color(0xFF26964C), Color.White, 56.dp * k, enabled = !finished,
                        icon = if (last) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward
                    ) {
                        if (!last) turn(index + 1) else finish()
                    }
                }
                Row(
                    modifier = Modifier.tapBounce { playStory() }
                        .lip(Color(0xFF5B3FC4), 5.dp, 50.dp)
                        .background(Color(0xFF8A6CF0), RoundedCornerShape(50))
                        .padding(horizontal = 22.dp * k, vertical = 11.dp * k),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(if (playingStory) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                    Text(if (playingStory) "Stop" else "Play story", style = soundText((18 * k).sp, Color.White), maxLines = 1)
                }
                }
            }

            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = story.title, expandWidth = false) { navController.popBackStack() }
                }
                if (portrait) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(22.dp * k, Alignment.CenterVertically)
                    ) {
                        picture()
                        sentence(Modifier.widthIn(max = 560.dp).fillMaxWidth())
                        controls()
                    }
                } else {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp * k, Alignment.CenterHorizontally)
                    ) {
                        picture()
                        Column(
                            modifier = Modifier.weight(1f, fill = false).widthIn(max = 480.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp * k)
                        ) {
                            sentence(Modifier.fillMaxWidth())
                            controls()
                        }
                    }
                }
            }
        }
        if (finished) {
            ActivityCompletePopup(
                stars = 3, score = 0, total = 0, scoreLabel = "",
                feedbackText = "The End! 🎉",
                feedbackSubText = "You read “${story.title}”",
                onNext = { finished = false; startedAt = System.currentTimeMillis(); playStory() },
                nextLabel = "Play again",
                nextIcon = Icons.Rounded.Replay,
                nextIconStart = true,
                dismissLabel = "Done",
                dismissType = ButtonType.ORANGE,
                dismissIcon = Icons.Rounded.Check,
                onClose = { navController.popBackStack() }
            )
        }
    }
}

/** How far through the story: one line for each page, filled up to the page on screen. */
@Composable
private fun PageLine(index: Int, count: Int, k: Float) {
    Row(
        Modifier.clearAndSetSemantics { contentDescription = "Page ${index + 1} of $count" },
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(count) { i ->
            Box(
                Modifier.width(36.dp * k).height(8.dp * k)
                    .background(if (i <= index) Color(0xFFFF8A3D) else Color.White, RoundedCornerShape(50))
                    .border(1.dp, Color(0xFFC58B52), RoundedCornerShape(50))
            )
        }
    }
}

/**
 * The picture for one page, in a wooden frame. A page with its own drawing (`story_<group>_<page>`)
 * shows that (drawn 4:3), slowly breathing; a page without one is put together from the word pictures.
 */
@Composable
private fun Scene(page: StoryPage, art: SoundArt, theme: SoundTheme, group: Int, index: Int, modifier: Modifier) {
    val context = LocalContext.current
    // looked up by name, so res/raw/story_keep.xml keeps these from being stripped out of a release
    val drawing = remember(group, index) { context.resources.getIdentifier("story_${group}_${index + 1}", "drawable", context.packageName) }
    val move = rememberInfiniteTransition(label = "story")
    val time by move.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "time")
    Box(modifier.woodBoard(26.dp, theme.frame, theme.edge).padding(8.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(if (drawing != 0) 4f / 3f else 1.15f).clip(RoundedCornerShape(20.dp))) {
            if (drawing != 0) {
                rememberPicture(drawing)?.let { picture ->
                    Image(
                        picture, contentDescription = page.text, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            val zoom = 1.03f + 0.03f * sin(time * 2f * PI.toFloat())
                            scaleX = zoom
                            scaleY = zoom
                        }
                    )
                }
                return@BoxWithConstraints
            }
            SoundWorld(art, upright = true, banner = false, modifier = Modifier.fillMaxSize())
            val w = maxWidth
            val h = maxHeight
            page.sprites.forEachIndexed { i, sprite ->
                val side = w * sprite.size
                Box(
                    modifier = Modifier.offset(x = w * sprite.x - side / 2, y = h * sprite.y - side / 2).size(side)
                        .graphicsLayer {
                            val beat = (time + i * 0.23f + index * 0.1f) * 2f * PI.toFloat()
                            when (sprite.move) {
                                StoryMove.STILL -> Unit
                                StoryMove.BOB -> translationY = sin(beat * 2) * size.height * 0.03f
                                StoryMove.HOP -> translationY = -abs(sin(beat * 3)) * size.height * 0.14f
                                StoryMove.RUN -> {
                                    translationX = sin(beat) * size.width * 0.18f
                                    translationY = -abs(sin(beat * 5)) * size.height * 0.04f
                                }
                                StoryMove.SPIN -> rotationZ = time * 360f
                            }
                        }
                ) {
                    when (sprite.name) {
                        "log" -> Log()
                        "mud" -> Mud()
                        else -> SoundPicture(sprite.name, side)
                    }
                }
            }
        }
    }
}

/** A fallen log, drawn here: older phones have no log emoji. */
@Composable
private fun Log() {
    Canvas(Modifier.fillMaxSize()) {
        val tall = size.height * 0.24f
        val top = size.height / 2 - tall / 2
        drawRoundRect(Color(0xFF8A5A30), Offset(0f, top), Size(size.width, tall), CornerRadius(tall / 2))
        for (i in 0..2) {
            drawRoundRect(Color(0xFF6E4424), Offset(size.width * (0.12f + 0.2f * i), top + tall * (0.28f + 0.2f * (i % 2))), Size(size.width * 0.16f, tall * 0.08f), CornerRadius(tall))
        }
        val end = Offset(size.width - tall * 0.5f, size.height / 2)
        drawCircle(Color(0xFFE3B87A), tall * 0.46f, end)
        drawCircle(Color(0xFFB07C45), tall * 0.28f, end)
        drawCircle(Color(0xFFE3B87A), tall * 0.12f, end)
    }
}

/** A splashy mud puddle. */
@Composable
private fun Mud() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawOval(Color(0xFF7A4E28), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
        drawOval(Color(0xFF9A6B3E), Offset(w * 0.18f, h * 0.42f), Size(w * 0.5f, h * 0.1f))
        listOf(0.02f to 0.36f, 0.14f to 0.3f, 0.86f to 0.32f, 0.95f to 0.4f).forEach { (x, y) ->
            drawCircle(Color(0xFF7A4E28), w * 0.028f, Offset(w * x, h * y))
        }
    }
}

/** The words on one line, or on two lines of about the same length, so no word is left alone. */
private fun lines(words: List<String>, two: Boolean): List<List<Int>> {
    val all = words.indices.toList()
    if (!two || words.size < 3) return listOf(all)
    val cut = (1 until words.size).minBy { at ->
        maxOf(words.take(at).sumOf { it.length }, words.drop(at).sumOf { it.length })
    }
    return listOf(all.take(cut), all.drop(cut))
}

/** The page's sentence: each word can be tapped; the one being read lights up. */
@Composable
private fun Sentence(words: List<String>, lit: Int, theme: SoundTheme, k: Float, modifier: Modifier, tap: (Int) -> Unit) {
    // the board keeps its height from page to page, so the buttons under it do not jump
    BoxWithConstraints(modifier.woodBoard(24.dp, theme.frame, theme.edge).heightIn(min = 118.dp * k).padding(horizontal = 12.dp * k, vertical = 14.dp * k), contentAlignment = Alignment.Center) {
        fun fit(line: List<Int>): Dp = (maxWidth - 8.dp * line.size) / (line.sumOf { words[it].length } * 0.66f)
        val rows = lines(words, two = fit(words.indices.toList()) < 26.dp * k)
        val fitted = minOf(32.dp * k, rows.minOf { fit(it) })
        val size = with(LocalDensity.current) { fitted.toSp() }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { row ->
                Row {
                    row.forEach { i ->
                        val color = if (cleaned(words[i]) in SoundStoryData.tricky) Color(0xFF7B45BD) else Ink
                        Text(
                            words[i], style = soundText(size, color, FontWeight.ExtraBold), maxLines = 1, softWrap = false,
                            modifier = Modifier.tapBounce { tap(i) }
                                .background(if (i == lit) Color(0xFFFFD84D) else Color.Transparent, RoundedCornerShape(12.dp))
                                .padding(horizontal = 4.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundButton(
    color: Color, lip: Color, tint: Color, size: Dp, enabled: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit
) {
    Box(
        modifier = Modifier.fade(if (enabled) 1f else 0.35f)
            .tapBounce(enabled) {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            .lip(lip, 4.dp, size / 2)
            .background(color, CircleShape)
            .size(size),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}
