package com.example.myapplication.main.common

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utils.extensions.scaled
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import javax.inject.Inject

// Shared playable board for the phonics Learn screens, in the same candy look as Listen: pick a sound on the left,
// tap the big sound card to hear it, then tap candy word tiles to hear each word. Every word you tap hops, says
// itself and gets a check; hear them all and the sound celebrates. Same as iOS PhonicsLearnKit.

class PhonicsLearnWord(
    val lead: String,
    val mark: String,
    val tail: String,
    /** what is said when tapped, when it differs from the text shown ("help + ful =" says "helpful") */
    val audio: String? = null,
    /** a little picture emoji in front of the word */
    val emoji: String? = null
) {
    val text: String get() = lead + mark + tail
    val speak: String get() = audio ?: text
}

class PhonicsLearnTopic(
    val title: String,
    val phonetic: String,
    val hint: String,
    val words: List<PhonicsLearnWord>,
    val extra: String? = null,
    val parts: List<String> = emptyList(),
    val soundFile: String? = null,
    /** a colour for just this sound (levels whose sounds each have their own colour use one group of many topics) */
    val color: Color? = null,
    /** word-building tiles ("un + happy = unhappy") are wider than plain word tiles */
    val wide: Boolean = false
) {
    /** minimum tile width: word-building tiles are widest, tiles with a picture emoji or a long word are in between */
    val tileDp: Int get() = if (wide) 210 else if (words.any { it.emoji != null || it.text.length > 7 }) 150 else 104
}

class PhonicsLearnGroup(val title: String, val emoji: String, val color: Color, val topics: List<PhonicsLearnTopic>)

