package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_list

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.layout.fillMaxHeight
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.getValue
import com.example.myapplication.main.common.rememberSceneTime
import kotlin.math.sin
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_list.view_model.VocabularyBuildingViewModel
import com.example.myapplication.main.age_group.presentation.model.vocabularyCategoryDataList
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.launch
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.VocabSkyBackdrop


@Composable
fun VocabularyBuildingPage(
    navController: NavController,
    onDetailClick : (String,String) -> Unit
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    val time by rememberSceneTime()

    Box(modifier = Modifier.fillMaxSize()) {

        // Up in the sky: the balloons float over drifting clouds, with green land below
        VocabSkyBackdrop()
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            BackButtonWithText(
                modifier = Modifier,
                title = stringResource(R.string.vocabulary_building),
                onBackClick = { navController.popBackStack() }
            )

            // Grid of activities
            val screenHeight = with(LocalDensity.current) {
                LocalWindowInfo.current.containerSize.height.toDp()
            }

            if (isPortraitNow()) {
                // Upright: every balloon is on screen at once, in a grid of two (no sideways scrolling)
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val gap = Dimens16
                    val rows = (vocabularyCategoryDataList.size + 1) / 2
                    val cellHeight = ((maxHeight - gap * 2 - gap * (rows - 1)) / rows).coerceAtLeast(110.dp)
                    val lastIndex = vocabularyCategoryDataList.lastIndex
                    val lonelyLast = vocabularyCategoryDataList.size % 2 == 1
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = Dimens16, end = Dimens16, top = gap, bottom = gap),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalArrangement = Arrangement.spacedBy(gap),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        gridItemsIndexed(
                            vocabularyCategoryDataList,
                            span = { index, _ -> GridItemSpan(if (lonelyLast && index == lastIndex) 2 else 1) }
                        ) { index, category ->
                            val str = stringResource(id = category.titleRes)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(cellHeight)
                                    // Each balloon bobs gently on its own beat
                                    .offset { IntOffset(0, (sin(time * 1.1f + index * 1.3f) * 8.dp.toPx()).toInt()) }
                                    .clickable {
                                        AudioPlayerManager.playSoundMenuClick()
                                        scope.launch {
                                            val allowed = if (category.moduleId.isNotEmpty())
                                                accessVM.checkAccess(category.moduleId)
                                            else true
                                            if (allowed) onDetailClick(category.type, str)
                                        }
                                    }
                            ) {
                                Image(
                                    painter = painterResource(id = category.imageName),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            } else
            LazyRow(
                contentPadding = PaddingValues(
                    start = maxOf(DeviceInfo.screenHorizontalPadding(), Dimens16),
                    end = maxOf(DeviceInfo.screenHorizontalPadding(), Dimens16), top = Dimens16
                ),
                horizontalArrangement = Arrangement.spacedBy(Dimens16),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeight * 0.6f)
            ) {

                itemsIndexed(vocabularyCategoryDataList) { index, category ->
                    val str = stringResource(id = category.titleRes)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            // Each balloon bobs gently on its own beat
                            .offset { IntOffset(0, (sin(time * 1.1f + index * 1.3f) * 8.dp.toPx()).toInt()) }
                            .clickable {
                                AudioPlayerManager.playSoundMenuClick()
                                scope.launch {
                                    val allowed = if (category.moduleId.isNotEmpty())
                                        accessVM.checkAccess(category.moduleId)
                                    else true
                                    if (allowed) onDetailClick(category.type, str)
                                }
                            }
                    ) {

                        Image(
                            painter = painterResource(id = category.imageName),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
