package com.example.myapplication.main.age_group.phonics.l7_beginning_blends

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l7_beginning_blends.view_model.BlendGroup
import com.example.myapplication.main.age_group.phonics.l7_beginning_blends.view_model.beginningBlendsData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Beginning Blends Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun BeginningBlendsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.beginningBlends)

    PhonicsLearnBoard(
        title = "Beginning Blends",
        backdropTop = Color(0xFFF1EAFE),
        backdropBottom = Color(0xFFDDD0F8),
        groups = BlendGroup.entries.map { gr ->
            PhonicsLearnGroup(gr.label, gr.emoji, gr.color, beginningBlendsData.filter { it.group == gr }.map { e ->
                PhonicsLearnTopic(
                    title = e.blend.uppercase(), phonetic = e.phonetic, hint = e.soundHint,
                    parts = e.blend.map { it.toString() }, soundFile = e.blend,
                    words = e.words.map { PhonicsLearnWord("", it.blendPart, it.restPart) }
                )
            })
        },
        onBack = { navController.popBackStack() }
    )
}
