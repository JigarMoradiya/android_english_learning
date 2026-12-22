package com.example.myapplication.main.common

import com.example.myapplication.main.common.sheets.AdaptiveRow
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens32
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.delay

// Shared playable pieces for the phonics practice games, in the same candy look as the Listen screen:
// a picture card you can tap to hear the word, a word with a blank slot, and big candy answer tiles.
// Same as iOS PhonicsPlayKit.

/** One colour per answer tile, same palette as Listen's sound tiles. */
val PhonicsPlayPalette = listOf(Color(0xFFFF6F91), Color(0xFF2FA3E6), Color(0xFF3CCF6E), Color(0xFFFFB020), Color(0xFF9C6BFF), Color(0xFFFF8A3D))

internal fun darker(c: Color, f: Float = 0.12f) = lerp(c, Color.Black, f)
internal fun lipOf(c: Color) = lerp(c, Color.White, 0.1f)

/** The quieter look (Short Vowels only for now): white cards, soft lips and tinted letters instead of candy blocks. */
internal val LocalCalmLook = androidx.compose.runtime.staticCompositionLocalOf { false }
internal val CalmLip = Color.Black.copy(alpha = 0.08f)
internal val CalmEdge = Color(0xFFD5E3DA)

/** A springy press: squishes a little under the finger and pops back. */
@Composable
internal fun Modifier.phonicsPressBounce(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.94f else 1f, spring(dampingRatio = 0.5f, stiffness = 900f), label = "press")
    return this
        .graphicsLayer { scaleX = s; scaleY = s }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

/**
 * "Pick the missing bit" game: a picture, the word with a blank slot, and big answer tiles.
 * The slot fills with the tapped answer (green when right, coral when wrong); answers stay bright.
 */
@Composable
fun PhonicsPickGame(
    title: String,
    accent: Color,
    backdropTop: Color,
    backdropBottom: Color,
    index: Int,
    total: Int,
    score: Int,
    prompt: String,
    options: List<String>,
    correct: String,
    selected: String?,
    isCorrect: Boolean?,
    shake: Boolean,
    onPick: (String) -> Unit,
    onHear: () -> Unit,
    onBack: () -> Unit,
    imageName: String? = null,
    /** an emoji shown big on the picture card when there is no picture asset */
    emoji: String? = null,
    lead: String = "",
    tail: String = "",
    /** false drops the picture card (whole-word spelling games): the word card and tiles use the full width */
    showPicture: Boolean = true,
    /** size of the word and the answer in the slot; smaller for spelling games with long words */
    wordSize: Int = 62,
    optionSize: Int = 44,
    calm: Boolean = false
) {
    androidx.compose.runtime.CompositionLocalProvider(LocalCalmLook provides calm) {
    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = backdropTop, bottom = backdropBottom)

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
                .padding(bottom = Dimens16)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = if (isPortraitNow()) Alignment.CenterVertically else Alignment.Top) {
                BackButtonWithText(title = title.removeSuffix(" Practice"), expandWidth = false, modifier = Modifier.weight(1f, fill = false), onBackClick = onBack)
                PhonicsStatPill("🧩", "${index + 1} / $total", "⭐ $score", accent)
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = if (isPortraitNow()) androidx.compose.ui.BiasAlignment(0f, -0.12f) else Alignment.Center) {
                // the stage is ~270dp tall at full size (landscape); upright it is stacked, so it is ~520dp tall
                // and ~520dp wide. Shrink it on short or narrow phones so nothing is cut off.
                val portrait = maxHeight > maxWidth
                val fit = if (portrait) minOf(maxHeight / 540.dp, maxWidth / 520.dp).coerceIn(0.5f, 1f)
                          else (maxHeight / 280.dp).coerceIn(0.55f, 1f)
                AnimatedContent(
                    targetState = index,
                    modifier = Modifier.fillMaxWidth(),
                    transitionSpec = {
                        (slideInHorizontally(spring(dampingRatio = 0.75f, stiffness = 250f)) { it } + fadeIn(spring())).togetherWith(fadeOut(spring()))
                    },
                    label = "stage"
                ) { _ ->
                    if (portrait) Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens16),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp * fit)   // free height is shared between the cards, not left as one empty band
                    ) {
                        if (showPicture) PictureCard(imageName, emoji, accent, fit, onHear)
                        WordCard(lead, tail, prompt, accent, selected, isCorrect, shake, fit, wordSize)
                        OptionRow(options, correct, selected, fit, optionSize, onPick, stack = !showPicture)
                    } else Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens32),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showPicture) PictureCard(imageName, emoji, accent, fit, onHear)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(18.dp * fit)
                        ) {
                            WordCard(lead, tail, prompt, accent, selected, isCorrect, shake, fit, wordSize)
                            OptionRow(options, correct, selected, fit, optionSize, onPick)
                        }
                    }
                }
            }
        }

        // a new key per question drops any confetti / badge at once
        key(index) {
            PlayReactionLayer(isCorrect = isCorrect, token = "$index-$selected-$isCorrect", badgeTop = 14.dp)
        }
        VolumeNudge()
    }
    }
}

