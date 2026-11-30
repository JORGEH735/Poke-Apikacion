package com.gioro.pokeapicacion.data.local

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class VersionDescription(
    val version: String,
    val language: String,
    val description: String
)

class Converters {
    private val gson = Gson()
    @RequiresApi(Build.VERSION_CODES.O)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    @TypeConverter
    fun fromVersionDescriptionList(value: List<VersionDescription>?): String {
        val gson = Gson()
        val type = object : TypeToken<List<VersionDescription>>() {}.type
        return gson.toJson(value, type)
    }

    @TypeConverter
    fun toVersionDescriptionList(value: String): List<VersionDescription> {
        val gson = Gson()
        val type = object : TypeToken<List<VersionDescription>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.format(dateFormatter)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it, dateFormatter) }
    }
}