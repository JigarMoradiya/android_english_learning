package com.example.myapplication.main.age_group.from_6_to_8.read_listen

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.common.contactShadow
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.common.PortraitQuizStage
import com.example.myapplication.ui.theme.AppDimens.KidsIconSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.ReadSentenceItemNew
import com.example.myapplication.data.model.UnitSelectionScreen
import com.example.myapplication.main.age_group.from_6_to_8.read_listen.components.SentenceWordsView
import com.example.myapplication.main.age_group.from_6_to_8.read_listen.view_model.EchoPhase
import com.example.myapplication.main.age_group.from_6_to_8.read_listen.view_model.ReadAndListenViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsIconButton
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.KidIconMedium
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@Composable
fun ReadAndListenPage(
    screenType : UnitSelectionScreen,
    lessonData: ReadSentenceItemNew,
    navController: NavController,
    viewModel: ReadAndListenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.setScreenTypeAndLessonData(screenType,lessonData)
    }

    Box(modifier = Modifier.fillMaxSize()) {

        PlayWallBackdrop(top = Color(0xFFFFF6DF), bottom = Color(0xFFFFE7C4))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

            // 🔵 HEADER
            if (isPortraitNow()) {
                // upright: the title gets its own line, the three action buttons sit centred under it
                BackButtonWithText(
                    title = lessonData.title,
                    onBackClick = { navController.popBackStack() }
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens16, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens16).padding(bottom = Dimens8)
                ) {
                    KidsActionButton(
                        text = if (uiState.isSentenceJoined)
                            stringResource(R.string.split_sentences)
                        else stringResource(R.string.join_sentences),
                        type = ButtonType.BLUE,
                        onClick = { viewModel.toggleJoinWords() },
                        isSmall = true
                    )
                    KidsIconButton(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        onClick = { viewModel.speak() },
                        type = ButtonType.PINK,
                        size = KidsIconSize
                    )
                    KidsIconButton(
                        icon = Icons.Rounded.Mic,
                        onClick = { viewModel.echo() },
                        type = ButtonType.PURPLE,
                        size = KidsIconSize
                    )
                }
            } else Row(verticalAlignment = Alignment.CenterVertically) {
                BackButtonWithText(
                    modifier = Modifier.weight(1f),
                    title = lessonData.title,
                    onBackClick = { navController.popBackStack() }
                )

                KidsActionButton(
                    text = if (uiState.isSentenceJoined)
                        stringResource(R.string.split_sentences)
                    else stringResource(R.string.join_sentences),
                    type = ButtonType.BLUE,
                    onClick = { viewModel.toggleJoinWords() },
                    isSmall = true,
                    modifier = Modifier.padding(end = Dimens8)
                )

                KidsIconButton(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    onClick = {
                        viewModel.speak()
                    },
                    type = ButtonType.PINK,
                    size = KidIconMedium,
                    modifier = Modifier.padding(end = Dimens8)
                )

                // 🎤 Echo — read, listen, repeat (item 1.3)
                KidsIconButton(
                    icon = Icons.Rounded.Mic,
                    onClick = { viewModel.echo() },
                    type = ButtonType.PURPLE,
                    size = KidIconMedium,
                    modifier = Modifier.padding(end = Dimens16)
                )
            }

            // 🟡 MIDDLE (takes full remaining space)
            if (isPortraitNow()) {
                val photoRes = getImageResForSentence(uiState.lessonData?.imageName)
                // upright: a big square photo sized from the height that is left, the two arrows under it
                PortraitQuizStage(
                    modifier = Modifier.weight(1f),
                    hasImage = photoRes != null,
                    fallbackIcon = "📖",
                    belowImage = { 76.dp },
                    image = { side ->
                        if (photoRes != null) {
                            Box(
                                modifier = Modifier
                                    .size(side)
                                    .rotate(-1.2f)
                                    .contactShadow()
                                    .background(Color.White, RoundedCornerShape(16.dp))
                                    .padding(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(photoRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                )
                                Box(
                                    Modifier
                                        .align(Alignment.TopCenter)
                                        .offset(y = (-17).dp)
                                        .rotate(-3f)
                                        .size(64.dp, 18.dp)
                                        .background(Color(0xBFFFC233))
                                )
                            }
                        }
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                    ) {
                        StoryArrow(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, enabled = !viewModel.isAtFirst) { viewModel.previousSentence() }
                        StoryArrow(Icons.AutoMirrored.Rounded.KeyboardArrowRight, enabled = !viewModel.isAtLast) { viewModel.nextSentence() }
                    }
                }
            } else Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = Dimens16)
                ) {

                    StoryArrow(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, enabled = !viewModel.isAtFirst) { viewModel.previousSentence() }

                    Spacer(modifier = Modifier.weight(1f))

                    StoryArrow(Icons.AutoMirrored.Rounded.KeyboardArrowRight, enabled = !viewModel.isAtLast) { viewModel.nextSentence() }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = Dimens16)
                ) {

                    Spacer(modifier = Modifier.weight(1f))

                    val modifier : Modifier = if (isTablet){
                        val screenHeight = with(LocalDensity.current) {
                            LocalWindowInfo.current.containerSize.height.toDp()
                        }
                        Modifier.size(screenHeight * 0.6f) // 60% of screen height
                    } else{
                        Modifier.aspectRatio(1f) // perfect square
                    }

                    // 🟩 CENTER IMAGE
                    getImageResForSentence(uiState.lessonData?.imageName)?.let { resId ->
                        // Tilted photo frame with a strip of tape
                        Box(
                            modifier = modifier
                                .rotate(-1.2f)
                                .contactShadow()
                                .background(Color.White, RoundedCornerShape(16.dp))
                                .padding(8.dp)
                        ) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                            )
                            Box(
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-17).dp)
                                    .rotate(-3f)
                                    .size(64.dp, 18.dp)
                                    .background(Color(0xBFFFC233))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            // 🔵 FOOTER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dimens16),
                contentAlignment = Alignment.Center
            ) {
                SentenceWordsView(
                    words = viewModel.words,
                    isJoined = uiState.isSentenceJoined,
                    speakingIndex = uiState.joinSentenceSpeakingIndex,
                    currentWordIndex = uiState.splitSentenceWordIndex
                )
            }
        }

        // 🎤 Echo "your turn" banner (item 1.3)
        if (uiState.echoPhase == EchoPhase.YOUR_TURN) {
            Text(
                text = stringResource(R.string.your_turn_say_it),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = Dimens16)
                    .drawBehind { drawRoundRect(Color(0xFFC94A68), Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                    .background(Brush.verticalGradient(listOf(Color(0xFFFF8FA8), Color(0xFFFF6F91))), CircleShape)
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            )
        }
    }
}

/** A round candy arrow button for moving between sentences. */
@Composable
private fun StoryArrow(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    val lip = if (enabled) Color(0xFFCC6A1F) else Color(0xFF9A96A8)
    val face = if (enabled) listOf(Color(0xFFFFB020), Color(0xFFFF8A3D)) else listOf(Color(0xFFCFCBDA), Color(0xFFB9B4C8))
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(bottom = 4.dp)
            .size(58.dp)
            .drawBehind { drawCircle(lip, size.minDimension / 2f, Offset(size.width / 2f, size.height / 2f + 4.dp.toPx())) }
            .background(Brush.verticalGradient(face), CircleShape)
            .border(3.dp, Color.White, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
    }
}
