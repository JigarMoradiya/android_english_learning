package com.example.myapplication.main.age_group.from_6_to_8.grammar_basic

import androidx.compose.foundation.Image
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.CircleShape
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.example.myapplication.main.common.candyBox
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.age_group.presentation.model.activities_age_6_8_grammar_basics
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens40
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.KidsIconSize
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@Composable
fun GrammarBasicPage(
    navController: NavController
) {
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFE3F3FF), bottom = Color(0xFFBFE3FA))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

            // Header
            BackButtonWithText(
                title = stringResource(R.string.grammarBasics),
                onBackClick = { navController.popBackStack() }
            )

            if (isPortraitNow()) {
                // Upright: the four topics as wide cards stacked in a column, picture on the left and the name button
                // on the right (a tall 2 x 2 grid made each card a skinny pillar with a lot of empty white)
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = Dimens16)
                        .padding(top = 4.dp, bottom = Dimens16)
                ) {
                    val gap = 14.dp
                    val count = activities_age_6_8_grammar_basics.size.coerceAtLeast(1)
                    val cardH = ((maxHeight - gap * (count - 1)) / count).coerceIn(96.dp, 150.dp)
                    val img = cardH - 24.dp

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically)
                    ) {
                        activities_age_6_8_grammar_basics.forEach { activity ->
                            val tint = when (activity.titleRes) {
                                R.string.nouns -> Color(0xFF3CCF6E)
                                R.string.verbs -> Color(0xFFFF6F91)
                                R.string.adjectives -> Color(0xFFFF8A3D)
                                else -> Color(0xFF2FA3E6)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(cardH)
                                    .padding(bottom = 8.dp)
                                    .flashCard(tint, corner = 24.dp, lipSize = 7.dp)
                                    .clickable {
                                        AudioPlayerManager.playSoundMenuClick()
                                        scope.launch {
                                            val allowed = if (activity.moduleId.isNotEmpty())
                                                accessVM.checkAccess(activity.moduleId)
                                            else true
                                            if (allowed) navController.navigate(activity.destination)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Image(
                                    painter = painterResource(activity.img),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(img)
                                )
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(activity.titleRes),
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.85f), tint)), CircleShape)
                                            .padding(vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else
            // Middle section → takes remaining space and centers LazyRow
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier.padding(bottom = Dimens16)
                ) {
                    val totalSpacing = Dimens16 * 3
                    val horizontalPadding =
                        DeviceInfo.screenHorizontalPadding() + Dimens16

                    val itemWidth = (maxWidth - horizontalPadding - totalSpacing) / 4
                    val imgCap = (maxHeight - 108.dp).coerceAtLeast(60.dp)

                    LazyRow(
                        contentPadding = PaddingValues(
                            start = DeviceInfo.screenHorizontalPadding(),
                            end = Dimens16,
                            top = Dimens16
                        ),
                        horizontalArrangement = Arrangement.spacedBy(Dimens16)
                    ) {
                        items(activities_age_6_8_grammar_basics) { activity ->
                            val tint = when (activity.titleRes) {
                                R.string.nouns -> Color(0xFF3CCF6E)
                                R.string.verbs -> Color(0xFFFF6F91)
                                R.string.adjectives -> Color(0xFFFF8A3D)
                                else -> Color(0xFF2FA3E6)
                            }
                            Column(
                                modifier = Modifier
                                    .width(itemWidth)
                                    .padding(bottom = 8.dp)
                                    .flashCard(tint, corner = 24.dp, lipSize = 7.dp)
                                    .clickable {
                                        AudioPlayerManager.playSoundMenuClick()
                                        scope.launch {
                                            val allowed = if (activity.moduleId.isNotEmpty())
                                                accessVM.checkAccess(activity.moduleId)
                                            else true
                                            if (allowed) navController.navigate(activity.destination)
                                        }
                                    }
                                    .padding(vertical = Dimens16),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(activity.img),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(minOf(itemWidth * 0.78f, imgCap))
                                )

                                Text(
                                    text = stringResource(activity.titleRes),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.85f), tint)), CircleShape)
                                        .padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Always at bottom
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                GrammarChallengeCard(
                    navController = navController,
                    widthFraction = if (isPortraitNow()) 0.92f else 0.62f
                )
            }

            Spacer(modifier = Modifier.height(Dimens16))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrammarChallengeCard(
    navController: NavController,
    widthFraction: Float = 0.62f
) {
    val orange = Color(0xFFFF8A3D)
    val upright = isPortraitNow()
    Row(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .candyCard(Color(0xFFE0782A), face = Color.White, corner = 26.dp, lipSize = 7.dp)
            .clickable {
                AudioPlayerManager.playSoundMenuClick()
                navController.navigate(RouteNavigation.MixedGrammarChallenge.route)
            }
            .padding(horizontal = if (upright) 14.dp else 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (upright) 10.dp else Dimens16)
    ) {
        Box(
            modifier = Modifier
                .size(if (upright) 48.dp else 56.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFC233), orange)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("\u2B50", fontSize = 28.sp)
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.grammar_challenge),
                style = MaterialTheme.typography.titleLarge.scaled().baloo(),
                color = Color(0xFF2A1B6B),
                maxLines = 2
            )
            val levelPills: @Composable () -> Unit = {
                stringResource(R.string.beginner_medium_advanced)
                    .split("·", "\u00B7")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .forEach { level ->
                        Text(
                            text = level,
                            color = Color(0xFFB45309),
                            style = MaterialTheme.typography.labelMedium.scaled().baloo(),
                            maxLines = 1,
                            modifier = Modifier
                                .background(Color(0xFFFFEBD2), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
            }
            if (isPortraitNow()) {
                // narrow screen: the three level pills wrap instead of running off the card
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) { levelPills() }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { levelPills() }
            }
        }

        Box(
            modifier = Modifier
                .size(if (upright) 36.dp else 44.dp)
                .background(orange, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
