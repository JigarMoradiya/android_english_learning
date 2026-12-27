package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.data.rewards.StickerBook
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay

// Dictation: hear a word, then build it from its sounds, five words to a round. No letters are shown
// first; two wrong taps make the right tile glow. Same as iOS SoundDictationView.

private const val ROUND = 5

@Composable
fun SoundDictationScreen(
    navController: NavController,
    number: Int,
    player: SoundLessonViewModel = hiltViewModel()
) {
    DisposableEffect(Unit) { onDispose { player.stop() } }
    val context = LocalContext.current
    val group = SoundGroupsData.groups.firstOrNull { it.number == number } ?: SoundGroupsData.groups.first()
    // each word is kept as its sounds with spaces between: "b oa t"
    val words = rememberSaveable {
        ArrayList(group.blendWords.filter { player.hasRecording(it.joinToString("")) }.shuffled().take(ROUND).map { it.joinToString(" ") })
    }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var written by rememberSaveable { mutableIntStateOf(0) }
    var misses by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var missed by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val startedAt = rememberSaveable { System.currentTimeMillis() }
    var sticker by remember { mutableStateOf<StickerBook.Sticker?>(null) }
    var sounding by remember { mutableIntStateOf(0) }
    var lit by remember { mutableIntStateOf(-1) }
    val shaker = rememberShaker()

    val parts = words[round].split(" ")
    val word = parts.joinToString("")
    val solved = written == parts.size
    val tiles = rememberSaveable(round) { ArrayList(SoundGroupsData.dictationTiles(group.number, parts)) }

    LaunchedEffect(round) { delay(450); player.word(word) }
    LaunchedEffect(sounding) {
        if (sounding == 0) return@LaunchedEffect
        parts.forEachIndexed { i, part ->
            lit = i
            player.part(part)
            delay(player.partLength(part) + 260)
        }
        lit = -1
    }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        delay(450)
        player.word(word)
        delay(1500)
        if (round < words.lastIndex) {
            written = 0
            misses = 0
            round += 1
        } else if (!finished) {
            SoundStars.finishDictation(context, group.number)
            val hard = missed.distinct()
            player.recordPractice(
                SoundReport.group(group.number), words.size - hard.size, words.size,
                ((System.currentTimeMillis() - startedAt) / 1000).toInt(), hard
            )
            if (hard.isEmpty()) sticker = StickerBook.recordGreatRound(context).sticker
            AudioPlayerManager.playSoundGameComplete()
            finished = true
        }
    }
    LaunchedEffect(finished) {
        if (!finished) return@LaunchedEffect
        // a little longer when there is a sticker to look at
        delay(if (sticker == null) 1700 else 3200)
        navController.popBackStack()
    }
    fun quiet() {
        sounding = 0
        lit = -1
    }
    fun hear() {
        quiet()
        player.word(word)
    }
    fun tap(part: String) {
        if (solved) return
        quiet()
        if (part == parts[written]) {
            player.part(part)
            written += 1
            misses = 0
        } else {
            misses += 1
            missed = missed + word
            shaker.start()
        }
    }

    Box(Modifier.fillMaxSize()) {
        SoundBackdrop(group.theme)
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val portrait = maxHeight > maxWidth
            val k = (if (portrait) minOf(maxWidth / 400.dp, (maxHeight - 60.dp) / 700.dp) else maxHeight / 390.dp).coerceIn(0.7f, 1.7f)
            val boxWidth = if (portrait) minOf(maxWidth - 72.dp, 420.dp * k) else minOf(maxWidth * 0.55f, 430.dp * k)
            val slot = minOf(66.dp * k, (boxWidth - 10.dp * (parts.size - 1)) / parts.size)

            val listen: @Composable () -> Unit = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp * k)) {
                    ListenCard(word, solved, group.theme, k) { hear() }
                    Row(
                        modifier = Modifier.tapBounce { if (!solved) sounding += 1 }.lip(Wood, 4.dp, 50.dp)
                            .background(Color.White, RoundedCornerShape(50)).padding(horizontal = 18.dp * k, vertical = 9.dp * k),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color(0xFFFF8A3D))
                        Text("Sound it out", style = soundText((16 * k).sp), maxLines = 1)
                    }
                }
            }
            val build: @Composable () -> Unit = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((if (portrait) 22.dp else 16.dp) * k)) {
                    // one box for each sound, however many letters write it
                    Row(
                        modifier = Modifier.offset(x = shaker.move.value.dp).woodBoard(26.dp, group.theme.frame, group.theme.edge).padding(16.dp * k),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        parts.forEachIndexed { index, part ->
                            val filled = index < written
                            Box(
                                Modifier.size(slot, slot * 1.2f)
                                    .background(if (filled) Color(0xFF3CCF6E) else if (index == lit) Color(0xFFFFD84D) else Color.White, RoundedCornerShape(12.dp))
                                    .border(3.dp, if (index == written) Color(0xFFFF5C83) else Color(0x33000000), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (filled) Text(part, style = soundText((slot.value * if (part.length > 1) 0.46f else 0.62f).sp, Color.White, FontWeight.ExtraBold), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    Tiles(tiles, 4, group, k, glow = if (misses >= 2 && !solved) parts[written] else null, enabled = !solved) { tap(it) }
                    Dots(if (solved) round + 1 else round, words.size)
                }
            }

            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = "Dictation", expandWidth = false) { navController.popBackStack() }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${round + 1} / ${words.size}", style = soundText(16.sp), maxLines = 1, softWrap = false,
                        modifier = Modifier.padding(end = 14.dp).lip(Wood, 3.dp, 50.dp)
                            .background(Color.White, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                if (portrait) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(28.dp * k, Alignment.CenterVertically)
                    ) {
                        PromptPill("Spell the word you hear", k) { hear() }
                        listen()
                        build()
                    }
                } else {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(40.dp * k, Alignment.CenterHorizontally)
                    ) {
                        listen()
                        build()
                    }
                }
            }
        }
        PlayReactionLayer(isCorrect = if (finished) true else null, token = "$finished", badgeTop = 14.dp)
        sticker?.let { SoundStickerPop(it) }
    }
}

