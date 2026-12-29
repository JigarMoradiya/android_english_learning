package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.rewards.StickerBook

// What Sound Groups tells the rest of the app: a row in the parent report, the daily streak and the
// sticker book. Same as iOS SoundProgress.

/** Rows in the parent report. The start of each name is how the report knows to open Sound Groups. */
object SoundReport {
    const val PREFIX = "Sounds · "
    fun group(number: Int) = "${PREFIX}Group $number"
    fun spellings(number: Int) = "${PREFIX}Spellings $number"
    fun tricky(number: Int) = "${PREFIX}Tricky words $number"
}

/** A game calls this on a wrong tap, with the word that was hard, or nothing for the lesson's own sound. */
internal val LocalMiss = staticCompositionLocalOf<(String?) -> Unit> { {} }

/** A sticker just won, popping up over the page. */
@Composable
internal fun SoundStickerPop(sticker: StickerBook.Sticker) {
    val pop = remember(sticker) { Animatable(0f) }
    LaunchedEffect(sticker) { pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)) }
    Box(Modifier.fillMaxSize().background(Color(0x66000000)), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                .woodBoard(28.dp).padding(horizontal = 36.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(painterResource(sticker.image), contentDescription = sticker.name, modifier = Modifier.size(120.dp))
            Text("New sticker!", style = soundText(24.sp, Color(0xFFD9661F)), maxLines = 1)
        }
    }
}

/** Parent report: which sounds of this group the child has played, with the stars won for each. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundsDone(title: String) {
    val context = LocalContext.current
    val number = title.substringAfterLast(' ').toIntOrNull() ?: return
    // (the id its stars are kept under, the letters shown)
    val sounds = when (title) {
        SoundReport.group(number) -> SoundGroupsData.groups.firstOrNull { it.number == number }
            ?.sounds?.map { id -> id to id.filter { !it.isDigit() } }
        SoundReport.spellings(number) -> SoundExtraData.spellingGroups.firstOrNull { it.number == number }
            ?.sounds?.map { it.id to it.sound }
        else -> null
    } ?: return
    val stars = sounds.map { SoundStars.count(context, it.first) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sounds done: ${stars.count { it > 0 }} of ${sounds.size}", style = soundText(14.sp, Color(0xFF5532D2)))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sounds.forEachIndexed { i, (_, letters) ->
                val done = stars[i] > 0
                Column(
                    Modifier.background(if (done) Color(0xFFE3F7E9) else Color(0xFFF1F0F5), RoundedCornerShape(14.dp))
                        .widthIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(letters, style = soundText(18.sp, if (done) Color(0xFF1E7A43) else Color(0xFF9A98A8)), maxLines = 1)
                    Text("★ ${stars[i]}/${SoundActivity.entries.size}", style = soundText(11.sp, if (done) Color(0xFFD98E00) else Color(0xFF9A98A8)), maxLines = 1)
                }
            }
        }
    }
}