/** Plays the lesson's sounds, words and letters for the Learn board. */
@HiltViewModel
class PhonicsLearnAudioViewModel @Inject constructor(private val audio: AudioPhonicsManager) : ViewModel() {
    fun playWord(name: String) { audio.stop(); audio.playPhonicsSound(if ("/" in name) name else "phonics_word/$name") }
    fun playLetter(letter: String) { audio.stop(); audio.playPhonicsSound("phonics_letter/sound_${letter.lowercase()}") }
    fun stop() { audio.stop() }
    override fun onCleared() { super.onCleared(); stop() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhonicsLearnBoard(
    title: String,
    backdropTop: Color,
    backdropBottom: Color,
    groups: List<PhonicsLearnGroup>,
    onBack: () -> Unit,
    audio: PhonicsLearnAudioViewModel = hiltViewModel()
) {
    var g by remember { mutableIntStateOf(com.example.myapplication.main.base.nav.DebugNav.learnGroup?.takeIf { it in groups.indices } ?: 0) }
    var t by remember { mutableIntStateOf(com.example.myapplication.main.base.nav.DebugNav.learnTopic?.takeIf { it in (groups.getOrNull(g)?.topics?.indices ?: IntRange.EMPTY) } ?: 0) }
    val heard = remember { mutableStateMapOf<String, Boolean>() }
    var active by remember { mutableStateOf<String?>(null) }
    var celebrate by remember { mutableIntStateOf(0) }

    val group = groups[minOf(g, groups.size - 1)]
    val topic = group.topics[minOf(t, group.topics.size - 1)]
    val accent = topic.color ?: group.color
    fun key(tp: PhonicsLearnTopic, w: PhonicsLearnWord) = "${group.title}|${tp.title}|${w.text}"
    fun heardCount(tp: PhonicsLearnTopic) = tp.words.count { heard[key(tp, it)] == true }
    val totalWords = groups.sumOf { gr -> gr.topics.sumOf { it.words.size } }

    DisposableEffect(Unit) { onDispose { audio.stop() } }
    LaunchedEffect(active) { if (active != null) { delay(500); active = null } }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = backdropTop, bottom = backdropBottom)

        // upright: the word list runs down to the screen's bottom edge, so only the top and the sides keep the safe-area padding
        val navBottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
        Column(modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Top + androidx.compose.foundation.layout.WindowInsetsSides.Horizontal))
            .fillMaxSize()) {
            // header: back, group tabs, heard counter. In portrait the tabs get their own row under the back bar.
            val portrait = isPortraitNow()
            @Composable
            fun GroupTabs(modifier: Modifier) {
                if (portrait) {
                    // upright there is a whole row for the tabs, so every one spells its name out (wrapping to a second line if needed)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.fillMaxWidth()) {
                        groups.forEachIndexed { i, gr -> GroupTab(gr, i == g, true) { audio.stop(); g = i; t = 0 } }
                    }
                } else
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
                    groups.forEachIndexed { i, gr -> GroupTab(gr, i == g, groups.size <= 3) { audio.stop(); g = i; t = 0 } }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = if (isPortraitNow()) Alignment.CenterVertically else Alignment.Top) {
                BackButtonWithText(title = title, expandWidth = portrait, modifier = if (portrait) Modifier.weight(1f) else Modifier, onBackClick = onBack)
                if (!portrait) Spacer(Modifier.weight(1f))
                if (groups.size > 1 && !portrait) {
                    GroupTabs(Modifier.padding(top = Dimens16))
                    Spacer(Modifier.weight(1f))
                }
                PhonicsStatPill("🎧", "${heard.size} / $totalWords", "⭐", accent)
            }
            if (groups.size > 1 && portrait) {
                GroupTabs(Modifier.padding(horizontal = Dimens16).padding(top = 4.dp, bottom = 12.dp))
            }

            @Composable
            fun TopicColumn(modifier: Modifier) {
                Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    HeroCard(topic, accent, tilt = listOf(-1.6f, 1.2f, -1.0f, 1.8f, -2.0f, 1.4f, -1.3f, 1.6f)[group.title.sumOf { it.code } % 8], onSound = { (topic.soundFile ?: topic.words.firstOrNull()?.text)?.let { audio.playWord(it) } }, onLetter = { audio.playLetter(it) })
    
                    // words
                    val done = heardCount(topic) == topic.words.size
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = true)
                            .fillMaxWidth()
                            // no white container: the word tiles are cards already, so they sit straight on the wall
                            .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = if (portrait) 4.dp else 14.dp),   // landscape: the word cards never touch the bottom of the card
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // no card: a coloured tap badge + bold prompt on the left, a big progress count with a star on the right, a slim progress line under both
                        val heardNow = heardCount(topic)
                        val total = maxOf(1, topic.words.size)
                        val progress by androidx.compose.animation.core.animateFloatAsState(heardNow.toFloat() / total, label = "heardProgress")
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(26.dp).background(accent.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                                Text(if (done) "⭐" else "👆", fontSize = 14.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (done) "You heard them all!" else "Tap a word to hear it",
                                style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                                color = if (done) Color(0xFF2E9E5B) else darker(accent, 0.25f),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.weight(1f))
                            Text("$heardNow", style = MaterialTheme.typography.titleMedium.scaled().baloo(), color = darker(accent, 0.1f), fontWeight = FontWeight.ExtraBold)
                            Text(" / ${topic.words.size}", style = MaterialTheme.typography.labelLarge.scaled().baloo(), color = Color(0xFF6B7A8C))
                            Spacer(Modifier.width(4.dp))
                            Text("⭐", fontSize = 14.sp, modifier = Modifier.alpha(if (done) 1f else 0.45f))
                        }
                        Box(Modifier.fillMaxWidth().height(4.dp).background(accent.copy(alpha = 0.10f), CircleShape)) {
                            Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(accent.copy(alpha = 0.40f), CircleShape))
                        }
                        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        // upright: a short list stretches its rows over the free height instead of leaving an empty band below
                        val cols = maxOf(1, ((maxWidth.value - 24f + 10f) / (topic.tileDp + 10f)).toInt())
                        val rows = maxOf(1, (topic.words.size + cols - 1) / cols)
                        val rowH = if (portrait) 60.dp else 50.dp   // upright: slimmer word cards (less vertical padding)
                        val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
                        LazyVerticalGrid(
                            state = gridState,
                            // a list with a word too long for a narrow column (phantom, phonics) gets two per row instead of a word on two lines
                            columns = if (portrait && !topic.wide && topic.words.any { w ->
                                    w.emoji == null && w.text.length * 0.55f * 22f * 1.2f > (maxWidth.value - 24f - 10f * (cols - 1)) / cols - 16f
                                }) GridCells.Fixed(2) else GridCells.Adaptive(topic.tileDp.dp),
                            // room for the tapped tile to grow and lift without being clipped by the grid
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 8.dp + navBottom),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(if (portrait) 2.dp else 6.dp),   // landscape: rows close together
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(topic.words, key = { it.text }) { w ->
                                val k = key(topic, w)
                                WordTile(w, accent, heard[k] == true, active == k, topic.tileDp, topic.wide, false, rowH = rowH, longestLen = topic.words.maxOf { it.text.length }, onClick = {
                                    audio.playWord(w.speak)
                                    active = k
                                    if (heard[k] != true) {
                                        heard[k] = true
                                        if (heardCount(topic) == topic.words.size) celebrate += 1
                                    }
                                })
                            }
                        }
                        // landscape: the word list sits on a card, so a slim grey bar on the right shows that it scrolls
                        if (gridState.canScrollForward || gridState.canScrollBackward) {
                            val info = gridState.layoutInfo
                            val total = info.totalItemsCount.coerceAtLeast(1)
                            val visible = info.visibleItemsInfo.size.coerceAtLeast(1)
                            val first = gridState.firstVisibleItemIndex.toFloat()
                            Box(
                                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp).fillMaxHeight().width(4.dp)
                                    .drawBehind {
                                        val thumb = (size.height * visible / total).coerceIn(24.dp.toPx(), size.height)
                                        val travel = (total - visible).coerceAtLeast(1)
                                        val y = (first / travel).coerceIn(0f, 1f) * (size.height - thumb)
                                        drawRoundRect(Color(0xA68E9AA6), Offset(0f, y), androidx.compose.ui.geometry.Size(size.width, thumb), CornerRadius(2.dp.toPx()))
                                    }
                            )
                        }
                        }
                    }
                }
            }

            if (portrait) {
                // many sounds (Vowel Teams): the sounds, the banner and the words scroll together, so the words get the whole screen
                val manyChips = group.topics.size > 1 && run {
                    val nn = group.topics.size
                    val lg = group.topics.maxOfOrNull { it.title.length } ?: 1
                    val per = when { lg <= 4 -> if (nn <= 5) nn else minOf(5, (nn + 1) / 2); lg <= 8 -> minOf(nn, 3); else -> minOf(nn, 2) }
                    (nn + per - 1) / per >= 4
                }
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = Dimens16),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // every sound is visible at once: one row of up to five, or two balanced rows
                    val n = group.topics.size.coerceAtLeast(1)
                    val longest = group.topics.maxOfOrNull { it.title.length } ?: 1
                    // short names (A, sh, str) go five across; longer ones get fewer per row so nothing is clipped
                    val maxPerRow = when {
                        longest <= 4 -> if (n <= 5) n else minOf(5, (n + 1) / 2)
                        longest <= 8 -> minOf(n, 3)
                        else -> minOf(n, 2)
                    }
                    // balanced rows: four sounds make 2 + 2, not 3 + a lone chip
                    val rowCount = (n + maxPerRow - 1) / maxPerRow
                    val perRow = (n + rowCount - 1) / rowCount
                    // a group with a single sound has nothing to pick: its banner below already names it
                    if (n > 1 && manyChips) {
                        // many sounds (Vowel Teams): one row of small cards that scrolls sideways, so the words keep the room
                        val chipListState = androidx.compose.foundation.lazy.rememberLazyListState()
                        LaunchedEffect(t) { chipListState.animateScrollToItem(t) }
                        androidx.compose.foundation.lazy.LazyRow(
                            state = chipListState,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().layout { m, c ->
                                val extra = 32.dp.roundToPx()
                                val p = m.measure(c.copy(minWidth = c.maxWidth + extra, maxWidth = c.maxWidth + extra))
                                layout(c.maxWidth, p.height) { p.place(-16.dp.roundToPx(), 0) }
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 22.dp)
                        ) {
                            itemsIndexed(group.topics) { i, tp ->
                                RailChip(tp, i == t, heardCount(tp) == tp.words.size, tp.color ?: group.color, true, Modifier.width(112.dp)) { audio.stop(); t = i }
                            }
                        }
                    } else if (n > 1) FlowRow(
                        maxItemsInEachRow = perRow,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        group.topics.forEachIndexed { i, tp ->
                            RailChip(tp, i == t, heardCount(tp) == tp.words.size, tp.color ?: group.color, perRow >= 4, Modifier.weight(1f)) { audio.stop(); t = i }
                        }
                    }
                    TopicColumn(Modifier.weight(1f).fillMaxWidth())
                }
            } else Row(
                // landscape: the sound list lines up with the back button's left edge, the words with the counter's right edge
                modifier = Modifier.weight(1f).fillMaxWidth().padding(start = 2.dp, end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // left rail: pick a sound
                LazyColumn(modifier = Modifier.width(138.dp).fillMaxHeight(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 8.dp + navBottom), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(group.topics) { i, tp ->
                        RailTile(tp, i == t, heardCount(tp) == tp.words.size, tp.color ?: group.color) { audio.stop(); t = i }
                    }
                }

                TopicColumn(Modifier.weight(1f).fillMaxHeight())
            }
        }

        key(g, t) {
            PlayReactionLayer(isCorrect = if (celebrate == 0) null else true, token = "$g-$t-$celebrate", badgeTop = 14.dp)
        }
        VolumeNudge()
    }
}

