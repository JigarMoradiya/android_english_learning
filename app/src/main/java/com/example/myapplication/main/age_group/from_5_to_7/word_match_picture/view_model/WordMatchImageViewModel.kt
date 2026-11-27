package com.example.myapplication.main.age_group.from_5_to_7.word_match_picture.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.generation.letter.LetterRepository
import com.example.myapplication.data.generation.letter.LetterRepository.vocabularyCategoryAllForWordMatchImage
import com.example.myapplication.data.progress.AgeGroup
import com.example.myapplication.data.progress.LearningSession
import com.example.myapplication.data.progress.ModuleProgressRepository
import com.example.myapplication.data.progress.SessionRepository
import com.example.myapplication.data.progress.models.MatchLetterWithImageProgress
import com.example.myapplication.utilities.TextToSpeechManager
import com.example.myapplication.utils.AudioPlayerManager
import com.example.myapplication.utils.FeedbackConstant.feedbackMatchLetterSubtitles
import com.example.myapplication.utils.FeedbackConstant.feedbackTitles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.plus

@HiltViewModel
class WordMatchImageViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val moduleProgressRepository: ModuleProgressRepository,
    private val ttsManager: TextToSpeechManager
) : ViewModel() {

    private val batchSize = 5
    private val matchChimeDelayMs = 400L

    // All words sorted easy→hard (by length), shuffled within each length
    private val progressionPool: List<String> by lazy {
        (LetterRepository.all.flatMap { listOf(it.mainWord) + it.altWords } + vocabularyCategoryAllForWordMatchImage)
            .distinct()
            .groupBy { it.length }
            .toSortedMap()
            .values
            .flatMap { it.shuffled() }
    }

    var uiState by mutableStateOf(WordMatchImageUiState())
        private set

    private var batchWords: List<String> = emptyList()
    private var wrongAttemptsInBatch = mutableSetOf<String>()
    private var correctAttemptsInBatch = mutableSetOf<String>()
    private var batchStartMs = System.currentTimeMillis()
    private var countdownJob: Job? = null

    init {
        loadNewBatch()
    }

    // -----------------------------
    // LOAD
    // -----------------------------
    fun loadNewBatch() {
        countdownJob?.cancel()
        // Familiar short words first, longer vocabulary as rounds progress
        val start = ((uiState.round - 1) * batchSize) % maxOf(progressionPool.size - batchSize + 1, 1)
        batchWords = progressionPool.subList(start, minOf(start + batchSize, progressionPool.size)).toList().shuffled()
        wrongAttemptsInBatch = mutableSetOf()
        correctAttemptsInBatch = mutableSetOf()
        batchStartMs = System.currentTimeMillis()
        uiState = uiState.copy(showPopup = false, wrongCount = 0)
        loadQuestion(0)
    }

    private fun loadQuestion(index: Int) {
        val word = batchWords[index]
        // Two other words of about the same length, so the choice is about the word, not its size
        val wrongs = progressionPool
            .filter { !it.equals(word, true) && kotlin.math.abs(it.length - word.length) <= 1 }
            .shuffled()
            .take(2)
        uiState = uiState.copy(
            currentWord = word,
            options = (listOf(word) + wrongs).shuffled(),
            questionIndex = index,
            showSuccess = false,
            countdown = 3
        )
    }

    // -----------------------------
    // ANSWER
    // -----------------------------
    /** The cannon ball reached a barrel. A wrong barrel just costs a heart; the child tries another. */
    fun checkAnswer(choice: String) {
        if (uiState.showSuccess) return
        val word = uiState.currentWord
        if (!choice.equals(word, true)) {
            wrongAttemptsInBatch.add(word)
            uiState = uiState.copy(wrongCount = uiState.wrongCount + 1)
            AudioPlayerManager.playSoundWrongAnswer()
            return
        }
        if (!wrongAttemptsInBatch.contains(word)) correctAttemptsInBatch.add(word)
        uiState = uiState.copy(showSuccess = true, countdown = 3)
        AudioPlayerManager.playSoundCorrectAnswer()

        val last = uiState.questionIndex + 1 >= batchSize
        viewModelScope.launch {
            delay(matchChimeDelayMs)
            ttsManager.speak(word)
            if (last) {
                delay(1600)
                showCompletionPopup()
            } else {
                countdownJob = launch {
                    for (i in 2 downTo 1) {
                        delay(1000)
                        uiState = uiState.copy(countdown = i)
                    }
                    delay(1000)
                    loadQuestion(uiState.questionIndex + 1)
                }
            }
        }
    }

    fun speakWord() {
        ttsManager.speak(uiState.currentWord)
    }

    private fun showCompletionPopup() {
        countdownJob?.cancel()
        val score = batchSize - wrongAttemptsInBatch.size
        val stars = computeStars(score, batchSize)
        recordSession(score)
        uiState = uiState.copy(
            batchScore = score,
            earnedStars = stars,
            scoreLabel = if (score == batchSize) "perfect! 🎯" else "first try 🎯",
            feedbackTextRes = feedbackTitles.random(),
            feedbackSubTextRes = feedbackMatchLetterSubtitles.random(),
            showPopup = true
        )
    }

    // -----------------------------
    fun playAgain() {
        uiState = uiState.copy(round = uiState.round + 1, showPopup = false)
        loadNewBatch()
    }

    fun closePopup() {
        countdownJob?.cancel()
        uiState = uiState.copy(showPopup = false)
    }

    // -----------------------------
    // SESSION RECORDING
    // -----------------------------
    private fun recordSession(score: Int) {
        val duration = ((System.currentTimeMillis() - batchStartMs) / 1000).toInt()
        sessionRepository.record(
            LearningSession(
                moduleId = ModuleID.MATCH_WORD_WITH_PICTURE,
                ageGroup = AgeGroup.FIVE_TO_SEVEN,
                durationSeconds = duration,
                score = score,
                totalQuestions = batchSize,
                wrongItems = wrongAttemptsInBatch.sorted(),
                correctItems = correctAttemptsInBatch.sorted(),
                subConfig = null
            )
        )

        val progress = moduleProgressRepository.load(ModuleID.MATCH_WORD_WITH_PICTURE, MatchLetterWithImageProgress::class.java)
            ?: MatchLetterWithImageProgress()

        val alphabet = ('A'..'Z').toList()
        val newWeakIndices = wrongAttemptsInBatch
            .mapNotNull { word ->
                val ch = word.firstOrNull()?.uppercaseChar() ?: return@mapNotNull null
                alphabet.indexOf(ch).takeIf { it >= 0 }
            }
            .filter { it !in progress.weakLetterIndices }

        moduleProgressRepository.save(
            progress.copy(
                totalRoundsCompleted = progress.totalRoundsCompleted + 1,
                weakLetterIndices = progress.weakLetterIndices + newWeakIndices
            ),
            ModuleID.MATCH_WORD_WITH_PICTURE
        )
    }

    // -----------------------------
    // HELPERS
    // -----------------------------
    private fun computeStars(score: Int, total: Int): Int {
        val ratio = score.toDouble() / total
        return when {
            ratio >= 1.0 -> 3
            ratio >= 0.6 -> 2
            else -> 1
        }
    }
}
