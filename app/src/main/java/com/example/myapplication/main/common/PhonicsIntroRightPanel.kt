package com.example.myapplication.main.common

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens14
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled

data class PhonicsIntroBtnConfig(
    val text: String,
    val icon: ImageVector,
    val type: ButtonType,
    val onClick: () -> Unit
)

@Composable
fun PhonicsIntroRightPanel(
    screenHeight: Dp,
    wallColor: Color = Color(0xFFC4EBCB),
    strokeColor: Color,
    title: String,
    titleColor: Color,
    descLine1: String,
    descLine2: String = "",
    learnButton: PhonicsIntroBtnConfig,
    practiceButton: PhonicsIntroBtnConfig? = null,
    listenButton: PhonicsIntroBtnConfig? = null,
    modifier: Modifier = Modifier
) {
    if (isPortraitNow()) {
        PortraitIntroCard(wallColor, strokeColor, title, titleColor, descLine1, descLine2, learnButton, practiceButton, listenButton, modifier)
        return
    }
    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens20, vertical = 12.dp)
    ) {
        // The card never grows taller than the space it has: when the title or description wraps to extra lines
        // the mascot gives way first, so the Learn / Practice / Listen buttons are never pushed off the bottom.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens20),
            modifier = Modifier
                .heightIn(max = maxHeight)
                // the same wall-tinted card as upright: face from the wall colour with a darker lip
                .drawBehind { drawRoundRect(lerp(wallColor, Color.Black, 0.16f), Offset(0f, 5.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
                .background(lerp(wallColor, Color.White, 0.55f), RoundedCornerShape(Dimens20))
                .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(Dimens20))
                .padding(Dimens24)
        ) {
            Image(
                painter = painterResource(R.drawable._mascot_),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = screenHeight * 0.28f)
                    .playBob()
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens8)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    textAlign = TextAlign.Center
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens2)
                ) {
                    Text(
                        text = descLine1,
                        style = MaterialTheme.typography.bodyMedium.scaled(),
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        overflow = TextOverflow.Visible
                    )
                    if (descLine2.isNotEmpty()) {
                        Text(
                            text = descLine2,
                            style = MaterialTheme.typography.bodyMedium.scaled(),
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                            overflow = TextOverflow.Visible
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens10)
            ) {
                KidsActionButton(
                    text = learnButton.text,
                    icon = learnButton.icon,
                    type = learnButton.type,
                    isIconStart = false,
                    isSmall = true,
                    onClick = learnButton.onClick
                )
                if (practiceButton != null && listenButton != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens10)) {
                        KidsActionButton(
                            text = practiceButton.text,
                            icon = practiceButton.icon,
                            type = practiceButton.type,
                            isIconStart = true,
                            isSmall = true,
                            onClick = practiceButton.onClick
                        )
                        KidsActionButton(
                            text = listenButton.text,
                            icon = listenButton.icon,
                            type = listenButton.type,
                            isIconStart = true,
                            isSmall = true,
                            onClick = listenButton.onClick
                        )
                    }
                } else {
                    (practiceButton ?: listenButton)?.let { btn ->
                        KidsActionButton(
                            text = btn.text,
                            icon = btn.icon,
                            type = btn.type,
                            isIconStart = true,
                            isSmall = true,
                            onClick = btn.onClick
                        )
                    }
                }
            }
        }
    }
}


/** Upright version of the start card: a short strip pinned under the lesson info (small mascot + words, big buttons). */
@Composable
private fun PortraitIntroCard(
    wallColor: Color,
    strokeColor: Color,
    title: String,
    titleColor: Color,
    descLine1: String,
    descLine2: String,
    learnButton: PhonicsIntroBtnConfig,
    practiceButton: PhonicsIntroBtnConfig?,
    listenButton: PhonicsIntroBtnConfig?,
    modifier: Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        // upright: the card sits right below the info content (a small gap), never pushed to the bottom
        verticalArrangement = Arrangement.Top,
        modifier = modifier.fillMaxWidth().padding(horizontal = Dimens16).padding(top = 20.dp, bottom = Dimens24)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens12),
            modifier = Modifier
                .fillMaxWidth()
                                .drawBehind { drawRoundRect(lerp(wallColor, Color.Black, 0.16f), Offset(0f, 5.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
                .background(lerp(wallColor, Color.White, 0.55f), RoundedCornerShape(Dimens20))
                .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(Dimens20))
                .padding(horizontal = Dimens16, vertical = Dimens14)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens12)
            ) {
                Image(
                    painter = painterResource(R.drawable._mascot_),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(84.dp).width(78.dp).playBob()
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens2)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.scaled(),
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Text(
                        text = if (descLine2.isNotEmpty()) "$descLine1 $descLine2" else descLine1,
                        style = MaterialTheme.typography.bodySmall.scaled(),
                        color = Color.Gray
                    )
                }
            }
            KidsActionButton(
                text = learnButton.text,
                icon = learnButton.icon,
                type = learnButton.type,
                isIconStart = false,
                isSmall = true,
                onClick = learnButton.onClick
            )
            if (practiceButton != null && listenButton != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens10)) {
                    KidsActionButton(text = practiceButton.text, icon = practiceButton.icon, type = practiceButton.type, isIconStart = true, isSmall = true, onClick = practiceButton.onClick)
                    KidsActionButton(text = listenButton.text, icon = listenButton.icon, type = listenButton.type, isIconStart = true, isSmall = true, onClick = listenButton.onClick)
                }
            } else {
                (practiceButton ?: listenButton)?.let { btn ->
                    KidsActionButton(text = btn.text, icon = btn.icon, type = btn.type, isIconStart = true, isSmall = true, onClick = btn.onClick)
                }
            }
        }
    }
}


/** Spacing inside an intro's info column: as before in landscape; upright it grows a little on tall phones so the
 *  info fills the page instead of leaving a big empty band under the start card (text sizes never change). */
@androidx.compose.runtime.Composable
fun phonicsIntroSpacing(base: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp {
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    if (cfg.screenHeightDp <= cfg.screenWidthDp) return base
    return base + ((cfg.screenHeightDp - 700) * 0.07f).coerceIn(0f, 14f).dp
}
