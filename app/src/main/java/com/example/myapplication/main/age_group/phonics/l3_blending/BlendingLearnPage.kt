package com.example.myapplication.main.age_group.phonics.l3_blending

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l3_blending.view_model.cvBlendingWords
import com.example.myapplication.main.age_group.phonics.l3_blending.view_model.vcBlendingWords
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** 2-Sound Blending Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun BlendingLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.blending)

    PhonicsLearnBoard(
        title = "2-Sound Blending",
        backdropTop = Color(0xFFE3F3FF),
        backdropBottom = Color(0xFFBFE3FA),
        groups = listOf(
            PhonicsLearnGroup("2-Sound Blending", "🔗", Color(0xFF2FA3E6), listOf(
                PhonicsLearnTopic(
                    title = "V + C", phonetic = "at, in, up", hint = "Say the vowel sound, then the consonant sound - blend them fast!",
                    color = Color(0xFF2FA3E6), wide = true,
                    words = vcBlendingWords.map { PhonicsLearnWord(it.segments.joinToString(" + ") { s -> s.letters } + " = ", it.word, "", audio = it.audioFileName) }
                ),
                PhonicsLearnTopic(
                    title = "C + V", phonetic = "ba, go, me", hint = "Say the consonant sound, then the vowel sound - blend them fast!",
                    color = Color(0xFFFF6F91), wide = true,
                    words = cvBlendingWords.map { PhonicsLearnWord(it.segments.joinToString(" + ") { s -> s.letters } + " = ", it.word, "", audio = it.audioFileName) }
                )
            ))
        ),
        onBack = { navController.popBackStack() }
    )
}
