package com.example.myapplication.main.common.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import com.example.myapplication.main.common.PhonicsPlayPalette
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.phonicsPressBounce
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.SheetIconCircle
import com.example.myapplication.ui.theme.AppDimens.SheetIconSizeLg
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Parental gate overlay — shown before purchase screens.
 * Required by Apple Kids category guidelines.
 *
 * Presents a simple addition question. Wrong answer → shake + regenerate.
 * Correct answer → calls [onPassed].
 */
@Composable
fun ParentalGateDialog(
    onPassed: () -> Unit,
    onCancelled: () -> Unit
) {
    var num1 by remember { mutableStateOf(Random.nextInt(2, 10)) }
    var num2 by remember { mutableStateOf(Random.nextInt(2, 10)) }
    var options by remember { mutableStateOf(generateOptions(num1 + num2)) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun regenerate() {
        num1 = Random.nextInt(2, 10)
        num2 = Random.nextInt(2, 10)
        options = generateOptions(num1 + num2)
    }

    fun handleAnswer(selected: Int) {
        if (selected == num1 + num2) {
            onPassed()
        } else {
            scope.launch {
                // Shake animation
                repeat(4) { i ->
                    shakeOffset.animateTo(
                        targetValue = if (i % 2 == 0) 12f else -12f,
                        animationSpec = tween(durationMillis = 80)
                    )
                }
                shakeOffset.animateTo(0f, animationSpec = tween(80))
                delay(100)
                regenerate()
            }
        }
    }

    // Phone Back = Cancel
    BackHandler { onCancelled() }

    // Scrim + centered candy card (landscape: question on the left, answer tiles on the right)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { },
        contentAlignment = Alignment.Center
    ) {
        // Portrait: the question sits above the answer tiles instead of beside them.
        val portrait = maxHeight > maxWidth
        AdaptiveRow(
            portrait = portrait,
            spacing = if (portrait) 16.dp else 24.dp,
            modifier = Modifier
                .widthIn(max = 640.dp)
                .padding(horizontal = Dimens24)
                .padding(bottom = 8.dp)
                .flashCard(PlayPalette.Purple, corner = 28.dp, lipSize = 8.dp)
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) { first ->
            // Left: lock, title, the question
            Column(
                modifier = first,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Brush.verticalGradient(listOf(Color(0xFFB794FF), PlayPalette.Purple)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("🔒", fontSize = 22.sp) }
                    Text(
                        "For Parents",
                        style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                        color = PlayPalette.Ink
                    )
                }
                Text(
                    "Solve this to continue",
                    style = MaterialTheme.typography.bodyMedium.scaled().baloo(),
                    color = Color(0xFF6B7A8C)
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer { translationX = shakeOffset.value }
                        .padding(top = 6.dp, bottom = 6.dp)
                        .drawBehind { drawRoundRect(Color(0xFFD9D3EC), Offset(0f, 6.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF1EEF9))
                        .padding(horizontal = 22.dp, vertical = 8.dp)
                ) {
                    Text(
                        "$num1 + $num2 = ?",
                        style = MaterialTheme.typography.headlineMedium.scaled().baloo(),
                        fontSize = 40.sp,
                        color = Color(0xFF3B3560),
                        maxLines = 1
                    )
                }
            }

            // Right: three candy answer tiles + cancel
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.forEachIndexed { i, option ->
                        val tint = PhonicsPlayPalette[i % PhonicsPlayPalette.size]
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .phonicsPressBounce { handleAnswer(option) }
                                .padding(bottom = 5.dp)
                                .drawBehind { drawRoundRect(lerp(tint, Color.Black, 0.25f), Offset(0f, 5.dp.toPx()), size, CornerRadius(18.dp.toPx())) }
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(lerp(tint, Color.White, 0.16f), tint)))
                                .size(width = 64.dp, height = 60.dp)
                        ) {
                            Text(
                                "$option",
                                style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                                color = Color.White
                            )
                        }
                    }
                }
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                    color = Color(0xFF8A94A6),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFF1EEF9))
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onCancelled() }
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun generateOptions(correct: Int): List<Int> {
    val set = mutableSetOf(correct)
    while (set.size < 3) {
        val wrong = correct + Random.nextInt(-5, 6)
        if (wrong > 0 && wrong != correct) set.add(wrong)
    }
    return set.shuffled()
}
