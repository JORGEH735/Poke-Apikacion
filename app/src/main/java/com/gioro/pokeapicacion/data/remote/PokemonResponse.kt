package com.gioro.pokeapicacion.data.remote

data class PokemonListResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonSimpleResult>
)

data class PokemonSimpleResult(
    val name: String,
    val url: String
)