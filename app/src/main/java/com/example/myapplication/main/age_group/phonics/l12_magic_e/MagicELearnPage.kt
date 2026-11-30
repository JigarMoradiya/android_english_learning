package com.example.myapplication.main.age_group.phonics.l12_magic_e

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l12_magic_e.view_model.magicEGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Magic E Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun MagicELearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.magicE)

    PhonicsLearnBoard(
        title = "Magic E",
        backdropTop = Color(0xFFFFF1DE),
        backdropBottom = Color(0xFFFFD9B0),
        groups = listOf(
            PhonicsLearnGroup("Magic E", "🪄", Color(0xFFFF7043), magicEGroups.map { gr ->
                PhonicsLearnTopic(
                    title = "${gr.vowel.uppercaseChar()} → ${gr.longLabel}",
                    phonetic = "/${gr.longLabel}/",
                    hint = "Add a silent e at the end - the vowel says its NAME!",
                    extra = gr.words.firstOrNull()?.let { "${it.base} → ${it.magic.lowercase()}" },
                    color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.base, "e", "") }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
