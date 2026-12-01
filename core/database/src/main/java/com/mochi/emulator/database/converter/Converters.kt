package com.mochi.emulator.database.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mochi.emulator.common.model.ConsoleType
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val gson = Gson()
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromConsoleTypeList(value: List<ConsoleType>?): String? {
        return value?.let { json.encodeToString(ConsoleType.serializer(), it) }
    }

    @TypeConverter
    fun toConsoleTypeList(value: String?): List<ConsoleType>? {
        return value?.let { json.decodeFromString(ConsoleType.serializer(), it) }
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let { gson.fromJson(it, object : TypeToken<List<String>>() {}.type) }
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String>? {
        return value?.let { gson.fromJson(it, object : TypeToken<Map<String, String>>() {}.type) }
    }

    @TypeConverter
    fun fromAny(value: Any?): String? {
        return value?.let { gson.toJson(it) }
    }
}