@Composable
private fun GroupTab(gr: PhonicsLearnGroup, on: Boolean, showTitle: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .padding(bottom = 4.dp)
            .phonicsPressBounce(onClick = onClick)
            .drawBehind { drawRoundRect(if (on) darker(gr.color, 0.3f) else lipOf(gr.color), Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2f)) }
            .background(
                if (on) Brush.verticalGradient(listOf(gr.color, darker(gr.color, 0.2f))) else wallFaceBrush(Brush.verticalGradient(listOf(Color.White, Color.White))),
                RoundedCornerShape(50)
            )
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(gr.emoji, fontSize = 16.sp)
        // with many tabs only the picked one spells its name out, the rest stay a compact emoji
        if (on || showTitle) {
            Text(gr.title, style = MaterialTheme.typography.labelLarge.scaled().baloo(), color = if (on) Color.White else darker(gr.color, 0.1f), maxLines = 1)
        }
    }
}

/** Upright version of a sound tile: a small square with the letter big and its sound under it, so all of them fit across. */
@Composable
private fun RailChip(tp: PhonicsLearnTopic, on: Boolean, done: Boolean, accent: Color, compact: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (on) 1.06f else 1f, spring(0.6f, 600f), label = "chip")
    Box(modifier = modifier.padding(bottom = 6.dp, top = 2.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .phonicsPressBounce(onClick = onClick)
                .fillMaxWidth()
                .drawBehind { drawRoundRect(if (on) darker(accent, 0.3f) else lipOf(accent), Offset(0f, 5.dp.toPx()), size, CornerRadius(16.dp.toPx())) }
                .clip(RoundedCornerShape(16.dp))
                .background(if (on) Brush.verticalGradient(listOf(accent, darker(accent, 0.2f))) else wallFaceBrush(Brush.verticalGradient(listOf(Color.White, Color.White)), 0.93f))
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            // shrinks until the name really fits the chip (a rough width guess clipped "Hard C")
            var shrink by remember(tp.title) { mutableFloatStateOf(1f) }
            Text(tp.title, style = MaterialTheme.typography.titleLarge.baloo(), fontSize = (fitFont(tp.title, if (compact) 60f else 110f, 30f) * shrink).sp, color = if (on) Color.White else darker(accent, 0.12f), maxLines = 1, softWrap = false,
                onTextLayout = { if (it.hasVisualOverflow && shrink > 0.4f) shrink *= 0.92f })
            Text(if (compact) tp.phonetic.substringBefore(" ") else tp.phonetic.substringBefore(" · "), style = MaterialTheme.typography.labelSmall.baloo(), color = if (on) Color.White.copy(alpha = 0.9f) else darker(accent, 0.12f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 13.sp) // wraps to as many lines as it needs
        }
        if (done) Text("⭐", fontSize = 13.sp, modifier = Modifier.align(Alignment.TopEnd).offset(4.dp, (-3).dp))
    }
}