/** The picture (or a sound orb): tap it to hear the whole word. */
@Composable
private fun PictureCard(imageName: String?, emoji: String?, accent: Color, fit: Float, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val calm = LocalCalmLook.current
    val imgId = remember(imageName) { if (imageName == null) 0 else ctx.resources.getIdentifier(PhonicsStandIn.drawableName(imageName), "drawable", ctx.packageName) }
    val hasPicture = imageName != null && (imgId != 0 || PhonicsStandIn.has(imageName))
    Box(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .playBob(4.dp, 3400)
            .phonicsPressBounce(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(170.dp * fit)
                .contactShadow()
                .drawBehind { drawRoundRect(if (calm) CalmLip else lipOf(accent), Offset(0f, (if (calm) 4.dp else 7.dp).toPx()), size, CornerRadius(28.dp.toPx())) }
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            when {
                emoji != null -> Text(emoji, fontSize = (84 * fit).sp)
                hasPicture && imgId != 0 -> Image(painterResource(imgId), null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(14.dp))
                hasPicture -> Text(PhonicsStandIn.of(imageName!!), fontSize = (84 * fit).sp)
                else -> Box(Modifier.size(84.dp * fit).background(Brush.verticalGradient(listOf(accent, darker(accent, 0.2f))), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(40.dp * fit))
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(10.dp, 10.dp)
                .size(38.dp)
                .background(accent, CircleShape)
                .border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
    }
}

// ── The word with its blank ───────────────────────────────────────────────────

@Composable
private fun WordCard(lead: String, tail: String, prompt: String, accent: Color, selected: String?, isCorrect: Boolean?, shake: Boolean, fit: Float, wordSize: Int) {
    val calm = LocalCalmLook.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp * fit),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .contactShadow()
            .drawBehind { drawRoundRect(if (calm) CalmLip else lipOf(accent), Offset(0f, (if (calm) 4.dp else 7.dp).toPx()), size, CornerRadius(28.dp.toPx())) }
            .clip(RoundedCornerShape(28.dp))
            .background(if (calm) Color.White else wallFace(Color.White.copy(alpha = 0.92f)))
            .padding(horizontal = 24.dp, vertical = 16.dp * fit)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (lead.isNotEmpty()) WordText(lead, fit, wordSize)
            Slot(selected, isCorrect, shake, fit, wordSize)
            if (tail.isNotEmpty()) WordText(tail, fit, wordSize)
        }
        Text(
            prompt,
            style = MaterialTheme.typography.labelLarge.scaled().baloo(),
            color = Color(0xFF6B7A8C),
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun WordText(s: String, fit: Float, wordSize: Int) {
    Text(s, style = MaterialTheme.typography.displaySmall.baloo(), fontSize = (wordSize * fit).sp, color = PlayPalette.Ink, maxLines = 1)
}

@Composable
private fun Slot(selected: String?, isCorrect: Boolean?, shake: Boolean, fit: Float, wordSize: Int) {
    val answered = selected != null
    val fill = when (isCorrect) { true -> Color(0xFF3CCF6E); false -> Color(0xFFFF6B5E); null -> Color(0xFFF1EEF9) }
    val lip = when (isCorrect) { true -> Color(0xFF2E9E5B); false -> Color(0xFFD84A3F); null -> Color(0xFFD9D3EC) }

    // a wrong answer wiggles side to side
    val wiggle = remember { Animatable(0f) }
    LaunchedEffect(shake) {
        if (shake) {
            for (dx in listOf(7f, -7f, 5f, -5f, 0f)) { wiggle.animateTo(dx, spring(stiffness = 900f)); delay(30) }
        } else wiggle.snapTo(0f)
    }

    val shape = RoundedCornerShape(22.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(bottom = 6.dp)
            .graphicsLayer { translationX = wiggle.value.dp.toPx() }
            .widthIn(min = 84.dp * fit)
            .heightIn(min = 84.dp * fit)
            .drawBehind { drawRoundRect(lip, Offset(0f, 6.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
            .clip(shape)
            .background(fill)
            .then(if (answered) Modifier else Modifier.drawBehind {
                drawRoundRect(Color(0xFFB9B2D3), cornerRadius = CornerRadius(22.dp.toPx()), style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 16f))))
            })
            .padding(horizontal = 16.dp)
    ) {
        Text(
            selected ?: "?",
            style = MaterialTheme.typography.displaySmall.baloo(),
            fontSize = (wordSize * fit).sp,
            color = if (answered) Color.White else Color(0xFFB9B2D3),
            maxLines = 1
        )
    }
}

// ── Answer tiles ──────────────────────────────────────────────────────────────

@Composable
private fun OptionRow(options: List<String>, correct: String, selected: String?, fit: Float, optionSize: Int, onPick: (String) -> Unit, stack: Boolean = false) {
    if (isPortraitNow() && options.size >= 4 && stack) {
        // no picture on the page (whole-word spelling games): the four answers stack full width, so the page isn't empty
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            options.forEachIndexed { i, option ->
                OptionTile(option, PhonicsPlayPalette[i % PhonicsPlayPalette.size], correct, selected, fit, optionSize, onPick, Modifier.fillMaxWidth())
            }
        }
        return
    }
    if (isPortraitNow() && options.size >= 4) {
        // upright, four choices sit two by two so each word has room (a row of four squeezes and clips them)
        androidx.compose.foundation.layout.FlowRow(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEachIndexed { i, option ->
                OptionTile(option, PhonicsPlayPalette[i % PhonicsPlayPalette.size], correct, selected, fit, optionSize, onPick, Modifier.weight(1f))
            }
        }
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        options.forEachIndexed { i, option ->
            OptionTile(option, PhonicsPlayPalette[i % PhonicsPlayPalette.size], correct, selected, fit, optionSize, onPick, Modifier.weight(1f))
        }
    }
}

@Composable
private fun OptionTile(option: String, tint: Color, correct: String, selected: String?, fit: Float, optionSize: Int, onPick: (String) -> Unit, modifier: Modifier) {
    val answered = selected != null
    val isPicked = selected == option
    val isRight = option == correct
    val showGreen = answered && isRight
    val showCoral = answered && isPicked && !isRight
    val calm = LocalCalmLook.current
    val lip = if (showGreen) Color(0xFF2E9E5B) else if (showCoral) Color(0xFFD84A3F) else if (calm) CalmEdge else lipOf(tint)
    val face = when {
        showGreen -> Brush.verticalGradient(listOf(Color(0xFF57DD8B), Color(0xFF3CCF6E)))
        showCoral -> Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFFF6B5E)))
        calm -> lerp(Color.White, tint, 0.14f).let { Brush.verticalGradient(listOf(it, it)) }
        else -> wallFaceBrush(Brush.verticalGradient(listOf(Color.White, Color.White)))
    }
    val scale by animateFloatAsState(if (showGreen) 1.05f else 1f, spring(0.6f, 600f), label = "tileScale")

    Box(modifier = modifier.padding(bottom = 6.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .graphicsLayer { scaleX = scale; scaleY = scale }
                // answered tiles stay bright, they just stop taking taps
                .phonicsPressBounce(enabled = !answered) { onPick(option) }
                .fillMaxWidth()
                .height((if (isPortraitNow()) 66.dp else 82.dp) * fit)
                .drawBehind { drawRoundRect(lip, Offset(0f, 6.dp.toPx()), size, CornerRadius(24.dp.toPx())) }
                .clip(RoundedCornerShape(24.dp))
                .background(face)
        ) {
            // Long words (flower, because) shrink until they fit the tile instead of being clipped
            var fontPx by remember(option, optionSize, fit) { mutableStateOf(optionSize * fit) }
            Text(
                option,
                style = MaterialTheme.typography.displaySmall.baloo(),
                fontSize = fontPx.sp,
                color = if (showGreen || showCoral) Color.White else darker(tint),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 10.dp),
                onTextLayout = { if (it.didOverflowWidth && fontPx > 12f) fontPx *= 0.9f }
            )
        }
        if (showGreen || showCoral) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).offset(8.dp, (-8).dp).size(26.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (showGreen) Icons.Filled.Check else Icons.Filled.Close, null,
                    tint = if (showGreen) Color(0xFF2E9E5B) else Color(0xFFD84A3F), modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ── Finished ──────────────────────────────────────────────────────────────────

/** End-of-round card: mascot, a line of praise, stars, and a Play Again candy button. */
@Composable
fun PhonicsFinishedCard(
    title: String,
    score: Int,
    total: Int,
    accent: Color,
    backdropTop: Color,
    backdropBottom: Color,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    val good = score * 2 >= total
    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = backdropTop, bottom = backdropBottom)
        Box(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).fillMaxSize()) {
            BackButtonWithText(title = title, expandWidth = false, onBackClick = onBack)
            AdaptiveRow(
                portrait = isPortraitNow(),
                spacing = 18.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .contactShadow()
                    .drawBehind { drawRoundRect(lipOf(accent), Offset(0f, 8.dp.toPx()), size, CornerRadius(32.dp.toPx())) }
                    .clip(RoundedCornerShape(32.dp))
                    .background(wallFace())
                    .padding(horizontal = 40.dp, vertical = 24.dp)
            ) { _ ->
                Image(painterResource(R.drawable._mascot_), null, contentScale = ContentScale.Fit, modifier = Modifier.height(150.dp).playBob())
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (good) "Well done! 🎉" else "Good try! 💪", style = MaterialTheme.typography.headlineMedium.scaled().baloo(), color = PlayPalette.Ink)
                    Text("You got $score out of $total", style = MaterialTheme.typography.titleMedium.scaled().baloo(), color = Color(0xFF6B7A8C))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) { i ->
                            val on = score.toFloat() / maxOf(1, total) * 3 > i + 0.4f
                            Text("★", fontSize = 30.sp, color = if (on) Color(0xFFFFC93C) else Color(0xFFE3E0EE))
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .padding(bottom = 5.dp)
                            .phonicsPressBounce(onClick = onRetry)
                            .drawBehind { drawRoundRect(darker(accent, 0.25f), Offset(0f, 5.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                            .background(Brush.verticalGradient(listOf(accent, darker(accent, 0.2f))), RoundedCornerShape(50))
                            .padding(horizontal = 32.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Text("Play Again", style = MaterialTheme.typography.titleLarge.scaled().baloo(), color = Color.White)
                    }
                }
            }
        }
    }
}

