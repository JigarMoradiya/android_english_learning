package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableLongStateOf
import com.example.myapplication.data.rewards.StickerBook
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay

// One lesson: a page in the board's own world with four play activities, no swiping pages.
// Sounds, other spellings and tricky words all use it. Same as iOS SoundLessonView.

@Composable
fun SoundLessonScreen(
    navController: NavController,
    sound: String,
    player: SoundLessonViewModel = hiltViewModel()
) {
    DisposableEffect(Unit) { onDispose { player.stop() } }
    when {
        sound.startsWith("alt_") -> SpellingLesson(navController, SoundExtraData.spelling(sound), player)
        sound.startsWith("tricky") -> TrickyLesson(navController, SoundExtraData.tricky(sound), player)
        else -> OneSoundLesson(navController, SoundGroupsData.item(sound), player)
    }
}

@Composable
private fun OneSoundLesson(navController: NavController, item: SoundItem, player: SoundLessonViewModel) {
    val context = LocalContext.current
    val group = SoundGroupsData.groupOf(item.id)
    val ask = { player.sound(item.id) }
    LaunchedEffect(Unit) { ask() }
    // the games' pictures are made ready while the child looks at the menu
    LaunchedEffect(item.id) {
        preloadPictures(context.resources, (item.pictures + item.more).filter { it !in SoundGroupsData.standIns }.map(::soundPictureRes))
    }
    val words = (item.pictures + item.more).map { name ->
        val at = if (item.place == SoundPlace.ENDS) name.lastIndexOf(item.label) else name.indexOf(item.label)
        PictureWord(name, if (at < 0) emptyList() else (at until at + item.label.length).toList())
    }
    LessonPage(
        navController, item.id, "Sound ${item.label}", group.theme, { it.title },
        player = player, report = SoundReport.group(group.number), hardSound = item.label,
        scoring = {
            when (it) {
                SoundActivity.FIND -> Scoring(item.pictures.size)
                SoundActivity.POP -> Scoring(4)
                else -> Scoring(0)
            }
        },
        sign = { k, bob ->
            // how the sound is said, and for the second "oo" and "th" a word that has it
            val said = listOfNotNull(SoundGroupsData.soundWords[item.id], item.example?.let { "as in $it" }).joinToString(" · ")
            LetterSign(item.label, said, group.theme, group.color, group.lip, k, bob, ask, captionSize = if (item.example == null) 24f else 16f)
        },
        art = { game, k ->
            when (game) {
                SoundActivity.MEET -> SoundPicture(item.pictures.first(), 66.dp * k)
                SoundActivity.WRITE -> TraceArt(item.label, k)
                SoundActivity.FIND -> {
                    val other = remember(item.id) { SoundGroupsData.others(item, 12).sorted().firstOrNull() ?: "drum" }
                    TwoPictures(item.pictures.last(), other, k)
                }
                SoundActivity.POP -> PopArt(group.theme, k)
            }
        }
    ) { game, portrait, k, width, height, done ->
        when (game) {
            SoundActivity.MEET -> MeetActivity(words, group.theme, portrait, rowScale(portrait, k, width, 700), ask, player, done)
            SoundActivity.WRITE -> WriteActivity(item.label, group.theme, width, height, k, ask, onDone = done)
            SoundActivity.FIND -> FindActivity(
                item.pictures, { (item.pictures + SoundGroupsData.others(item, 4 - item.pictures.size)).shuffled() },
                item.prompt, group.theme, portrait, rowScale(portrait, k, width, 660), ask, player, done
            )
            SoundActivity.POP -> PopActivity(
                item.id,
                // never offer a look-alike (the other "oo" or "th") as a wrong one
                group.sounds.filter { SoundGroupsData.item(it).label != item.label },
                { SoundGroupsData.item(it).label }, "${group.theme.popVerb} every ${item.label}", group.theme,
                portrait, k, ask, player::sound, done
            )
        }
    }
}

