package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The word games: "Pick it" for other spellings, and hearing, spelling and finding tricky words.
// Same as iOS WordActivities.

/** A sideways shake for a wrong tap. */
internal class Shaker(val move: Animatable<Float, *>, val start: () -> Unit)

@Composable
internal fun rememberShaker(): Shaker {
    val move = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    return remember {
        Shaker(move) {
            AudioPlayerManager.playSoundWrongAnswer()
            scope.launch {
                move.snapTo(12f)
                move.animateTo(0f, spring(dampingRatio = 0.2f, stiffness = 900f))
            }
        }
    }
}

/** How far through a round of words the child is. */
@Composable
internal fun Dots(done: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        repeat(total) { i ->
            Box(
                Modifier.size(14.dp).background(if (i < done) Color(0xFF3CCF6E) else Color.White, CircleShape)
                    .border(2.dp, if (i == done) Color(0xFFFF5C83) else Color(0x55000000), CircleShape)
            )
        }
    }
}

/** A word on a card of its own. */
@Composable
private fun WordCard(word: String, width: Dp, height: Dp, theme: SoundTheme, modifier: Modifier = Modifier, ticked: Boolean = false) {
    Box(modifier) {
        Box(Modifier.size(width, height).woodBoard(20.dp, theme.frame, theme.edge), contentAlignment = Alignment.Center) {
            // sized so that even a wide word keeps clear of the frame
            val size = minOf(height.value * 0.48f, (width.value - 28f) / (word.length.coerceAtLeast(3) * 0.68f))
            Text(word, style = soundText(size.sp, weight = FontWeight.ExtraBold), maxLines = 1, softWrap = false)
        }
        if (ticked) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).offset(6.dp, (-6).dp).size(height * 0.32f).background(Color(0xFF3CCF6E), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(height * 0.24f)) }
        }
    }
}

// ── Pick the spelling ────────────────────────────────────────────────────────

@Composable
internal fun PickActivity(item: SpellingSound, theme: SoundTheme, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    val order = rememberSaveable { item.words.indices.shuffled() }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var solved by rememberSaveable { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }
    val shaker = rememberShaker()
    val target = item.words[order[round]]
    val miss = LocalMiss.current

    LaunchedEffect(round) { delay(350); player.word(target.word) }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        delay(500)
        player.word(target.word)
        delay(1100)
        if (round < order.lastIndex) {
            solved = false
            round += 1
        } else if (!completed) {
            completed = true
            onDone()
        }
    }

    // the word with the sound's letters left out, until the right spelling is picked
    val word: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp * k)) {
            PictureCard(
                target.word, 180.dp * k, theme,
                modifier = Modifier.offset(x = shaker.move.value.dp).tapBounce { player.word(target.word) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp * k)) {
                target.word.forEachIndexed { index, letter ->
                    val hidden = index in target.marks && !solved
                    Box(
                        Modifier.size(40.dp * k, 52.dp * k)
                            .background(if (hidden) Color(0xFFFFE3EC) else Color(0xFFFFFBF0), RoundedCornerShape(10.dp))
                            .border(3.dp, if (index in target.marks) Color(0xFFFF5C83) else theme.frame, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!hidden) Text(
                            letter.toString(),
                            style = soundText((30 * k).sp, if (index in target.marks) Color(0xFFFF5C83) else Ink, FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }
    }
    val choices: @Composable () -> Unit = {
        val button: @Composable (String) -> Unit = { spelling ->
            val right = solved && spelling == target.spelling
            Box(
                modifier = Modifier.tapBounce(enabled = !solved) {
                    if (spelling == target.spelling) solved = true else {
                        miss(target.word)
                        shaker.start()
                    }
                }
                    .lip(theme.edge, 5.dp, 22.dp)
                    .background(if (right) Color(0xFF3CCF6E) else theme.frame, RoundedCornerShape(22.dp))
                    .size(96.dp * k, 70.dp * k),
                contentAlignment = Alignment.Center
            ) { Text(spelling, style = soundText((32 * k).sp, Color.White, FontWeight.ExtraBold)) }
        }
        // four spellings go two by two
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp * k)) {
            item.spellings.chunked(if (item.spellings.size > 3 || !portrait) 2 else 3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp * k)) { row.forEach { button(it) } }
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp * k)) {
        PromptPill("Which spelling?", k) { player.word(target.word) }
        if (portrait) {
            word()
            choices()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(44.dp * k)) {
                word()
                choices()
            }
        }
        Dots(if (solved) round + 1 else round, order.size)
    }
}

// ── Hear every tricky word ───────────────────────────────────────────────────

@Composable
internal fun HearWords(set: TrickySet, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    var heard by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var completed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(heard) {
        if (!completed && heard.size == set.words.size) { delay(1100); completed = true; onDone() }
    }
    // a set with longer words gets wide, short cards: two to a row upright
    val long = set.words.any { it.length > 3 }
    val columns = if (!portrait) 4 else if (long) 2 else 3
    val width = if (long) 164.dp else if (portrait) 108.dp else 132.dp
    val height = if (long) 68.dp else if (portrait) 100.dp else 76.dp
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp * k)) {
        PromptPill("Tap each word", k) { }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp * k)) {
            set.words.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp * k)) {
                    row.forEach { word ->
                        WordCard(
                            word, width * k, height * k, set.theme,
                            modifier = Modifier.tapBounce {
                                player.word(word)
                                if (word !in heard) heard = heard + word
                            },
                            ticked = word in heard
                        )
                    }
                }
            }
        }
    }
}

