package com.example.myapplication.main.age_group.phonics.l8_ending_blends

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l8_ending_blends.view_model.EndBlendGroup
import com.example.myapplication.main.age_group.phonics.l8_ending_blends.view_model.endingBlendsData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Ending Blends Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun EndingBlendsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.endingBlends)

    PhonicsLearnBoard(
        title = "Ending Blends",
        backdropTop = Color(0xFFF1EAFE),
        backdropBottom = Color(0xFFDDD0F8),
        groups = EndBlendGroup.entries.map { gr ->
            PhonicsLearnGroup(gr.label, gr.emoji, gr.color, endingBlendsData.filter { it.group == gr }.map { e ->
                PhonicsLearnTopic(
                    title = "-" + e.blend.uppercase(), phonetic = e.phonetic, hint = e.soundHint,
                    parts = e.blend.map { it.toString() }, soundFile = e.blend,
                    words = e.words.map { PhonicsLearnWord(it.restPart, it.blendPart, "") }
                )
            })
        },
        onBack = { navController.popBackStack() }
    )
}
