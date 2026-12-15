package com.example.myapplication.main.common

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration

/**
 * True while the device is held upright. The activity handles rotation itself (see the manifest),
 * so this flips without recreating anything: a screen that reads it keeps its state and just
 * switches between its portrait and landscape arrangement.
 */
@Composable
fun isPortraitNow(): Boolean = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

// ── Two-panel split ─────────────────────────────────────────────────────────────────────────────
//
// Many landscape screens are "info on the left, action card on the right" (a Row with weights).
// SplitPanels lays the same two children side by side when the screen is wide and one above the
// other when it is tall, using the same weights. It is one Layout, not a Row/Column switch, so the
// children keep their identity (and their state) when the device is rotated.

interface PanelScope {
    /** Share of the width (landscape) or height (portrait) this panel takes. A portrait weight of 0 wraps the content. */
    fun Modifier.panelWeight(weight: Float, portraitWeight: Float = weight): Modifier
}

private data class PanelWeightData(val weight: Float, val portraitWeight: Float)

private class PanelWeightModifier(private val weight: Float, private val portraitWeight: Float) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = PanelWeightData(weight, portraitWeight)
}

private object PanelScopeImpl : PanelScope {
    override fun Modifier.panelWeight(weight: Float, portraitWeight: Float): Modifier = this.then(PanelWeightModifier(weight, portraitWeight))
}

@Composable
fun SplitPanels(
    modifier: Modifier = Modifier,
    spacing: Dp = 0.dp,
    content: @Composable PanelScope.() -> Unit,
) {
    Layout(
        modifier = modifier,
        content = { PanelScopeImpl.content() },
    ) { measurables, constraints ->
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val portrait = h > w
        val weights = measurables.map { m -> (m.parentData as? PanelWeightData)?.let { if (portrait) it.portraitWeight else it.weight } ?: 1f }
        val gap = spacing.roundToPx()
        val gaps = gap * (measurables.size - 1).coerceAtLeast(0)
        // a portrait weight of 0 means "as tall as its content", capped at 70% of the screen
        val natural = measurables.mapIndexed { i, m ->
            if (portrait && weights[i] <= 0f) m.maxIntrinsicHeight(w).coerceAtMost(((h - gaps) * 0.7f).toInt()) else 0
        }
        val total = weights.sum().coerceAtLeast(0.0001f)
        val rest = (h - gaps - natural.sum()).coerceAtLeast(0)
        val placeables = measurables.mapIndexed { i, m ->
            val share = weights[i] / total
            val c = if (portrait) {
                val ph = if (weights[i] <= 0f) natural[i] else (rest * share).toInt()
                Constraints.fixed(w, ph)
            } else {
                val pw = ((w - gaps) * share).toInt()
                Constraints.fixed(pw, h)
            }
            m.measure(c)
        }
        layout(w, h) {
            var pos = 0
            placeables.forEach { p ->
                if (portrait) { p.placeRelative(0, pos); pos += p.height + gap } else { p.placeRelative(pos, 0); pos += p.width + gap }
            }
        }
    }
}


// ── Card faces that follow the wall ────────────────────────────────────────────────────────────

/** Colour of the wall behind the current phonics screen (set by PlayWallBackdrop). */
object WallTint {
    var bottom: Color by mutableStateOf(Color(0xFFC4EBCB))
}

/**
 * Face colour for a card standing on the wall. Portrait tints it from the wall so the card belongs to the
 * screen; landscape keeps whatever it used before ([landscape], white by default), so it never changes.
 */
@Composable
fun wallFace(landscape: Color = Color.White, mix: Float = 0.86f): Color =
    if (isPortraitNow()) lerp(WallTint.bottom, Color.White, mix) else landscape

/** Same idea for a brush-built face. */
@Composable
fun wallFaceBrush(landscape: Brush, mix: Float = 0.86f): Brush =
    if (isPortraitNow()) lerp(WallTint.bottom, Color.White, mix).let { Brush.verticalGradient(listOf(it, it)) } else landscape
