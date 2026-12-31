package com.example.myapplication.main.age_group.phonics.sound_groups

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.myapplication.data.generation.letter.ImageWordMapper
import com.example.myapplication.main.age_group.phonics.listen.view_model.ListenSegment
import com.example.myapplication.main.age_group.phonics.listen.view_model.ListenWord
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenConfig
import com.example.myapplication.main.age_group.phonics.listen.view_model.PhonicsListenLevelKey

// Sound Groups: the school teaching order (s a t i p n first), kept beside the 28-level journey.
// Keep identical to iOS SoundGroupsData.swift.

/** Where the sound sits in its pictures' words. */
enum class SoundPlace { STARTS, ENDS, HAS }

/** [id] is unique; "oo2" and "th2" are the second sound written with the same letters. */
data class SoundItem(
    val id: String,
    val pictures: List<String>,
    val place: SoundPlace = SoundPlace.STARTS,
    /** An example word, played instead of the bare sound where the app has no recording of it. */
    val example: String? = null,
    /** Extra words for "Hear it" only; the games keep the pictures above. */
    val more: List<String> = emptyList()
) {
    /** The letters shown. */
    val label: String get() = id.filter { !it.isDigit() }

    /** The asset for the bare sound. */
    val clip: String get() {
        val name = example ?: if (label.length == 1) "sound_$label" else label
        return if (name.startsWith("sound_")) "phonics_letter/$name" else "phonics_word/$name"
    }
    val prompt: String get() = when (place) {
        SoundPlace.STARTS -> "Tap what starts with $label"
        SoundPlace.ENDS -> "Tap what ends with $label"
        SoundPlace.HAS -> "Tap what has $label"
    }
}

/** What the "Pop it" game throws in the air, so every group plays a little differently. */
enum class SoundPopStyle { BALLOON, BUBBLE, PLANET, RING, COIN, CLOUD }

/** The painted world behind a board; each board has its own. */
enum class SoundArt { GARDEN, SEA, SPACE, PARTY, HARBOR, PIRATES, SKY, JUNGLE, SNOW, CASTLE, FARM, DESERT, STATION, CANDY, DINO }

/** Each board's own world. */
data class SoundTheme(
    val name: String,
    val art: SoundArt,
    val frame: Color,
    val edge: Color,
    val pop: SoundPopStyle,
    val popVerb: String
)

data class SoundGroup(
    val number: Int,
    val sounds: List<String>,
    val color: Color,
    val lip: Color,
    val theme: SoundTheme,
    /** Words made only from the sounds learnt so far, split into their sounds. */
    val blendWords: List<List<String>>
)

object SoundGroupsData {
    private fun split(words: String) = words.split("|").map { it.split(" ") }

