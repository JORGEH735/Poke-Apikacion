package com.gioro.pokeapicacion.data.remote

fun String.extractIdFromUrl(): Int {
    return this.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0
}