@Composable
private fun SpellingLesson(navController: NavController, item: SpellingSound, player: SoundLessonViewModel) {
    val context = LocalContext.current
    val group = SoundExtraData.spellingGroup(item.id)
    val ask = { player.clip(item.clip) }
    LaunchedEffect(Unit) { ask() }
    LaunchedEffect(item.id) {
        preloadPictures(context.resources, item.words.map { it.word }.filter { it !in SoundGroupsData.standIns }.map(::soundPictureRes))
    }
    val words = item.words.map { PictureWord(it.word, it.marks) }
    val targets = item.words.map { it.word }
    LessonPage(
        navController, item.id, "Spellings of ${item.sound}", group.theme,
        { if (it == SoundActivity.POP) "Pick it" else it.title },
        player = player, report = SoundReport.spellings(group.number), hardSound = item.sound,
        scoring = {
            when (it) {
                SoundActivity.FIND -> Scoring(targets.size)
                SoundActivity.POP -> Scoring(item.words.size, perWord = true)
                else -> Scoring(0)
            }
        },
        sign = { k, bob -> LetterSign(item.sound, item.others.joinToString("   "), group.theme, group.color, group.lip, k, bob, ask) },
        art = { game, k ->
            when (game) {
                SoundActivity.MEET -> SoundPicture(targets.first(), 66.dp * k)
                SoundActivity.WRITE -> TraceArt(item.trace, k)
                SoundActivity.FIND -> TwoPictures(targets.last(), if ("dog" in item.avoid) "cat" else "dog", k)
                SoundActivity.POP -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp * k)) {
                    listOf(item.sound, item.others.first()).forEachIndexed { index, spelling ->
                        Text(
                            spelling, style = soundText((19 * k).sp, Color.White, FontWeight.ExtraBold), maxLines = 1, softWrap = false,
                            modifier = Modifier.rotate(if (index == 0) -8f else 8f)
                                .background(if (index == 0) group.color else Color(0xFFFF8A3D), RoundedCornerShape(12.dp))
                                .padding(horizontal = 6.dp * k, vertical = 6.dp * k)
                        )
                    }
                }
            }
        }
    ) { game, portrait, k, width, height, done ->
        when (game) {
            SoundActivity.MEET -> MeetActivity(words, group.theme, portrait, rowScale(portrait, k, width, 700), ask, player, done)
            SoundActivity.WRITE -> WriteActivity(item.trace.filter { it.isLetter() }, group.theme, width, height, k, ask, onDone = done)
            SoundActivity.FIND -> FindActivity(
                targets, item::findCards, "Tap what has the ${item.sound} sound", group.theme, portrait, rowScale(portrait, k, width, 660), ask, player, done
            )
            SoundActivity.POP -> PickActivity(item, group.theme, portrait, k, player, done)
        }
    }
}

