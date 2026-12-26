package com.example.myapplication.main.age_group.phonics.sound_groups

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.myapplication.R
import com.example.myapplication.main.age_group.phonics.listen.view_model.ListenSegment
import com.example.myapplication.main.age_group.phonics.listen.view_model.ListenWord
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenConfig
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey

// Sound Groups: the school teaching order (s a t i p n first), kept beside the 28-level journey.
// Keep identical to iOS SoundGroupsData.swift.

data class SoundGroup(val number: Int, val sounds: List<String>, val color: Color, val lip: Color) {
    /** Only groups with lesson content can be opened. */
    val isReady: Boolean get() = number == 1
}

object SoundGroupsData {
    val groups = listOf(
        SoundGroup(1, listOf("s", "a", "t", "i", "p", "n"), Color(0xFFFF6B8E), Color(0xFFD9466A)),
        SoundGroup(2, listOf("ck", "e", "h", "r", "m", "d"), Color(0xFFA66BE8), Color(0xFF7B45BD)),
        SoundGroup(3, listOf("g", "o", "u", "l", "f", "b"), Color(0xFF2FA4E0), Color(0xFF1C7FB8)),
        SoundGroup(4, listOf("ai", "j", "oa", "ie", "ee", "or"), Color(0xFF3CC46B), Color(0xFF279A4D)),
        SoundGroup(5, listOf("z", "w", "ng", "v", "oo", "oo"), Color(0xFFFF8A3D), Color(0xFFD9661F)),
        SoundGroup(6, listOf("y", "x", "ch", "sh", "th", "th"), Color(0xFF19B3A6), Color(0xFF0F877D)),
        SoundGroup(7, listOf("qu", "ou", "oi", "ue", "er", "ar"), Color(0xFF6C7BF0), Color(0xFF4A57C4)),
    )

    /** Pictures that start with the sound (the name doubles as the spoken word). */
    val pictures: Map<String, List<String>> = mapOf(
        "s" to listOf("sun", "snake", "snail"),
        "a" to listOf("ant", "apple", "axe"),
        "t" to listOf("tiger", "tent", "tomato"),
        "i" to listOf("igloo", "insect"),
        "p" to listOf("pig", "panda", "pen"),
        "n" to listOf("nest", "net", "nose"),
    )

    /** Pictures that start with none of the Group 1 sounds. */
    val others = listOf("drum", "cat", "dog", "ball", "moon", "fish")

    fun drawable(name: String): Int = when (name) {
        "sun" -> R.drawable.sun
        "snake" -> R.drawable.snake
        "snail" -> R.drawable.snail
        "ant" -> R.drawable.ant
        "apple" -> R.drawable.apple
        "axe" -> R.drawable.axe
        "tiger" -> R.drawable.tiger
        "tent" -> R.drawable.tent
        "tomato" -> R.drawable.tomato
        "igloo" -> R.drawable.igloo
        "insect" -> R.drawable.insect
        "pig" -> R.drawable.pig
        "panda" -> R.drawable.panda
        "pen" -> R.drawable.pen
        "nest" -> R.drawable.nest
        "net" -> R.drawable.net
        "nose" -> R.drawable.nose
        "cat" -> R.drawable.cat
        "dog" -> R.drawable.dog
        "ball" -> R.drawable.ball
        "moon" -> R.drawable.moon
        "fish" -> R.drawable.fish
        else -> R.drawable.drum
    }

    /** Words made only from Group 1 sounds; the ones with pictures come first. */
    private val blendWords = listOf("ant", "pin", "snap", "spin", "sit", "pan", "tap", "sat", "tin", "nap")

    /** The route key PhonicsListen uses to open the blending list. */
    const val BLEND_KEY = "soundBlend"

    val blendConfig: PhonicsListenConfig by lazy {
        PhonicsListenConfig(
            title = "Blend Words", subtitle = "Group 1",
            levelKey = PhonicsListenLevelKey.blending,
            accentColor = Color(0xFFFF8A3D), shadowColor = Color(0xFFD9661F),
            words = blendWords.map { word ->
                ListenWord(word = word, segments = word.mapIndexed { i, c -> ListenSegment(text = c.toString(), indices = listOf(i)) })
            },
            trackProgress = false
        )
    }
}

/** The four activities of one sound's lesson; each earns a star. */
enum class SoundActivity(val title: String) { MEET("Meet"), WRITE("Write"), FIND("Find it"), POP("Pop it") }

object SoundStars {
    private fun prefs(context: Context) = context.getSharedPreferences("sound_groups", Context.MODE_PRIVATE)
    private fun mask(context: Context, sound: String) = prefs(context).getInt("stars.$sound", 0)
    fun has(context: Context, sound: String, activity: SoundActivity) = mask(context, sound) and (1 shl activity.ordinal) != 0
    fun count(context: Context, sound: String) = SoundActivity.entries.count { has(context, sound, it) }
    fun earn(context: Context, sound: String, activity: SoundActivity) {
        prefs(context).edit().putInt("stars.$sound", mask(context, sound) or (1 shl activity.ordinal)).apply()
    }
    fun total(context: Context) = SoundGroupsData.pictures.keys.sumOf { count(context, it) }
}
