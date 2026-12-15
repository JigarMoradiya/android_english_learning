package com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.speed_game

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.letter_recognition.SpeedArt
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager

// Shown once before the first round starts: kids need to know how the game works before tiles start
// appearing. An orange candy card like the Speed Round card it opens from, with the stopwatch on top
// and a green candy start button. Same as iOS SpeedGameInstructionsPopup.swift.
@Composable
fun SpeedGameInstructionsPopup(onStart: () -> Unit) {
    val config = LocalConfiguration.current
    // upright the card takes most of the width, on a wide screen it is half of it
    val cardWidth = config.screenWidthDp * (if (config.orientation == android.content.res.Configuration.ORIENTATION_PORTRAIT) 0.88f else 0.5f)

    var cardVisible by remember { mutableStateOf(false) }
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
    LaunchedEffect(Unit) { cardVisible = true }

    val orange = Color(0xFFE67639)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(cardWidth.dp)
                .graphicsLayer { scaleX = cardScale; scaleY = cardScale; alpha = cardAlpha }
                .drawBehind { drawRoundRect(Color(0xFF9E4A1C), Offset(0f, 8.dp.toPx()), size, CornerRadius(28.dp.toPx())) }
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFF2A070), orange)))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SpeedArt()
            Text(
                text = stringResource(R.string.speed_round_instructions_title),
                style = MaterialTheme.typography.titleLarge.baloo(),
                fontSize = 30.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.speed_round_instructions_desc),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.95f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            CandyGoButton(text = stringResource(R.string.start_game), onClick = {
                AudioPlayerManager.playSoundMenuClick()
                onStart()
            })
        }
    }
}

@Composable
private fun CandyGoButton(text: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.95f else 1f, label = "goPress")
    Box(
        modifier = Modifier
            .scale(press)
            .drawBehind { drawRoundRect(Color(0xFF22A04D), Offset(0f, 6.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF3CCF6E))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("$text  ›", style = MaterialTheme.typography.titleLarge.baloo(), fontSize = 22.sp, color = Color.White, maxLines = 1)
    }
}