@Composable
private fun TrickyLesson(navController: NavController, set: TrickySet, player: SoundLessonViewModel) {
    // a short word, so it fits on the little game cards
    val example = set.words.firstOrNull { it.length == 3 } ?: set.words.minBy { it.length }
    LessonPage(
        navController, set.id, "Tricky words ${set.number}", set.theme,
        { if (it == SoundActivity.WRITE) "Spell it" else it.title },
        player = player, report = SoundReport.tricky(set.number), hardSound = "",
        scoring = {
            when (it) {
                SoundActivity.WRITE -> Scoring(set.words.count { word -> word.length > 1 }.coerceAtMost(5), perWord = true)
                SoundActivity.FIND -> Scoring(set.words.size.coerceAtMost(6), perWord = true)
                SoundActivity.POP -> Scoring(4)
                else -> Scoring(0)
            }
        },
        sign = { k, bob -> LetterSign("${set.number}", "${set.words.size} tricky words", set.theme, set.color, set.lip, k, bob, null) },
        art = { game, k ->
            when (game) {
                SoundActivity.MEET -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp * k)) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFFFF8A3D), modifier = Modifier.size(24.dp * k))
                    Text(example, style = soundText((24 * k).sp, set.lip, FontWeight.ExtraBold), maxLines = 1, softWrap = false)
                }
                SoundActivity.WRITE -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp * k)) {
                    example.forEachIndexed { index, letter ->
                        Box(
                            Modifier.rotate(if (index % 2 == 0) -8f else 8f).size(26.dp * k, 32.dp * k)
                                .background(set.color, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text(letter.toString(), style = soundText((19 * k).sp, Color.White, FontWeight.ExtraBold)) }
                    }
                }
                SoundActivity.FIND -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(set.words.lastOrNull { it.length <= 4 } ?: set.words.last(), style = soundText((20 * k).sp, set.lip, FontWeight.ExtraBold), maxLines = 1, softWrap = false)
                    Text("🔍", fontSize = with(LocalDensity.current) { (26.dp * k).toSp() })
                }
                SoundActivity.POP -> PopArt(set.theme, k)
            }
        }
    ) { game, portrait, k, _, _, done ->
        when (game) {
            SoundActivity.MEET -> HearWords(set, portrait, k, player, done)
            SoundActivity.WRITE -> SpellWords(set, portrait, k, player, done)
            SoundActivity.FIND -> FindWords(set, portrait, k, player, done)
            SoundActivity.POP -> {
                val target = rememberSaveable { set.words.filter { it.length > 1 }.random() }
                LaunchedEffect(Unit) { player.word(target) }
                PopActivity(
                    target, set.words.filter { it != target }, { it }, "${set.theme.popVerb} every “$target”", set.theme,
                    portrait, k, { player.word(target) }, player::word, done
                )
            }
        }
    }
}

/** How many answers a game asks for (0 = nothing to score); [perWord] counts a word missed twice once. */
private data class Scoring(val items: Int, val perWord: Boolean = false)

/** The frame of a lesson: its world, the sign, four games and a star for each one finished. */
@Composable
private fun LessonPage(
    navController: NavController,
    starId: String,
    title: String,
    theme: SoundTheme,
    nameOf: (SoundActivity) -> String,
    player: SoundLessonViewModel,
    report: String,
    hardSound: String,
    scoring: (SoundActivity) -> Scoring,
    sign: @Composable (k: Float, bob: Float) -> Unit,
    art: @Composable (SoundActivity, k: Float) -> Unit,
    game: @Composable (SoundActivity, portrait: Boolean, k: Float, width: Dp, height: Dp, done: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var activity by rememberSaveable { mutableStateOf<SoundActivity?>(null) }
    var stars by remember { mutableIntStateOf(SoundStars.count(context, starId)) }
    var praise by rememberSaveable { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf<SoundActivity?>(null) }

    BackHandler(enabled = activity != null) { activity = null }
    LaunchedEffect(finished) {
        val done = finished ?: return@LaunchedEffect
        delay(1700)
        if (activity == done) activity = null
        finished = null
    }
    // what the open game has seen, for the parent report and the sticker book
    var missed by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var startedAt by rememberSaveable { mutableLongStateOf(0L) }
    var sticker by remember { mutableStateOf<StickerBook.Sticker?>(null) }
    LaunchedEffect(sticker) {
        if (sticker == null) return@LaunchedEffect
        delay(2600)
        sticker = null
    }
    val miss: (String?) -> Unit = remember(hardSound) { { word -> missed = missed + (word ?: hardSound) } }
    fun finish(done: SoundActivity) {
        val seconds = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
        val worth = scoring(done)
        if (worth.items > 0) {
            val wrong = if (worth.perWord) missed.distinct().size else missed.size
            val score = (worth.items - wrong).coerceAtLeast(0)
            player.recordPractice(report, score, worth.items, seconds, missed.distinct())
            // a game with no mistake is a great round, the same as elsewhere in the app
            if (score == worth.items) sticker = StickerBook.recordGreatRound(context).sticker
        } else {
            player.recordLearning(report, "LEARN", seconds)
        }
        SoundStars.earn(context, starId, done)
        stars = SoundStars.count(context, starId)
        praise += 1
        AudioPlayerManager.playSoundGameComplete()
        finished = done
    }

    Box(Modifier.fillMaxSize()) {
        SoundBackdrop(theme)
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val portrait = maxHeight > maxWidth
            // upright the scale follows whichever is tighter, so the big cards still fit a short phone
            val k = (if (portrait) minOf(maxWidth / 400.dp, (maxHeight - 60.dp) / 750.dp) else maxHeight / 390.dp).coerceIn(0.7f, 1.7f)
            val screenWidth = maxWidth
            val screenHeight = maxHeight
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = activity?.let(nameOf) ?: title, expandWidth = false) {
                        if (activity == null) navController.popBackStack() else activity = null
                    }
                    Spacer(Modifier.weight(1f))
                    SoundStarPill("$stars / 4", Modifier.padding(end = 14.dp))
                }
                // a little above the middle, with the ground showing under it
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = if (portrait) screenHeight * 0.05f else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val playing = activity
                    if (playing == null) {
                        LessonMenu(starId, theme, portrait, k, nameOf, sign, art) {
                            missed = emptyList()
                            startedAt = System.currentTimeMillis()
                            activity = it
                        }
                    } else {
                        CompositionLocalProvider(LocalMiss provides miss) {
                            key(playing) { game(playing, portrait, k, screenWidth, screenHeight) { finish(playing) } }
                        }
                    }
                }
            }
        }
        PlayReactionLayer(isCorrect = if (praise > 0) true else null, token = "$praise", badgeTop = 14.dp)
        sticker?.let { SoundStickerPop(it) }
    }
}

