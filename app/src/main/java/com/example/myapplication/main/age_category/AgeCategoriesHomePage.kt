package com.example.myapplication.main.age_category

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.letter.ImageAlphabetMapper
import com.example.myapplication.main.age_category.view_model.AgeCategoriesViewModel
import com.example.myapplication.main.base.force_update.ForceUpdateHandler
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.base.notification.OneSignalSubscriptionWatcher
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.ComingSoonPopup
import com.example.myapplication.main.common.HomePageBackground
import com.example.myapplication.main.common.permission.NotificationPermissionHandler
import com.example.myapplication.main.common.sheets.AccessSheetState
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.main.common.sheets.ParentalGateDialog
import kotlinx.coroutines.launch
import com.example.myapplication.ui.theme.AppDimens
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.Dimens10
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens14
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.extensions.scaled
import kotlin.math.min
import com.example.myapplication.main.common.PhonicsIntroAudioViewModel
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.TransformOrigin
import com.example.myapplication.main.common.MascotStage
import com.example.myapplication.main.common.PlayAwning
import com.example.myapplication.main.common.playPopIn
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.PlayButtonLip
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.getButtonColors

// ── Pill shape ────────────────────────────────────────────────────────────────

private val PillShape = RoundedCornerShape(percent = 50)

// What the home mascot says; each tap moves to the next line.
private val MascotLines = listOf(
    "🌟 What do you want\nto learn today?",
    "🎉 Let's play\nand learn!",
    "⭐ You're a\nsuperstar!",
    "📚 Pick a level\nto start!",
    "🐻 Tap me again,\nhehe!",
)

// ── Speech bubble shape ────────────────────────────────────────────────────────

private data class SpeechBubbleShapeImpl(
    private val cornerRadiusPx: Float,
    private val tailWidthPx: Float,
    private val tailHeightPx: Float,
    private val tailOffsetXPx: Float
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val cr = min(cornerRadiusPx, (size.height - tailHeightPx) / 2)
        val bH = size.height - tailHeightPx
        val midX = size.width / 2f + tailOffsetXPx
        val tailL = midX - tailWidthPx / 2f
        val tailR = midX + tailWidthPx / 2f

        path.moveTo(cr, 0f)
        path.lineTo(size.width - cr, 0f)
        path.arcTo(Rect(size.width - 2 * cr, 0f, size.width, 2 * cr), -90f, 90f, false)
        path.lineTo(size.width, bH - cr)
        path.arcTo(Rect(size.width - 2 * cr, bH - 2 * cr, size.width, bH), 0f, 90f, false)
        path.lineTo(tailR, bH)
        path.lineTo(midX, size.height)
        path.lineTo(tailL, bH)
        path.lineTo(cr, bH)
        path.arcTo(Rect(0f, bH - 2 * cr, 2 * cr, bH), 90f, 90f, false)
        path.lineTo(0f, cr)
        path.arcTo(Rect(0f, 0f, 2 * cr, 2 * cr), 180f, 90f, false)
        path.close()
        return Outline.Generic(path)
    }
}

@Composable
private fun rememberSpeechBubbleShape(
    cornerRadius: Dp,
    tailWidth: Dp = 18.dp,
    tailHeight: Dp = 10.dp,
    tailOffsetX: Dp = 36.dp
): Shape {
    val density = LocalDensity.current
    return remember(density, cornerRadius, tailWidth, tailHeight, tailOffsetX) {
        with(density) {
            SpeechBubbleShapeImpl(
                cornerRadiusPx = cornerRadius.toPx(),
                tailWidthPx = tailWidth.toPx(),
                tailHeightPx = tailHeight.toPx(),
                tailOffsetXPx = tailOffsetX.toPx()
            )
        }
    }
}

// ── Main Screen ───────────────────────────────────────────────────────────────

