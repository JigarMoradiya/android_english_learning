package com.example.myapplication.main.age_group.phonics.l18_three_letter_blends

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l18_three_letter_blends.view_model.threeLetterBlendsGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** 3-Letter Blends Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun ThreeLetterBlendsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.threeLetterBlends)

    PhonicsLearnBoard(
        title = "3-Letter Blends",
        backdropTop = Color(0xFFDDF6F6),
        backdropBottom = Color(0xFFBDEBEE),
        groups = listOf(
            PhonicsLearnGroup("3-Letter Blends", "💪", Color(0xFFF9A825), threeLetterBlendsGroups.map { gr ->
                PhonicsLearnTopic(
                    title = gr.blend.uppercase(), phonetic = "/${gr.blend}/", hint = gr.rule,
                    parts = gr.blend.map { it.toString() }, soundFile = gr.blend, color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.pre, it.highlight, it.suf) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
