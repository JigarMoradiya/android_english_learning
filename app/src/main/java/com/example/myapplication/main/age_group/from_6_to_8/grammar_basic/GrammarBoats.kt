package com.example.myapplication.main.age_group.from_6_to_8.grammar_basic

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.myapplication.R
import com.example.myapplication.data.model.LearningActivityModel
import com.example.myapplication.main.common.SceneArt
import com.example.myapplication.main.common.SceneBackdrop
import com.example.myapplication.main.common.cloud
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.rememberSceneTime
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.sin

private val Ink = Color(0xFF2A1B6B)
private val Orange = Color(0xFFFF8A3D)

/** The harbour picture with two clouds and a few faraway birds in its sky. */
@Composable
fun HarbourBackdrop() {
    val time by rememberSceneTime()
    SceneBackdrop(SceneArt.HARBOR_HIGH, Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val unit = if (h > w) w * 0.9f else h
        val span = w + unit * 0.9f
        fun x(start: Float, speed: Float) = ((start * span + (time / 100f) * span * speed) % span) - unit * 0.45f
        cloud(x(0.15f, 1f), h * 0.2f, unit * 0.07f)
        cloud(x(0.65f, 0.8f), h * 0.12f, unit * 0.055f)

        // three small birds far away, crossing together in a loose group
        val wing = unit * 0.017f
        val flock = x(0.35f, 2.2f)
        listOf(Triple(0f, 0.15f, 1f), Triple(-3.2f, 0.128f, 0.8f), Triple(-5.4f, 0.17f, 0.7f)).forEachIndexed { i, (behind, high, scale) ->
            val s = wing * scale
            val bx = flock + behind * wing
            val by = h * high + sin(time * 1.1f + i) * s * 0.4f
            val flap = sin(time * 5f + i * 1.9f) * s * 0.4f
            val path = Path().apply {
                moveTo(bx - s, by - flap)
                quadraticTo(bx - s * 0.45f, by - s * 0.55f, bx, by)
                quadraticTo(bx + s * 0.45f, by - s * 0.55f, bx + s, by - flap)
            }
            drawPath(path, Color(0xB34A6485), style = Stroke(s * 0.18f, cap = StrokeCap.Round))
        }
    }
}

/**
 * The four grammar topics as little boats on the water (two rows upright, one row in landscape), with the
 * Grammar Challenge on a wooden jetty below them.
 */
@Composable
fun GrammarBoats(
    activities: List<LearningActivityModel>,
    onOpen: (LearningActivityModel) -> Unit,
    onChallenge: () -> Unit
) {
    val upright = isPortraitNow()
    val time = rememberSceneTime()
    // the jetty's posts reach the bottom edge, and are tall enough to lift its deck above the system bar
    val inset = with(LocalDensity.current) { WindowInsets.safeDrawing.getBottom(this).toDp() }
    val stand = maxOf(32.dp, inset + 8.dp)
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        // how far the boats float above where the jetty used to end
        val lift = if (upright) 36.dp else 18.dp
        val gap = 12.dp
        val fullW = maxWidth
        val jettyRoom = 112.dp
        val perRow = if (upright) 2 else 4
        val rows = if (upright) 2 else 1
        val boatW = minOf(
            (maxWidth - gap * (perRow - 1).toFloat()) / perRow.toFloat(),
            (maxHeight - inset - lift - jettyRoom - gap * rows.toFloat()) / rows.toFloat() / BOAT_RATIO,
            270.dp
        )
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(gap, Alignment.Bottom),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            activities.chunked(perRow).forEachIndexed { row, boats ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    boats.forEachIndexed { i, activity ->
                        val index = row * perRow + i
                        Boat(activity, boatW, Modifier.graphicsLayer {
                            // each boat bobs on the water, a little after its neighbour
                            translationY = sin(time.value * 1.4f + index * 1.7f) * 3.dp.toPx()
                        }) { onOpen(activity) }
                    }
                }
            }
            Jetty(
                Modifier
                    .padding(top = (inset + lift + 20.dp - stand).coerceAtLeast(0.dp))
                    .width(min(fullW, 520.dp)),
                stand,
                onChallenge
            )
        }
    }
}

// the boat is drawn on a 470 x 440 sheet and scaled to its width
private const val SHEET_W = 470f
private const val BOAT_RATIO = 440f / SHEET_W

