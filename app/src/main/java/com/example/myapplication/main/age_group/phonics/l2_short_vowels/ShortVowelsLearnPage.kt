package com.example.myapplication.main.age_group.phonics.l2_short_vowels

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l2_short_vowels.view_model.shortVowelData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord
import com.example.myapplication.main.common.phonicsSplit

/** Short Vowels Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun ShortVowelsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.shortVowels)

    PhonicsLearnBoard(
        title = "Short Vowels",
        backdropTop = Color(0xFFE4F7E9),
        backdropBottom = Color(0xFFC4EBCB),
        groups = listOf(
            PhonicsLearnGroup("Short Vowels", "🔤", Color(0xFFE53935), shortVowelData.map { m ->
                PhonicsLearnTopic(
                    title = m.vowel, phonetic = "/${m.vowel.lowercase()}/ as in ${m.anchorWord}", hint = m.label,
                    soundFile = m.soundFile, color = Color(m.colorHex),
                    words = (listOf(m.anchorWord) + m.examples.map { it.word }).map {
                        val p = phonicsSplit(it, m.vowel.lowercase())
                        PhonicsLearnWord(p.first, m.vowel.lowercase(), p.second)
                    }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
