package com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.common_ui.lesson

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import com.example.myapplication.ui.theme.baloo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.myapplication.main.common.flashCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.GrammarExampleModel
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.utils.extensions.scaled

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarExamplesSection(
    examples: List<GrammarExampleModel>,
    cardColor: Color,
    size: Dp,
    padding: Dp,
    isSmallText: Boolean = false,
    modifier : Modifier = Modifier,
    themed: Boolean = false, // the flash-card look (only the pages that opted in)
    onExampleClick: (GrammarExampleModel) -> Unit,
) {
    if (isPortraitNow()) {
        // Upright: no sideways strip - the examples wrap into a grid so every one is visible, with bigger pictures
        BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            val columns = 4
            val gap = 4.dp
            // each card sits in a Dimens4 margin on both sides
            val cardWidth = (maxWidth - gap * (columns - 1) - Dimens4 * 2 * columns) / columns
            // rows of exactly four equal cards (weights, so rounding can never push the fourth one down)
            Column(verticalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.fillMaxWidth()) {
                examples.chunked(columns).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { example ->
                            GrammarExampleCard(
                                example = example,
                                cardColor = cardColor,
                                size = cardWidth,
                                padding = padding,
                                isSmallText = isSmallText,
                                themed = themed,
                                modifier = Modifier.weight(1f),
                                onExampleClick = onExampleClick
                            )
                        }
                        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        return
    }
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens6)
    ) {
        items(examples) { example ->
            GrammarExampleCard(
                example = example,
                cardColor = cardColor,
                size = size,
                padding = padding,
                isSmallText = isSmallText,
                themed = themed,
                onExampleClick = onExampleClick
            )
        }
    }
}

/** One tappable example card: the picture over the word, with a small play badge in the corner. */
@Composable
private fun GrammarExampleCard(
    example: GrammarExampleModel,
    cardColor: Color,
    size: Dp,
    padding: Dp,
    isSmallText: Boolean,
    themed: Boolean,
    modifier: Modifier = Modifier,
    onExampleClick: (GrammarExampleModel) -> Unit,
) {
    Box(
        modifier = modifier
            .padding(Dimens4)
            .clip(RoundedCornerShape(Dimens16))
            .clickable {
                onExampleClick(example)
            }) {
        Column(
            modifier = (if (themed) Modifier.padding(bottom = 6.dp).flashCard(cardColor, Dimens16)
            else Modifier
                .clip(RoundedCornerShape(Dimens16))
                .background(cardColor.copy(alpha = 0.30f)))
                .padding(vertical = Dimens8), horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(example.media), contentDescription = null, modifier = Modifier
                    .size(size)
                    .padding(horizontal = padding)
            )

            Spacer(modifier = Modifier.height(Dimens8))

            Text(
                text = example.name, style = (if (isSmallText) MaterialTheme.typography.bodyMedium.scaled() else MaterialTheme.typography.titleMedium.scaled()).baloo()
            )
        }

        Box(
            modifier = Modifier
                .align(
                    if (padding == 0.dp) {
                        Alignment.TopStart
                    } else {
                        Alignment.TopEnd
                    }
                )
                .padding(6.dp)
                .clip(CircleShape)
                .background(if (themed) cardColor else Color.White.copy(alpha = 0.8f))
                .padding(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = if (themed) Color.White else Color.Black, modifier = Modifier.size(12.dp)
            )
        }
    }
}
