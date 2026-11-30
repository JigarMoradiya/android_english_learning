package com.example.myapplication.main.age_group.phonics.l25_consonant_le

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l25_consonant_le.view_model.cleGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Consonant + -le Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun ConsonantLeLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.consonantLe)

    PhonicsLearnBoard(
        title = "Consonant + -le",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Consonant + -le", "🫧", Color(0xFFC62828), cleGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.ending, phonetic = g.emoji, hint = "A word ending in ${g.ending} ${g.rule}",
                    color = g.accentColor, wide = true,
                    words = g.words.map { PhonicsLearnWord("${it.first} + ${it.ending} = ", it.full, "", audio = it.full) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
