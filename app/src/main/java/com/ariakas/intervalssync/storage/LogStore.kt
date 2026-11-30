package com.ariakas.intervalssync.storage

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogStore(
    context: Context
) {

    private val prefs =
        context.getSharedPreferences(
            "logs",
            Context.MODE_PRIVATE
        )

    fun add(message: String) {
        val current = read()

        val timestamp =
            SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
            ).format(Date())

        val line =
            "[$timestamp] $message"

        val updated =
            if (current.isBlank()) {
                line
            } else {
                "$current\n$line"
            }

        prefs.edit()
            .putString("content", updated)
            .apply()
    }

    fun read(): String {
        return prefs.getString(
            "content",
            "Sin registros."
        ) ?: "Sin registros."
    }

    fun clear() {
        prefs.edit()
            .remove("content")
            .apply()
    }
}
