package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.beginner

import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.ChallengeStationRow
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.ChallengeStationCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.TouchApp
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
import com.example.myapplication.main.common.KidsGradientBackground

@Composable
fun MixedGrammarBeginnerMenuPage(navController: NavController) {
    Box(Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFE4F7E9), bottom = Color(0xFFC4EBCB))
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackButtonWithText(stringResource(R.string.grammar_challenge_beginner), onBackClick = { navController.popBackStack() })

            ChallengeStationRow(sidePadding = 120.dp) {
                ChallengeStationCard(stringResource(R.string.tap_the_word_), stringResource(R.string.tap_the_right_word_in_the_sentence), Icons.Filled.TouchApp, Color(0xFF3CCF6E), 0, Modifier.weight(1f).fillMaxHeight()) {
                    navController.navigate(RouteNavigation.TapTheWord.route)
                }
                ChallengeStationCard(stringResource(R.string.multiple_choice), stringResource(R.string.pick_the_correct_option), Icons.Filled.CheckCircle, Color(0xFF2FA3E6), 1, Modifier.weight(1f).fillMaxHeight()) {
                    navController.navigate(RouteNavigation.GrammarMultipleChoice.route)
                }
            }

        }
    }
}

