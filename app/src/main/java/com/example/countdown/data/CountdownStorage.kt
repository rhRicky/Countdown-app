package com.example.countdown.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

object CountdownStorage {
    private const val FILE_NAME = "countdowns.json"

    fun read(context: Context): List<CountdownItem> {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return emptyList()
            Json.decodeFromString(file.readText())
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun write(context: Context, items: List<CountdownItem>) {
        val file = File(context.filesDir, FILE_NAME)
        file.writeText(Json.encodeToString(items))
    }
}
