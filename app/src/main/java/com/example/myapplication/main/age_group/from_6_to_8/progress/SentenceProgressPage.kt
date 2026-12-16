package com.example.myapplication.main.age_group.from_6_to_8.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.filled.Star
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.loader.SentenceProgressSummary
import com.example.myapplication.main.age_group.from_6_to_8.progress.view_model.SentenceProgressViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import androidx.compose.material3.MaterialTheme
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun SentenceProgressPage(
    navController: NavController,
    viewModel: SentenceProgressViewModel = hiltViewModel()
) {
    val summary: SentenceProgressSummary = viewModel.summary
    val accent = Color(0xFF5532D2)
    val ink = Color(0xFF2A1B6B)
    val soft = Color(0xFF6B5FA8)
    val lip = Color(0xFFC9B8FF)

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFEAF0FF), bottom = Color(0xFFD3DCFB))

        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    title = stringResource(R.string.my_progress),
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )
            }

            val dayLabels = remember {
                (0..6).map { i ->
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.DAY_OF_YEAR, -(6 - i))
                    SimpleDateFormat("EEEEE", Locale.getDefault()).format(cal.time)
                }
            }

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens16),
                verticalArrangement = Arrangement.spacedBy(Dimens16)
            ) {

                // Hero — total activities
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .candyCard(Color(0xFF3B1FA3), face = accent, corner = 22.dp, lipSize = 5.dp)
                        .padding(horizontal = Dimens16, vertical = Dimens12),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏅", fontSize = 38.sp)
                    Spacer(Modifier.width(Dimens12))
                    Column {
                        Text(
                            "${summary.totalActivities}",
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium.scaled().baloo()
                        )
                        Text(
                            "activities completed",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.titleSmall.scaled().baloo()
                        )
                    }
                }

                // Last 7 days trend
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .candyCard(lip, corner = 22.dp, lipSize = 5.dp)
                        .padding(horizontal = Dimens16, vertical = Dimens12),
                    verticalArrangement = Arrangement.spacedBy(Dimens8)
                ) {
                    Text("Last 7 days", color = ink, style = MaterialTheme.typography.titleMedium.scaled().baloo())
                    val maxC = (summary.last7DayCounts.maxOrNull() ?: 1).coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens8),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        summary.last7DayCounts.forEachIndexed { i, c ->
                            val isToday = i == 6
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text("$c",
                                    color = if (isToday) accent else soft,
                                    style = MaterialTheme.typography.labelMedium.scaled().baloo())
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((c.toFloat() / maxC * (if (isPortraitNow()) 100f else 64f) + 4f).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isToday) accent else Color(0xFFD5CBF7))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(dayLabels[i], color = soft, style = MaterialTheme.typography.labelSmall.scaled().baloo())
                            }
                        }
                    }
                }

                // Per-module breakdown
                summary.perModule.forEach { m ->
                    val pct = (m.bestAccuracy * 100).toInt()
                    val pillColor = when {
                        pct >= 80 -> Color(0xFF2E7D32)
                        pct >= 50 -> Color(0xFFE67E00)
                        else -> soft
                    }
                    if (isPortraitNow()) {
                        // upright: title on top, the two accuracy pills on a line of their own
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .candyCard(lip, corner = 20.dp, lipSize = 4.dp)
                                .padding(horizontal = Dimens16, vertical = Dimens12),
                            verticalArrangement = Arrangement.spacedBy(Dimens8)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(accent)
                                )
                                Spacer(Modifier.width(Dimens12))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title, color = ink, style = MaterialTheme.typography.titleMedium.scaled().baloo())
                                    Text("${m.sessions} played", color = soft, style = MaterialTheme.typography.labelMedium.scaled().baloo())
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(Dimens8)) {
                                ProgressStatPill("Last ${(m.lastAccuracy * 100).toInt()}%", accent)
                                ProgressStatPill("Best $pct%", pillColor)
                            }
                        }
                    } else Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .candyCard(lip, corner = 20.dp, lipSize = 4.dp)
                            .padding(horizontal = Dimens16, vertical = Dimens12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(accent)
                        )
                        Spacer(Modifier.width(Dimens12))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.title, color = ink, style = MaterialTheme.typography.titleMedium.scaled().baloo())
                            Text("${m.sessions} played", color = soft, style = MaterialTheme.typography.labelMedium.scaled().baloo())
                        }
                        Spacer(Modifier.width(Dimens12))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(accent.copy(alpha = 0.15f))
                                .padding(horizontal = Dimens12, vertical = Dimens8)
                        ) {
                            Text("Last ${(m.lastAccuracy * 100).toInt()}%", color = accent,
                                style = MaterialTheme.typography.labelMedium.scaled().baloo())
                        }
                        Spacer(Modifier.width(Dimens8))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(pillColor.copy(alpha = 0.15f))
                                .padding(horizontal = Dimens12, vertical = Dimens8)
                        ) {
                            Text("Best $pct%", color = pillColor,
                                style = MaterialTheme.typography.labelMedium.scaled().baloo())
                        }
                    }
                }

                if (summary.perModule.isEmpty()) {
                    if (isPortraitNow()) {
                        // upright: a friendly empty state that fills the page instead of one lost line of text
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 320.dp)
                                .candyCard(lip, corner = 22.dp, lipSize = 5.dp)
                                .padding(Dimens24),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterVertically)
                        ) {
                            Text("📚", fontSize = 64.sp)
                            Text("No activities yet", color = ink, style = MaterialTheme.typography.titleLarge.scaled().baloo(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text(
                                "Play a sentence activity and your progress will show up here!",
                                color = soft,
                                style = MaterialTheme.typography.bodyLarge.scaled().baloo(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(Modifier.height(Dimens8))
                            com.example.myapplication.main.common.buttons.KidsActionButton(
                                text = "Let's play!",
                                icon = androidx.compose.material.icons.Icons.Default.Star,
                                type = com.example.myapplication.ui.theme.ButtonType.ORANGE,
                                isIconStart = false,
                                onClick = { navController.popBackStack() }
                            )
                        }
                    } else Text(
                        "Play a sentence activity to see your progress here!",
                        color = ink,
                        style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                        modifier = Modifier.padding(Dimens16)
                    )
                }
            }
        }
    }
}

/** A rounded tinted stat pill ("Last 80%", "Best 90%") used by the upright progress cards. */
@Composable
private fun ProgressStatPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = Dimens12, vertical = Dimens8)
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelMedium.scaled().baloo())
    }
}
