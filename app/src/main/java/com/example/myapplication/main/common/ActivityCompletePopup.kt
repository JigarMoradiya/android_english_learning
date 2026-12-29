package com.example.myapplication.main.common

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.CircleShape
import com.example.myapplication.data.rewards.StickerBook
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.animations.ConfettiRainEffect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.myapplication.R
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo

@Composable
fun ActivityCompletePopup(
    stars: Int,
    score: Int,
    total: Int,
    scoreLabel: String,
    feedbackTextRes: Int,
    feedbackSubTextRes: Int? = null,
    onNext: (() -> Unit)? = null,
    nextLabel: String = "Continue",
    dismissLabel: String = "Close",
    dismissType: ButtonType = ButtonType.RED,
    accent: Color = PlayPalette.Purple,
    accentLight: Color = Color(0xFF8E74F7),
    accentDark: Color = PlayPalette.PurpleDark,
    emoji: String = "🏆",
    onClose: () -> Unit
) = ActivityCompletePopup(
    stars = stars, score = score, total = total, scoreLabel = scoreLabel,
    feedbackText = stringResource(feedbackTextRes),
    feedbackSubText = if (feedbackSubTextRes != null) stringResource(feedbackSubTextRes) else "",
    onNext = onNext,
    nextLabel = nextLabel,
    dismissLabel = dismissLabel,
    dismissType = dismissType,
    accent = accent, accentLight = accentLight, accentDark = accentDark, emoji = emoji,
    onClose = onClose
)

/**
 * One "remember the rule" line for a word the kid missed — shown on the
 * completion popup. `rule` uses **markers** for bold + tinted keywords.
 */
data class ActivityRecapItem(val word: String, val rule: String)

