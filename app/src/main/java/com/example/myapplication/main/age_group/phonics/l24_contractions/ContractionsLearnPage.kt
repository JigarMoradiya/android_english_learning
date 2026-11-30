package com.example.myapplication.main.age_group.phonics.l24_contractions

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l24_contractions.view_model.contractionGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Contractions Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun ContractionsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.contractions)

    PhonicsLearnBoard(
        title = "Contractions",
        backdropTop = Color(0xFFFFF6CC),
        backdropBottom = Color(0xFFFFE49C),
        groups = listOf(
            PhonicsLearnGroup("Contractions", "✂️", Color(0xFFC62828), contractionGroups.map { g ->
                PhonicsLearnTopic(
                    title = g.type, phonetic = g.emoji, hint = g.rule + " - the apostrophe shows where letters were removed.",
                    color = g.accentColor, wide = true,
                    words = g.words.map { PhonicsLearnWord("${it.word1} + ${it.word2} = ", it.contraction, "", audio = it.contraction) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
