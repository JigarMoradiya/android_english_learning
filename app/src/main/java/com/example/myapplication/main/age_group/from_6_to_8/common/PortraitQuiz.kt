package com.example.myapplication.main.age_group.from_6_to_8.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.appScale
import com.example.myapplication.utils.extensions.scaled

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import com.example.myapplication.main.common.flashCard
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.ui.theme.ButtonType

// Shared upright (portrait) building blocks for the Age 6-8 question screens. Landscape never uses them.

/**
 * An upright question stage: an optional picture on top (sized from what is left once everything under it is
 * accounted for, so it grows on tall phones and shrinks on short ones) and [content] below it, spread evenly so
 * there is no dead strip. If it ever would not fit, the whole stage scrolls vertically.
 *
 * [belowImage] returns the height the content under the picture needs (given the suggested row height), so the
 * picture can take the rest. [image] draws the picture inside a square of the given side.
 */
@Composable
fun PortraitQuizStage(
    modifier: Modifier = Modifier,
    hasImage: Boolean = true,
    bottomBar: (@Composable () -> Unit)? = null,   // pinned under the scrolling content (the Next button), so it never scrolls out of sight
    scrollToEndKey: Any? = null,                   // when this changes to a non-null value the content scrolls down to the feedback
    top: (@Composable () -> Unit)? = null,   // progress / index card, sits right above the picture
    fallbackIcon: String? = null,   // shown in the picture's place when the question has no picture
    belowImage: (rowHeight: Dp) -> Dp,
    image: @Composable (side: Dp) -> Unit = {},
    content: @Composable ColumnScope.(rowHeight: Dp) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val stageH = maxHeight
        val stageW = maxWidth
        val barH = if (bottomBar != null) 72.dp else 0.dp
        val rowH = (stageH * (if (hasImage) 0.072f else 0.07f)).coerceIn(40.dp, 48.dp)
        val side = (stageH - belowImage(rowH) - 30.dp - (if (top != null) 48.dp else 0.dp))
            .coerceIn(110.dp, (stageW - 40.dp).coerceAtLeast(110.dp))
        val scroll = rememberScrollState()
        androidx.compose.runtime.LaunchedEffect(scrollToEndKey) {
            if (scrollToEndKey != null) scroll.animateScrollTo(scroll.maxValue)
        }
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scroll)
                    .heightIn(min = stageH - barH)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = if (bottomBar != null) 8.dp else 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
            ) {
                if (top != null) Box(Modifier.padding(top = 4.dp, bottom = 10.dp)) { top() }
                if (hasImage) {
                    // room for the tape strip that sticks out above a photo frame
                    Box(Modifier.padding(top = 18.dp)) { image(side) }
                } else if (fallbackIcon != null) {
                    ModuleIconCard(fallbackIcon, side = (stageH * 0.2f).coerceIn(96.dp, 150.dp))
                }
                content(rowH)
            }
            if (bottomBar != null) Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp)) { bottomBar() }
        }
    }
}

/** A second header line for upright screens: [start] on the left, [end] on the right (title stays on its own line above). */
@Composable
fun PortraitHeaderRow(
    start: @Composable RowScope.() -> Unit = {},
    centered: Boolean = false,
    end: @Composable RowScope.() -> Unit
) {
    if (centered) {
        // progress / index card: its own line above the content, centred across the width
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) { end() }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) { start() }
        Row(verticalAlignment = Alignment.CenterVertically) { end() }
    }
}

/** Full-width answer pills, one per line, at least [rowH] tall (taller if the sentence wraps). */
@Composable
fun PortraitChoiceButtons(
    options: List<String>,
    rowH: Dp,
    typeOf: (String) -> ButtonType,
    enabled: Boolean,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.forEach { word ->
            KidsOptionButton(
                text = word.replaceFirstChar { it.uppercase() },
                type = typeOf(word),
                fontSize = (rowH.value * 0.32f).coerceAtMost(19f).sp * appScale(),   // phone size is too small on a tablet
                onClick = { onPick(word) },
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = rowH),
                textAlign = TextAlign.Left
            )
        }
    }
}

/** The orange "Next" pill, centred, grey until an answer is picked. */
@Composable
fun PortraitNextButton(enabled: Boolean, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        KidsActionButton(
            text = stringResource(R.string.next),
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            type = if (enabled) ButtonType.ORANGE else ButtonType.DISABLE,
            isIconStart = false,
            onClick = { if (enabled) onNext() }
        )
    }
}

