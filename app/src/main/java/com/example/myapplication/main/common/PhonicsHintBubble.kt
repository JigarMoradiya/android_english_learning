package com.example.myapplication.main.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.abs
import kotlin.math.sin

/** The "Tap a ..." hint next to the bear before anything is selected: a white candy bubble with a pointing hand that nudges left. Same as iOS PhonicsHintBubble.swift. */
@Composable
fun PhonicsHintBubble(text: String, modifier: Modifier = Modifier) {
    val time by rememberSceneTime()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .padding(bottom = 5.dp)
            .flashCard(Color(0xFFFF8A3D), corner = 22.dp, lipSize = 5.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // upright the thing to tap is ABOVE the bubble, so the hand points up; landscape keeps pointing left
        val upright = com.example.myapplication.main.common.isPortraitNow()
        Text(
            if (upright) "👆" else "👈",
            style = MaterialTheme.typography.titleLarge.scaled(),
            modifier = Modifier.offset(x = if (upright) 0.dp else (-abs(sin(time * 2.2f)) * 8f).dp, y = if (upright) (-abs(sin(time * 2.2f)) * 8f).dp else 0.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.scaled().baloo(),
            color = PlayPalette.Ink,
            textAlign = TextAlign.Start
        )
    }
}