@Composable
fun MainLearningAgesCategoriesScreen(
    navController: NavController,
    viewModel: AgeCategoriesViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsState()
    val currentStreak by viewModel.currentStreak.collectAsState()
    val bestStreak by viewModel.bestStreak.collectAsState()
    val phonicsDone by viewModel.phonicsDone.collectAsState()
    val context = LocalContext.current
    var showParentalGate by remember { mutableStateOf(false) }
    // Links that leave the app go behind the parental gate (Families / Kids rules).
    var showPromoGate by remember { mutableStateOf(false) }
    var showPhonicsComingSoon by remember { mutableStateOf(false) }
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    val userState by accessVM.userState.collectAsState()
    val trialAvailable by accessVM.isTrialEligible.collectAsState()

    LaunchedEffect(Unit) { viewModel.refresh() }
    // Back on Home: an activity that was opened but not really started costs nothing.
    LaunchedEffect(Unit) { accessVM.cancelArmedFreeWindow() }
    // First Home after onboarding: explain once that day one is free, then 1 activity per 24h.
    LaunchedEffect(Unit) { accessVM.showFreeDayWelcomeIfNeeded() }
    // Free-day countdown for the tile; re-read every minute.
    var freeDayLeftSec by remember { mutableStateOf(accessVM.freeDayRemainingSeconds()) }
    LaunchedEffect(userState) {
        while (true) { freeDayLeftSec = accessVM.freeDayRemainingSeconds(); kotlinx.coroutines.delay(60_000) }
    }
    // Only ask the store while the child is on the free plan.
    LaunchedEffect(userState) { if (!userState.isPremium) accessVM.refreshTrialEligibility() }

    NotificationPermissionHandler()
    OneSignalSubscriptionWatcher()

    val infiniteTransition = rememberInfiniteTransition(label = "mascot")
    val mascotOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "mascotFloat"
    )

    val bubbleShape = rememberSpeechBubbleShape(cornerRadius = 16.dp)
    val mascotHop = remember { Animatable(0f) }
    var mascotLineIndex by remember { mutableIntStateOf(0) }
    val mascotLine = MascotLines[mascotLineIndex]

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val totalH = maxHeight
        val totalW = maxWidth
        val mascotMaxH = min(totalH.value * 0.50f, 240f).dp
        val isTablet = DeviceInfo.isTablet

        // Card dimensions calculated once from full-screen size (same formula as iOS)
        val hPad = Dimens16
        val cardGap = Dimens12
        val rightPanelW = totalW * 0.78f

        HomePageBackground()
        // Landscape keeps the awning exactly where it was. Portrait draws its own (on top, below).
        if (totalH <= totalW) PlayAwning(modifier = Modifier.align(Alignment.TopCenter))

        // Portrait is its own layout, not a rotated copy of the landscape one:
        // header, a small hero (mascot + bubble + streak), the phonics journey, then the three
        // levels stacked full width (side by side on tablets), and a quiet footer. Scrolls if short.
        val isPortrait = totalH > totalW
        if (isPortrait) {
            val wide = totalW >= 600.dp
            // The awning is fixed at the very top edge; its stripes cover the status-bar / camera
            // area and its scallops hang just below. Scrolling content passes behind it.
            val topInset = with(LocalDensity.current) { WindowInsets.safeDrawing.getTop(this).toDp() }
            val bottomInset = with(LocalDensity.current) { WindowInsets.safeDrawing.getBottom(this).toDp() }
            val awningStripe = topInset + 2.dp
            val awningHeight = awningStripe + 10.dp + 4.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = totalH - bottomInset),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(awningHeight))
                HomeTopBar(
                    onParentClick = {
                        AudioPlayerManager.playSoundMenuClick()
                        showParentalGate = true
                    },
                    onSettingsClick = {
                        AudioPlayerManager.playSoundMenuClick()
                        navController.navigate(RouteNavigation.Settings.route)
                    },
                    onStickersClick = {
                        AudioPlayerManager.playSoundMenuClick()
                        navController.navigate(RouteNavigation.StickerBook.route)
                    },
                    compact = true
                )

                // Hero card: the mascot on its stage, a greeting and the streak. Tap the mascot to hop.
                val heroShape = RoundedCornerShape(28.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .padding(top = Dimens8)
                        .shadow(
                            elevation = Dimens4,
                            shape = heroShape,
                            ambientColor = Color(0xFF5532D2).copy(alpha = 0.14f),
                            spotColor = Color(0xFF5532D2).copy(alpha = 0.14f)
                        )
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFF3EDFF), Color(0xFFFFFFFF))),
                            heroShape
                        )
                        .border(1.5.dp, Color(0xFF9374EF).copy(alpha = 0.35f), heroShape)
                        .padding(horizontal = Dimens12, vertical = Dimens10),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens12)
                ) {
                    Box(modifier = Modifier.width(104.dp), contentAlignment = Alignment.BottomCenter) {
                        MascotStage(Modifier.fillMaxWidth().height(20.dp))
                        Image(
                            painter = painterResource(R.drawable._mascot_),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .height(104.dp)
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationY = mascotOffsetY + mascotHop.value * -24.dp.toPx()
                                    scaleX = 1f + mascotHop.value * 0.06f
                                    scaleY = 1f - mascotHop.value * 0.04f
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    AudioPlayerManager.playSoundMenuClick()
                                    mascotLineIndex = (mascotLineIndex + 1) % MascotLines.size
                                    scope.launch {
                                        mascotHop.animateTo(1f, tween(160))
                                        mascotHop.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                                    }
                                }
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(Dimens10)
                    ) {
                        Text(
                            text = mascotLine,
                            color = Color(0xFF3D2B9E),
                            style = MaterialTheme.typography.titleSmall.scaled().baloo(),
                            textAlign = TextAlign.Start
                        )
                        StreakCard(currentStreak = currentStreak, bestStreak = bestStreak)
                    }
                }

                // The phonics journey is the main path, so it gets a full-width bar of its own
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .padding(top = Dimens12),
                    contentAlignment = Alignment.Center
                ) {
                    PhonicsJourneyCard(
                        doneCount = phonicsDone,
                        onClick = {
                            AudioPlayerManager.playSoundMenuClick()
                            navController.navigate(RouteNavigation.PhonicsReadingLevels.route)
                        }
                    )
                }

                // "Pick your level": an orange candy ribbon in the middle, fading lines with a dot at each end
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .padding(top = Dimens16, bottom = Dimens10),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0f), Color(0xFFF59E0B).copy(alpha = 0.55f))),
                                RoundedCornerShape(50)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = Dimens8)
                            .shadow(Dimens4, RoundedCornerShape(50), ambientColor = Color(0xFFEA580C).copy(alpha = 0.3f), spotColor = Color(0xFFEA580C).copy(alpha = 0.3f))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFFBA02F), Color(0xFFEA580C))),
                                RoundedCornerShape(50)
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = Dimens16, vertical = Dimens6),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⭐", fontSize = 14.sp)
                            Spacer(Modifier.width(Dimens6))
                            Text(
                                text = "Pick your level!",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall.scaled().baloo()
                            )
                            Spacer(Modifier.width(Dimens6))
                            Text(text = "⭐", fontSize = 14.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.55f), Color(0xFFF59E0B).copy(alpha = 0f))),
                                RoundedCornerShape(50)
                            )
                    )
                }

                // The levels: stacked full width on phones, side by side on tablets
                @Composable
                fun LevelCard(category: com.example.myapplication.main.age_category.view_model.AgeCategoryData, index: Int, modifier: Modifier) {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (isPressed) 0.95f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
                        label = "cardScalePortrait"
                    )
                    Image(
                        painter = painterResource(id = category.img),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = modifier
                            .aspectRatio(882f / 670f)
                            .playPopIn(index)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clickable(interactionSource = interactionSource, indication = null) {
                                AudioPlayerManager.playSoundMenuClick()
                                navController.navigate(category.destination)
                            }
                    )
                }
                val perRow = if (wide) 3 else 2
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = hPad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(cardGap)
                ) {
                    categories.chunked(perRow).forEachIndexed { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(cardGap)
                        ) {
                            // A short last row is centred at the same card width as the others
                            val pad = perRow - rowItems.size
                            if (pad > 0) Spacer(Modifier.weight(pad / 2f))
                            rowItems.forEachIndexed { i, c -> LevelCard(c, rowIndex * perRow + i, Modifier.weight(1f)) }
                            if (pad > 0) Spacer(Modifier.weight(pad / 2f))
                        }
                    }
                }

                // Footer: word of the day, premium tile, promo
                Column(
                    modifier = Modifier.padding(horizontal = hPad).padding(top = Dimens12, bottom = Dimens16),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens8)
                ) {
                    TodayLetterCard(
                        letter = viewModel.todayLetter,
                        onClick = {
                            AudioPlayerManager.playSoundMenuClick()
                            scope.launch {
                                val allowed = accessVM.checkAccess(ModuleID.LETTER_PHONICS)
                                if (allowed) {
                                    navController.navigate(RouteNavigation.LetterPhonicsSoundRoute.route)
                                }
                            }
                        }
                    )
                    if ((trialAvailable || accessVM.usesFreeWindow) && !userState.isPremium) {
                        FreeTrialTile(
                            label = when {
                                accessVM.usesFreeWindow && freeDayLeftSec > 0 -> "Free day · ${(freeDayLeftSec + 3599) / 3600}h left"
                                trialAvailable && !accessVM.usesFreeWindow -> "Try Premium free"
                                else -> "Go Premium"
                            },
                            onClick = {
                                com.example.myapplication.data.analytics.Analytics.log(com.example.myapplication.data.analytics.Analytics.Event.TRIAL_TILE_TAP)
                                accessVM.requestState(AccessSheetState.Paywall(moduleId = "upgrade_from_home"))
                            }
                        )
                    }
                    MindMingleBanner(onClick = { showPromoGate = true })
                }
            }
            PlayAwning(
                modifier = Modifier.align(Alignment.TopCenter),
                stripeHeight = awningStripe
            )
        } else Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {

            // ── Full-width top bar ─────────────────────────────────────────
            HomeTopBar(
                onParentClick = {
                    AudioPlayerManager.playSoundMenuClick()
                    showParentalGate = true
                },
                onSettingsClick = {
                    AudioPlayerManager.playSoundMenuClick()
                    navController.navigate(RouteNavigation.Settings.route)
                },
                onStickersClick = {
                    AudioPlayerManager.playSoundMenuClick()
                    navController.navigate(RouteNavigation.StickerBook.route)
                }
            )

            // ── Body: mascot left (26%) + content right (74%) ─────────────
            Row(modifier = Modifier.fillMaxSize()) {

                // ── Left panel: speech bubble + mascot ────────────────────
                Box(
                    modifier = Modifier
                        .width(totalW * 0.22f)
                        .fillMaxHeight(),
                    contentAlignment = if (isTablet) Alignment.TopCenter else Alignment.BottomCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens10)
                            .then(if (isTablet) Modifier.padding(top = Dimens12) else Modifier.padding(bottom = Dimens12)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = if (isTablet) Arrangement.Top else Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = Dimens4,
                                    shape = bubbleShape,
                                    ambientColor = Color(0xFF5532D2).copy(alpha = 0.12f),
                                    spotColor = Color(0xFF5532D2).copy(alpha = 0.12f)
                                )
                                .background(Color.White.copy(alpha = 0.95f), bubbleShape)
                                .border(1.5.dp, Color(0xFF9374EF).copy(alpha = 0.4f), bubbleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mascotLine,
                                color = Color(0xFF3D2B9E),
                                style = MaterialTheme.typography.labelSmall.scaled(),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(horizontal = Dimens12, vertical = Dimens8)
                                    .padding(bottom = Dimens12)
                            )
                        }

                        Spacer(Modifier.padding(top = Dimens12))

                        // Mascot on its sun stage; a tap makes it hop and say something new
                        Box(contentAlignment = Alignment.BottomCenter) {
                            MascotStage(
                                Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(26.dp)
                            )
                            Image(
                                painter = painterResource(R.drawable._mascot_),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .padding(bottom = 12.dp)
                                    .height(mascotMaxH)
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        translationY = mascotOffsetY + mascotHop.value * -36.dp.toPx()
                                        scaleX = 1f + mascotHop.value * 0.06f
                                        scaleY = 1f - mascotHop.value * 0.04f
                                        transformOrigin = TransformOrigin(0.5f, 1f)
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        AudioPlayerManager.playSoundMenuClick()
                                        mascotLineIndex = (mascotLineIndex + 1) % MascotLines.size
                                        scope.launch {
                                            mascotHop.animateTo(1f, tween(160))
                                            mascotHop.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                                        }
                                    }
                            )
                        }
                    }
                }

                // ── Right panel: streak | divider | cards | banner ─────────
                Column(
                    modifier = Modifier
                        .width(rightPanelW)
                        .fillMaxHeight()
                ) {
                    // Streak + today's letter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .padding(bottom = Dimens8),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StreakCard(
                            currentStreak = currentStreak,
                            bestStreak = bestStreak
                        )
                        Spacer(modifier = Modifier.width(Dimens12))
                        PhonicsJourneyCard(
                            doneCount = phonicsDone,
                            onClick = {
                                AudioPlayerManager.playSoundMenuClick()
//                                showPhonicsComingSoon = true
                                navController.navigate(RouteNavigation.PhonicsReadingLevels.route)
                            }
                        )
                    }

                    // "Pick your level" divider
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .padding(bottom = Dimens4),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFF9374EF).copy(alpha = 0.35f),
                            thickness = 1.5.dp
                        )
                        Spacer(modifier = Modifier.width(Dimens6))
                        Icon(
                            painter = painterResource(R.drawable.ic_sparkles),
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(12.dp.scaled())
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Pick your level and start learning!",
                            color = Color(0xFF5532D2).copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelSmall.scaled(),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(Dimens6))
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFF9374EF).copy(alpha = 0.35f),
                            thickness = 1.5.dp
                        )
                    }

                    // Age cards — top-aligned, same as iOS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = hPad)
                            .padding(bottom = if (isTablet) 0.dp else Dimens4)
                            .padding(top = if (isTablet) Dimens16 else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(cardGap),
                        verticalAlignment = if (isTablet) Alignment.Top else Alignment.CenterVertically
                    ) {
                        categories.forEachIndexed { index, category ->
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed) 0.93f else 1f,
                                animationSpec = spring(
                                    dampingRatio = 0.5f,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "cardScale"
                            )
                            Image(
                                painter = painterResource(id = category.img),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .playPopIn(index)
                                    .graphicsLayer { scaleX = scale; scaleY = scale }
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null
                                    ) {
                                        AudioPlayerManager.playSoundMenuClick()
                                        navController.navigate(category.destination)
                                    }
                            )
                        }
                    }

                    // Footer — today's letter bottom-left, MindMingle promo bottom-right
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .padding(bottom = Dimens8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TodayLetterCard(
                            letter = viewModel.todayLetter,
                            onClick = {
                                AudioPlayerManager.playSoundMenuClick()
                                scope.launch {
                                    val allowed = accessVM.checkAccess(ModuleID.LETTER_PHONICS)
                                    if (allowed) {
                                        navController.navigate(RouteNavigation.LetterPhonicsSoundRoute.route)
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if ((trialAvailable || accessVM.usesFreeWindow) && !userState.isPremium) {
                            FreeTrialTile(
                                label = when {
                                    accessVM.usesFreeWindow && freeDayLeftSec > 0 -> "Free day · ${(freeDayLeftSec + 3599) / 3600}h left"
                                    trialAvailable && !accessVM.usesFreeWindow -> "Try Premium free"
                                    else -> "Go Premium"
                                },
                                onClick = {
                                    // Goes through the parental gate before the paywall, like Settings.
                                    com.example.myapplication.data.analytics.Analytics.log(com.example.myapplication.data.analytics.Analytics.Event.TRIAL_TILE_TAP)
                                    accessVM.requestState(AccessSheetState.Paywall(moduleId = "upgrade_from_home"))
                                }
                            )
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        MindMingleBanner(onClick = { showPromoGate = true })
                    }
                }
            }
        }

        ForceUpdateHandler()

        if (showParentalGate) {
            ParentalGateDialog(
                onPassed = {
                    showParentalGate = false
                    navController.navigate(RouteNavigation.ParentProgress.route)
                },
                onCancelled = { showParentalGate = false }
            )
        }

        if (showPromoGate) {
            ParentalGateDialog(
                onPassed = {
                    showPromoGate = false
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = "https://play.google.com/store/apps/details?id=com.vedaavi.mindmingle".toUri()
                            addCategory(Intent.CATEGORY_BROWSABLE)
                        }
                        context.startActivity(intent)
                    }
                },
                onCancelled = { showPromoGate = false }
            )
        }

        if (showPhonicsComingSoon) {
            ComingSoonPopup(
                title = "Coming Soon!",
                message = "Phonics Journey is getting its finishing touches — check back soon for a brand-new adventure!",
                onClose = { showPhonicsComingSoon = false }
            )
        }
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────────