/** Two big candy answer tiles per line (a lone last one keeps its half width), at least 64dp tall. */
@Composable
fun PortraitStoryOptionGrid(
    options: List<String>,
    typeOf: (String) -> ButtonType,
    answered: Boolean,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(if (options.size == 3) 1 else 2).forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowItems.forEachIndexed { colIdx, word ->
                    val state = when {
                        !answered -> StoryOptionState.Idle
                        typeOf(word) == ButtonType.GREEN -> StoryOptionState.Right
                        typeOf(word) == ButtonType.RED -> StoryOptionState.Wrong
                        else -> StoryOptionState.Dim
                    }
                    StoryOptionTile(
                        text = word.replaceFirstChar { it.uppercase() },
                        state = state,
                        index = rowIdx * 2 + colIdx,
                        enabled = !answered,
                        onClick = { onPick(word) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    )
                }
                if (rowItems.size == 1 && options.size != 3) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** The candy "Next" pill, centred on its own line. */
@Composable
fun PortraitStoryNext(enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        StoryNextButton(text = stringResource(R.string.next), enabled = enabled, onClick = onClick)
    }
}


/** A big soft card with the module's emoji, standing in for the picture when a question has none (upright only). */
@Composable
fun ModuleIconCard(emoji: String, side: Dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(side)
            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f), androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
            .border(3.dp, androidx.compose.ui.graphics.Color.White, androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
    ) {
        androidx.compose.material3.Text(emoji, fontSize = (side.value * 0.5f).sp)
    }
}


/** "Timer" pill with a little on/off switch, so the clock button says what it does (upright and landscape). */
@Composable
fun PortraitTimerToggle(on: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val green = androidx.compose.ui.graphics.Color(0xFF3CCF6E)
    val grey = androidx.compose.ui.graphics.Color(0xFFB4B8C4)
    val accent = if (on) green else grey
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .padding(bottom = 4.dp)
            .flashCard(accent, corner = 20.dp, lipSize = 4.dp)
            .clickable(onClick = onToggle)
            .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
    ) {
        androidx.compose.material3.Icon(
            Icons.Rounded.Timer,
            contentDescription = null,
            tint = if (on) androidx.compose.ui.graphics.Color(0xFF1F9F4E) else androidx.compose.ui.graphics.Color(0xFF7A8090),
            modifier = Modifier.size(22.dp)
        )
        androidx.compose.material3.Text(
            "Timer",
            color = androidx.compose.ui.graphics.Color(0xFF2A1B5E),
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge
        )
        // the switch: track + knob
        Box(
            Modifier
                .width(44.dp).height(24.dp)
                .background(accent, androidx.compose.foundation.shape.CircleShape)
                .padding(3.dp),
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(Modifier.size(18.dp).background(androidx.compose.ui.graphics.Color.White, androidx.compose.foundation.shape.CircleShape))
        }
        androidx.compose.material3.Text(
            if (on) "ON" else "OFF",
            color = if (on) androidx.compose.ui.graphics.Color(0xFF1F9F4E) else androidx.compose.ui.graphics.Color(0xFF7A8090),
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(end = 4.dp)
        )
    }
}

/** The icon, "Question n / N" and a progress bar above the content. Upright they stack and centre; in landscape they share one
 *  compact line so the prompt, answers and explanation keep their room. Same as iOS QuizHero. Used by the sparse quiz pages (the grammar drills, Which Sentence Sounds Right). */
@Composable
fun QuizHero(emoji: String, index: Int, total: Int, portrait: Boolean, modifier: Modifier = Modifier) {
    val accent = Color(0xFF7C5CE0)
    val shown = index + 1
    val progress by animateFloatAsState(
        targetValue = (shown.coerceAtMost(total).toFloat() / total.coerceAtLeast(1)),
        label = "drillProgress"
    )
    val badgeSize = if (portrait) 84.dp else 46.dp
    val barWidth = if (portrait) 220.dp else 200.dp
    val barHeight = if (portrait) 10.dp else 8.dp
    val label = "Question ${shown.coerceAtMost(total)} / $total"

    @Composable
    fun Badge() = Box(
        modifier = Modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.15f))
            .border(if (portrait) 3.dp else 2.dp, accent.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) { Text(text = emoji, fontSize = if (portrait) 44.sp else 24.sp) }

    @Composable
    fun Label() = Text(
        text = label,
        style = (if (portrait) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium).scaled().baloo(),
        color = Color(0xFF2A1B6B)
    )

    @Composable
    fun Bar() = Box(
        modifier = Modifier.width(barWidth).height(barHeight).clip(CircleShape).background(accent.copy(alpha = 0.18f))
    ) {
        Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(accent, CircleShape))
    }

    if (portrait) {
        Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Badge(); Label(); Bar()
        }
    } else {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Badge()
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) { Label(); Bar() }
        }
    }
}
