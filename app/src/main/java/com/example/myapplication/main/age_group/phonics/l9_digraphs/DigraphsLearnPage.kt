package com.example.myapplication.main.age_group.phonics.l9_digraphs

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l9_digraphs.view_model.DigraphGroup
import com.example.myapplication.main.age_group.phonics.l9_digraphs.view_model.digraphsData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Digraphs Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun DigraphsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.digraphs)

    PhonicsLearnBoard(
        title = "Digraphs",
        backdropTop = Color(0xFFF1EAFE),
        backdropBottom = Color(0xFFDDD0F8),
        groups = DigraphGroup.entries.map { gr ->
            PhonicsLearnGroup(gr.label, gr.emoji, gr.color, digraphsData.filter { it.group == gr }.map { e ->
                PhonicsLearnTopic(
                    title = e.digraph.uppercase(), phonetic = e.phonetic, hint = e.soundHint,
                    extra = e.whenRule.firstOrNull(), parts = e.digraph.map { it.toString() }, soundFile = e.digraph,
                    words = e.words.map { PhonicsLearnWord("", it.digraphPart, it.restPart) }
                )
            })
        },
        onBack = { navController.popBackStack() }
    )
}