@Composable
private fun LessonMenu(
    starId: String,
    theme: SoundTheme,
    portrait: Boolean,
    k: Float,
    nameOf: (SoundActivity) -> String,
    sign: @Composable (Float, Float) -> Unit,
    art: @Composable (SoundActivity, Float) -> Unit,
    open: (SoundActivity) -> Unit
) {
    val context = LocalContext.current
    val next = SoundActivity.entries.firstOrNull { !SoundStars.has(context, starId, it) }
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob"
    )
    val grid: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(22.dp * k)) {
            SoundActivity.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp * k)) {
                    row.forEach { entry ->
                        val scale = if (portrait) k * 1.22f else k
                        ActivityButton(
                            nameOf(entry), SoundStars.has(context, starId, entry), entry == next, theme, scale,
                            (if (portrait) 170.dp else 132.dp) * k, (if (portrait) 152.dp else 120.dp) * k, bob,
                            art = { art(entry, scale) }
                        ) {
                            AudioPlayerManager.playSoundMenuClick()
                            open(entry)
                        }
                    }
                }
            }
        }
    }
    if (portrait) {
        // clear air above the game cards, so their stars do not crowd the sign
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(54.dp * k)) {
            sign(k * 1.12f, bob)
            grid()
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(36.dp * k), verticalAlignment = Alignment.CenterVertically) {
            sign(k, bob)
            grid()
        }
    }
}