@Composable
fun ActivityCompletePopup(
    stars: Int,
    score: Int,
    total: Int,
    scoreLabel: String,
    feedbackText: String,
    feedbackSubText: String = "",
    onNext: (() -> Unit)? = null,
    nextLabel: String = "Continue",
    dismissLabel: String = "Close",
    dismissType: ButtonType = ButtonType.RED,
    recapItems: List<ActivityRecapItem> = emptyList(),
    onRecapWordTap: ((String) -> Unit)? = null,
    // A game can tint the result card in its own colour and swap the trophy (Speed Round: orange stopwatch)
    accent: Color = PlayPalette.Purple,
    accentLight: Color = Color(0xFF8E74F7),
    accentDark: Color = PlayPalette.PurpleDark,
    emoji: String = "🏆",
    // the two buttons' icons; a story says "Play again" with a replay arrow and "Done" with a tick
    nextIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowForward,
    nextIconStart: Boolean = false,
    dismissIcon: ImageVector = Icons.Filled.Close,
    onClose: () -> Unit
) {
    val cardWidth = LocalConfiguration.current.screenWidthDp * (if (isPortraitNow()) 0.88f else 0.6f)
    val isPreview = LocalInspectionMode.current

    // Card spring-in
    var cardVisible by remember { mutableStateOf(isPreview) }
    val cardScale by animateFloatAsState(
        targetValue = if (cardVisible) 1f else 0.7f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "card_scale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (cardVisible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "card_alpha"
    )

    // Stars staggered spring pop-in — in preview start fully revealed
    val starRevealed = remember { mutableStateListOf(isPreview, isPreview, isPreview) }
    val star0Scale by animateFloatAsState(
        targetValue = if (starRevealed[0]) 1f else 0.1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "star0"
    )
    val star1Scale by animateFloatAsState(
        targetValue = if (starRevealed[1]) 1f else 0.1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "star1"
    )
    val star2Scale by animateFloatAsState(
        targetValue = if (starRevealed[2]) 1f else 0.1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "star2"
    )
    val starScales = listOf(star0Scale, star1Scale, star2Scale)

    // Celebration (confetti / balloons / mascot jump) and the clap come ONLY with 3 stars, in every activity
    val isGoodResult = stars >= 3

    LaunchedEffect(Unit) {
        cardVisible = true
        if (isGoodResult && !isPreview) AudioPlayerManager.playSoundClap()
        delay(400)
        for (i in 0..2) {
            starRevealed[i] = true
            delay(180)
        }
    }

    // Every 3rd great scored round (3 stars) earns a sticker for the sticker book (shown in the header);
    // ordinary rounds and learning screens do not count, so stickers stay special. Until then the popup
    // shows how many great rounds are done.
    val context = LocalContext.current
    var newSticker by remember { mutableStateOf<StickerBook.Sticker?>(null) }
    var greatRounds by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        if (!isPreview && stars >= 3 && total > 0) {
            val reward = StickerBook.recordGreatRound(context)
            newSticker = reward.sticker
            greatRounds = if (reward.sticker == null) reward.progress else null
        }
    }

    // Mascot pops in after the card: jumps for joy on a good result, sways otherwise.
    val mascotIn = remember { Animatable(if (isPreview) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (isPreview) return@LaunchedEffect
        delay(350)
        mascotIn.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow))
    }
    val idle = rememberInfiniteTransition(label = "popupIdle")
    val mascotBeat by idle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (isGoodResult) 650 else 1400), RepeatMode.Reverse),
        label = "mascotBeat"
    )
    val raysTurn by idle.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "rays"
    )
    val cardShape = RoundedCornerShape(Dimens24)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PlayPalette.Ink.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        val upRight = isPortraitNow()
        var cardBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
        Box(Modifier.onGloballyPositioned { cardBounds = it.boundsInRoot() }) {
        // Card: cream face, gold border and a cream lip underneath (prototype card)
        Column(
            modifier = Modifier
                .width(cardWidth.dp)
                // keep 16dp clear above and below (plus the 6dp lip): the body scrolls and the buttons stay in view
                .heightIn(max = (LocalConfiguration.current.screenHeightDp - 40).dp)
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                    alpha = cardAlpha
                }
                .shadow(Dimens24, cardShape, ambientColor = PlayPalette.Ink.copy(alpha = 0.3f))
                .drawBehind {
                    translate(top = 6.dp.toPx()) {
                        drawOutline(cardShape.createOutline(size, layoutDirection, this), Color(0xFFF6E3C4))
                    }
                }
                .clip(cardShape)
                .background(PlayPalette.Cream)
                .border(4.dp, Color(0xFFFFD36B), cardShape)
        ) {
            // ── Header: purple + slowly turning sun rays + bobbing trophy ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds() // keep the scaled-up rays inside the header
                    .background(Brush.verticalGradient(listOf(accentLight, accent)))
                    .padding(vertical = Dimens16),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer { rotationZ = raysTurn; scaleX = 2.2f; scaleY = 2.2f }
                ) {
                    val r = size.maxDimension
                    for (k in 0 until 12) {
                        rotate(k * 30f) {
                            drawPath(
                                Path().apply {
                                    moveTo(center.x, center.y)
                                    lineTo(center.x + r, center.y - r * 0.13f)
                                    lineTo(center.x + r, center.y + r * 0.13f)
                                    close()
                                },
                                Color.White.copy(alpha = 0.10f)
                            )
                        }
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens6)
                ) {
                    val sticker = newSticker
                    if (sticker != null) {
                        NewStickerBadge(sticker, bobDp = { -mascotBeat * 4f })
                    } else {
                        Text(
                            emoji,
                            style = MaterialTheme.typography.displayLarge.scaled(),
                            modifier = Modifier.graphicsLayer { translationY = -mascotBeat * 4.dp.toPx() }
                        )
                    }
                    Text(
                        text = feedbackText,
                        style = MaterialTheme.typography.titleLarge.scaled().copy(
                            shadow = Shadow(accentDark, Offset(0f, 4f), 0f)
                        ).baloo(),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = Dimens12)
                    )
                }
            }

            // ── Content ───────────────────────────────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(Dimens16)
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
              ) {
                // Stars and score. With a recap they share one row so the Remember list gets the height.
                val compact = recapItems.isNotEmpty()
                val starsContent: @Composable () -> Unit = {
                    Row(horizontalArrangement = Arrangement.spacedBy(if (compact) Dimens8 else Dimens16)) {
                        for (i in 0..2) {
                            PlayStar(
                                filled = i < stars,
                                modifier = Modifier
                                    .size((if (compact) 34.dp else 46.dp).scaled())
                                    .graphicsLayer {
                                        scaleX = starScales[i]
                                        scaleY = starScales[i]
                                        alpha = starScales[i].coerceIn(0f, 1f)
                                        rotationZ = (1f - starScales[i]) * -40f
                                    }
                            )
                        }
                    }
                }
                val scoreContent: @Composable () -> Unit = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens6)
                    ) {
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.displayMedium.scaled().baloo(),
                            color = accent
                        )
                        Text(
                            text = "/ $total",
                            style = MaterialTheme.typography.headlineMedium.scaled().baloo(),
                            color = PlayPalette.Ink.copy(alpha = 0.45f)
                        )
                        Text(
                            text = scoreLabel,
                            style = MaterialTheme.typography.bodyMedium.scaled().baloo(FontWeight.Medium),
                            color = PlayPalette.Ink.copy(alpha = 0.6f)
                        )
                    }
                }
                if (compact) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens20)
                    ) {
                        starsContent()
                        if (total > 0) scoreContent()
                    }
                } else {
                    starsContent()
                    if (total > 0) scoreContent()
                }

                // Subtitle
                val subtitle = feedbackSubText
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.scaled(),
                        fontWeight = FontWeight.Medium,
                        color = PlayPalette.Ink.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }

                // Progress towards the next sticker
                greatRounds?.let { n ->
                    Text(
                        text = "⭐ $n of ${StickerBook.GREAT_ROUNDS_PER_STICKER} great rounds for a new sticker",
                        style = MaterialTheme.typography.bodyMedium.scaled(),
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        textAlign = TextAlign.Center
                    )
                }

                // Rule recap for missed words
                if (recapItems.isNotEmpty()) {
                    RecapSection(items = recapItems, onWordTap = onRecapWordTap)
                }
              }

                // Buttons (outside the scrolling body so they are always visible)
                Spacer(modifier = Modifier.height(Dimens2))
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens16)) {
                    KidsActionButton(
                        text = dismissLabel,
                        icon = if (onNext != null) dismissIcon else null,
                        type = dismissType,
                        isSmall = true,
                        onClick = onClose
                    )
                    if (onNext != null) {
                        KidsActionButton(
                            text = nextLabel,
                            icon = nextIcon,
                            type = ButtonType.GREEN,
                            isSmall = true,
                            isIconStart = nextIconStart,
                            onClick = onNext
                        )
                    }
                }
            }
        }

        // Mascot peeking from the card's bottom-left corner (landscape); upright the card fills the width, so it
        // peeks over the card's top-left corner instead, fully on screen
        val upright = isPortraitNow()
        Image(
            painter = painterResource(R.drawable._mascot_),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(if (upright) Alignment.TopStart else Alignment.BottomStart)
                .height(110.dp.scaled())
                .graphicsLayer {
                    translationX = if (upright) 22.dp.toPx() else -70.dp.toPx()
                    translationY = (if (upright) -72.dp.toPx() else 8.dp.toPx()) - (if (isGoodResult) mascotBeat * 16.dp.toPx() else 0f)
                    rotationZ = if (isGoodResult) 0f else (mascotBeat - 0.5f) * 10f
                    scaleX = mascotIn.value
                    scaleY = mascotIn.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
        )
        }

        // Upright: balloons float up in front of the card
        if (upRight && !isPreview && isGoodResult) CelebrationBalloons()
        // Upright: stars and confetti burst out of the trophy; landscape keeps the confetti rain
        if (!isPreview && isGoodResult) {
            if (upRight) {
                if (cardBounds != androidx.compose.ui.geometry.Rect.Zero)
                    CelebrationBurst(Offset(cardBounds.center.x, cardBounds.top + with(androidx.compose.ui.platform.LocalDensity.current) { 44.dp.toPx() }))
            } else ConfettiRainEffect()
        }
    }
}

