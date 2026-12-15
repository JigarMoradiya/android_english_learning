package com.example.myapplication.main.age_group.from_5_to_7.missing_letter

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.from_5_to_7.missing_letter.components.MissingLetterScreen
import com.example.myapplication.main.age_group.from_5_to_7.missing_letter.view_model.DifficultyLevel
import com.example.myapplication.main.age_group.from_5_to_7.missing_letter.view_model.MissingLetterViewModel57
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.CountdownBadge
import com.example.myapplication.main.common.InstructionBadge
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.JigsawBackdrop
import com.example.myapplication.main.common.buttons.KidsLabel

@Composable
fun MissingLetterPage57(
    navController: NavController,
    difficultyLevel: DifficultyLevel,
    viewModel: MissingLetterViewModel57 = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.setDifficulty(difficultyLevel) }

    val uiState = viewModel.uiState

    Box(modifier = Modifier.fillMaxSize()) {
        // A peach puzzle mat
        JigsawBackdrop(Color(0xFFFFE0BF), Color(0xFFFFB78C))
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (isPortraitNow()) {
                // Upright: title and round on one line, the hint or countdown under them
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackButtonWithText(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.missing_letter),
                        onBackClick = { navController.popBackStack() }
                    )
                    KidsLabel("${uiState.round}/${uiState.totalRounds}")
                }
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = Dimens16),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.showSuccess) {
                        CountdownBadge(
                            count = uiState.countdownValue,
                            text = stringResource(R.string.next_word_in)
                        )
                    } else {
                        InstructionBadge(text = stringResource(R.string.drag_letters_to_complete_word))
                    }
                }
            } else
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButtonWithText(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.missing_letter),
                    onBackClick = { navController.popBackStack() }
                )

                if (uiState.showSuccess) {
                    KidsLabel("${uiState.round}/${uiState.totalRounds}")

                    CountdownBadge(
                        count = uiState.countdownValue,
                        modifier = Modifier.padding(end = Dimens16),
                        text = stringResource(R.string.next_word_in)
                    )
                } else {
                    InstructionBadge(
                        text = stringResource(R.string.drag_letters_to_complete_word),
                        modifier = Modifier.padding(end = Dimens16))

                    KidsLabel("${uiState.round}/${uiState.totalRounds}")
                }
            }

            MissingLetterScreen(viewModel, modifier = Modifier.fillMaxSize())
        }
        if (uiState.showResult) {
            ActivityCompletePopup(
                stars = when {
                    uiState.correctCount.toFloat() / uiState.totalRounds >= 0.8f -> 3
                    uiState.correctCount.toFloat() / uiState.totalRounds >= 0.5f -> 2
                    else -> 1
                },
                score = uiState.correctCount,
                total = uiState.totalRounds,
                scoreLabel = if (uiState.correctCount == uiState.totalRounds) "perfect! 🎯" else "first try 🎯",
                feedbackTextRes = uiState.feedbackTextRes,
                feedbackSubTextRes = uiState.feedbackSubTextRes,
                onNext = { viewModel.restartGame() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
