package com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush as BrushIcon
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.coloringCard
import com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.view_model.BrushTexture
import com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.view_model.ColoringAlphabetsUiState
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens28
import com.example.myapplication.ui.theme.AppDimens.Dimens32
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.DimensColorCircles
import com.example.myapplication.ui.theme.realGradientBrushList

// Which family of brushes the tray is currently showing. Same 5 tools as
// the reference (crayon / paint / glitter / rainbow / stamp) — each one
// gets its own distinct color set (rainbow uses our real gradients; the
// rest are separate solid palettes so switching tools actually shows
// something different, not the same colors relabeled).
private enum class ColorToolType(val icon: ImageVector, val tint: Color, val texture: BrushTexture) {
    CRAYON(Icons.Filled.Palette, Color(0xFFE67639), BrushTexture.FLAT),
    PAINT(Icons.Filled.BrushIcon, Color(0xFF3674B5), BrushTexture.GRAIN),
    GLITTER(Icons.Filled.AutoAwesome, Color(0xFFD81B60), BrushTexture.SPARKLE),
    RAINBOW(Icons.Filled.Colorize, Color(0xFF8E24AA), BrushTexture.FLAT),
    STAMP(Icons.Filled.Star, Color(0xFF00897B), BrushTexture.DOTTED)
}

// Classic crayon-box colors
private val crayonColors = listOf(
    Color(0xFFEE4035), Color(0xFFF37736), Color(0xFFFDF498),
    Color(0xFF7BC043), Color(0xFF0392CF), Color(0xFF7558A5),
    Color(0xFF8C5A32), Color(0xFF2E2E2E), Color(0xFFF06292)
)

// Richer, deeper paint-tube colors
private val paintColors = listOf(
    Color(0xFFA31621), Color(0xFF0D5C63), Color(0xFF283350),
    Color(0xFF1B512D), Color(0xFFB08A2E), Color(0xFF6A1B4D),
    Color(0xFF274156), Color(0xFFC1440E), Color(0xFF5B7553)
)

// Shimmery metallic tones
private val glitterColors = listOf(
    Color(0xFFFFD700), Color(0xFFC0C0C0), Color(0xFFB76E79),
    Color(0xFFB9F2FF), Color(0xFFE0B0FF), Color(0xFFCD7F32),
    Color(0xFF50C878), Color(0xFFFF66CC), Color(0xFFF5F5F5)
)

// Soft pastel sticker tones
private val stampColors = listOf(
    Color(0xFFFFD1DC), Color(0xFFAEC6CF), Color(0xFFFFF5BA),
    Color(0xFFBFEFBF), Color(0xFFD7BFFF), Color(0xFFFFDAB9),
    Color(0xFFB5EAD7), Color(0xFFC7CEEA), Color(0xFFFFE5EC)
)

// A drawer-style panel attached to the side of the canvas: a scrollable
// tray of swatches on the left, and brush-type category icons on the right
// that switch what the tray shows — same shape as reference coloring apps,
// using system icons as stand-ins until real crayon/brush artwork exists.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColoringColorRail(
    state: ColoringAlphabetsUiState,
    onBrushSelect: (Brush, BrushTexture) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTool by remember { mutableStateOf(ColorToolType.CRAYON) }
    val isSelectedEraser = state.isEraser
    val selectedBrush = state.selectedBrush

    fun brushesFor(tool: ColorToolType) = when (tool) {
        ColorToolType.RAINBOW -> realGradientBrushList
        ColorToolType.CRAYON -> crayonColors.map { Brush.linearGradient(listOf(it, it)) }
        ColorToolType.PAINT -> paintColors.map { Brush.linearGradient(listOf(it, it)) }
        ColorToolType.GLITTER -> glitterColors.map { Brush.linearGradient(listOf(it, it)) }
        ColorToolType.STAMP -> stampColors.map { Brush.linearGradient(listOf(it, it)) }
    }

    val trayBrushes = brushesFor(selectedTool)

    // Default tool's brush never got pushed to the ViewModel on first show
    // (only tapping a category or a swatch did), so nothing in the tray
    // matched state.selectedBrush and no swatch looked selected at launch.
    LaunchedEffect(Unit) {
        onBrushSelect(trayBrushes.first(), selectedTool.texture)
    }

    @Composable
    fun Swatch(brush: Brush, size: Dp = DimensColorCircles) {
        val isSelected = !isSelectedEraser && brush == selectedBrush

        val innerSize by animateDpAsState(
            targetValue = if (isSelected) size else minOf(Dimens28, size - 6.dp),
            label = ""
        )
        val alphaValue = if (isSelectedEraser) 0.4f else 1f

        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .alpha(alphaValue)
                    .clip(CircleShape)
                    .background(brush)
                    // A faint rim keeps pale swatches visible on the white palette; the picked one gets a dark ring
                    .border(
                        if (isSelected) 3.dp else 1.dp,
                        if (isSelected) Color(0xFF2E1F5E) else Color.Black.copy(alpha = 0.14f),
                        CircleShape
                    )
                    .clickable { onBrushSelect(brush, selectedTool.texture) }
            )
        }
    }

    @Composable
    fun ToolButton(tool: ColorToolType, boxSize: Dp, iconSize: Dp) {
        val isSelected = tool == selectedTool
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(CircleShape)
                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFF1EEFA))
                .clickable {
                    selectedTool = tool
                    // Switching category left the old brush selected even
                    // though it belongs to a different palette, so no swatch
                    // in the new tray showed as selected — pick its first
                    // color right away so one is always highlighted.
                    brushesFor(tool).firstOrNull()?.let { onBrushSelect(it, tool.texture) }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else tool.tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }

    if (isPortraitNow()) {
        // Upright: a palette under the canvas. Brush types in one row, the swatches wrapped into two rows below it,
        // so every colour is visible without scrolling. (Same state as the side rail: the tool and brush survive rotation.)
        Column(
            modifier = modifier
                .coloringCard(Dimens16, 6.dp)   // a white paint palette
                .padding(horizontal = Dimens8, vertical = Dimens6),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // brush types: one centred row, hugging its content
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens16, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ColorToolType.entries.forEach { tool -> ToolButton(tool, 40.dp, 22.dp) }
            }
            // swatches: always one row, tightly spaced and centred; each dot shrinks so every colour fits the width
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val gap = 2.dp
                val dot = minOf(DimensColorCircles, (maxWidth - gap * (trayBrushes.size - 1)) / trayBrushes.size)
                Row(
                    modifier = Modifier
                        .widthIn(min = maxWidth)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    trayBrushes.forEach { brush -> Swatch(brush, dot) }
                }
            }
        }
    } else {
    Row(
        modifier = modifier
            .coloringCard(Dimens16, 6.dp)   // a white paint palette
            .padding(Dimens6),
        horizontalArrangement = Arrangement.spacedBy(Dimens6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tray of swatches for the selected brush type
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = Dimens8),
            verticalArrangement = Arrangement.spacedBy(Dimens8),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            trayBrushes.forEach { brush -> Swatch(brush) }
        }

        // Brush-type selector
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens8),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ColorToolType.entries.forEach { tool -> ToolButton(tool, Dimens32, 18.dp) }
        }
    }
    }
}
