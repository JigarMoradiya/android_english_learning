package com.example.myapplication.main.age_group.from_3_to_5.abcd_with_images

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.isPortraitNow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_3_to_5.abcd_with_images.view_model.ABCDWithImagesViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound.phonicsCandyFor
import com.example.myapplication.main.age_group.from_3_to_5.letter_phonics_sound.phonicsTile
import com.example.myapplication.main.common.buttons.KidsIconButton
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.ABCDWithImagesBigTextSize
import com.example.myapplication.ui.theme.AppDimens.ABCDWithImagesSmallImageSize
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens40
import com.example.myapplication.ui.theme.AppDimens.Dimens50
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.Gray
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ABCDWithImagesPage(
    navController: NavController,
    viewModel: ABCDWithImagesViewModel = hiltViewModel()
) {

    val uiState = viewModel.uiState
    val item = viewModel.currentLetterData

    Box(modifier = Modifier.fillMaxSize()) {

        // Lemon wallpaper, the pictures pinned up as flash cards
        ABCDBackdrop()

        if (isPortraitNow()) {
            // Upright: title, the big picture (as large as the room allows, with the letter pinned on its corner),
            // the "A for Ant" line, the three buttons, and the other pictures wrapped underneath. Nothing scrolls.
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BackButtonWithText(
                    title = stringResource(R.string.abcd_with_images),
                    onBackClick = { navController.popBackStack() }
                )

                BoxWithConstraints(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 28.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // The letter is a badge on the picture's top-left corner: its centre sits on the corner, so it hangs
                    // half outside the card, and the card is made that much smaller so the badge never leaves the area.
                    val room = min(maxWidth, maxHeight)
                    val badge = (room * 0.17f).coerceAtMost(56.dp)
                    val cardSize = room - badge / 2
                    Box(Modifier.size(room)) {
                        getImageResFromWord(uiState.currentWord)?.let {
                            PinnedCard(Modifier.align(Alignment.BottomEnd).size(cardSize), tilt = -1.5f, corner = 28.dp) {
                                Image(
                                    painter = painterResource(it),
                                    contentDescription = null,
                                    // the picture keeps clear of the badge
                                    modifier = Modifier.fillMaxSize().padding(maxOf(Dimens16, badge / 2))
                                )
                            }
                        }
                        Box(
                            Modifier
                                .align(Alignment.TopStart)
                                .size(badge)
                                .phonicsTile(phonicsCandyFor(item.letter), badge * 0.3f, 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.letter,
                                fontSize = (badge.value * 0.62f).sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                // "A for Ant" on a white pill
                Text(
                    modifier = Modifier.padding(vertical = 6.dp).abcdPill().padding(horizontal = 24.dp, vertical = 2.dp),
                    maxLines = 1,
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontSize = MaterialTheme.typography.displaySmall.fontSize.scaled(),
                                fontWeight = FontWeight.Black,
                                color = Gray
                            )
                        ) { append(item.letter) }
                        append(" ")
                        withStyle(
                            style = SpanStyle(
                                fontSize = MaterialTheme.typography.titleLarge.fontSize.scaled(),
                                fontWeight = FontWeight.SemiBold,
                                color = Gray
                            )
                        ) { append("for") }
                        append(" ")
                        withStyle(
                            style = SpanStyle(
                                fontSize = MaterialTheme.typography.headlineMedium.fontSize.scaled(),
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                            )
                        ) { append(uiState.currentWord) }
                    }
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens24),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = Dimens8)
                ) {
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = { viewModel.previous() },
                        type = ButtonType.ORANGE
                    )
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        onClick = { viewModel.speakCurrent() },
                        type = ButtonType.PINK
                    )
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = { viewModel.next() },
                        type = ButtonType.ORANGE
                    )
                }

                // the other pictures of this letter: tap one to swap it with the big one. Always two rows (the first row
                // gets the extra picture when the count is odd, e.g. 3 = 2 + 1), each row centred.
                BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    val thumb = ((maxWidth - 24.dp) / 3).coerceAtMost(112.dp)
                    val matches = uiState.currentMatches
                    val firstRowCount = if (matches.size >= 2) (matches.size + 1) / 2 else matches.size
                    val rows = listOf(matches.take(firstRowCount), matches.drop(firstRowCount)).filter { it.isNotEmpty() }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(bottom = Dimens12),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        var shown = 0
                        rows.forEach { rowMatches ->
                            val rowStart = shown
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowMatches.forEachIndexed { c, match ->
                                    val index = rowStart + c
                                    getImageResFromWord(match)?.let {
                                        PinnedCard(
                                            Modifier.padding(bottom = 6.dp),
                                            tilt = if (index % 2 == 0) -2f else 2f, corner = 14.dp, pin = false,
                                            onClick = { viewModel.swapWithMain(match) }
                                        ) {
                                            Image(
                                                painter = painterResource(it),
                                                contentDescription = match,
                                                modifier = Modifier.size(thumb).padding(6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            shown += rowMatches.size
                        }
                    }
                }
            }
        } else
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {

            // -------------------------------
            // LEFT SIDE → GRID
            // -------------------------------
            Column(modifier = Modifier.weight(1.5f)) {
                BackButtonWithText(
                    title = stringResource(R.string.abcd_with_images),
                    onBackClick = { navController.popBackStack() }
                )
                val listState = rememberLazyListState()
                LaunchedEffect(uiState.currentWord) {
                    listState.scrollToItem(0)
                }
                if (isTablet){
                    Spacer(Modifier.weight(1f))

                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        getImageResFromWord(uiState.currentWord)?.let {
                            PinnedCard(Modifier.fillMaxHeight(0.5f), tilt = -1.5f, corner = 28.dp) {
                                Image(
                                    painter = painterResource(it),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxHeight().padding(Dimens16)
                                )
                            }
                        }

                        Spacer(Modifier.height(Dimens40))

                        LazyRow(
                            state = listState,
                            horizontalArrangement = Arrangement.spacedBy(Dimens12),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier.padding(horizontal = Dimens12)
                        ) {
                            itemsIndexed(uiState.currentMatches) { index, match ->
                                getImageResFromWord(match)?.let {
                                    PinnedCard(
                                        Modifier.padding(bottom = 8.dp),
                                        tilt = if (index % 2 == 0) -2f else 2f, corner = 16.dp, pin = false,
                                        onClick = { viewModel.swapWithMain(match) }
                                    ) {
                                        Image(
                                            painter = painterResource(it),
                                            contentDescription = match,
                                            modifier = Modifier.size(ABCDWithImagesSmallImageSize).padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }


                    Spacer(Modifier.weight(1f))
                }else{
                    Row(
                        modifier = Modifier.padding(start = DeviceInfo.screenHorizontalPadding()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.padding(bottom = Dimens16, top = Dimens8),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(Dimens12)
                        ) {
                            itemsIndexed(uiState.currentMatches) { index, match ->

                                val res = getImageResFromWord(match)

                                res?.let {
                                    PinnedCard(
                                        Modifier.padding(bottom = 6.dp, start = 4.dp, end = 4.dp),
                                        tilt = if (index % 2 == 0) -2f else 2f, corner = 14.dp, pin = false,
                                        onClick = { viewModel.swapWithMain(match) }
                                    ) {
                                        Image(
                                            painter = painterResource(it),
                                            contentDescription = match,
                                            modifier = Modifier
                                                .height(ABCDWithImagesSmallImageSize)
                                                .aspectRatio(1f)
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        getImageResFromWord(uiState.currentWord)?.let {
                            Box(Modifier.weight(1f).fillMaxHeight(0.82f), contentAlignment = Alignment.Center) {
                                PinnedCard(Modifier.fillMaxHeight(), tilt = -1.5f, corner = 28.dp) {
                                    Image(
                                        painter = painterResource(it),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxHeight().padding(Dimens16)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // -------------------------
            // RIGHT → TEXT + CONTROLS
            // -------------------------
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.weight(1f))

                // BIG LETTER

                Box(
                    Modifier
                        .padding(bottom = 6.dp)
                        .phonicsTile(phonicsCandyFor(item.letter), 28.dp, 8.dp)
                        .padding(horizontal = 32.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.letter,
                        fontSize = ABCDWithImagesBigTextSize * 0.85f,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                // WORD TEXT, on a white pill
                Text(
                    modifier = Modifier.padding(bottom = 4.dp).abcdPill().padding(horizontal = 24.dp, vertical = 2.dp),
                    text = buildAnnotatedString {

                        withStyle(
                            style = SpanStyle(
                                fontSize = MaterialTheme.typography.displayMedium.fontSize.scaled(),
                                fontWeight = FontWeight.Black,
                                color = Gray
                            )
                        ) {
                            append(item.letter)
                        }

                        append(" ")

                        withStyle(
                            style = SpanStyle(
                                fontSize = MaterialTheme.typography.headlineMedium.fontSize.scaled(),
                                fontWeight = FontWeight.SemiBold,
                                color = Gray
                            )
                        ) {
                            append("for")
                        }

                        append(" ")

                        withStyle(
                            style = SpanStyle(
                                fontSize = MaterialTheme.typography.headlineLarge.fontSize.scaled(),
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                            )
                        ) {
                            append(uiState.currentWord)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(Dimens16))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens24),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // ⬅️ Previous
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = { viewModel.previous() },
                        type = ButtonType.ORANGE
                    )

                    // 🔊 Speak (FUN COLOR 🎤)
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        onClick = { viewModel.speakCurrent() },
                        type = ButtonType.PINK
                    )

                    // ➡️ Next
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = { viewModel.next() },
                        type = ButtonType.ORANGE
                    )
                }

                Spacer(Modifier.weight(1f))
            }

        }
    }
}