    val groups = listOf(
        SoundGroup(1, listOf("s", "a", "t", "i", "p", "n"), Color(0xFFFF6B8E), Color(0xFFD9466A),
            SoundTheme("Garden", SoundArt.GARDEN, Color(0xFFC58B52), Color(0xFF8A5A30), SoundPopStyle.BALLOON, "Pop"),
            split("a n t|p i n|s n a p|s p i n|s i t|p a n|t a p|s a t|t i n|n a p")),
        SoundGroup(2, listOf("ck", "e", "h", "r", "m", "d"), Color(0xFF19B3A6), Color(0xFF0F877D),
            SoundTheme("Under the sea", SoundArt.SEA, Color(0xFF17A2B8), Color(0xFF0E6F80), SoundPopStyle.BUBBLE, "Pop"),
            split("h e n|h a t|m a p|r a t|n e t|p e n|n e ck|r e d|d e n|s a d")),
        SoundGroup(3, listOf("g", "o", "u", "l", "f", "b"), Color(0xFFA66BE8), Color(0xFF7B45BD),
            SoundTheme("Space", SoundArt.SPACE, Color(0xFF8A6CF0), Color(0xFF4E34B0), SoundPopStyle.PLANET, "Catch"),
            split("b a t|b u s|l e g|f i g|p o t|f r o g|d r u m|l a m p|l o g|s u n")),
        SoundGroup(4, listOf("ai", "j", "oa", "ie", "ee", "or"), Color(0xFFFF8A3D), Color(0xFFD9661F),
            SoundTheme("Party", SoundArt.PARTY, Color(0xFFF4694C), Color(0xFFB8432B), SoundPopStyle.BALLOON, "Pop"),
            split("r ai n|t ai l|b oa t|g oa t|s oa p|b ee|t r ee|c or n|j a m|r oa d")),
        SoundGroup(5, listOf("z", "w", "ng", "v", "oo", "oo2"), Color(0xFF2FA4E0), Color(0xFF1C7FB8),
            SoundTheme("Harbour", SoundArt.HARBOR, Color(0xFF2F7DD1), Color(0xFF1D4F8C), SoundPopStyle.RING, "Catch"),
            split("z i p|z oo|w e b|k i ng|r i ng|v a n|m oo n|s p oo n|b oo k|w oo d")),
        SoundGroup(6, listOf("y", "x", "ch", "sh", "th", "th2"), Color(0xFFE85D6C), Color(0xFFBE3A4A),
            SoundTheme("Pirate island", SoundArt.PIRATES, Color(0xFFA8433F), Color(0xFF6E2A28), SoundPopStyle.COIN, "Grab"),
            split("y a k|b o x|f o x|ch i p|ch i ck|sh i p|sh o p|f i sh|th i n|m o th")),
        SoundGroup(7, listOf("qu", "ou", "oi", "ue", "er", "ar"), Color(0xFF6C7BF0), Color(0xFF4A57C4),
            SoundTheme("Up in the sky", SoundArt.SKY, Color(0xFF47A8E8), Color(0xFF2579B3), SoundPopStyle.CLOUD, "Catch"),
            split("qu ee n|qu i l t|c oi n|ou t|c ar|s t ar|j ar|h a mm er|l a dd er|b l ue")),
    )

    private val items: Map<String, SoundItem> = listOf(
        SoundItem("s", listOf("sun", "snake", "snail"), more = listOf("star")),
        SoundItem("a", listOf("ant", "apple", "axe"), more = listOf("arrow")),
        SoundItem("t", listOf("tiger", "tent", "tomato"), more = listOf("turtle")),
        SoundItem("i", listOf("igloo", "insect"), more = listOf("ink")),
        SoundItem("p", listOf("pig", "panda", "pen"), more = listOf("peach")),
        SoundItem("n", listOf("nest", "net", "nose"), more = listOf("nurse")),
        SoundItem("ck", listOf("duck", "lock", "truck"), SoundPlace.ENDS, more = listOf("neck")),
        SoundItem("e", listOf("egg", "elephant", "envelope")),
        SoundItem("h", listOf("hat", "hen", "house"), more = listOf("horse")),
        SoundItem("r", listOf("rat", "rabbit", "rose"), more = listOf("road")),
        SoundItem("m", listOf("map", "moon", "mouse"), more = listOf("monkey")),
        SoundItem("d", listOf("dog", "door", "doll"), more = listOf("duck")),
        SoundItem("g", listOf("goat", "gift", "girl"), more = listOf("guava")),
        SoundItem("o", listOf("ox", "octopus"), more = listOf("octagon")),
        SoundItem("u", listOf("umbrella", "jug", "drum"), SoundPlace.HAS, more = listOf("bus")),
        SoundItem("l", listOf("lion", "leaf", "lamp"), more = listOf("ladder")),
        SoundItem("f", listOf("fish", "fox", "fan"), more = listOf("frog")),
        SoundItem("b", listOf("ball", "bat", "bus"), more = listOf("bee")),
        SoundItem("ai", listOf("snail", "train"), SoundPlace.HAS, more = listOf("rain", "rainbow")),
        SoundItem("j", listOf("jam", "jet", "jug"), more = listOf("jar")),
        SoundItem("oa", listOf("boat", "soap", "road"), SoundPlace.HAS, more = listOf("goat")),
        SoundItem("ie", listOf("pie", "tie"), SoundPlace.ENDS),
        SoundItem("ee", listOf("bee", "sheep", "tree"), SoundPlace.HAS, more = listOf("queen")),
        SoundItem("or", listOf("corn", "horse", "forklift"), SoundPlace.HAS, more = listOf("fork")),
        SoundItem("z", listOf("zebra", "zip", "zoo"), more = listOf("zigzag")),
        SoundItem("w", listOf("watch", "wolf", "window"), more = listOf("wall")),
        SoundItem("ng", listOf("king", "ring"), SoundPlace.ENDS, more = listOf("song", "sing")),
        SoundItem("v", listOf("van", "vase", "violin"), more = listOf("vest")),
        SoundItem("oo", listOf("moon", "spoon", "zoo"), SoundPlace.HAS, more = listOf("balloon")),
        SoundItem("oo2", listOf("book", "wood"), SoundPlace.HAS, example = "book", more = listOf("foot", "cook")),
        SoundItem("y", listOf("yak", "yarn", "yacht"), more = listOf("yogurt")),
        SoundItem("x", listOf("fox", "box", "ox"), SoundPlace.ENDS, more = listOf("six")),
        SoundItem("ch", listOf("cherry", "chili", "cheetah"), more = listOf("chip")),
        SoundItem("sh", listOf("ship", "sheep", "fish"), SoundPlace.HAS, more = listOf("shell")),
        SoundItem("th", listOf("three", "thumb", "teeth"), SoundPlace.HAS, more = listOf("bath")),
        SoundItem("th2", listOf("mother", "father", "brother"), SoundPlace.HAS, example = "this", more = listOf("weather")),
        SoundItem("qu", listOf("queen", "quilt", "quill"), more = listOf("quiz")),
        SoundItem("ou", listOf("house", "mouse"), SoundPlace.HAS, more = listOf("cloud", "mouth")),
        SoundItem("oi", listOf("point", "oil"), SoundPlace.HAS, more = listOf("boil")),
        SoundItem("ue", listOf("blue", "blueberry"), SoundPlace.HAS, more = listOf("glue", "true")),
        SoundItem("er", listOf("hammer", "ladder", "tiger"), SoundPlace.ENDS, more = listOf("flower")),
        SoundItem("ar", listOf("car", "star", "jar"), SoundPlace.HAS, more = listOf("shark")),
    ).associateBy { it.id }

