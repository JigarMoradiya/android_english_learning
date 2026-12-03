package com.example.myapplication.main.age_group.from_3_to_5.match_latters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.match_latters.view_model.MatchLettersViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BabyChick
import com.example.myapplication.main.common.FarmState
import com.example.myapplication.main.common.MamaHen
import com.example.myapplication.main.common.PartyConfetti
import com.example.myapplication.main.common.PlayExitButton
import com.example.myapplication.main.common.PlayShelf
import com.example.myapplication.main.common.PlayTableBackdrop
import com.example.myapplication.main.common.PlayHearts
import com.example.myapplication.main.common.PlayPromptPill
import com.example.myapplication.main.common.PlayRoundProgress
import com.example.myapplication.main.common.rememberSceneTime
import com.example.myapplication.utils.AudioPlayerManager
import kotlin.math.sin

// Match Letters (3-5) on the farm: the big letters are mama hens, the small letters are their chicks.
// Tap a hen and her chick (either order). A right pair makes the chick run to its mama and tuck in
// under her wing, with a cluck; a wrong pair makes the chicks wobble and costs a heart (hearts never
// end the game).
@Composable
fun MatchLettersPage(
    navController: NavController,
    viewModel: MatchLettersViewModel = hiltViewModel()
) {
    val ui = viewModel.uiState
    val time by rememberSceneTime()

    var lives by remember { mutableIntStateOf(3) }
    val wobble = remember { Animatable(0f) }
    LaunchedEffect(ui.wrongCount) {
        if (ui.wrongCount > 0) {
            lives = (lives - 1).coerceAtLeast(0)
            wobble.snapTo(0f)
            repeat(3) {
                wobble.animateTo(8f, tween(60))
                wobble.animateTo(-8f, tween(60))
            }
            wobble.snapTo(0f)
        }
    }
    LaunchedEffect(ui.round) { lives = 3 }
    // Sounds: a peep when a chick is picked, a cluck when a hen is picked, a happy sound on a match
    LaunchedEffect(ui.selectedLower) { if (ui.selectedLower != null) AudioPlayerManager.playThemeSound("farm_peep") }
    LaunchedEffect(ui.selectedUpper) { if (ui.selectedUpper != null) AudioPlayerManager.playThemeSound("farm_cluck") }
    LaunchedEffect(ui.matchedPairs.size) { if (ui.matchedPairs.isNotEmpty()) AudioPlayerManager.playThemeSound("farm_match") }

    Box(Modifier.fillMaxSize()) {
        // A barn: butter-coloured plank wall and a hay floor (same family as the Letter Recognition pages)
        PlayTableBackdrop(
            Modifier.fillMaxSize(), top = Color(0xFFFFF3D6), bottom = Color(0xFFFBE3A6), tableTop = 0.76f,
            garland = false, planks = true, floorTop = Color(0xFFF2DA84), floorBottom = Color(0xFFDDB447)
        )

        // Content stays inside the safe area; only the backdrop fills the whole screen
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val h = maxHeight
            val w = maxWidth
            val n = ui.currentBatch.size.coerceAtLeast(1)
            val size = minOf(h * 0.33f, w * 0.9f / (n + 0.25f * (n - 1)))
            val gap = size * 0.3f
            val rowW = size * n + gap * (n - 1)
            val left = (w - rowW) / 2
            fun slotX(i: Int) = left + (size + gap) * i
            val henY = h * 0.2f
            val chickY = h * 0.66f

            // The hens perch on a wooden shelf; the chicks stand on the hay floor
            PlayShelf(Modifier.offset(x = left - 14.dp, y = henY + size - 4.dp).width(rowW + 28.dp))

            // Mama hens
            ui.currentBatch.forEachIndexed { i, letter ->
                val matched = ui.matchedPairs.contains(letter)
                val selected = ui.selectedUpper == letter
                val bob = if (matched) (sin(time * 5f + i) * 3f).dp else 0.dp
                Box(
                    Modifier
                        .offset(x = slotX(i), y = henY + bob)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !matched
                        ) { viewModel.selectUpper(letter) }
                ) {
                    MamaHen(
                        letter.toString(), size,
                        if (matched) FarmState.Matched else if (selected) FarmState.Selected else FarmState.Normal,
                        colorIndex = letter.code
                    )
                }
            }

            // Chicks: a matched chick runs up to its mama and tucks in beside her
            val chickSize = size * 0.86f
            ui.shuffledLowercase.forEachIndexed { i, letter ->
                val upper = letter.uppercaseChar()
                val matched = ui.matchedPairs.contains(upper)
                val selected = ui.selectedLower == letter
                val run by animateFloatAsState(
                    targetValue = if (matched) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
                    label = "chickRun"
                )
                val henIndex = ui.currentBatch.indexOf(upper).coerceAtLeast(0)
                val fromX = slotX(i) + (size - chickSize) / 2
                // tucks in on the hen's right; the last hen has no room there, so her chick goes on her left
                val rightX = slotX(henIndex) + size * 0.58f
                val toX = if (rightX + chickSize <= w) rightX else slotX(henIndex) - chickSize * 0.58f
                val fromY = chickY
                val toY = henY + size * 0.55f
                val hop = if (run in 0.05f..0.95f) (sin(run * Math.PI.toFloat()) * 24f).dp else 0.dp
                Box(
                    Modifier
                        .offset(
                            x = fromX + (toX - fromX) * run + (if (matched) 0f else wobble.value).dp,
                            y = fromY + (toY - fromY) * run - hop
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !matched
                        ) { viewModel.selectLower(letter) }
                ) {
                    BabyChick(
                        letter.lowercaseChar().toString(), chickSize,
                        if (matched) FarmState.Matched else if (selected) FarmState.Selected else FarmState.Normal
                    )
                }
            }

            // Header: close button, prompt in the centre, hearts + progress on the right
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                PlayExitButton(onClick = { navController.popBackStack() }, modifier = Modifier.align(Alignment.CenterStart))
                Box(Modifier.align(Alignment.Center)) {
                    PlayPromptPill(text = stringResource(R.string.match_chicks_prompt), onClick = null)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    PlayHearts(lives = lives)
                    PlayRoundProgress(done = ui.matchedPairs.size, total = ui.currentBatch.size.coerceAtLeast(1))
                }
            }
        }

        PartyConfetti(play = ui.showPopup)

        AnimatedVisibility(
            visible = ui.showPopup,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ActivityCompletePopup(
                stars = ui.earnedStars,
                score = ui.batchScore,
                total = 5,
                scoreLabel = ui.scoreLabel,
                feedbackTextRes = ui.feedbackTextRes,
                feedbackSubTextRes = ui.feedbackSubTextRes,
                accent = Color(0xFF3CA55C),
                accentLight = Color(0xFF7ED08D),
                accentDark = Color(0xFF1F6B35),
                emoji = "🐥",
                onNext = { viewModel.playAgain() },
                onClose = {
                    viewModel.closePopup()
                    navController.popBackStack()
                }
            )
        }
    }
}
