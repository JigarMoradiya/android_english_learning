package com.example.myapplication.main.age_group.phonics.l11_open_syllable

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l11_open_syllable.view_model.OpenSyllableGroup
import com.example.myapplication.main.age_group.phonics.l11_open_syllable.view_model.openSyllableData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Open Syllable Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun OpenSyllableLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.openSyllable)

    PhonicsLearnBoard(
        title = "Open Syllable",
        backdropTop = Color(0xFFFFF1DE),
        backdropBottom = Color(0xFFFFD9B0),
        groups = listOf(
            PhonicsLearnGroup("Open Syllable", "🔓", Color(0xFF00897B), OpenSyllableGroup.entries.map { gr ->
                PhonicsLearnTopic(
                    title = gr.label.replace(" Words", ""),
                    phonetic = when (gr) { OpenSyllableGroup.E_WORDS -> "/ē/"; OpenSyllableGroup.O_WORDS -> "/ō/"; else -> "/ī/" },
                    hint = gr.rule, extra = gr.hint, color = gr.color,
                    words = (openSyllableData[gr] ?: emptyList()).map { PhonicsLearnWord(it.prefix, it.vowelPart, it.suffix) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
