package com.example.myapplication.main.age_group.phonics.l19_soft_c_soft_g

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l19_soft_c_soft_g.view_model.softCSoftGGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Soft C & Soft G Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun SoftCSoftGLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.softCSoftG)

    PhonicsLearnBoard(
        title = "Soft C & Soft G",
        backdropTop = Color(0xFFDDF6F6),
        backdropBottom = Color(0xFFBDEBEE),
        groups = listOf(
            PhonicsLearnGroup("Soft C & Soft G", "🐍", Color(0xFFBF360C), softCSoftGGroups.map { gr ->
                PhonicsLearnTopic(
                    title = gr.title, phonetic = gr.sound, hint = gr.rule, color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.pre, it.highlight, it.suf) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
