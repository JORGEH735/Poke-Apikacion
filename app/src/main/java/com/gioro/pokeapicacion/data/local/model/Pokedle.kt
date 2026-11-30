package com.gioro.pokeapicacion.data.local.model

import android.content.Context

data class Pokedle(
    val id: Int,
    val name: String,
    val typeOne: String,
    val typeTwo: String?,
    val habitat: String,
    val color: String?,
    val evolutionStage: Int,
    val height: Int,
    val weight: Int,
    val abilities: List<String>,
    val description: String
)
