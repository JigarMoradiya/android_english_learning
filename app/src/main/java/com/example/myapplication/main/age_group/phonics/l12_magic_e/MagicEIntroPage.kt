package com.example.myapplication.main.age_group.phonics.l12_magic_e

import androidx.compose.ui.unit.dp

import androidx.compose.foundation.layout.height

import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.navigation.NavController
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.SplitPanels
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.main.common.PhonicsIntroBtnConfig
import com.example.myapplication.main.common.PhonicsIntroRightPanel
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens14
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.PhonicsIntroAudioViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip

private val magicEAccentColor = Color(0xFF880E4F)

@Composable
fun MagicEIntroPage(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFF1DE), bottom = Color(0xFFFFD9B0))

        BoxWithConstraints(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {
            val screenH = maxHeight

            SplitPanels(modifier = Modifier.fillMaxSize()) {

                // ── LEFT: info panel ─────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .panelWeight(0.54f, 0f)
                        .fillMaxHeight()
                ) {
                    BackButtonWithText(title = "Level 12", onBackClick = { navController.popBackStack() })
                    // portrait gap under the header
                    if (com.example.myapplication.main.common.isPortraitNow()) Spacer(Modifier.height(4.dp))

                    Column(

                        modifier = Modifier

                            .weight(1f)

                            .verticalScroll(rememberScrollState())

                            .padding(horizontal = Dimens20, vertical = Dimens10),

                        verticalArrangement = Arrangement.spacedBy(com.example.myapplication.main.common.phonicsIntroSpacing(Dimens14), if (isPortraitNow()) Alignment.Top else Alignment.CenterVertically)

                    ) {
                        Text(
                            text = "Magic E",
                            style = MaterialTheme.typography.headlineLarge.scaled(),
                            fontWeight = FontWeight.ExtraBold,
                            color = magicEAccentColor
                        )

                        // Word transformation showcase
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(Dimens8),
                            verticalArrangement = Arrangement.spacedBy(Dimens8)
                        ) {
                            listOf(
                                Triple("cap", "cape", Color(0xFFFF7043)),
                                Triple("bit",  "bite",  Color(0xFFAB47BC)),
                                Triple("hop",  "hope",  Color(0xFF00ACC1)),
                                Triple("cub",  "cube",  Color(0xFF66BB6A)),
                            ).forEach { (base, magic, color) ->
                                val introAudioVm: PhonicsIntroAudioViewModel = hiltViewModel()
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(Dimens2),
                                    modifier = Modifier
                                        .background(color.copy(alpha = 0.10f), RoundedCornerShape(Dimens8))
                                        .clip(RoundedCornerShape(Dimens8))
                                        .clickable { introAudioVm.play(magic) }
                                        .padding(horizontal = Dimens8, vertical = Dimens6)
                                ) {
                                    Text(
                                        text = base,
                                        style = MaterialTheme.typography.labelMedium.scaled(),
                                        color = Color(0xFF607D8B)
                                    )
                                    Text(
                                        text = "↓",
                                        style = MaterialTheme.typography.labelMedium.scaled(),
                                        color = color.copy(alpha = 0.6f)
                                    )
                                    // magic word with gold E
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = color)) {
                                                append(magic.dropLast(1))
                                            }
                                            withStyle(SpanStyle(color = magicEAccentColor)) {
                                                append("e")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium.scaled(),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Description bullets
                        Column(verticalArrangement = Arrangement.spacedBy(Dimens8)) {
                            MagicEIntroRow("🪄", "Silent E at the end changes the vowel")
                            MagicEIntroRow("🔊", "Short vowel becomes LONG — says its name!")
                            MagicEIntroRow("4️⃣", "Works for a, i, o, and u vowels")
                        }
                    }
                }

                // ── RIGHT: start card ────────────────────────────────────────
                PhonicsIntroRightPanel(
                    screenHeight = screenH,
                    wallColor = Color(0xFFFFD9B0),
                    strokeColor = magicEAccentColor,
                    title = "Silent E makes the\nvowel say its name!",
                    titleColor = magicEAccentColor,
                    descLine1 = "Add E at the end of a word",
                    descLine2 = "and the middle vowel becomes LONG",
                    learnButton = PhonicsIntroBtnConfig(
                        text = "Learn Words",
                        icon = Icons.Default.MenuBook,
                        type = ButtonType.PURPLE,
                        onClick = { navController.navigate(RouteNavigation.MagicELearn.route) }
                    ),
                    practiceButton = PhonicsIntroBtnConfig(
                        text = "Practice",
                        icon = Icons.Default.CheckCircle,
                        type = ButtonType.BLUE,
                        onClick = { navController.navigate(RouteNavigation.MagicEPractice.route) }
                    ),
                    listenButton = PhonicsIntroBtnConfig(
                        text = "Listen",
                        icon = Icons.Default.Hearing,
                        type = ButtonType.TEAL,
                        onClick = { navController.navigate(RouteNavigation.PhonicsListen.createRoute("magicE")) }
                    ),
                    modifier = Modifier.panelWeight(0.46f, 1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun MagicEIntroRow(emoji: String, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens10),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, style = MaterialTheme.typography.titleMedium.scaled())
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.scaled(),
            color = Color(0xFF455A64)
        )
    }
}
