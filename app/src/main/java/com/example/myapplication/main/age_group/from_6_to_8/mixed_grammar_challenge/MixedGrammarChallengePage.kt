package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.ChallengeStationRow
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.ChallengeStationCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActivityCard
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@Composable
fun MixedGrammarChallengePage(navController: NavController) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFF3DC), bottom = Color(0xFFFFDDB8))
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackButtonWithText("Grammar Challenge", onBackClick = { navController.popBackStack() })

            ChallengeStationRow {
                // Beginner: FREE_LIMITED — daily limit for free users, unlimited premium
                ChallengeStationCard("Beginner", "Start simple", Icons.Filled.Star, Color(0xFF3CCF6E), 0, Modifier.weight(1f).fillMaxHeight()) {
                    scope.launch {
                        val allowed = accessVM.checkAccess(ModuleID.GRAMMAR_CHALLENGE_BEGINNER)
                        if (allowed) navController.navigate(RouteNavigation.MixedGrammarBeginner.route)
                    }
                }
                // Medium: PREMIUM
                ChallengeStationCard("Medium", "Step it up", Icons.Filled.Whatshot, Color(0xFFFF8A3D), 1, Modifier.weight(1f).fillMaxHeight()) {
                    scope.launch {
                        val allowed = accessVM.checkAccess(ModuleID.GRAMMAR_CHALLENGE_MEDIUM)
                        if (allowed) navController.navigate(RouteNavigation.DragToGrammarBucket.route)
                    }
                }
                // Advanced: PREMIUM
                ChallengeStationCard("Advanced", "Master level", Icons.Filled.EmojiEvents, Color(0xFFFF6F91), 2, Modifier.weight(1f).fillMaxHeight()) {
                    scope.launch {
                        val allowed = accessVM.checkAccess(ModuleID.GRAMMAR_CHALLENGE_ADVANCED)
                        if (allowed) navController.navigate(RouteNavigation.MixedGrammarAdvanced.route)
                    }
                }
            }
        }
    }
}


