package com.example.myapplication.main.age_group

import androidx.activity.compose.BackHandler
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.AgeWorldTheme
import com.example.myapplication.main.common.AgeWorldMap
import com.example.myapplication.main.common.AgeWorldBackground
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.presentation.model.activities_age_3_5
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.ToolbarIconSize
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.launch

@Composable
fun AgeGroup3to5Page(
    navController: NavController,
    viewModel: AgeGroup3to5ViewModel = hiltViewModel()
) {
    val accessVM = LocalAccessSheetViewModel.current
    // Back on an age menu: an activity that was opened but not really started costs nothing.
    androidx.compose.runtime.LaunchedEffect(Unit) { accessVM.cancelArmedFreeWindow() }
    val accessUserState by accessVM.userState.collectAsState()
    val showLocks = !accessUserState.isPremium && !accessVM.locksHidden
    val scope = rememberCoroutineScope()

    val screenHeight = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
    val headerHeight = DeviceInfo.screenTopPadding() + Dimens8 + ToolbarIconSize
    val gridOverhead = Dimens16 + Dimens12
    val tileHeight = (screenHeight - headerHeight - gridOverhead) / 2

    var showArrangeSheet by rememberSaveable { mutableStateOf(false) }
    var arrangeMode by rememberSaveable { mutableStateOf(viewModel.getArrangeMode()) }

    // Feeds grid scroll movement to the mascot so it can lean and bounce
    var mascotScrollOffset by remember { mutableFloatStateOf(0f) }
    val mascotScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                mascotScrollOffset += consumed.x + consumed.y
                return Offset.Zero
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AgeWorldBackground(AgeWorldTheme.Explorers)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackButtonWithText(
                title = stringResource(R.string.level1_title),
                onBackClick = { navController.popBackStack() },
                modifier = Modifier
            )

            AgeWorldMap(
                activities = activities_age_3_5,
                theme = AgeWorldTheme.Explorers,
                isLocked = { showLocks && accessVM.isPremiumModule(it.moduleId) }
            ) { activity ->
                AudioPlayerManager.playSoundMenuClick()
                scope.launch {
                    val allowed = accessVM.checkTile(activity.moduleId)
                    if (allowed) {
                        if (activity.moduleId == ModuleID.ARRANGE_LETTER_SEQUENCE) {
                            showArrangeSheet = true
                        } else {
                            navController.navigate(activity.destination)
                        }
                    }
                }
            }
        }

        // Inline sheet overlay
        AnimatedVisibility(
            visible = showArrangeSheet,
            enter = fadeIn(animationSpec = tween(200)),
            exit  = fadeOut(animationSpec = tween(200))
        ) {
            BackHandler(enabled = showArrangeSheet) { showArrangeSheet = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { showArrangeSheet = false }
            ) {
                AnimatedVisibility(
                    visible = showArrangeSheet,
                    enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(320)),
                    exit  = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(260)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    LetterStyleSheet(
                        selectedMode = arrangeMode,
                        onModeSelected = { arrangeMode = it },
                        onClose = { showArrangeSheet = false },
                        onStart = {
                            scope.launch {
                                // The tile no longer gates (the child still picks a mode); the popup comes here.
                                if (!accessVM.checkPick(ModuleID.ARRANGE_LETTER_SEQUENCE)) {
                                    showArrangeSheet = false
                                    return@launch
                                }
                                viewModel.saveArrangeMode(arrangeMode)
                                showArrangeSheet = false
                                navController.navigate(
                                    RouteNavigation.ArrangeLetterInSequence.createRoute(arrangeMode.name)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(if (isPortraitNow()) 1f else 0.8f)
                    )
                }
            }
        }
    }
}