/** Splits a word around the first occurrence of [part]: "coin" around "oi" -> ("c", "n"). Falls back to the whole word. */
fun phonicsSplit(word: String, part: String): Pair<String, String> {
    val i = word.indexOf(part)
    return if (i < 0) word to "" else word.substring(0, i) to word.substring(i + part.length)
}

/** "-ing" -> "ing" for the little equations in the spelling games. */
fun phonicsNoDash(s: String): String = s.replace("-", "")


/** "Tap the silent letter" game: the word as big candy letter tiles, tap the one you do not hear. Same as iOS. */
@Composable
fun PhonicsTapLetterGame(
    title: String,
    accent: Color,
    backdropTop: Color,
    backdropBottom: Color,
    index: Int,
    total: Int,
    score: Int,
    word: String,
    silentIndex: Int,
    selectedIndex: Int?,
    isCorrect: Boolean?,
    shakeIndex: Int?,
    prompt: String,
    onTap: (Int) -> Unit,
    onHear: () -> Unit,
    onBack: () -> Unit
) {
    val answered = selectedIndex != null
    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = backdropTop, bottom = backdropBottom)
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
                .padding(bottom = Dimens16)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = if (isPortraitNow()) Alignment.CenterVertically else Alignment.Top) {
                BackButtonWithText(title = title.removeSuffix(" Practice"), expandWidth = false, modifier = Modifier.weight(1f, fill = false), onBackClick = onBack)
                PhonicsStatPill("👻", "${index + 1} / $total", "⭐ $score", accent)
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = if (isPortraitNow()) androidx.compose.ui.BiasAlignment(0f, -0.12f) else Alignment.Center) {
                val portrait = maxHeight > maxWidth
                val fit = if (portrait) minOf(maxHeight / 460.dp, maxWidth / 480.dp).coerceIn(0.5f, 1f)
                          else (maxHeight / 250.dp).coerceIn(0.55f, 1f)
                AnimatedContent(
                    targetState = index,
                    modifier = Modifier.fillMaxWidth(),
                    transitionSpec = {
                        (slideInHorizontally(spring(dampingRatio = 0.75f, stiffness = 250f)) { it } + fadeIn(spring())).togetherWith(fadeOut(spring()))
                    },
                    label = "stage"
                ) { _ ->
                    val wordPanel: @Composable (Modifier) -> Unit = { cardModifier ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp * fit),
                            modifier = Modifier
                                .then(cardModifier)
                                .padding(bottom = 8.dp)
                                .contactShadow()
                                .drawBehind { drawRoundRect(lipOf(accent), Offset(0f, 7.dp.toPx()), size, CornerRadius(28.dp.toPx())) }
                                .clip(RoundedCornerShape(28.dp))
                                .background(wallFace(Color.White.copy(alpha = 0.92f)))
                                .padding(horizontal = 24.dp, vertical = 18.dp * fit)
                        ) {
                            BoxWithConstraints(Modifier.fillMaxWidth().height(110.dp * fit), contentAlignment = Alignment.Center) {
                                val n = maxOf(1, word.length)
                                val gap = 10.dp
                                val size = minOf(86.dp * fit, (maxWidth - gap * (n - 1)) / n)
                                Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                                    word.forEachIndexed { i, ch ->
                                        LetterTile(ch.toString(), i, size, silentIndex, selectedIndex, shakeIndex == i, onTap)
                                    }
                                }
                            }
                            Text(
                                if (answered) (if (isCorrect == true) "Yes, that letter is silent!" else "The silent letter is highlighted") else prompt,
                                style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                                color = if (answered && isCorrect == true) Color(0xFF2E9E5B) else Color(0xFF6B7A8C),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                    if (portrait) Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens16),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp * fit)
                    ) {
                        PictureCard(null, null, accent, fit, onHear)
                        wordPanel(Modifier.fillMaxWidth())
                    } else Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens32),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PictureCard(null, null, accent, fit, onHear)
                        wordPanel(Modifier.weight(1f))
                    }
                }
            }
        }
        key(index) {
            PlayReactionLayer(isCorrect = isCorrect, token = "$index-$selectedIndex-$isCorrect", badgeTop = 14.dp)
        }
    }
}

