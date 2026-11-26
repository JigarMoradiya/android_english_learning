package com.example.myapplication.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.SoundPool
import java.io.IOException

object AudioPlayerManager {

    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<String, Int>()

    fun init(context: Context) {
        if (soundPool != null) return

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .build()

        soundMap["correct_ans"] = load(context, "correct_ans.mp3")
        soundMap["wrong_ans"] = load(context, "wrong_ans.mp3")
        soundMap["drag"] = load(context, "drag.mp3")
        soundMap["menu_click"] = load(context, "menu_click.mp3")
        soundMap["back_click"] = load(context, "back_click.mp3")
        soundMap["game_complete"] = load(context, "number_puzzle_complete.wav")
        soundMap["clap"] = load(context, "clap.wav")
        soundMap["train_in"] = load(context, "train_in.wav")
        soundMap["train_out"] = load(context, "train_out.wav")
    }

    private fun load(context: Context, fileName: String): Int {
        val afd = context.assets.openFd(fileName)
        return soundPool!!.load(afd, 1)
    }

    fun playSoundCorrectAnswer() {
        play("correct_ans")
    }

    fun playSoundWrongAnswer() {
        play("wrong_ans")
    }

    fun playSoundDragItem() {
        play("drag")
    }

    fun playSoundMenuClick() {
        play("menu_click")
    }

    fun playSoundBtnBack() {
        play("back_click")
    }

    fun playSoundGameComplete() {
        play("game_complete")
    }

    fun playSoundClap() {
        play("clap")
    }

    /** Train rolling in: kept quiet so it never drowns out the letter sound that plays with it. */
    fun playSoundTrainIn() {
        play("train_in", 0.35f)
    }

    /** Whistle and chuffs as the train pulls away. */
    fun playSoundTrainOut() {
        play("train_out")
    }

    private fun play(key: String, volume: Float = 1f) {
        val soundId = soundMap[key] ?: return
        soundPool?.play(soundId, volume, volume, 1, 0, 1f)
    }

    fun stop() {
        soundPool?.autoPause()
    }
}