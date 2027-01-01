package com.example.myapplication.main.common

import android.content.Context
import android.media.AudioManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.PlayPalette
import kotlinx.coroutines.delay

/** Media volume below this share of the maximum counts as "too quiet to hear the lesson sounds". */
private const val LOW_VOLUME = 0.30f

/** The media volume the "Turn up" button raises to. */
private const val RAISED_VOLUME = 0.6f

/** The pill is shown once per app run (then it stays out of the way on every other screen). */
private object VolumeNudgeState { var announced = false }

/**
 * A small pill that appears at the bottom of a sound-led screen when the phone's media volume is muted or under 30%,
 * asks the child (or parent) to turn it up, and goes away by itself the moment the volume is back up.
 * "Turn up" raises the media volume to 60% itself, which also un-mutes a muted phone.
 *
 * Drop it as the LAST child of the screen's root Box; it fills the Box but never takes touches away from the screen.
 *
 * [topWhenUpright]: for screens whose Previous / Next sit at the bottom, so an upright phone shows the pill at the top.
 */
@Composable
fun VolumeNudge(topWhenUpright: Boolean = false) {
    val atTop = topWhenUpright && isPortraitNow()
    val context = LocalContext.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    fun level(): Float {
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        return audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max
    }
    // Only the first screen that finds the volume low shows the pill; after that it is not repeated on every page.
    val mayShow = remember { !VolumeNudgeState.announced }
    var low by remember { mutableStateOf(mayShow && level() < LOW_VOLUME) }
    var dismissed by remember { mutableStateOf(!mayShow) }
    LaunchedEffect(low) {
        if (low && !dismissed) {
            VolumeNudgeState.announced = true
            delay(7000)          // hides itself after a few seconds if nobody touches it
            dismissed = true
        }
    }

    // Volume changes have no cheap listener in Compose, so look again every second; the check is a single binder call.
    LaunchedEffect(Unit) {
        while (true) {
            val nowLow = mayShow && level() < LOW_VOLUME
            if (nowLow != low) low = nowLow
            delay(1000)
        }
    }

    Box(
        // 108dp from the top clears the toolbar (and the Undo / Redo row on colouring)
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 12.dp, end = 12.dp, top = if (atTop) 108.dp else 0.dp, bottom = 12.dp),
        contentAlignment = if (atTop) Alignment.TopCenter else Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = low && !dismissed,
            enter = fadeIn() + slideInVertically { if (atTop) -it / 2 else it / 2 },
            exit = fadeOut() + slideOutVertically { if (atTop) -it / 2 else it / 2 }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(24.dp))
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Text("🔊", fontSize = 20.sp)
                // The message takes only the room left after the buttons and wraps, so they are never squeezed.
                Text(
                    stringResource(R.string.volume_low_message),
                    color = PlayPalette.Ink,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PlayPalette.Purple)
                        .clickable {
                            try {
                                val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                audio.setStreamVolume(AudioManager.STREAM_MUSIC, (max * RAISED_VOLUME).toInt().coerceAtLeast(1), AudioManager.FLAG_SHOW_UI)
                            } catch (_: SecurityException) { /* Do Not Disturb can refuse; the pill stays until they raise it by hand */ }
                            low = level() < LOW_VOLUME
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.volume_turn_up), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                }
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).clickable { dismissed = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = PlayPalette.Ink.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
