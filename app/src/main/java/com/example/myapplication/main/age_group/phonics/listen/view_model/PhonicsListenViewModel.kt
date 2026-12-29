package com.example.myapplication.main.age_group.phonics.listen.view_model

import com.example.myapplication.main.age_group.phonics.sound_groups.SoundGroupsData
import com.example.myapplication.main.age_group.phonics.sound_groups.SoundTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.progress.PhonicsLevelProgressRepository
import com.example.myapplication.data.progress.PhonicsSessionRecorder
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utilities.TextToSpeechManager
import com.example.myapplication.utilities.pref.AppPreferencesHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.resume

// ── Level Key ─────────────────────────────────────────────────────────────────

enum class PhonicsListenLevelKey {
    letterSounds, shortVowels, blending, cvcWords,
    firstSentences,   // MILESTONE, between 4 and 5
    shortVowelRules,
    wordFamilies, openSyllable, vowelTeams, beginningBlends, endingBlends, digraphs, specialEndings, magicE,
    diphthongs, rControlled, ighGh,
    yAsVowel, threeLetterBlends, softCSoftG, silentLetters,
    wordEndings, prefixes, suffixes, contractions, consonantLe, compoundWords, syllableDivision, sightWords
}

// ── Models ────────────────────────────────────────────────────────────────────

data class ListenSegment(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val indices: List<Int>,
    // Same spelling can carry two sounds (ow in snow vs cow) — override picks the file
    // while the screen still displays `text`.
    val audioOverride: String? = null
) {
    // A segment that is spelled but makes no sound (e.g. silent "gh" in "though") —
    // signaled by an explicit empty-string override, distinct from `null` (no override).
    val isSilent: Boolean get() = audioOverride == ""

    val audioFileName: String get() {
        audioOverride?.let { override ->
            if (override.isEmpty()) return ""
            return if (override.startsWith("sound_")) "phonics_letter/$override" else "phonics_word/$override"
        }
        val clean = text.replace("_", "")
        return if (clean.length == 1) "phonics_letter/sound_$clean" else "phonics_word/$clean"
    }
}

data class ListenWord(
    val id: String = UUID.randomUUID().toString(),
    val word: String,
    val segments: List<ListenSegment>
)

data class PhonicsListenConfig(
    val title: String,
    val subtitle: String,
    val levelKey: PhonicsListenLevelKey,
    val accentColor: Color,
    val shadowColor: Color,
    val words: List<ListenWord>,
    /** false for word lists that are not a journey level (Sound Groups blending): nothing is saved or reported. */
    val trackProgress: Boolean = true,
    /** A Sound Group's own world behind the page. */
    val theme: SoundTheme? = null,
    /** Parent report row for a list that is not a journey level. */
    val reportTitle: String? = null
)

// ── UI State ──────────────────────────────────────────────────────────────────

data class PhonicsListenUiState(
    val segmentIndex: Int = -1,
    val isAutoMode: Boolean = false,
    val isPlaying: Boolean = false,
    val wordDone: Boolean = false,
    val playedSegments: Set<Int> = emptySet(),
    val isGoingForward: Boolean = true
)

// ── Builder helpers ───────────────────────────────────────────────────────────

private fun s(text: String, indices: List<Int>, audio: String? = null) = ListenSegment(text = text, indices = indices, audioOverride = audio)
private fun w(word: String, segs: List<ListenSegment>) = ListenWord(word = word, segments = segs)
// Deliberately not inline: each level's list compiles into its own method. All the levels together are
// bigger than the 64 KB a single JVM method may hold ("Method too large").
private fun levelWords(build: () -> List<ListenWord>): List<ListenWord> = build()

// ── All Level Configs ─────────────────────────────────────────────────────────

