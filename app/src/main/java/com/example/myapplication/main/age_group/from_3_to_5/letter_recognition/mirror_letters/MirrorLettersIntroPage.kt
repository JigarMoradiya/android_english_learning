package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.mirror_letters

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.letter.LetterRepository
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager

// One calm animation, nothing else moving on screen: the first letter of the pair slowly flips into the
// second, on whichever axis actually matches how they're related (see MirrorLetterPair.isUpsideDownFlip),
// then a button leads into tracing both letters. Each side of the flip also shows the letter's word and
// picture (b -> Bat, d -> Drum) so kids anchor the letter to something concrete, not just an abstract
// shape. Same as iOS MirrorLettersIntroView.swift.
@Composable
fun MirrorLettersIntroPage(navController: NavController, pair: MirrorLetterPair) {

    val infiniteTransition = rememberInfiniteTransition(label = "flip")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "angle"
    )

    val isPastHalfway = angle >= 90f
    // Standard "card flip" trick: past the 90° edge-on point we show the new letter but counter-rotate it
    // so it always reads correctly, never mirrored.
    val displayLetter = if (isPastHalfway) pair.second else pair.first
    val displayAngle = if (isPastHalfway) angle - 180f else angle

    val displayWord = remember(displayLetter) {
        LetterRepository.all.firstOrNull { it.letter.equals(displayLetter.toString(), ignoreCase = true) }?.mainWord
    }

    val color = pair.accentColor

    // A soft clack each time the card turns over (at the edge-on point, where the letter swaps)
    var firstFrame by remember { mutableStateOf(true) }
    LaunchedEffect(isPastHalfway) {
        if (firstFrame) firstFrame = false else AudioPlayerManager.playThemeSound("room_clack")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenH = maxHeight
        val portrait = isPortraitNow()
        // A lilac wall, so this page is the same family as the picker but not identical
        PlayTableBackdrop(Modifier.fillMaxSize(), top = Color(0xFFF6EEFC), bottom = Color(0xFFE6D7F7), tableTop = if (portrait) 0.80f else 0.70f)

        // Upright the card is taller than wide: the flipping letter on top, its picture and word underneath
        val cardW = if (portrait) (maxWidth * 0.86f).coerceAtMost(380.dp) else (maxWidth * 0.56f).coerceAtMost(460.dp)
        val cardH = if (portrait) (screenH * 0.56f).coerceAtMost(cardW * 1.25f) else (screenH * 0.46f).coerceAtMost(210.dp)
        // No card behind the content: it floats a little above the middle of the screen (never under the prompt)
        val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
        val promptBottom = topInset + (if (portrait) 76.dp else screenH * 0.2f) + 48.dp
        val halfContent = if (portrait) cardH / 2 else cardH * 0.37f
        val centerY = maxOf(screenH * 0.45f, promptBottom + 8.dp + halfContent)

        // The flipping letter on its own cream block
        @Composable
        fun FlipBlock(blockSize: androidx.compose.ui.unit.Dp, fontSize: Float) {
            Box(
                modifier = Modifier
                    .size(blockSize)
                    .graphicsLayer {
                        if (pair.isUpsideDownFlip) rotationX = displayAngle else rotationY = displayAngle
                        cameraDistance = 12 * density
                    }
                    .drawBehind { drawRoundRect(Color(0x33000000), Offset(0f, 5.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFFF6E6)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayLetter.toString(),
                    style = MaterialTheme.typography.titleLarge.baloo(),
                    fontSize = fontSize.sp,
                    color = color
                )
            }
        }

        // Word + picture for whichever letter is currently showing. Fixed width: "Bat" and "Drum"
        // differ in width, and without it the layout reflows as the word changes.
        @Composable
        fun WordBlock(colWidth: androidx.compose.ui.unit.Dp, imageBox: androidx.compose.ui.unit.Dp, image: androidx.compose.ui.unit.Dp, maxFont: Float, textBudget: Float) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(colWidth)) {
                displayWord?.let { word ->
                    getImageResFromWord(word)?.let { imageRes ->
                        Box(
                            Modifier.size(imageBox).clip(RoundedCornerShape(18.dp)).background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(painterResource(imageRes), contentDescription = word, modifier = Modifier.size(image))
                        }
                    }
                    Text(
                        text = word.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleLarge.baloo(),
                        // long words ('Watermelon') shrink instead of being cut off
                        fontSize = minOf(maxFont, textBudget / (word.length.coerceAtLeast(1) * 0.66f)).sp,
                        color = color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // The content area (no background panel)
        val cardModifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = centerY - cardH / 2)
            .width(cardW)
            .height(cardH)
        if (portrait) {
            Column(
                modifier = cardModifier.padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                FlipBlock(cardH * 0.34f, cardH.value * 0.26f)
                WordBlock(cardW - 32.dp, cardH * 0.26f, cardH * 0.21f, 34f, (cardW.value - 48f))
            }
        } else {
            Row(
                modifier = cardModifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FlipBlock(cardH * 0.62f, cardH.value * 0.46f)
                WordBlock(170.dp, cardH * 0.46f, cardH * 0.38f, 26f, 150f)
            }
        }

        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            BackButtonWithText(
                title = "${stringResource(R.string.menu_tricky_twins)} - ${pair.title}",
                expandWidth = false,
                onBackClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart)
            )
            Box(Modifier.align(Alignment.TopCenter).padding(top = if (portrait) 76.dp else screenH * 0.2f)) {
                PlayPromptPill(text = stringResource(R.string.tricky_twins_intro_title), onClick = null)
            }
            // Start tracing: a candy button in the bottom-right corner, on the table (upright: bigger, in the middle)
            CandyStartButton(
                text = stringResource(R.string.tricky_twins_start_tracing),
                modifier = if (portrait) Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp)
                           else Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 12.dp),
                big = portrait
            ) {
                AudioPlayerManager.playThemeSound("room_clack")
                navController.navigate(RouteNavigation.MirrorLettersPractice.createRoute(pair.name))
            }
        }
    }
}

@Composable
private fun CandyStartButton(text: String, modifier: Modifier, big: Boolean = false, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.95f else 1f, label = "startPress")
    Box(
        modifier = modifier
            .scale(press)
            .drawBehind { drawRoundRect(Color(0xFF22A04D), Offset(0f, 6.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF3CCF6E))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = if (big) 28.dp else 16.dp, vertical = if (big) 12.dp else 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("$text  ›", style = MaterialTheme.typography.titleLarge.baloo(), fontSize = (if (big) 22 else 17).sp, color = Color.White, maxLines = 1)
    }
}