@Composable
private fun HomeTopBar(
    onParentClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onStickersClick: () -> Unit,
    compact: Boolean = false
) {
    if (compact) {
        // Portrait: title on top, the three pills in one row under it.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens16)
                .padding(top = Dimens4, bottom = Dimens4), // the screen adds a spacer for the awning
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens6)
        ) {
            HomeTitleBlock(titleSize = AppDimens.FontExtraLarge36 * 0.8f)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens8)) {
                CandyPill(text = "Parent", icon = R.drawable.ic_parent_report, type = ButtonType.PURPLE, onClick = onParentClick)
                CandyPill(text = "Stickers", icon = R.drawable.ic_sparkles, type = ButtonType.ORANGE, onClick = onStickersClick)
                CandyPill(text = "Settings", icon = R.drawable.ic_settings_gear, type = ButtonType.GREEN, onClick = onSettingsClick)
            }
        }
        return
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens16)
            .padding(top = 24.dp, bottom = Dimens4), // clears the carnival awning
        contentAlignment = Alignment.Center
    ) {
        // Center: chunky Baloo title with a stacked 3D shadow (prototype title look)
        HomeTitleBlock()

        // Left: Parent pill
        CandyPill(
            text = "Parent",
            icon = R.drawable.ic_parent_report,
            type = ButtonType.PURPLE,
            modifier = Modifier.align(Alignment.CenterStart),
            onClick = onParentClick
        )

        // Right: sticker book + Settings pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens8),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            CandyPill(
                text = "Stickers",
                icon = R.drawable.ic_sparkles,
                type = ButtonType.ORANGE,
                onClick = onStickersClick
            )
            CandyPill(
                text = "Settings",
                icon = R.drawable.ic_settings_gear,
                type = ButtonType.GREEN,
                onClick = onSettingsClick
            )
        }
    }
}

