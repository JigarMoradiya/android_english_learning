package com.example.myapplication.main.age_group.from_5_to_7.singular_plural

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.example.myapplication.data.access.ModuleID
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import androidx.compose.foundation.layout.Arrangement
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHorizontalCircle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.min
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActivityCard
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.LessonNotebookBackdrop

@Composable
fun SingularPluralActivitiesPage(navController: NavController) {
    val accessVM = LocalAccessSheetViewModel.current
    val pickScope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize()) {
        // A page of a school notebook
        LessonNotebookBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackButtonWithText(
                title = "Singular & Plural",
                onBackClick = { navController.popBackStack() }
            )

            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val spacing = Dimens16
                val cardWidth = (maxWidth - spacing * 8) / 3
                val cardHeight = maxHeight * 0.7f
                val size = min(cardWidth,cardHeight)
                if (isPortraitNow()) {
                    // Upright: the three cards stacked, as big as the screen allows
                    val stackedGap = 28.dp // room for each card's lip so the cards never touch
                    val stackedSize = min(maxWidth * 0.52f, (maxHeight - stackedGap * 4) / 3)
                    Column(
                        modifier = Modifier.fillMaxSize().padding(bottom = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(stackedGap, Alignment.CenterVertically)
                    ) {
                        KidsActivityCard(
                            size = stackedSize,
                            title = stringResource(R.string.match_singular_plural),
                            icon = Icons.Filled.SwapHorizontalCircle,
                            accentColor = Color(0xFF105BAB),
                            candy = true
                        ) {
                            pickScope.launch { if (accessVM.checkPick(ModuleID.SINGULAR_PLURAL)) navController.navigate(RouteNavigation.MatchSingularPlural.route) }
                        }
                        KidsActivityCard(
                            size = stackedSize,
                            title = stringResource(R.string.choose_correct_form),
                            icon = Icons.Filled.CheckCircle,
                            accentColor = Color(0xFFD81B60),
                            candy = true
                        ) {
                            pickScope.launch { if (accessVM.checkPick(ModuleID.SINGULAR_PLURAL)) navController.navigate(RouteNavigation.ChooseSingularPluralForm.route) }
                        }
                        KidsActivityCard(
                            size = stackedSize,
                            title = stringResource(R.string.spot_wrong_plural),
                            icon = Icons.Filled.Search,
                            accentColor = Color(0xFF1E8449),
                            candy = true
                        ) {
                            pickScope.launch { if (accessVM.checkPick(ModuleID.SINGULAR_PLURAL)) navController.navigate(RouteNavigation.SpotWrongPlural.route) }
                        }
                    }
                } else
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.weight(1f))
                    KidsActivityCard(
                        size = size,
                        title = stringResource(R.string.match_singular_plural),
                        icon = Icons.Filled.SwapHorizontalCircle,
                        accentColor = Color(0xFF105BAB),
                        candy = true
                    ) {
                        // This hub is a picker: the tile does not gate, the popup comes here.
                        pickScope.launch { if (accessVM.checkPick(ModuleID.SINGULAR_PLURAL)) navController.navigate(RouteNavigation.MatchSingularPlural.route) }
                    }
                    Spacer(Modifier.width(spacing))
                    KidsActivityCard(
                        size = size,
                        title = stringResource(R.string.choose_correct_form),
                        icon = Icons.Filled.CheckCircle,
                        accentColor = Color(0xFFD81B60),
                        candy = true
                    ) {
                        pickScope.launch { if (accessVM.checkPick(ModuleID.SINGULAR_PLURAL)) navController.navigate(RouteNavigation.ChooseSingularPluralForm.route) }
                    }
                    Spacer(Modifier.width(spacing))
                    KidsActivityCard(
                        size = size,
                        title = stringResource(R.string.spot_wrong_plural),
                        icon = Icons.Filled.Search,
                        accentColor = Color(0xFF1E8449),
                        candy = true
                    ) {
                        pickScope.launch { if (accessVM.checkPick(ModuleID.SINGULAR_PLURAL)) navController.navigate(RouteNavigation.SpotWrongPlural.route) }
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