@Composable
private fun LetterTile(ch: String, i: Int, size: Dp, silentIndex: Int, selectedIndex: Int?, shake: Boolean, onTap: (Int) -> Unit) {
    val answered = selectedIndex != null
    val tint = PhonicsPlayPalette[i % PhonicsPlayPalette.size]
    val showGreen = answered && i == silentIndex
    val showCoral = answered && selectedIndex == i && i != silentIndex
    val lip = if (showGreen) Color(0xFF2E9E5B) else if (showCoral) Color(0xFFD84A3F) else lipOf(tint)
    val face = when {
        showGreen -> Brush.verticalGradient(listOf(Color(0xFF57DD8B), Color(0xFF3CCF6E)))
        showCoral -> Brush.verticalGradient(listOf(Color(0xFFFF8A80), Color(0xFFFF6B5E)))
        else -> wallFaceBrush(Brush.verticalGradient(listOf(Color.White, Color.White)))
    }
    val wiggle = remember { Animatable(0f) }
    LaunchedEffect(shake) {
        if (shake) {
            for (dx in listOf(7f, -7f, 5f, -5f, 0f)) { wiggle.animateTo(dx, spring(stiffness = 900f)); delay(30) }
        } else wiggle.snapTo(0f)
    }
    val corner = size * 0.26f
    Box(modifier = Modifier.padding(bottom = 6.dp).graphicsLayer { translationX = wiggle.value.dp.toPx() }) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                // answered tiles stay bright, they just stop taking taps
                .phonicsPressBounce(enabled = !answered) { onTap(i) }
                .size(size, size * 1.12f)
                .drawBehind { drawRoundRect(lip, Offset(0f, 6.dp.toPx()), this.size, CornerRadius(corner.toPx())) }
                .clip(RoundedCornerShape(corner))
                .background(face)
        ) {
            Text(
                ch,
                style = MaterialTheme.typography.displaySmall.baloo(),
                fontSize = (size.value * 0.66f).sp,
                color = if (showGreen || showCoral) Color.White else darker(tint)
            )
        }
        if (showGreen) Text("👻", fontSize = 20.sp, modifier = Modifier.align(Alignment.TopEnd).offset(8.dp, (-12).dp))
    }
}


