package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.rememberSceneTime
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.sin

// Shared look for the Grammar Challenge menus. Same as iOS ChallengeStyle.swift.

/** A station card: a medal with a bobbing symbol, the title on a ribbon, a description and a PLAY pill hanging off the bottom edge. */
@Composable
fun ChallengeStationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    index: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val time by rememberSceneTime()
    val phase = time * 1.6f + index * 1.3f
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Box(
        modifier
            .scale(if (pressed) 0.96f else 1f)
            .clickable(interactionSource = interaction, indication = null) {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            // The PLAY pill hangs 18dp below the card; keep that strip inside the tap target
            .padding(bottom = 20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp)
                .flashCard(tint, corner = 26.dp, lipSize = 7.dp)
                .padding(top = 14.dp, bottom = 28.dp)
        ) {
            // Medal with a soft glow and the symbol bobbing
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(118.dp).scale(1f + 0.05f * sin(phase)).background(tint.copy(alpha = 0.18f), CircleShape))
                Box(
                    Modifier
                        .size(92.dp)
                        .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.75f), tint)), CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                )
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(46.dp)
                        .offset(y = (sin(phase) * 3f).dp)
                        .rotate(sin(phase * 0.8f) * 4f)
                )
            }
            Text(
                text = title.replace("\n", " "),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.85f), tint)), CircleShape)
                    .padding(vertical = 6.dp)
            )
            Text(
                text = subtitle,
                color = PlayPalette.Ink.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                style = MaterialTheme.typography.labelMedium.scaled(),
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        // PLAY pill hanging off the bottom edge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (18f + sin(phase * 1.2f) * 2f).dp)
                .drawBehind { drawRoundRect(Color(0xFF2E9E5B), Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                .background(Brush.verticalGradient(listOf(Color(0xFF5BDB8A), Color(0xFF3CCF6E))), CircleShape)
                .padding(horizontal = 22.dp, vertical = 7.dp)
        ) {
            Text("▶", color = Color.White, fontSize = 11.sp)
            Text("PLAY", color = Color.White, style = MaterialTheme.typography.labelLarge.scaled().baloo())
        }
    }
}

/** A row of station cards filling the space under the header. */
@Composable
fun ChallengeStationRow(sidePadding: androidx.compose.ui.unit.Dp = 0.dp, content: @Composable RowScope.() -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp + sidePadding)
            .padding(top = 8.dp, bottom = 18.dp),
        content = content
    )
}
