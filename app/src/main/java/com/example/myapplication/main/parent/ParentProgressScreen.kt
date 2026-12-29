package com.example.myapplication.main.parent

import com.example.myapplication.main.base.nav.RouteNavigation
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.RowScope
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.ui.theme.AppDimens.isTablet
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens20
import com.example.myapplication.ui.theme.AppDimens.Dimens24
import com.example.myapplication.ui.theme.AppDimens.Dimens28
import com.example.myapplication.ui.theme.AppDimens.Dimens30
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.common.candyCard
import com.example.myapplication.main.common.phonicsPressBounce
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.utils.extensions.scaled

@Composable
fun ParentProgressScreen(
    navController: NavController,
    viewModel: ParentProgressViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.load() }

    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFEAF0FF), bottom = Color(0xFFD3DCFB))

        val portrait = isPortraitNow()
        // the review prompt, shared by both arrangements
        @Composable
        fun ReviewBanner() {
            AnimatedVisibility(
                    visible = viewModel.showReviewBanner,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    ReviewBannerCard(
                        title = viewModel.reviewBannerTitle,
                        subtitle = viewModel.reviewBannerSubtitle,
                        onLoveIt = {
                            viewModel.onBannerShown()
                            activity?.let { act ->
                                scope.launch { viewModel.requestNativeReview(act) }
                            }
                        },
                        onNotReally = {
                            viewModel.onBannerShown()
                            viewModel.openFeedbackEmail(context)
                        }
                    )
                }
        }
        if (portrait) {
            // Upright: one long scrolling page — header, streak, week, then the activity breakdown underneath.
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(end = Dimens16, bottom = Dimens16),
                verticalArrangement = Arrangement.spacedBy(Dimens12)
            ) {
                BackButtonWithText(
                    title = stringResource(R.string.parent_report),
                    onBackClick = { navController.popBackStack() }
                )
                StreakCard(viewModel)
                WeekDotsCard(viewModel)
                Column(
                    modifier = Modifier.padding(start = Dimens16),
                    verticalArrangement = Arrangement.spacedBy(Dimens12)
                ) {
                    ReviewBanner()
                    UpgradeCard()
                    WeekSummaryRow(viewModel)
                    ActivitySection(viewModel, navController, portrait = true)
                }
            }
        } else {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(Dimens16)
        ) {
            // LEFT PANEL (35%)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.35f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Dimens8)
            ) {
                BackButtonWithText(
                    title = stringResource(R.string.parent_report),
                    onBackClick = { navController.popBackStack() }
                )
                StreakCard(viewModel)
                WeekDotsCard(viewModel)
                MoreAppsAdCard()
            }

            // RIGHT PANEL (65%)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(top = DeviceInfo.screenTopPadding() + Dimens8, end = Dimens16)
                    .weight(0.65f),
                verticalArrangement = Arrangement.spacedBy(Dimens8)
            ) {
                ReviewBanner()
                UpgradeCard()
                WeekSummaryRow(viewModel)
                ActivitySection(viewModel, navController)
            }
        }

        }

        val practice = rememberPracticeOpener(navController)
        viewModel.chapterDetail?.let { detail ->
            ChapterDetailSheet(
                detail = detail,
                onClose = { viewModel.closeChapterDetail() },
                onPractice = detail.route?.let { route ->
                    {
                        viewModel.closeChapterDetail()
                        practice(detail.moduleId, route)
                    }
                },
                selectedAgeFilter = viewModel.selectedAgeFilter
            )
        }
    }
}

// ── Upgrade card (free users only, parent-facing screen) ─────────────────────

@Composable
private fun UpgradeCard() {
    val accessVM = com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel.current
    val userState by accessVM.userState.collectAsState()
    val trialEligible by accessVM.isTrialEligible.collectAsState()
    if (userState.isPremium || accessVM.isDevMode) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Color(0xFFFFF3DC), Color(0xFFFFE3B8))),
                RoundedCornerShape(18.dp)
            )
            .padding(horizontal = Dimens12, vertical = Dimens8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens12)
    ) {
        Text("👑", style = MaterialTheme.typography.headlineSmall.scaled())
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (trialEligible && !com.example.myapplication.data.access.AppRemoteConfig.newAccessModelEnabled) "Try Premium free" else "Unlock everything",
                color = Color(0xFFE65100),
                style = MaterialTheme.typography.titleSmall.scaled().baloo()
            )
            Text(
                text = if (com.example.myapplication.data.access.AppRemoteConfig.newAccessModelEnabled) "Every activity, every day, plus full progress reports." else "All activities, no daily limit, full progress reports.",
                color = Color(0xFF6B5FA8),
                style = MaterialTheme.typography.labelMedium.scaled()
            )
        }
        KidsActionButton(
            text = "See plans",
            type = ButtonType.ORANGE,
            isSmall = true,
            onClick = {
                com.example.myapplication.data.analytics.Analytics.log(
                    com.example.myapplication.data.analytics.Analytics.Event.UPGRADE_CARD_TAP, "screen" to "parent_report"
                )
                accessVM.requestState(com.example.myapplication.main.common.sheets.AccessSheetState.Paywall(""))
            }
        )
    }
}