@Composable
private fun Boat(activity: LearningActivityModel, width: Dp, modifier: Modifier, onClick: () -> Unit) {
    val (face, lip) = when (activity.titleRes) {
        R.string.nouns -> Color(0xFF34B869) to Color(0xFF1F8A49)
        R.string.verbs -> Color(0xFFEE5C8A) to Color(0xFFB83462)
        R.string.adjectives -> Color(0xFFF98A2B) to Color(0xFFC55F12)
        else -> Color(0xFF2FA3E6) to Color(0xFF1E74AA)
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val unit = width / SHEET_W
    val density = LocalDensity.current
    Box(
        modifier
            .size(width, width * BOAT_RATIO)
            .scale(if (pressed) 0.95f else 1f)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        // mast, flag and sail behind the picture
        Box(Modifier.fillMaxSize().drawBehind {
            val u = size.width / SHEET_W
            drawOval(
                Brush.radialGradient(listOf(Color(0x59082850), Color.Transparent), Offset(235f * u, 418f * u), 230f * u),
                Offset(5f * u, 381f * u), Size(460f * u, 75f * u)
            )
            drawRoundRect(Color(0xFF784E2C), Offset(227f * u, 0f), Size(16f * u, 336f * u), CornerRadius(6f * u))
            drawPath(Path().apply { moveTo(241f * u, 0f); lineTo(309f * u, 20f * u); lineTo(241f * u, 42f * u); close() }, face)
            drawRoundRect(face, Offset(45f * u, 36f * u), Size(380f * u, 300f * u), CornerRadius(100f * u))
            drawRoundRect(Color.White, Offset(57f * u, 48f * u), Size(356f * u, 288f * u), CornerRadius(88f * u))
        })
        Image(
            painter = painterResource(activity.img),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.offset(unit * 97f, unit * 34f).size(unit * 276f)
        )
        // hull in front
        Box(Modifier.fillMaxSize().drawBehind {
            val u = size.width / SHEET_W
            val hull = Path().apply {
                moveTo(12f * u, 308f * u); lineTo(458f * u, 308f * u); lineTo(390f * u, 420f * u); lineTo(80f * u, 420f * u); close()
            }
            val edge = Stroke(24f * u, join = StrokeJoin.Round)
            translate(top = 14f * u) { drawPath(hull, lip); drawPath(hull, lip, style = edge) }
            drawPath(hull, face)
            drawPath(hull, face, style = edge)
            drawLine(Color.White, Offset(14f * u, 313f * u), Offset(456f * u, 313f * u), 9f * u)
        })
        Box(Modifier.offset(y = unit * 324f).size(width, unit * 96f), contentAlignment = Alignment.Center) {
            with(density) {
                Text(
                    text = stringResource(activity.titleRes),
                    style = MaterialTheme.typography.titleLarge.baloo(),
                    color = Color.White,
                    maxLines = 1,
                    fontSize = (unit * 58f).toSp(),
                    lineHeight = (unit * 70f).toSp()
                )
            }
        }
    }
}

/** The Grammar Challenge on a wooden jetty: star, title, the three levels on one line, and an arrow. */
@Composable
private fun Jetty(modifier: Modifier, stand: Dp, onClick: () -> Unit) {
    Box(
        modifier
            .drawBehind {
                val w = size.width
                val plank = size.height - stand.toPx()
                val r = CornerRadius(22.dp.toPx())
                // the two posts standing in the water
                for (x in listOf(w * 0.13f, w * 0.87f)) {
                    drawRoundRect(Color(0xFF6E4626), Offset(x - 9.dp.toPx(), plank * 0.6f), Size(18.dp.toPx(), size.height - plank * 0.6f + 8.dp.toPx()), CornerRadius(6.dp.toPx()))
                }
                drawRoundRect(Color(0xFF8A5A30), Offset(0f, 7.dp.toPx()), Size(w, plank), r)
                drawRoundRect(Color(0xFFC48A50), Offset.Zero, Size(w, plank), r)
            }
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = stand + 8.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier.size(42.dp).background(Brush.verticalGradient(listOf(Color(0xFFFFC233), Orange)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Star, null, tint = Color(0xFFFFF0A0), modifier = Modifier.size(30.dp))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    stringResource(R.string.grammar_challenge),
                    style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                    color = Ink,
                    maxLines = 1
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    stringResource(R.string.beginner_medium_advanced).split("·").map { it.trim() }.forEach { level ->
                        Text(
                            level,
                            style = MaterialTheme.typography.labelSmall.scaled().baloo(),
                            color = Color(0xFFB45309),
                            maxLines = 1,
                            modifier = Modifier.background(Color(0xFFFFEBD2), CircleShape).padding(horizontal = 7.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Box(Modifier.size(34.dp).background(Orange, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
    }
}
