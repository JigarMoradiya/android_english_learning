package com.example.myapplication.main.age_group.phonics.l27_syllable_division

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l27_syllable_division.view_model.sdGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Syllable Division Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun SyllableDivisionLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.syllableDivision)

    PhonicsLearnBoard(
        title = "Syllable Division",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Syllable Division", "✂️", Color(0xFF2E7D32), sdGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.name, phonetic = g.emoji, hint = g.rule, color = g.accentColor,
                    words = g.words.map { PhonicsLearnWord(it.syl1 + "-", it.syl2, "", audio = it.full, emoji = it.emoji) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