@Composable
private fun RailTile(tp: PhonicsLearnTopic, on: Boolean, done: Boolean, accent: Color, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (on) 1.04f else 1f, spring(0.6f, 600f), label = "rail")
    Box(modifier = Modifier.padding(bottom = 5.dp, top = 2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .phonicsPressBounce(onClick = onClick)
                .fillMaxWidth()
                .drawBehind { drawRoundRect(if (on) darker(accent, 0.3f) else lipOf(accent), Offset(0f, 5.dp.toPx()), size, CornerRadius(18.dp.toPx())) }
                .clip(RoundedCornerShape(18.dp))
                .background(if (on) Brush.verticalGradient(listOf(accent, darker(accent, 0.2f))) else wallFaceBrush(Brush.verticalGradient(listOf(Color.White, Color.White))))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tp.title, style = MaterialTheme.typography.titleMedium.baloo(), fontSize = fitFont(tp.title, 96f, 24f).sp, color = if (on) Color.White else darker(accent, 0.12f), maxLines = 1, softWrap = false)
                Text(tp.phonetic, style = MaterialTheme.typography.labelSmall.baloo(), color = if (on) Color.White.copy(alpha = 0.85f) else darker(accent, 0.12f))
            }
            if (done) Text("⭐", fontSize = 16.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCard(topic: PhonicsLearnTopic, accent: Color, tilt: Float = 0f, onSound: () -> Unit, onLetter: (String) -> Unit) {
    // Upright, a long name ("Floss Rule") would squeeze the details into a sliver beside it, so the name sits on
    // top and the details run underneath at full width. Short names (A, sh) keep the side-by-side layout.
    val stacked = isPortraitNow() && topic.title.length > 3
    if (isPortraitNow()) {
        // upright: ONE full-width coloured band (edge to edge) holding the big sound and its explanation
        val shortTitle = topic.title.length <= 3
        @Composable
        fun BandTitle() {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.phonicsPressBounce(onClick = onSound)) {   // a slight gap between the sound and its speaker
                Text(topic.title, style = MaterialTheme.typography.displaySmall.baloo(), fontSize = (if (shortTitle) 56 else 38).sp, color = Color.White, maxLines = 2)   // a long name wraps onto a second line beside the explanation
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(32.dp).background(Color.White, CircleShape)) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
        }
        @Composable
        fun BandPills() {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(topic.phonetic, style = MaterialTheme.typography.titleMedium.baloo(), fontSize = 18.sp, color = darker(accent, 0.15f),
                    modifier = Modifier.background(Color.White, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp))
                topic.parts.forEachIndexed { i, p ->
                    if (i > 0) Text("+", style = MaterialTheme.typography.labelSmall.baloo(), color = Color.White.copy(alpha = 0.8f))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.phonicsPressBounce { onLetter(p) }.size(28.dp).background(Color.White.copy(alpha = 0.25f), CircleShape)) {
                        Text(p.uppercase(), style = MaterialTheme.typography.labelSmall.baloo(), color = Color.White)
                    }
                }
            }
        }
        @Composable
        fun BandText(modifier: Modifier) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
                Text(topic.hint, style = MaterialTheme.typography.bodyMedium.baloo(), color = Color.White)
                topic.extra?.let {
                    Text("⭐ $it", style = MaterialTheme.typography.labelMedium.baloo(), color = Color.White,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
        }
        @Composable
        fun BandDetails(modifier: Modifier) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) { BandPills(); BandText(Modifier) }
        }
        Box(
            modifier = Modifier
                // the band runs across the whole row: it grows past the 16dp page padding on both sides
                .layout { m, c ->
                    val extra = 104.dp.roundToPx()   // wider than the screen, so a tilted band still reaches both edges
                    val p = m.measure(c.copy(minWidth = c.maxWidth + extra, maxWidth = c.maxWidth + extra))
                    layout(c.maxWidth, p.height) { p.place(-(extra / 2), 0) }
                }
                .padding(top = 6.dp, bottom = 4.dp)
                .graphicsLayer { rotationZ = tilt }   // a slight tilt, different on every page
                .drawBehind {
                    drawRect(Brush.verticalGradient(listOf(accent, darker(accent, 0.2f))))
                    drawCircle(Color.White.copy(alpha = 0.12f), 60.dp.toPx(), Offset(size.width - 20.dp.toPx(), 0f))
                    drawCircle(Color.White.copy(alpha = 0.08f), 30.dp.toPx(), Offset(60.dp.toPx(), size.height - 20.dp.toPx()))
                    drawRect(darker(accent, 0.35f), Offset(0f, size.height - 4.dp.toPx()), androidx.compose.ui.geometry.Size(size.width, 4.dp.toPx()))
                }
                .padding(horizontal = 20.dp + 36.dp, vertical = 14.dp)
        ) {
            // first row: the sound, its speaker and (when the row has the width) the pill + letter chips; the explanation always sits underneath
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                    BandTitle(); BandPills()
                }
                BandText(Modifier.fillMaxWidth())
            }
            Text("✨", fontSize = 20.sp, modifier = Modifier.align(Alignment.TopEnd))
        }
        return
    }
    @Composable
    fun TitleTile(modifier: Modifier) {
        Box(modifier = modifier.padding(bottom = 5.dp).playBob(3.dp, 3400)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .phonicsPressBounce(onClick = onSound)
                    .then(if (stacked) Modifier.fillMaxWidth() else Modifier.widthIn(min = 84.dp))
                    .heightIn(min = 58.dp)   // landscape: a smaller sound tile, so it no longer dominates the explanation row
                    .drawBehind { drawRoundRect(darker(accent, 0.3f), Offset(0f, 5.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(accent, darker(accent, 0.2f))))
                    .padding(horizontal = 16.dp)
            ) {
                Text(topic.title, style = MaterialTheme.typography.displaySmall.baloo(), fontSize = fitFont(topic.title, if (stacked) 250f else 250f, if (stacked) 40f else 32f).sp, color = Color.White, maxLines = 1, softWrap = false)
            }
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).offset(8.dp, 10.dp).size(28.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = accent, modifier = Modifier.size(16.dp)) }
        }
    }
    @Composable
    fun Details(modifier: Modifier) {
        Box(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(topic.phonetic, style = MaterialTheme.typography.titleMedium.baloo(), fontSize = 22.sp, color = darker(accent, 0.1f))
                topic.parts.forEachIndexed { i, p ->
                    if (i > 0) Text("+", style = MaterialTheme.typography.labelSmall.baloo(), color = Color(0xFF9AA6B2))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .phonicsPressBounce { onLetter(p) }
                            .size(28.dp)
                            .background(accent.copy(alpha = 0.16f), CircleShape)
                    ) { Text(p.uppercase(), style = MaterialTheme.typography.labelSmall.baloo(), color = darker(accent, 0.1f)) }
                }
            }
            Text(topic.hint, style = MaterialTheme.typography.labelMedium.baloo(), color = Color(0xFF4A5A6B))
            topic.extra?.let { Text(it, style = MaterialTheme.typography.labelMedium.baloo(), color = darker(accent, 0.15f)) }
        }
        }
    }
    val card = Modifier
        .fillMaxWidth()
        .padding(bottom = 6.dp)
        .padding(horizontal = 4.dp, vertical = 4.dp)   // no white container: the title tile and the details sit on the wall
    if (stacked) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = card) {
            TitleTile(Modifier.fillMaxWidth())
            Details(Modifier.fillMaxWidth())
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = card) {
            TitleTile(Modifier)
            Details(Modifier.weight(1f))
        }
    }
}

