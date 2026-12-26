package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.phonics.sound_groups.view_model.SoundLessonViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.delay

// One sound's lesson: a garden page with four play activities, no swiping pages. Same as iOS SoundLessonView.

@Composable
fun SoundLessonScreen(
    navController: NavController,
    sound: String,
    player: SoundLessonViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var activity by rememberSaveable { mutableStateOf<SoundActivity?>(null) }
    var stars by remember { mutableIntStateOf(SoundStars.count(context, sound)) }
    var praise by rememberSaveable { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf<SoundActivity?>(null) }

    LaunchedEffect(Unit) { player.sound(sound) }
    DisposableEffect(Unit) { onDispose { player.stop() } }
    BackHandler(enabled = activity != null) { activity = null }
    LaunchedEffect(finished) {
        val done = finished ?: return@LaunchedEffect
        delay(1700)
        if (activity == done) activity = null
        finished = null
    }
    fun finish(done: SoundActivity) {
        SoundStars.earn(context, sound, done)
        stars = SoundStars.count(context, sound)
        praise += 1
        AudioPlayerManager.playSoundGameComplete()
        finished = done
    }

    Box(Modifier.fillMaxSize()) {
        SoundBackdrop()
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val portrait = maxHeight > maxWidth
            // upright the scale follows whichever is tighter, so the big cards still fit a short phone
            val k = (if (portrait) minOf(maxWidth / 400.dp, (maxHeight - 60.dp) / 750.dp) else maxHeight / 390.dp).coerceIn(0.7f, 1.7f)
            val screenWidth = maxWidth
            val screenHeight = maxHeight
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = activity?.title ?: "Sound $sound", expandWidth = false) {
                        if (activity == null) navController.popBackStack() else activity = null
                    }
                    Spacer(Modifier.weight(1f))
                    SoundStarPill("$stars / 4", Modifier.padding(end = 14.dp))
                }
                // a little above the middle, with the grass showing under it
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = if (portrait) screenHeight * 0.05f else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (activity) {
                        null -> LessonMenu(sound, portrait, k, player) { activity = it }
                        SoundActivity.MEET -> MeetActivity(sound, portrait, k, player) { finish(SoundActivity.MEET) }
                        SoundActivity.WRITE -> WriteActivity(sound, screenWidth, screenHeight, k, player) { finish(SoundActivity.WRITE) }
                        SoundActivity.FIND -> FindActivity(sound, portrait, k, player) { finish(SoundActivity.FIND) }
                        SoundActivity.POP -> PopActivity(sound, portrait, k, player) { finish(SoundActivity.POP) }
                    }
                }
            }
        }
        PlayReactionLayer(isCorrect = if (praise > 0) true else null, token = "$praise", badgeTop = 14.dp)
    }
}

@Composable
private fun LessonMenu(
    sound: String,
    portrait: Boolean,
    k: Float,
    player: SoundLessonViewModel,
    open: (SoundActivity) -> Unit
) {
    val context = LocalContext.current
    val next = SoundActivity.entries.firstOrNull { !SoundStars.has(context, sound, it) }
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob"
    )
    val grid: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(22.dp * k)) {
            SoundActivity.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp * k)) {
                    row.forEach { item ->
                        ActivityButton(
                            sound, item, item == next, if (portrait) k * 1.22f else k,
                            (if (portrait) 170.dp else 132.dp) * k, (if (portrait) 152.dp else 120.dp) * k, bob
                        ) {
                            AudioPlayerManager.playSoundMenuClick()
                            open(item)
                        }
                    }
                }
            }
        }
    }
    if (portrait) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(36.dp * k)) {
            LetterSign(sound, k * 1.12f, bob, player)
            grid()
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(36.dp * k), verticalAlignment = Alignment.CenterVertically) {
            LetterSign(sound, k, bob, player)
            grid()
        }
    }
}