/** The sticker just won: white disc with a gold ring and a "New sticker!" tag. */
@Composable
private fun NewStickerBadge(sticker: StickerBook.Sticker, bobDp: () -> Float) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(sticker) {
        delay(250)
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
    }
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.graphicsLayer {
            translationY = bobDp().dp.toPx()
            scaleX = pop.value
            scaleY = pop.value
            rotationZ = (1f - pop.value) * 30f
        }
    ) {
        Image(
            painter = painterResource(sticker.image),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .size(64.dp.scaled())
                .shadow(6.dp, CircleShape)
                .background(Color.White, CircleShape)
                .border(4.dp, PlayPalette.Sun, CircleShape)
                .padding(8.dp)
        )
        Text(
            text = "New sticker!",
            style = MaterialTheme.typography.labelSmall.scaled().baloo(),
            color = Color.White,
            modifier = Modifier
                .background(PlayPalette.Coral, RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 1.dp)
        )
    }
}

/** Gold five-point star with a darker outline (empty = soft grey), like the prototype. */
@Composable
private fun PlayStar(filled: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val cx = size.width / 2
        val cy = size.height / 2
        val outer = size.minDimension / 2
        val inner = outer * 0.48f
        val path = Path().apply {
            for (k in 0 until 10) {
                val r = if (k % 2 == 0) outer else inner
                val a = Math.toRadians((k * 36 - 90).toDouble())
                val x = cx + r * kotlin.math.cos(a).toFloat()
                val y = cy + r * kotlin.math.sin(a).toFloat() + outer * 0.06f
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        val stroke = Stroke(width = outer * 0.12f, join = StrokeJoin.Round)
        if (filled) {
            drawPath(path, Color(0xFFFFC93C))
            drawPath(path, Color(0xFFB97A00), style = stroke)
        } else {
            drawPath(path, Color(0xFFE6E1EF))
            drawPath(path, Color(0xFFCFC8DE), style = stroke)
        }
    }
}

/** A slim always-visible scroll bar so a child can see there is more to scroll to. */
private fun Modifier.drawScrollbar(state: ScrollState): Modifier = drawWithContent {
    drawContent()
    if (state.maxValue > 0) {
        val w = 4.dp.toPx()
        val x = size.width - w
        drawRoundRect(Color(0xFF5532D2).copy(alpha = 0.05f), Offset(x, 0f), Size(w, size.height), CornerRadius(w / 2))
        val thumbH = (size.height * size.height / (size.height + state.maxValue)).coerceAtLeast(28.dp.toPx())
        val y = (size.height - thumbH) * state.value / state.maxValue
        drawRoundRect(Color(0xFF5532D2).copy(alpha = 0.25f), Offset(x, y), Size(w, thumbH), CornerRadius(w / 2))
    }
}

// ── Rule recap (missed words) ─────────────────────────────────────────────────

@Composable
private fun RecapSection(items: List<ActivityRecapItem>, onWordTap: ((String) -> Unit)?) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimens6),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF5532D2).copy(alpha = 0.07f), RoundedCornerShape(Dimens12))
            .padding(Dimens8)
    ) {
        Text(
            text = "📝 Remember:",
            style = MaterialTheme.typography.labelMedium.scaled(),
            fontWeight = FontWeight.Bold,
            color = Color(0xFF5532D2)
        )
        val recapScroll = rememberScrollState()
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens6),
            modifier = Modifier
                .heightIn(max = 170.dp)
                .drawScrollbar(recapScroll)
                .verticalScroll(recapScroll)
                .padding(end = 10.dp)
        ) {
            items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens6)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(50))
                            .border(1.dp, Color(0xFF5532D2).copy(alpha = 0.35f), RoundedCornerShape(50))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = onWordTap != null
                            ) { onWordTap?.invoke(item.word) }
                            .padding(horizontal = Dimens8, vertical = Dimens2)
                    ) {
                        Text(
                            text = item.word,
                            style = MaterialTheme.typography.labelSmall.scaled(),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5532D2)
                        )
                        Text(text = " 🔊", style = MaterialTheme.typography.labelSmall.scaled())
                    }
                    Text(
                        text = buildAnnotatedString {
                            item.rule.split("**").forEachIndexed { index, part ->
                                if (index % 2 == 1) {
                                    withStyle(SpanStyle(color = Color(0xFF5532D2), fontWeight = FontWeight.Bold)) {
                                        append(part)
                                    }
                                } else {
                                    append(part)
                                }
                            }
                        },
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        color = Color(0xFF546E7A),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ── Previews ──────────────────────────────────────────────────────────────────

@Preview(name = "3 Stars", widthDp = 700, heightDp = 400, showBackground = true)
@Composable
private fun Preview3Stars() {
    ActivityCompletePopup(
        stars = 3,
        score = 10,
        total = 10,
        scoreLabel = "perfect! 🎯",
        feedbackTextRes = com.example.myapplication.R.string.feedbackPhrases_1,
        feedbackSubTextRes = com.example.myapplication.R.string.feedbackMissingLetter_1,
        onNext = {},
        onClose = {}
    )
}

@Preview(name = "2 Stars", widthDp = 700, heightDp = 400, showBackground = true)
@Composable
private fun Preview2Stars() {
    ActivityCompletePopup(
        stars = 2,
        score = 7,
        total = 10,
        scoreLabel = "good job!",
        feedbackTextRes = com.example.myapplication.R.string.feedbackPhrases_2,
        feedbackSubTextRes = com.example.myapplication.R.string.feedbackMissingLetter_1,
        onNext = {},
        onClose = {}
    )
}

@Preview(name = "1 Star", widthDp = 700, heightDp = 400, showBackground = true)
@Composable
private fun Preview1Star() {
    ActivityCompletePopup(
        stars = 1,
        score = 3,
        total = 10,
        scoreLabel = "keep trying!",
        feedbackTextRes = com.example.myapplication.R.string.feedbackPhrases_3,
        feedbackSubTextRes = com.example.myapplication.R.string.feedbackMissingLetter_1,
        onNext = {},
        onClose = {}
    )
}