@Composable
private fun LetterSign(
    label: String, caption: String?, theme: SoundTheme, color: Color, lip: Color, k: Float, bob: Float, onTap: (() -> Unit)?, captionSize: Float = 16f
) {
    Box(
        modifier = Modifier.offset(y = (10 * bob - 5).dp).rotate(4 * bob - 2).tapBounce { onTap?.invoke() }
    ) {
        Box(Modifier.size(210.dp * k, 200.dp * k).woodBoard(30.dp, theme.frame, theme.edge), contentAlignment = Alignment.Center) {
            // letters with a tail sit a little higher, so the tail stays well inside the sign;
            // over a caption they are smaller too, so the tail never touches the words
            val tail = label.any { it in "gjpqy" }
            val crowded = tail && caption != null
            val lift = if (crowded) (-24).dp * k else if (tail) (-14).dp * k else if (caption != null) (-14).dp * k else 0.dp
            val size = ((if (label.length > 1) 112 else 140) * k * (if (crowded) 0.86f else 1f)).sp
            Text(label, style = soundText(size, lip, FontWeight.ExtraBold), modifier = Modifier.offset(y = lift + 6.dp))
            Text(label, style = soundText(size, color, FontWeight.ExtraBold), modifier = Modifier.offset(y = lift))
            caption?.let {
                Text(it, style = soundText((captionSize * k).sp), maxLines = 1, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp * k))
            }
        }
        if (onTap != null) Box(
            modifier = Modifier.align(Alignment.BottomEnd).offset(12.dp, 12.dp).size(48.dp * k)
                .background(Color(0xFFFF8A3D), CircleShape).border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear the sound", tint = Color.White, modifier = Modifier.size(24.dp * k))
        }
    }
}

@Composable
private fun ActivityButton(
    name: String,
    done: Boolean,
    isNext: Boolean,
    theme: SoundTheme,
    k: Float,
    width: Dp,
    height: Dp,
    bob: Float,
    art: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Box(Modifier.zIndex(if (isNext) 1f else 0f).tapBounce(onClick = onClick)) {
        Column(
            modifier = Modifier.size(width, height).woodBoard(28.dp, theme.frame, theme.edge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(minOf(84.dp * k, width - 14.dp), 66.dp * k), contentAlignment = Alignment.Center) { art() }
            Text(name, style = soundText((15 * k).sp))
        }
        // the same chunky star as on the home boards: gold once this game is finished
        Box(
            modifier = Modifier.align(Alignment.TopEnd).offset(8.dp, (-10).dp).size(36.dp * k)
                .background(Color(0xFFFFFBF0), CircleShape).border(3.dp, theme.frame, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = if (done) Color(0xFFFFB400) else Color(0xFFE3D8C2), modifier = Modifier.size(26.dp * k))
        }
        if (isNext) {
            Text("👆", fontSize = (32 * k).sp, modifier = Modifier.align(Alignment.BottomEnd).offset((2 + 6 * bob).dp, (4 + 8 * bob).dp))
        }
    }
}

// Little pictures of what each activity is, built from the app's own art.

@Composable
private fun TraceArt(letters: String, k: Float) {
    Box(contentAlignment = Alignment.Center) {
        Text(letters, style = soundText(((if (letters.length > 2) 40 else 52) * k).sp, Color(0xFFE3CDA0), FontWeight.ExtraBold), maxLines = 1, softWrap = false)
        Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color(0xFF2FA4E0), modifier = Modifier.offset(x = 22.dp * k, y = (-4).dp).size(40.dp * k))
    }
}

@Composable
private fun TwoPictures(first: String, second: String, k: Float) {
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        SoundPicture(first, 46.dp * k, Modifier.rotate(-10f))
        SoundPicture(second, 46.dp * k, Modifier.rotate(10f))
    }
}

@Composable
private fun PopArt(theme: SoundTheme, k: Float) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        listOf(0, 4, 2).forEachIndexed { i, colour ->
            val x = listOf(-24, 24, 0)[i]
            Box(Modifier.offset(x = x.dp * k, y = if (i == 2) (-6).dp else 0.dp).rotate(listOf(-12f, 12f, 0f)[i])) {
                SoundPopPiece(theme.pop, colour, "", 34.dp * k)
            }
        }
    }
}

/** Sideways the cards stand in one row, [units] wide at scale 1: smaller on a narrow tablet, so none is cut. */
private fun rowScale(portrait: Boolean, k: Float, width: Dp, units: Int): Float =
    if (portrait) k else minOf(k, width / units.dp)