// ── More apps from us (cross-promo, parent area only) ─────────────────────────
// Play Families counts promoting our own app as an ad (code 19 was rejected for an
// unlabeled one on the kids' Home). So it lives here, behind the parental gate, with a
// visible "Ad" label and plain parent-style card instead of a game-style tile.

private const val MINDMINGLE_PACKAGE = "com.vedaavi.mindmingle"

@Composable
private fun MoreAppsAdCard() {
    val context = LocalContext.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Dimens16)
            .clip(shape)
            .background(Color.White)
            .border(1.dp, Color(0xFFDDDAE8), shape)
            .clickable {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$MINDMINGLE_PACKAGE".toUri()))
                }.onFailure {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$MINDMINGLE_PACKAGE".toUri())
                        )
                    }
                }
            }
            .padding(horizontal = Dimens12, vertical = Dimens4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Image(
            painter = painterResource(R.drawable._mindmingle_logo),
            contentDescription = null,
            modifier = Modifier
                .size(28.dp.scaled())
                .clip(RoundedCornerShape(7.dp))
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens6)
            ) {
                Text(
                    text = "Ad",
                    color = Color(0xFF6B6880),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 11.sp).scaled(),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .border(1.dp, Color(0xFFB9B5CC), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp)
                )
                Text(
                    text = "MindMingle",
                    color = Color(0xFF2D2A3E),
                    style = MaterialTheme.typography.labelLarge.scaled(),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Get ›",
                    color = Color(0xFF5532D2),
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold
                )
            }
            // Full card width under the title row (Get › sits up top) so it never truncates.
            Text(
                text = "Math brain games · more apps from us",
                color = Color(0xFF6B6880),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp).scaled(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ── Left panel ───────────────────────────────────────────────────────────────

@Composable
private fun StreakCard(vm: ParentProgressViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Dimens16)
            .padding(bottom = 6.dp)
            .drawBehind { drawRoundRect(Color(0xFF3B1FA3), Offset(0f, 6.dp.toPx()), size, CornerRadius(24.dp.toPx())) }
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF9C7CFF), Color(0xFF5532D2))))
            .padding(horizontal = Dimens16, vertical = Dimens8)
    ) {
        Text("🔥", style = MaterialTheme.typography.displaySmall.scaled())
        Text(
            text = "${vm.currentStreak}",
            style = MaterialTheme.typography.displayMedium.scaled().baloo(),
            color = Color.White
        )
        Text(
            text = "day streak",
            style = MaterialTheme.typography.titleSmall.scaled(),
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.85f)
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = Dimens4),
            color = Color.White.copy(alpha = 0.3f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens4)
        ) {
            Text("🏆", style = MaterialTheme.typography.labelLarge.scaled())
            Text(
                text = "Best: ${vm.bestStreak} days",
                style = MaterialTheme.typography.labelMedium.scaled(),
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun WeekDotsCard(vm: ParentProgressViewModel) {
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Dimens16)
            .candyCard(Color(0xFFC9B8FF), corner = 22.dp, lipSize = 5.dp)
            .padding(Dimens12)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = { vm.goToPreviousWeek() },
                enabled = vm.canGoBack,
                modifier = Modifier.size(Dimens28)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = if (vm.canGoBack) Color(0xFF5532D2) else Color.Gray.copy(alpha = 0.3f)
                )
            }
            Text(
                text = vm.weekLabel,
                style = MaterialTheme.typography.labelMedium.scaled(),
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { vm.goToNextWeek() },
                enabled = vm.canGoForward,
                modifier = Modifier.size(Dimens28)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (vm.canGoForward) Color(0xFF5532D2) else Color.Gray.copy(alpha = 0.3f)
                )
            }
        }

        Spacer(Modifier.height(Dimens8))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            dayLabels.forEachIndexed { i, label ->
                val active = vm.activeDays.getOrElse(i) { false }
                val selected = vm.selectedDayIndex == i
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { vm.selectDay(i) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(Dimens24)
                            .then(
                                if (selected) Modifier.shadow(Dimens4, CircleShape) else Modifier
                            )
                            .background(
                                when {
                                    selected -> Color(0xFF5532D2)
                                    active   -> Color(0xFF9374EF)
                                    else     -> Color(0xFFD5D5D5)
                                },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active || selected) {
                            Text(
                                "✓",
                                style = MaterialTheme.typography.labelSmall.scaled(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        color = if (selected) Color(0xFF5532D2) else Color.Gray,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ── Right panel ──────────────────────────────────────────────────────────────

@Composable
private fun WeekSummaryRow(vm: ParentProgressViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens12)) {
        StatCard(
            icon = Icons.Filled.PlayCircle,
            value = "${vm.weeklySessionCount}",
            label = "Sessions",
            color = Color(0xFF5532D2),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Filled.AccessTime,
            value = if (vm.weeklyDurationSeconds == 0) "—"
                    else ParentProgressViewModel.formatDuration(vm.weeklyDurationSeconds),
            label = "Time",
            color = Color(0xFF2AA65C),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Filled.Adjust,
            value = if (vm.weeklySessionCount == 0) "—"
                    else "${(vm.weeklyAccuracy * 100).toInt()}%",
            label = "Accuracy",
            color = Color(0xFFE8923A),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .candyCard(lerp(color, Color.White, 0.45f), corner = 20.dp, lipSize = 5.dp)
            .padding(horizontal = if (isPortraitNow()) 8.dp else Dimens12, vertical = Dimens8)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(if (isPortraitNow()) 20.dp else Dimens24)
        )
        Spacer(Modifier.width(if (isPortraitNow()) 6.dp else Dimens8))
        Column {
            // Past an hour ("01:14:24") the value is too wide for an upright card: shrink it, never wrap it.
            val valueStyle = MaterialTheme.typography.titleMedium.scaled().baloo()
            Box(contentAlignment = Alignment.CenterStart) {
                Text("", style = valueStyle)   // holds the full line height, so the three cards stay equal
                Text(
                    value,
                    style = if (isPortraitNow() && value.length > 5) valueStyle.copy(fontSize = valueStyle.fontSize * 0.8f) else valueStyle,
                    color = color,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.scaled(),
                color = Color.Gray,
                maxLines = 1
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

// ── Activity section ─────────────────────────────────────────────────────────

private val ageFilters = listOf(/*"All",*/ "Phonics", "Age 3-5", "Age 5-7", "Age 6-8")

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivitySection(vm: ParentProgressViewModel, navController: NavController, portrait: Boolean = false) {
    Column(modifier = if (portrait) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),verticalArrangement = Arrangement.spacedBy(Dimens8)) {
        val ageChip: @Composable (String, Modifier) -> Unit = { filter, mod ->
            val isSelected = vm.selectedAgeFilter == filter
            Box(
                contentAlignment = Alignment.Center,
                modifier = mod
                    .phonicsPressBounce { vm.selectAgeFilter(filter) }
                    .candyCard(
                        lip = if (isSelected) Color(0xFF3B1FA3) else Color(0xFFD5CBF7),
                        face = if (isSelected) Color(0xFF5532D2) else Color.White,
                        corner = 50.dp, lipSize = 3.dp
                    )
                    .padding(horizontal = if (portrait) Dimens4 else Dimens12, vertical = Dimens4)
            ) {
                Text(
                    text = filter,
                    style = MaterialTheme.typography.labelMedium.scaled().baloo(),
                    color = if (isSelected) Color.White else Color(0xFF6B5FA8),
                    maxLines = 1
                )
            }
        }
        if (portrait) {
            // Upright: the title on its own line, then all four age chips in one row of equal width
            Text(
                "Activity Breakdown",
                style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                color = PlayPalette.Ink
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens6),
                modifier = Modifier.fillMaxWidth().padding(bottom = Dimens4)
            ) {
                ageFilters.forEach { filter -> ageChip(filter, Modifier.weight(1f)) }
            }
        } else
        FlowRow(
            verticalArrangement = Arrangement.spacedBy(Dimens6),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Activity Breakdown",
                style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                color = PlayPalette.Ink
            )
            Spacer(Modifier.weight(1f))
//            if (vm.selectedAgeFilter == "Age 6-8") {
//                Box(
//                    contentAlignment = Alignment.Center,
//                    modifier = Modifier
//                        .border(0.8.dp, Color(0xFFE53935).copy(alpha = 0.5f), RoundedCornerShape(50))
//                        .clickable { vm.clearAge68Data() }
//                        .padding(horizontal = Dimens8, vertical = Dimens4)
//                ) {
//                    Text(
//                        text = "Clear 6-8",
//                        style = MaterialTheme.typography.labelSmall.scaled(),
//                        fontWeight = FontWeight.Normal,
//                        color = Color(0xFFE53935)
//                    )
//                }
//                Spacer(Modifier.width(Dimens6))
//            }
            ageFilters.forEach { filter ->
                val isSelected = vm.selectedAgeFilter == filter
                Spacer(Modifier.width(Dimens6))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .phonicsPressBounce { vm.selectAgeFilter(filter) }
                        .candyCard(
                            lip = if (isSelected) Color(0xFF3B1FA3) else Color(0xFFD5CBF7),
                            face = if (isSelected) Color(0xFF5532D2) else Color.White,
                            corner = 50.dp, lipSize = 3.dp
                        )
                        .padding(horizontal = Dimens12, vertical = Dimens4)
                ) {
                    Text(
                        text = filter,
                        style = MaterialTheme.typography.labelMedium.scaled().baloo(),
                        color = if (isSelected) Color.White else Color(0xFF6B5FA8)
                    )
                }
            }
        }

        val scrollState = rememberScrollState()
        LaunchedEffect(vm.selectedAgeFilter) { scrollState.animateScrollTo(0) }

        val isPhonicsTab = vm.selectedAgeFilter == "Phonics"

        if (vm.filteredModuleRows.isEmpty() && !isPhonicsTab) {
            EmptyState()
        } else {
            Column(
                // upright, the whole page scrolls as one, so this block must not scroll on its own
                modifier = if (portrait) Modifier.fillMaxWidth() else Modifier.verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(Dimens8)
            ) {
                if (isPhonicsTab) {
                    PhonicsJourneySummaryCard(vm)
                }
                vm.filteredModuleRows.forEach { row ->
                    ModuleRowItem(row = row, navController = navController, viewModel = vm)
                }
                if (isPhonicsTab && vm.filteredModuleRows.isEmpty()) {
                    Text(
                        text = "No phonics activity this week yet — play a level to see it here!",
                        style = MaterialTheme.typography.labelMedium.scaled(),
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = Dimens8)
                    )
                }
                if (isPhonicsTab && vm.phonicsWeakWordsByLevel.isNotEmpty()) {
                    PhonicsWeakWordsCard(vm.phonicsWeakWordsByLevel)
                }
                if (vm.filteredMasteredLetterRows.isNotEmpty() || vm.filteredMasteredSequenceRows.isNotEmpty()) {
                    MasteredCard(vm.filteredMasteredLetterRows, vm.filteredMasteredSequenceRows)
                }
                if (vm.filteredWeakLetterRows.isNotEmpty() || vm.filteredWeakArrangeRows.isNotEmpty()) {
                    WeakLettersCard(vm.filteredWeakLetterRows, vm.filteredWeakArrangeRows)
                }
                Spacer(modifier = Modifier.height(Dimens8))
            }
        }
    }
}

// ── Phonics tab cards ────────────────────────────────────────────────────────

@Composable
private fun PhonicsJourneySummaryCard(vm: ParentProgressViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .candyCard(Color(0xFFC9B8FF), corner = 18.dp, lipSize = 4.dp)
            .padding(Dimens12),
        verticalArrangement = Arrangement.spacedBy(Dimens6)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "📖", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(Dimens6))
            Text(
                text = "Phonics Journey",
                style = MaterialTheme.typography.bodyMedium.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5532D2)
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "⭐ ${vm.phonicsTotalStars}/84",
                style = MaterialTheme.typography.labelMedium.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100)
            )
        }

        // All-time journey progress
        Text(
            text = "${vm.phonicsLevelsDone} of 28 levels complete",
            style = MaterialTheme.typography.labelMedium.scaled(),
            color = Color.Gray
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens6)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF5532D2).copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(vm.phonicsLevelsDone / 28f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF5532D2))
            )
        }

        // This week's phonics activity
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens12)) {
            PhonicsMiniStat(label = "Sessions", value = "${vm.phonicsWeekSessions}")
            PhonicsMiniStat(label = "Time", value = ParentProgressViewModel.formatDuration(vm.phonicsWeekDurationSeconds))
            PhonicsMiniStat(label = "Accuracy", value = "${(vm.phonicsWeekAccuracy * 100).toInt()}%")
        }
    }
}

