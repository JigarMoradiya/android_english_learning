package com.example.myapplication.main.age_group.phonics.l21_word_endings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l21_word_endings.view_model.wordEndingGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Word Endings Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun WordEndingsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.wordEndings)

    PhonicsLearnBoard(
        title = "Word Endings",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Word Endings", "🔧", Color(0xFFD99A00), wordEndingGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.suffix, phonetic = g.meaning,
                    hint = "Add ${g.suffix} to the word - but watch the spelling trick!",
                    extra = "just add · double the last letter · drop the e · y → i",
                    color = g.accentColor, wide = true,
                    words = g.words.map { PhonicsLearnWord("${it.base} → " + it.derived.dropLast(g.suffixLen), it.derived.takeLast(g.suffixLen), "", audio = it.derived) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
