package com.example.myapplication.main.age_group.from_3_to_5.match_latters.view_model

import com.example.myapplication.R

data class MatchLettersUiState(
    val currentBatch: List<Char> = emptyList(),
    val shuffledLowercase: List<Char> = emptyList(),
    val selectedUpper: Char? = null,
    val selectedLower: Char? = null,
    val matchedPairs: Set<Char> = emptySet(),
    val round: Int = 1,
    // Counts wrong pairs, so the screen can react to each one
    val wrongCount: Int = 0,

    val showPopup: Boolean = false,
    val feedbackTextRes: Int = R.string.feedbackPhrases_1,
    val feedbackSubTextRes: Int = R.string.feedbackMatchLetterSubtitle_1,

    val batchScore: Int = 0,
    val earnedStars: Int = 1,
    val scoreLabel: String = ""
)
