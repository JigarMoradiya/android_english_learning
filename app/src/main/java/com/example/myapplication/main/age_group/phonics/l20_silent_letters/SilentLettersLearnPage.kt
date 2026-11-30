package com.example.myapplication.main.age_group.phonics.l20_silent_letters

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l20_silent_letters.view_model.silentLettersGroups
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Silent Letters Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun SilentLettersLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.silentLetters)

    PhonicsLearnBoard(
        title = "Silent Letters",
        backdropTop = Color(0xFFDDF6F6),
        backdropBottom = Color(0xFFBDEBEE),
        groups = listOf(
            PhonicsLearnGroup("Silent Letters", "🤫", Color(0xFF455A64), silentLettersGroups.map { gr ->
                PhonicsLearnTopic(
                    title = gr.pattern.uppercase(),
                    phonetic = (gr.words.firstOrNull()?.silent ?: "") + " is silent",
                    hint = gr.rule, color = gr.accentColor,
                    words = gr.words.map { PhonicsLearnWord(it.pre, it.silent, it.suf) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
