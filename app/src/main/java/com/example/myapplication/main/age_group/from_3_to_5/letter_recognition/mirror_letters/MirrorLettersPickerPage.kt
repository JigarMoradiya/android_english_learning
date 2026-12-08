package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.mirror_letters

import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// One pair at a time on purpose — showing all four letters together is exactly the kind of clutter
// that makes this confusion worse, not better. Four big candy cards, each showing the two twins with
// a mirror line between them (a vertical mirror for b/d and p/q, a horizontal one for m/w and n/u,
// matching how the letters really flip). Same as iOS MirrorLettersPickerView.swift.
@Composable
fun MirrorLettersPickerPage(navController: NavController) {
    // Picker page: an activity armed by the tile that led here does not count while the child just browses.
    val pickAccessVM = LocalAccessSheetViewModel.current
    LaunchedEffect(Unit) { pickAccessVM.cancelArmedFreeWindow() }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenH = maxHeight
        PlayTableBackdrop(Modifier.fillMaxSize())

        // Cards stand on the table; only the sides respect the safe area, the table runs under everything
        val cardH = (screenH * 0.5f).coerceAtMost(260.dp)
        val cardBottom = screenH * 0.84f
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 24.dp)
                .offset(y = cardBottom - cardH),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MirrorLetterPair.entries.forEachIndexed { i, pair ->
                PairCard(pair, cardH, i, Modifier.weight(1f)) {
                    AudioPlayerManager.playThemeSound("room_clack")
                    navController.navigate(RouteNavigation.MirrorLettersIntro.createRoute(pair.name))
                }
            }
        }

        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // Info page: the usual back arrow with the title beside it
            BackButtonWithText(
                title = stringResource(R.string.menu_tricky_twins),
                expandWidth = false,
                onBackClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart)
            )
            Box(Modifier.align(Alignment.TopCenter).padding(top = screenH * 0.2f)) {
                PlayPromptPill(text = stringResource(R.string.tricky_twins_pick_a_pair), onClick = null)
            }
        }
    }
}

@Composable
private fun PairCard(pair: MirrorLetterPair, height: Dp, index: Int, modifier: Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.95f else 1f, label = "pairPress")
    val pop = remember { Animatable(0.6f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        delay(100L * index)
        scope.launch { pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow)) }
    }
    val color = pair.accentColor
    val lip = lerp(color, Color.Black, 0.28f)
    val top = lerp(color, Color.White, 0.3f)

    Column(
        modifier = modifier
            .height(height)
            .scale(pop.value * press)
            .contactShadow()
            .drawBehind { drawRoundRect(lip, Offset(0f, 8.dp.toPx()), size, CornerRadius(26.dp.toPx())) }
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.verticalGradient(listOf(top, color)))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (pair.isUpsideDownFlip) {
                // m/w, n/u flip upside down: the mirror lies flat between them
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TwinTile(pair.first.toString(), color, 54.dp)
                    Box(Modifier.width(74.dp).height(5.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.85f)))
                    TwinTile(pair.second.toString(), color, 54.dp)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TwinTile(pair.first.toString(), color, 54.dp)
                    Box(Modifier.width(5.dp).height(70.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.85f)))
                    TwinTile(pair.second.toString(), color, 54.dp)
                }
            }
        }
        Text(
            text = pair.title,
            style = MaterialTheme.typography.titleLarge.baloo(),
            fontSize = 26.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/** A white letter block in the pair's own colour. */
@Composable
private fun TwinTile(letter: String, tint: Color, size: Dp) {
    Box(
        Modifier
            .size(size)
            .drawBehind { drawRoundRect(Color(0x33000000), Offset(0f, 4.dp.toPx()), this.size, CornerRadius(12.dp.toPx())) }
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFF6E6)),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, style = MaterialTheme.typography.titleLarge.baloo(), fontSize = (size.value * 0.72f).sp, color = tint)
    }
}