@Composable
private fun PhonicsMiniStat(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.scaled(),
            fontWeight = FontWeight.Bold,
            color = Color.Black.copy(alpha = 0.8f)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.scaled(),
            color = Color.Gray
        )
    }
}

@Composable
private fun PhonicsWeakWordsCard(wordsByLevel: List<Pair<String, List<String>>>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .candyCard(Color(0xFFC9B8FF), corner = 18.dp, lipSize = 4.dp)
            .padding(Dimens12),
        verticalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Text(
            text = "Needs Practice — sounds and words",
            style = MaterialTheme.typography.bodyMedium.scaled(),
            fontWeight = FontWeight.Bold,
            color = Color(0xFFC62828)
        )
        wordsByLevel.forEach { (level, words) ->
            Column(verticalArrangement = Arrangement.spacedBy(Dimens4)) {
                Text(
                    text = level,
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = Color.Black.copy(alpha = 0.7f)
                )
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Dimens6),
                    verticalArrangement = Arrangement.spacedBy(Dimens6)
                ) {
                    words.forEach { word ->
                        Text(
                            text = word,
                            style = MaterialTheme.typography.labelMedium.scaled(),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828),
                            modifier = Modifier
                                .background(Color(0xFFC62828).copy(alpha = 0.10f), RoundedCornerShape(50))
                                .padding(horizontal = Dimens8, vertical = Dimens4)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleRowItem(row: ModuleProgressRow, navController: NavController, viewModel: ParentProgressViewModel) {
    val practice = rememberPracticeOpener(navController)
    val baseModifier = Modifier
        .fillMaxWidth()
        .candyCard(Color(0xFFD5CBF7), corner = 16.dp, lipSize = 3.dp)
        .padding(vertical = Dimens6)
        .padding(start = Dimens12, end = Dimens8)

    val modifier = when {
        row.chapterKey != null -> baseModifier.clickable { viewModel.openChapterDetail(row.chapterKey) }
        row.route != null      -> baseModifier.clickable { practice(row.moduleId, row.route) }
        else                   -> baseModifier
    }

    val portrait = isPortraitNow()
    @Composable
    fun RowScope.NameBlock() {
            // Module name + lesson label + divider + subLabel
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.displayName,
                    style = MaterialTheme.typography.bodyMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (row.lessonLabel != null) {
                    Text(
                        text = row.lessonLabel,
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        color = Color(0xFF5532D2),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (row.subLabel != null) {
                    Text(
                        text = row.subLabel,
                        style = MaterialTheme.typography.labelSmall.scaled(),
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }


    }
    @Composable
    fun RowScope.Stats() {
            // Rounds — icon + count
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(Dimens20)
                )
                Text(
                    text = "${row.rounds}",
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            }

            // Score (Fill the Blank sub-rows only)
            row.scoreText?.let { score ->
                Text(
                    text = score,
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5532D2)
                )
            }

            // Stars
            if (row.hasQuiz) {
                StarsRow(stars = row.avgStars)
            }

            // Accuracy bar — rounded corners, same as iOS
            if (row.hasQuiz) {
                AccuracyBar(accuracy = row.avgAccuracy)
            }


    }
    @Composable
    fun Chevron() {
            // Chevron icon (only when tappable)
            if (row.route != null || row.chapterKey != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF9374EF).copy(alpha = 0.6f),
                    modifier = Modifier.size(Dimens20)
                )
            }

    }
    if (portrait) {
        // upright: the name gets the full line, the numbers sit on a second line under it
        Column(verticalArrangement = Arrangement.spacedBy(Dimens4), modifier = modifier) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens8)) {
                NameBlock()
                Chevron()
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens8)) {
                Stats()
            }
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens8),
            modifier = modifier
        ) {
            NameBlock()
            Stats()
            Chevron()
        }
    }
}

