package com.example.myapplication.main.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.LooksOne
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoAlbum
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground
import com.example.myapplication.ui.theme.AppDimens
import com.example.myapplication.ui.theme.AppDimens.Dimens1
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens18
import com.example.myapplication.ui.theme.AppDimens.Dimens3
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens6
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.getButtonColors
import com.example.myapplication.utils.extensions.scaled

// ── Data model ───────────────────────────────────────────────────────────────

// Guest and signed-in-free get identical access (same daily limit, same content),
// so there is no separate Guest column — "Free" covers both.
private sealed class TierAccess {
    object Full : TierAccess()
    object Premium : TierAccess()
    object OneADay : TierAccess()
}

private data class PlanRow(
    val icon: ImageVector,
    val title: String,
    val free: TierAccess,
    // premium is always Full
)

private data class PlanSection(
    val icon: ImageVector,
    val title: String,
    val type: ButtonType,
    val rows: List<PlanRow>,
)

private val planSections = listOf(
    PlanSection(
        icon = Icons.Filled.Hearing,
        title = "Phonics Journey · All Ages",
        type = ButtonType.PURPLE,
        rows = listOf(
            PlanRow(Icons.Filled.Map,                        "Phonics map & level intros",         TierAccess.Full),
            PlanRow(Icons.Filled.Headphones,                 "Levels 1-3 · Learn, Practice, Listen", TierAccess.Full),
            PlanRow(Icons.Filled.School,                     "Levels 4-28 · every other level",    TierAccess.Premium),
        )
    ),
    PlanSection(
        icon = Icons.Filled.Stars,
        title = "Ages 3-5 · Little Explorers",
        type = ButtonType.ORANGE,
        rows = listOf(
            PlanRow(Icons.Filled.Edit,                       "Alphabet Tracing",                  TierAccess.Full),
            PlanRow(Icons.Filled.Headphones,                 "Letter Phonics Sound",               TierAccess.Full),
            PlanRow(Icons.Filled.TextFormat,                 "Letter Recognition",                TierAccess.Full),
            PlanRow(Icons.Filled.TextFields,                 "ABCD with Images",                  TierAccess.Full),
            PlanRow(Icons.Filled.Palette,                    "Colouring Alphabets",               TierAccess.Full),
            PlanRow(Icons.Filled.SwapVert,                   "Match Letter (Uppercase → Lowercase)", TierAccess.Full),
            PlanRow(Icons.Filled.CropSquare,                 "Fill the Blank Letter",             TierAccess.Premium),
            PlanRow(Icons.AutoMirrored.Filled.Sort,          "Arrange Letter Sequence",           TierAccess.Premium),
            PlanRow(Icons.Filled.Image,                      "Match Letter with Image",           TierAccess.Premium),
            PlanRow(Icons.AutoMirrored.Filled.Help,          "Missing Letter",                    TierAccess.Premium),
        )
    ),
    PlanSection(
        icon = Icons.AutoMirrored.Filled.MenuBook,
        title = "Ages 5-7 · Word Adventure",
        type = ButtonType.BLUE,
        rows = listOf(
            PlanRow(Icons.Filled.Interests,                  "Vocabulary - Shapes",               TierAccess.Full),
            PlanRow(Icons.Filled.Palette,                    "Vocabulary - Colors",               TierAccess.Full),
            PlanRow(Icons.Filled.Pets,                       "Vocabulary - Others",               TierAccess.Premium),
            PlanRow(Icons.Filled.SwapHoriz,                  "Opposite Words",                    TierAccess.Full),
            PlanRow(Icons.Filled.LooksOne,                   "Singular / Plural",                 TierAccess.Premium),
            PlanRow(Icons.Filled.PhotoAlbum,                 "Match Word with Picture",           TierAccess.Full),
            PlanRow(Icons.Filled.Headphones,                 "Listen & Select Answer",            TierAccess.Premium),
            PlanRow(Icons.AutoMirrored.Filled.HelpOutline,   "Missing Letter",                    TierAccess.Premium),
            PlanRow(Icons.Filled.Extension,                  "Word Jigsaw",                       TierAccess.Premium),
            PlanRow(Icons.AutoMirrored.Filled.Article,       "Articles A / An",                   TierAccess.Full),
            PlanRow(Icons.Filled.Visibility,                 "Sight Words",                       TierAccess.Full),
            PlanRow(Icons.Filled.Description,                "Articles Choice",                   TierAccess.Full),
            PlanRow(Icons.Filled.RemoveRedEye,               "Sight Word Choice",                 TierAccess.Full),
        )
    ),
    PlanSection(
        icon = Icons.AutoMirrored.Filled.Assignment,
        title = "Ages 6-8 · Sentence Builder",
        type = ButtonType.GREEN,
        rows = listOf(
            PlanRow(Icons.Filled.Book,                       "Read & Listen (Unit 1)",            TierAccess.Full),
            PlanRow(Icons.AutoMirrored.Filled.Chat,          "One Word Answer (Unit 1)",          TierAccess.Full),
            PlanRow(Icons.Filled.BorderColor,                "Fill the Missing Word (Unit 1)",    TierAccess.Full),
            PlanRow(Icons.Filled.Search,                     "Sentence Check (True/False)",          TierAccess.Premium),
            PlanRow(Icons.Filled.Photo,                      "Match the Picture",                 TierAccess.Premium),
            PlanRow(Icons.Filled.Adjust,                     "Which Sentence is Right?",          TierAccess.Premium),
            PlanRow(Icons.Filled.Create,                     "Find Correct Writing",              TierAccess.Premium),
            PlanRow(Icons.Filled.Build,                      "Build the Sentence",                TierAccess.Premium),
            PlanRow(Icons.Filled.Spellcheck,                 "Grammar - Nouns",                   TierAccess.Full),
            PlanRow(Icons.Filled.Star,                       "Grammar - Verbs, Adjectives, Pronouns", TierAccess.Premium),
            PlanRow(Icons.Filled.School,                     "Grammar Challenge (Beginner)",      TierAccess.Full),
            PlanRow(Icons.Filled.EmojiEvents,                "Grammar Challenge (Medium & Advanced)", TierAccess.Premium),
        )
    )
)

// ── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun AccessPlanScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFEAF0FF), bottom = Color(0xFFD3DCFB))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // ── Back button ──────────────────────────────────────────────
            BackButtonWithText(
                title = "Access Plan",
                onBackClick = { navController.popBackStack() }
            )

            // ── Scrollable content ───────────────────────────────────────
            // Two groups first so the page opens at once, the rest right after. Nothing is built
            // while the finger scrolls (a lazy list built rows mid-scroll and stuttered).
            var shown by rememberSaveable { mutableIntStateOf(2) }
            LaunchedEffect(Unit) {
                delay(350) // let the page finish sliding in
                while (shown < planSections.size) {
                    shown++
                    delay(60)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = Dimens16, end = Dimens16, bottom = Dimens16),
                verticalArrangement = Arrangement.spacedBy(Dimens12)
            ) {
                Spacer(Modifier.height(Dimens8))
                if (com.example.myapplication.data.access.AppRemoteConfig.newAccessModelEnabled) FirstDayFreeNote()
                planSections.take(shown).forEach { section -> SectionBlock(section) }
            }

            // ── Subscribe — opens the paywall sheet right here (through the parental gate) ──
            val sheetViewModel = com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel.current
            val userState by sheetViewModel.userState.collectAsState()
            // Premium already has everything; a second plan bought here would bill alongside the first.
            if (!userState.isPremium) Box(Modifier.fillMaxWidth().padding(top = Dimens8, bottom = Dimens12), contentAlignment = Alignment.Center) {
                com.example.myapplication.main.common.buttons.KidsActionButton(
                    text = "Go Premium",
                    icon = Icons.Filled.Star,
                    type = ButtonType.PURPLE,
                    onClick = {
                        com.example.myapplication.utils.AudioPlayerManager.playSoundMenuClick()
                        sheetViewModel.requestState(com.example.myapplication.main.common.sheets.AccessSheetState.Paywall(moduleId = "upgrade_from_access_plan"))
                    }
                )
            }
        }
    }
}

// ── First day is free ─────────────────────────────────────────────────────────

