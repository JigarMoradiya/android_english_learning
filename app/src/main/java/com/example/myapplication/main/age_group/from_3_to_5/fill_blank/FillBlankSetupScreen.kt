package com.example.myapplication.main.age_group.from_3_to_5.fill_blank

import com.example.myapplication.data.access.ModuleID
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.LastPage
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.FirstPage
import androidx.compose.material.icons.rounded.LastPage
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.myapplication.main.common.PlayGardenBackdrop
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.LetterMode
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.utils.extensions.scaled
import androidx.core.graphics.toColorInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FillBlankSetupScreen(navController: NavController) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    var selectedPosition by rememberSaveable { mutableStateOf(BlankPosition.FIRST) }
    var selectedMode     by rememberSaveable { mutableStateOf(LetterMode.UPPERCASE) }
    val portrait = isPortraitNow()

    Box(modifier = Modifier.fillMaxSize()) {
        // The same sunny garden as the game
        PlayGardenBackdrop()

        Column(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header — BackButtonWithText manages its own horizontal padding
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButtonWithText(
                    title = stringResource(R.string.fill_the_blank),
                    onBackClick = { navController.popBackStack() }
                )
            }

            if (portrait) Spacer(Modifier.weight(0.35f)) else Spacer(Modifier.height(Dimens8))

            // Compact and centred, so the sky, hills and flowers stay in view around the cards
            // (upright: nearly the full width, the four positions in a 2 x 2 grid)
            Column(
                modifier = Modifier.fillMaxWidth(if (portrait) 0.92f else 0.62f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GardenSectionLabel(stringResource(R.string.fill_blank_where_blank))
                Spacer(Modifier.height(if (portrait) Dimens24 else Dimens8))
                if (portrait) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens12),
                        verticalArrangement = Arrangement.spacedBy(Dimens16),
                        maxItemsInEachRow = 2
                    ) {
                        BlankPosition.entries.forEach { position ->
                            PositionCard(
                                position = position,
                                isSelected = selectedPosition == position,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedPosition = position }
                            )
                        }
                    }
                } else
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens12)
                ) {
                    BlankPosition.entries.forEach { position ->
                        PositionCard(
                            position = position,
                            isSelected = selectedPosition == position,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedPosition = position }
                        )
                    }
                }

                Spacer(Modifier.height(if (portrait) Dimens24 else Dimens16))

                GardenSectionLabel(stringResource(R.string.fill_blank_letter_style))
                Spacer(Modifier.height(Dimens8))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens12)
                ) {
                    LetterMode.entries.forEach { mode ->
                        CaseCard(
                            mode = mode,
                            isSelected = selectedMode == mode,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedMode = mode }
                        )
                    }
                }
            }

            if (portrait) Spacer(Modifier.weight(0.5f)) else Spacer(Modifier.height(Dimens24))

            // A big orange button, so it stands out on the green grass, with a gentle pulse
            val pulse by rememberInfiniteTransition(label = "go").animateFloat(
                initialValue = 1f, targetValue = 1.07f,
                animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "goPulse"
            )
            Box(Modifier.graphicsLayer { scaleX = pulse; scaleY = pulse }) {
                KidsActionButton(
                    text = stringResource(R.string.lets_go),
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    type = ButtonType.ORANGE,
                    isIconStart = false,
                    onClick = {
                        scope.launch {
                            // Setup is a picker: the tile does not gate, the popup comes here.
                            if (!accessVM.checkPick(ModuleID.FILL_THE_BLANK_LETTER)) return@launch
                        navController.navigate(
                            RouteNavigation.FillTheBlankLettersPlay.createRoute(
                                position = selectedPosition.name,
                                mode = selectedMode.name
                            )
                        )
                        }
                    }
                )
            }

            Spacer(Modifier.weight(if (portrait) 1.2f else 1f))
        }
    }
}

// ── Helpers ──────────────────────────────────────────────────────────────────

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.scaled(),
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4A2B8C),
        modifier = Modifier.fillMaxWidth()
    )
}