    fun item(id: String): SoundItem = items[id] ?: items.getValue("s")
    fun groupOf(sound: String): SoundGroup = groups.firstOrNull { sound in it.sounds } ?: groups.first()

    /** Each sound written the way it is said, shown under its letters. */
    val soundWords = mapOf(
        "s" to "sss", "a" to "aaa", "t" to "t t t", "i" to "ih", "p" to "p p p", "n" to "nnn",
        "ck" to "k k k", "e" to "eh", "h" to "hhh", "r" to "rrr", "m" to "mmm", "d" to "d d d",
        "g" to "g g g", "o" to "oh", "u" to "uh", "l" to "lll", "f" to "fff", "b" to "b b b",
        "ai" to "ay", "j" to "j j j", "oa" to "oh", "ie" to "eye", "ee" to "eee", "or" to "orr",
        "z" to "zzz", "w" to "wuh", "ng" to "nng", "v" to "vvv", "oo" to "ooo", "oo2" to "uu",
        "y" to "yuh", "x" to "kss", "ch" to "ch ch", "sh" to "shh", "th" to "thh", "th2" to "thh",
        "qu" to "kwuh", "ou" to "ow", "oi" to "oy", "ue" to "yoo", "er" to "ur", "ar" to "ah"
    )

    /** Words with no picture in the app are shown with an emoji. */
    val standIns = mapOf(
        "pie" to "🥧", "tie" to "👔", "ring" to "💍", "box" to "📦", "three" to "3️⃣", "thumb" to "👍",
        "tin" to "🥫", "nap" to "💤", "bug" to "🐞", "rain" to "🌧️", "coat" to "🧥", "rainbow" to "🌈", "wind" to "🌬️",
        "splash" to "💦", "chip" to "🍟", "mother" to "👩", "father" to "👨", "brother" to "👦", "point" to "☝️", "oil" to "🛢️", "blue" to "🔵",
        "hay" to "🌾", "new" to "🆕", "snow" to "❄️", "toy" to "🧸", "cry" to "😢", "light" to "💡",
        "ink" to "🖋️", "fork" to "🍴", "song" to "🎵", "sing" to "🎤", "foot" to "🦶", "cook" to "👨‍🍳", "six" to "6️⃣", "bath" to "🛁", "weather" to "🌦️", "cloud" to "☁️", "mouth" to "👄", "boil" to "♨️", "true" to "✅",
        "paw" to "🐾", "sauce" to "🥫", "bridge" to "🌉", "baby" to "👶", "bird" to "🐦", "phone" to "📱", "muffin" to "🧁"
    )

