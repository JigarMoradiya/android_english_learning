package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.utils.AudioPlayerManager

// The Sound Groups home: a wooden sign per group, every sound a big tile. Same as iOS SoundGroupsView.

@Composable
fun SoundGroupsScreen(navController: NavController) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        SoundBackdrop()
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val portrait = maxHeight > maxWidth
            val k = (minOf(maxWidth, maxHeight) / 400.dp).coerceIn(1f, 1.6f)
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = "Sound Groups", expandWidth = false) { navController.popBackStack() }
                    Spacer(Modifier.weight(1f))
                    SoundStarPill("${SoundStars.total(context)} / ${SoundGroupsData.pictures.size * 4}", Modifier.padding(end = 14.dp))
                }
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(22.dp * k)
                ) {
                    Spacer(Modifier.height(1.dp))
                    SoundGroupsData.groups.forEach { group ->
                        GroupTiles(group, columns = if (portrait) 3 else 6, k = k, portrait = portrait, navController = navController)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun GroupTiles(group: SoundGroup, columns: Int, k: Float, portrait: Boolean, navController: NavController) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.widthIn(max = if (portrait) 560.dp else 900.dp).fillMaxWidth()
            .woodBoard(24.dp).padding(horizontal = 14.dp * k).padding(top = 16.dp * k, bottom = 18.dp * k),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp * k)
    ) {
        Text(
            if (group.isReady) "Group ${group.number}" else "Group ${group.number} · soon",
            style = soundText((16 * k).sp, Color.White),
            modifier = Modifier.lip(WoodEdge, 4.dp, 50.dp).background(Wood, RoundedCornerShape(50)).padding(horizontal = 22.dp * k, vertical = 5.dp * k)
        )
        group.sounds.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp * k)) {
                row.forEach { sound ->
                    // groups without lessons yet are shown paler
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (group.isReady) 1f else 0.55f)
                            .tapBounce(enabled = group.isReady) {
                                AudioPlayerManager.playSoundMenuClick()
                                navController.navigate(RouteNavigation.SoundLesson.createRoute(sound))
                            }
                            .padding(bottom = 6.dp)
                            .lip(group.lip, 6.dp, 20.dp)
                            .background(group.color, RoundedCornerShape(20.dp))
                            .height(82.dp * k),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(sound, style = soundText((40 * k).sp, Color.White, FontWeight.ExtraBold))
                        if (group.isReady) {
                            val stars = SoundStars.count(context, sound)
                            Row {
                                repeat(4) { i ->
                                    Icon(
                                        if (i < stars) Icons.Rounded.Star else Icons.Rounded.StarBorder, contentDescription = null,
                                        tint = if (i < stars) Color(0xFFFFE14D) else Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(13.dp * k)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (group.isReady) {
            Row(
                modifier = Modifier
                    .tapBounce {
                        AudioPlayerManager.playSoundMenuClick()
                        navController.navigate(RouteNavigation.PhonicsListen.createRoute(SoundGroupsData.BLEND_KEY))
                    }
                    .lip(Color(0xFFD9661F), 5.dp, 50.dp)
                    .background(Color(0xFFFF8A3D), RoundedCornerShape(50))
                    .padding(horizontal = 26.dp * k, vertical = 10.dp * k),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.White)
                Text("Blend words", style = soundText((17 * k).sp, Color.White))
            }
        }
    }
}
