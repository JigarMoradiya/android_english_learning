package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// 🔴 solid (using gradient) — the "crayon" tray in the color rail
val solidBrushList = listOf(
    Brush.linearGradient(listOf(Color(0xFFF44336),Color(0xFFF44336))),
    Brush.linearGradient(listOf(Color(0xFF9C27B0),Color(0xFF9C27B0))),
    Brush.linearGradient(listOf(Color(0xFF673AB7),Color(0xFF673AB7))),
    Brush.linearGradient(listOf(Color(0xFF3F51B5),Color(0xFF3F51B5))),
    Brush.linearGradient(listOf(Color(0xFF00BCD4),Color(0xFF00BCD4))),
    Brush.linearGradient(listOf(Color(0xFF4CAF50),Color(0xFF4CAF50))),
    Brush.linearGradient(listOf(Color(0xFF8BC34A),Color(0xFF8BC34A))),
    Brush.linearGradient(listOf(Color(0xFFFFEB3B),Color(0xFFFFEB3B))),
    Brush.linearGradient(listOf(Color(0xFFFF9800),Color(0xFFFF9800))),
    Brush.linearGradient(listOf(Color(0xFFFF5722),Color(0xFFFF5722))),
)

// 🌈 real gradients — the "rainbow" tray in the color rail. Kept identical
// (same hex pairs, same order) to iOS's paletteOptions in
// MainColoringAlphabetView.swift so the rainbow category looks the same on
// both platforms.
val realGradientBrushList = listOf(
    Brush.linearGradient(listOf(Color(0xFFFF0700), Color(0xFF5623B0))),
    Brush.linearGradient(listOf(Color(0xFF1F35B0), Color(0xFFD03066))),
    Brush.linearGradient(listOf(Color(0xFF3199F5), Color(0xFF08867B))),
    Brush.linearGradient(listOf(Color(0xFFCDDC39), Color(0xFF4CAF50))),
    Brush.linearGradient(listOf(Color(0xFFFFEB3B), Color(0xFFFF5722))),
    Brush.linearGradient(listOf(Color(0xFF43A047), Color(0xFFFB8C00))),
    Brush.linearGradient(listOf(Color(0xFFFF6EC7), Color(0xFF7B2FF7))),
    Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF2979FF))),
    Brush.linearGradient(listOf(Color(0xFFFFB300), Color(0xFFFF3D00))),
    Brush.linearGradient(listOf(Color(0xFF00E5A0), Color(0xFF00B8D4))),
)

val gradientBrushList = solidBrushList + realGradientBrushList
val colorList = listOf(
    Color(0xFFF44336),
    Color(0xFFE91E63),
    Color(0xFF9C27B0),
    Color(0xFF673AB7),
    Color(0xFF3F51B5),
    Color(0xFF2196F3),
    Color(0xFF03A9F4),
    Color(0xFF00BCD4),
    Color(0xFF009688),
    Color(0xFF4CAF50),
    Color(0xFF8BC34A),
    Color(0xFFCDDC39),
    Color(0xFFFFEB3B),
    Color(0xFFFFC107),
    Color(0xFFFF9800),
    Color(0xFFFF5722),
)
val randomButtonType = listOf(
    ButtonType.BLUE,
    ButtonType.PINK,
    ButtonType.ORANGE,
    ButtonType.PURPLE,
    ButtonType.GREEN,
    ButtonType.RED,
    ButtonType.TEAL,
).random()
enum class ButtonType {
    BLUE,
    PINK,
    ORANGE,
    PURPLE,
    GREEN,
    RED,
    TEAL,
    NEGATIVE,
    DISABLE,
    POSITIVE,
    OPTIONS,
}

data class ButtonColors(
    val base: Color,
    val gradient: Brush
)

// Candy buttons: lighter top → main colour, with a darker `base` lip underneath.
// Every type sits on the shared PlayPalette so screens never clash.
private fun candy(top: Long, main: Long, lip: Long) = ButtonColors(
    base = Color(lip),
    gradient = Brush.verticalGradient(listOf(Color(top), Color(main)))
)

fun getButtonColors(type: ButtonType): ButtonColors {
    return when (type) {
        ButtonType.BLUE -> candy(0xFF6FCBF7, 0xFF2FA3E6, 0xFF1B7DBF)
        ButtonType.PINK -> candy(0xFFFF9DC0, 0xFFF2649A, 0xFFC9447A)
        ButtonType.ORANGE -> candy(0xFFFFB259, 0xFFFF8A1F, 0xFFD16A00)
        ButtonType.PURPLE -> candy(0xFF8E74F7, 0xFF6C4CF1, 0xFF4527B8)
        ButtonType.GREEN, ButtonType.POSITIVE -> candy(0xFF66DE8F, 0xFF3CCF6E, 0xFF23984C)
        ButtonType.TEAL -> candy(0xFF5ED9CF, 0xFF22B8AD, 0xFF168A82)
        ButtonType.RED -> candy(0xFFFF8D80, 0xFFFF6B5E, 0xFFD94A3D)
        ButtonType.NEGATIVE -> candy(0xFFA7A3B8, 0xFF8A85A0, 0xFF5F5A78)
        ButtonType.DISABLE -> candy(0xFFDCE0E7, 0xFFC9CED8, 0xFF8A94A3)
        ButtonType.OPTIONS -> candy(0xFFFFFFFF, 0xFFF6F3FF, 0xFFD2C7FF)
    }
}

fun colorFromWord(name: String): Color {
    return when (name.lowercase()) {
        "red" -> Color(0xFFFF0000)
        "blue" -> Color(0xFF3F51B5)
        "sky blue" -> Color(0xFF03A9F4)
        "yellow" -> Color(0xFFFFEB3B)
        "green" -> Color(0xFF4CAF50)
        "purple" -> Color(0xFF673AB7)
        "orange" -> Color(0xFFFF5722)
        "pink" -> Color(0xFFE91E63)
        "brown" -> Color(0xFF795548)
        "black" -> Color(0xFF000000)
        "white" -> Color(0xFFFFFFFF)
        "gray", "grey" -> Color(0xFF9E9E9E)
        "navy" -> Color(0xFF001F6B)
        "crimson" -> Color(0xFFDC143C)
        "scarlet" -> Color(0xFFFF2400)
        "turquoise" -> Color(0xFF40E0D0)
        "violet" -> Color(0xFF9400D3)
        "beige" -> Color(0xFFF5F5DC)
        else -> Color.Gray.copy(alpha = 0.5f)
    }
}
