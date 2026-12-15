package com.example.myapplication.main.age_group.from_3_to_5.coloring_alphabets.view_model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.access.ModuleID
import com.example.myapplication.data.generation.letter.LetterRepository
import com.example.myapplication.data.progress.AgeGroup
import com.example.myapplication.data.progress.LearningSession
import com.example.myapplication.data.progress.SessionRepository
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utilities.pref.AppPreferencesHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class ColoringAlphabetsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val prefs: AppPreferencesHelper,
    private val audioPhonicsManager: AudioPhonicsManager
) : ViewModel() {

    private val items = LetterRepository.colorAlphabets
    private val visitedLetters = mutableSetOf<String>()
    private var startTimeMs: Long = System.currentTimeMillis()

    private fun letterForIndex(index: Int) = ('A'.code + index).toChar().toString()

    var uiState by mutableStateOf(
        ColoringAlphabetsUiState(
            items = items,
            currentIndex = prefs.getCustomParamInt("coloring_index", 0).coerceIn(0, items.lastIndex),
            strokes = emptyList()
        )
    )
        private set

    var isPhonicsHighlighted by mutableStateOf(false)
        private set

    val phonicsSound: String
        get() = LetterRepository.all.getOrNull(uiState.currentIndex)
            ?.phonicsSound?.split(" ")?.firstOrNull() ?: ""

    fun playPhonicsSound() {
        val letter = uiState.items[uiState.currentIndex].letter.lowercase()
        audioPhonicsManager.playPhonicsSound("phonics_letter/sound_$letter")
        isPhonicsHighlighted = true
        viewModelScope.launch {
            delay(1500)
            isPhonicsHighlighted = false
        }
    }

    private var currentPoints = mutableListOf<Offset>()
    var currentStroke by mutableStateOf<List<Offset>>(emptyList())
        private set

    // Fixed once per gesture in startStroke() — NOT derived from
    // uiState.strokes.size at draw time. That reactive value changes the
    // instant endStroke() appends the new stroke, so for a stray frame right
    // at release the still-visible live stroke could redraw with the new
    // (incremented) size while the just-committed stroke renders with the
    // old one — two different random dot patterns stacked on top of each
    // other, making the textured area look bigger than what was drawn.
    var currentStrokeSeed: Int = 0
        private set

    // Strokes are stored in canvas pixels. When the canvas changes size (the device is turned) the letter is
    // re-fitted, so every stroke is moved and scaled with it (around the canvas centre, like the letter itself).
    private var frameW = 0f
    private var frameH = 0f
    private var frameScale = 0f

    fun onCanvasResized(w: Float, h: Float, letterScale: Float) {
        if (w <= 0f || h <= 0f || letterScale <= 0f) return
        val sameFrame = frameW == w && frameH == h
        if (!sameFrame && frameScale > 0f) {
            val r = letterScale / frameScale
            val oldC = Offset(frameW / 2f, frameH / 2f)
            val newC = Offset(w / 2f, h / 2f)
            fun mapPoint(p: Offset) = (p - oldC) * r + newC
            fun mapStroke(sd: StrokeData) = sd.copy(points = sd.points.map { mapPoint(it) }, strokeWidth = sd.strokeWidth * r)
            if (uiState.strokes.isNotEmpty()) uiState = uiState.copy(strokes = uiState.strokes.map { mapStroke(it) })
            for (i in undoStack.indices) undoStack[i] = undoStack[i].map { mapStroke(it) }
            for (i in redoStack.indices) redoStack[i] = redoStack[i].map { mapStroke(it) }
        }
        frameW = w
        frameH = h
        frameScale = letterScale
    }

    private val undoStack = mutableListOf<List<StrokeData>>()
    private val redoStack = mutableListOf<List<StrokeData>>()
    fun startStroke(point: Offset) {
        currentPoints = mutableListOf(point)
        currentStroke = listOf(point)
        currentStrokeSeed = uiState.strokes.size
        if (!uiState.isEraser) {
            playPhonicsSound()
        }
    }

    fun addPoint(point: Offset) {
        currentPoints.add(point)
        currentStroke = currentPoints.toList()
    }

    fun endStroke() {
        if (currentPoints.isNotEmpty()) {
            visitedLetters.add(letterForIndex(uiState.currentIndex))

            undoStack.add(uiState.strokes)
            redoStack.clear()

            uiState = uiState.copy(
                strokes = uiState.strokes + StrokeData(
                    points = currentPoints.toList(),
                    strokeWidth = uiState.strokeSize,
                    brush = uiState.selectedBrush,
                    style = if (uiState.isEraser) BrushTexture.FLAT else uiState.selectedStyle,
                    isEraser = uiState.isEraser,
                    // Same fixed seed the live stroke was drawn with.
                    seed = currentStrokeSeed
                )
            )
        }
        currentPoints.clear()
        currentStroke = emptyList()
    }


    fun undo() {
        if (undoStack.isNotEmpty()) {

            // move current → redo
            redoStack.add(uiState.strokes)

            // restore last
            val previous = undoStack.removeAt(undoStack.lastIndex)

            uiState = uiState.copy(strokes = previous)
        }
    }
    fun redo() {
        if (redoStack.isNotEmpty()) {

            // move current → undo
            undoStack.add(uiState.strokes)

            val next = redoStack.removeAt(redoStack.lastIndex)

            uiState = uiState.copy(strokes = next)
        }
    }
    fun clear() {
        undoStack.add(uiState.strokes)
        redoStack.clear()

        uiState = uiState.copy(strokes = emptyList())
    }
    fun next() {
        goToIndex((uiState.currentIndex + 1) % items.size)
    }

    fun previous() {
        goToIndex(if (uiState.currentIndex == 0) items.lastIndex else uiState.currentIndex - 1)
    }

    // Jumping straight to a letter (from the A-Z picker) behaves exactly
    // like Next/Previous — coloring progress was never persisted per-letter
    // to begin with, so there's nothing extra to preserve or discard.
    fun jumpToLetter(index: Int) {
        if (index == uiState.currentIndex || index !in items.indices) return
        goToIndex(index)
    }

    private fun goToIndex(index: Int) {
        undoStack.clear()
        redoStack.clear()
        uiState = uiState.copy(currentIndex = index, strokes = emptyList())
        prefs.setCustomParamInt("coloring_index", index)
    }

    override fun onCleared() {
        super.onCleared()
        if (visitedLetters.isEmpty()) return
        val duration = ((System.currentTimeMillis() - startTimeMs) / 1000).toInt()
        sessionRepository.record(LearningSession(
            moduleId = ModuleID.COLORING_ALPHABETS,
            ageGroup = AgeGroup.THREE_TO_FIVE,
            durationSeconds = duration,
            score = visitedLetters.size,
            totalQuestions = 0,
            correctItems = visitedLetters.sorted()
        ))
    }
    fun selectBrush(brush: Brush, style: BrushTexture = BrushTexture.FLAT) {
        uiState = uiState.copy(
            selectedBrush = brush,
            selectedStyle = style,
            isEraser = false
        )
    }
    fun selectEraser() {
        uiState = uiState.copy(
            isEraser = !uiState.isEraser
        )
    }
}