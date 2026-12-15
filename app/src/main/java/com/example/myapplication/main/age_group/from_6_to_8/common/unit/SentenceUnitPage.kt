package com.example.myapplication.main.age_group.from_6_to_8.common.unit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.common.AppToolbarDropDownOnRight
import com.example.myapplication.data.model.SentenceLevel
import com.example.myapplication.data.model.UnitSelectionScreen
import com.example.myapplication.main.age_group.from_6_to_8.common.StyledColumn
import com.example.myapplication.main.age_group.from_6_to_8.common.unit.view_model.SentenceUnitViewModel
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.PrimaryBlue
import com.example.myapplication.ui.theme.PrimaryGreen
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@Composable
fun SentenceUnitPage(
    screenType : UnitSelectionScreen,
    navController: NavController,
    viewModel: SentenceUnitViewModel = hiltViewModel()
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Picker page: an activity armed by the tile that led here does not count while the child just browses.
    LaunchedEffect(Unit) { accessVM.cancelArmedFreeWindow() }

    LaunchedEffect(Unit) {
        viewModel.setScreenType(screenType)
    }
    val hideProgressFor = setOf(
        UnitSelectionScreen.MATCH_THE_PICTURE,
        UnitSelectionScreen.WHICH_SENTENCE_SOUNDS_RIGHT,
        UnitSelectionScreen.FIND_THE_CORRECT_WRITING,
        UnitSelectionScreen.SENTENCE_CHECK,
        UnitSelectionScreen.BUILD_THE_SENTENCE
    )

    Box(modifier = Modifier.fillMaxSize()) {

        KidsGradientBackground(gradient = KidsGradient.peachYellow, shape = KidsFloatingShape.leaves)

        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {

            if (screenType in hideProgressFor){
                BackButtonWithText(
                    title = stringResource(R.string.list_of_chapters),
                    onBackClick = { navController.popBackStack() }
                )
            }else if (isPortraitNow()){
                // upright: the title keeps its whole line and the two levels are shown as buttons under it
                // (the dropdown toolbar splits the line in half)
                BackButtonWithText(
                    title = stringResource(R.string.list_of_chapters),
                    onBackClick = { navController.popBackStack() }
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = Dimens8)
                ) {
                    SentenceLevel.entries.forEach { lvl ->
                        KidsActionButton(
                            text = lvl.title,
                            type = if (lvl == uiState.level) ButtonType.BLUE else ButtonType.DISABLE,
                            isSmall = true,
                            onClick = { viewModel.changeLevel(lvl) }
                        )
                    }
                }
            }else{
                AppToolbarDropDownOnRight(
                    modifier = Modifier.fillMaxWidth(),
                    title = stringResource(R.string.list_of_chapters),
                    currentSelected = uiState.level.title,
                    modes = SentenceLevel.entries.map { it.title },
                    onItemChange = {
                        val level = SentenceLevel.entries.first { m -> m.title == it }
                        viewModel.changeLevel(level)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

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

                itemsIndexed(uiState.sentenceUnitsList) { index, item ->

                    ChapterCard(
                        index = index,
                        title = item.title,
                        description = item.description,
                        showProgress = screenType !in hideProgressFor,
                        completed = viewModel.getLessonCounts(item.unit).first,
                        total = viewModel.getLessonCounts(item.unit).second,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                AudioPlayerManager.playSoundMenuClick()

                                val navigate: () -> Unit = {
                                    when (screenType) {
                                        UnitSelectionScreen.MATCH_THE_PICTURE ->
                                            navController.navigate(RouteNavigation.MatchThePicture.matchThePicture(item.unit.name, uiState.level.name))
                                        UnitSelectionScreen.WHICH_SENTENCE_SOUNDS_RIGHT ->
                                            navController.navigate(RouteNavigation.WhichSentenceSoundRight.whichSentenceSoundRight(item.unit.name, uiState.level.name))
                                        UnitSelectionScreen.FIND_THE_CORRECT_WRITING ->
                                            navController.navigate(RouteNavigation.FindTheCorrectWriting.findTheCorrectWriting(item.unit.name, uiState.level.name))
                                        UnitSelectionScreen.SENTENCE_CHECK ->
                                            navController.navigate(RouteNavigation.SentenceCheck.sentenceCheck(item.unit.name, uiState.level.name))
                                        UnitSelectionScreen.BUILD_THE_SENTENCE ->
                                            navController.navigate(RouteNavigation.SentenceBuilder.sentenceBuilder(item.unit.name, uiState.level.name))
                                        else ->
                                            navController.navigate(RouteNavigation.SentenceLessonList.sentenceLessonList(screenType.name, item.unit.name, uiState.level.name))
                                    }
                                }

                                // Premium-only screens: every unit requires subscription
                                val premiumModuleId: String? = when (screenType) {
                                    UnitSelectionScreen.MATCH_THE_PICTURE           -> ModuleID.MATCH_THE_PICTURE
                                    UnitSelectionScreen.WHICH_SENTENCE_SOUNDS_RIGHT -> ModuleID.WHICH_SENTENCE_RIGHT
                                    UnitSelectionScreen.FIND_THE_CORRECT_WRITING    -> ModuleID.FIND_CORRECT_WRITING
                                    UnitSelectionScreen.BUILD_THE_SENTENCE          -> ModuleID.SENTENCE_BUILDER
                                    UnitSelectionScreen.SENTENCE_CHECK              -> ModuleID.SENTENCE_CHECK
                                    else                                             -> null
                                }

                                scope.launch {
                                    val moduleId = when {
                                        premiumModuleId != null -> premiumModuleId
                                        index > 0 && !accessVM.usesFreeWindow -> ModuleID.READ_LISTEN_PREMIUM_UNIT
                                        else -> when (screenType) {
                                            UnitSelectionScreen.READ_AND_LISTEN_SENTENCE -> ModuleID.READ_LISTEN
                                            UnitSelectionScreen.ONE_WORD_ANSWER          -> ModuleID.ONE_WORD_ANSWER
                                            UnitSelectionScreen.FILL_THE_MISSING_WORD    -> ModuleID.FILL_MISSING_WORD
                                            else                                         -> ModuleID.READ_LISTEN
                                        }
                                    }
                                    if (accessVM.checkAccess(moduleId)) navigate()
                                }
                            }
                    )
                }
            }

        }
    }
}

