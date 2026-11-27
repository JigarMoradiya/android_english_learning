package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_detail.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.VocabularyImageHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Ink = Color(0xFF2E1F5E)
private val SparkleTones = listOf(Color(0xFFFFC233), Color(0xFFFF5C8A), Color(0xFFFFFFFF), Color(0xFFFF8A3D), Color(0xFF3CCF6E))

// A word card for learning: the colour (or the picture) with its name on a pill, a speaker badge, and a
// playful tap: the card squashes and springs back, sparkles fly out, and the word is spoken.
// Also used by the a/an examples.
@Composable
fun WordCard(
    buttonType: ButtonType,
    word: String,
    img: String,
    bgColor: Color,
    isColorCategory : Boolean,
    onSpeakClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val squash = remember { Animatable(1f) }
    val burst = remember { Animatable(1f) } // 1 = nothing showing

    // The category colour (the colour words are their own colour)
    val accent = bgColor.copy(alpha = 1f)
    val face = if (isColorCategory) accent else Color.White
    val lip = lerp(accent, Color.Black, if (isColorCategory) 0.3f else 0.12f)

    fun tap() {
        scope.launch {
            squash.animateTo(0.9f, tween(70))
            squash.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMedium))
        }
        scope.launch {
            burst.snapTo(0f)
            burst.animateTo(1f, tween(600))
        }
        onSpeakClick()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .graphicsLayer {
                // Squash and stretch: pressed it gets wider and shorter
                scaleY = squash.value
                scaleX = 1f + (1f - squash.value) * 0.6f
            }
            .contactShadow()
            .drawBehind { drawRoundRect(lip, Offset(0f, 6.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
            .clip(RoundedCornerShape(22.dp))
            .background(face)
            // A soft shine across the top half
            .drawWithContent {
                drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent), 0f, size.height * 0.55f))
                drawContent()
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tap() }
            .heightIn(min = if (isColorCategory) 124.dp else 0.dp)
            .padding(vertical = if (isColorCategory) 22.dp else Dimens8)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().align(Alignment.Center)
        ) {
            if (!isColorCategory) {
                val res = getImageResFromWord(img)
                res?.let {
                    // The picture on a soft disc in the category colour
                    Box(
                        Modifier.size(VocabularyImageHeight * 1.2f).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = res),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(VocabularyImageHeight)
                        )
                    }
                }
            }

            // The name, always readable: on a pill
            Text(
                text = word,
                style = (if (isColorCategory) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall).scaled().baloo(),
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isColorCategory) Color.White else accent.copy(alpha = 0.2f))
                    .padding(horizontal = 16.dp, vertical = 3.dp)
            )
        }

        // 🔊 Speaker badge (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 6.dp, end = 8.dp)
                .size(34.dp)
                .drawBehind {
                    // A ring pulses out of the badge when the card is tapped
                    if (burst.value < 1f) {
                        drawCircle(Color.White.copy(alpha = 0.8f * (1f - burst.value)), size.minDimension * (0.5f + 0.7f * burst.value), style = Stroke(3.dp.toPx() * (1f - burst.value) + 1f))
                    }
                }
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                tint = if (isColorCategory) Ink else lerp(accent, Color.Black, 0.35f),
                modifier = Modifier.size(20.dp)
            )
        }

        // Sparkles flying out of the card
        if (burst.value < 1f) {
            Canvas(Modifier.matchParentSize()) {
                val t = burst.value
                val c = Offset(size.width / 2, size.height / 2)
                for (k in 0 until 10) {
                    val a = (k * 36f + 10f) * PI.toFloat() / 180f
                    val d = size.height * (0.3f + 0.45f * t) * (0.8f + 0.4f * ((k * 7) % 5) / 5f)
                    sparkle(Offset(c.x + cos(a) * d * 1.6f, c.y + sin(a) * d), size.height * 0.07f * (1f - 0.4f * t), SparkleTones[k % SparkleTones.size].copy(alpha = 1f - t), t * 140f)
                }
            }
        }
    }
}

private fun DrawScope.sparkle(c: Offset, r: Float, color: Color, rotation: Float) {
    rotate(rotation, c) {
        val path = Path()
        for (k in 0 until 8) {
            val rad = if (k % 2 == 0) r else r * 0.32f
            val a = (-90f + k * 45f) * PI.toFloat() / 180f
            val x = c.x + cos(a) * rad
            val y = c.y + sin(a) * rad
            if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
    }
}
