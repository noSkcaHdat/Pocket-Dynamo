package com.pocketdynamo.util

import android.content.Context
import org.json.JSONArray
import java.time.LocalDate

object QuoteLoader {
    private var cache: List<String>? = null

    fun all(context: Context): List<String> {
        if (cache != null) return cache!!
        return try {
            val json = context.assets.open("quotes.json").bufferedReader().readText()
            val array = JSONArray(json)
            (0 until array.length()).map { array.getString(it) }.also { cache = it }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun random(context: Context): String {
        val quotes = all(context)
        if (quotes.isEmpty()) return "Stay focused and keep going!"
        val index = (LocalDate.now().toEpochDay() % quotes.size).toInt()
        return quotes[index]
    }
}
