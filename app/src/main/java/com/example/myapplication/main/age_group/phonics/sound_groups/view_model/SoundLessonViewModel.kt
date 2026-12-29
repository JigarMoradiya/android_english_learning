package com.example.myapplication.main.age_group.phonics.sound_groups.view_model

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.progress.PhonicsSessionRecorder
import com.example.myapplication.main.age_group.phonics.sound_groups.SoundGroupsData
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utilities.TextToSpeechManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Letter sounds and picture words, from the recorded clips (spoken by the device if a word has none). */
@HiltViewModel
class SoundLessonViewModel @Inject constructor(
    private val audio: AudioPhonicsManager,
    private val tts: TextToSpeechManager,
    private val sessions: PhonicsSessionRecorder
) : ViewModel() {
    /** A finished game with a score, for the parent report and the streak. Free, so no free play is used. */
    fun recordPractice(title: String, score: Int, total: Int, seconds: Int, hard: List<String>) =
        sessions.recordPractice(title, score, total, seconds, hard, emptyList(), countsForAccess = false)

    /** A finished game without a score (hearing, writing, a story). */
    fun recordLearning(title: String, mode: String, seconds: Int) =
        sessions.recordLearning(title, mode, seconds, countsForAccess = false)

    fun sound(sound: String) {
        audio.playPhonicsSound(SoundGroupsData.item(sound).clip)
    }

    fun clip(path: String) {
        audio.playPhonicsSound(path)
    }

    fun word(word: String) {
        val path = "phonics_word/${word.lowercase()}"
        if (audio.audioExists(path)) audio.playPhonicsSound(path) else tts.speak(word)
    }

    /** Plays a story page's full-sentence recording. */
    fun sentence(page: String) = audio.playPhonicsSound("story_voice/story_voice_$page")

    /** How far into the recording it is, or null once it has finished. */
    fun sentenceMs(): Int? = audio.positionMs()

    /** How long the word's recording runs, so a page read aloud can move its highlight in step. */
    fun wordLength(word: String): Long = (audio.durationMs("phonics_word/${word.lowercase()}") ?: 700L).coerceIn(300L, 1500L)

    fun hasRecording(word: String): Boolean = audio.audioExists("phonics_word/${word.lowercase()}")

    /** One sound of a word, such as "b" or "oa". */
    fun part(part: String) = clip(SoundGroupsData.partClip(part))

    fun partLength(part: String): Long = (audio.durationMs(SoundGroupsData.partClip(part)) ?: 600L).coerceIn(300L, 1500L)

    fun stop() = audio.stop()
}
