package com.example.myapplication.main.age_group.phonics.l26_compound_words

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l26_compound_words.view_model.cwGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Compound Words Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun CompoundWordsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.compoundWords)

    PhonicsLearnBoard(
        title = "Compound Words",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Compound Words", "🔗", Color(0xFF2E7D32), cwGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.name, phonetic = g.emoji, hint = "Two small words snap together to make a brand-new word!",
                    color = g.accentColor, wide = true,
                    words = g.words.map { PhonicsLearnWord("${it.part1} + ${it.part2} = ", it.full, "", audio = it.full, emoji = it.emoji) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