@Composable
private fun StarsRow(stars: Double) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        repeat(3) { i ->
            val filled = stars >= (i + 1)
            val partial = !filled && stars > i
            Text(
                text = "★",
                style = MaterialTheme.typography.headlineSmall.scaled(),
                color = when {
                    filled  -> Color(0xFFFFD700)
                    partial -> Color(0xFFFFD700).copy(
                        alpha = (stars - i).toFloat().coerceIn(0f, 1f)
                    )
                    else    -> Color(0xFFD5D5D5)
                }
            )
        }
    }
}

@Composable
private fun AccuracyBar(accuracy: Double) {
    Box(
        modifier = Modifier
            .width(60.dp)
            .height(Dimens8)
    ) {
        // Track
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEEE8FF), RoundedCornerShape(Dimens4))
        )
        // Fill
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(accuracy.toFloat().coerceIn(0f, 1f))
                .background(Color(0xFF5532D2), RoundedCornerShape(Dimens4))
        )
    }
}

// ── Weak letters card ─────────────────────────────────────────────────────────

@Composable
private fun WeakLettersCard(rows: List<WeakLetterEntry>, arrangeRows: List<WeakArrangeEntry> = emptyList()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .candyCard(Color(0xFFFFC9A0), corner = 18.dp, lipSize = 4.dp)
            .padding(Dimens12),
        verticalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens6)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = Color(0xFFE8923A),
                modifier = Modifier.size(Dimens20)
            )
            Text(
                "Needs Practice",
                style = MaterialTheme.typography.bodyMedium.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color.Black.copy(alpha = 0.8f)
            )
        }
        rows.forEach { entry ->
            WeakLetterRow(entry.label, entry.subLabel, entry.letters)
        }
        arrangeRows.forEach { entry ->
            val plainLabels = setOf("Opposite Words", "Drag & Drop", "Word Jigsaw", "Singular & Plural", "Match Word & Image", "Listen & Select", "Article Choice", "Sight Word Choice")
            WeakArrangeRow(
                label = entry.label,
                subLabel = entry.subLabel,
                sequences = entry.sequences,
                highlightLetters = entry.label !in plainLabels && entry.label != "Missing Letter" && !entry.label.startsWith("Vocabulary") && entry.label != "Articles A / An" && entry.label != "Sight Words" && entry.label != "Read & Listen",
                isMissingLetter = entry.label == "Missing Letter"
            )
        }
    }
}

