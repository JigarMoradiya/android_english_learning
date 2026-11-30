package com.example.myapplication.main.age_group.phonics.l17_y_as_vowel

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l17_y_as_vowel.view_model.yAsVowelGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Y as a Vowel Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun YAsVowelLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.yAsVowel)

    PhonicsLearnBoard(
        title = "Y as a Vowel",
        backdropTop = Color(0xFFDDF6F6),
        backdropBottom = Color(0xFFBDEBEE),
        groups = listOf(
            PhonicsLearnGroup("Y as a Vowel", "🦎", Color(0xFF0097A7), yAsVowelGroups.map { gr ->
                PhonicsLearnTopic(
                    title = gr.label, phonetic = gr.sound, hint = gr.rule, color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.pre, it.highlight, it.suf) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