val phonicsListenConfigs: Map<PhonicsListenLevelKey, PhonicsListenConfig> = mapOf(

    PhonicsListenLevelKey.letterSounds to PhonicsListenConfig(
        title = "Letter Sounds", subtitle = "Every letter has its own sound",
        levelKey = PhonicsListenLevelKey.letterSounds,
        accentColor = Color(0xFFE65100), shadowColor = Color(0xFFBF360C),
        words = levelWords { listOf(
            w("ant", listOf(s("a", listOf(0)), s("n", listOf(1)), s("t", listOf(2)))),
            w("arm", listOf(s("a", listOf(0)), s("r", listOf(1)), s("m", listOf(2)))),
            w("bat", listOf(s("b", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("bed", listOf(s("b", listOf(0)), s("e", listOf(1)), s("d", listOf(2)))),
            w("big", listOf(s("b", listOf(0)), s("i", listOf(1)), s("g", listOf(2)))),
            w("cat", listOf(s("c", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("cup", listOf(s("c", listOf(0)), s("u", listOf(1)), s("p", listOf(2)))),
            w("dog", listOf(s("d", listOf(0)), s("o", listOf(1)), s("g", listOf(2)))),
            w("dip", listOf(s("d", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("egg", listOf(s("e", listOf(0)), s("gg", listOf(1,2), audio = "sound_g"))),
            w("end", listOf(s("e", listOf(0)), s("n", listOf(1)), s("d", listOf(2)))),
            w("fan", listOf(s("f", listOf(0)), s("a", listOf(1)), s("n", listOf(2)))),
            w("fox", listOf(s("f", listOf(0)), s("o", listOf(1)), s("x", listOf(2)))),
            w("fog", listOf(s("f", listOf(0)), s("o", listOf(1)), s("g", listOf(2)))),
            w("gas", listOf(s("g", listOf(0)), s("a", listOf(1)), s("s", listOf(2)))),
            w("got", listOf(s("g", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("gum", listOf(s("g", listOf(0)), s("u", listOf(1)), s("m", listOf(2)))),
            w("hat", listOf(s("h", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("hop", listOf(s("h", listOf(0)), s("o", listOf(1)), s("p", listOf(2)))),
            w("hen", listOf(s("h", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            w("ink", listOf(s("i", listOf(0)), s("n", listOf(1)), s("k", listOf(2)))),
            w("imp", listOf(s("i", listOf(0)), s("m", listOf(1)), s("p", listOf(2)))),
            w("jam", listOf(s("j", listOf(0)), s("a", listOf(1)), s("m", listOf(2)))),
            w("jet", listOf(s("j", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("jug", listOf(s("j", listOf(0)), s("u", listOf(1)), s("g", listOf(2)))),
            w("kit", listOf(s("k", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("keg", listOf(s("k", listOf(0)), s("e", listOf(1)), s("g", listOf(2)))),
            w("lip", listOf(s("l", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("log", listOf(s("l", listOf(0)), s("o", listOf(1)), s("g", listOf(2)))),
            w("leg", listOf(s("l", listOf(0)), s("e", listOf(1)), s("g", listOf(2)))),
            w("mat", listOf(s("m", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("mud", listOf(s("m", listOf(0)), s("u", listOf(1)), s("d", listOf(2)))),
            w("mop", listOf(s("m", listOf(0)), s("o", listOf(1)), s("p", listOf(2)))),
            w("net", listOf(s("n", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("nap", listOf(s("n", listOf(0)), s("a", listOf(1)), s("p", listOf(2)))),
            w("nod", listOf(s("n", listOf(0)), s("o", listOf(1)), s("d", listOf(2)))),
            w("nut", listOf(s("n", listOf(0)), s("u", listOf(1)), s("t", listOf(2)))),
            w("ox",  listOf(s("o", listOf(0)), s("x", listOf(1)))),
            w("odd", listOf(s("o", listOf(0)), s("dd", listOf(1,2), audio = "sound_d"))),
            w("pat", listOf(s("p", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("pit", listOf(s("p", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("pot", listOf(s("p", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("rat", listOf(s("r", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("red", listOf(s("r", listOf(0)), s("e", listOf(1)), s("d", listOf(2)))),
            w("rob", listOf(s("r", listOf(0)), s("o", listOf(1)), s("b", listOf(2)))),
            w("rug", listOf(s("r", listOf(0)), s("u", listOf(1)), s("g", listOf(2)))),
            w("sit", listOf(s("s", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("sun", listOf(s("s", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("sob", listOf(s("s", listOf(0)), s("o", listOf(1)), s("b", listOf(2)))),
            w("top", listOf(s("t", listOf(0)), s("o", listOf(1)), s("p", listOf(2)))),
            w("tin", listOf(s("t", listOf(0)), s("i", listOf(1)), s("n", listOf(2)))),
            w("tub", listOf(s("t", listOf(0)), s("u", listOf(1)), s("b", listOf(2)))),
            w("up",  listOf(s("u", listOf(0)), s("p", listOf(1)))),
            w("us",  listOf(s("u", listOf(0)), s("s", listOf(1)))),
            w("van", listOf(s("v", listOf(0)), s("a", listOf(1)), s("n", listOf(2)))),
            w("vet", listOf(s("v", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("wet", listOf(s("w", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("win", listOf(s("w", listOf(0)), s("i", listOf(1)), s("n", listOf(2)))),
            w("wax", listOf(s("w", listOf(0)), s("a", listOf(1)), s("x", listOf(2)))),
            w("fix", listOf(s("f", listOf(0)), s("i", listOf(1)), s("x", listOf(2)))),
            w("mix", listOf(s("m", listOf(0)), s("i", listOf(1)), s("x", listOf(2)))),
            w("yam", listOf(s("y", listOf(0)), s("a", listOf(1)), s("m", listOf(2)))),
            w("yes", listOf(s("y", listOf(0)), s("e", listOf(1)), s("s", listOf(2)))),
            w("yip", listOf(s("y", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("zip", listOf(s("z", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("zap", listOf(s("z", listOf(0)), s("a", listOf(1)), s("p", listOf(2)))),
            w("zen", listOf(s("z", listOf(0)), s("e", listOf(1)), s("n", listOf(2))))
        ) }
    ),

    PhonicsListenLevelKey.shortVowels to PhonicsListenConfig(
        title = "Short Vowels", subtitle = "/a/ /e/ /i/ /o/ /u/",
        levelKey = PhonicsListenLevelKey.shortVowels,
        accentColor = Color(0xFF2E7D32), shadowColor = Color(0xFF1B5E20),
        words = levelWords { listOf(
            // short /a/
            w("cat", listOf(s("c", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("hat", listOf(s("h", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("pan", listOf(s("p", listOf(0)), s("a", listOf(1)), s("n", listOf(2)))),
            w("map", listOf(s("m", listOf(0)), s("a", listOf(1)), s("p", listOf(2)))),
            w("bag", listOf(s("b", listOf(0)), s("a", listOf(1)), s("g", listOf(2)))),
            w("ram", listOf(s("r", listOf(0)), s("a", listOf(1)), s("m", listOf(2)))),
            w("gap", listOf(s("g", listOf(0)), s("a", listOf(1)), s("p", listOf(2)))),
            w("sad", listOf(s("s", listOf(0)), s("a", listOf(1)), s("d", listOf(2)))),
            // short /e/
            w("bed", listOf(s("b", listOf(0)), s("e", listOf(1)), s("d", listOf(2)))),
            w("red", listOf(s("r", listOf(0)), s("e", listOf(1)), s("d", listOf(2)))),
            w("hen", listOf(s("h", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            w("ten", listOf(s("t", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            w("leg", listOf(s("l", listOf(0)), s("e", listOf(1)), s("g", listOf(2)))),
            w("wet", listOf(s("w", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("pet", listOf(s("p", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("den", listOf(s("d", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            // short /i/
            w("big", listOf(s("b", listOf(0)), s("i", listOf(1)), s("g", listOf(2)))),
            w("sit", listOf(s("s", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("win", listOf(s("w", listOf(0)), s("i", listOf(1)), s("n", listOf(2)))),
            w("pig", listOf(s("p", listOf(0)), s("i", listOf(1)), s("g", listOf(2)))),
            w("hip", listOf(s("h", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("bit", listOf(s("b", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("lip", listOf(s("l", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("dim", listOf(s("d", listOf(0)), s("i", listOf(1)), s("m", listOf(2)))),
            // short /o/
            w("hot", listOf(s("h", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("pot", listOf(s("p", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("log", listOf(s("l", listOf(0)), s("o", listOf(1)), s("g", listOf(2)))),
            w("fox", listOf(s("f", listOf(0)), s("o", listOf(1)), s("x", listOf(2)))),
            w("dot", listOf(s("d", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("box", listOf(s("b", listOf(0)), s("o", listOf(1)), s("x", listOf(2)))),
            w("mop", listOf(s("m", listOf(0)), s("o", listOf(1)), s("p", listOf(2)))),
            w("rob", listOf(s("r", listOf(0)), s("o", listOf(1)), s("b", listOf(2)))),
            // short /u/
            w("bug", listOf(s("b", listOf(0)), s("u", listOf(1)), s("g", listOf(2)))),
            w("cup", listOf(s("c", listOf(0)), s("u", listOf(1)), s("p", listOf(2)))),
            w("sun", listOf(s("s", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("run", listOf(s("r", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("mud", listOf(s("m", listOf(0)), s("u", listOf(1)), s("d", listOf(2)))),
            w("jug", listOf(s("j", listOf(0)), s("u", listOf(1)), s("g", listOf(2)))),
            w("bun", listOf(s("b", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("tug", listOf(s("t", listOf(0)), s("u", listOf(1)), s("g", listOf(2))))
        ) }
    ),

    PhonicsListenLevelKey.blending to PhonicsListenConfig(
        title = "2-Sound Blending", subtitle = "VC & CV blends",
        levelKey = PhonicsListenLevelKey.blending,
        accentColor = Color(0xFF1565C0), shadowColor = Color(0xFF0D47A1),
        words = levelWords { listOf(
            // VC
            w("at", listOf(s("a", listOf(0)), s("t", listOf(1)))),
            w("an", listOf(s("a", listOf(0)), s("n", listOf(1)))),
            w("am", listOf(s("a", listOf(0)), s("m", listOf(1)))),
            w("as", listOf(s("a", listOf(0)), s("s", listOf(1)))),
            w("in", listOf(s("i", listOf(0)), s("n", listOf(1)))),
            w("it", listOf(s("i", listOf(0)), s("t", listOf(1)))),
            w("if", listOf(s("i", listOf(0)), s("f", listOf(1)))),
            w("is", listOf(s("i", listOf(0)), s("s", listOf(1)))),
            w("on", listOf(s("o", listOf(0)), s("n", listOf(1)))),
            w("ox", listOf(s("o", listOf(0)), s("x", listOf(1)))),
            w("up", listOf(s("u", listOf(0)), s("p", listOf(1)))),
            w("us", listOf(s("u", listOf(0)), s("s", listOf(1)))),
            // CV
            w("ba", listOf(s("b", listOf(0)), s("a", listOf(1)))),
            w("ma", listOf(s("m", listOf(0)), s("a", listOf(1)))),
            w("la", listOf(s("l", listOf(0)), s("a", listOf(1)))),
            w("na", listOf(s("n", listOf(0)), s("a", listOf(1)))),
            w("si", listOf(s("s", listOf(0)), s("i", listOf(1)))),
            w("pi", listOf(s("p", listOf(0)), s("i", listOf(1)))),
            w("ti", listOf(s("t", listOf(0)), s("i", listOf(1)))),
            w("go", listOf(s("g", listOf(0)), s("o", listOf(1)))),
            w("no", listOf(s("n", listOf(0)), s("o", listOf(1)))),
            w("do", listOf(s("d", listOf(0)), s("o", listOf(1)))),
            w("me", listOf(s("m", listOf(0)), s("e", listOf(1)))),
            w("be", listOf(s("b", listOf(0)), s("e", listOf(1)))),
            w("he", listOf(s("h", listOf(0)), s("e", listOf(1)))),
            w("we", listOf(s("w", listOf(0)), s("e", listOf(1)))),
            w("bu", listOf(s("b", listOf(0)), s("u", listOf(1)))),
            w("mu", listOf(s("m", listOf(0)), s("u", listOf(1))))
        ) }
    ),

    PhonicsListenLevelKey.cvcWords to PhonicsListenConfig(
        title = "CVC Words", subtitle = "Consonant · Vowel · Consonant",
        levelKey = PhonicsListenLevelKey.cvcWords,
        accentColor = Color(0xFF6A1B9A), shadowColor = Color(0xFF4A148C),
        words = levelWords { listOf(
            // /a/ group
            w("cat", listOf(s("c", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("hat", listOf(s("h", listOf(0)), s("a", listOf(1)), s("t", listOf(2)))),
            w("pan", listOf(s("p", listOf(0)), s("a", listOf(1)), s("n", listOf(2)))),
            w("map", listOf(s("m", listOf(0)), s("a", listOf(1)), s("p", listOf(2)))),
            w("bag", listOf(s("b", listOf(0)), s("a", listOf(1)), s("g", listOf(2)))),
            w("ram", listOf(s("r", listOf(0)), s("a", listOf(1)), s("m", listOf(2)))),
            w("tan", listOf(s("t", listOf(0)), s("a", listOf(1)), s("n", listOf(2)))),
            w("wax", listOf(s("w", listOf(0)), s("a", listOf(1)), s("x", listOf(2)))),
            w("van", listOf(s("v", listOf(0)), s("a", listOf(1)), s("n", listOf(2)))),
            w("lap", listOf(s("l", listOf(0)), s("a", listOf(1)), s("p", listOf(2)))),
            // /e/ group
            w("bed", listOf(s("b", listOf(0)), s("e", listOf(1)), s("d", listOf(2)))),
            w("red", listOf(s("r", listOf(0)), s("e", listOf(1)), s("d", listOf(2)))),
            w("hen", listOf(s("h", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            w("ten", listOf(s("t", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            w("leg", listOf(s("l", listOf(0)), s("e", listOf(1)), s("g", listOf(2)))),
            w("wet", listOf(s("w", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("pet", listOf(s("p", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("den", listOf(s("d", listOf(0)), s("e", listOf(1)), s("n", listOf(2)))),
            w("get", listOf(s("g", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            w("set", listOf(s("s", listOf(0)), s("e", listOf(1)), s("t", listOf(2)))),
            // /i/ group
            w("big", listOf(s("b", listOf(0)), s("i", listOf(1)), s("g", listOf(2)))),
            w("sit", listOf(s("s", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("win", listOf(s("w", listOf(0)), s("i", listOf(1)), s("n", listOf(2)))),
            w("pig", listOf(s("p", listOf(0)), s("i", listOf(1)), s("g", listOf(2)))),
            w("hip", listOf(s("h", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            w("fix", listOf(s("f", listOf(0)), s("i", listOf(1)), s("x", listOf(2)))),
            w("bit", listOf(s("b", listOf(0)), s("i", listOf(1)), s("t", listOf(2)))),
            w("dig", listOf(s("d", listOf(0)), s("i", listOf(1)), s("g", listOf(2)))),
            w("tin", listOf(s("t", listOf(0)), s("i", listOf(1)), s("n", listOf(2)))),
            w("lip", listOf(s("l", listOf(0)), s("i", listOf(1)), s("p", listOf(2)))),
            // /o/ group
            w("hot", listOf(s("h", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("pot", listOf(s("p", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("log", listOf(s("l", listOf(0)), s("o", listOf(1)), s("g", listOf(2)))),
            w("fox", listOf(s("f", listOf(0)), s("o", listOf(1)), s("x", listOf(2)))),
            w("dot", listOf(s("d", listOf(0)), s("o", listOf(1)), s("t", listOf(2)))),
            w("box", listOf(s("b", listOf(0)), s("o", listOf(1)), s("x", listOf(2)))),
            w("mop", listOf(s("m", listOf(0)), s("o", listOf(1)), s("p", listOf(2)))),
            w("rob", listOf(s("r", listOf(0)), s("o", listOf(1)), s("b", listOf(2)))),
            w("top", listOf(s("t", listOf(0)), s("o", listOf(1)), s("p", listOf(2)))),
            w("cod", listOf(s("c", listOf(0)), s("o", listOf(1)), s("d", listOf(2)))),
            // /u/ group
            w("bug", listOf(s("b", listOf(0)), s("u", listOf(1)), s("g", listOf(2)))),
            w("cup", listOf(s("c", listOf(0)), s("u", listOf(1)), s("p", listOf(2)))),
            w("sun", listOf(s("s", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("run", listOf(s("r", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("mud", listOf(s("m", listOf(0)), s("u", listOf(1)), s("d", listOf(2)))),
            w("jug", listOf(s("j", listOf(0)), s("u", listOf(1)), s("g", listOf(2)))),
            w("bun", listOf(s("b", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("fun", listOf(s("f", listOf(0)), s("u", listOf(1)), s("n", listOf(2)))),
            w("rut", listOf(s("r", listOf(0)), s("u", listOf(1)), s("t", listOf(2)))),
            w("hub", listOf(s("h", listOf(0)), s("u", listOf(1)), s("b", listOf(2))))
        ) }
    ),

    PhonicsListenLevelKey.shortVowelRules to PhonicsListenConfig(
        title = "Spelling Rules", subtitle = "-ff -ll -ss -zz -ck -ng -nk",
        levelKey = PhonicsListenLevelKey.shortVowelRules,
        accentColor = Color(0xFFC62828), shadowColor = Color(0xFFB71C1C),
        words = levelWords { listOf(
            // -ff
            w("off",  listOf(s("o", listOf(0)),  s("ff", listOf(1,2)))),
            w("buff", listOf(s("b", listOf(0)),  s("u", listOf(1)),  s("ff", listOf(2,3)))),
            w("puff", listOf(s("p", listOf(0)),  s("u", listOf(1)),  s("ff", listOf(2,3)))),
            w("huff", listOf(s("h", listOf(0)),  s("u", listOf(1)),  s("ff", listOf(2,3)))),
            w("muff", listOf(s("m", listOf(0)),  s("u", listOf(1)),  s("ff", listOf(2,3)))),
            w("ruff", listOf(s("r", listOf(0)),  s("u", listOf(1)),  s("ff", listOf(2,3)))),
            // -ll
            w("bell", listOf(s("b", listOf(0)),  s("e", listOf(1)),  s("ll", listOf(2,3)))),
            w("fell", listOf(s("f", listOf(0)),  s("e", listOf(1)),  s("ll", listOf(2,3)))),
            w("tell", listOf(s("t", listOf(0)),  s("e", listOf(1)),  s("ll", listOf(2,3)))),
            w("well", listOf(s("w", listOf(0)),  s("e", listOf(1)),  s("ll", listOf(2,3)))),
            w("fill", listOf(s("f", listOf(0)),  s("i", listOf(1)),  s("ll", listOf(2,3)))),
            w("hill", listOf(s("h", listOf(0)),  s("i", listOf(1)),  s("ll", listOf(2,3)))),
            w("mill", listOf(s("m", listOf(0)),  s("i", listOf(1)),  s("ll", listOf(2,3)))),
            w("will", listOf(s("w", listOf(0)),  s("i", listOf(1)),  s("ll", listOf(2,3)))),
            w("bull", listOf(s("b", listOf(0)),  s("u", listOf(1)),  s("ll", listOf(2,3)))),
            w("full", listOf(s("f", listOf(0)),  s("u", listOf(1)),  s("ll", listOf(2,3)))),
            // -ss
            w("miss", listOf(s("m", listOf(0)),  s("i", listOf(1)),  s("ss", listOf(2,3)))),
            w("kiss", listOf(s("k", listOf(0)),  s("i", listOf(1)),  s("ss", listOf(2,3)))),
            w("boss", listOf(s("b", listOf(0)),  s("o", listOf(1)),  s("ss", listOf(2,3)))),
            w("toss", listOf(s("t", listOf(0)),  s("o", listOf(1)),  s("ss", listOf(2,3)))),
            w("loss", listOf(s("l", listOf(0)),  s("o", listOf(1)),  s("ss", listOf(2,3)))),
            w("mass", listOf(s("m", listOf(0)),  s("a", listOf(1)),  s("ss", listOf(2,3)))),
            w("pass", listOf(s("p", listOf(0)),  s("a", listOf(1)),  s("ss", listOf(2,3)))),
            w("fuss", listOf(s("f", listOf(0)),  s("u", listOf(1)),  s("ss", listOf(2,3)))),
            // -zz
            w("jazz", listOf(s("j", listOf(0)),  s("a", listOf(1)),  s("zz", listOf(2,3)))),
            w("buzz", listOf(s("b", listOf(0)),  s("u", listOf(1)),  s("zz", listOf(2,3)))),
            w("fizz", listOf(s("f", listOf(0)),  s("i", listOf(1)),  s("zz", listOf(2,3)))),
            w("fuzz", listOf(s("f", listOf(0)),  s("u", listOf(1)),  s("zz", listOf(2,3)))),
            // -ck
            w("back", listOf(s("b", listOf(0)),  s("a", listOf(1)),  s("ck", listOf(2,3)))),
            w("pack", listOf(s("p", listOf(0)),  s("a", listOf(1)),  s("ck", listOf(2,3)))),
            w("kick", listOf(s("k", listOf(0)),  s("i", listOf(1)),  s("ck", listOf(2,3)))),
            w("pick", listOf(s("p", listOf(0)),  s("i", listOf(1)),  s("ck", listOf(2,3)))),
            w("lock", listOf(s("l", listOf(0)),  s("o", listOf(1)),  s("ck", listOf(2,3)))),
            w("sock", listOf(s("s", listOf(0)),  s("o", listOf(1)),  s("ck", listOf(2,3)))),
            w("duck", listOf(s("d", listOf(0)),  s("u", listOf(1)),  s("ck", listOf(2,3)))),
            w("luck", listOf(s("l", listOf(0)),  s("u", listOf(1)),  s("ck", listOf(2,3)))),
            w("neck", listOf(s("n", listOf(0)),  s("e", listOf(1)),  s("ck", listOf(2,3)))),
            w("deck", listOf(s("d", listOf(0)),  s("e", listOf(1)),  s("ck", listOf(2,3)))),
            // -ng
            w("ring", listOf(s("r", listOf(0)),  s("i", listOf(1)),  s("ng", listOf(2,3)))),
            w("sing", listOf(s("s", listOf(0)),  s("i", listOf(1)),  s("ng", listOf(2,3)))),
            w("king", listOf(s("k", listOf(0)),  s("i", listOf(1)),  s("ng", listOf(2,3)))),
            w("wing", listOf(s("w", listOf(0)),  s("i", listOf(1)),  s("ng", listOf(2,3)))),
            w("song", listOf(s("s", listOf(0)),  s("o", listOf(1)),  s("ng", listOf(2,3)))),
            w("long", listOf(s("l", listOf(0)),  s("o", listOf(1)),  s("ng", listOf(2,3)))),
            w("bang", listOf(s("b", listOf(0)),  s("a", listOf(1)),  s("ng", listOf(2,3)))),
            w("hang", listOf(s("h", listOf(0)),  s("a", listOf(1)),  s("ng", listOf(2,3)))),
            // -nk
            w("sink", listOf(s("s", listOf(0)),  s("i", listOf(1)),  s("nk", listOf(2,3)))),
            w("link", listOf(s("l", listOf(0)),  s("i", listOf(1)),  s("nk", listOf(2,3)))),
            w("pink", listOf(s("p", listOf(0)),  s("i", listOf(1)),  s("nk", listOf(2,3)))),
            w("wink", listOf(s("w", listOf(0)),  s("i", listOf(1)),  s("nk", listOf(2,3)))),
            w("tank", listOf(s("t", listOf(0)),  s("a", listOf(1)),  s("nk", listOf(2,3)))),
            w("bank", listOf(s("b", listOf(0)),  s("a", listOf(1)),  s("nk", listOf(2,3)))),
            w("rank", listOf(s("r", listOf(0)),  s("a", listOf(1)),  s("nk", listOf(2,3)))),
            w("dunk", listOf(s("d", listOf(0)),  s("u", listOf(1)),  s("nk", listOf(2,3)))),
            w("bunk", listOf(s("b", listOf(0)),  s("u", listOf(1)),  s("nk", listOf(2,3)))),
            w("junk", listOf(s("j", listOf(0)),  s("u", listOf(1)),  s("nk", listOf(2,3))))
        ) }
    ),

    PhonicsListenLevelKey.wordFamilies to PhonicsListenConfig(
        title = "Word Families", subtitle = "-at -an -ap -en -et -ig -op -ot -ug -un",
        levelKey = PhonicsListenLevelKey.wordFamilies,
        accentColor = Color(0xFFC2185B), shadowColor = Color(0xFF880E4F),
        words = levelWords { listOf(
            // -at family
            w("bat", listOf(s("b", listOf(0)), s("at", listOf(1,2)))),
            w("cat", listOf(s("c", listOf(0)), s("at", listOf(1,2)))),
            w("hat", listOf(s("h", listOf(0)), s("at", listOf(1,2)))),
            w("mat", listOf(s("m", listOf(0)), s("at", listOf(1,2)))),
            w("rat", listOf(s("r", listOf(0)), s("at", listOf(1,2)))),
            w("sat", listOf(s("s", listOf(0)), s("at", listOf(1,2)))),
            // -an family
            w("ban", listOf(s("b", listOf(0)), s("an", listOf(1,2)))),
            w("can", listOf(s("c", listOf(0)), s("an", listOf(1,2)))),
            w("fan", listOf(s("f", listOf(0)), s("an", listOf(1,2)))),
            w("man", listOf(s("m", listOf(0)), s("an", listOf(1,2)))),
            w("pan", listOf(s("p", listOf(0)), s("an", listOf(1,2)))),
            w("ran", listOf(s("r", listOf(0)), s("an", listOf(1,2)))),
            w("tan", listOf(s("t", listOf(0)), s("an", listOf(1,2)))),
            w("van", listOf(s("v", listOf(0)), s("an", listOf(1,2)))),
            // -ap family
            w("cap", listOf(s("c", listOf(0)), s("ap", listOf(1,2)))),
            w("gap", listOf(s("g", listOf(0)), s("ap", listOf(1,2)))),
            w("lap", listOf(s("l", listOf(0)), s("ap", listOf(1,2)))),
            w("map", listOf(s("m", listOf(0)), s("ap", listOf(1,2)))),
            w("nap", listOf(s("n", listOf(0)), s("ap", listOf(1,2)))),
            w("tap", listOf(s("t", listOf(0)), s("ap", listOf(1,2)))),
            w("zap", listOf(s("z", listOf(0)), s("ap", listOf(1,2)))),
            // -en family
            w("den", listOf(s("d", listOf(0)), s("en", listOf(1,2)))),
            w("hen", listOf(s("h", listOf(0)), s("en", listOf(1,2)))),
            w("men", listOf(s("m", listOf(0)), s("en", listOf(1,2)))),
            w("pen", listOf(s("p", listOf(0)), s("en", listOf(1,2)))),
            w("ten", listOf(s("t", listOf(0)), s("en", listOf(1,2)))),
            // -et family
            w("bet", listOf(s("b", listOf(0)), s("et", listOf(1,2)))),
            w("get", listOf(s("g", listOf(0)), s("et", listOf(1,2)))),
            w("jet", listOf(s("j", listOf(0)), s("et", listOf(1,2)))),
            w("let", listOf(s("l", listOf(0)), s("et", listOf(1,2)))),
            w("net", listOf(s("n", listOf(0)), s("et", listOf(1,2)))),
            w("pet", listOf(s("p", listOf(0)), s("et", listOf(1,2)))),
            w("set", listOf(s("s", listOf(0)), s("et", listOf(1,2)))),
            w("wet", listOf(s("w", listOf(0)), s("et", listOf(1,2)))),
            // -ig family
            w("big", listOf(s("b", listOf(0)), s("ig", listOf(1,2)))),
            w("dig", listOf(s("d", listOf(0)), s("ig", listOf(1,2)))),
            w("jig", listOf(s("j", listOf(0)), s("ig", listOf(1,2)))),
            w("pig", listOf(s("p", listOf(0)), s("ig", listOf(1,2)))),
            w("wig", listOf(s("w", listOf(0)), s("ig", listOf(1,2)))),
            // -op family
            w("cop", listOf(s("c", listOf(0)), s("op", listOf(1,2)))),
            w("hop", listOf(s("h", listOf(0)), s("op", listOf(1,2)))),
            w("mop", listOf(s("m", listOf(0)), s("op", listOf(1,2)))),
            w("pop", listOf(s("p", listOf(0)), s("op", listOf(1,2)))),
            w("top", listOf(s("t", listOf(0)), s("op", listOf(1,2)))),
            // -ot family
            w("cot", listOf(s("c", listOf(0)), s("ot", listOf(1,2)))),
            w("dot", listOf(s("d", listOf(0)), s("ot", listOf(1,2)))),
            w("got", listOf(s("g", listOf(0)), s("ot", listOf(1,2)))),
            w("hot", listOf(s("h", listOf(0)), s("ot", listOf(1,2)))),
            w("pot", listOf(s("p", listOf(0)), s("ot", listOf(1,2)))),
            w("rot", listOf(s("r", listOf(0)), s("ot", listOf(1,2)))),
            // -ug family
            w("bug", listOf(s("b", listOf(0)), s("ug", listOf(1,2)))),
            w("dug", listOf(s("d", listOf(0)), s("ug", listOf(1,2)))),
            w("hug", listOf(s("h", listOf(0)), s("ug", listOf(1,2)))),
            w("jug", listOf(s("j", listOf(0)), s("ug", listOf(1,2)))),
            w("mug", listOf(s("m", listOf(0)), s("ug", listOf(1,2)))),
            w("rug", listOf(s("r", listOf(0)), s("ug", listOf(1,2)))),
            w("tug", listOf(s("t", listOf(0)), s("ug", listOf(1,2)))),
            // -un family
            w("bun", listOf(s("b", listOf(0)), s("un", listOf(1,2)))),
            w("fun", listOf(s("f", listOf(0)), s("un", listOf(1,2)))),
            w("gun", listOf(s("g", listOf(0)), s("un", listOf(1,2)))),
            w("run", listOf(s("r", listOf(0)), s("un", listOf(1,2)))),
            w("sun", listOf(s("s", listOf(0)), s("un", listOf(1,2)))),
            // -all: a before ll says /aw/
            w("ball", listOf(s("b", listOf(0)), s("all", listOf(1,2,3)))),
            w("call", listOf(s("c", listOf(0)), s("all", listOf(1,2,3)))),
            w("fall", listOf(s("f", listOf(0)), s("all", listOf(1,2,3)))),
            w("hall", listOf(s("h", listOf(0)), s("all", listOf(1,2,3)))),
            w("mall", listOf(s("m", listOf(0)), s("all", listOf(1,2,3)))),
            w("tall", listOf(s("t", listOf(0)), s("all", listOf(1,2,3)))),
            w("wall", listOf(s("w", listOf(0)), s("all", listOf(1,2,3))))
        ) }
    ),

    PhonicsListenLevelKey.openSyllable to PhonicsListenConfig(
        title = "Open Syllable", subtitle = "Vowel at the end says its long name",
        levelKey = PhonicsListenLevelKey.openSyllable,
        accentColor = Color(0xFF6A1B9A), shadowColor = Color(0xFF4A148C),
        words = levelWords { listOf(
            w("me",  listOf(s("m", listOf(0)), s("e", listOf(1), audio = "long_e"))),
            w("he",  listOf(s("h", listOf(0)), s("e", listOf(1), audio = "long_e"))),
            w("she", listOf(s("sh", listOf(0,1)), s("e", listOf(2), audio = "long_e"))),
            w("be",  listOf(s("b", listOf(0)), s("e", listOf(1), audio = "long_e"))),
            w("we",  listOf(s("w", listOf(0)), s("e", listOf(1), audio = "long_e"))),
            w("go",  listOf(s("g", listOf(0)), s("o", listOf(1), audio = "long_o"))),
            w("no",  listOf(s("n", listOf(0)), s("o", listOf(1), audio = "long_o"))),
            w("so",  listOf(s("s", listOf(0)), s("o", listOf(1), audio = "long_o"))),
            w("do",  listOf(s("d", listOf(0)), s("o", listOf(1), audio = "do"))),
            w("hi",  listOf(s("h", listOf(0)), s("i", listOf(1), audio = "long_i"))),
            w("by",  listOf(s("b", listOf(0)), s("y", listOf(1), audio = "long_i"))),
            w("my",  listOf(s("m", listOf(0)), s("y", listOf(1), audio = "long_i"))),
            w("fly", listOf(s("f", listOf(0)), s("l", listOf(1)), s("y", listOf(2), audio = "long_i"))),
            w("shy", listOf(s("sh", listOf(0,1)), s("y", listOf(2), audio = "long_i"))),
            w("sky", listOf(s("s", listOf(0)), s("k", listOf(1)), s("y", listOf(2), audio = "long_i"))),
            w("cry", listOf(s("c", listOf(0)), s("r", listOf(1)), s("y", listOf(2), audio = "long_i"))),
            w("dry", listOf(s("d", listOf(0)), s("r", listOf(1)), s("y", listOf(2), audio = "long_i"))),
            w("pro", listOf(s("p", listOf(0)), s("r", listOf(1)), s("o", listOf(2), audio = "long_o")))
        ) }
    ),

    PhonicsListenLevelKey.vowelTeams to PhonicsListenConfig(
        title = "Vowel Teams", subtitle = "Two vowels together — one long sound",
        levelKey = PhonicsListenLevelKey.vowelTeams,
        accentColor = Color(0xFFEF6C00), shadowColor = Color(0xFFE65100),
        words = levelWords { listOf(
            w("rain",  listOf(s("r",  listOf(0)), s("ai", listOf(1,2)), s("n",  listOf(3)))),
            w("tail",  listOf(s("t",  listOf(0)), s("ai", listOf(1,2)), s("l",  listOf(3)))),
            w("wait",  listOf(s("w",  listOf(0)), s("ai", listOf(1,2)), s("t",  listOf(3)))),
            w("day",   listOf(s("d",  listOf(0)), s("ay", listOf(1,2)))),
            w("play",  listOf(s("p",  listOf(0)), s("l",  listOf(1)), s("ay", listOf(2,3)))),
            w("say",   listOf(s("s",  listOf(0)), s("ay", listOf(1,2)))),
            w("feet",  listOf(s("f",  listOf(0)), s("ee", listOf(1,2)), s("t",  listOf(3)))),
            w("tree",  listOf(s("t",  listOf(0)), s("r",  listOf(1)), s("ee", listOf(2,3)))),
            w("green", listOf(s("g",  listOf(0)), s("r",  listOf(1)), s("ee", listOf(2,3)), s("n", listOf(4)))),
            w("read",  listOf(s("r",  listOf(0)), s("ea", listOf(1,2)), s("d",  listOf(3)))),
            w("team",  listOf(s("t",  listOf(0)), s("ea", listOf(1,2)), s("m",  listOf(3)))),
            w("beach", listOf(s("b",  listOf(0)), s("ea", listOf(1,2)), s("ch", listOf(3,4)))),
            w("boat",  listOf(s("b",  listOf(0)), s("oa", listOf(1,2)), s("t",  listOf(3)))),
            w("coat",  listOf(s("c",  listOf(0)), s("oa", listOf(1,2)), s("t",  listOf(3)))),
            w("road",  listOf(s("r",  listOf(0)), s("oa", listOf(1,2)), s("d",  listOf(3)))),
            w("snow",  listOf(s("s",  listOf(0)), s("n",  listOf(1)), s("ow", listOf(2,3)))),
            w("grow",  listOf(s("g",  listOf(0)), s("r",  listOf(1)), s("ow", listOf(2,3)))),
            w("show",  listOf(s("sh", listOf(0,1)), s("ow", listOf(2,3)))),
            // oo — long /uː/ (moon team)
            w("moon",  listOf(s("m",  listOf(0)), s("oo", listOf(1,2)), s("n",  listOf(3)))),
            w("food",  listOf(s("f",  listOf(0)), s("oo", listOf(1,2)), s("d",  listOf(3)))),
            w("zoo",   listOf(s("z",  listOf(0)), s("oo", listOf(1,2)))),
            // oo — short /ʊ/ (book team → oo2)
            w("book",  listOf(s("b",  listOf(0)), s("oo", listOf(1,2), audio = "oo2"), s("k",  listOf(3)))),
            w("look",  listOf(s("l",  listOf(0)), s("oo", listOf(1,2), audio = "oo2"), s("k",  listOf(3)))),
            w("good",  listOf(s("g",  listOf(0)), s("oo", listOf(1,2), audio = "oo2"), s("d",  listOf(3)))),
            // ew / ue / ui — long-u /uː/ (ue spelling → ue2; ue.mp3 is Magic E's /yoo/)
            w("new",   listOf(s("n",  listOf(0)), s("ew", listOf(1,2)))),
            w("blue",  listOf(s("b",  listOf(0)), s("l",  listOf(1)), s("ue", listOf(2,3), audio = "ue2"))),
            w("glue",  listOf(s("g",  listOf(0)), s("l",  listOf(1)), s("ue", listOf(2,3), audio = "ue2"))),
            w("fruit", listOf(s("f",  listOf(0)), s("r",  listOf(1)), s("ui", listOf(2,3), audio = "ui"), s("t", listOf(4)))),
            // ea — short /ĕ/ (bread family → existing sound_e)
            w("bread", listOf(s("b",  listOf(0)), s("r",  listOf(1)), s("ea", listOf(2,3), audio = "sound_e"), s("d", listOf(4)))),
            w("head",  listOf(s("h",  listOf(0)), s("ea", listOf(1,2), audio = "sound_e"), s("d",  listOf(3)))),
            // ey — /ē/ at word end (→ long_e)
            w("key",    listOf(s("k",  listOf(0)), s("ey", listOf(1,2), audio = "long_e"))),
            w("monkey", listOf(s("m", listOf(0)), s("o", listOf(1)), s("n", listOf(2)), s("k", listOf(3)), s("ey", listOf(4,5), audio = "long_e"))),
            // ie — /ī/ pie family (→ long_i) · /ē/ chief family (→ long_e)
            w("pie",   listOf(s("p",  listOf(0)), s("ie", listOf(1,2), audio = "long_i"))),
            w("tie",   listOf(s("t",  listOf(0)), s("ie", listOf(1,2), audio = "long_i"))),
            w("chief", listOf(s("ch", listOf(0,1)), s("ie", listOf(2,3), audio = "long_e"), s("f", listOf(4)))),
            w("field", listOf(s("f",  listOf(0)), s("ie", listOf(1,2), audio = "long_e"), s("l", listOf(3)), s("d", listOf(4))))
        ) }
    ),

    PhonicsListenLevelKey.beginningBlends to PhonicsListenConfig(
        title = "Beginning Blends", subtitle = "L-blends · R-blends · S-blends",
        levelKey = PhonicsListenLevelKey.beginningBlends,
        accentColor = Color(0xFF00897B), shadowColor = Color(0xFF00695C),
        words = levelWords { listOf(
            // bl
            w("blue",  listOf(s("bl", listOf(0,1)), s("ue", listOf(2,3), audio = "ue2"))),
            w("black", listOf(s("bl", listOf(0,1)), s("a", listOf(2)),  s("ck", listOf(3,4)))),
            w("blink", listOf(s("bl", listOf(0,1)), s("i", listOf(2)),  s("n", listOf(3)), s("k", listOf(4)))),
            // cl
            w("clap",  listOf(s("cl", listOf(0,1)), s("a", listOf(2)),  s("p", listOf(3)))),
            w("clock", listOf(s("cl", listOf(0,1)), s("o", listOf(2)),  s("ck", listOf(3,4)))),
            w("clip",  listOf(s("cl", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            // fl
            w("flag",  listOf(s("fl", listOf(0,1)), s("a", listOf(2)),  s("g", listOf(3)))),
            w("flip",  listOf(s("fl", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            w("flat",  listOf(s("fl", listOf(0,1)), s("a", listOf(2)),  s("t", listOf(3)))),
            // gl
            w("glad",  listOf(s("gl", listOf(0,1)), s("a", listOf(2)),  s("d", listOf(3)))),
            w("glow",  listOf(s("gl", listOf(0,1)), s("ow", listOf(2,3)))),
            w("glum",  listOf(s("gl", listOf(0,1)), s("u", listOf(2)),  s("m", listOf(3)))),
            // pl
            w("plan",  listOf(s("pl", listOf(0,1)), s("a", listOf(2)),  s("n", listOf(3)))),
            w("plug",  listOf(s("pl", listOf(0,1)), s("u", listOf(2)),  s("g", listOf(3)))),
            w("plop",  listOf(s("pl", listOf(0,1)), s("o", listOf(2)),  s("p", listOf(3)))),
            // sl
            w("sled",  listOf(s("sl", listOf(0,1)), s("e", listOf(2)),  s("d", listOf(3)))),
            w("slim",  listOf(s("sl", listOf(0,1)), s("i", listOf(2)),  s("m", listOf(3)))),
            w("slip",  listOf(s("sl", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            // br
            w("brag",  listOf(s("br", listOf(0,1)), s("a", listOf(2)),  s("g", listOf(3)))),
            w("brim",  listOf(s("br", listOf(0,1)), s("i", listOf(2)),  s("m", listOf(3)))),
            w("brat",  listOf(s("br", listOf(0,1)), s("a", listOf(2)),  s("t", listOf(3)))),
            // cr
            w("crab",  listOf(s("cr", listOf(0,1)), s("a", listOf(2)),  s("b", listOf(3)))),
            w("crop",  listOf(s("cr", listOf(0,1)), s("o", listOf(2)),  s("p", listOf(3)))),
            w("cram",  listOf(s("cr", listOf(0,1)), s("a", listOf(2)),  s("m", listOf(3)))),
            // dr
            w("drum",  listOf(s("dr", listOf(0,1)), s("u", listOf(2)),  s("m", listOf(3)))),
            w("drip",  listOf(s("dr", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            w("drop",  listOf(s("dr", listOf(0,1)), s("o", listOf(2)),  s("p", listOf(3)))),
            // fr
            w("frog",  listOf(s("fr", listOf(0,1)), s("o", listOf(2)),  s("g", listOf(3)))),
            w("from",  listOf(s("fr", listOf(0,1)), s("o", listOf(2)),  s("m", listOf(3)))),
            w("fresh", listOf(s("fr", listOf(0,1)), s("e", listOf(2)),  s("sh", listOf(3,4)))),
            // gr
            w("grab",  listOf(s("gr", listOf(0,1)), s("a", listOf(2)),  s("b", listOf(3)))),
            w("grin",  listOf(s("gr", listOf(0,1)), s("i", listOf(2)),  s("n", listOf(3)))),
            w("grip",  listOf(s("gr", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            // pr
            w("prop",  listOf(s("pr", listOf(0,1)), s("o", listOf(2)),  s("p", listOf(3)))),
            w("prim",  listOf(s("pr", listOf(0,1)), s("i", listOf(2)),  s("m", listOf(3)))),
            w("prod",  listOf(s("pr", listOf(0,1)), s("o", listOf(2)),  s("d", listOf(3)))),
            // tr
            w("tree",  listOf(s("tr", listOf(0,1)), s("ee", listOf(2,3)))),
            w("trip",  listOf(s("tr", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            w("trot",  listOf(s("tr", listOf(0,1)), s("o", listOf(2)),  s("t", listOf(3)))),
            // sc
            w("scan",  listOf(s("sc", listOf(0,1)), s("a", listOf(2)),  s("n", listOf(3)))),
            w("scat",  listOf(s("sc", listOf(0,1)), s("a", listOf(2)),  s("t", listOf(3)))),
            w("scam",  listOf(s("sc", listOf(0,1)), s("a", listOf(2)),  s("m", listOf(3)))),
            // sk
            w("skip",  listOf(s("sk", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            w("skin",  listOf(s("sk", listOf(0,1)), s("i", listOf(2)),  s("n", listOf(3)))),
            w("skull", listOf(s("sk", listOf(0,1)), s("u", listOf(2)),  s("ll", listOf(3,4), audio = "sound_l"))),
            // sm
            w("smug",  listOf(s("sm", listOf(0,1)), s("u", listOf(2)),  s("g", listOf(3)))),
            w("smog",  listOf(s("sm", listOf(0,1)), s("o", listOf(2)),  s("g", listOf(3)))),
            w("smash", listOf(s("sm", listOf(0,1)), s("a", listOf(2)),  s("sh", listOf(3,4)))),
            // sn
            w("snap",  listOf(s("sn", listOf(0,1)), s("a", listOf(2)),  s("p", listOf(3)))),
            w("snag",  listOf(s("sn", listOf(0,1)), s("a", listOf(2)),  s("g", listOf(3)))),
            w("snip",  listOf(s("sn", listOf(0,1)), s("i", listOf(2)),  s("p", listOf(3)))),
            // sp
            w("spin",  listOf(s("sp", listOf(0,1)), s("i", listOf(2)),  s("n", listOf(3)))),
            w("spot",  listOf(s("sp", listOf(0,1)), s("o", listOf(2)),  s("t", listOf(3)))),
            w("span",  listOf(s("sp", listOf(0,1)), s("a", listOf(2)),  s("n", listOf(3)))),
            // st
            w("star",  listOf(s("st", listOf(0,1)), s("ar", listOf(2,3)))),
            w("stem",  listOf(s("st", listOf(0,1)), s("e", listOf(2)),  s("m", listOf(3)))),
            w("stop",  listOf(s("st", listOf(0,1)), s("o", listOf(2)),  s("p", listOf(3)))),
            // sw
            w("swim",  listOf(s("sw", listOf(0,1)), s("i", listOf(2)),  s("m", listOf(3)))),
            w("swam",  listOf(s("sw", listOf(0,1)), s("a", listOf(2)),  s("m", listOf(3)))),
            w("swig",  listOf(s("sw", listOf(0,1)), s("i", listOf(2)),  s("g", listOf(3)))),
            // tw
            w("twin",  listOf(s("tw", listOf(0,1)), s("i", listOf(2)),  s("n", listOf(3)))),
            w("twig",  listOf(s("tw", listOf(0,1)), s("i", listOf(2)),  s("g", listOf(3)))),
            w("twist", listOf(s("tw", listOf(0,1)), s("i", listOf(2)),  s("s", listOf(3)), s("t", listOf(4))))
        ) }
    ),

    PhonicsListenLevelKey.endingBlends to PhonicsListenConfig(
        title = "Ending Blends", subtitle = "Level 8 · Ending Blends",
        levelKey = PhonicsListenLevelKey.endingBlends,
        accentColor = Color(0xFF3949AB), shadowColor = Color(0xFF1A237E),
        words = levelWords { listOf(
            // -nd
            w("hand",  listOf(s("h", listOf(0)),  s("a", listOf(1)),  s("nd", listOf(2,3)))),
            w("sand",  listOf(s("s", listOf(0)),  s("a", listOf(1)),  s("nd", listOf(2,3)))),
            w("band",  listOf(s("b", listOf(0)),  s("a", listOf(1)),  s("nd", listOf(2,3)))),
            w("land",  listOf(s("l", listOf(0)),  s("a", listOf(1)),  s("nd", listOf(2,3)))),
            w("wind",  listOf(s("w", listOf(0)),  s("i", listOf(1)),  s("nd", listOf(2,3)))),
            w("bend",  listOf(s("b", listOf(0)),  s("e", listOf(1)),  s("nd", listOf(2,3)))),
            w("kind",  listOf(s("k", listOf(0)),  s("i", listOf(1)),  s("nd", listOf(2,3)))),
            w("mind",  listOf(s("m", listOf(0)),  s("i", listOf(1)),  s("nd", listOf(2,3)))),
            // -nt
            w("tent",  listOf(s("t", listOf(0)),  s("e", listOf(1)),  s("nt", listOf(2,3)))),
            w("dent",  listOf(s("d", listOf(0)),  s("e", listOf(1)),  s("nt", listOf(2,3)))),
            w("mint",  listOf(s("m", listOf(0)),  s("i", listOf(1)),  s("nt", listOf(2,3)))),
            w("hunt",  listOf(s("h", listOf(0)),  s("u", listOf(1)),  s("nt", listOf(2,3)))),
            w("rent",  listOf(s("r", listOf(0)),  s("e", listOf(1)),  s("nt", listOf(2,3)))),
            w("pant",  listOf(s("p", listOf(0)),  s("a", listOf(1)),  s("nt", listOf(2,3)))),
            w("bent",  listOf(s("b", listOf(0)),  s("e", listOf(1)),  s("nt", listOf(2,3)))),
            w("hint",  listOf(s("h", listOf(0)),  s("i", listOf(1)),  s("nt", listOf(2,3)))),
            // -mp
            w("lamp",  listOf(s("l", listOf(0)),  s("a", listOf(1)),  s("mp", listOf(2,3)))),
            w("camp",  listOf(s("c", listOf(0)),  s("a", listOf(1)),  s("mp", listOf(2,3)))),
            w("damp",  listOf(s("d", listOf(0)),  s("a", listOf(1)),  s("mp", listOf(2,3)))),
            w("ramp",  listOf(s("r", listOf(0)),  s("a", listOf(1)),  s("mp", listOf(2,3)))),
            w("jump",  listOf(s("j", listOf(0)),  s("u", listOf(1)),  s("mp", listOf(2,3)))),
            w("bump",  listOf(s("b", listOf(0)),  s("u", listOf(1)),  s("mp", listOf(2,3)))),
            w("pump",  listOf(s("p", listOf(0)),  s("u", listOf(1)),  s("mp", listOf(2,3)))),
            w("dump",  listOf(s("d", listOf(0)),  s("u", listOf(1)),  s("mp", listOf(2,3)))),
            // -lk
            w("milk",  listOf(s("m", listOf(0)),  s("i", listOf(1)),  s("lk", listOf(2,3)))),
            w("silk",  listOf(s("s", listOf(0)),  s("i", listOf(1)),  s("lk", listOf(2,3)))),
            w("bulk",  listOf(s("b", listOf(0)),  s("u", listOf(1)),  s("lk", listOf(2,3)))),
            w("hulk",  listOf(s("h", listOf(0)),  s("u", listOf(1)),  s("lk", listOf(2,3)))),
            w("sulk",  listOf(s("s", listOf(0)),  s("u", listOf(1)),  s("lk", listOf(2,3)))),
            // -lt
            w("belt",  listOf(s("b", listOf(0)),  s("e", listOf(1)),  s("lt", listOf(2,3)))),
            w("melt",  listOf(s("m", listOf(0)),  s("e", listOf(1)),  s("lt", listOf(2,3)))),
            w("salt",  listOf(s("s", listOf(0)),  s("a", listOf(1)),  s("lt", listOf(2,3)))),
            w("bolt",  listOf(s("b", listOf(0)),  s("o", listOf(1)),  s("lt", listOf(2,3)))),
            w("felt",  listOf(s("f", listOf(0)),  s("e", listOf(1)),  s("lt", listOf(2,3)))),
            w("jolt",  listOf(s("j", listOf(0)),  s("o", listOf(1)),  s("lt", listOf(2,3)))),
            w("wilt",  listOf(s("w", listOf(0)),  s("i", listOf(1)),  s("lt", listOf(2,3)))),
            w("tilt",  listOf(s("t", listOf(0)),  s("i", listOf(1)),  s("lt", listOf(2,3)))),
            // -sk
            w("desk",  listOf(s("d", listOf(0)),  s("e", listOf(1)),  s("sk", listOf(2,3)))),
            w("disk",  listOf(s("d", listOf(0)),  s("i", listOf(1)),  s("sk", listOf(2,3)))),
            w("task",  listOf(s("t", listOf(0)),  s("a", listOf(1)),  s("sk", listOf(2,3)))),
            w("dusk",  listOf(s("d", listOf(0)),  s("u", listOf(1)),  s("sk", listOf(2,3)))),
            w("risk",  listOf(s("r", listOf(0)),  s("i", listOf(1)),  s("sk", listOf(2,3)))),
            w("mask",  listOf(s("m", listOf(0)),  s("a", listOf(1)),  s("sk", listOf(2,3)))),
            w("tusk",  listOf(s("t", listOf(0)),  s("u", listOf(1)),  s("sk", listOf(2,3)))),
            w("brisk", listOf(s("b", listOf(0)),  s("r", listOf(1)), s("i", listOf(2)), s("sk", listOf(3,4)))),
            // -ft
            w("left",  listOf(s("l", listOf(0)),  s("e", listOf(1)),  s("ft", listOf(2,3)))),
            w("soft",  listOf(s("s", listOf(0)),  s("o", listOf(1)),  s("ft", listOf(2,3)))),
            w("gift",  listOf(s("g", listOf(0)),  s("i", listOf(1)),  s("ft", listOf(2,3)))),
            w("loft",  listOf(s("l", listOf(0)),  s("o", listOf(1)),  s("ft", listOf(2,3)))),
            w("lift",  listOf(s("l", listOf(0)),  s("i", listOf(1)),  s("ft", listOf(2,3)))),
            w("raft",  listOf(s("r", listOf(0)),  s("a", listOf(1)),  s("ft", listOf(2,3)))),
            w("drift", listOf(s("d", listOf(0)),  s("r", listOf(1)), s("i", listOf(2)), s("ft", listOf(3,4)))),
            w("shift", listOf(s("sh", listOf(0,1)), s("i", listOf(2)), s("ft", listOf(3,4)))),
            // -st
            w("best",  listOf(s("b", listOf(0)),  s("e", listOf(1)),  s("st", listOf(2,3)))),
            w("nest",  listOf(s("n", listOf(0)),  s("e", listOf(1)),  s("st", listOf(2,3)))),
            w("fast",  listOf(s("f", listOf(0)),  s("a", listOf(1)),  s("st", listOf(2,3)))),
            w("list",  listOf(s("l", listOf(0)),  s("i", listOf(1)),  s("st", listOf(2,3)))),
            w("dust",  listOf(s("d", listOf(0)),  s("u", listOf(1)),  s("st", listOf(2,3)))),
            w("rest",  listOf(s("r", listOf(0)),  s("e", listOf(1)),  s("st", listOf(2,3)))),
            w("just",  listOf(s("j", listOf(0)),  s("u", listOf(1)),  s("st", listOf(2,3)))),
            w("last",  listOf(s("l", listOf(0)),  s("a", listOf(1)),  s("st", listOf(2,3)))),
            // ld / lp
            w("cold",  listOf(s("c", listOf(0)),  s("o", listOf(1), audio = "long_o"),  s("ld", listOf(2,3)))),
            w("gold",  listOf(s("g", listOf(0)),  s("o", listOf(1), audio = "long_o"),  s("ld", listOf(2,3)))),
            w("help",  listOf(s("h", listOf(0)),  s("e", listOf(1)),  s("lp", listOf(2,3)))),
            w("gulp",  listOf(s("g", listOf(0)),  s("u", listOf(1)),  s("lp", listOf(2,3))))
        ) }
    ),

    PhonicsListenLevelKey.digraphs to PhonicsListenConfig(
        title = "Digraphs", subtitle = "ch · sh · th · wh · ph · qu",
        levelKey = PhonicsListenLevelKey.digraphs,
        accentColor = Color(0xFFE65100), shadowColor = Color(0xFFBF360C),
        words = levelWords { listOf(
            // ch words
            w("chip",    listOf(s("ch", listOf(0,1)), s("i", listOf(2)),     s("p", listOf(3)))),
            w("chop",    listOf(s("ch", listOf(0,1)), s("o", listOf(2)),     s("p", listOf(3)))),
            w("chat",    listOf(s("ch", listOf(0,1)), s("a", listOf(2)),     s("t", listOf(3)))),
            w("chin",    listOf(s("ch", listOf(0,1)), s("i", listOf(2)),     s("n", listOf(3)))),
            w("check",   listOf(s("ch", listOf(0,1)), s("e", listOf(2)),     s("ck", listOf(3,4)))),
            w("chest",   listOf(s("ch", listOf(0,1)), s("e", listOf(2)),     s("s", listOf(3)), s("t", listOf(4)))),
            w("chick",   listOf(s("ch", listOf(0,1)), s("i", listOf(2)),     s("ck", listOf(3,4)))),
            w("chain",   listOf(s("ch", listOf(0,1)), s("ai", listOf(2,3)),  s("n", listOf(4)))),
            // sh words
            w("ship",    listOf(s("sh", listOf(0,1)), s("i", listOf(2)),     s("p", listOf(3)))),
            w("shop",    listOf(s("sh", listOf(0,1)), s("o", listOf(2)),     s("p", listOf(3)))),
            w("shed",    listOf(s("sh", listOf(0,1)), s("e", listOf(2)),     s("d", listOf(3)))),
            w("shell",   listOf(s("sh", listOf(0,1)), s("e", listOf(2)),     s("ll", listOf(3,4), audio = "sound_l"))),
            w("shift",   listOf(s("sh", listOf(0,1)), s("i", listOf(2)),     s("f", listOf(3)), s("t", listOf(4)))),
            w("shark",   listOf(s("sh", listOf(0,1)), s("ar", listOf(2,3)),  s("k", listOf(4)))),
            w("sheep",   listOf(s("sh", listOf(0,1)), s("ee", listOf(2,3)),  s("p", listOf(4)))),
            w("shoot",   listOf(s("sh", listOf(0,1)), s("oo", listOf(2,3)),  s("t", listOf(4)))),
            // th words
            w("thin",    listOf(s("th", listOf(0,1)), s("i", listOf(2)),     s("n", listOf(3)))),
            w("that",    listOf(s("th", listOf(0,1), audio = "th2"), s("a", listOf(2)),     s("t", listOf(3)))),
            w("them",    listOf(s("th", listOf(0,1), audio = "th2"), s("e", listOf(2)),     s("m", listOf(3)))),
            w("this",    listOf(s("th", listOf(0,1), audio = "th2"), s("i", listOf(2)),     s("s", listOf(3)))),
            w("thick",   listOf(s("th", listOf(0,1)), s("i", listOf(2)),     s("ck", listOf(3,4)))),
            w("three",   listOf(s("th", listOf(0,1)), s("r", listOf(2)),     s("ee", listOf(3,4)))),
            w("thumb",   listOf(s("th", listOf(0,1)), s("u", listOf(2)),     s("m", listOf(3)), s("b", listOf(4), audio = ""))),
            w("think",   listOf(s("th", listOf(0,1)), s("i", listOf(2)),     s("n", listOf(3)), s("k", listOf(4)))),
            // wh words
            w("whip",    listOf(s("wh", listOf(0,1)), s("i", listOf(2)),     s("p", listOf(3)))),
            w("when",    listOf(s("wh", listOf(0,1)), s("e", listOf(2)),     s("n", listOf(3)))),
            w("what",    listOf(s("wh", listOf(0,1)), s("a", listOf(2)),     s("t", listOf(3)))),
            w("wheel",   listOf(s("wh", listOf(0,1)), s("ee", listOf(2,3)),  s("l", listOf(4)))),
            w("wheat",   listOf(s("wh", listOf(0,1)), s("ea", listOf(2,3)),  s("t", listOf(4)))),
            w("whale",   listOf(s("wh", listOf(0,1)), s("a", listOf(2)),     s("l", listOf(3)), s("e", listOf(4)))),
            w("while",   listOf(s("wh", listOf(0,1)), s("i", listOf(2)),     s("l", listOf(3)), s("e", listOf(4)))),
            w("which",   listOf(s("wh", listOf(0,1)), s("i", listOf(2)),     s("ch", listOf(3,4)))),
            // ph words
            w("phone",   listOf(s("ph", listOf(0,1)), s("o", listOf(2), audio = "long_o"),     s("n", listOf(3)), s("e", listOf(4), audio = ""))),
            w("photo",   listOf(s("ph", listOf(0,1)), s("o", listOf(2), audio = "long_o"),     s("t", listOf(3)), s("o", listOf(4), audio = "long_o"))),
            w("phrase",  listOf(s("ph", listOf(0,1)), s("r", listOf(2)),     s("a", listOf(3), audio = "long_a"), s("s", listOf(4)), s("e", listOf(5), audio = ""))),
            w("phew",    listOf(s("ph", listOf(0,1)), s("ew", listOf(2,3)))),
            // qu words
            w("queen",   listOf(s("qu", listOf(0,1)), s("ee", listOf(2,3)),  s("n", listOf(4)))),
            w("quiz",    listOf(s("qu", listOf(0,1)), s("i", listOf(2)),     s("z", listOf(3)))),
            w("quilt",   listOf(s("qu", listOf(0,1)), s("i", listOf(2)),     s("l", listOf(3)), s("t", listOf(4)))),
            w("quick",   listOf(s("qu", listOf(0,1)), s("i", listOf(2)),     s("ck", listOf(3,4)))),
            w("quest",   listOf(s("qu", listOf(0,1)), s("e", listOf(2)),     s("s", listOf(3)), s("t", listOf(4)))),
            w("quack",   listOf(s("qu", listOf(0,1)), s("a", listOf(2)),     s("ck", listOf(3,4))))
        ) }
    ),

    PhonicsListenLevelKey.specialEndings to PhonicsListenConfig(
        title = "Special Endings", subtitle = "-tch · -dge · -nk",
        levelKey = PhonicsListenLevelKey.specialEndings,
        accentColor = Color(0xFF558B2F), shadowColor = Color(0xFF33691E),
        words = levelWords { listOf(
            // -tch words: consonant + vowel + tch
            w("catch",  listOf(s("c", listOf(0)),    s("a", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("match",  listOf(s("m", listOf(0)),    s("a", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("patch",  listOf(s("p", listOf(0)),    s("a", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("hatch",  listOf(s("h", listOf(0)),    s("a", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("batch",  listOf(s("b", listOf(0)),    s("a", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("fetch",  listOf(s("f", listOf(0)),    s("e", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("witch",  listOf(s("w", listOf(0)),    s("i", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("ditch",  listOf(s("d", listOf(0)),    s("i", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("notch",  listOf(s("n", listOf(0)),    s("o", listOf(1)),   s("tch", listOf(2,3,4)))),
            w("watch",  listOf(s("w", listOf(0)),    s("a", listOf(1)),   s("tch", listOf(2,3,4)))),
            // -dge words: consonant(s) + vowel + dge
            w("badge",  listOf(s("b", listOf(0)),    s("a", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("edge",   listOf(s("e", listOf(0)),    s("dge", listOf(1,2,3)))),
            w("hedge",  listOf(s("h", listOf(0)),    s("e", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("wedge",  listOf(s("w", listOf(0)),    s("e", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("bridge", listOf(s("b", listOf(0)),   s("r", listOf(1)),   s("i", listOf(2)),   s("dge", listOf(3,4,5)))),
            w("ridge",  listOf(s("r", listOf(0)),    s("i", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("lodge",  listOf(s("l", listOf(0)),    s("o", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("dodge",  listOf(s("d", listOf(0)),    s("o", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("judge",  listOf(s("j", listOf(0)),    s("u", listOf(1)),   s("dge", listOf(2,3,4)))),
            w("fudge",  listOf(s("f", listOf(0)),    s("u", listOf(1)),   s("dge", listOf(2,3,4)))),
            // -nk words: consonant + vowel + nk
            w("sink",   listOf(s("s", listOf(0)),    s("i", listOf(1)),   s("nk", listOf(2,3)))),
            w("link",   listOf(s("l", listOf(0)),    s("i", listOf(1)),   s("nk", listOf(2,3)))),
            w("pink",   listOf(s("p", listOf(0)),    s("i", listOf(1)),   s("nk", listOf(2,3)))),
            w("wink",   listOf(s("w", listOf(0)),    s("i", listOf(1)),   s("nk", listOf(2,3)))),
            w("bank",   listOf(s("b", listOf(0)),    s("a", listOf(1)),   s("nk", listOf(2,3)))),
            w("rank",   listOf(s("r", listOf(0)),    s("a", listOf(1)),   s("nk", listOf(2,3)))),
            w("tank",   listOf(s("t", listOf(0)),    s("a", listOf(1)),   s("nk", listOf(2,3)))),
            w("honk",   listOf(s("h", listOf(0)),    s("o", listOf(1)),   s("nk", listOf(2,3)))),
            w("bunk",   listOf(s("b", listOf(0)),    s("u", listOf(1)),   s("nk", listOf(2,3)))),
            w("dunk",   listOf(s("d", listOf(0)),    s("u", listOf(1)),   s("nk", listOf(2,3))))
        ) }
    ),

    PhonicsListenLevelKey.magicE to PhonicsListenConfig(
        title = "Magic E", subtitle = "a-e · i-e · o-e · u-e",
        levelKey = PhonicsListenLevelKey.magicE,
        accentColor = Color(0xFF880E4F), shadowColor = Color(0xFF4A148C),
        words = levelWords { listOf(
            // a-e
            w("cape",  listOf(s("c", listOf(0)),   s("a_e", listOf(1,3)), s("p", listOf(2)))),
            w("hate",  listOf(s("h", listOf(0)),   s("a_e", listOf(1,3)), s("t", listOf(2)))),
            w("made",  listOf(s("m", listOf(0)),   s("a_e", listOf(1,3)), s("d", listOf(2)))),
            w("tape",  listOf(s("t", listOf(0)),   s("a_e", listOf(1,3)), s("p", listOf(2)))),
            w("mane",  listOf(s("m", listOf(0)),   s("a_e", listOf(1,3)), s("n", listOf(2)))),
            w("cane",  listOf(s("c", listOf(0)),   s("a_e", listOf(1,3)), s("n", listOf(2)))),
            // i-e
            w("bite",  listOf(s("b", listOf(0)),   s("i_e", listOf(1,3)), s("t", listOf(2)))),
            w("hide",  listOf(s("h", listOf(0)),   s("i_e", listOf(1,3)), s("d", listOf(2)))),
            w("dime",  listOf(s("d", listOf(0)),   s("i_e", listOf(1,3)), s("m", listOf(2)))),
            w("pine",  listOf(s("p", listOf(0)),   s("i_e", listOf(1,3)), s("n", listOf(2)))),
            w("kite",  listOf(s("k", listOf(0)),   s("i_e", listOf(1,3)), s("t", listOf(2)))),
            w("fine",  listOf(s("f", listOf(0)),   s("i_e", listOf(1,3)), s("n", listOf(2)))),
            // o-e
            w("hope",  listOf(s("h", listOf(0)),   s("o_e", listOf(1,3)), s("p", listOf(2)))),
            w("note",  listOf(s("n", listOf(0)),   s("o_e", listOf(1,3)), s("t", listOf(2)))),
            w("code",  listOf(s("c", listOf(0)),   s("o_e", listOf(1,3)), s("d", listOf(2)))),
            w("robe",  listOf(s("r", listOf(0)),   s("o_e", listOf(1,3)), s("b", listOf(2)))),
            w("cone",  listOf(s("c", listOf(0)),   s("o_e", listOf(1,3)), s("n", listOf(2)))),
            w("tone",  listOf(s("t", listOf(0)),   s("o_e", listOf(1,3)), s("n", listOf(2)))),
            // u-e
            w("cube",  listOf(s("c", listOf(0)),   s("u_e", listOf(1,3)), s("b", listOf(2)))),
            w("cute",  listOf(s("c", listOf(0)),   s("u_e", listOf(1,3)), s("t", listOf(2)))),
            w("tube",  listOf(s("t", listOf(0)),   s("u_e", listOf(1,3)), s("b", listOf(2)))),
            w("dune",  listOf(s("d", listOf(0)),   s("u_e", listOf(1,3)), s("n", listOf(2)))),
            w("tune",  listOf(s("t", listOf(0)),   s("u_e", listOf(1,3)), s("n", listOf(2)))),
            // e_e — rarest magic-e (e_e segment maps to ee.mp3, same /ē/ sound)
            w("Pete",  listOf(s("P", listOf(0)),   s("e_e", listOf(1,3)), s("t", listOf(2)))),
            w("theme", listOf(s("th", listOf(0,1)), s("e_e", listOf(2,4)), s("m", listOf(3))))
        ) }
    ),

    PhonicsListenLevelKey.diphthongs to PhonicsListenConfig(
        title = "Diphthongs", subtitle = "oi/oy · ou/ow · au/aw",
        levelKey = PhonicsListenLevelKey.diphthongs,
        accentColor = Color(0xFFE65100), shadowColor = Color(0xFFBF360C),
        words = levelWords { listOf(
            // /ɔɪ/ — oi
            w("coin",  listOf(s("c",  listOf(0)),    s("oi", listOf(1,2)), s("n",  listOf(3)))),
            w("oil",   listOf(s("oi", listOf(0,1)),  s("l",  listOf(2)))),
            w("foil",  listOf(s("f",  listOf(0)),    s("oi", listOf(1,2)), s("l",  listOf(3)))),
            w("join",  listOf(s("j",  listOf(0)),    s("oi", listOf(1,2)), s("n",  listOf(3)))),
            w("soil",  listOf(s("s",  listOf(0)),    s("oi", listOf(1,2)), s("l",  listOf(3)))),
            // /ɔɪ/ — oy
            w("toy",   listOf(s("t",  listOf(0)),    s("oy", listOf(1,2)))),
            w("boy",   listOf(s("b",  listOf(0)),    s("oy", listOf(1,2)))),
            w("joy",   listOf(s("j",  listOf(0)),    s("oy", listOf(1,2)))),
            w("soy",   listOf(s("s",  listOf(0)),    s("oy", listOf(1,2)))),
            // /aʊ/ — ou
            w("out",   listOf(s("ou", listOf(0,1)),  s("t",  listOf(2)))),
            w("loud",  listOf(s("l",  listOf(0)),    s("ou", listOf(1,2)), s("d",  listOf(3)))),
            w("cloud", listOf(s("c",  listOf(0)),    s("l",  listOf(1)),   s("ou", listOf(2,3)), s("d", listOf(4)))),
            w("found", listOf(s("f",  listOf(0)),    s("ou", listOf(1,2)), s("n",  listOf(3)),   s("d", listOf(4)))),
            w("mouth", listOf(s("m",  listOf(0)),    s("ou", listOf(1,2)), s("th", listOf(3,4)))),
            // /aʊ/ — ow
            w("cow",   listOf(s("c",  listOf(0)),    s("ow", listOf(1,2), audio = "ow2"))),
            w("now",   listOf(s("n",  listOf(0)),    s("ow", listOf(1,2), audio = "ow2"))),
            w("down",  listOf(s("d",  listOf(0)),    s("ow", listOf(1,2), audio = "ow2"), s("n",  listOf(3)))),
            w("town",  listOf(s("t",  listOf(0)),    s("ow", listOf(1,2), audio = "ow2"), s("n",  listOf(3)))),
            w("brown", listOf(s("b",  listOf(0)),    s("r",  listOf(1)),   s("ow", listOf(2,3), audio = "ow2"), s("n", listOf(4)))),
            // /ɔː/ — au
            w("haul",  listOf(s("h",  listOf(0)),    s("au", listOf(1,2)), s("l",  listOf(3)))),
            w("cause", listOf(s("c",  listOf(0)),    s("au", listOf(1,2)), s("s",  listOf(3)), s("e", listOf(4), audio = ""))),
            w("pause", listOf(s("p",  listOf(0)),    s("au", listOf(1,2)), s("s",  listOf(3)), s("e", listOf(4), audio = ""))),
            // /ɔː/ — aw
            w("saw",   listOf(s("s",  listOf(0)),    s("aw", listOf(1,2)))),
            w("paw",   listOf(s("p",  listOf(0)),    s("aw", listOf(1,2)))),
            w("jaw",   listOf(s("j",  listOf(0)),    s("aw", listOf(1,2)))),
            w("draw",  listOf(s("d",  listOf(0)),    s("r",  listOf(1)),   s("aw", listOf(2,3)))),
            w("yawn",  listOf(s("y",  listOf(0)),    s("aw", listOf(1,2)), s("n",  listOf(3))))
        ) }
    ),

    PhonicsListenLevelKey.rControlled to PhonicsListenConfig(
        title = "R-Controlled Vowels", subtitle = "ar · or · er · ir · ur",
        levelKey = PhonicsListenLevelKey.rControlled,
        accentColor = Color(0xFF2E7D32), shadowColor = Color(0xFF1B5E20),
        words = levelWords { listOf(
            // ar
            w("car",   listOf(s("c",  listOf(0)),    s("ar", listOf(1,2)))),
            w("star",  listOf(s("s",  listOf(0)),    s("t",  listOf(1)),   s("ar", listOf(2,3)))),
            w("farm",  listOf(s("f",  listOf(0)),    s("ar", listOf(1,2)), s("m",  listOf(3)))),
            w("bark",  listOf(s("b",  listOf(0)),    s("ar", listOf(1,2)), s("k",  listOf(3)))),
            w("dark",  listOf(s("d",  listOf(0)),    s("ar", listOf(1,2)), s("k",  listOf(3)))),
            // or
            w("for",   listOf(s("f",  listOf(0)),    s("or", listOf(1,2)))),
            w("fork",  listOf(s("f",  listOf(0)),    s("or", listOf(1,2)), s("k",  listOf(3)))),
            w("corn",  listOf(s("c",  listOf(0)),    s("or", listOf(1,2)), s("n",  listOf(3)))),
            w("horn",  listOf(s("h",  listOf(0)),    s("or", listOf(1,2)), s("n",  listOf(3)))),
            w("short", listOf(s("sh", listOf(0,1)),  s("or", listOf(2,3)), s("t",  listOf(4)))),
            // er
            w("her",   listOf(s("h",  listOf(0)),    s("er", listOf(1,2)))),
            w("fern",  listOf(s("f",  listOf(0)),    s("er", listOf(1,2)), s("n",  listOf(3)))),
            w("verb",  listOf(s("v",  listOf(0)),    s("er", listOf(1,2)), s("b",  listOf(3)))),
            w("herd",  listOf(s("h",  listOf(0)),    s("er", listOf(1,2)), s("d",  listOf(3)))),
            // ir
            w("bird",  listOf(s("b",  listOf(0)),    s("ir", listOf(1,2)), s("d",  listOf(3)))),
            w("girl",  listOf(s("g",  listOf(0)),    s("ir", listOf(1,2)), s("l",  listOf(3)))),
            w("first", listOf(s("f",  listOf(0)),    s("ir", listOf(1,2)), s("s",  listOf(3)), s("t", listOf(4)))),
            w("dirt",  listOf(s("d",  listOf(0)),    s("ir", listOf(1,2)), s("t",  listOf(3)))),
            // ur
            w("burn",  listOf(s("b",  listOf(0)),    s("ur", listOf(1,2)), s("n",  listOf(3)))),
            w("turn",  listOf(s("t",  listOf(0)),    s("ur", listOf(1,2)), s("n",  listOf(3)))),
            w("curl",  listOf(s("c",  listOf(0)),    s("ur", listOf(1,2)), s("l",  listOf(3)))),
            w("hurt",  listOf(s("h",  listOf(0)),    s("ur", listOf(1,2)), s("t",  listOf(3)))),
            // W bends the vowel: war ar=/or/ · wor or=/er/
            w("warm",  listOf(s("w",  listOf(0)),    s("ar", listOf(1,2), audio = "or"), s("m", listOf(3)))),
            w("word",  listOf(s("w",  listOf(0)),    s("or", listOf(1,2), audio = "er"), s("d", listOf(3)))),
            w("work",  listOf(s("w",  listOf(0)),    s("or", listOf(1,2), audio = "er"), s("k", listOf(3))))
        ) }
    ),

    // ── L16 · igh & gh Patterns ───────────────────────────────────────────────
    PhonicsListenLevelKey.ighGh to PhonicsListenConfig(
        title = "igh & gh", subtitle = "igh · silent gh · gh=/f/",
        levelKey = PhonicsListenLevelKey.ighGh,
        accentColor = Color(0xFF311B92), shadowColor = Color(0xFF1A237E),
        words = levelWords { listOf(
            // igh = /aɪ/
            w("night",  listOf(s("n",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("light",  listOf(s("l",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("high",   listOf(s("h",  listOf(0)),    s("igh", listOf(1,2,3)))),
            w("tight",  listOf(s("t",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("right",  listOf(s("r",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("sight",  listOf(s("s",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("might",  listOf(s("m",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("fight",  listOf(s("f",  listOf(0)),    s("igh", listOf(1,2,3)), s("t",  listOf(4)))),
            w("bright", listOf(s("b",  listOf(0)),    s("r",   listOf(1)),    s("igh", listOf(2,3,4)), s("t", listOf(5)))),
            w("flight", listOf(s("f",  listOf(0)),    s("l",   listOf(1)),    s("igh", listOf(2,3,4)), s("t", listOf(5)))),
            w("sigh",   listOf(s("s",  listOf(0)),    s("igh", listOf(1,2,3)))),
            // silent gh — though/dough "ou"=/oʊ/ (new ou2); thought/bought "ou"=/ɔː/ (reuse au)
            w("though",  listOf(s("th", listOf(0,1), audio = "th2"), s("ou", listOf(2,3), audio = "ou2"), s("gh", listOf(4,5), audio = ""))),
            w("thought", listOf(s("th", listOf(0,1), audio = "th2"), s("ou", listOf(2,3), audio = "au"),  s("gh", listOf(4,5), audio = ""), s("t", listOf(6)))),
            w("bought",  listOf(s("b",  listOf(0)),   s("ou", listOf(1,2), audio = "au"),  s("gh", listOf(3,4), audio = ""), s("t", listOf(5)))),
            w("caught",  listOf(s("c",  listOf(0)),   s("au", listOf(1,2)),                s("gh", listOf(3,4), audio = ""), s("t", listOf(5)))),
            w("taught",  listOf(s("t",  listOf(0)),   s("au", listOf(1,2)),                s("gh", listOf(3,4), audio = ""), s("t", listOf(5)))),
            w("dough",   listOf(s("d",  listOf(0)),   s("ou", listOf(1,2), audio = "ou2"), s("gh", listOf(3,4), audio = ""))),
            // eigh = /ā/ (→ long_a)
            w("eight",  listOf(s("eigh", listOf(0,1,2,3), audio = "long_a"), s("t", listOf(4)))),
            w("weigh",  listOf(s("w", listOf(0)), s("eigh", listOf(1,2,3,4), audio = "long_a"))),
            w("weight", listOf(s("w", listOf(0)), s("eigh", listOf(1,2,3,4), audio = "long_a"), s("t", listOf(5)))),
            // gh = /f/ (reuse sound_f) — enough/rough/tough/cough "ou" vary; laugh's "au"=/æ/ ≠ caught's /ɔː/
            w("enough", listOf(s("e", listOf(0)), s("n", listOf(1)), s("ou", listOf(2,3), audio = "ou3"),      s("gh", listOf(4,5), audio = "sound_f"))),
            w("laugh",  listOf(s("l", listOf(0)), s("au", listOf(1,2), audio = "sound_a"),                     s("gh", listOf(3,4), audio = "sound_f"))),
            w("cough",  listOf(s("c", listOf(0)), s("ou", listOf(1,2), audio = "au"),                          s("gh", listOf(3,4), audio = "sound_f"))),
            w("rough",  listOf(s("r", listOf(0)), s("ou", listOf(1,2), audio = "ou3"),                         s("gh", listOf(3,4), audio = "sound_f"))),
            w("tough",  listOf(s("t", listOf(0)), s("ou", listOf(1,2), audio = "ou3"),                         s("gh", listOf(3,4), audio = "sound_f")))
        ) }
    ),

    // ── L17: Y as a Vowel ────────────────────────────────────────────────────
    PhonicsListenLevelKey.yAsVowel to PhonicsListenConfig(
        title = "Y as a Vowel", subtitle = "/ī/ end · /ē/ multi · /ī/ middle",
        levelKey = PhonicsListenLevelKey.yAsVowel,
        accentColor = Color(0xFF0097A7), shadowColor = Color(0xFF006064),
        words = levelWords { listOf(
            // Y = /ī/ — 1-syllable (individual consonants + y)
            w("fly",   listOf(s("f", listOf(0)),  s("l", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("sky",   listOf(s("s", listOf(0)),  s("k", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("cry",   listOf(s("c", listOf(0)),  s("r", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("dry",   listOf(s("d", listOf(0)),  s("r", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("spy",   listOf(s("s", listOf(0)),  s("p", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("fry",   listOf(s("f", listOf(0)),  s("r", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("my",    listOf(s("m", listOf(0)),  s("y", listOf(1), audio = "long_i"))),
            w("by",    listOf(s("b", listOf(0)),  s("y", listOf(1), audio = "long_i"))),
            w("try",   listOf(s("t", listOf(0)),  s("r", listOf(1)),  s("y", listOf(2), audio = "long_i"))),
            w("why",   listOf(s("wh", listOf(0,1)), s("y", listOf(2), audio = "long_i"))),
            // Y = /ē/ — multi-syllable (individual + y)
            w("happy",  listOf(s("h", listOf(0)),  s("a", listOf(1)),  s("pp", listOf(2,3), audio = "sound_p"),  s("y", listOf(4), audio = "long_e"))),
            w("baby",   listOf(s("b", listOf(0)),  s("a", listOf(1), audio = "long_a"),  s("b", listOf(2)),  s("y", listOf(3), audio = "long_e"))),
            w("funny",  listOf(s("f", listOf(0)),  s("u", listOf(1)),  s("nn", listOf(2,3), audio = "sound_n"),  s("y", listOf(4), audio = "long_e"))),
            w("candy",  listOf(s("c", listOf(0)),  s("a", listOf(1)),  s("n", listOf(2)),  s("d", listOf(3)),  s("y", listOf(4), audio = "long_e"))),
            w("puppy",  listOf(s("p", listOf(0)),  s("u", listOf(1)),  s("pp", listOf(2,3), audio = "sound_p"),  s("y", listOf(4), audio = "long_e"))),
            w("sunny",  listOf(s("s", listOf(0)),  s("u", listOf(1)),  s("nn", listOf(2,3), audio = "sound_n"),  s("y", listOf(4), audio = "long_e"))),
            w("windy",  listOf(s("w", listOf(0)),  s("i", listOf(1)),  s("n", listOf(2)),  s("d", listOf(3)),  s("y", listOf(4), audio = "long_e"))),
            w("tiny",   listOf(s("t", listOf(0)),  s("i", listOf(1), audio = "long_i"),  s("n", listOf(2)),  s("y", listOf(3), audio = "long_e"))),
            // Y in middle = /ĭ/ (reuse existing short-i letter sound)
            w("gym",    listOf(s("g", listOf(0)),  s("y", listOf(1), audio = "sound_i"),  s("m", listOf(2)))),
            w("myth",   listOf(s("m", listOf(0)),  s("y", listOf(1), audio = "sound_i"),  s("th", listOf(2,3))))
        ) }
    ),

    // ── L18: 3-Letter Blends ─────────────────────────────────────────────────
    PhonicsListenLevelKey.threeLetterBlends to PhonicsListenConfig(
        title = "3-Letter Blends", subtitle = "str · spl · spr · thr · scr",
        levelKey = PhonicsListenLevelKey.threeLetterBlends,
        accentColor = Color(0xFFF9A825), shadowColor = Color(0xFFF57F17),
        words = levelWords { listOf(
            // str
            w("strong",  listOf(s("str", listOf(0,1,2)), s("o", listOf(3)),  s("ng", listOf(4,5)))),
            w("street",  listOf(s("str", listOf(0,1,2)), s("ee", listOf(3,4)), s("t", listOf(5)))),
            w("string",  listOf(s("str", listOf(0,1,2)), s("i", listOf(3)),  s("ng", listOf(4,5)))),
            w("strip",   listOf(s("str", listOf(0,1,2)), s("i", listOf(3)),  s("p", listOf(4)))),
            // spl
            w("splash",  listOf(s("spl", listOf(0,1,2)), s("a", listOf(3)),  s("sh", listOf(4,5)))),
            w("split",   listOf(s("spl", listOf(0,1,2)), s("i", listOf(3)),  s("t", listOf(4)))),
            w("splat",   listOf(s("spl", listOf(0,1,2)), s("a", listOf(3)),  s("t", listOf(4)))),
            // spr
            w("spring",  listOf(s("spr", listOf(0,1,2)), s("i", listOf(3)),  s("ng", listOf(4,5)))),
            w("spray",   listOf(s("spr", listOf(0,1,2)), s("ay", listOf(3,4)))),
            w("sprout",  listOf(s("spr", listOf(0,1,2)), s("ou", listOf(3,4)), s("t", listOf(5)))),
            // thr
            w("three",   listOf(s("thr", listOf(0,1,2)), s("ee", listOf(3,4)))),
            w("throw",   listOf(s("thr", listOf(0,1,2)), s("ow", listOf(3,4)))),
            w("thread",  listOf(s("thr", listOf(0,1,2)), s("ea", listOf(3,4)), s("d", listOf(5)))),
            // scr
            w("scream",  listOf(s("scr", listOf(0,1,2)), s("ea", listOf(3,4)), s("m", listOf(5)))),
            w("scratch", listOf(s("scr", listOf(0,1,2)), s("a", listOf(3)),  s("tch", listOf(4,5,6)))),
            w("screen",  listOf(s("scr", listOf(0,1,2)), s("ee", listOf(3,4)), s("n", listOf(5)))),
            // squ / shr
            w("squeeze", listOf(s("squ", listOf(0,1,2)), s("ee", listOf(3,4)), s("z", listOf(5)), s("e", listOf(6), audio = ""))),
            w("squeak",  listOf(s("squ", listOf(0,1,2)), s("ea", listOf(3,4)), s("k", listOf(5)))),
            w("shrimp",  listOf(s("shr", listOf(0,1,2)), s("i", listOf(3)),  s("m", listOf(4)), s("p", listOf(5)))),
            w("shrub",   listOf(s("shr", listOf(0,1,2)), s("u", listOf(3)),  s("b", listOf(4))))
        ) }
    ),

    // ── L19: Soft C & Soft G ─────────────────────────────────────────────────
    PhonicsListenLevelKey.softCSoftG to PhonicsListenConfig(
        title = "Soft C & Soft G", subtitle = "/s/ · /k/ · /j/ · /g/",
        levelKey = PhonicsListenLevelKey.softCSoftG,
        accentColor = Color(0xFFBF360C), shadowColor = Color(0xFF7F0000),
        words = levelWords { listOf(
            // Soft C = /s/ (reuse existing sound_s)
            w("city",   listOf(s("c", listOf(0), audio = "sound_s"),  s("i", listOf(1)),  s("t", listOf(2)),  s("y", listOf(3), audio = "long_e"))),
            w("cent",   listOf(s("c", listOf(0), audio = "sound_s"),  s("e", listOf(1)),  s("n", listOf(2)),  s("t", listOf(3)))),
            w("cycle",  listOf(s("c", listOf(0), audio = "sound_s"),  s("y", listOf(1), audio = "long_i"),  s("c", listOf(2)),  s("l", listOf(3)),  s("e", listOf(4), audio = ""))),
            w("circle", listOf(s("c", listOf(0), audio = "sound_s"),  s("ir", listOf(1,2)), s("c", listOf(3)),  s("l", listOf(4)),  s("e", listOf(5), audio = ""))),
            w("ice",    listOf(s("i", listOf(0), audio = "long_i"),  s("c", listOf(1), audio = "sound_s"),  s("e", listOf(2), audio = ""))),
            w("nice",   listOf(s("n", listOf(0)),  s("i", listOf(1), audio = "long_i"),  s("c", listOf(2), audio = "sound_s"),  s("e", listOf(3), audio = ""))),
            w("mice",   listOf(s("m", listOf(0)),  s("i", listOf(1), audio = "long_i"),  s("c", listOf(2), audio = "sound_s"),  s("e", listOf(3), audio = ""))),
            w("face",   listOf(s("f", listOf(0)),  s("a", listOf(1), audio = "long_a"),  s("c", listOf(2), audio = "sound_s"),  s("e", listOf(3), audio = ""))),
            // Soft G = /j/ (reuse existing sound_j)
            w("gem",    listOf(s("g", listOf(0), audio = "sound_j"),  s("e", listOf(1)),  s("m", listOf(2)))),
            w("giraffe", listOf(s("g", listOf(0), audio = "sound_j"),  s("ir", listOf(1,2)), s("a", listOf(3)),  s("ff", listOf(4,5), audio = "sound_f"),  s("e", listOf(6), audio = ""))),
            w("giant",  listOf(s("g", listOf(0), audio = "sound_j"),  s("i", listOf(1), audio = "long_i"),  s("a", listOf(2)),  s("n", listOf(3)),  s("t", listOf(4)))),
            w("ginger", listOf(s("g", listOf(0), audio = "sound_j"),  s("i", listOf(1)),  s("ng", listOf(2,3)), s("er", listOf(4,5)))),
            w("gentle", listOf(s("g", listOf(0), audio = "sound_j"),  s("e", listOf(1)),  s("n", listOf(2)),  s("t", listOf(3)),  s("l", listOf(4)),  s("e", listOf(5), audio = ""))),
            w("cage",   listOf(s("c", listOf(0)),  s("a", listOf(1), audio = "long_a"),  s("g", listOf(2), audio = "sound_j"),  s("e", listOf(3), audio = ""))),
            w("age",    listOf(s("a", listOf(0), audio = "long_a"),  s("g", listOf(1), audio = "sound_j"),  s("e", listOf(2), audio = ""))),
            w("page",   listOf(s("p", listOf(0)),  s("a", listOf(1), audio = "long_a"),  s("g", listOf(2), audio = "sound_j"),  s("e", listOf(3), audio = "")))
        ) }
    ),

    // ── L20: Silent Letters ───────────────────────────────────────────────────
    PhonicsListenLevelKey.silentLetters to PhonicsListenConfig(
        title = "Silent Letters", subtitle = "kn · wr · mb · gn",
        levelKey = PhonicsListenLevelKey.silentLetters,
        accentColor = Color(0xFF455A64), shadowColor = Color(0xFF263238),
        words = levelWords { listOf(
            // kn — k silent
            w("knife",  listOf(s("kn", listOf(0,1)), s("i", listOf(2), audio = "long_i"),  s("f", listOf(3)),  s("e", listOf(4), audio = ""))),
            w("know",   listOf(s("kn", listOf(0,1)), s("ow", listOf(2,3)))),
            w("kneel",  listOf(s("kn", listOf(0,1)), s("ee", listOf(2,3)), s("l", listOf(4)))),
            w("knee",   listOf(s("kn", listOf(0,1)), s("ee", listOf(2,3)))),
            w("knock",  listOf(s("kn", listOf(0,1)), s("o", listOf(2)),  s("ck", listOf(3,4)))),
            // wr — w silent
            w("write",  listOf(s("wr", listOf(0,1)), s("i", listOf(2), audio = "long_i"),  s("t", listOf(3)),  s("e", listOf(4), audio = ""))),
            w("wrist",  listOf(s("wr", listOf(0,1)), s("i", listOf(2)),  s("s", listOf(3)),  s("t", listOf(4)))),
            w("wrong",  listOf(s("wr", listOf(0,1)), s("o", listOf(2)),  s("ng", listOf(3,4)))),
            w("wrap",   listOf(s("wr", listOf(0,1)), s("a", listOf(2)),  s("p", listOf(3)))),
            w("wrote",  listOf(s("wr", listOf(0,1)), s("o", listOf(2), audio = "long_o"),  s("t", listOf(3)),  s("e", listOf(4), audio = ""))),
            // mb — b silent
            w("lamb",   listOf(s("l", listOf(0)),  s("a", listOf(1)),  s("mb", listOf(2,3)))),
            w("climb",  listOf(s("c", listOf(0)),  s("l", listOf(1)),  s("i", listOf(2), audio = "long_i"),  s("mb", listOf(3,4)))),
            w("thumb",  listOf(s("th", listOf(0,1)), s("u", listOf(2)),  s("mb", listOf(3,4)))),
            w("numb",   listOf(s("n", listOf(0)),  s("u", listOf(1)),  s("mb", listOf(2,3)))),
            w("comb",   listOf(s("c", listOf(0)),  s("o", listOf(1), audio = "long_o"),  s("mb", listOf(2,3)))),
            // gn — g silent
            w("sign",   listOf(s("s", listOf(0)),  s("i", listOf(1), audio = "long_i"),  s("gn", listOf(2,3)))),
            w("gnome",  listOf(s("gn", listOf(0,1)), s("o", listOf(2), audio = "long_o"),  s("m", listOf(3)),  s("e", listOf(4), audio = ""))),
            w("gnat",   listOf(s("gn", listOf(0,1)), s("a", listOf(2)),  s("t", listOf(3)))),
            // silent h / l / t
            w("hour",   listOf(s("h", listOf(0), audio = ""), s("ou", listOf(1,2)), s("r", listOf(3)))),
            w("walk",   listOf(s("w", listOf(0)), s("a", listOf(1)), s("l", listOf(2), audio = ""), s("k", listOf(3)))),
            w("talk",   listOf(s("t", listOf(0)), s("a", listOf(1)), s("l", listOf(2), audio = ""), s("k", listOf(3)))),
            w("listen", listOf(s("l", listOf(0)), s("i", listOf(1)), s("s", listOf(2)), s("t", listOf(3), audio = ""), s("e", listOf(4)), s("n", listOf(5)))),
            w("design", listOf(s("d", listOf(0)),  s("e", listOf(1)),  s("s", listOf(2)),  s("i", listOf(3)),  s("gn", listOf(4,5))))
        ) }
    ),

    // ── L21: Word Endings ─────────────────────────────────────────────────────
    PhonicsListenLevelKey.wordEndings to PhonicsListenConfig(
        title = "Word Endings", subtitle = "-ing · -ed · -er · -est",
        levelKey = PhonicsListenLevelKey.wordEndings,
        accentColor = Color(0xFF2E7D32), shadowColor = Color(0xFF1B5E20),
        words = levelWords { listOf(
            // -ing (base + suffix split)
            w("jumping",  listOf(s("jump",  listOf(0,1,2,3)),   s("ing", listOf(4,5,6)))),
            w("playing",  listOf(s("play",  listOf(0,1,2,3)),   s("ing", listOf(4,5,6)))),
            w("running",  listOf(s("runn",  listOf(0,1,2,3)),   s("ing", listOf(4,5,6)))),
            w("sitting",  listOf(s("sitt",  listOf(0,1,2,3)),   s("ing", listOf(4,5,6)))),
            w("making",   listOf(s("mak",   listOf(0,1,2)),     s("ing", listOf(3,4,5)))),
            w("dancing",  listOf(s("danc",  listOf(0,1,2,3)),   s("ing", listOf(4,5,6)))),
            // -ed
            w("jumped",   listOf(s("jump",  listOf(0,1,2,3)),   s("ed",  listOf(4,5)))),
            w("clapped",  listOf(s("clapp", listOf(0,1,2,3,4)), s("ed",  listOf(5,6)))),
            w("baked",    listOf(s("bak",   listOf(0,1,2)),     s("ed",  listOf(3,4)))),
            w("stopped",  listOf(s("stopp", listOf(0,1,2,3,4)), s("ed",  listOf(5,6)))),
            // -er
            w("faster",   listOf(s("fast",  listOf(0,1,2,3)),   s("er",  listOf(4,5)))),
            w("bigger",   listOf(s("bigg",  listOf(0,1,2,3)),   s("er",  listOf(4,5)))),
            w("nicer",    listOf(s("nic",   listOf(0,1,2)),     s("er",  listOf(3,4)))),
            // -est
            w("tallest",  listOf(s("tall",  listOf(0,1,2,3)),   s("est", listOf(4,5,6)))),
            w("biggest",  listOf(s("bigg",  listOf(0,1,2,3)),   s("est", listOf(4,5,6)))),
            w("nicest",   listOf(s("nic",   listOf(0,1,2)),     s("est", listOf(3,4,5)))),
            // -s / -es plurals
            w("cats",     listOf(s("cat",   listOf(0,1,2)),     s("s",   listOf(3)))),
            w("cups",     listOf(s("cup",   listOf(0,1,2)),     s("s",   listOf(3)))),
            w("dogs",     listOf(s("dog",   listOf(0,1,2)),     s("s",   listOf(3), audio = "sound_z"))),
            w("boxes",    listOf(s("box",   listOf(0,1,2)),     s("es",  listOf(3,4)))),
            w("wishes",   listOf(s("w", listOf(0)), s("i", listOf(1)), s("sh", listOf(2,3)), s("es", listOf(4,5))))
        ) }
    ),

    // ── L22: Prefixes ─────────────────────────────────────────────────────────
    PhonicsListenLevelKey.prefixes to PhonicsListenConfig(
        title = "Prefixes", subtitle = "un- · re- · pre- · dis- · mis-",
        levelKey = PhonicsListenLevelKey.prefixes,
        accentColor = Color(0xFF1565C0), shadowColor = Color(0xFF0D47A1),
        words = levelWords { listOf(
            w("unhappy",    listOf(s("un",   listOf(0,1)),       s("happy",   listOf(2,3,4,5,6)))),
            w("unlock",     listOf(s("un",   listOf(0,1)),       s("lock",    listOf(2,3,4,5)))),
            w("redo",       listOf(s("re",   listOf(0,1)),       s("do",      listOf(2,3)))),
            w("replay",     listOf(s("re",   listOf(0,1)),       s("play",    listOf(2,3,4,5)))),
            w("rewrite",    listOf(s("re",   listOf(0,1)),       s("write",   listOf(2,3,4,5,6)))),
            w("preview",    listOf(s("pre",  listOf(0,1,2)),     s("view",    listOf(3,4,5,6)))),
            w("preheat",    listOf(s("pre",  listOf(0,1,2)),     s("heat",    listOf(3,4,5,6)))),
            w("preschool",  listOf(s("pre",  listOf(0,1,2)),     s("school",  listOf(3,4,5,6,7,8)))),
            w("disagree",   listOf(s("dis",  listOf(0,1,2)),     s("agree",   listOf(3,4,5,6,7)))),
            w("dislike",    listOf(s("dis",  listOf(0,1,2)),     s("like",    listOf(3,4,5,6)))),
            w("disconnect", listOf(s("dis",  listOf(0,1,2)),     s("connect", listOf(3,4,5,6,7,8,9)))),
            w("mistake",    listOf(s("mis",  listOf(0,1,2)),     s("take",    listOf(3,4,5,6)))),
            w("misread",    listOf(s("mis",  listOf(0,1,2)),     s("read",    listOf(3,4,5,6)))),
            w("misspell",   listOf(s("mis",  listOf(0,1,2)),     s("spell",   listOf(3,4,5,6,7)))),
            w("misplace",   listOf(s("mis",  listOf(0,1,2)),     s("place",   listOf(3,4,5,6,7)))),
            w("refill",     listOf(s("re",   listOf(0,1)),       s("fill",    listOf(2,3,4,5)))),
            // over- / under- / non-
            w("overeat",    listOf(s("over", listOf(0,1,2,3)),    s("eat",   listOf(4,5,6)))),
            w("underwater", listOf(s("under",listOf(0,1,2,3,4)),  s("water", listOf(5,6,7,8,9)))),
            w("nonstop",    listOf(s("non",  listOf(0,1,2)),      s("stop",  listOf(3,4,5,6))))
        ) }
    ),

    // ── L23: Suffixes ─────────────────────────────────────────────────────────
    PhonicsListenLevelKey.suffixes to PhonicsListenConfig(
        title = "Suffixes", subtitle = "-ful · -less · -ness · -tion",
        levelKey = PhonicsListenLevelKey.suffixes,
        accentColor = Color(0xFF3949AB), shadowColor = Color(0xFF1A237E),
        words = levelWords { listOf(
            w("helpful",    listOf(s("help", listOf(0,1,2,3)),   s("ful", listOf(4,5,6)))),
            w("joyful",     listOf(s("joy", listOf(0,1,2)),       s("ful", listOf(3,4,5)))),
            w("peaceful",   listOf(s("peace", listOf(0,1,2,3,4)), s("ful", listOf(5,6,7)))),
            w("careless",   listOf(s("care", listOf(0,1,2,3)),    s("less", listOf(4,5,6,7)))),
            w("hopeless",   listOf(s("hope", listOf(0,1,2,3)),    s("less", listOf(4,5,6,7)))),
            w("fearless",   listOf(s("fear", listOf(0,1,2,3)),    s("less", listOf(4,5,6,7)))),
            w("kindness",   listOf(s("kind", listOf(0,1,2,3)),    s("ness", listOf(4,5,6,7)))),
            w("sadness",    listOf(s("sad", listOf(0,1,2)),        s("ness", listOf(3,4,5,6)))),
            w("happiness",  listOf(s("happi", listOf(0,1,2,3,4)), s("ness", listOf(5,6,7,8)))),
            w("laziness",   listOf(s("lazi", listOf(0,1,2,3)),    s("ness", listOf(4,5,6,7)))),
            w("action",     listOf(s("act", listOf(0,1,2)),        s("ion", listOf(3,4,5)))),
            w("direction",  listOf(s("direct", listOf(0,1,2,3,4,5)), s("ion", listOf(6,7,8)))),
            w("connection", listOf(s("connect", listOf(0,1,2,3,4,5,6)), s("ion", listOf(7,8,9)))),
            w("protection", listOf(s("protect", listOf(0,1,2,3,4,5,6)), s("ion", listOf(7,8,9)))),
            w("wonderful",  listOf(s("wonder", listOf(0,1,2,3,4,5)),  s("ful", listOf(6,7,8)))),
            w("thoughtless", listOf(s("thought", listOf(0,1,2,3,4,5,6)), s("less", listOf(7,8,9,10))))
        ) }
    ),

    // ── L24: Contractions ────────────────────────────────────────────────────
    PhonicsListenLevelKey.contractions to PhonicsListenConfig(
        title = "Contractions", subtitle = "not · am/is/are · will · have",
        levelKey = PhonicsListenLevelKey.contractions,
        accentColor = Color(0xFF8E24AA), shadowColor = Color(0xFF6A1B9A),
        words = levelWords { listOf(
            w("don't",   listOf(s("do", listOf(0,1)),  s("n't", listOf(2,3,4)))),
            w("didn't",  listOf(s("did", listOf(0,1,2)), s("n't", listOf(3,4,5)))),
            w("doesn't", listOf(s("does", listOf(0,1,2,3)), s("n't", listOf(4,5,6)))),
            w("can't",   listOf(s("ca", listOf(0,1)),  s("n't", listOf(2,3,4)))),
            w("isn't",   listOf(s("is", listOf(0,1)),  s("n't", listOf(2,3,4)))),
            w("won't",   listOf(s("wo", listOf(0,1)),  s("n't", listOf(2,3,4)))),
            w("I'm",     listOf(s("I", listOf(0), audio = "i"),  s("'m", listOf(1,2)))),
            w("you're",  listOf(s("you", listOf(0,1,2)), s("'re", listOf(3,4,5)))),
            w("he's",    listOf(s("he", listOf(0,1)),  s("'s", listOf(2,3)))),
            w("she's",   listOf(s("she", listOf(0,1,2)), s("'s", listOf(3,4)))),
            w("we're",   listOf(s("we", listOf(0,1)),  s("'re", listOf(2,3,4)))),
            w("I'll",    listOf(s("I", listOf(0), audio = "i"),  s("'ll", listOf(1,2,3)))),
            w("you'll",  listOf(s("you", listOf(0,1,2)), s("'ll", listOf(3,4,5)))),
            w("we'll",   listOf(s("we", listOf(0,1)),  s("'ll", listOf(2,3,4)))),
            w("I've",    listOf(s("I", listOf(0), audio = "i"),  s("'ve", listOf(1,2,3)))),
            w("they've", listOf(s("they", listOf(0,1,2,3)), s("'ve", listOf(4,5,6))))
        ) }
    ),

    // ── L26 · Compound Words ──────────────────────────────────────────────────
    PhonicsListenLevelKey.compoundWords to PhonicsListenConfig(
        title = "Compound Words", subtitle = "Two words joined as one!",
        levelKey = PhonicsListenLevelKey.compoundWords,
        accentColor = Color(0xFFF57C00), shadowColor = Color(0xFFE65100),
        words = levelWords { listOf(
            w("rainbow",    listOf(s("rain",  listOf(0,1,2,3)),       s("bow",   listOf(4,5,6)))),
            w("sunshine",   listOf(s("sun",   listOf(0,1,2)),         s("shine", listOf(3,4,5,6,7)))),
            w("snowflake",  listOf(s("snow",  listOf(0,1,2,3)),       s("flake", listOf(4,5,6,7,8)))),
            w("sunflower",  listOf(s("sun",   listOf(0,1,2)),         s("flower",listOf(3,4,5,6,7,8)))),
            w("waterfall",  listOf(s("water", listOf(0,1,2,3,4)),     s("fall",  listOf(5,6,7,8)))),
            w("butterfly",  listOf(s("butter",listOf(0,1,2,3,4,5)),   s("fly",   listOf(6,7,8)))),
            w("ladybug",    listOf(s("lady",  listOf(0,1,2,3)),       s("bug",   listOf(4,5,6)))),
            w("football",   listOf(s("foot",  listOf(0,1,2,3)),       s("ball",  listOf(4,5,6,7)))),
            w("birthday",   listOf(s("birth", listOf(0,1,2,3,4)),     s("day",   listOf(5,6,7)))),
            w("toothbrush", listOf(s("tooth", listOf(0,1,2,3,4)),     s("brush", listOf(5,6,7,8,9)))),
            w("bedroom",    listOf(s("bed",   listOf(0,1,2)),         s("room",  listOf(3,4,5,6)))),
            w("notebook",   listOf(s("note",  listOf(0,1,2,3)),       s("book",  listOf(4,5,6,7)))),
            w("starfish",   listOf(s("star",  listOf(0,1,2,3)),       s("fish",  listOf(4,5,6,7)))),
            w("backpack",   listOf(s("back",  listOf(0,1,2,3)),       s("pack",  listOf(4,5,6,7)))),
            w("airplane",   listOf(s("air",   listOf(0,1,2)),         s("plane", listOf(3,4,5,6,7)))),
            w("moonlight",  listOf(s("moon",  listOf(0,1,2,3)),       s("light", listOf(4,5,6,7,8))))
        ) }
    ),

    // ── L27 · Syllable Division ───────────────────────────────────────────────
    PhonicsListenLevelKey.syllableDivision to PhonicsListenConfig(
        title = "Syllable Division", subtitle = "Chop big words into beats!",
        levelKey = PhonicsListenLevelKey.syllableDivision,
        accentColor = Color(0xFF00897B), shadowColor = Color(0xFF00695C),
        words = levelWords { listOf(
            // VC/CV
            w("rabbit",  listOf(s("rab",  listOf(0,1,2)),     s("bit", listOf(3,4,5)))),
            w("kitten",  listOf(s("kit",  listOf(0,1,2)),     s("ten", listOf(3,4,5)))),
            w("sunset",  listOf(s("sun",  listOf(0,1,2)),     s("set", listOf(3,4,5)))),
            w("basket",  listOf(s("bas",  listOf(0,1,2)),     s("ket", listOf(3,4,5)))),
            w("muffin",  listOf(s("muf",  listOf(0,1,2)),     s("fin", listOf(3,4,5)))),
            w("winter",  listOf(s("win",  listOf(0,1,2)),     s("ter", listOf(3,4,5)))),
            // V/CV
            w("tiger",   listOf(s("ti",   listOf(0,1)),       s("ger", listOf(2,3,4)))),
            w("pilot",   listOf(s("pi",   listOf(0,1)),       s("lot", listOf(2,3,4)))),
            w("paper",   listOf(s("pa",   listOf(0,1)),       s("per", listOf(2,3,4)))),
            w("music",   listOf(s("mu",   listOf(0,1)),       s("sic", listOf(2,3,4)))),
            w("spider",  listOf(s("spi",  listOf(0,1,2)),     s("der", listOf(3,4,5)))),
            w("robot",   listOf(s("ro",   listOf(0,1)),       s("bot", listOf(2,3,4)))),
            // VC/V
            w("camel",   listOf(s("cam",  listOf(0,1,2)),     s("el",  listOf(3,4)))),
            w("lemon",   listOf(s("lem",  listOf(0,1,2)),     s("on",  listOf(3,4)))),
            w("planet",  listOf(s("plan", listOf(0,1,2,3)),   s("et",  listOf(4,5)))),
            w("dragon",  listOf(s("drag", listOf(0,1,2,3)),   s("on",  listOf(4,5))))
        ) }
    ),

    // ── L28 · Sight Words ─────────────────────────────────────────────────────
    // Sight words can't be sounded out — one whole-word segment each
    PhonicsListenLevelKey.sightWords to PhonicsListenConfig(
        title = "Sight Words", subtitle = "Know them by sight!",
        levelKey = PhonicsListenLevelKey.sightWords,
        accentColor = Color(0xFFD81B60), shadowColor = Color(0xFF880E4F),
        words = levelWords { listOf(
            w("the",     listOf(s("the",     listOf(0,1,2)))),
            w("was",     listOf(s("was",     listOf(0,1,2)))),
            w("said",    listOf(s("said",    listOf(0,1,2,3)))),
            w("have",    listOf(s("have",    listOf(0,1,2,3)))),
            w("they",    listOf(s("they",    listOf(0,1,2,3)))),
            w("once",    listOf(s("once",    listOf(0,1,2,3)))),
            w("who",     listOf(s("who",     listOf(0,1,2)))),
            w("your",    listOf(s("your",    listOf(0,1,2,3)))),
            w("because", listOf(s("because", listOf(0,1,2,3,4,5,6)))),
            w("friend",  listOf(s("friend",  listOf(0,1,2,3,4,5)))),
            w("what",    listOf(s("what",    listOf(0,1,2,3)))),
            w("where",   listOf(s("where",   listOf(0,1,2,3,4)))),
            w("come",    listOf(s("come",    listOf(0,1,2,3)))),
            w("some",    listOf(s("some",    listOf(0,1,2,3)))),
            w("one",     listOf(s("one",     listOf(0,1,2)))),
            w("people",  listOf(s("people",  listOf(0,1,2,3,4,5))))
        ) }
    ),

    // ── L25 · Consonant + -le ─────────────────────────────────────────────────
    PhonicsListenLevelKey.consonantLe to PhonicsListenConfig(
        title = "Consonant + -le", subtitle = "-ble · -tle · -ple · -dle/-gle",
        levelKey = PhonicsListenLevelKey.consonantLe,
        accentColor = Color(0xFFAD1457), shadowColor = Color(0xFF880E4F),
        words = levelWords { listOf(
            w("apple",   listOf(s("ap", listOf(0,1)),    s("ple", listOf(2,3,4)))),
            w("simple",  listOf(s("sim", listOf(0,1,2)), s("ple", listOf(3,4,5)))),
            w("purple",  listOf(s("pur", listOf(0,1,2)), s("ple", listOf(3,4,5)))),
            w("maple",   listOf(s("ma", listOf(0,1)),    s("ple", listOf(2,3,4)))),
            w("little",  listOf(s("lit", listOf(0,1,2)), s("tle", listOf(3,4,5)))),
            w("bottle",  listOf(s("bot", listOf(0,1,2)), s("tle", listOf(3,4,5)))),
            w("turtle",  listOf(s("tur", listOf(0,1,2)), s("tle", listOf(3,4,5)))),
            w("table",   listOf(s("ta", listOf(0,1)),    s("ble", listOf(2,3,4)))),
            w("bubble",  listOf(s("bub", listOf(0,1,2)), s("ble", listOf(3,4,5)))),
            w("stable",  listOf(s("sta", listOf(0,1,2)), s("ble", listOf(3,4,5)))),
            w("candle",  listOf(s("can", listOf(0,1,2)), s("dle", listOf(3,4,5)))),
            w("middle",  listOf(s("mid", listOf(0,1,2)), s("dle", listOf(3,4,5)))),
            w("jungle",  listOf(s("jun", listOf(0,1,2)), s("gle", listOf(3,4,5)))),
            w("single",  listOf(s("sin", listOf(0,1,2)), s("gle", listOf(3,4,5)))),
            w("eagle",   listOf(s("ea", listOf(0,1)),    s("gle", listOf(2,3,4)))),
            w("giggle",  listOf(s("gig", listOf(0,1,2)), s("gle", listOf(3,4,5)))),
            // -kle / -fle / -zle
            w("ankle",   listOf(s("an", listOf(0,1)),      s("kle", listOf(2,3,4)))),
            w("twinkle", listOf(s("twin", listOf(0,1,2,3)), s("kle", listOf(4,5,6)))),
            w("waffle",  listOf(s("waf", listOf(0,1,2)),   s("fle", listOf(3,4,5)))),
            w("puzzle",  listOf(s("puz", listOf(0,1,2)),   s("zle", listOf(3,4,5)))),
            w("sizzle",  listOf(s("siz", listOf(0,1,2)),   s("zle", listOf(3,4,5))))
        ) }
    )
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class PhonicsListenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val audioManager: AudioPhonicsManager,
    private val ttsManager: TextToSpeechManager,
    private val levelProgressRepo: PhonicsLevelProgressRepository,
    private val phonicsSessions: PhonicsSessionRecorder,
    private val prefs: AppPreferencesHelper
) : ViewModel() {

    private val sessionStartMs = System.currentTimeMillis()

    private val levelKeyStr: String = savedStateHandle["levelKey"] ?: "beginningBlends"
    private val levelKey: PhonicsListenLevelKey =
        try { PhonicsListenLevelKey.valueOf(levelKeyStr) }
        catch (_: Exception) { PhonicsListenLevelKey.beginningBlends }
    val config: PhonicsListenConfig =
        if (levelKeyStr.startsWith(SoundGroupsData.BLEND_KEY))
            SoundGroupsData.blendConfig(levelKeyStr.removePrefix(SoundGroupsData.BLEND_KEY).toIntOrNull() ?: 1)
        else phonicsListenConfigs[levelKey] ?: phonicsListenConfigs[PhonicsListenLevelKey.beginningBlends]!!
    private val untrackedHeard = mutableSetOf<String>()

    /** A word counts as "listened" once its full word has played (auto or manual). */
    private fun markWordListened(word: ListenWord) {
        if (!config.trackProgress) { untrackedHeard.add(word.word); return }
        levelProgressRepo.markListened(levelKey, word.word)
    }

    private val progressKey = AppPreferencesHelper.phonicsListenIndexKey(levelKey.name)

    var wordIndex by mutableIntStateOf(
        (if (config.trackProgress) prefs.getCustomParamInt(progressKey, 0) else 0).coerceIn(0, maxOf(0, config.words.size - 1))
    ); private set
    var uiState by mutableStateOf(PhonicsListenUiState()); private set

    val totalWords: Int get() = config.words.size
    val currentWord: ListenWord get() = config.words[wordIndex]

    /** How many of this level's words the kid has heard (fed by markWordListened). */
    val listenedCount: Int get() = if (config.trackProgress) levelProgressRepo.listenProgress(levelKey).first else untrackedHeard.size

    fun isWordListened(word: ListenWord): Boolean =
        if (config.trackProgress) levelProgressRepo.isWordListened(levelKey, word.word) else word.word in untrackedHeard

    private val wordsWithFallback: Set<Int> by lazy {
        config.words.indices.filter { idx ->
            config.words[idx].segments.any { !it.isSilent && !audioManager.audioExists(it.audioFileName) }
        }.toSet()
    }

    val currentWordUsesFallback: Boolean get() = wordsWithFallback.contains(wordIndex)

    private var autoPlayJob: Job? = null

    fun onSegmentTap(idx: Int) {
        if (currentWordUsesFallback) {
            autoPlayJob?.cancel()
            audioManager.stop()
            uiState = uiState.copy(segmentIndex = 0, wordDone = true)
            markWordListened(currentWord)
            playWordOrTTS(currentWord)
            return
        }
        if (idx >= currentWord.segments.count()) return
        autoPlayJob?.cancel()
        audioManager.stop()
        uiState = uiState.copy(segmentIndex = idx, playedSegments = uiState.playedSegments + idx, wordDone = false)

        val seg = currentWord.segments[idx]
        // The full word plays after the last AUDIBLE segment — trailing silent
        // segments (silent gh/e) never trigger it, they only highlight.
        val lastAudibleIndex = currentWord.segments.indexOfLast { !it.isSilent }
            .takeIf { it >= 0 } ?: (currentWord.segments.size - 1)
        val isLastAudible = idx == lastAudibleIndex

        if (seg.isSilent) {
            return
        }

        audioManager.playPhonicsSound(seg.audioFileName)
        audioManager.onAudioCompleted = {
            // Non-last segments keep their highlight until the next tap (matches iOS).
            if (isLastAudible && uiState.segmentIndex == idx) {
                viewModelScope.launch {
                    delay(100)
                    if (uiState.segmentIndex == idx) {
                        // Whole-word segments (sight words) already played the word — replaying would say it twice.
                        if (!currentWord.segmentIsWholeWord) playFullWord()
                        // Clear last-segment highlight; whole word glows instead.
                        uiState = uiState.copy(wordDone = true, segmentIndex = -1)
                        markWordListened(currentWord)
                    }
                }
            }
        }
    }

    /// Sight words are one whole-word segment — replaying the full word after it would say the word twice.
    private val ListenWord.segmentIsWholeWord: Boolean
        get() = segments.filter { !it.isSilent }
            .let { it.size == 1 && it[0].audioFileName == "phonics_word/${word}" }

    /** Tap on the picture / sound orb: just say the whole word. It does not count as listened. */
    fun hearWord() {
        if (uiState.isPlaying) return
        audioManager.stop()
        playWordOrTTS(currentWord)
    }

    fun startAutoPlay() {
        if (uiState.isPlaying) return
        autoPlayJob?.cancel()
        // Fresh run every time (matches iOS): clear highlights and replay from the first segment
        uiState = uiState.copy(
            isPlaying = true, isAutoMode = true,
            segmentIndex = -1, playedSegments = emptySet(), wordDone = false
        )
        autoPlayJob = viewModelScope.launch {
            if (currentWordUsesFallback) {
                uiState = uiState.copy(segmentIndex = 0)
                suspendCancellableCoroutine { cont ->
                    playWordOrTTS(currentWord, onDone = { if (cont.isActive) cont.resume(Unit) })
                    cont.invokeOnCancellation { audioManager.stop(); ttsManager.stop() }
                }
                uiState = uiState.copy(wordDone = true, isPlaying = false)
                markWordListened(currentWord)
                return@launch
            }
            val word = currentWord
            for (segIdx in word.segments.indices) {
                uiState = uiState.copy(segmentIndex = segIdx, playedSegments = uiState.playedSegments + segIdx)
                val seg = word.segments[segIdx]
                if (seg.isSilent) {
                    // No audio — hold the highlight for a beat so the pacing still reads naturally.
                    delay(400)
                } else {
                    suspendCancellableCoroutine { cont ->
                        audioManager.playPhonicsSound(seg.audioFileName)
                        audioManager.onAudioCompleted = { if (cont.isActive) cont.resume(Unit) }
                        cont.invokeOnCancellation { audioManager.stop() }
                    }
                }
                delay(120)
            }
            uiState = uiState.copy(wordDone = true, segmentIndex = -1)
            markWordListened(word)
            // Whole-word segments (sight words) already played the word — replaying would say it twice.
            if (!word.segmentIsWholeWord) {
                suspendCancellableCoroutine { cont ->
                    // A word without a recording is said by the device voice, so this always finishes
                    playWordOrTTS(word, onDone = { if (cont.isActive) cont.resume(Unit) })
                    cont.invokeOnCancellation { audioManager.stop(); ttsManager.stop() }
                }
            }
            uiState = uiState.copy(isPlaying = false)
        }
    }

    fun pauseAutoPlay() {
        autoPlayJob?.cancel()
        autoPlayJob = null
        audioManager.stop()
        uiState = uiState.copy(isPlaying = false)
    }

    fun nextWord() {
        if (wordIndex >= totalWords - 1) return
        pauseAutoPlay()
        wordIndex += 1
        if (config.trackProgress) prefs.setCustomParamInt(progressKey, wordIndex)
        uiState = PhonicsListenUiState(isAutoMode = uiState.isAutoMode, isGoingForward = true)
    }

    fun prevWord() {
        if (wordIndex <= 0) return
        pauseAutoPlay()
        wordIndex -= 1
        if (config.trackProgress) prefs.setCustomParamInt(progressKey, wordIndex)
        uiState = PhonicsListenUiState(isAutoMode = uiState.isAutoMode, isGoingForward = false)
    }

    fun toggleMode() {
        pauseAutoPlay()
        uiState = PhonicsListenUiState(isAutoMode = !uiState.isAutoMode, isGoingForward = uiState.isGoingForward)
    }

    private fun playWordOrTTS(word: ListenWord, onDone: (() -> Unit)? = null) {
        val fileName = "phonics_word/${word.word}"
        if (audioManager.audioExists(fileName)) {
            audioManager.playPhonicsSound(fileName)
            onDone?.let { audioManager.onAudioCompleted = { it() } }
        } else {
            ttsManager.speak(word.word, utteranceId = "phonics_${word.word}", onDone = onDone)
        }
    }

    fun playFullWord() {
        audioManager.stop()
        playWordOrTTS(currentWord)
    }

    fun stop() {
        autoPlayJob?.cancel()
        audioManager.stop()
        ttsManager.stop()
    }

    override fun onCleared() {
        super.onCleared()
        stop()
        // Listening time feeds the parent report's Phonics tab.
        val seconds = ((System.currentTimeMillis() - sessionStartMs) / 1000).toInt()
        val row = config.reportTitle
        if (row != null) phonicsSessions.recordLearning(row, "LISTEN", seconds, countsForAccess = false)
        else phonicsSessions.recordLearning(levelKey, "LISTEN", seconds)
    }
}
