package com.example.myapplication.main.common.buttons
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.ShadowOffsetText
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.getButtonColors

@Composable
fun KidsOptionButton(
    text: String,
    type: ButtonType,
    fontSize: TextUnit,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,           // 👈 new
    contentAlignment: Alignment = Alignment.Center     // 👈 new
) {
    val colors = getButtonColors(type)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    // Candy press: sink into the darker lip instead of shrinking.
    val sink by animateDpAsState(
        targetValue = if (pressed && enabled) PlayButtonLip else 0.dp,
        label = "sink"
    )
    val textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = fontSize).baloo()
    val isOption = type == ButtonType.OPTIONS

    Box(
        modifier = modifier
            .graphicsLayer { translationY = sink.toPx() }
            .drawBehind {
                drawRoundRect(
                    color = colors.base,
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                    topLeft = Offset(0f, (PlayButtonLip - sink).toPx())
                )
            }
            .clip(RoundedCornerShape(50))
            .background(brush = colors.gradient)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) {
                onClick()
            }
            .padding(horizontal = Dimens12),
        contentAlignment = contentAlignment // 👈 dynamic
    ) {

        Box(
            modifier = Modifier.fillMaxWidth() // 👈 needed for textAlign
        ) {

            if (!isOption) {
                Text(
                    text = text,
                    style = textStyle,
                    textAlign = textAlign, // 👈 dynamic
                    color = Color.Black.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(0.dp, ShadowOffsetText)
                )
            }

            Text(
                text = text,
                style = textStyle,
                textAlign = textAlign, // 👈 dynamic
                color = if (isOption) PlayPalette.Ink else Color.White,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