/** Chunky Baloo title with a stacked 3D shadow (prototype title look); shared by both orientations. */
@Composable
private fun HomeTitleBlock(titleSize: androidx.compose.ui.unit.TextUnit = AppDimens.FontExtraLarge36) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Vedaavi English",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = titleSize,
                color = PlayPalette.Purple,
                shadow = Shadow(PlayPalette.PurpleDark, Offset(0f, 5f), 0f)
            ).baloo()
        )
        Text(
            text = "Learn • Play • Grow 🎓",
            style = MaterialTheme.typography.labelSmall.scaled().baloo(FontWeight.Medium),
            color = PlayPalette.Ink.copy(alpha = 0.7f),
            modifier = Modifier.offset(y = 2.dp)
        )
    }
}

/** Small candy pill: palette colours, darker lip, sinks into the lip when pressed. */
@Composable
private fun CandyPill(
    text: String,
    icon: Int,
    type: ButtonType,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = getButtonColors(type)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val sink by animateDpAsState(if (isPressed) PlayButtonLip else 0.dp, label = "pillSink")
    Row(
        modifier = modifier
            .graphicsLayer { translationY = sink.toPx() }
            .drawBehind {
                drawRoundRect(
                    color = colors.base,
                    cornerRadius = CornerRadius(size.height / 2, size.height / 2),
                    topLeft = Offset(0f, (PlayButtonLip - sink).toPx()),
                    size = size
                )
            }
            .background(colors.gradient, PillShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = Dimens12, vertical = Dimens4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens6)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp.scaled())
        )
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium.scaled().baloo()
        )
    }
}

