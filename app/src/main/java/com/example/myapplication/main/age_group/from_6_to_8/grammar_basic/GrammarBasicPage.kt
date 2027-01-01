package com.example.myapplication.main.age_group.from_6_to_8.grammar_basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.presentation.model.activities_age_6_8_grammar_basics
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.utils.AudioPlayerManager
import kotlinx.coroutines.launch

@Composable
fun GrammarBasicPage(
    navController: NavController
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        // the harbour shows fully here (no cream wash); the four topics are boats on its water
        HarbourBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                // not the bottom: the jetty stands on the very edge of the screen
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
        ) {
            BackButtonWithText(
                title = stringResource(R.string.grammarBasics),
                onBackClick = { navController.popBackStack() }
            )

            GrammarBoats(
                activities = activities_age_6_8_grammar_basics,
                onOpen = { activity ->
                    AudioPlayerManager.playSoundMenuClick()
                    scope.launch {
                        val allowed = if (activity.moduleId.isNotEmpty()) accessVM.checkAccess(activity.moduleId) else true
                        if (allowed) navController.navigate(activity.destination)
                    }
                },
                onChallenge = {
                    AudioPlayerManager.playSoundMenuClick()
                    navController.navigate(RouteNavigation.MixedGrammarChallenge.route)
                }
            )
        }
    }
}