private val ChapterTints = listOf(
    Color(0xFFFF6F91), Color(0xFFFF8A3D), Color(0xFF3CCF6E),
    Color(0xFF2FA3E6), Color(0xFF9C5BD6), Color(0xFFFFB020)
)

/** A chapter flash card: a numbered medal, title, one-line description and a progress bar. */
@Composable
private fun ChapterCard(
    index: Int,
    title: String,
    description: String,
    showProgress: Boolean,
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val tint = ChapterTints[index % ChapterTints.size]
    val fraction = if (total > 0) completed / total.toFloat() else 0f
    // Orange and yellow washes look just like the peach page, so those cards stay whiter
    // (the coloured medal, lip and bubble still carry the colour)
    val warm = index % ChapterTints.size == 1 || index % ChapterTints.size == 5
    val wash = if (warm) 0.03f else 0.10f
    val bubble = if (warm) 0.45f else 0.14f
    Box(modifier.padding(bottom = 6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .flashCard(tint, corner = 18.dp)
                // A wash of the chapter colour and a big soft bubble in the corner, so cards aren't plain white
                .drawBehind {
                    val r = 18.dp.toPx()
                    val shape = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r, r))) }
                    clipPath(shape) {
                        drawRect(tint.copy(alpha = wash))
                        drawCircle(
                            tint.copy(alpha = bubble),
                            radius = 45.dp.toPx(),
                            center = Offset(size.width - 17.dp.toPx(), 11.dp.toPx())
                        )
                    }
                }
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(58.dp)
                    .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.75f), tint)), CircleShape)
                    .border(3.dp, Color.White, CircleShape)
            ) {
                Text("${index + 1}", color = Color.White, style = MaterialTheme.typography.titleMedium.scaled().baloo())
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(title, color = PlayPalette.Ink, maxLines = 1, style = MaterialTheme.typography.titleSmall.scaled().baloo())
                Text(description, color = PlayPalette.Ink.copy(alpha = 0.6f), maxLines = 2, style = MaterialTheme.typography.labelMedium.scaled())
                if (showProgress) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f).height(8.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f))) {
                            if (fraction > 0f) {
                                Box(Modifier.fillMaxWidth(fraction.coerceAtLeast(0.06f)).fillMaxHeight().background(tint, CircleShape))
                            }
                        }
                        Text("$completed/$total", color = tint, style = MaterialTheme.typography.labelMedium.scaled().baloo())
                    }
                }
            }
        }
    }
}
