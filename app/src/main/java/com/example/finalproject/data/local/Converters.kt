package com.example.finalproject.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// SQLite can't store a List<String>, so Room saves it as JSON text: ["A","B","C","D"].
// JSON is safer than joining with commas, because an option can contain a comma.
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString(value)
}