// ── Streak Card ───────────────────────────────────────────────────────────────

@Composable
private fun StreakCard(currentStreak: Int, bestStreak: Int) {
    Row(
        modifier = Modifier
            .shadow(
                elevation = Dimens4,
                shape = PillShape,
                ambientColor = Color(0xFFFF9800).copy(alpha = 0.28f),
                spotColor = Color(0xFFFF9800).copy(alpha = 0.28f)
            )
            .background(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFF3E0))),
                shape = PillShape
            )
            .border(1.5.dp, Color(0xFFFFB74D).copy(alpha = 0.7f), PillShape)
            .padding(horizontal = Dimens14, vertical = Dimens8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Text(
            text = "🔥",
            style = MaterialTheme.typography.titleMedium.scaled()
        )
        Column {
            Text(
                text = "$currentStreak Day${if (currentStreak == 1) "" else "s"}",
                style = MaterialTheme.typography.bodyMedium.scaled(),
                fontWeight = FontWeight.Black,
                color = Color(0xFFE65100)
            )
            Text(
                text = "Streak  •  Best: $bestStreak",
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Medium,
                color = Color(0xFFBF360C)
            )
        }
    }
}

// ── Today's Letter Card ───────────────────────────────────────────────────────

@Composable
private fun PhonicsJourneyCard(doneCount: Int, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "phonicsCardScale"
    )
    // Gently wiggling book — same playful beat as the journey map's next-up emoji
    val wiggle = rememberInfiniteTransition(label = "phonicsWiggle")
    val angle by wiggle.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "phonicsWiggleAngle"
    )

    Row(
        modifier = Modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .shadow(
                elevation = 4.dp,
                shape = PillShape,
                ambientColor = Color(0xFF5532D2).copy(alpha = 0.25f),
                spotColor = Color(0xFF5532D2).copy(alpha = 0.25f)
            )
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF7C4DFF), Color(0xFF536DFE))),
                PillShape
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.22f), PillShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = Dimens14, vertical = Dimens8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Box(
            modifier = Modifier
                .size(AppDimens.Dimens40)
                .background(Color.White.copy(alpha = 0.20f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📖",
                style = MaterialTheme.typography.titleMedium.scaled(),
                modifier = Modifier.graphicsLayer { rotationZ = angle }
            )
        }
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Phonics Journey",
                    style = MaterialTheme.typography.labelMedium.scaled(),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Icon(
                    painter = painterResource(R.drawable.ic_sparkles),
                    contentDescription = null,
                    tint = Color(0xFFFFE082),
                    modifier = Modifier.size(11.dp.scaled())
                )
            }
            Text(
                text = "Sounds → words → reading! 🎵",
                style = MaterialTheme.typography.labelSmall.scaled(),
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
        Text(
            text = "⭐ $doneCount/28",
            style = MaterialTheme.typography.labelSmall.scaled(),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .background(Color.White.copy(alpha = 0.20f), PillShape)
                .padding(horizontal = Dimens8, vertical = 3.dp)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(16.dp.scaled())
        )
    }
}

