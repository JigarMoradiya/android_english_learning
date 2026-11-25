package com.example.myapplication.main.common.buttons

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.ShadowOffset
import com.example.myapplication.ui.theme.AppDimens.ShadowOffsetText
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.getButtonColors
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled

@Composable
fun KidsActionButton(
    text: String,
    icon: ImageVector? = null,
    type: ButtonType,
    onClick: () -> Unit,
    isIconStart: Boolean = true,
    isSmall: Boolean = false,
    disable: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = getButtonColors(type)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    // Candy press: the button sinks into its darker lip instead of shrinking.
    val sink by animateDpAsState(
        targetValue = if (pressed && !disable) PlayButtonLip else 0.dp,
        label = "sink"
    )
    val iconSize by animateDpAsState(
        targetValue = if (isSmall) Dimens20 else Dimens24,
        label = ""
    )

    Box(
        modifier = modifier
            .graphicsLayer { translationY = sink.toPx() }
            .drawBehind {
                drawRoundRect(
                    color = colors.base, // lip under the button
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                    topLeft = Offset(0f, (PlayButtonLip - sink).toPx())
                )
            }
            .clip(RoundedCornerShape(100f))
            .background(colors.gradient)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (!disable){
                    AudioPlayerManager.playSoundMenuClick()
                    onClick()
                }
            }
            .padding(horizontal = if (isSmall) Dimens8 else Dimens10, vertical = if (isSmall) Dimens4 else Dimens6)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            if (isIconStart && icon != null) {
                Box {
                    if (type != ButtonType.DISABLE){
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.Black.copy(alpha = 0.18f),
                            modifier = Modifier.size(iconSize)
                                .offset(0.dp, ShadowOffset), // shadow layer
                        )
                    }

                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (type == ButtonType.DISABLE) colors.base else Color.White,
                        modifier = Modifier.size(iconSize)
                    )
                }
                Spacer(Modifier.width(Dimens4))
            }

            Box(Modifier.padding(start = if (!isIconStart && icon != null) Dimens4 else 0.dp, end = if (isIconStart && icon != null) Dimens4 else 0.dp)) {
                // Shadow layer
                val labelStyle = (if (isSmall) MaterialTheme.typography.labelMedium.scaled() else MaterialTheme.typography.bodyLarge.scaled()).baloo()
                if (type != ButtonType.DISABLE){
                    Text(
                        text = text,
                        color = Color.Black.copy(alpha = 0.18f),
                        style = labelStyle,
                        modifier = Modifier.offset(0.dp, ShadowOffsetText)
                    )
                }


                // Main text
                Text(
                    text = text,
                    color = if (type == ButtonType.DISABLE) colors.base else Color.White,
                    style = labelStyle
                )
            }

            if (!isIconStart && icon != null) {
                Spacer(Modifier.width(Dimens4))

                Box {
                    if (type != ButtonType.DISABLE){
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.Black.copy(alpha = 0.18f),
                            modifier = Modifier
                                .size(iconSize)
                                .offset(0.dp, ShadowOffset), // shadow layer
                        )
                    }

                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (type == ButtonType.DISABLE) colors.base else Color.White,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}
