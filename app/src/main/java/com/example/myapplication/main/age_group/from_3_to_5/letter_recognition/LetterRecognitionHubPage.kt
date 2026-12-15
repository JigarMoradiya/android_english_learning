package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition

import androidx.compose.ui.unit.coerceIn
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game.SpeedGameInstructionsPopup
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.SplitPanels
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

// Letter Recognition hub: three big picture cards on a sunny sky. Each card pops in, squashes when
// pressed and plays its own sound (a pop for Explore, a wooden clack for Tricky Twins, the steam
// whistle for the Speed Round train). Same as iOS LetterRecognitionHubView.swift.
@Composable
fun LetterRecognitionHubPage(navController: NavController) {
    val accessVM = LocalAccessSheetViewModel.current
    val pickScope = rememberCoroutineScope()
    // Shown here, before navigating in, rather than as an overlay on top of an already-loaded
    // Speed Round screen: "Start" is what actually pushes you into the game.
    var showSpeedRoundInstructions by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenH = maxHeight
        val portrait = isPortraitNow()
        PlayTableBackdrop(Modifier.fillMaxSize(), tableTop = if (portrait) 0.92f else 0.70f)

        // Cards stand on the table: their bottom edge sits a little way into the table top.
        // Only the sides respect the safe area; the table and wall run under everything.
        // upright: three stacked cards share the height left under the back button
        val cardH = if (portrait) ((screenH - 76.dp - 20.dp - 32.dp) / 3).coerceIn(110.dp, 300.dp) else (screenH * 0.58f).coerceAtMost(300.dp)
        val cardBottom = screenH * 0.84f
        // Three cards side by side when wide; upright they are stacked, each as wide as the screen and a third of the height
        SplitPanels(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 24.dp)
                .then(
                    if (portrait) {
                        Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                            .padding(top = 76.dp, bottom = 20.dp)
                    } else {
                        Modifier.height(cardH).offset(y = cardBottom - cardH)
                    }
                ),
            spacing = 16.dp
        ) {
            HubCard(
                modifier = Modifier.panelWeight(1f), height = cardH, index = 0,
                title = stringResource(R.string.explore_letters),
                description = stringResource(R.string.explore_letters_desc),
                color = Color(0xFF3674B5),
                art = { ExploreArt() }
            ) {
                pickScope.launch {
                    // The hub is a picker: each card is its own activity and gates here, not on the tile.
                    if (accessVM.checkPick(ModuleID.LETTER_RECOGNITION)) {
                        AudioPlayerManager.playThemeSound("party_pop")
                        navController.navigate(RouteNavigation.LetterRecognitionExplore.route)
                    }
                }
            }
            HubCard(
                modifier = Modifier.panelWeight(1f), height = cardH, index = 1,
                title = stringResource(R.string.menu_tricky_twins),
                description = stringResource(R.string.menu_tricky_twins_desc),
                color = Color(0xFF8E24AA),
                art = { TwinsArt() }
            ) {
                pickScope.launch {
                    if (accessVM.checkPick(ModuleID.LETTER_CONFUSION)) {
                        AudioPlayerManager.playThemeSound("room_clack")
                        navController.navigate(RouteNavigation.MirrorLettersPicker.route)
                    }
                }
            }
            HubCard(
                modifier = Modifier.panelWeight(1f), height = cardH, index = 2,
                title = stringResource(R.string.menu_speed_round),
                description = stringResource(R.string.menu_speed_round_desc),
                color = Color(0xFFE67639),
                art = { SpeedArt() }
            ) {
                pickScope.launch {
                    if (accessVM.checkPick(ModuleID.LETTER_SPEED_GAME)) {
                        AudioPlayerManager.playSoundTrainOut() // the game stops it when the first question starts
                        showSpeedRoundInstructions = true
                    }
                }
            }
        }

        // Info page: the usual back arrow with the title beside it
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            BackButtonWithText(
                title = stringResource(R.string.letter_recognition),
                onBackClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart)
            )
        }

        if (showSpeedRoundInstructions) {
            SpeedGameInstructionsPopup {
                showSpeedRoundInstructions = false
                navController.navigate(RouteNavigation.LetterSpeedGame.route)
            }
        }
    }
}

