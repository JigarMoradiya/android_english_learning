package com.example.myapplication.main.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.ToolbarIconSize
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo


// White candy pills (title capsule + round back button) with a lavender lip underneath,
// the same header style as the Phonics Carnival prototype. Same API as before.
private val CapsuleShape = RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = 100.dp, bottomEnd = 100.dp)

private fun Modifier.candyLip(shape: Shape, lip: Dp) = drawBehind {
    translate(top = lip.toPx()) {
        drawOutline(shape.createOutline(size, layoutDirection, this), PlayPalette.PurpleLip)
    }
}

@Composable
fun BackButtonWithText(
    title: String,
    modifier: Modifier = Modifier,
    size: Dp = ToolbarIconSize,
    expandWidth: Boolean = true,
    onBackClick: () -> Unit
) {
    // Upright the padding above and below is equal, so the back button sits at the row's centre and any pill placed
    // beside it (counters, hearts, stats) lines up with it when the row centres its children.
    Row(
        modifier = modifier
            .then(if (expandWidth) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
            .padding(top = if (isPortraitNow()) 9.dp else DeviceInfo.screenTopPadding(), bottom = if (isPortraitNow()) 9.dp else Dimens8, start = if (isPortraitNow()) Dimens12 else DeviceInfo.screenHorizontalPadding(), end = Dimens16),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier.wrapContentSize()
        ) {

            // TITLE CAPSULE (BEHIND)
            Box(
                modifier = Modifier
                    .padding(start = (size / 2) + Dimens12) // ⭐ push to allow circle overlap
                    .height(size * 0.8f)
                    .shadow(Dimens4, CapsuleShape, clip = false, ambientColor = PlayPalette.Ink.copy(alpha = 0.2f), spotColor = PlayPalette.Ink.copy(alpha = 0.2f))
                    .candyLip(CapsuleShape, PlayButtonLip)
                    .background(Color.White, CapsuleShape)
                    .padding(start = size / 2, end = Dimens16) // ⭐ space for circle
                    .align(Alignment.CenterStart)
            ) {

                // TEXT inside capsule
                Box(
                    modifier = Modifier.fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Auto-shrink so long titles never get cut in narrow panels
                    val baseStyle = MaterialTheme.typography.titleSmall.scaled().baloo().let { st -> if (isPortraitNow()) st.copy(fontSize = st.fontSize * 1.1f, lineHeight = st.lineHeight * 1.1f) else st }
                    var fontScale by remember(title) { mutableFloatStateOf(1f) }
                    Text(
                        text = title,
                        color = PlayPalette.Ink,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = baseStyle.copy(fontSize = baseStyle.fontSize * fontScale, lineHeight = baseStyle.lineHeight * fontScale),
                        onTextLayout = { result ->
                            if (result.hasVisualOverflow && fontScale > 0.6f) {
                                fontScale *= 0.92f
                            }
                        }
                    )
                }
            }

            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val sink by animateDpAsState(if (pressed) PlayButtonLip else 0.dp, label = "backSink")

            // ROUND BACK BUTTON — sinks into its lip when pressed
            Box(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer { translationY = sink.toPx() }
                    .shadow(Dimens4, CircleShape, clip = false, ambientColor = PlayPalette.Ink.copy(alpha = 0.2f), spotColor = PlayPalette.Ink.copy(alpha = 0.2f))
                    .candyLip(CircleShape, PlayButtonLip - sink)
                    .background(Color.White, CircleShape)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        AudioPlayerManager.playSoundBtnBack()
                        onBackClick()
                    }
                    .align(Alignment.CenterStart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = PlayPalette.Purple,
                    modifier = Modifier.size(26.dp.scaled())
                )
            }
        }

    }
}