/** The colour of the highlighted letters: the page's colour, unless that is a dark or grey one (Silent Letters),
 *  which would look just like the dark word text; those use a clear red so the highlighted part stands out. */
private fun markTint(accent: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(accent.toArgb(), hsv)
    return if (hsv[1] < 0.3f || hsv[2] < 0.4f) Color(0xFFE53935) else darker(accent, 0.05f)
}

@Composable
private fun WordTile(w: PhonicsLearnWord, accent: Color, isHeard: Boolean, on: Boolean, tileDp: Int, wide: Boolean, portrait: Boolean, onClick: () -> Unit, rowH: androidx.compose.ui.unit.Dp = 50.dp, longestLen: Int = 0) {
    val scale by animateFloatAsState(if (on) (if (wide) 1.03f else 1.1f) else 1f, spring(0.55f, 600f), label = "word")   // full-width rows grow only a little so they are never clipped
    val lift by animateFloatAsState(if (on) -4f else 0f, spring(0.55f, 600f), label = "wordLift")
    val face = if (on) darker(accent, 0.15f) else if (isHeard) accent.copy(alpha = 0.10f) else Color.White
    Box(modifier = Modifier.padding(bottom = 4.dp, top = 4.dp, end = 4.dp)) {
        androidx.compose.foundation.layout.BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale; translationY = lift.dp.toPx() }
                .phonicsPressBounce(onClick = onClick)
                .fillMaxWidth()
                .height(rowH)
                .drawBehind { drawRoundRect(if (on) darker(accent, 0.4f) else lipOf(accent), Offset(0f, 4.dp.toPx()), size, CornerRadius(16.dp.toPx())) }
                .clip(RoundedCornerShape(16.dp))
                .background(wallFace())
                .background(face)
                .padding(horizontal = 8.dp)
        ) {
            val tileW = maxWidth.value
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                w.emoji?.let { Text(it, fontSize = 20.sp) }
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = if (on) Color.White else PlayPalette.Ink)) { append(w.lead) }
                        withStyle(SpanStyle(color = if (on) Color(0xFFFFF1A8) else markTint(accent))) { append(w.mark) }   // tapped: white word, the highlighted part in soft yellow
                        withStyle(SpanStyle(color = if (on) Color.White else PlayPalette.Ink)) { append(w.tail) }
                    },
                    style = MaterialTheme.typography.titleMedium.baloo(), fontSize = (if (portrait && !wide) tileFont(w, tileDp, wide) * 1.2f else tileFontFit(w, wide, tileW, if (portrait) 22f else 19f, if (wide) 0 else longestLen)).sp, maxLines = if (isPortraitNow() && (w.emoji == null || wide)) Int.MAX_VALUE else 1, softWrap = isPortraitNow() && (w.emoji == null || wide), textAlign = androidx.compose.ui.text.style.TextAlign.Center   // upright: long words wrap, never cut
                )
            }
        }
        if (isHeard) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).offset(5.dp, (-1).dp).size(18.dp).background(Color(0xFF3CCF6E), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(11.dp)) }
        }
    }
}

