package com.example.myapplication.main.age_group.phonics.sound_groups

// One little story for each sound group, written only with sounds learnt by then
// (plus "a", "the" and "is"). Every word has a recording. Keep identical to iOS SoundStoryData.swift.

/** How a picture in a story moves. */
enum class StoryMove { STILL, BOB, HOP, RUN, SPIN }

/** A picture on a story page: centre as fractions of the scene, size as a fraction of its width. */
data class Sprite(val name: String, val x: Float, val y: Float, val size: Float, val move: StoryMove = StoryMove.BOB)

data class StoryPage(val text: String, val sprites: List<Sprite>, val art: SoundArt? = null)

data class Story(val group: Int, val title: String, val art: SoundArt, val pages: List<StoryPage>)

object SoundStoryData {
    private fun p(text: String, vararg sprites: Sprite, art: SoundArt? = null) = StoryPage(text, sprites.toList(), art)
    private fun s(name: String, x: Float, y: Float, size: Float, move: StoryMove = StoryMove.BOB) = Sprite(name, x, y, size, move)

    val stories = listOf(
        Story(1, "Ant in a tin", SoundArt.GARDEN, listOf(
            p("An ant sat in a tin.", s("ant", .50f, .43f, .36f), s("tin", .50f, .69f, .52f, StoryMove.STILL)),
            p("Tap, tap, tap the tin.", s("tin", .42f, .66f, .52f, StoryMove.HOP), s("ant", .79f, .76f, .28f)),
            p("Spin, ant, spin!", s("ant", .50f, .55f, .58f, StoryMove.SPIN)),
            p("Nap, ant, nap.", s("ant", .44f, .68f, .52f, StoryMove.STILL), s("nap", .74f, .34f, .26f)),
        )),
        Story(2, "The hen and the hat", SoundArt.FARM, listOf(
            p("A hen sat in a den.", s("hen", .50f, .65f, .58f)),
            p("The hen has a hat.", s("hen", .46f, .66f, .56f, StoryMove.STILL), s("hat", .57f, .36f, .30f, StoryMove.STILL)),
            p("A rat ran at the hat!", s("hen", .28f, .66f, .46f), s("hat", .36f, .42f, .24f), s("rat", .76f, .70f, .40f, StoryMove.RUN)),
            p("The hen ran and ran.", s("rat", .20f, .76f, .28f, StoryMove.RUN), s("hen", .60f, .66f, .52f, StoryMove.RUN)),
        )),
        Story(3, "The dog and the bug", SoundArt.JUNGLE, listOf(
            p("A dog sat on a log.", s("log", .50f, .80f, .76f, StoryMove.STILL), s("dog", .50f, .52f, .52f, StoryMove.STILL)),
            p("A big bug sat on the dog.", s("dog", .46f, .66f, .58f, StoryMove.STILL), s("bug", .62f, .30f, .26f)),
            p("The dog ran and ran.", s("dog", .50f, .66f, .56f, StoryMove.RUN), s("bug", .56f, .30f, .22f, StoryMove.RUN)),
            p("Plop! The bug is in the mud.", s("mud", .56f, .82f, .60f, StoryMove.STILL), s("bug", .56f, .71f, .28f, StoryMove.HOP), s("dog", .20f, .66f, .36f)),
        )),
        Story(4, "The goat on the boat", SoundArt.HARBOR, listOf(
            p("A goat got on a boat.", s("goat", .48f, .44f, .44f), s("boat", .50f, .72f, .66f)),
            p("Rain hit the goat.", s("goat", .50f, .68f, .54f, StoryMove.STILL), s("rain", .50f, .26f, .40f, StoryMove.HOP)),
            p("The goat got a coat.", s("goat", .36f, .66f, .52f), s("coat", .76f, .68f, .36f, StoryMove.HOP)),
            p("The goat is not sad.", s("rainbow", .50f, .34f, .70f, StoryMove.STILL), s("goat", .50f, .68f, .52f, StoryMove.HOP)),
        )),
        Story(5, "The pig and the hat", SoundArt.SKY, listOf(
            p("A pig sat in a van.", s("pig", .50f, .49f, .42f), s("van", .50f, .70f, .66f, StoryMove.STILL)),
            p("The pig has a big hat.", s("pig", .45f, .68f, .60f, StoryMove.STILL), s("hat", .60f, .46f, .36f, StoryMove.STILL)),
            p("The wind took the hat!", s("pig", .30f, .72f, .46f), s("wind", .42f, .34f, .30f, StoryMove.RUN), s("hat", .72f, .28f, .36f, StoryMove.RUN)),
            p("The hat is on the moon!", s("moon", .50f, .50f, .66f, StoryMove.STILL), s("hat", .46f, .20f, .38f), art = SoundArt.SPACE),
        )),
        Story(6, "The fox and the fish", SoundArt.PIRATES, listOf(
            p("A fox sat on a ship.", s("fox", .42f, .36f, .40f), s("ship", .52f, .68f, .70f)),
            p("The fox got a big fish.", s("fox", .33f, .66f, .52f), s("fish", .73f, .62f, .46f, StoryMove.HOP)),
            p("Splash! The fish swam off.", s("fox", .24f, .70f, .42f, StoryMove.STILL), s("splash", .58f, .76f, .32f, StoryMove.HOP), s("fish", .72f, .52f, .40f, StoryMove.RUN)),
            p("The wet fox has a chip.", s("fox", .42f, .66f, .56f), s("splash", .50f, .28f, .24f), s("chip", .77f, .74f, .30f, StoryMove.HOP)),
        )),
        Story(7, "The queen's star", SoundArt.CASTLE, listOf(
            p("The queen sat in a car.", s("queen", .50f, .48f, .48f), s("car", .50f, .72f, .62f, StoryMove.STILL)),
            p("The car is out in the dark.", s("moon", .80f, .20f, .24f), s("car", .46f, .70f, .60f, StoryMove.RUN), art = SoundArt.SPACE),
            p("The queen can see a star.", s("queen", .30f, .66f, .54f), s("star", .73f, .28f, .32f, StoryMove.HOP), art = SoundArt.SPACE),
            p("The star is in the jar!", s("star", .50f, .66f, .36f), s("jar", .50f, .60f, .64f, StoryMove.STILL), art = SoundArt.SPACE),
            p("The star lit up the park.", s("star", .50f, .24f, .34f, StoryMove.SPIN), s("queen", .50f, .71f, .46f, StoryMove.HOP)),
        )),
    )

    /**
     * Pages with a full-sentence recording (`story_voice/story_voice_<story>_<page>`): when each word
     * starts, in seconds, so the highlight follows the voice. Other pages are read word by word.
     */
    val voice: Map<String, List<Float>> = mapOf(
        "1_1" to listOf(0.05f, 0.33f, 0.70f, 1.11f, 1.30f, 1.43f),
        "1_2" to listOf(0.06f, 0.74f, 1.40f, 1.72f, 1.86f),
        "1_3" to listOf(0.08f, 0.75f, 1.20f),
        "1_4" to listOf(0.10f, 0.98f, 1.60f),
    )

    fun story(group: Int): Story = stories.firstOrNull { it.group == group } ?: stories.first()

    /** Said plainly in their own colour: they cannot be sounded out yet. */
    val tricky = setOf("a", "the", "is")
}
