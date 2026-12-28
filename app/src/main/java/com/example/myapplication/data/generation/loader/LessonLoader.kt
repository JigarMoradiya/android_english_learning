package com.example.myapplication.data.generation.loader

import android.content.Context
import android.util.Log
import com.example.myapplication.data.model.ReadSentenceItemNew
import com.example.myapplication.data.model.SentenceLevel
import com.example.myapplication.data.model.SentenceUnit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object LessonLoader {

    private val cache = java.util.concurrent.ConcurrentHashMap<String, List<ReadSentenceItemNew>>()   // also filled from the warm-up thread

    fun load(context: Context, unit: SentenceUnit, level: SentenceLevel): List<ReadSentenceItemNew> {

        val unitName = unit.name.lowercase()
        val levelName = level.name.lowercase()
        val fileName = "${unitName}_${levelName}.json"
        // ✅ Return cached data
        cache[fileName]?.let {
            return it
        }

        return try {
            val jsonString = context.assets
                .open("sentences_${levelName}/$fileName") // 👈 your folder
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<List<ReadSentenceItemNew>>() {}.type
            val lessons: List<ReadSentenceItemNew> = Gson().fromJson<List<ReadSentenceItemNew>>(jsonString, type)
                .map { it.copy(level = level,unit = unit) }

            cache[fileName] = lessons
            Log.d("LessonLoader", "✅ Loaded ${lessons.size} lessons from $fileName")

            lessons

        } catch (e: Exception) {
            Log.e("LessonLoader", "❌ Error loading $fileName", e)
            emptyList()
        }
    }

    /** Reads the sentence files ahead of time, off the screen's thread: the first sentence page froze while it did. */
    fun warmUp(context: Context) {
        kotlin.concurrent.thread(name = "lessons", priority = Thread.MIN_PRIORITY) {
            listOf(SentenceLevel.EASY, SentenceLevel.MEDIUM).forEach { loadAllUnits(context, it) }
        }
    }

    fun loadAllUnits(
        context: Context,
        level: SentenceLevel
    ): List<ReadSentenceItemNew> {

        val allLessons = mutableListOf<ReadSentenceItemNew>()
        SentenceUnit.entries.forEach { unit ->
            val lessons = load(context, unit = unit,level = level)
            allLessons.addAll(lessons)
        }

        return allLessons
    }
}