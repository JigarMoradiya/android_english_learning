package com.example.myapplication.main.age_group.from_5_to_7.word_match_picture.view_model

import com.example.myapplication.R

// Word Match Picture (5-7): a picture, three barrels with words, shoot the right one.
data class WordMatchImageUiState(
    val currentWord: String = "",
    val options: List<String> = emptyList(),
    val questionIndex: Int = 0,
    val totalQuestions: Int = 5,
    val showSuccess: Boolean = false,
    // Counts wrong shots (the child may try again); drives the hearts
    val wrongCount: Int = 0,
    val countdown: Int = 3,

    val round: Int = 1,
    val showPopup: Boolean = false,
    val feedbackTextRes: Int = R.string.feedbackPhrases_1,
    val feedbackSubTextRes: Int = R.string.feedbackMatchLetterSubtitle_1,
    val batchScore: Int = 0,
    val earnedStars: Int = 1,
    val scoreLabel: String = ""
)
