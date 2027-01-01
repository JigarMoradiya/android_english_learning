package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame

// Shared pieces for the upright (portrait) arrangement of the grammar screens.
// None of this is used in landscape.

/**
 * The body of an upright screen: one full-width column that spreads its children over the whole height
 * (so a short question never leaves a hole) and scrolls only when the content is taller than the screen.
 * [content] receives the usable width and height so photos and tiles can be sized to fit.
 * Pass `Modifier.weight(1f)` from the parent column.
 */
@Composable
fun GrammarPortraitBody(
    modifier: Modifier = Modifier,
    // extra room under the group; a page with a lot below the picture asks for less, so it does not scroll
    bottomRoom: Dp = 64.dp,
    content: @Composable ColumnScope.(width: Dp, height: Dp) -> Unit
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val w = maxWidth
        val h = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = h)
                .verticalScroll(rememberScrollState())
                // the group is centred a little above the middle (more room below than above), not spread over the screen
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomRoom),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
        ) {
            content(w - 32.dp, h)
        }
    }
}

/** The question picture in its taped frame, [size] wide and high. */
@Composable
fun GrammarPortraitPhoto(resId: Int, size: Dp, tilt: Float = -1.2f) {
    StoryPhotoFrame(modifier = Modifier.size(size), tilt = tilt) {
        Image(
            painter = painterResource(resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Largest picture that still leaves [reserved] for everything else below it. */
fun grammarPhotoFit(width: Dp, height: Dp, reserved: Dp): Dp =
    minOf(width * 0.62f, height - reserved).coerceAtLeast(96.dp)

/**
 * The picture with its instruction [badge]: stacked (picture above the badge) when the screen is tall enough
 * for a decent picture, otherwise side by side so the rest of the screen keeps its room.
 */
@Composable
fun GrammarPortraitPhotoWithBadge(
    resId: Int?,
    width: Dp,
    height: Dp,
    reserved: Dp,
    tilt: Float = -1.2f,
    badge: @Composable () -> Unit
) {
    if (resId == null) {
        badge()
        return
    }
    val stacked = minOf(width * 0.62f, height - reserved - 70.dp)
    if (stacked >= 130.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GrammarPortraitPhoto(resId, stacked, tilt)
            badge()
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GrammarPortraitPhoto(resId, 104.dp, tilt)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { badge() }
        }
    }
}
