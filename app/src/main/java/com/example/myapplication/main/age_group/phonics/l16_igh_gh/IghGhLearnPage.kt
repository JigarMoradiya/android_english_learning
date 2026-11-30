package com.example.myapplication.main.age_group.phonics.l16_igh_gh

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l16_igh_gh.view_model.ighGhGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** igh & gh Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun IghGhLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.ighGh)

    PhonicsLearnBoard(
        title = "igh & gh",
        backdropTop = Color(0xFFFFF1DE),
        backdropBottom = Color(0xFFFFD9B0),
        groups = listOf(
            PhonicsLearnGroup("igh & gh", "🌙", Color(0xFF311B92), ighGhGroups.map { gr ->
                PhonicsLearnTopic(
                    title = gr.pattern, phonetic = gr.sound, hint = gr.rule, color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.pre, it.highlight, it.suf) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
