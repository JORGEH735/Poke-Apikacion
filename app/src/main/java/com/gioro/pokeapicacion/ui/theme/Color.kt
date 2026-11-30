package com.gioro.pokeapicacion.ui.theme

import androidx.compose.ui.graphics.Color
import java.util.Locale

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)


fun getTypeColor(type: String?): Color {
    return when (type?.lowercase(Locale.ROOT)) {
        "fire" -> Color(0xFFFD7D24)
        "water" -> Color(0xFF4592C4)
        "grass" -> Color(0xFF9BCC50)
        "electric" -> Color(0xFFEED535)
        "psychic" -> Color(0xFFF366B9)
        "ice" -> Color(0xFF51C4E7)
        "dragon" -> Color(0xFF53A0FD)
        "dark" -> Color(0xFF707070)
        "fairy" -> Color(0xFFFDB9E9)
        "normal" -> Color(0xFFA4ACAF)
        "fighting" -> Color(0xFFD56723)
        "flying" -> Color(0xFF3DC7EF)
        "poison" -> Color(0xFFB97FC9)
        "ground" -> Color(0xFFAB9842)
        "rock" -> Color(0xFFA38C21)
        "bug" -> Color(0xFF729F3F)
        "ghost" -> Color(0xFF7B62A3)
        "steel" -> Color(0xFF9EB7B8)
        else -> Color(0xFFA4ACAF)
    }
}