package com.example.myapplication.main.age_group.phonics.sound_groups

import androidx.compose.ui.graphics.Color

// After the seven sound groups: other spellings of the same sounds, then the tricky words.
// Keep identical to iOS SoundExtraData.swift.

/** A word and the way it writes the sound; "a_e" is a split spelling (c-a-k-e). */
data class SpellingWord(val word: String, val spelling: String) {
    /** Which letters of the word make the sound. */
    val marks: List<Int> get() = when {
        spelling.contains('_') -> listOf(word.indexOf(spelling.first()), word.lastIndexOf(spelling.last()))
        else -> {
            val at = if (spelling == "y") word.lastIndexOf(spelling) else word.indexOf(spelling)
            (at until at + spelling.length).toList()
        }
    }
}

/** One sound and its different spellings; [id] also keys its stars. */
data class SpellingSound(
    val id: String,
    val sound: String,
    val words: List<SpellingWord>,
    /** The new spelling the child traces. */
    val trace: String,
    /** Distractor pictures that would also have this sound. */
    val avoid: List<String> = emptyList()
) {
    val spellings: List<String> get() = words.map { it.spelling }.distinct()
    val others: List<String> get() = spellings.filter { it != sound }

    /** The asset for the bare sound. */
    val clip: String get() = if (sound.length == 1) "phonics_letter/sound_$sound" else "phonics_word/$sound"

    /** Pictures for "Find it": the sound's words mixed up to six with ones that do not have it. */
    fun findCards(): List<String> {
        val pool = listOf("dog", "cat", "pig", "drum", "hat", "egg", "net", "bus", "fish", "ball", "sun", "nest", "moon", "van")
        val targets = words.map { it.word }
        return (targets + pool.filter { it !in avoid && it !in targets }.shuffled().take(6 - targets.size)).shuffled()
    }
}

data class SpellingGroup(val number: Int, val sounds: List<SpellingSound>, val color: Color, val lip: Color, val theme: SoundTheme)

data class TrickySet(val number: Int, val words: List<String>, val color: Color, val lip: Color, val theme: SoundTheme) {
    val id: String get() = "tricky$number"
}

object SoundExtraData {
    private fun sound(
        sound: String, trace: String, vararg words: Pair<String, String>, avoid: List<String> = emptyList()
    ) = SpellingSound("alt_$sound", sound, words.map { SpellingWord(it.first, it.second) }, trace, avoid)

    val spellingGroups = listOf(
        SpellingGroup(
            1,
            listOf(
                sound("ai", "ay", "train" to "ai", "hay" to "ay", "cake" to "a_e"),
                sound("ue", "ew", "blue" to "ue", "cube" to "u_e", "new" to "ew", avoid = listOf("moon")),
                sound("oa", "ow", "boat" to "oa", "snow" to "ow", "rose" to "o_e"),
                sound("oi", "oy", "oil" to "oi", "boy" to "oy", "toy" to "oy"),
                sound("ie", "igh", "pie" to "ie", "cry" to "y", "kite" to "i_e", "light" to "igh"),
                sound("or", "aw", "corn" to "or", "paw" to "aw", "sauce" to "au", "ball" to "al", avoid = listOf("ball")),
            ),
            Color(0xFF34A853), Color(0xFF23803B),
            SoundTheme("Jungle", SoundArt.JUNGLE, Color(0xFF3E9B4F), Color(0xFF256434), SoundPopStyle.BALLOON, "Pop")
        ),
        SpellingGroup(
            2,
            listOf(
                sound("s", "c", "sun" to "s", "circle" to "c", "ice" to "c", avoid = listOf("sun", "nest", "bus", "fish")),
                sound("ou", "ow", "house" to "ou", "cow" to "ow", "owl" to "ow"),
                sound("j", "g", "jam" to "j", "giraffe" to "g", "bridge" to "dge"),
                sound("ee", "ea", "tree" to "ee", "leaf" to "ea", "baby" to "y"),
                sound("er", "ir", "hammer" to "er", "bird" to "ir", "turtle" to "ur"),
                sound("f", "ph", "fish" to "f", "phone" to "ph", "muffin" to "ff", avoid = listOf("fish")),
            ),
            Color(0xFF3FA9E8), Color(0xFF2580B8),
            SoundTheme("Snow land", SoundArt.SNOW, Color(0xFF4FA8D8), Color(0xFF2C739B), SoundPopStyle.BUBBLE, "Pop")
        ),
    )

    private fun words(list: String) = list.split(" ")

    val trickySets = listOf(
        TrickySet(1, words("I the he she me we be was to do are all"), Color(0xFF8A6CF0), Color(0xFF5B3FC4),
            SoundTheme("Castle", SoundArt.CASTLE, Color(0xFF7A62C9), Color(0xFF4B3691), SoundPopStyle.COIN, "Grab")),
        TrickySet(2, words("you your come some said here there they go no so my"), Color(0xFFE8704A), Color(0xFFB84C2C),
            SoundTheme("Farm", SoundArt.FARM, Color(0xFFC9553D), Color(0xFF8A3422), SoundPopStyle.BALLOON, "Pop")),
        TrickySet(3, words("one by only old like have live give little down what when"), Color(0xFFE5A020), Color(0xFFB07608),
            SoundTheme("Desert", SoundArt.DESERT, Color(0xFFD0892E), Color(0xFF93591A), SoundPopStyle.COIN, "Grab")),
        TrickySet(4, words("why where who which any many more before other were because want"), Color(0xFF2FAE9A), Color(0xFF1D8272),
            SoundTheme("Train ride", SoundArt.STATION, Color(0xFF2E9C86), Color(0xFF1C6A5B), SoundPopStyle.RING, "Catch")),
        TrickySet(5, words("saw put could should would right two four goes does made their"), Color(0xFFF0629A), Color(0xFFC03C72),
            SoundTheme("Candy land", SoundArt.CANDY, Color(0xFFE0659B), Color(0xFFA83C6C), SoundPopStyle.BUBBLE, "Pop")),
        TrickySet(6, words("once upon also of eight love cover after every father always mother"), Color(0xFF6DAA3C), Color(0xFF4C8022),
            SoundTheme("Dino valley", SoundArt.DINO, Color(0xFF7E8F3A), Color(0xFF535F20), SoundPopStyle.CLOUD, "Catch")),
    )

    val spellingIds: List<String> get() = spellingGroups.flatMap { group -> group.sounds.map { it.id } }
    val trickyIds: List<String> get() = trickySets.map { it.id }

    fun spelling(id: String): SpellingSound =
        spellingGroups.flatMap { it.sounds }.firstOrNull { it.id == id } ?: spellingGroups.first().sounds.first()
    fun spellingGroup(id: String): SpellingGroup = spellingGroups.firstOrNull { group -> group.sounds.any { it.id == id } } ?: spellingGroups.first()
    fun tricky(id: String): TrickySet = trickySets.firstOrNull { it.id == id } ?: trickySets.first()
}
