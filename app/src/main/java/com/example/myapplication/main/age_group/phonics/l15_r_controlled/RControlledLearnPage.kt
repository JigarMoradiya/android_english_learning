package com.example.myapplication.main.age_group.phonics.l15_r_controlled

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l15_r_controlled.view_model.rControlledGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** R-Controlled Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun RControlledLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.rControlled)

    PhonicsLearnBoard(
        title = "R-Controlled",
        backdropTop = Color(0xFFFFF1DE),
        backdropBottom = Color(0xFFFFD9B0),
        groups = listOf(
            PhonicsLearnGroup("R-Controlled", "🚗", Color(0xFFF57F17), rControlledGroups.map { gr ->
                PhonicsLearnTopic(
                    title = gr.rTeam.uppercase(), phonetic = gr.sound,
                    hint = "The bossy R changes the vowel: ${gr.rTeam} says ${gr.sound}",
                    color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.pre, it.rTeam, it.postTeam) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
