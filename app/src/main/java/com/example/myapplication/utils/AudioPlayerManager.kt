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
        soundMap["train_out"] = load(context, "train_out.wav")
        // Theme sounds for the playable screens (real CC0 recordings, see assets/*.LICENSE.txt). A
        // clip that is missing is simply skipped, so a screen never breaks over a sound.
        themeSounds.forEach { name ->
            soundMap[name] = try { load(context, "$name.wav") } catch (e: IOException) { 0 }
        }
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

    private var trainStreamId = 0
    private var trainStartedAt = 0L
    private const val TRAIN_SOUND_MS = 2200L // length of train_out.wav

    /** Whistle and chuffs as the train pulls away (only when it leaves, never when it arrives). */
    fun playSoundTrainOut() {
        val soundId = soundMap["train_out"] ?: return
        trainStreamId = soundPool?.play(soundId, 1f, 1f, 1, 0, 1f) ?: 0
        trainStartedAt = android.os.SystemClock.elapsedRealtime()
    }

    /** How long the train sound still has to play (0 when it is not playing), so the next sound can wait for it. */
    fun trainSoundRemainingMs(): Long {
        if (trainStreamId == 0) return 0L
        return (trainStartedAt + TRAIN_SOUND_MS + 100L - android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0L)
    }

    /** Cuts the train sound off, so it can never run into the next question's letter sound. */
    fun stopSoundTrain() {
        if (trainStreamId != 0) soundPool?.stop(trainStreamId)
        trainStreamId = 0
    }

    /** Names of the theme sound files (without .wav) that are preloaded at start-up. */
    private val themeSounds = listOf(
        "farm_cluck", "farm_peep", "farm_match",
        "rocket_launch", "sub_ping", "bus_horn", "parachute_whoosh", "boat_horn",
        "fish_catch", "party_pop", "garden_chirp", "room_clack", "card_flip", "pond_ribbit", "pond_splash", "cannon_boom", "barrel_blast"
    )

    /** Plays one of [themeSounds]; ignored when the clip is not bundled. */
    fun playThemeSound(name: String, volume: Float = 1f) {
        play(name, volume)
    }

    private fun play(key: String, volume: Float = 1f) {
        val soundId = soundMap[key] ?: return
        soundPool?.play(soundId, volume, volume, 1, 0, 1f)
    }

    fun stop() {
        soundPool?.autoPause()
    }
}