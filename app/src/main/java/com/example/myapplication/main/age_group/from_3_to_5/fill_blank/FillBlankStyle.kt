package com.example.myapplication.main.age_group.from_3_to_5.fill_blank

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.utils.extensions.scaled

// Fill the Blank setup in the same sunny garden as the game: candy cards on the grass, a green lip under each.

/** A candy card in [color], with a darker green-tinted lip and a soft shadow. */
fun Modifier.gardenCard(color: Color, corner: Dp = 14.dp, lip: Dp = 6.dp): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(lerp(color, Color(0xFF2F6B2A), 0.4f), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(color)

/** A section heading on a white pill, so it reads on the sky and grass. */
@Composable
fun GardenSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.scaled(),
        fontWeight = FontWeight.Bold,
        color = Color(0xFF2E5A1C),
        modifier = modifier.padding(bottom = 4.dp).gardenCard(Color.White, 50.dp, 4.dp).padding(horizontal = 18.dp, vertical = 3.dp)
    )
}

/** A small white badge with a check in [accent] at the top-right corner of the picked card. */
fun Modifier.pickedBadge(accent: Color, show: Boolean): Modifier = if (!show) this else this.drawWithContent {
    drawContent()
    val r = 11.dp.toPx()
    val c = Offset(size.width - r - 6.dp.toPx(), r + 6.dp.toPx())
    drawCircle(Color.White, r, c)
    val check = Path().apply {
        moveTo(c.x - r * 0.45f, c.y + r * 0.02f)
        lineTo(c.x - r * 0.1f, c.y + r * 0.4f)
        lineTo(c.x + r * 0.5f, c.y - r * 0.32f)
    }
    drawPath(check, accent, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}
