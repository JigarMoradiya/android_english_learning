package com.example.myapplication.main.age_group.phonics.l22_prefixes

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l22_prefixes.view_model.prefixGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Prefixes Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun PrefixesLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.prefixes)

    PhonicsLearnBoard(
        title = "Prefixes",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Prefixes", "🧩", Color(0xFF1565C0), prefixGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.displayPrefix, phonetic = g.meaning.lowercase().replaceFirstChar { it.uppercase() },
                    hint = "${g.displayPrefix} means ${g.meaning.lowercase()} - add it BEFORE the word, no spelling change!",
                    color = g.accentColor, wide = true,
                    words = g.words.map { PhonicsLearnWord("${g.prefix} + ${it.base} = ", it.full, "", audio = it.full) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