// ── Word of the Day (was: Today's Letter) ────────────────────────────────────

private data class HomeWordOfDay(val word: String, val rule: String)

private val homeWordsOfDay = listOf(
    HomeWordOfDay("the", "Sight Words"),
    HomeWordOfDay("cube", "Magic E"),
    HomeWordOfDay("egg", "Short e"),
    HomeWordOfDay("ant", "Short a"),
    HomeWordOfDay("queen", "Q & U"),
    HomeWordOfDay("because", "Sight Words"),
    HomeWordOfDay("her", "Bossy R"),
    HomeWordOfDay("write", "Silent W"),
    HomeWordOfDay("car", "Bossy R"),
    HomeWordOfDay("gem", "Soft G"),
    HomeWordOfDay("tiger", "V/CV Split"),
    HomeWordOfDay("bell", "Floss Rule"),
    HomeWordOfDay("night", "igh Pattern"),
    HomeWordOfDay("hair", "air Chunk"),
    HomeWordOfDay("ship", "Digraphs"),
    HomeWordOfDay("don't", "Contractions"),
    HomeWordOfDay("want", "W Rule"),
    HomeWordOfDay("quickly", "-ly Suffix"),
    HomeWordOfDay("puzzle", "-zle Ending"),
    HomeWordOfDay("hen", "-en Family"),
    HomeWordOfDay("was", "Sight Words"),
    HomeWordOfDay("lamb", "Silent B"),
    HomeWordOfDay("catch", "-tch Rule"),
    HomeWordOfDay("said", "Sight Words"),
    HomeWordOfDay("cheese", "Digraphs"),
    HomeWordOfDay("sunflower", "Compound Words"),
    HomeWordOfDay("thin", "Digraphs"),
    HomeWordOfDay("pig", "-ig Family"),
    HomeWordOfDay("eight", "eigh Pattern"),
    HomeWordOfDay("hope", "Magic E"),
    HomeWordOfDay("rabbit", "VC/CV Split"),
    HomeWordOfDay("walk", "Silent L"),
    HomeWordOfDay("cape", "Magic E"),
    HomeWordOfDay("king", "NG Sound"),
    HomeWordOfDay("tree", "Vowel Teams"),
    HomeWordOfDay("ball", "-all Family"),
    HomeWordOfDay("ink", "Short i"),
    HomeWordOfDay("feet", "Vowel Teams"),
    HomeWordOfDay("saw", "aw Sound"),
    HomeWordOfDay("splash", "3-Letter Blends"),
    HomeWordOfDay("wash", "W Rule"),
    HomeWordOfDay("happy", "Y says ē"),
    HomeWordOfDay("six", "X Rule"),
    HomeWordOfDay("little", "Consonant -le"),
    HomeWordOfDay("giraffe", "Soft G"),
    HomeWordOfDay("duck", "CK Rule"),
    HomeWordOfDay("running", "Double Rule"),
    HomeWordOfDay("bite", "Magic E"),
    HomeWordOfDay("gym", "Y says i"),
    HomeWordOfDay("boy", "oy Sound"),
    HomeWordOfDay("rain", "Vowel Teams"),
    HomeWordOfDay("phone", "PH Sound"),
    HomeWordOfDay("more", "ore Chunk"),
    HomeWordOfDay("hour", "Silent H"),
    HomeWordOfDay("sun", "CVC Words"),
    HomeWordOfDay("apple", "Consonant -le"),
    HomeWordOfDay("helpful", "-ful Suffix"),
    HomeWordOfDay("cats", "-s Ending"),
    HomeWordOfDay("up", "Short u"),
    HomeWordOfDay("unhappy", "un- Prefix"),
    HomeWordOfDay("sign", "Silent G"),
    HomeWordOfDay("chief", "ie Chief"),
    HomeWordOfDay("pizza", "Schwa"),
    HomeWordOfDay("light", "igh Pattern"),
    HomeWordOfDay("bird", "Bossy R"),
    HomeWordOfDay("cloud", "ou Sound"),
    HomeWordOfDay("moon", "oo Moon"),
    HomeWordOfDay("snow", "Vowel Teams"),
    HomeWordOfDay("bridge", "-dge Rule"),
    HomeWordOfDay("ox", "Short o"),
    HomeWordOfDay("ear", "ear Chunk"),
    HomeWordOfDay("cried", "y → i Rule"),
    HomeWordOfDay("rainbow", "Compound Words"),
    HomeWordOfDay("word", "wor Rule"),
    HomeWordOfDay("boat", "Vowel Teams"),
    HomeWordOfDay("milk", "Ending Blends"),
    HomeWordOfDay("boxes", "-es Ending"),
    HomeWordOfDay("castle", "Silent T"),
    HomeWordOfDay("coin", "oi Sound"),
    HomeWordOfDay("about", "Schwa"),
    HomeWordOfDay("flag", "Beginning Blends"),
    HomeWordOfDay("ring", "NG Sound"),
    HomeWordOfDay("frog", "Beginning Blends"),
    HomeWordOfDay("sink", "NK Sound"),
    HomeWordOfDay("can't", "Contractions"),
    HomeWordOfDay("vision", "-sion Suffix"),
    HomeWordOfDay("warm", "war Rule"),
    HomeWordOfDay("dog", "CVC Words"),
    HomeWordOfDay("burn", "Bossy R"),
    HomeWordOfDay("me", "Open Syllable"),
    HomeWordOfDay("book", "oo Book"),
    HomeWordOfDay("fly", "Y says ī"),
    HomeWordOfDay("three", "thr Blend"),
    HomeWordOfDay("fox", "X Rule"),
    HomeWordOfDay("city", "Soft C"),
    HomeWordOfDay("bread", "ea Bread"),
    HomeWordOfDay("quiz", "Q & U"),
    HomeWordOfDay("hand", "Ending Blends"),
    HomeWordOfDay("action", "-tion Suffix"),
    HomeWordOfDay("knife", "Silent K"),
    HomeWordOfDay("bat", "-at Family"),
    HomeWordOfDay("spring", "3-Letter Blends"),
    HomeWordOfDay("cow", "ow Sound"),
    HomeWordOfDay("replay", "re- Prefix"),
    HomeWordOfDay("purple", "Consonant -le"),
    HomeWordOfDay("chip", "Digraphs"),
    HomeWordOfDay("cat", "CVC Words"),
    HomeWordOfDay("fork", "Bossy R"),
    HomeWordOfDay("go", "Open Syllable"),
    HomeWordOfDay("pie", "ie Pie"),
    HomeWordOfDay("monkey", "ey Team"),
    HomeWordOfDay("teacher", "-er Suffix"),
    HomeWordOfDay("babies", "y → i Rule"),
    HomeWordOfDay("blue", "ue Team"),
    HomeWordOfDay("tent", "Ending Blends"),
    HomeWordOfDay("ice", "Soft C"),
)

