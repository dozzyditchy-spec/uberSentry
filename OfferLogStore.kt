package com.ridesentry.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfferLogStore {
    private const val PREFS_NAME = "ridesentry_logs"
    private const val KEY_HISTORY = "history"

    fun append(context: Context, message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$timestamp] $message"
        val existing = getAll(context).toMutableList()
        existing.add(0, line)
        val trimmed = existing.take(25)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HISTORY, trimmed.joinToString("\n"))
            .apply()
    }

    fun getAll(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, "")
            .orEmpty()
        return if (raw.isBlank()) emptyList() else raw.lines()
    }
}