@Composable
private fun WeakLetterRow(label: String, subLabel: String? = null, letters: List<Char>) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .background(Color(0xFF3D2B9E), RoundedCornerShape(50))
                    .padding(horizontal = Dimens8, vertical = Dimens4)
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.scaled(),
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = Dimens4, vertical = 2.dp)
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens8)
        ) {
            letters.forEach { letter ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(Dimens28 + Dimens8)
                        .height(Dimens30)
                        .background(Color(0xFFEEE8FF), RoundedCornerShape(Dimens8))
                ) {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.titleMedium.scaled(),
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF5532D2)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeakArrangeRow(label: String, subLabel: String?, sequences: List<String>, highlightLetters: Boolean = true, isMissingLetter: Boolean = false) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .background(Color(0xFF3D2B9E), RoundedCornerShape(50))
                    .padding(horizontal = Dimens8, vertical = Dimens4)
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.scaled(),
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = Dimens4, vertical = 2.dp)
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens6)
        ) {
            sequences.forEach { sequence ->
                if (isMissingLetter) {
                    MissingLetterSequenceBox(sequence)
                } else if (highlightLetters) {
                    WrongSequenceBox(sequence)
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .background(Color(0xFFEEE8FF), RoundedCornerShape(Dimens8))
                            .height(Dimens30)
                            .padding(horizontal = Dimens8)
                    ) {
                        Text(
                            text = sequence,
                            style = MaterialTheme.typography.titleMedium.scaled(),
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF5532D2)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissingLetterSequenceBox(sequence: String) {
    val parts = sequence.split(":", limit = 2)
    val word = parts[0]
    val wrongIndices = if (parts.size > 1)
        parts[1].split(",").mapNotNull { it.toIntOrNull() }.toSet()
    else emptySet()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color(0xFFEEE8FF), RoundedCornerShape(Dimens8))
            .height(Dimens30)
            .padding(horizontal = Dimens8)
    ) {
        word.forEachIndexed { i, letter ->
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.titleMedium.scaled(),
                fontWeight = FontWeight.Normal,
                color = if (wrongIndices.contains(i)) Color.Red else Color(0xFF5532D2)
            )
        }
    }
}

