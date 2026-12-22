package com.example.myapplication.main.common

/** Stand-in emoji for Phonics words whose picture file has not been added yet. Same as iOS PhonicsWordPicture. */
object PhonicsStandIn {
    private val map = mapOf(
        "brush" to "🖌️",
        "clap" to "👏",
        "crab" to "🦀",
        "flag" to "🚩",
        "glue" to "🧴",
        "grass" to "🌿",
        "prize" to "🏆",
        "scan" to "🔍",
        "skip" to "🤸",
        "sled" to "🛷",
        "smile" to "😊",
        "snap" to "🫰",
        "spin" to "🌀",
        "twig" to "🌱",
        "twin" to "👯",
        "belt" to "🥋",
        "bulk" to "📦",
        "cold" to "🥶",
        "desk" to "🪑",
        "dust" to "🧹",
        "help" to "🆘",
        "hunt" to "🏹",
        "left" to "⬅️",
        "mask" to "😷",
        "milk" to "🥛",
        "sand" to "🏖️",
        "chest" to "🧰",
        "chip" to "🍟",
        "chop" to "🪓",
        "phantom" to "👻",
        "quest" to "🗺️",
        "quick" to "⚡",
        "shed" to "🛖",
        "shell" to "🐚",
        "thin" to "📏",
        "think" to "🤔",
        "thumb" to "👍",
        "when" to "⏰",
        "which" to "❓",
        "whip" to "🪢",
        "badge" to "🎖️",
        "bank" to "🏦",
        "bridge" to "🌉",
        "catch" to "🥎",
        "fridge" to "🧊",
        "fudge" to "🍫",
        "honk" to "🚗",
        "judge" to "⚖️",
        "match" to "🔥",
        "patch" to "🩹",
        "pink" to "🩷",
        "sink" to "🚰",
        "tank" to "🪖",
        "witch" to "🧙",
        "bed" to "🛏️",
        "bug" to "🐛",
        "cod" to "🐟",
        "cub" to "🐻",
        "den" to "🕳️",
        "fin" to "🦈",
        "hog" to "🐗",
        "lip" to "👄",
        "log" to "🪵",
        "mop" to "🧽",
        "pin" to "📌",
        "tub" to "🛁",
        "win" to "🥇"
    )

    /** Words that cannot be an Android drawable name (reserved Java keyword) get a `_pic` suffix. */
    private val reservedDrawableNames = setOf("catch")

    /** Pictures shared with the grammar screens, which ship them under a prefixed name (iOS uses the plain word). */
    private val sharedDrawables: Map<String, String> = buildMap {
        listOf("big", "blue", "happy", "red", "sad", "short", "tall").forEach { put(it, "adjective_$it") }
        listOf("he", "it", "she", "them", "they", "we").forEach { put(it, "pronoun_$it") }
        listOf("jump", "play", "read", "run", "sing", "swim", "write").forEach { put(it, "action_$it") }
    }

    /** The drawable resource name for a word's picture, e.g. "catch" -> "catch_pic", "big" -> "adjective_big". */
    fun drawableName(word: String): String =
        sharedDrawables[word] ?: if (word in reservedDrawableNames) "${word}_pic" else word

    fun of(imageName: String): String = map[imageName] ?: "⭐"

    /** True when a stand-in emoji exists for this word. */
    fun has(imageName: String): Boolean = map.containsKey(imageName)
}
