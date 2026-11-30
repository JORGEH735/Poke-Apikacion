package com.gioro.pokeapicacion.data.local

import android.content.Context
import androidx.core.content.edit

class UserPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("pokedex_prefs", Context.MODE_PRIVATE)

    fun saveUser(name: String, imageUri: String) {
        prefs.edit {
            putString("user_name", name)
            putString("user_image", imageUri)
            putBoolean("is_first_time", false)
        }
    }

    fun getUserName(): String = prefs.getString("user_name", "Trainer") ?: "Trainer"
    fun getUserImage(): String? = prefs.getString("user_image", null)
    fun isFirstTime(): Boolean = prefs.getBoolean("is_first_time", true)

    fun saveTeam(teamIds: Set<String>) {
        prefs.edit {
            putStringSet("saved_team", teamIds)
        }
    }

    fun getTeam(): Set<String> {
        return prefs.getStringSet("saved_team", emptySet()) ?: emptySet()
    }

    fun saveThemeColor(color: Int) {
        prefs.edit { putInt("theme_color", color) }
    }

    fun getThemeColor(): Int {
        return prefs.getInt("theme_color", -3268079)
    }

}