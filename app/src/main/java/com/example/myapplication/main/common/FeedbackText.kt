package com.example.myapplication.main.common

import androidx.compose.foundation.layout.Column
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import com.example.myapplication.ui.theme.AppDimens
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.utils.extensions.scaled

@Composable
fun FeedbackText(
    title: String?,
    subtitle: String?,
    isSuccess: Boolean,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {

        // Before an answer there is no text yet: unseen lines hold the height, so nothing moves when it shows.
        (title ?: " ").let { text ->
            // Soft green/coral badge that pops in each time a new answer is checked.
            val pop = remember { Animatable(1f) }
            LaunchedEffect(title, isVisible) {
                if (isVisible) {
                    pop.snapTo(0.6f)
                    pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 500f))
                }
            }
            val tint = if (isSuccess) PlayPalette.Green else PlayPalette.Coral
            Text(
                text = text,
                color = if (isSuccess) Color(0xFF23984C) else Color(0xFFD94A3D),
                style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                modifier = Modifier
                    .alpha(if (isVisible) 1f else 0f)
                    .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                    .background(tint.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = Dimens12, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(AppDimens.Dimens2))

        (subtitle?.takeIf { it.isNotEmpty() } ?: " ").let { text ->
            Text(
                text = AnnotatedString.fromHtml(text),
                color = Color.Black,
                style = MaterialTheme.typography.bodyMedium.scaled(),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.alpha(if (isVisible) 1f else 0f)
            )
        }

        Spacer(modifier = Modifier.height(Dimens16))
    }
}