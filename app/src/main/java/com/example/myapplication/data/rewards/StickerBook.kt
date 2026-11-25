package com.example.myapplication.data.rewards

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.core.content.edit
import com.example.myapplication.R

/**
 * Sticker collection earned by finishing activities (same list and order as iOS
 * StickerBook.swift). Stored only on the device — nothing is sent anywhere.
 */
object StickerBook {

    data class Sticker(val name: String, @DrawableRes val image: Int)

    val all: List<Sticker> = listOf(
        Sticker("lion", R.drawable.lion), Sticker("tiger", R.drawable.tiger),
        Sticker("elephant", R.drawable.elephant), Sticker("monkey", R.drawable.monkey),
        Sticker("rabbit", R.drawable.rabbit), Sticker("bear", R.drawable.bear),
        Sticker("owl", R.drawable.owl), Sticker("panda", R.drawable.panda),
        Sticker("giraffe", R.drawable.giraffe), Sticker("zebra", R.drawable.zebra),
        Sticker("fox", R.drawable.fox), Sticker("turtle", R.drawable.turtle),
        Sticker("parrot", R.drawable.parrot), Sticker("bee", R.drawable.bee),
        Sticker("butterfly", R.drawable.butterfly), Sticker("pig", R.drawable.pig),
        Sticker("cow", R.drawable.cow), Sticker("horse", R.drawable.horse),
        Sticker("goat", R.drawable.goat), Sticker("duck", R.drawable.duck),
        Sticker("frog", R.drawable.frog), Sticker("penguin", R.drawable.penguin),
        Sticker("cat", R.drawable.cat), Sticker("dog", R.drawable.dog),
        Sticker("fish", R.drawable.fish), Sticker("sheep", R.drawable.sheep),
        Sticker("camel", R.drawable.camel), Sticker("deer", R.drawable.deer),
        Sticker("kangaroo", R.drawable.kangaroo), Sticker("koala", R.drawable.koala),
        Sticker("squirrel", R.drawable.squirrel), Sticker("snail", R.drawable.snail),
        Sticker("octopus", R.drawable.octopus), Sticker("peacock", R.drawable.peacock),
        Sticker("hen", R.drawable.hen), Sticker("flamingo", R.drawable.flamingo),
        Sticker("unicorn", R.drawable.unicorn), Sticker("dinosaur", R.drawable.dinosaur),
        Sticker("apple", R.drawable.apple), Sticker("banana", R.drawable.banana),
    )

    private const val PREFS = "sticker_book"
    private const val KEY_OWNED = "owned"

    fun owned(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_OWNED, emptySet()).orEmpty()

    /** Gives one sticker the child doesn't have yet; null once the book is full. */
    fun awardNext(context: Context): Sticker? {
        val have = owned(context)
        val sticker = all.filter { it.name !in have }.randomOrNull() ?: return null
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putStringSet(KEY_OWNED, have + sticker.name)
        }
        return sticker
    }
}
