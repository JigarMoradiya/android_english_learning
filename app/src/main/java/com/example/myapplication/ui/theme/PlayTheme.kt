package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

// One palette for the playful redesign (same values as iOS PlayPalette and the
// Phonics Carnival prototype). Screens stay light so existing dark text reads well.
object PlayPalette {
    val Ink = Color(0xFF2E1F5E)
    val Purple = Color(0xFF6C4CF1)
    val PurpleDark = Color(0xFF4527B8)
    val PurpleLight = Color(0xFFE9E3FF)
    val PurpleLip = Color(0xFFD2C7FF)
    val Coral = Color(0xFFFF6B5E)
    val Sun = Color(0xFFFFC93C)
    val Green = Color(0xFF3CCF6E)
    val Sky = Color(0xFF2FA3E6)
    val Cream = Color(0xFFFFF6E6)
}

// Depth of the darker "lip" under every candy button; pressing sinks the button into it.
val PlayButtonLip = 4.dp

// The playful game screens used Baloo 2 (rounded); an English-learning app needs clear, standard
// letterforms, so this family is now Lexend Deca like the rest of the app. (Name kept so call sites stay.)
val BalooFamily = FontFamily(
    Font(R.font.font_extra_bold, FontWeight.ExtraBold),
    Font(R.font.font_medium, FontWeight.Medium),
    Font(R.font.font_bold, FontWeight.Bold),
)

// Baloo has tall built-in line spacing; trim it so labels sit centred in pills.
fun TextStyle.baloo(weight: FontWeight = FontWeight.ExtraBold): TextStyle = copy(
    fontFamily = BalooFamily,
    fontWeight = weight,
    lineHeight = fontSize * 1.15f,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
)
