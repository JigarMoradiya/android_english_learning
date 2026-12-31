package com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.helper

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.view_model.LetterMode

// Two or three small letters on one sheet ("ai", "igh"), for Sound Groups. Same as iOS LetterRow.swift.

/** [strokes] in drawing order; [width], [top] and [bottom] are the room they take. */
class LetterRow(val strokes: List<List<Offset>>, val width: Float, val top: Float, val bottom: Float)

private const val SIDE_ROOM = 0.12f
private const val LETTER_GAP = 0.08f

/** Each letter is drawn in its own square of side [height], then moved so the letters sit side by side. */
fun letterRow(letters: String, height: Float): LetterRow {
    val square = Rect(0f, 0f, 1000f, 1000f)
    val scale = height / 1000f
    val strokes = mutableListOf<List<Offset>>()
    var left = SIDE_ROOM * 1000f
    var top = 1000f
    var bottom = 0f
    letters.forEach { letter ->
        val own = getStrokesForLetter(letter, LetterMode.LOWERCASE).map { sampleStroke(it, square, 6f) }
        val points = own.flatten()
        val shift = left - points.minOf { it.x }
        own.forEach { stroke -> strokes += stroke.map { Offset((it.x + shift) * scale, it.y * scale) } }
        left += points.maxOf { it.x } - points.minOf { it.x } + LETTER_GAP * 1000f
        top = minOf(top, points.minOf { it.y })
        bottom = maxOf(bottom, points.maxOf { it.y })
    }
    val width = left - LETTER_GAP * 1000f + SIDE_ROOM * 1000f
    return LetterRow(strokes, width * scale, top * scale, bottom * scale)
}
