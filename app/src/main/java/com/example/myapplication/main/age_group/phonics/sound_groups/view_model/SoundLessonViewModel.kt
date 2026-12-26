package com.example.myapplication.main.age_group.phonics.sound_groups.view_model

import androidx.lifecycle.ViewModel
import com.example.myapplication.main.age_group.phonics.sound_groups.SoundGroupsData
import com.example.myapplication.utilities.AudioPhonicsManager
import com.example.myapplication.utilities.TextToSpeechManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Letter sounds and picture words, from the recorded clips (spoken by the device if a word has none). */
@HiltViewModel
class SoundLessonViewModel @Inject constructor(
    private val audio: AudioPhonicsManager,
    private val tts: TextToSpeechManager
) : ViewModel() {
    fun sound(sound: String) {
        audio.playPhonicsSound(SoundGroupsData.item(sound).clip)
    }

    fun word(word: String) {
        if (audio.audioExists("phonics_word/$word")) audio.playPhonicsSound("phonics_word/$word") else tts.speak(word)
    }

    fun stop() = audio.stop()
}
