package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.utils.AudioPlayerManager

// The Sound Groups home: one board per group in that group's own look. Same as iOS SoundGroupsView.

@Composable
fun SoundGroupsScreen(navController: NavController) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        SoundBackdrop(still = true)
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val portrait = maxHeight > maxWidth
            val k = (minOf(maxWidth, maxHeight) / 400.dp).coerceIn(1f, 1.6f)
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    BackButtonWithText(title = "Sound Groups", expandWidth = false) { navController.popBackStack() }
                    Spacer(Modifier.weight(1f))
                    SoundStarPill("${SoundStars.total(context)} / ${SoundStars.possible}", Modifier.padding(end = 14.dp))
                }
                // all seven boards are built once, so none has to be built in the middle of a scroll
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(22.dp * k)
                ) {
                    SoundGroupsData.groups.forEach { group ->
                        GroupBoard(group, columns = if (portrait) 3 else 6, k = k, portrait = portrait, navController = navController)
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupBoard(group: SoundGroup, columns: Int, k: Float, portrait: Boolean, navController: NavController) {
    Column(
        modifier = Modifier.widthIn(max = if (portrait) 560.dp else 900.dp).fillMaxWidth()
            .woodBoard(24.dp, group.theme.frame, group.theme.edge)
            .padding(horizontal = 14.dp * k).padding(top = 14.dp * k, bottom = 18.dp * k),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp * k)
    ) {
        // a window into the group's world, with its name on it
        Box(Modifier.fillMaxWidth().height(74.dp * k).clip(RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Image(painterResource(bannerArt(group.theme.art)), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Text(
                "${group.number} · ${group.theme.name}",
                style = soundText((17 * k).sp, Color.White),
                modifier = Modifier.lip(group.theme.edge, 4.dp, 50.dp).background(group.theme.frame, RoundedCornerShape(50))
                    .padding(horizontal = 20.dp * k, vertical = 6.dp * k)
            )
        }
        group.sounds.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp * k)) {
                row.forEach { sound -> SoundTile(group, sound, k, Modifier.weight(1f), navController) }
            }
        }
        Row(
            modifier = Modifier
                .tapBounce {
                    AudioPlayerManager.playSoundMenuClick()
                    navController.navigate(RouteNavigation.PhonicsListen.createRoute("${SoundGroupsData.BLEND_KEY}${group.number}"))
                }
                .lip(group.lip, 5.dp, 50.dp)
                .background(group.color, RoundedCornerShape(50))
                .padding(horizontal = 26.dp * k, vertical = 10.dp * k),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.White)
            Text("Blend words", style = soundText((17 * k).sp, Color.White))
        }
    }
}

@Composable
private fun SoundTile(group: SoundGroup, sound: String, k: Float, modifier: Modifier, navController: NavController) {
    val context = LocalContext.current
    val item = SoundGroupsData.item(sound)
    val stars = SoundStars.count(context, sound)
    Column(
        modifier = modifier
            .tapBounce {
                AudioPlayerManager.playSoundMenuClick()
                navController.navigate(RouteNavigation.SoundLesson.createRoute(sound))
            }
            .padding(bottom = 6.dp)
            .lip(group.lip, 6.dp, 20.dp)
            .background(group.color, RoundedCornerShape(20.dp))
            .height(86.dp * k),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Text(item.label, style = soundText((38 * k).sp, Color.White, FontWeight.ExtraBold))
            // the second "oo" and "th" say which one they are
            item.example?.let {
                Text(it, style = soundText((10 * k).sp, Color.White), maxLines = 1, softWrap = false,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 24.dp * k, y = 4.dp))
            }
        }
        // one chunky star for each game finished
        Row(
            modifier = Modifier.background(Color(0xFFFFFBF0), RoundedCornerShape(50)).padding(horizontal = 6.dp * k, vertical = 2.dp * k)
        ) {
            repeat(4) { i ->
                Icon(
                    Icons.Rounded.Star, contentDescription = null,
                    tint = if (i < stars) Color(0xFFFFB400) else Color(0xFFE3D8C2),
                    modifier = Modifier.size(16.dp * k)
                )
            }
        }
    }
}
