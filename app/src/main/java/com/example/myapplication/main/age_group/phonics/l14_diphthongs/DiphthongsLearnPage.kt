package com.example.myapplication.main.age_group.phonics.l14_diphthongs

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l14_diphthongs.view_model.diphthongGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Diphthongs Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun DiphthongsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.diphthongs)

    PhonicsLearnBoard(
        title = "Diphthongs",
        backdropTop = Color(0xFFFFF1DE),
        backdropBottom = Color(0xFFFFD9B0),
        groups = listOf(
            PhonicsLearnGroup("Diphthongs", "🌀", Color(0xFFE65100), diphthongGroups.flatMap { gr ->
                gr.spellings.map { sp ->
                    PhonicsLearnTopic(
                        title = sp.uppercase(), phonetic = gr.sound,
                        hint = "Both spellings make the SAME sliding sound - feel your mouth slide!",
                        color = gr.accentColor,
                        words = gr.wordsBySpelling(sp).map { PhonicsLearnWord(it.pre, it.diphthong, it.suf) }
                    )
                }
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