    /** Pictures to mix in that do not have the sound's letters. */
    fun others(item: SoundItem, count: Int): List<String> =
        listOf("dog", "cat", "ball", "pig", "drum", "fish", "nest", "sun", "moon", "hat", "bus", "egg")
            .filter { !it.contains(item.label) && it !in item.pictures }.shuffled().take(count)

    /** The recording for one sound of a word, as written in [SoundGroup.blendWords]. */
    fun partClip(part: String): String = when {
        // a doubled letter says the single sound
        part.length == 1 || (part.length == 2 && part[0] == part[1] && part != "oo" && part != "ee") -> "phonics_letter/sound_${part[0]}"
        else -> items[part]?.clip ?: "phonics_word/$part"
    }

    /** The tiles for one dictation word: its own sounds, filled up to eight with other sounds learnt so far. */
    fun dictationTiles(number: Int, parts: List<String>): List<String> {
        val needed = parts.distinct()
        // never offer a second way to write a sound the word already has
        val clash = needed.flatMap { if (it in setOf("c", "k", "ck")) listOf("c", "k", "ck") else listOf(it, it.take(1).takeIf { one -> it == one + one } ?: it) }
        val extra = groups.filter { it.number <= number }.flatMap { group -> group.sounds.map { item(it).label } }
            .distinct().filter { it !in clash }.shuffled().take((8 - needed.size).coerceAtLeast(0))
        return (needed + extra).shuffled()
    }

    fun hasPicture(word: String): Boolean = word in standIns || ImageWordMapper.get(word) != null

    /** The route key PhonicsListen uses to open a group's blending list, followed by the group number. */
    const val BLEND_KEY = "soundBlend"

    fun blendConfig(number: Int): PhonicsListenConfig {
        val group = groups.firstOrNull { it.number == number } ?: groups.first()
        return PhonicsListenConfig(
            title = "Blend Words", subtitle = "Group ${group.number}",
            levelKey = PhonicsListenLevelKey.blending,
            accentColor = group.color, shadowColor = group.lip,
            words = group.blendWords.map { parts ->
                var at = 0
                val segments = parts.map { part ->
                    val indices = (at until at + part.length).toList()
                    at += part.length
                    // a doubled letter says the single sound
                    val doubled = part.length == 2 && part[0] == part[1] && part != "oo" && part != "ee"
                    ListenSegment(text = part, indices = indices, audioOverride = if (doubled) "sound_${part[0]}" else null)
                }
                ListenWord(word = parts.joinToString(""), segments = segments)
            },
            trackProgress = false,
            theme = group.theme,
            reportTitle = SoundReport.group(group.number)
        )
    }
}

/** The four activities of one sound's lesson; each earns a star. */
enum class SoundActivity(val title: String) { MEET("Hear it"), WRITE("Write"), FIND("Find it"), POP("Pop it") }

object SoundStars {
    private fun prefs(context: Context) = context.getSharedPreferences("sound_groups", Context.MODE_PRIVATE)
    private fun mask(context: Context, sound: String) = prefs(context).getInt("stars.$sound", 0)
    fun has(context: Context, sound: String, activity: SoundActivity) = mask(context, sound) and (1 shl activity.ordinal) != 0
    fun count(context: Context, sound: String) = SoundActivity.entries.count { has(context, sound, it) }
    fun earn(context: Context, sound: String, activity: SoundActivity) {
        prefs(context).edit().putInt("stars.$sound", mask(context, sound) or (1 shl activity.ordinal)).apply()
    }
    fun storyRead(context: Context, group: Int) = prefs(context).getBoolean("story.$group", false)
    fun readStory(context: Context, group: Int) = prefs(context).edit().putBoolean("story.$group", true).apply()
    fun dictationDone(context: Context, group: Int) = prefs(context).getBoolean("dictation.$group", false)
    fun finishDictation(context: Context, group: Int) = prefs(context).edit().putBoolean("dictation.$group", true).apply()
    /** Stars earned over a whole tab, and how many there are to earn. */
    fun total(context: Context, ids: List<String>) = ids.sumOf { count(context, it) }
    fun possible(ids: List<String>) = ids.size * SoundActivity.entries.size
}
