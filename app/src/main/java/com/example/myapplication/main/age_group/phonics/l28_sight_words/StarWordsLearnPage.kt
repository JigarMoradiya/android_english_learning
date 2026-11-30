package com.example.myapplication.main.age_group.phonics.l28_sight_words

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.myapplication.main.age_group.phonics.PhonicsLearnSessionEffect
import com.example.myapplication.main.age_group.phonics.l28_sight_words.view_model.swSets
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey
import com.example.myapplication.main.common.PhonicsLearnBoard
import com.example.myapplication.main.common.PhonicsLearnGroup
import com.example.myapplication.main.common.PhonicsLearnTopic
import com.example.myapplication.main.common.PhonicsLearnWord

/** Sight Words Learn: the playable board (pick a sound, tap it, tap candy word tiles). Shared look: PhonicsLearnBoard. Same as iOS. */
@Composable
fun StarWordsLearnPage(navController: NavController) {
    PhonicsLearnSessionEffect(PhonicsListenLevelKey.sightWords)

    PhonicsLearnBoard(
        title = "Sight Words",
        backdropTop = Color(0xFFFFE3EA),
        backdropBottom = Color(0xFFFFC6D4),
        groups = listOf(
            PhonicsLearnGroup("Sight Words", "⭐", Color(0xFFD81B60), swSets.map { s ->
                PhonicsLearnTopic(
                    title = s.name, phonetic = s.emoji, hint = "Star words you know by heart - the coloured part is the tricky bit!",
                    color = s.accentColor,
                    words = s.words.map { w ->
                        val a = w.parts.indexOfFirst { it.isHeart }
                        val b = w.parts.indexOfLast { it.isHeart }
                        if (a < 0) PhonicsLearnWord(w.word, "", "")
                        else PhonicsLearnWord(
                            w.parts.subList(0, a).joinToString("") { it.text },
                            w.parts.subList(a, b + 1).joinToString("") { it.text },
                            w.parts.subList(b + 1, w.parts.size).joinToString("") { it.text }
                        )
                    }
                )
            })
        ),
        onBack = { navController.popBackStack() }
    )
}
