package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_list

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.ChalkboardBackdrop


@Composable
fun VocabularyBuildingPage(
    navController: NavController,
    onDetailClick : (String,String) -> Unit
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {

        // A classroom chalkboard
        ChalkboardBackdrop()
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

                items(vocabularyCategoryDataList) { category ->
                    val str = stringResource(id = category.titleRes)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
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
