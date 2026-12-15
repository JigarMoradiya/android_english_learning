package com.example.myapplication.main.age_group.from_6_to_8.common.lesson

import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.SentenceLevel
import com.example.myapplication.data.model.SentenceUnit
import com.example.myapplication.data.model.UnitSelectionScreen
import com.example.myapplication.main.age_group.from_6_to_8.common.StyledRow
import com.example.myapplication.main.age_group.from_6_to_8.common.lesson.view_model.SentenceLessonViewModel
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import com.google.gson.Gson
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@Composable
fun SentenceLessonPage(
    screenType : UnitSelectionScreen,
    unit : SentenceUnit,
    level : SentenceLevel,
    navController: NavController,
    viewModel: SentenceLessonViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Picker page: an activity armed by the tile that led here does not count while the child just browses.
    val lessonAccessVM = LocalAccessSheetViewModel.current
    LaunchedEffect(Unit) { lessonAccessVM.cancelArmedFreeWindow() }
    LaunchedEffect(Unit) {
        viewModel.setScreenTypeAndUnit(screenType,unit,level)
    }

    Box(modifier = Modifier.fillMaxSize()) {

        KidsGradientBackground(gradient = KidsGradient.peachYellow, shape = KidsFloatingShape.curveLines)

        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {

            BackButtonWithText(
                title = stringResource(R.string.lessons_of, viewModel.unitTitle),
                onBackClick = { navController.popBackStack() }
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(if (isPortraitNow()) 1 else 2),
                modifier = Modifier
                    .padding(horizontal = maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp) + 8.dp)
                    .padding(bottom = Dimens8)
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                itemsIndexed(uiState.lessons) { index, item ->
                    val isCompleted = viewModel.isCompleted(item.id)
                    LessonCard(
                        index = index,
                        title = item.title,
                        imageRes = getImageResForSentence(item.imageName),
                        completed = isCompleted,
                        onPlay = {
                            if (screenType == UnitSelectionScreen.READ_AND_LISTEN_SENTENCE){
                                navController.navigate(RouteNavigation.ReadAndListen.readAndListen(screenType.name, Gson().toJson(item)))
                            }else if (screenType == UnitSelectionScreen.ONE_WORD_ANSWER){
                                navController.navigate(RouteNavigation.OneWordAnswer.oneWordAnswer(screenType.name, Gson().toJson(item), level.name))
                            }else if (screenType == UnitSelectionScreen.FILL_THE_MISSING_WORD){
                                navController.navigate(RouteNavigation.FillTheMissingWord.fillTheMissingWord(screenType.name, Gson().toJson(item), level.name))
                            }
                        }
                    )
                }
            }

        }
    }
}

private val LessonTints = listOf(
    Color(0xFFFF6F91), Color(0xFFFF8A3D), Color(0xFF3CCF6E),
    Color(0xFF2FA3E6), Color(0xFF9C5BD6), Color(0xFFFFB020)
)

/** A lesson picture card: the lesson's picture in a tilted frame, its title, and a Play / Again button. */
@Composable
private fun LessonCard(index: Int, title: String, imageRes: Int?, completed: Boolean, onPlay: () -> Unit) {
    val tint = LessonTints[index % LessonTints.size]
    val tilt = if (index % 2 == 0) -2.5f else 2.5f
    Box(Modifier.padding(bottom = 6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .flashCard(tint, corner = 20.dp)
                .clickable { onPlay() }
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Box {
                Box(
                    Modifier
                        .rotate(tilt)
                        .size(102.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(5.dp)
                ) {
                    if (imageRes != null) {
                        Image(
                            painter = painterResource(imageRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = (-8).dp, y = (-8).dp)
                        .size(30.dp)
                        .background(if (completed) Color(0xFF3CCF6E) else tint, CircleShape)
                        .border(2.5.dp, Color.White, CircleShape)
                ) {
                    Text(if (completed) "✓" else "${index + 1}", color = Color.White, fontSize = 13.sp, style = MaterialTheme.typography.labelMedium.baloo())
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Text(title, color = PlayPalette.Ink, maxLines = 2, style = MaterialTheme.typography.titleSmall.scaled().baloo())
                val lip = if (completed) Color(0xFF2582B3) else Color(0xFF2E9E5B)
                val face = if (completed) Color(0xFF2FA3E6) else Color(0xFF3CCF6E)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .padding(bottom = 3.dp)
                        .drawBehind { drawRoundRect(lip, Offset(0f, 3.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                        .background(face, CircleShape)
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                ) {
                    Text(if (completed) "↺" else "▶", color = Color.White, fontSize = 12.sp)
                    Text(if (completed) "Again" else "Play", color = Color.White, style = MaterialTheme.typography.labelLarge.scaled().baloo())
                }
            }
        }
    }
}
