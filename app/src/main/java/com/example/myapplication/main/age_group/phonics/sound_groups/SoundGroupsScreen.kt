package com.example.myapplication.main.age_group.phonics.sound_groups

import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.data.access.ModuleID
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.utils.AudioPlayerManager

// The Sound Groups home: one board per group in that group's own world, on three tabs.
// Same as iOS SoundGroupsView.

private val tabs = listOf("Sounds", "Spellings", "Tricky words")

@Composable
fun SoundGroupsScreen(navController: NavController, player: SoundLessonViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val ids = when (tab) {
        0 -> SoundGroupsData.groups.flatMap { it.sounds }
        1 -> SoundExtraData.spellingIds
        else -> SoundExtraData.trickyIds
    }
    // Looking around is free; starting anything counts like the other phonics activities
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    val open: (String) -> Unit = { route ->
        scope.launch { if (accessVM.checkAccess(ModuleID.PHONICS_READING)) navController.navigate(route) }
    }
    Box(Modifier.fillMaxSize()) {
        StoryRoom(home = true)
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val portrait = maxHeight > maxWidth
            val k = (minOf(maxWidth, maxHeight) / 400.dp).coerceIn(1f, 1.6f)
            val columns = if (portrait) 3 else 6
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = "Sound Groups", expandWidth = false) { navController.popBackStack() }
                    Spacer(Modifier.weight(1f))
                    if (!portrait) {
                        TabSwitch(tab, k) { tab = it }
                        Spacer(Modifier.weight(1f))
                    }
                    SoundStarPill("${SoundStars.total(context, ids)} / ${SoundStars.possible(ids)}", Modifier.padding(end = 14.dp))
                }
                if (portrait) TabSwitch(tab, k) { tab = it }
                // all of a tab's boards are built once, so none has to be built in the middle of a scroll
                key(tab) {
                    val scroll = rememberScrollState()
                    // the page opens with the boards in sight; coming back part way down needs them all at once
                    var all by remember { mutableStateOf(scroll.value > 0) }
                    LaunchedEffect(Unit) { delay(350); all = true }
                    val shown = if (all) Int.MAX_VALUE else 2
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(22.dp * k)
                    ) {
                        when (tab) {
                            0 -> SoundGroupsData.groups.take(shown).forEach { group -> GroupBoard(group, columns, k, portrait, open) }
                            1 -> SoundExtraData.spellingGroups.take(shown).forEach { group -> SpellingBoard(group, columns, k, portrait, open) }
                            else -> SoundExtraData.trickySets.take(shown).forEach { set -> TrickyBoard(set, k, portrait, open, player) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabSwitch(selected: Int, k: Float, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.padding(top = 6.dp).lip(Wood, 4.dp, 50.dp).background(Color.White, RoundedCornerShape(50)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        tabs.forEachIndexed { index, name ->
            val on = index == selected
            Text(
                name,
                style = soundText((14 * k).sp, if (on) Color.White else Ink),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.tapBounce {
                    if (!on) {
                        AudioPlayerManager.playSoundMenuClick()
                        onSelect(index)
                    }
                }.background(if (on) Color(0xFFFF8A3D) else Color.Transparent, RoundedCornerShape(50))
                    .padding(horizontal = 16.dp * k, vertical = 8.dp * k)
            )
        }
    }
}

/** A framed board with the world's banner and name on top. */
@Composable
private fun Board(title: String, theme: SoundTheme, k: Float, portrait: Boolean, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.widthIn(max = if (portrait) 560.dp else 900.dp).fillMaxWidth()
            .woodBoard(24.dp, theme.frame, theme.edge)
            .padding(horizontal = 14.dp * k).padding(top = 14.dp * k, bottom = 18.dp * k),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp * k)
    ) {
        // a window into the board's world, with its name on it
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            SoundBanner(theme.art, portrait)
            Text(
                title,
                style = soundText((17 * k).sp, Color.White),
                modifier = Modifier.lip(theme.edge, 4.dp, 50.dp).background(theme.frame, RoundedCornerShape(50))
                    .padding(horizontal = 20.dp * k, vertical = 6.dp * k)
            )
        }
        content()
    }
}

@Composable
private fun PillButton(text: String, color: Color, lip: Color, k: Float, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .tapBounce {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            .lip(lip, 5.dp, 50.dp)
            .background(color, RoundedCornerShape(50))
            .padding(horizontal = 20.dp * k, vertical = 10.dp * k),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        icon()
        Text(text, style = soundText((17 * k).sp, Color.White))
    }
}

/** One chunky star for each game finished, straight on the tile; [empty] is the colour of one not won yet. */
@Composable
private fun TileStars(stars: Int, k: Float, empty: Color, full: Color = Color(0xFFFFDE3B)) {
    Row {
        repeat(4) { i ->
            Icon(
                Icons.Rounded.Star, contentDescription = null,
                tint = if (i < stars) full else empty,
                modifier = Modifier.size(18.dp * k)
            )
        }
    }
}