/**
 * The little counters at the top right of a phonics screen ("🧩 3 / 10" and "⭐ 2").
 * Landscape keeps the one white card it always had. Upright it becomes two small chips that sit level with the
 * back button and take their colour from the wall, so the corner no longer looks like a pasted-on label.
 */
@Composable
fun PhonicsStatPill(emoji: String, progress: String, star: String, accent: Color) {
    if (!isPortraitNow()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(top = Dimens16, end = Dimens16)
                .flashCard(accent, corner = 20.dp, lipSize = 4.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(emoji, style = MaterialTheme.typography.labelLarge)
            Text(progress, style = MaterialTheme.typography.labelLarge.scaled().baloo(), color = PlayPalette.Ink)
            Text(star, style = MaterialTheme.typography.labelLarge.scaled().baloo(), color = Color(0xFFC77700))
        }
        return
    }
    @Composable
    fun Chip(content: @Composable () -> Unit) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .padding(bottom = 3.dp)
                .drawBehind { drawRoundRect(lerp(WallTint.bottom, Color.Black, 0.2f), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                .background(wallFace(mix = 0.7f), RoundedCornerShape(50))
                .padding(horizontal = 11.dp, vertical = 6.dp)
        ) { content() }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 8.dp, end = 12.dp)
    ) {
        Chip {
            Text(emoji, style = MaterialTheme.typography.labelMedium)
            Text(progress, style = MaterialTheme.typography.labelMedium.scaled().baloo(), color = PlayPalette.Ink)
        }
        Chip { Text(star, style = MaterialTheme.typography.labelMedium.scaled().baloo(), color = Color(0xFFC77700)) }
    }
}