@Composable
private fun WrongSequenceBox(sequence: String) {
    val correct = sequence.toList().sorted()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color(0xFFEEE8FF), RoundedCornerShape(Dimens8))
            .height(Dimens30)
            .padding(horizontal = Dimens8)
    ) {
        sequence.forEachIndexed { i, letter ->
            val isWrong = i < correct.size && letter != correct[i]
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.titleMedium.scaled(),
                fontWeight = FontWeight.Normal,
                color = if (isWrong) Color.Red else Color(0xFF5532D2)
            )
        }
    }
}

// ── Mastered card ─────────────────────────────────────────────────────────────

@Composable
private fun MasteredCard(rows: List<WeakLetterEntry>, arrangeRows: List<WeakArrangeEntry> = emptyList()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .candyCard(Color(0xFFA8DDB5), face = Color(0xFFE8F5E9), corner = 18.dp, lipSize = 4.dp)
            .padding(Dimens12),
        verticalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens6)
        ) {
            Text(
                "⭐",
                style = MaterialTheme.typography.bodyMedium.scaled()
            )
            Text(
                "What Kids Learned",
                style = MaterialTheme.typography.bodyMedium.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }
        rows.forEach { entry ->
            MasteredLetterRow(entry.label, entry.subLabel, entry.letters)
        }
        val masteredPlainLabels = setOf(
            "Missing Letter", "Opposite Words", "Drag & Drop", "Word Jigsaw", "Singular & Plural",
            "Match Word & Image", "Listen & Select", "Article Choice", "Sight Word Choice",
            "Articles A / An", "Sight Words", "Read & Listen"
        )
        arrangeRows.forEach { entry ->
            MasteredSequenceRow(
                label = entry.label,
                subLabel = entry.subLabel,
                sequences = entry.sequences,
                highlightLetters = entry.label !in masteredPlainLabels && !entry.label.startsWith("Vocabulary")
            )
        }
    }
}

@Composable
private fun MasteredLetterRow(label: String, subLabel: String? = null, letters: List<Char>) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .background(Color(0xFF2E7D32), RoundedCornerShape(50))
                    .padding(horizontal = Dimens8, vertical = Dimens4)
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.scaled(),
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = Dimens4, vertical = 2.dp)
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens8)
        ) {
            letters.forEach { letter ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(Dimens28 + Dimens8)
                        .height(Dimens30)
                        .background(Color(0xFFA5D6A7), RoundedCornerShape(Dimens8))
                ) {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.titleMedium.scaled(),
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
        }
    }
}