@Composable
private fun TodayLetterCard(letter: Char, onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    // Rotates daily through words with verified audio; tap says the word out loud.
    val audioVm: PhonicsIntroAudioViewModel = hiltViewModel()
    val wotd = remember {
        homeWordsOfDay[java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) % homeWordsOfDay.size]
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "wotdCardScale"
    )

    Row(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .shadow(
                elevation = 4.dp,
                shape = PillShape,
                ambientColor = Color(0xFFE65100).copy(alpha = 0.35f),
                spotColor = Color(0xFFE65100).copy(alpha = 0.35f)
            )
            .background(
                Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFF4511E))),
                PillShape
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), PillShape)
            .clickable(interactionSource = interactionSource, indication = null) {
                audioVm.play(wotd.word)
            }
            .padding(horizontal = Dimens12, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens6)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "⭐", style = MindMingleTitleStyle.scaled())
        }
        // The font's line spacing is trimmed, so the gap between the two rows is set here
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Word of the Day ✨",
                style = MindMingleTaglineStyle.scaled().trimmed(),
                color = Color.White.copy(alpha = 0.92f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = wotd.word,
                    style = MindMingleTitleStyle.copy(fontSize = 14.sp, lineHeight = 15.sp).scaled().trimmed(),
                    color = Color.White
                )
                Text(text = "🔊", style = MindMingleTaglineStyle.copy(fontSize = 9.sp).scaled().trimmed())
                if (!compact) Text(
                    text = "· ${wotd.rule}",
                    style = MindMingleTaglineStyle.scaled().trimmed(),
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}

