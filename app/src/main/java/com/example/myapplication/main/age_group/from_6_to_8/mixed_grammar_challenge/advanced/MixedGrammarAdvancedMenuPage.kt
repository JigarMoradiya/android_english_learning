package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.advanced

import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.min
import androidx.navigation.NavController
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.buttons.KidsActivityCard
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@Composable
fun MixedGrammarAdvancedMenuPage(navController: NavController) {
    Box(Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFE9F0), bottom = Color(0xFFFFCFDE))
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BackButtonWithText("Advanced", onBackClick = { navController.popBackStack() })
            ChallengeStationRow {
                ChallengeStationCard("Fix the Sentence", "Correct the errors", Icons.Filled.ContentCut, Color(0xFFE5484D), 0, Modifier.weight(1f).fillMaxHeight()) {
                    navController.navigate(RouteNavigation.FixTheSentence.route)
                }
                ChallengeStationCard("Sentence Builder", "Build it right", Icons.Filled.PostAdd, Color(0xFF2FA3E6), 1, Modifier.weight(1f).fillMaxHeight()) {
                    navController.navigate(RouteNavigation.GrammarSentenceBuilder.route)
                }
                ChallengeStationCard("Fill the Blanks", "Complete the gaps", Icons.Filled.EditNote, Color(0xFFFF8A3D), 2, Modifier.weight(1f).fillMaxHeight()) {
                    navController.navigate(RouteNavigation.GrammarFillTheBlanks.route)
                }
            }

        }
    }
}