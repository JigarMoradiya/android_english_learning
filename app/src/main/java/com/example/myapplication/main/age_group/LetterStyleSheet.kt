package com.example.myapplication.main.age_group

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.LetterMode
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled

private val Title = Color(0xFF3B2A86)
private val Subtitle = Color(0xFF5B6B8C)

/** Big letters: red, orange, yellow. Small letters: green, blue, purple. (face, lip) */
private val BigBlocks = listOf(Color(0xFFF2605B) to Color(0xFFC23B3B), Color(0xFFFB923C) to Color(0xFFC96A10), Color(0xFFF5B915) to Color(0xFFB98900))
private val SmallBlocks = listOf(Color(0xFF3CB66A) to Color(0xFF23854A), Color(0xFF3B9CEB) to Color(0xFF1F6FB8), Color(0xFF8B5CF6) to Color(0xFF5A34B8))

/**
 * "Pick your letters" — the sheet before Arrange in Sequence: the bear peeks over a sea-themed panel with two
 * toy-block choices and a big Let's Go.
 */
@Composable
fun LetterStyleSheet(
    selectedMode: LetterMode,
    onModeSelected: (LetterMode) -> Unit,
    onStart: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    // a wavy top edge: round bumps along the panel
    val wave = remember(density) {
        GenericShape { size, _ ->
            val bump = with(density) { 12.dp.toPx() }
            val corner = with(density) { 28.dp.toPx() }
            val count = (size.width / with(density) { 56.dp.toPx() }).toInt().coerceAtLeast(4)
            val step = (size.width - 2 * corner) / count
            moveTo(0f, size.height)
            lineTo(0f, bump + corner)
            quadraticTo(0f, bump, corner, bump)
            repeat(count) { i ->
                val x = corner + i * step
                quadraticTo(x + step / 2, if (i % 2 == 0) -bump * 0.6f else bump * 1.6f, x + step, bump)
            }
            quadraticTo(size.width, bump, size.width, bump + corner)
            lineTo(size.width, size.height)
            close()
        }
    }

    Box(modifier) {
        // drawn before the panel, so only the head and shoulders show above it
        Image(
            painter = painterResource(R.drawable._mascot_),
            contentDescription = null,
            modifier = Modifier.padding(start = 26.dp).height(116.dp).width(100.dp)
        )
        Box(
            Modifier
                .padding(top = 58.dp)
                .fillMaxWidth()
                .clip(wave)
                .background(Color(0xFFEAF8FF))
                // taps on the panel must not reach the dimmed screen behind, which closes the sheet
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { }
        ) {
            SeaFloor(Modifier.matchParentSize())
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())   // very short screens: nothing is lost
                    .padding(horizontal = 16.dp)
                    .padding(top = 24.dp, bottom = 20.dp)
            ) {
                Text(
                    stringResource(R.string.pick_your_letters),
                    style = MaterialTheme.typography.headlineSmall.scaled().baloo(),
                    color = Title
                )
                Text(
                    stringResource(R.string.then_put_them_in_order),
                    style = MaterialTheme.typography.bodyMedium.scaled(),
                    color = Subtitle
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    LetterMode.entries.forEach { mode ->
                        LetterChoice(mode, selectedMode == mode, Modifier.weight(1f)) { onModeSelected(mode) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .width(240.dp)
                        .candyCard(Color(0xFF1D7A3E), face = Color(0xFF2FAE5F), corner = 50.dp, lipSize = 6.dp)
                        .clickable(onClick = onStart)
                        .padding(vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.lets_go), style = MaterialTheme.typography.titleLarge.scaled().baloo(), color = Color.White)
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 20.dp, end = 12.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onClose)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close), tint = Title, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun LetterChoice(mode: LetterMode, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val big = mode == LetterMode.UPPERCASE
    val letters = if (big) listOf("A", "B", "C") else listOf("a", "b", "c")
    val colors = if (big) BigBlocks else SmallBlocks

    Box(modifier) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .offset(y = if (selected) (-3).dp else 0.dp)
                .candyCard(
                    lip = if (selected) Color(0xFFD9720F) else Color(0xFFC9D9EC),
                    face = if (selected) Color(0xFFFFF6D6) else Color.White,
                    corner = 22.dp, lipSize = if (selected) 8.dp else 6.dp
                )
                .border(if (selected) 4.dp else 0.dp, if (selected) Color(0xFFFB923C) else Color.Transparent, RoundedCornerShape(22.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            val block = min(52.dp, (maxWidth - 12.dp) / 3)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    letters.forEachIndexed { i, letter ->
                        // the middle block sits a little higher, like a stack of toys
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(y = if (i == 1) (-4).dp else 0.dp)
                                .size(block)
                                .candyCard(colors[i].second, face = colors[i].first, corner = 12.dp, lipSize = 5.dp)
                        ) {
                            Text(letter, style = MaterialTheme.typography.headlineMedium.baloo().copy(fontSize = 26.sp, lineHeight = 30.sp), color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(if (big) R.string.big_letters else R.string.small_letters),
                    style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                    color = Title,
                    maxLines = 1
                )
            }
        }
        if (selected) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-10).dp)
                    .size(32.dp)
                    .background(Color(0xFF2FAE5F), CircleShape)
                    .border(3.dp, Color.White, CircleShape)
            ) {
                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** Sand with a coral on the left and a weed on the right, along the bottom of the panel. */
@Composable
private fun SeaFloor(modifier: Modifier) {
    Canvas(modifier) {
        val top = size.height - 30.dp.toPx()
        val sand = Path().apply {
            moveTo(0f, top)
            quadraticTo(size.width * 0.12f, top - 14.dp.toPx(), size.width * 0.28f, top)
            quadraticTo(size.width * 0.44f, top + 14.dp.toPx(), size.width * 0.6f, top)
            quadraticTo(size.width * 0.8f, top - 12.dp.toPx(), size.width, top)
            lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(sand, Color(0xFFFBE3AE))
        fun plant(x: Float, color: Color) {
            val base = size.height - 6.dp.toPx()
            val stroke = 5.dp.toPx()
            drawLine(color, Offset(x, base), Offset(x, base - 26.dp.toPx()), stroke, StrokeCap.Round)
            val arm = Path().apply {
                moveTo(x - 10.dp.toPx(), base - 22.dp.toPx()); lineTo(x, base - 12.dp.toPx()); lineTo(x + 10.dp.toPx(), base - 26.dp.toPx())
            }
            drawPath(arm, color, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        plant(24.dp.toPx(), Color(0xFFFF8A65))
        plant(size.width - 24.dp.toPx(), Color(0xFFA97BF0))
    }
}
