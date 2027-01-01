package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge

import com.example.myapplication.main.common.PlayGardenBackdrop
import com.example.myapplication.main.common.SceneArt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import kotlinx.coroutines.launch

@Composable
fun MixedGrammarChallengePage(navController: NavController) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        // the garden shows fully here, no cream wash over it
        // the garden shows fully here (no cream wash), with its trees low enough to stand below the boards
        PlayGardenBackdrop(art = SceneArt.GARDEN_LOW)
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackButtonWithText("Grammar Challenge", onBackClick = { navController.popBackStack() })

            // Beginner is FREE_LIMITED (daily limit for free users), Medium and Advanced are PREMIUM
            fun open(module: String, route: String): () -> Unit = {
                scope.launch { if (accessVM.checkAccess(module)) navController.navigate(route) }
            }
            ChallengeSignpost(
                listOf(
                    ChallengeLevel("Beginner", "Start simple", 1, Color(0xFF34B869), Color(0xFF1F8A49), Color(0xFFDDF6E5), R.drawable.ic_level_seed,
                        open(ModuleID.GRAMMAR_CHALLENGE_BEGINNER, RouteNavigation.MixedGrammarBeginner.route)),
                    ChallengeLevel("Medium", "Step it up", 2, Color(0xFFF98A2B), Color(0xFFC55F12), Color(0xFFFFE9D5), R.drawable.ic_level_rocket,
                        open(ModuleID.GRAMMAR_CHALLENGE_MEDIUM, RouteNavigation.DragToGrammarBucket.route)),
                    ChallengeLevel("Advanced", "Master level", 3, Color(0xFFEE5C8A), Color(0xFFB83462), Color(0xFFFFE3EC), R.drawable.ic_level_trophy,
                        open(ModuleID.GRAMMAR_CHALLENGE_ADVANCED, RouteNavigation.MixedGrammarAdvanced.route)),
                )
            )
        }
    }
}