/** A speaker to hear the word again; once it is spelt it turns into the word's picture. */
@Composable
private fun ListenCard(word: String, solved: Boolean, theme: SoundTheme, k: Float, onTap: () -> Unit) {
    val side: Dp = 150.dp * k
    Box(
        Modifier.tapBounce(onClick = onTap).size(side).woodBoard(side * 0.16f, theme.frame, theme.edge),
        contentAlignment = Alignment.Center
    ) {
        if (solved && SoundGroupsData.hasPicture(word)) {
            SoundPicture(word, side * 0.72f)
        } else {
            Box(
                Modifier.size(side * 0.6f).background(if (solved) Color(0xFF3CCF6E) else Color(0xFFFF8A3D), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear the word", tint = Color.White, modifier = Modifier.size(side * 0.36f)) }
        }
    }
}

/** The sounds to choose from. They stay put, so a sound can be used twice. */
@Composable
private fun Tiles(tiles: List<String>, columns: Int, group: SoundGroup, k: Float, glow: String?, enabled: Boolean, tap: (String) -> Unit) {
    val pulse by rememberInfiniteTransition(label = "hint").animateFloat(1f, 1.1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "pulse")
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp * k)) {
        tiles.chunked(if (tiles.size <= 6) 3 else columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp * k)) {
                row.forEach { part ->
                    val hint = part == glow
                    Box(
                        modifier = Modifier.graphicsLayer { val s = if (hint) pulse else 1f; scaleX = s; scaleY = s }
                            .alpha(if (enabled) 1f else 0.5f)
                            .tapBounce(enabled) { tap(part) }
                            .lip(group.lip, 6.dp, 18.dp)
                            .background(group.color, RoundedCornerShape(18.dp))
                            .border(if (hint) 5.dp else 0.dp, if (hint) Color(0xFFFFD84D) else Color.Transparent, RoundedCornerShape(18.dp))
                            .size(70.dp * k, 66.dp * k),
                        contentAlignment = Alignment.Center
                    ) { Text(part, style = soundText((32 * k).sp, Color.White, FontWeight.ExtraBold), maxLines = 1, softWrap = false) }
                }
            }
        }
    }
}
