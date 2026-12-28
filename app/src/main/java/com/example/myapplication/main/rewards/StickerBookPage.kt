package com.example.myapplication.main.rewards

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.data.rewards.StickerBook
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.main.common.playPopIn
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.utils.extensions.scaled

private const val PER_SHELF = 8

/** Wooden shelves of earned stickers; ones still to win show as faint silhouettes. */
@Composable
fun StickerBookPage(navController: NavController) {
    val context = LocalContext.current
    val owned = remember { StickerBook.owned(context) }
    // upright there is room for four stickers across a shelf, not eight
    val portrait = isPortraitNow()
    val perShelf = if (portrait) 4 else PER_SHELF

    Box(modifier = Modifier.fillMaxSize()) {
        KidsGradientBackground(KidsGradient.peachYellow, KidsFloatingShape.none)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                BackButtonWithText(
                    title = "My Stickers",
                    expandWidth = false,
                    onBackClick = { navController.popBackStack() }
                )
                Spacer(Modifier.weight(1f))
                if (!portrait) {
                    CollectedBadge(
                        owned = owned.size,
                        total = StickerBook.all.size,
                        modifier = Modifier
                            .padding(top = DeviceInfo.screenTopPadding())
                            .padding(end = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp)
                    )
                }
            }
            if (portrait) {
                // upright the counter gets its own line under the header so the title is never squeezed
                Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                    CollectedBadge(owned = owned.size, total = StickerBook.all.size)
                }
            }

            // lazy: only the shelves on screen are built, so the page opens at once
            val shelves = remember(perShelf) { StickerBook.all.chunked(perShelf) }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = DeviceInfo.screenHorizontalPadding() + 8.dp),
                contentPadding = PaddingValues(top = if (portrait) 16.dp else 28.dp, bottom = 16.dp) // space below the header
            ) {
                itemsIndexed(shelves) { shelf, row ->
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                        ) {
                            row.forEachIndexed { i, sticker ->
                                val has = sticker.name in owned
                                // opened off the screen's thread: a shelf full at once froze the page
                                val picture = com.example.myapplication.main.age_group.phonics.sound_groups.rememberPicture(sticker.image)
                                if (picture == null) Spacer(Modifier.weight(1f).aspectRatio(1f))
                                else Image(
                                    bitmap = picture,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    // Silhouette for stickers still to win
                                    colorFilter = if (has) null else ColorFilter.tint(PlayPalette.Ink.copy(alpha = 0.13f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .playPopIn(shelf * perShelf + i, float = has)
                                )
                            }
                        }
                        // Wooden shelf plank
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .shadow(6.dp, RoundedCornerShape(4.dp))
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFFA0612B), Color(0xFF7A4519))),
                                    RoundedCornerShape(4.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

/** Candy pill: a star medal, "3 / 40 collected" and a little progress bar. */
@Composable
private fun CollectedBadge(owned: Int, total: Int, modifier: Modifier = Modifier) {
    val fraction = if (total > 0) owned / total.toFloat() else 0f
    Box(modifier.padding(bottom = 4.dp)) {
        Box(Modifier.matchParentSize().offset(y = 4.dp).background(Color(0xFFE9B873), CircleShape))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.background(Color.White, CircleShape).padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFC233), Color(0xFFFF8A3D))), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Text("★", color = Color.White, fontSize = 16.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.width(IntrinsicSize.Max)) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$owned / $total",
                        style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                        color = Color(0xFF7A4519)
                    )
                    Text(
                        text = "collected",
                        style = MaterialTheme.typography.labelMedium.scaled(),
                        color = Color(0xFFA0612B),
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
                Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Color(0x2EA0612B))) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction.coerceAtLeast(0.06f))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFC233), Color(0xFFFF8A3D))), CircleShape)
                    )
                }
            }
        }
    }
}
