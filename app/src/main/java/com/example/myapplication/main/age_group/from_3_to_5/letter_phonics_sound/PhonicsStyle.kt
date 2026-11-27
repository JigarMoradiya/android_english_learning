package com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.contactShadow

// Letter Phonics Sound on a periwinkle wall and a wooden table: white candy cards with a lavender lip,
// colourful candy letter tiles, a round candy speaker button. Same family as the other Letter games.

/** Candy colours for the letter tiles (shared by the learn grid and the practice answers). */
val PhonicsCandy = listOf(
    Color(0xFFFF6F91), Color(0xFF4DA3FF), Color(0xFFFFB02E), Color(0xFF3CCF6E), Color(0xFF9C5BD6), Color(0xFFFF8A3D)
)

fun phonicsCandyFor(letter: String): Color = PhonicsCandy[((letter.firstOrNull()?.code ?: 0)).mod(PhonicsCandy.size)]

/** A white card standing on the table, with a lavender lip underneath. */
fun Modifier.phonicsCard(corner: Dp = 20.dp, lip: Dp = 6.dp): Modifier = this
    .contactShadow()
    .drawBehind { drawRoundRect(Color(0xFFC9CEF0), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF1F2FF))))

/** A candy tile in [color]: lit face and a darker lip underneath. */
fun Modifier.phonicsTile(color: Color, corner: Dp, lip: Dp = 5.dp): Modifier = this
    .drawBehind { drawRoundRect(lerp(color, Color.Black, 0.3f), Offset(0f, lip.toPx()), size, CornerRadius(corner.toPx())) }
    .clip(RoundedCornerShape(corner))
    .background(Brush.verticalGradient(listOf(lerp(color, Color.White, 0.3f), color)))
