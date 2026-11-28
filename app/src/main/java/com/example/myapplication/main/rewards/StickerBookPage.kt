package com.example.myapplication.main.rewards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.painterResource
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

    Box(modifier = Modifier.fillMaxSize()) {
        KidsGradientBackground(KidsGradient.peachYellow, KidsFloatingShape.none)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    title = "My Stickers",
                    expandWidth = false,
                    onBackClick = { navController.popBackStack() }
                )
                Text(
                    text = "${owned.size} / ${StickerBook.all.size} collected",
                    style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                    color = Color(0xFFA0612B),
                    modifier = Modifier.padding(top = DeviceInfo.screenTopPadding())
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = DeviceInfo.screenHorizontalPadding() + 8.dp)
                    .padding(top = 28.dp, bottom = 16.dp) // space below the header
            ) {
                StickerBook.all.chunked(PER_SHELF).forEachIndexed { shelf, row ->
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                        ) {
                            row.forEachIndexed { i, sticker ->
                                val has = sticker.name in owned
                                Image(
                                    painter = painterResource(sticker.image),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    // Silhouette for stickers still to win
                                    colorFilter = if (has) null else ColorFilter.tint(PlayPalette.Ink.copy(alpha = 0.13f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .playPopIn(shelf * PER_SHELF + i, float = has)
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
