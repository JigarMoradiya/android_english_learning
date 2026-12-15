package com.example.myapplication.main.common.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/**
 * True while the sheet is shown on a portrait screen. Provided by [KidsBottomSheet]; the sheet
 * contents read it to stack their two landscape columns on top of each other.
 */
val LocalSheetPortrait = compositionLocalOf { false }

/**
 * A row in landscape and a centred column in portrait. In landscape it is exactly the
 * `Row(spacedBy, CenterVertically)` it replaces; [first] is `weight(1f)` there and plain in a column.
 */
@Composable
fun AdaptiveRow(
    portrait: Boolean,
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable (first: Modifier) -> Unit
) {
    if (portrait) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) { content(Modifier) }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) { content(Modifier.weight(1f)) }
    }
}