// ── MindMingle Banner ─────────────────────────────────────────────────────────

/** Drops Baloo's extra font padding and trims the line box to the glyphs. */
private fun TextStyle.trimmed() = copy(
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)
)

// MindMingle's own game font (Baloo 2, OFL) — only for its cross-promo card.
private val MindMingleTitleStyle = TextStyle(
    fontFamily = FontFamily(Font(R.font.font_extra_bold)),
    fontSize = 11.sp,
    lineHeight = 14.sp
)
private val MindMingleTaglineStyle = TextStyle(
    fontFamily = FontFamily(Font(R.font.font_medium)),
    fontSize = 11.sp,
    lineHeight = 14.sp,
    shadow = Shadow(color = Color.Black.copy(alpha = 0.25f), offset = Offset(0f, 2f), blurRadius = 0f)
)

@Composable
private fun FreeTrialTile(label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "trialScale"
    )
    Row(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = Dimens4,
                shape = RoundedCornerShape(Dimens12),
                clip = false,
                ambientColor = Color(0xFF2E9E5B).copy(alpha = 0.35f),
                spotColor = Color(0xFF2E9E5B).copy(alpha = 0.35f)
            )
            .background(
                brush = Brush.horizontalGradient(listOf(Color(0xFF5BDB8A), Color(0xFF2FBF6A))),
                shape = RoundedCornerShape(Dimens12)
            )
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    cornerRadius = CornerRadius(Dimens12.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .clickable(interactionSource = interactionSource, indication = null) {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            .padding(horizontal = Dimens10, vertical = Dimens6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens6)
    ) {
        Text(text = "👑", style = MindMingleTitleStyle.scaled())
        Text(text = label, color = Color.White, maxLines = 1, style = MindMingleTitleStyle.scaled())
    }
}

@Composable
private fun MindMingleBanner(onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "bannerScale"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = Dimens4,
                shape = RoundedCornerShape(Dimens12),
                clip = false,
                ambientColor = Color(0xFF6A3FC0).copy(alpha = 0.35f),
                spotColor = Color(0xFF6A3FC0).copy(alpha = 0.35f)
            )
            .background(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF6A3FC0),
                        Color(0xFF9368E0)
                    )
                ),
                shape = RoundedCornerShape(Dimens12)
            )
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    cornerRadius = CornerRadius(Dimens12.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .clickable(interactionSource = interactionSource, indication = null) {
                AudioPlayerManager.playSoundMenuClick()
                onClick()
            }
            .padding(horizontal = Dimens10, vertical = Dimens6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens6)
    ) {
        Image(
            painter = painterResource(R.drawable._mindmingle_logo),
            contentDescription = null,
            modifier = Modifier
                .size(24.dp.scaled())
                .clip(RoundedCornerShape(6.dp))
        )
        Column(verticalArrangement = Arrangement.spacedBy((-2).dp)) {
            Text(
                text = if (compact) "Try MindMingle! 🧠" else "Also try: MindMingle! 🧠",
                color = Color.White,
                maxLines = 1,
                style = MindMingleTitleStyle.scaled()
            )
            Text(
                text = if (compact) "Brain math games" else "Train your brain with math",
                color = Color(0xFFFFE27A),
                maxLines = 1,
                style = MindMingleTaglineStyle.scaled()
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(12.dp.scaled())
        )
    }
}
