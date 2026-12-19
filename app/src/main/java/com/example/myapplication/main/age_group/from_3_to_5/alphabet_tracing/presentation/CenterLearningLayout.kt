package com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation

import androidx.compose.foundation.Image
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation.canvas.GuidelineCanvas
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation.canvas.TracingCanvas
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.AlphabetTracingViewModel
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.AppDimens.AlphabetTracingArrowImageHeight
import com.example.myapplication.ui.theme.AppDimens.AlphabetTracingLetterSize
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens50
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.isLargeTablet
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.utils.extensions.scaled

@Composable
fun CenterLearningLayout(
    modifier : Modifier,
    viewModel: AlphabetTracingViewModel,
    imageRes: Int?,
    word: String?,
    arrowImageRes: Int? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        BoxWithConstraints {

            val minusExtraSpace = if(isLargeTablet) 100.dp else if (isTablet) 60.dp else 0.dp
            val size = min(maxWidth - minusExtraSpace, maxHeight - minusExtraSpace)

            if (isPortraitNow()) {
                // Upright: the letter card and the picture sit side by side on top, the square tracing sheet
                // takes the full width underneath (as big as the height allows), just above the buttons.
                val sheet = min(maxWidth - 24.dp, maxHeight - 150.dp).coerceAtLeast(120.dp)
                val infoHeight = maxHeight - sheet
                // the letter card scales with the room above the sheet so it never spills over it
                val letterScale = ((infoHeight - 100.dp) / 125.dp).coerceIn(0.5f, 1.3f)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LeftLetterView(
                            modifier = Modifier.weight(0.9f),
                            viewModel,
                            arrowImageRes = arrowImageRes,
                            scale = letterScale
                        )
                        RightImageWordView(
                            modifier = Modifier.weight(1.1f),
                            imageRes = imageRes,
                            word = word,
                            wordColor = viewModel.getLetterColor(),
                            cardFraction = 0.55f
                        )
                    }
                    CenterTracingView(sheet, viewModel)
                    Spacer(Modifier.height(4.dp))
                }
            } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // LEFT
                LeftLetterView(
                    modifier = Modifier.weight(1f),
                    viewModel,
                    arrowImageRes = arrowImageRes
                )

                // CENTER (fixed size)
                CenterTracingView(size, viewModel)

                // RIGHT
                RightImageWordView(
                    modifier = Modifier.weight(1f),
                    imageRes = imageRes,
                    word = word,
                    wordColor = viewModel.getLetterColor()
                )
            }
            }
        }
    }
}

@Composable
fun LeftLetterView(
    modifier: Modifier = Modifier,
    viewModel: AlphabetTracingViewModel,
    arrowImageRes: Int? = null,
    scale: Float = 1f
) {
    val highlighted = viewModel.isPhonicsHighlighted
    val phonicsColor by animateColorAsState(
        targetValue = if (highlighted) viewModel.getLetterColor() else Color(0xFF9E9E9E),
        animationSpec = tween(200),
        label = "phonicsColor"
    )
    val phonicsScale by animateFloatAsState(
        targetValue = if (highlighted) 1.2f else 1f,
        animationSpec = tween(200),
        label = "phonicsScale"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        // "Aa" / "Bb" (lowercase mode) has no arrow picture and is two glyphs wide: size the text to the width the card
        // really has (minus its 18dp side padding) and keep it on one line, so the two letters never wrap onto each other.
        val letterText = viewModel.uiState.mode.displayString(viewModel.uiState.currentIndex)
        val widthCapSp = ((maxWidth - 36.dp - 8.dp).value / (if (letterText.length > 1) 1.5f else 0.9f)).coerceAtLeast(24f)
        val letterSize = minOf(AlphabetTracingLetterSize.value * scale, widthCapSp).sp
        // The phonics sound is a badge sitting on the bottom edge of the letter card, centred; half of it hangs below
        Box(
            modifier = Modifier.padding(bottom = BadgeOverhang),
            contentAlignment = Alignment.BottomCenter
        ) {
            TracingCard {
                if (arrowImageRes != null) {
                    Image(
                        painter = painterResource(id = arrowImageRes),
                        contentDescription = letterText,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(AlphabetTracingArrowImageHeight * scale)
                    )
                } else {
                    Text(
                        text = letterText,
                        color = Color.Black,
                        fontSize = letterSize,
                        lineHeight = letterSize * 1.15f,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            // Lit in the letter's colour while its sound plays, quiet grey otherwise
            TracingPill(
                text = viewModel.phonicsSound,
                color = if (highlighted) phonicsColor else Color(0xFFB9B2A3),
                modifier = Modifier
                    .offset(y = BadgeOverhang)
                    .graphicsLayer(scaleX = phonicsScale, scaleY = phonicsScale)
            )
        }
    }
}

/** How far the phonics badge hangs below the bottom edge of the letter card (about half the badge's height). */
private val BadgeOverhang = 18.dp

@Composable
fun CenterTracingView(
    size: Dp,
    viewModel: AlphabetTracingViewModel
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {

        TracingPaper(Modifier.fillMaxSize()) {
            GuidelineCanvas(viewModel.uiState.mode)
        }

        TracingCanvas(viewModel)
    }
}

@Composable
fun RightImageWordView(
    modifier: Modifier = Modifier,
    imageRes: Int?,
    word: String?,
    wordColor: Color = Color(0xFF3B82F6),
    cardFraction: Float = 0.5f
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {

        if (imageRes != null && word != null) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TracingCard(Modifier.fillMaxHeight(cardFraction)) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = word,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Spacer(modifier = Modifier.height(Dimens16))

                TracingPill(text = word, color = wordColor)
            }
        }
    }
}