@Composable
private fun HubCard(
    modifier: Modifier,
    height: Dp,
    index: Int,
    title: String,
    description: String,
    color: Color,
    art: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.95f else 1f, label = "hubCardPress")
    // Pops in one after the other
    val pop = remember { Animatable(0.6f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        delay(120L * index)
        scope.launch { pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow)) }
    }
    val lip = lerp(color, Color.Black, 0.28f)
    val top = lerp(color, Color.White, 0.3f)

    Box(
        modifier = modifier
            .height(height)
            .scale(pop.value * press)
            .contactShadow()
            .drawBehind { drawRoundRect(lip, Offset(0f, 8.dp.toPx()), size, CornerRadius(28.dp.toPx())) }
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(top, color)))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { art() }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.baloo(),
                fontSize = 24.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

// ---- Card pictures, drawn in code ----

@Composable
private fun LetterTile(letter: String, tint: Color, size: Dp, rotation: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .rotate(rotation)
            .size(size)
            .drawBehind { drawRoundRect(lerp(tint, Color.Black, 0.25f), Offset(0f, 5.dp.toPx()), this.size, CornerRadius(14.dp.toPx())) }
            .clip(RoundedCornerShape(14.dp))
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, style = MaterialTheme.typography.titleLarge.baloo(), fontSize = (size.value * 0.68f).sp, color = Color.White)
    }
}

/** Explore Letters: three alphabet blocks fanned out. */
@Composable
private fun ExploreArt() {
    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp), verticalAlignment = Alignment.CenterVertically) {
        LetterTile("A", Color(0xFFFFC233), 62.dp, -12f)
        LetterTile("B", Color(0xFFFF6F91), 70.dp, 0f, Modifier.padding(bottom = 10.dp))
        LetterTile("C", Color(0xFF3CCF6E), 62.dp, 12f)
    }
}

/** Tricky Twins: b and d facing each other with a mirror between them. */
@Composable
private fun TwinsArt() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        LetterTile("b", Color(0xFFFFC233), 62.dp, 0f)
        Box(Modifier.width(5.dp).height(78.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.85f)))
        LetterTile("d", Color(0xFF3CCF6E), 62.dp, 0f)
    }
}

/** Speed Round: a stopwatch with speed lines. */
@Composable
internal fun SpeedArt() {
    Canvas(Modifier.size(width = 120.dp, height = 90.dp)) {
        val c = Offset(size.width * 0.58f, size.height * 0.56f)
        val r = size.height * 0.36f
        // speed lines
        for ((i, y) in listOf(-0.18f, 0.0f, 0.18f).withIndex()) {
            drawLine(Color.White.copy(alpha = 0.85f), Offset(size.width * (0.02f + i * 0.04f), c.y + size.height * y), Offset(size.width * 0.2f, c.y + size.height * y), 5.dp.toPx(), StrokeCap.Round)
        }
        // knob + face
        drawRoundRect(Color(0xFFFFF6E6), Offset(c.x - r * 0.2f, c.y - r - r * 0.3f), androidx.compose.ui.geometry.Size(r * 0.4f, r * 0.3f), CornerRadius(4.dp.toPx()))
        drawCircle(Color(0xFFE0B04A), r + 4.dp.toPx(), c + Offset(0f, 4.dp.toPx()))
        drawCircle(Color(0xFFFFF6E6), r, c)
        drawCircle(Color(0xFFFFB38A), r * 0.86f, c, style = Stroke(3.dp.toPx()))
        for (k in 0 until 4) {
            val a = Math.toRadians(90.0 * k)
            val p1 = Offset(c.x + (r * 0.7f * Math.cos(a)).toFloat(), c.y + (r * 0.7f * Math.sin(a)).toFloat())
            val p2 = Offset(c.x + (r * 0.58f * Math.cos(a)).toFloat(), c.y + (r * 0.58f * Math.sin(a)).toFloat())
            drawLine(Color(0xFF4A2E12), p1, p2, 3.dp.toPx(), StrokeCap.Round)
        }
        drawLine(Color(0xFFE5484D), c, Offset(c.x + r * 0.45f, c.y - r * 0.45f), 4.dp.toPx(), StrokeCap.Round)
        drawCircle(Color(0xFF4A2E12), 4.dp.toPx(), c)
    }
}
