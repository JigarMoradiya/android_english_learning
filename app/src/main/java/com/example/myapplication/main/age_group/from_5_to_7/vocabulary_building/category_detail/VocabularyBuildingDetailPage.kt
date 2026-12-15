package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.data.model.VocabularyCategoryType
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_detail.components.WordCard
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_detail.view_model.VocabularyBuildingDetailViewModel
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground


@Composable
fun VocabularyBuildingDetailPage(
    navController: NavController,
    categoryType : String, title : String,
    viewModel: VocabularyBuildingDetailViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState
    LaunchedEffect(Unit) {
        viewModel.getDetailList(categoryType)
    }

    Box(modifier = Modifier.fillMaxSize()) {

        KidsGradientBackground(gradient = KidsGradient.grayBlue, shape = KidsFloatingShape.dots)
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            BackButtonWithText(
                title = title,
                onBackClick = { navController.popBackStack() }
            )

            val gridState = rememberLazyGridState()
            LazyVerticalGrid(
                state = gridState,
                // two wider cards per row when held upright
                columns = GridCells.Fixed(if (isPortraitNow()) 2 else 3),
                // The right margin matches the left, so the last column does not touch the screen edge
                contentPadding = PaddingValues(
                    start = maxOf(DeviceInfo.screenHorizontalPadding(), Dimens16),
                    end = maxOf(DeviceInfo.screenHorizontalPadding(), Dimens16), top = Dimens16, bottom = Dimens16
                ),
                verticalArrangement = Arrangement.spacedBy(Dimens12),
                horizontalArrangement = Arrangement.spacedBy(Dimens12)
            ) {

                items(uiState.words) { word ->
                    WordCard(
                        buttonType = uiState.buttonType,
                        word = word,
                        img = word,
                        bgColor = viewModel.backgroundForCategory(word, categoryType),
                        isColorCategory = categoryType == VocabularyCategoryType.COLORS.name,
                        onSpeakClick = {
                            viewModel.speak(word)
                        }
                    )
                }
            }
        }
    }
}

