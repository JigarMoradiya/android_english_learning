package com.example.myapplication.main.age_group.components

import com.example.myapplication.main.common.playFloat
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.data.model.LearningActivityModel
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.utils.extensions.scaled
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import com.example.myapplication.main.common.playPopIn
import com.example.myapplication.ui.theme.baloo

private val TILE_CORNER = 18.dp
private val TileLip = 5.dp

@Composable
fun ActivityTileCard(
    activity: LearningActivityModel,
    tileHeight: Dp,
    showCard: Boolean = false,
    index: Int = 0,
    onClick: () -> Unit
) {
    val imageSize = tileHeight * (if (showCard) 0.72f else 0.9f)
    val scope = rememberCoroutineScope()
    val spark = remember { Animatable(1f) }
    val hop = remember { Animatable(0f) }

    val cardModifier = if (showCard) {
        // Candy tile: white face on a tinted lip; pops in staggered by index, then
        // sinks into the lip when pressed (same feel as the shared candy buttons).
        val cardShape = RoundedCornerShape(tileHeight * 0.18f)
        val tint = activity.txtColor
        val lipColor = lerp(tint, Color.White, 0.35f)
        val interactionSource = remember { MutableInteractionSource() }
        val pressed by interactionSource.collectIsPressedAsState()
        val sink by animateDpAsState(if (pressed) TileLip else 0.dp, label = "tileSink")
        Modifier
            .playPopIn(index)
            .playFloat(index)
            .graphicsLayer { translationY = sink.toPx() - hop.value * tileHeight.toPx() * 0.08f }
            .drawWithContent {
                drawContent()
                // A ring of little stars flies out from the tile after a tap
                val p = spark.value
                if (p > 0.01f && p < 0.99f) {
                    val r = size.width * (0.35f + 0.35f * p)
                    for (i in 0 until 8) {
                        val a = i / 8f * 2f * Math.PI.toFloat()
                        val c = if (i % 2 == 0) Color(0xFFFFC233) else tint
                        drawCircle(c.copy(alpha = 1f - p), size.width * 0.045f * (1f - p * 0.5f), Offset(size.width / 2f + kotlin.math.cos(a) * r, size.height / 2f + kotlin.math.sin(a) * r))
                    }
                }
            }
            .drawBehind {
                translate(top = (TileLip - sink).toPx()) {
                    drawOutline(cardShape.createOutline(size, layoutDirection, this), lipColor)
                }
            }
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, lerp(Color.White, tint, 0.10f))
                ),
                shape = cardShape
            )
            .border(width = 2.dp, color = tint.copy(alpha = 0.35f), shape = cardShape)
            .clickable(
                indication = null,
                interactionSource = interactionSource,
                onClick = {
                    // The tile hops and throws a few stars before it opens
                    scope.launch {
                        launch { spark.snapTo(0f); spark.animateTo(1f, tween(600)) }
                        hop.animateTo(1f, tween(110))
                        hop.animateTo(0f, tween(110))
                        onClick()
                    }
                }
            )
    } else {
        Modifier
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (showCard) Arrangement.Center else Arrangement.Top,
        modifier = Modifier
            .width(tileHeight)
            .height(tileHeight)
            .then(cardModifier)
    ) {
        Image(
            painter = painterResource(id = activity.img),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(imageSize)
                .clip(RoundedCornerShape(TILE_CORNER))
                .then(if (showCard) Modifier else Modifier.clickable(onClick = onClick))
        )

        if (showCard) Spacer(Modifier.height(Dimens4))

        Text(
            text = stringResource(activity.titleRes),
            style = (if (DeviceInfo.isTablet) MaterialTheme.typography.titleSmall.scaled()
                    else MaterialTheme.typography.labelMedium.scaled()).baloo(),
            color = activity.txtColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(if (showCard) tileHeight * 0.88f else tileHeight)
        )
    }
}