@Composable
private fun MasteredSequenceRow(label: String, subLabel: String?, sequences: List<String>, highlightLetters: Boolean = true) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .background(Color(0xFF2E7D32), RoundedCornerShape(50))
                    .padding(horizontal = Dimens8, vertical = Dimens4)
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.scaled(),
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = Dimens4, vertical = 2.dp)
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens6)
        ) {
            sequences.forEach { sequence ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .background(Color(0xFFA5D6A7), RoundedCornerShape(Dimens8))
                        .height(Dimens30)
                        .padding(horizontal = Dimens8)
                ) {
                    if (highlightLetters) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            sequence.forEach { letter ->
                                Text(
                                    text = letter.toString(),
                                    style = MaterialTheme.typography.titleMedium.scaled(),
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = sequence,
                            style = MaterialTheme.typography.titleMedium.scaled(),
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .candyCard(Color(0xFFFFC9A0), corner = 18.dp, lipSize = 4.dp)
            .padding(Dimens20)
    ) {
        Text("📚", style = MaterialTheme.typography.displaySmall.scaled())
        Spacer(Modifier.height(Dimens8))
        Text(
            "No activity yet this week.\nStart an activity to see progress here!",
            style = MaterialTheme.typography.bodyLarge.scaled(),
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

// ── Chapter Detail Sheet ──────────────────────────────────────────────────────

@Composable
private fun ChapterDetailSheet(
    detail: ChapterDetailData,
    onClose: () -> Unit,
    onPractice: (() -> Unit)? = null,
    selectedAgeFilter: String = "Age 3-5"
) {
    val portrait = isPortraitNow()
    BackHandler { onClose() }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        // As tall as the sessions need; past this height the list scrolls.
        val tallest = maxHeight * (if (portrait) 0.8f else if (isTablet) 0.80f else 0.85f)
        Column(
            modifier = Modifier
                .heightIn(max = tallest)
                .fillMaxWidth(if (isPortraitNow()) 0.94f else 0.75f)
                .candyCard(Color(0xFF3B1FA3), corner = 28.dp, lipSize = 8.dp)
                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { /* consume clicks so backdrop doesn't fire */ }
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF9374EF), Color(0xFF5532D2))
                        ),
                        RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
                    .padding(vertical = Dimens12, horizontal = Dimens16),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens4)
                    ) {
                        Text(
                            text = detail.moduleName,
                            style = MaterialTheme.typography.labelMedium.scaled(),
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        if (detail.difficulty.isNotEmpty()) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.labelMedium.scaled(),
                                color = Color.White.copy(alpha = 0.4f)
                            )
                            Text(
                                text = detail.difficulty,
                                style = MaterialTheme.typography.labelSmall.scaled(),
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                    Text(
                        text = detail.chapterTitle,
                        style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                        color = Color.White
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(Dimens8)
                ) {
                    onPractice?.let {
                        KidsActionButton(
                            text = "Practice",
                            type = ButtonType.POSITIVE,
                            isSmall = true,
                            onClick = it
                        )
                    }
                    KidsActionButton(
                        text = "Close",
                        type = ButtonType.DISABLE,
                        isSmall = true,
                        onClick = onClose
                    )
                }
            }

            // Lesson rows
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens12),
                verticalArrangement = Arrangement.spacedBy(Dimens8)
            ) {
                com.example.myapplication.main.age_group.phonics.sound_groups.SoundsDone(detail.chapterTitle)
                if (detail.lessonGroups.isEmpty()) {
                    Text(
                        "No lessons recorded yet.",
                        style = MaterialTheme.typography.bodyMedium.scaled(),
                        color = Color.Gray,
                        modifier = Modifier.padding(Dimens8)
                    )
                } else {
                    detail.lessonGroups.forEach { group ->
                        if (group.lessonTitle.isNotEmpty()) {
                            Text(
                                text = group.lessonTitle,
                                style = MaterialTheme.typography.labelMedium.scaled(),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5532D2),
                                modifier = Modifier.padding(top = Dimens8)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(Dimens6)){
                            group.sessions.forEach { session ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .candyCard(Color(0xFFDDD2FF), face = Color(0xFFF8F5FF), corner = 14.dp, lipSize = 3.dp)
                                ) {
                                    ChapterSessionRow(session, portrait)
                                    SessionLearnedLettersRow(session, selectedAgeFilter)
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}

private val age35ModuleIds = setOf(
    ModuleID.LETTER_RECOGNITION, ModuleID.ALPHABET_TRACING, ModuleID.ABCD_WITH_IMAGES,
    ModuleID.LETTER_PHONICS, ModuleID.COLORING_ALPHABETS, ModuleID.MATCH_UPPER_LOWER,
    ModuleID.FILL_THE_BLANK_LETTER, ModuleID.ARRANGE_LETTER_SEQUENCE,
    ModuleID.MATCH_LETTER_WITH_IMAGE, ModuleID.MISSING_LETTER,
    ModuleID.LETTER_CONFUSION, ModuleID.LETTER_SPEED_GAME
)
private val age57ModuleIds = setOf(
    ModuleID.SIGHT_WORDS, ModuleID.SIGHT_WORD_CHOICE, ModuleID.ARTICLES_A_AN,
    ModuleID.LISTEN_AND_SELECT, ModuleID.ARTICLES_CHOICE, ModuleID.MATCH_WORD_WITH_PICTURE,
    ModuleID.OPPOSITES_WORD, ModuleID.SINGULAR_PLURAL, ModuleID.MISSING_LETTER_57,
    ModuleID.WORD_JIGSAW, ModuleID.VOCABULARY_ANIMALS, ModuleID.VOCABULARY_FRUITS,
    ModuleID.VOCABULARY_BIRDS, ModuleID.VOCABULARY_VEGETABLES, ModuleID.VOCABULARY_COLORS,
    ModuleID.VOCABULARY_SHAPES, ModuleID.VOCABULARY_VEHICLES
)
private val age68ModuleIds = emptySet<String>()

@Composable
private fun SessionLearnedLettersRow(session: SessionEntry, selectedAgeFilter: String = "Age 3-5") {
    val moduleIds = when (selectedAgeFilter) {
        "Age 3-5" -> age35ModuleIds
        "Age 5-7" -> age57ModuleIds
        "Age 6-8" -> age68ModuleIds
        "Phonics" -> setOf(ModuleID.PHONICS_READING)
        else -> age35ModuleIds + age57ModuleIds + age68ModuleIds
    }
    val correct = session.correctItems
    val wrong = session.wrongItems.map { it.substringBefore(":") }
    if (session.moduleId !in moduleIds || (correct.isEmpty() && wrong.isEmpty())) return
    // SCROLLS. These chips were sized for single letters — "a", "b" — and the row was a
    // plain fillMaxWidth Row. Read Your First Sentences files whole SENTENCES as its items,
    // so ten of them ran straight off the edge of the popup with no way to reach them.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = Dimens12, end = Dimens12, bottom = Dimens8),
        horizontalArrangement = Arrangement.spacedBy(Dimens4)
    ) {
        correct.forEach { item -> ItemChip(text = item, isWrong = false) }
        wrong.forEach { item -> ItemChip(text = item, isWrong = true) }
    }
}

@Composable
private fun ItemChip(text: String, isWrong: Boolean) {
    val bgColor = if (isWrong) Color(0xFFFFE8EC) else Color(0xFFE6F4EA)
    val textColor = if (isWrong) Color(0xFFD0021B) else Color(0xFF1B7E2A)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .defaultMinSize(minWidth = 26.dp, minHeight = 26.dp)
            .background(bgColor, RoundedCornerShape(6.dp))
            .padding(horizontal = if (text.length > 2) Dimens6 else 0.dp, vertical = 2.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall.scaled(),
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
private fun ChapterSessionRow(session: SessionEntry, portrait: Boolean) {
    val duration: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(Dimens16))
            Text(
                ParentProgressViewModel.formatDuration(session.durationSeconds),
                style = MaterialTheme.typography.labelSmall.scaled(),
                color = Color.Gray
            )
        }
    }
    // Mode tag — so parents can tell Practice vs Learning vs Listen sessions apart
    val modeTag: @Composable () -> Unit = {
        session.mode?.let { mode ->
            val tagColor = when (mode) {
                "Practice" -> Color(0xFF1565C0)
                "Learning" -> Color(0xFF2E7D32)
                else       -> Color(0xFF00897B)   // Listen
            }
            Text(
                text = mode,
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = tagColor,
                modifier = Modifier
                    .background(tagColor.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = Dimens8, vertical = 2.dp)
            )
        }
    }
    val quiz: @Composable () -> Unit = {
        if (session.totalQuestions > 0) {
            StarsRow(stars = session.stars)
            Text(
                "${session.score}/${session.totalQuestions}",
                style = MaterialTheme.typography.labelMedium.scaled(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5532D2)
            )
            AccuracyBar(accuracy = session.accuracy)
        }
    }
    val stamp: @Composable () -> Unit = {
        Text(
            formatSessionTime(session.timestampMs),
            style = MaterialTheme.typography.labelSmall.scaled(),
            color = Color.Gray,
            maxLines = 1,
            softWrap = false
        )
    }

    val outer = Modifier
        .fillMaxWidth()
        .padding(horizontal = Dimens12)
        .padding(top = Dimens8, bottom = Dimens4)

    if (portrait) {
        // Upright there is no room for everything on one line: time, tag and date on top, the score under it.
        Column(modifier = outer, verticalArrangement = Arrangement.spacedBy(Dimens4)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens8),
                modifier = Modifier.fillMaxWidth()
            ) {
                duration()
                modeTag()
                Spacer(Modifier.weight(1f))
                stamp()
            }
            if (session.totalQuestions > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens8)
                ) { quiz() }
            }
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens8),
            modifier = outer
        ) {
            duration()
            modeTag()
            quiz()
            Spacer(Modifier.weight(1f))
            stamp()
        }
    }
}

private fun formatSessionTime(timestampMs: Long): String {
    val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return fmt.format(Date(timestampMs))
}


/** Opens an activity from the report, with the same locks as its tile on the age map. */
@Composable
private fun rememberPracticeOpener(navController: NavController): (String, String) -> Unit {
    val accessVM = com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    return { moduleId, route ->
        scope.launch {
            val allowed = when (route) {
                // free, or a map that locks its own levels
                RouteNavigation.SoundGroups.route, RouteNavigation.PhonicsReadingLevels.route -> true
                // the milestone sits past the free levels
                RouteNavigation.FirstSentencesMenu.route -> accessVM.checkAccess(ModuleID.PHONICS_READING_PREMIUM)
                else -> accessVM.checkTile(moduleId.substringBefore('|'))
            }
            if (allowed) navController.navigate(route)
        }
    }
}