// ── Spell it from letter tiles ───────────────────────────────────────────────

@Composable
internal fun SpellWords(set: TrickySet, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    val words = rememberSaveable { set.words.filter { it.length > 1 }.shuffled().take(5) }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var used by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    var misses by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf(false) }
    val shaker = rememberShaker()
    val word = words[round]
    // the letters, mixed up so they are never already in order
    val tiles = rememberSaveable(round) {
        var mixed = word.toList().shuffled()
        var tries = 0
        while (mixed.joinToString("") == word && tries++ < 20) mixed = word.toList().shuffled()
        mixed.joinToString("")
    }
    val written = used.size
    // the first two words show their letters faintly; later ones only after two wrong taps
    val guide = round < 2 || misses > 1
    val miss = LocalMiss.current

    LaunchedEffect(round) { delay(350); player.word(word) }
    LaunchedEffect(used) {
        if (used.size != word.length) return@LaunchedEffect
        delay(400)
        player.word(word)
        delay(1200)
        if (round < words.lastIndex) {
            used = emptyList()
            misses = 0
            round += 1
        } else if (!completed) {
            completed = true
            onDone()
        }
    }

    val slot = minOf(58f, 330f / word.length - 7).dp * k
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(30.dp * k)) {
        PromptPill("Spell the word you hear", k) { player.word(word) }
        Row(
            modifier = Modifier.offset(x = shaker.move.value.dp).woodBoard(26.dp, set.theme.frame, set.theme.edge).padding(18.dp * k),
            horizontalArrangement = Arrangement.spacedBy(8.dp * k)
        ) {
            word.forEachIndexed { index, letter ->
                val filled = index < written
                Box(
                    Modifier.size(slot, slot * 1.3f)
                        .background(if (filled) Color(0xFF3CCF6E) else Color.White, RoundedCornerShape(12.dp))
                        .border(3.dp, if (index == written) Color(0xFFFF5C83) else Color(0x33000000), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        letter.toString(),
                        style = soundText((slot.value * 0.7f).sp, if (filled) Color.White else Color(0x40000000), FontWeight.ExtraBold),
                        modifier = Modifier.alpha(if (filled || guide) 1f else 0f)
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp * k)) {
            tiles.forEachIndexed { index, letter ->
                val gone = index in used
                Box(
                    modifier = Modifier.alpha(if (gone) 0f else 1f).tapBounce(enabled = !gone && written < word.length) {
                        if (word[written] == letter) {
                            used = used + index
                        } else {
                            misses += 1
                            miss(word)
                            shaker.start()
                        }
                    }
                        .lip(set.lip, 6.dp, 16.dp)
                        .background(set.color, RoundedCornerShape(16.dp))
                        .size(slot, slot * 1.15f),
                    contentAlignment = Alignment.Center
                ) { Text(letter.toString(), style = soundText((slot.value * 0.65f).sp, Color.White, FontWeight.ExtraBold)) }
            }
        }
        Dots(if (written == word.length) round + 1 else round, words.size)
    }
}

// ── Find the word you hear ───────────────────────────────────────────────────

@Composable
internal fun FindWords(set: TrickySet, portrait: Boolean, k: Float, player: SoundLessonViewModel, onDone: () -> Unit) {
    val targets = rememberSaveable { set.words.shuffled().take(6) }
    var round by rememberSaveable { mutableIntStateOf(0) }
    var solved by rememberSaveable { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var wrong by remember { mutableStateOf<String?>(null) }
    val shaker = rememberShaker()
    val target = targets[round]
    val cards = rememberSaveable(round) { (set.words.filter { it != target }.shuffled().take(3) + target).shuffled() }
    val miss = LocalMiss.current

    LaunchedEffect(round) { delay(350); player.word(target) }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        delay(1000)
        if (round < targets.lastIndex) {
            solved = false
            round += 1
        } else if (!completed) {
            completed = true
            onDone()
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(28.dp * k)) {
        PromptPill("Tap the word you hear", k) { player.word(target) }
        Column(verticalArrangement = Arrangement.spacedBy(20.dp * k)) {
            cards.chunked(if (portrait) 2 else 4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp * k)) {
                    row.forEach { word ->
                        WordCard(
                            word, (if (portrait) 164.dp else 156.dp) * k, (if (portrait) 104.dp else 96.dp) * k, set.theme,
                            modifier = Modifier.offset(x = if (wrong == word) shaker.move.value.dp else 0.dp).tapBounce(enabled = !solved) {
                                if (word == target) {
                                    player.word(word)
                                    solved = true
                                } else {
                                    wrong = word
                                    miss(target)
                                    shaker.start()
                                }
                            },
                            ticked = solved && word == target
                        )
                    }
                }
            }
        }
        Dots(if (solved) round + 1 else round, targets.size)
    }
}