@Composable
private fun FirstDayFreeNote() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        Text(
            text = "🎁 The first day is all free!",
            style = MaterialTheme.typography.titleSmall.scaled().baloo(),
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(bottom = 4.dp)
                .drawBehind { drawRoundRect(Color(0xFFC2410C), Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2)) }
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(Color(0xFFF9A030), Color(0xFFEA580C))))
                .padding(horizontal = Dimens16, vertical = Dimens8)
        )
        Text(
            text = "After that, Free gives 1 activity a day, your choice. Premium gives every activity, every day.",
            style = MaterialTheme.typography.bodyMedium.scaled(),
            fontWeight = FontWeight.Medium,
            color = PlayPalette.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ── Section block ─────────────────────────────────────────────────────────────

@Composable
private fun SectionBlock(section: PlanSection) {
    val colors = getButtonColors(section.type)
    val tierColWidth = if (isPortraitNow()) minOf(AppDimens.PlanTierColWidth, 84.dp) else AppDimens.PlanTierColWidth

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .drawBehind { drawRoundRect(colors.base, Offset(0f, 6.dp.toPx()), size, CornerRadius(22.dp.toPx())) }
            .clip(RoundedCornerShape(22.dp))
    ) {
        // Header — title left, tier labels right, on one row in both orientations (upright the title may wrap to two lines)
        val portrait = isPortraitNow()
        @Composable
        fun TitleBlock(modifier: Modifier) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
                Icon(
                    imageVector = section.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(Dimens18)
                )
                Spacer(Modifier.width(Dimens8))
                Text(
                    text = section.title,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge.scaled().baloo(),
                    modifier = Modifier.weight(1f),
                    maxLines = if (portrait) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        @Composable
        fun TierLabels() {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens4)) {
                TierLabel(icon = Icons.Filled.Person,        text = "Free",    subtitle = if (com.example.myapplication.data.access.AppRemoteConfig.newAccessModelEnabled) "1 activity/day" else "${com.example.myapplication.data.access.AppRemoteConfig.dailyActivityLimit} activities/day", colWidth = tierColWidth)
                TierLabel(icon = Icons.Filled.Star,          text = "Premium", subtitle = "Unlimited",         colWidth = tierColWidth)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = colors.gradient)
                .padding(horizontal = Dimens12, vertical = Dimens6),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TitleBlock(Modifier.weight(1f))
            Spacer(Modifier.width(Dimens8))
            TierLabels()
        }

        // Rows — same horizontal = Dimens12 so badges stay aligned with header labels
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            section.rows.forEachIndexed { idx, row ->
                PlanRowItem(row, isEven = idx % 2 == 0, tierColWidth = tierColWidth)
                if (idx < section.rows.size - 1) {
                    HorizontalDivider(Modifier, thickness = Dimens1, color = Color.Gray.copy(alpha = 0.2f))
                }
            }
        }
    }
}

// ── Tier label (inside section header) ───────────────────────────────────────

@Composable
private fun TierLabel(icon: ImageVector, text: String, subtitle: String, colWidth: androidx.compose.ui.unit.Dp) {
    Column(
        modifier = Modifier
            .width(colWidth)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .padding(top = Dimens3, bottom = Dimens3, start = Dimens4, end = Dimens4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens1)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(Dimens12)
        )
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.scaled().baloo(),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.75f),
            style = MaterialTheme.typography.labelSmall.scaled(),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ── Plan row ──────────────────────────────────────────────────────────────────

@Composable
private fun PlanRowItem(row: PlanRow, isEven: Boolean, tierColWidth: androidx.compose.ui.unit.Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEven) Color.Transparent else Color(0xFFF6F3FF))
            // Same horizontal = Dimens12 as the header → columns align perfectly
            .padding(horizontal = Dimens12, vertical = Dimens6),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = row.icon,
                contentDescription = null,
                tint = Color(0xFF8A7FC0),
                modifier = Modifier.size(Dimens16)
            )
            Spacer(Modifier.width(Dimens6))
            Text(
                text = row.title,
                style = MaterialTheme.typography.bodyMedium.scaled(),
                fontWeight = FontWeight.Medium,
                color = PlayPalette.Ink,
                maxLines = 4, // long names ("Grammar - Verbs, Adjectives, Pronouns") wrap instead of ending in "…"
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(Dimens4))
        AccessBadge(if (com.example.myapplication.data.access.AppRemoteConfig.newAccessModelEnabled) TierAccess.OneADay else row.free, Modifier.width(tierColWidth))
        Spacer(Modifier.width(Dimens4))
        AccessBadge(TierAccess.Full, Modifier.width(tierColWidth))
    }
}

// ── Access badge (horizontal) ─────────────────────────────────────────────────

@Composable
private fun AccessBadge(access: TierAccess, modifier: Modifier = Modifier) {
    val (icon, label, bg, fg) = when (access) {
        TierAccess.Full          -> Quad(Icons.Filled.CheckCircle, "Full",    Color(0xFFE8F5E9), Color(0xFF2E7D32))
        TierAccess.Premium       -> Quad(Icons.Filled.Star,        "Premium", Color(0xFFFFF8E1), Color(0xFFF57F17))
        TierAccess.OneADay       -> Quad(Icons.Filled.Schedule,    "1 a day", Color(0xFFEDE9FF), Color(0xFF5532D2))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = Dimens4, vertical = Dimens4),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(Dimens12)
        )
        Spacer(Modifier.width(Dimens3))
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium.scaled().baloo(),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
