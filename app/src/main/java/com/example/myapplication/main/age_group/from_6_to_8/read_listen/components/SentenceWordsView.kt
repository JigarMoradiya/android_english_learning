package com.example.myapplication.main.age_group.from_6_to_8.read_listen.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled

private val WordLips = listOf(Color(0xFFFF6F91), Color(0xFFFF8A3D), Color(0xFF3CCF6E), Color(0xFF2FA3E6), Color(0xFF9C5BD6))
private val GoldBrush = Brush.verticalGradient(listOf(Color(0xFFFFC233), Color(0xFFFF8A3D)))

/**
 * Joined: one white reading strip with the spoken word lit gold. Split: one candy tile per word; the spoken tile jumps.
 * Upright, the words wrap onto as many centred lines as they need instead of running off the sides.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceWordsView(
    words: List<String>,
    isJoined: Boolean,
    speakingIndex: Int?,
    currentWordIndex: Int
) {
    val portrait = isPortraitNow()
    if (isJoined) {
        if (portrait) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 6.dp)
                    .flashCard(Color(0xFFFF8A3D), corner = 22.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                words.forEachIndexed { index, word -> JoinedWord(word, speakingIndex == index) }
            }
        } else Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(bottom = 6.dp)
                .flashCard(Color(0xFFFF8A3D), corner = 22.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            words.forEachIndexed { index, word -> JoinedWord(word, speakingIndex == index) }
        }
    } else {
        if (portrait) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                words.forEachIndexed { index, word -> SplitWordTile(word, index, currentWordIndex == index) }
            }
        } else Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            words.forEachIndexed { index, word -> SplitWordTile(word, index, currentWordIndex == index) }
        }
    }
}

/** One word in the joined reading strip. */
@Composable
private fun JoinedWord(word: String, isSpeaking: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (isSpeaking) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "joinScale"
    )
    Text(
        text = word,
        style = MaterialTheme.typography.titleLarge.scaled().baloo(),
        color = if (isSpeaking) Color.White else PlayPalette.Ink,
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(if (isSpeaking) Modifier.background(GoldBrush, CircleShape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

/** One candy tile in the split view. */
@Composable
private fun SplitWordTile(word: String, index: Int, isSpeaking: Boolean) {
    val lip = if (isSpeaking) Color(0xFFCC6A1F) else WordLips[index % WordLips.size]
    val scale by animateFloatAsState(if (isSpeaking) 1.12f else 1f, spring(dampingRatio = 0.6f), label = "tileScale")
    val rotation by animateFloatAsState(if (isSpeaking) 2f else 0f, label = "tileRot")
    val lift by animateFloatAsState(if (isSpeaking) -8f else 0f, label = "tileLift")
    Box(
        modifier = Modifier
            .padding(bottom = 5.dp)
            .graphicsLayer {
                scaleX = scale; scaleY = scale; rotationZ = rotation; translationY = lift.dp.toPx()
            }
            .drawBehind { drawRoundRect(lip, Offset(0f, 5.dp.toPx()), size, CornerRadius(14.dp.toPx())) }
            .background(
                if (isSpeaking) GoldBrush else Brush.verticalGradient(listOf(Color.White, Color.White)),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = word,
            style = MaterialTheme.typography.titleLarge.scaled().baloo(),
            color = if (isSpeaking) Color.White else PlayPalette.Ink
        )
    }
}
