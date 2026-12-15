package com.example.myapplication.main.age_group.from_5_to_7.sight_words

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_5_to_7.sight_words.components.UseCaseCard
import com.example.myapplication.main.age_group.from_5_to_7.sight_words.view_model.SightWordsViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.buttons.KidsIconButton
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.SightWordFont
import com.example.myapplication.ui.theme.PrimaryBlue


@Composable
fun SightWordsPage(
    navController: NavController,
    viewModel: SightWordsViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    val isFirst = uiState.currentIndex == 0
    val isLast = uiState.currentIndex == uiState.words.lastIndex

    Box(modifier = Modifier.fillMaxSize()) {

        // A wall of speech bubbles
        SightWordsBackdrop()
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            val currentWord = viewModel.currentWord
            if (isPortraitNow()) {
                BackButtonWithText(
                    title = stringResource(R.string.sight_words),
                    onBackClick = { navController.popBackStack() }
                )

                // Upright: the word and its two buttons on top, the example sentences underneath
                Column(
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxWidth()
                        .padding(horizontal = Dimens16),
                    verticalArrangement = Arrangement.spacedBy(Dimens16, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // The font follows the word length so the card always fits the screen width
                    val cardWidthDp = LocalConfiguration.current.screenWidthDp - 32 - 56
                    val wordFont = minOf(SightWordFont.value, cardWidthDp / (currentWord.word.length.coerceAtLeast(1) * 0.62f)).coerceAtLeast(36f)
                    Box(
                        Modifier
                            .padding(bottom = 8.dp)
                            .flashCard(Color(0xFFFF6F91), 28.dp, 8.dp)
                            .padding(horizontal = 28.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = currentWord.word,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = wordFont.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E1F5E),
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens20)) {
                        KidsIconButton(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            onClick = { viewModel.speak(currentWord.word) },
                            type = ButtonType.BLUE
                        )

                        KidsIconButton(
                            icon = Icons.Filled.Bolt,
                            onClick = { navController.navigate(RouteNavigation.SightWordSpeed.route) },
                            type = ButtonType.ORANGE
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = Dimens16, end = Dimens16, top = Dimens8),
                    verticalArrangement = Arrangement.spacedBy(Dimens12)
                ) {
                    items(currentWord.useCases) { useCase ->
                        UseCaseCard(
                            description = useCase.description,
                            example = useCase.example,
                            currentWord = currentWord.word,
                            onSpeak = { viewModel.speak(it) }
                        )
                    }
                }
            } else {
            Row(Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.weight(0.4f),
                ){
                    BackButtonWithText(
                        title = stringResource(R.string.sight_words),
                        onBackClick = { navController.popBackStack() }
                    )
                    Spacer(Modifier.weight(1f))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimens20),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // The word on a big flash card
                        Box(
                            Modifier
                                .padding(bottom = 8.dp)
                                .flashCard(Color(0xFFFF6F91), 28.dp, 8.dp)
                                .padding(horizontal = 36.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = currentWord.word,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = SightWordFont
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E1F5E)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(Dimens16)) {
                            KidsIconButton(
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                onClick = { viewModel.speak(currentWord.word) },
                                type = ButtonType.BLUE
                            )

                            KidsIconButton(
                                icon = Icons.Filled.Bolt,
                                onClick = { navController.navigate(RouteNavigation.SightWordSpeed.route) },
                                type = ButtonType.ORANGE
                            )
                        }

                    }
                    Spacer(Modifier.weight(1f))
                }


                // 🔹 RIGHT SIDE
                LazyColumn(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxHeight().padding(top = Dimens16,end = Dimens16),
                    verticalArrangement = Arrangement.spacedBy(Dimens12)
                ) {

                    items(currentWord.useCases) { useCase ->

                        UseCaseCard(
                            description = useCase.description,
                            example = useCase.example,
                            currentWord = currentWord.word,
                            onSpeak = { viewModel.speak(it) }
                        )
                    }
                }
            }
            }

            Row(
                modifier = Modifier
                    .padding(start = DeviceInfo.screenHorizontalPadding(), end = Dimens16)
                    .padding(bottom = Dimens16, top = Dimens8),
                verticalAlignment = Alignment.Bottom
            ) {

                KidsActionButton(
                    text = stringResource(R.string.previous),
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    type = if (isFirst) ButtonType.DISABLE else ButtonType.ORANGE,
                    isSmall = true,
                    onClick = { viewModel.previousWord() }
                )

                Spacer(modifier = Modifier.weight(1f))

                KidsActionButton(
                    text = stringResource(R.string.next),
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    type = if (isLast) ButtonType.DISABLE else ButtonType.ORANGE,
                    isIconStart = false,
                    isSmall = true,
                    onClick = { viewModel.nextWord() }
                )
            }
        }
    }
}