/** Compose has no auto-shrink, so the text size is worked out from the tile width and how long the text is. */
/** landscape: the text size follows the tile's real width (a tile wider than its minimum no longer leaves the text tiny) */
private fun tileFontFit(w: PhonicsLearnWord, wide: Boolean, tileWidthDp: Float, wideMax: Float = 19f, longestLen: Int = 0): Float {
    val avail = tileWidthDp - (if (w.emoji != null) 26f else 0f)
    return (avail / (maxOf(1, w.text.length, longestLen) * (if (wide) 0.6f else 0.7f))).coerceIn(12f, if (wide) wideMax else 22f)   // plain words use wide letters (m, w): a safer width estimate so the word is never cut
}

private fun tileFont(w: PhonicsLearnWord, tileDp: Int, wide: Boolean): Float {
    val avail = tileDp - 28 - (if (w.emoji != null) 26 else 0)
    val size = avail / (maxOf(1, w.text.length) * 0.62f)
    return size.coerceIn(12f, if (wide) 19f else 22f)
}

/** A font size (sp) that keeps [text] inside [widthDp], never larger than [max]. Compose has no auto-shrink. */
private fun fitFont(text: String, widthDp: Float, max: Float): Float =
    (widthDp / (maxOf(1, text.length) * 0.62f)).coerceIn(13f, max)