private fun BlankPosition.icon(): ImageVector = when (this) {
    BlankPosition.FIRST  -> Icons.Rounded.FirstPage
    BlankPosition.MIDDLE -> Icons.Rounded.SwapHoriz
    BlankPosition.LAST   -> Icons.AutoMirrored.Rounded.LastPage
    BlankPosition.RANDOM -> Icons.Rounded.Shuffle
}

@Composable
private fun PositionCard(
    position: BlankPosition,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = Color(position.accentHex.toColorInt())
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accent else Color.White,
        animationSpec = spring(), label = "posBg"
    )

    val bounce by animateFloatAsState(if (isSelected) 1.04f else 1f, spring(dampingRatio = 0.45f), label = "cardBounce")
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = bounce; scaleY = bounce }
            .padding(bottom = 6.dp)
            .gardenCard(bgColor, 18.dp, 6.dp)
            .pickedBadge(accent, isSelected)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens8),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens8)
        ) {
            // The icon in a soft circle of the card's colour
            Box(
                Modifier.size(34.dp).background(if (isSelected) Color.White.copy(alpha = 0.22f) else accent.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = position.icon(),
                    contentDescription = position.name,
                    tint = if (isSelected) Color.White else accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Dimens4)) {
                position.preview.forEach { slot ->
                    MiniLetterBox(
                        letter = slot,
                        isRandom = position == BlankPosition.RANDOM,
                        isSelected = isSelected,
                        accent = accent
                    )
                }
            }

            Text(
                text = stringResource(position.displayNameRes),
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MiniLetterBox(
    letter: String?,
    isRandom: Boolean,
    isSelected: Boolean,
    accent: Color
) {
    val isBlank = letter == null
    val boxBg = when {
        isBlank    -> if (isSelected) Color.White.copy(0.22f) else Color.Gray.copy(0.12f)
        else       -> if (isSelected) Color.White.copy(0.18f) else accent.copy(0.12f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(Dimens24)
            .background(boxBg, RoundedCornerShape(Dimens4))
            .then(
                if (isBlank) Modifier.border(
                    width = 1.5.dp,
                    color = if (isSelected) Color.White.copy(0.5f) else Color.Gray.copy(0.35f),
                    shape = RoundedCornerShape(Dimens4)
                ) else Modifier
            )
    ) {
        val displayText = when {
            isBlank  -> ""
            isRandom -> "?"
            else     -> letter
        }
        if (displayText.isNotEmpty()) {
            Text(
                text = displayText,
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Black,
                color = when {
                    isRandom -> if (isSelected) Color.White.copy(0.6f) else accent.copy(0.5f)
                    else     -> if (isSelected) Color.White else accent
                }
            )
        }
    }
}

@Composable
fun CaseCard(
    mode: LetterMode,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val color = Color(0xFF5532D2)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) color else Color.White,
        animationSpec = spring(), label = "caseBg"
    )
    val letters   = if (mode == LetterMode.UPPERCASE) "A B C" else "a b c"
    val sublabel  = if (mode == LetterMode.UPPERCASE) stringResource(R.string.fill_blank_uppercase)
                   else stringResource(R.string.fill_blank_lowercase)

    val bounce by animateFloatAsState(if (isSelected) 1.04f else 1f, spring(dampingRatio = 0.45f), label = "cardBounce")
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = bounce; scaleY = bounce }
            .padding(bottom = 6.dp)
            .gardenCard(bgColor, 18.dp, 6.dp)
            .pickedBadge(color, isSelected)
            .clickable(onClick = onClick)
    ) {
        val upright = isPortraitNow()
        @Composable
        fun Content() {
            Text(
                text = letters,
                style = MaterialTheme.typography.titleLarge.scaled(),
                fontWeight = FontWeight.Black,
                color = if (isSelected) Color.White else color
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelMedium.scaled(),
                color = if (isSelected) Color.White.copy(0.85f) else Color.Gray
            )
        }
        // upright the card is narrow: stack the name under the letters so the picked tick never covers it
        if (upright) Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = Dimens8, horizontal = Dimens12)
        ) { Content() }
        else Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens8, horizontal = Dimens12)
        ) { Content() }
    }
}
