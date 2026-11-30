package com.example.myapplication.main.age_group.phonics.l10_special_endings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l10_special_endings.view_model.SpecialEndingGroup
import com.example.myapplication.main.age_group.phonics.l10_special_endings.view_model.specialEndingsData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Special Endings Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun SpecialEndingsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.specialEndings)

    PhonicsLearnBoard(
        title = "Special Endings",
        backdropTop = Color(0xFFF1EAFE),
        backdropBottom = Color(0xFFDDD0F8),
        groups = SpecialEndingGroup.entries.map { gr ->
            PhonicsLearnGroup(gr.label, gr.emoji, gr.color, specialEndingsData.filter { it.group == gr }.map { e ->
                PhonicsLearnTopic(
                    title = e.displayEnding.uppercase(), phonetic = e.phonetic, hint = e.soundHint,
                    extra = e.spellingRule, parts = e.ending.map { it.toString() }, soundFile = e.ending,
                    words = e.words.map { PhonicsLearnWord(it.basePart, it.endingPart, "") }
                )
            })
        },
        onBack = { navController.popBackStack() }
    )
}
