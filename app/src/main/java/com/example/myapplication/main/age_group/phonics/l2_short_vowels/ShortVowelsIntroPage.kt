package com.example.myapplication.main.age_group.phonics.l2_short_vowels

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.ArrowCircleRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.PhonicsIntroAudioViewModel
import com.example.myapplication.main.common.PlayWallBackdrop
import com.example.myapplication.main.common.phonicsPressBounce
import com.example.myapplication.main.common.playBob
import com.example.myapplication.main.common.sheets.LocalAccessSheetViewModel
import com.example.myapplication.utils.extensions.scaled
import kotlinx.coroutines.launch

private data class Vowel(val letter: String, val word: String, val color: Color, val tint: Color)

private val vowels = listOf(
    Vowel("A", "ant", Color(0xFFC62828), Color(0xFFFDECEC)),
    Vowel("E", "egg", Color(0xFFC25E00), Color(0xFFFFF1E0)),
    Vowel("I", "ink", Color(0xFF7B1FA2), Color(0xFFF3E8F7)),
    Vowel("O", "ox", Color(0xFF2E7D32), Color(0xFFE8F4E9)),
    Vowel("U", "up", Color(0xFF1565C0), Color(0xFFE5F0FB))
)

private val Ink = Color(0xFF23404F)

/** Level 2's first page: everything it teaches on one white card, then the start card. Same as iOS ShortVowelsIntroView. */
@Composable
fun ShortVowelsIntroPage(navController: NavController) {
    // L1–L3 are free but count against the daily limit — check on every
    // Learn/Practice/Listen start (limit/paywall sheets shown automatically).
    val accessVM = LocalAccessSheetViewModel.current
    val scope = rememberCoroutineScope()
    fun gated(route: String) {
        scope.launch { if (accessVM.checkAccess(ModuleID.PHONICS_READING)) navController.navigate(route) }
    }

    val learn = { gated(RouteNavigation.ShortVowelsLearn.route) }
    val practice = { gated(RouteNavigation.ShortVowelsPractice.route) }
    val listen = { gated(RouteNavigation.PhonicsListen.createRoute("shortVowels")) }

    Box(modifier = Modifier.fillMaxSize()) {
        PlayWallBackdrop(top = Color(0xFFE4F7E9), bottom = Color(0xFFC4EBCB))

        BoxWithConstraints(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize()
        ) {
            val portrait = maxHeight > maxWidth
            Column(Modifier.fillMaxSize()) {
                BackButtonWithText(title = "Level 2", onBackClick = { navController.popBackStack() })

                if (portrait) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
                        ) {
                            Title()
                            InfoCard()
                            StartCard(learn, practice, listen)
                        }
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.widthIn(max = 1080.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(0.56f)
                            ) {
                                Title()
                                InfoCard()
                            }
                            Box(Modifier.weight(0.44f)) { StartCard(learn, practice, listen) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Title() {
    Text(
        "Short Vowels",
        style = MaterialTheme.typography.headlineLarge.scaled(),
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFFB71C1C),
        textAlign = TextAlign.Center
    )
}

// ── What the level teaches ───────────────────────────────────────────────────

@Composable
private fun InfoCard() {
    val audio: PhonicsIntroAudioViewModel = hiltViewModel()
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(20.dp)).padding(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            vowels.forEach { v ->
                // the letter says its sound; the word under it says the example word
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(v.tint).padding(vertical = 2.dp)
                ) {
                    Text(
                        v.letter,
                        style = MaterialTheme.typography.headlineMedium.scaled(),
                        fontWeight = FontWeight.ExtraBold,
                        color = v.color,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().clickable { audio.play("sound_${v.letter.lowercase()}") }.padding(vertical = 4.dp)
                    )
                    Text(
                        v.word,
                        style = MaterialTheme.typography.labelLarge.scaled(),
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth().clickable { audio.play(v.word) }.padding(vertical = 8.dp)
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE3ECE6)))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
            InfoRow(Icons.Filled.Abc, "5 vowels: A, E, I, O, U")
            InfoRow(Icons.Filled.Hearing, "Tap each vowel to hear its sound")
            InfoRow(Icons.Filled.AutoAwesome, "See example words with each vowel")
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(22.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium.scaled(), color = Ink)
    }
}

// ── Start ────────────────────────────────────────────────────────────────────

@Composable
private fun StartCard(onLearn: () -> Unit, onPractice: () -> Unit, onListen: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(20.dp)).padding(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable._mascot_), null, modifier = Modifier.width(64.dp).height(70.dp).playBob())
            Column {
                Text("Ready to learn?", style = MaterialTheme.typography.titleMedium.scaled(), fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                Text("Tap each vowel to hear its sound and see examples!", style = MaterialTheme.typography.bodyMedium.scaled(), color = Color(0xFF546E7A))
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp).fillMaxWidth()
                .phonicsPressBounce(onClick = onLearn)
                .drawBehind { drawRoundRect(Color(0xFF1F9249), Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2f)) }
                .background(Color(0xFF2FBF65), RoundedCornerShape(50))
                .padding(vertical = 13.dp)
        ) {
            Text("Start Learning", style = MaterialTheme.typography.titleMedium.scaled(), fontWeight = FontWeight.Bold, color = Color.White)
            Icon(Icons.Filled.ArrowCircleRight, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuietButton("Practice", Icons.Filled.CheckCircle, onPractice, Modifier.weight(1f))
            QuietButton("Listen", Icons.Filled.Hearing, onListen, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuietButton(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .phonicsPressBounce(onClick = onClick)
            .border(2.dp, Color(0xFFCFE0D5), RoundedCornerShape(50))
            .padding(vertical = 10.dp)
    ) {
        Icon(icon, null, tint = Ink, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.labelLarge.scaled(), fontWeight = FontWeight.Bold, color = Ink, maxLines = 1)
    }
}