@Composable
private fun LetterSign(sound: String, k: Float, bob: Float, player: SoundLessonViewModel) {
    Box(
        modifier = Modifier.offset(y = (10 * bob - 5).dp).rotate(4 * bob - 2).tapBounce { player.sound(sound) }
    ) {
        Box(Modifier.size(210.dp * k, 200.dp * k).woodBoard(30.dp), contentAlignment = Alignment.Center) {
            // letters with a tail sit a little higher, so the tail stays well inside the sign
            val lift = if (sound in listOf("g", "j", "p", "q", "y")) (-14).dp * k else 0.dp
            Text(sound, style = soundText((140 * k).sp, Color(0xFFD9466A), FontWeight.ExtraBold), modifier = Modifier.offset(y = lift + 6.dp))
            Text(sound, style = soundText((140 * k).sp, Color(0xFFFF6B8E), FontWeight.ExtraBold), modifier = Modifier.offset(y = lift))
        }
        Box(
            modifier = Modifier.align(Alignment.BottomEnd).offset(12.dp, 12.dp).size(48.dp * k)
                .background(Color(0xFFFF8A3D), CircleShape).border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear the sound", tint = Color.White, modifier = Modifier.size(24.dp * k))
        }
    }
}

@Composable
private fun ActivityButton(
    sound: String,
    item: SoundActivity,
    isNext: Boolean,
    k: Float,
    width: Dp,
    height: Dp,
    bob: Float,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val done = SoundStars.has(context, sound, item)
    Box(Modifier.zIndex(if (isNext) 1f else 0f).tapBounce(onClick = onClick)) {
        Column(
            modifier = Modifier.size(width, height).woodBoard(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(minOf(84.dp * k, width - 14.dp), 66.dp * k), contentAlignment = Alignment.Center) {
                ActivityArt(sound, item, k)
            }
            Text(item.title, style = soundText((15 * k).sp))
        }
        Icon(
            if (done) Icons.Rounded.Star else Icons.Rounded.StarBorder, contentDescription = null,
            tint = if (done) Color(0xFFFFC107) else Color(0xFFC9A879),
            modifier = Modifier.align(Alignment.TopEnd).offset(8.dp, (-10).dp).size(30.dp * k)
        )
        if (isNext) {
            Text("👆", fontSize = (32 * k).sp, modifier = Modifier.align(Alignment.BottomEnd).offset((2 + 6 * bob).dp, (4 + 8 * bob).dp))
        }
    }
}

/** A little picture of what the activity is, built from the app's own art. */
@Composable
private fun ActivityArt(sound: String, item: SoundActivity, k: Float) {
    val pictures = SoundGroupsData.pictures[sound].orEmpty()
    @Composable
    fun art(res: Int, modifier: Modifier) = Image(painterResource(res), contentDescription = null, modifier = modifier)
    when (item) {
        SoundActivity.MEET -> art(SoundGroupsData.drawable(pictures.firstOrNull().orEmpty()), Modifier.fillMaxSize())
        SoundActivity.WRITE -> Box(contentAlignment = Alignment.Center) {
            Text(sound, style = soundText((56 * k).sp, Color(0xFFE3CDA0), FontWeight.ExtraBold))
            Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color(0xFF2FA4E0), modifier = Modifier.offset(x = 20.dp * k, y = (-4).dp).size(40.dp * k))
        }
        SoundActivity.FIND -> Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            art(SoundGroupsData.drawable(pictures.lastOrNull().orEmpty()), Modifier.weight(1f).rotate(-10f))
            art(R.drawable.drum, Modifier.weight(1f).rotate(10f))
        }
        SoundActivity.POP -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            art(R.drawable.scene_veh_balloon0, Modifier.offset(x = (-22).dp * k).width(34.dp * k).rotate(-12f))
            art(R.drawable.scene_veh_balloon4, Modifier.offset(x = 22.dp * k).width(34.dp * k).rotate(12f))
            art(R.drawable.scene_veh_balloon2, Modifier.offset(y = (-6).dp).width(34.dp * k))
        }
    }
}
