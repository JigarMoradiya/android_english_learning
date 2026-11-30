package com.example.myapplication.main.age_group.phonics.l13_vowel_teams

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l13_vowel_teams.view_model.VowelTeamGroup
import com.example.myapplication.main.age_group.phonics.l13_vowel_teams.view_model.vowelTeamWordData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Vowel Teams Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun VowelTeamsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.vowelTeams)

    PhonicsLearnBoard(
        title = "Vowel Teams",
        backdropTop = Color(0xFFFFF1DE),
        backdropBottom = Color(0xFFFFD9B0),
        groups = listOf(
            PhonicsLearnGroup("Vowel Teams", "🤝", Color(0xFFD32F2F), VowelTeamGroup.entries.map { gr ->
                PhonicsLearnTopic(
                    title = gr.teams, phonetic = soundOf(gr), hint = gr.rule, color = gr.color,
                    words = (vowelTeamWordData[gr] ?: emptyList()).map { PhonicsLearnWord(it.prefix, it.teamPart, it.suffix) }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}

private fun soundOf(gr: VowelTeamGroup): String = when (gr.name) {
    "AI_AY" -> "/ā/ long A"
    "EE_EA" -> "/ē/ long E"
    "OA_OW" -> "/ō/ long O"
    "OO_LONG" -> "/oo/ as in moon"
    "OO_SHORT" -> "/u/ as in book"
    "EW_UE_UI" -> "/oo/ as in blue"
    "EA_SHORT" -> "/e/ as in bread"
    "EY_END" -> "/ē/ as in monkey"
    "IE_LONG" -> "/ī/ as in pie"
    else -> "/ē/ as in chief"
}
