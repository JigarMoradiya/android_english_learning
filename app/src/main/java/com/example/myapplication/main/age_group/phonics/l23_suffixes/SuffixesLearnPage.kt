package com.example.myapplication.main.age_group.phonics.l23_suffixes

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l23_suffixes.view_model.suffixGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Suffixes Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun SuffixesLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.suffixes)

    PhonicsLearnBoard(
        title = "Suffixes",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Suffixes", "🧩", Color(0xFF00838F), suffixGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.suffix, phonetic = g.meaning,
                    hint = "${g.suffix} means \"${g.meaning}\" - add it AFTER the base word.",
                    color = g.accentColor, wide = true,
                    words = g.words.map { PhonicsLearnWord("${it.base} + ${g.rawSuffix} = ", it.full, "", audio = it.full) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
