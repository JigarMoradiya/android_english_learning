package com.example.myapplication.main.age_group.phonics.l22_prefixes

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.Spacer

import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.SplitPanels
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.l22_prefixes.view_model.PrefixGroup
import com.example.myapplication.main.age_group.phonics.l22_prefixes.view_model.prefixGroups
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.*
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens14
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import androidx.compose.material.icons.filled.AddCircle

private val pfBlue      = Color(0xFF283593)
private val pfBlueLight = Color(0xFF3949AB)

@Composable
fun PrefixesIntroPage(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFFFF6CC), bottom = Color(0xFFFFE49C))

        BoxWithConstraints(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {
            val totalW = maxWidth
            val totalH = maxHeight
            SplitPanels(modifier = Modifier.fillMaxSize()) {

                // ── LEFT 54% ──────────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .panelWeight(0.54f, 0f)
                        .fillMaxHeight()
                ) {
                    BackButtonWithText(title = "Level 22", onBackClick = { navController.popBackStack() })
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
                            text       = "Prefixes",
                            style      = if (com.example.myapplication.main.common.isPortraitNow()) MaterialTheme.typography.headlineLarge.scaled() else MaterialTheme.typography.headlineMedium.scaled(),
                            fontWeight = FontWeight.Bold,
                            color      = pfBlue
                        )
                        Text(
                            text       = "Add to the START to change the meaning! ⬅️",
                            style      = MaterialTheme.typography.titleSmall.scaled(),
                            fontWeight = FontWeight.Bold,
                            color      = pfBlueLight
                        )
                        // Group chips: emoji + displayPrefix — wraps when needed
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(Dimens8),
                            verticalArrangement = Arrangement.spacedBy(Dimens8)
                        ) {
                            prefixGroups.forEach { group -> PFGroupChip(group) }
                        }
                        // Bullet rows — 5 separate rows matching iOS exactly
                        Column(verticalArrangement = Arrangement.spacedBy(com.example.myapplication.main.common.phonicsIntroSpacing(Dimens10))) {
                            PFBulletRow(Icons.Default.Block,         Color(0xFF1565C0), "un- = NOT → unhappy, unlock, unfair")
                            PFBulletRow(Icons.Default.Refresh,       Color(0xFF2E7D32), "re- = AGAIN → replay, rewrite, refill")
                            PFBulletRow(Icons.Default.FirstPage,     Color(0xFFE65100), "pre- = BEFORE → preview, preheat, pretest")
                            PFBulletRow(Icons.Default.CompareArrows, Color(0xFF6A1B9A), "dis- = OPPOSITE → dislike, disagree, distrust")
                            PFBulletRow(Icons.Default.Cancel,        Color(0xFFC62828), "mis- = WRONGLY → mistake, misread, misspell")
                            PFBulletRow(Icons.Default.AddCircle,     Color(0xFF00838F), "over-/under-/non- → oversleep, underwater, nonstop")
                        }
                    }
                }

                // ── RIGHT 46% ─────────────────────────────────────────────────
                PhonicsIntroRightPanel(
                    wallColor      = Color(0xFFFFE49C),
                    screenHeight   = totalH,
                    strokeColor    = pfBlue,
                    title          = "Add a prefix BEFORE the word to flip its meaning!",
                    titleColor     = pfBlue,
                    descLine1      = "un-  ·  re-  ·  pre-  ·  dis-  ·  mis-",
                    descLine2      = "No spelling changes — just attach the prefix to the front!",
                    learnButton    = PhonicsIntroBtnConfig(
                        text    = "Learn Words",
                        icon    = Icons.AutoMirrored.Filled.MenuBook,
                        type    = ButtonType.PURPLE,
                        onClick = { navController.navigate(RouteNavigation.PrefixesLearn.route) }
                    ),
                    practiceButton = PhonicsIntroBtnConfig(
                        text    = "Practice",
                        icon    = Icons.Default.CheckCircle,
                        type    = ButtonType.BLUE,
                        onClick = { navController.navigate(RouteNavigation.PrefixesPractice.route) }
                    ),
                    listenButton   = PhonicsIntroBtnConfig(
                        text    = "Listen",
                        icon    = Icons.Default.Hearing,
                        type    = ButtonType.TEAL,
                        onClick = { navController.navigate(RouteNavigation.PhonicsListen.createRoute("prefixes")) }
                    ),
                    modifier       = Modifier.panelWeight(0.46f, 1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun PFGroupChip(group: PrefixGroup) {
    PhonicsGroupChip(
        emoji = group.emoji,
        title = group.displayPrefix,
        accentColor = group.accentColor,
        tapAudio = group.words.firstOrNull()?.full
    )
}

@Composable
private fun PFBulletRow(icon: ImageVector, color: Color, text: String) {
    Row(
        verticalAlignment     = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color,
            modifier = Modifier.size(14.dp).padding(top = Dimens2))
        Text(text = text, style = MaterialTheme.typography.labelMedium.scaled(), color = pfBlue)
    }
}
