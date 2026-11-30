package com.example.myapplication.main.age_group.phonics.l5_short_vowel_rules

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l5_short_vowel_rules.view_model.spellingRulesData
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Spelling Rules Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun ShortVowelRulesLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.shortVowelRules)

    PhonicsLearnBoard(
        title = "Spelling Rules",
        backdropTop = Color(0xFFE3F3FF),
        backdropBottom = Color(0xFFBFE3FA),
        groups = listOf(
            PhonicsLearnGroup("Spelling Rules", "📏", Color(0xFF2FA3E6), spellingRulesData.map { r ->
                PhonicsLearnTopic(
                    title = r.name, phonetic = r.pattern,
                    hint = r.ruleStatement.replace("**", ""),
                    extra = "Tip: " + r.tip.replace("**", ""),
                    color = r.color,
                    words = r.exampleGroups.flatMap { it.examples }.map {
                        if (it.highlightPrefix) PhonicsLearnWord("", it.prefix, it.suffix) else PhonicsLearnWord(it.prefix, it.suffix, "")
                    }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