@Composable
private fun Tile(color: Color, lip: Color, k: Float, modifier: Modifier, onClick: () -> Unit, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .tapBounce {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            .padding(bottom = 6.dp)
            .lip(lip, 6.dp, 20.dp)
            .background(color, RoundedCornerShape(20.dp))
            .height(94.dp * k),
        horizontalAlignment = Alignment.CenterHorizontally,
        // room between the letters and their stars
        verticalArrangement = Arrangement.spacedBy(8.dp * k, Alignment.CenterVertically)
    ) { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroupBoard(group: SoundGroup, columns: Int, k: Float, portrait: Boolean, open: (String) -> Unit) {
    val context = LocalContext.current
    Board("${group.number} · ${group.theme.name}", group.theme, k, portrait) {
        group.sounds.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp * k)) {
                row.forEach { sound ->
                    val item = SoundGroupsData.item(sound)
                    Tile(group.color, group.lip, k, Modifier.weight(1f), { open(RouteNavigation.SoundLesson.createRoute(sound)) }) {
                        Box {
                            Text(item.label, style = soundText((38 * k).sp, Color.White, FontWeight.ExtraBold))
                            // the second "oo" and "th" say which one they are
                            item.example?.let {
                                Text(it, style = soundText((10 * k).sp, Color.White), maxLines = 1, softWrap = false,
                                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 24.dp * k, y = 4.dp))
                            }
                        }
                        TileStars(SoundStars.count(context, sound), k, empty = group.lip)
                    }
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp * k, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Blend words", group.color, group.lip, k, { Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.White) }) {
                open(RouteNavigation.PhonicsListen.createRoute("${SoundGroupsData.BLEND_KEY}${group.number}"))
            }
            // gold star on the button once the story has been read to the end
            val read = SoundStars.storyRead(context, group.number)
            PillButton("Story", Color(0xFF8A6CF0), Color(0xFF5B3FC4), k, {
                if (read) Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD23F))
                else Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = Color.White)
            }) {
                open(RouteNavigation.SoundStory.createRoute(group.number))
            }
            val spelt = SoundStars.dictationDone(context, group.number)
            PillButton("Dictation", Color(0xFFE8704A), Color(0xFFB84C2C), k, {
                Icon(if (spelt) Icons.Rounded.Star else Icons.Rounded.Edit, contentDescription = null, tint = if (spelt) Color(0xFFFFD23F) else Color.White)
            }) {
                open(RouteNavigation.SoundDictation.createRoute(group.number))
            }
        }
    }
}

/** The sound on each tile, with its other spellings under it. */
@Composable
private fun SpellingBoard(group: SpellingGroup, columns: Int, k: Float, portrait: Boolean, open: (String) -> Unit) {
    val context = LocalContext.current
    Board("Other spellings ${group.number} · ${group.theme.name}", group.theme, k, portrait) {
        group.sounds.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp * k)) {
                row.forEach { item ->
                    Tile(group.color, group.lip, k, Modifier.weight(1f), { open(RouteNavigation.SoundLesson.createRoute(item.id)) }) {
                        Text(item.sound, style = soundText((30 * k).sp, Color.White, FontWeight.ExtraBold), maxLines = 1)
                        Text(item.others.joinToString(" "), style = soundText((14 * k).sp, Color.White), maxLines = 1, softWrap = false)
                        TileStars(SoundStars.count(context, item.id), k, empty = group.lip)
                    }
                }
            }
        }
    }
}

/** A set's words to hear straight away, and its four games. */
@Composable
private fun TrickyBoard(set: TrickySet, k: Float, portrait: Boolean, open: (String) -> Unit, player: SoundLessonViewModel) {
    val context = LocalContext.current
    Board("Tricky words ${set.number} · ${set.theme.name}", set.theme, k, portrait) {
        set.words.chunked(if (portrait) 4 else 6).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp * k)) {
                row.forEach { word ->
                    Box(
                        modifier = Modifier.weight(1f).tapBounce { player.word(word) }
                            .lip(set.lip, 4.dp, 14.dp)
                            .background(set.color, RoundedCornerShape(14.dp))
                            .height(46.dp * k),
                        contentAlignment = Alignment.Center
                    ) {
                        val size = if (word.length > 5) 15 else 19
                        Text(word, style = soundText((size * k).sp, Color.White, FontWeight.ExtraBold), maxLines = 1, softWrap = false)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp * k)) {
            // a shade darker than the word cards above, so it reads as the button
            PillButton("Play", set.lip, lerp(set.lip, Color.Black, 0.3f), k, { Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White) }) {
                open(RouteNavigation.SoundLesson.createRoute(set.id))
            }
            TileStars(SoundStars.count(context, set.id), k * 1.2f, empty = Color(0xFFD9C9A8), full = Color(0xFFFFB400))
        }
    }
}
