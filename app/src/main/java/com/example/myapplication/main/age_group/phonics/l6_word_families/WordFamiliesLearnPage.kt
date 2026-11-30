package com.example.myapplication.main.age_group.phonics.l6_word_families

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l6_word_families.view_model.wordFamiliesData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Word Families Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun WordFamiliesLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.wordFamilies)

    PhonicsLearnBoard(
        title = "Word Families",
        backdropTop = Color(0xFFFFEAF0),
        backdropBottom = Color(0xFFFFD3E0),
        groups = listOf(
            PhonicsLearnGroup("Word Families", "👨‍👩‍👧", Color(0xFFE53935), wordFamiliesData.map { f ->
                PhonicsLearnTopic(
                    title = "-" + f.rime, phonetic = "/${f.rime}/", hint = "Same ending, new first letter - build a whole family of words!",
                    soundFile = f.rimeAudio, color = f.color,
                    words = f.onsets.map { PhonicsLearnWord("", it.onset, it.word.drop(it.onset.length)) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
