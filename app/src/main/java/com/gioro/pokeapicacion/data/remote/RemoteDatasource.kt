package com.gioro.pokeapicacion.data.remote

class RemoteDatasource(private val apiService: PokeApiService) {

    suspend fun getPokemonDetail(id: Int): PokemonDetailDTO? {
        val response = apiService.getPokemonDetail(id)
        if (response.isSuccessful) {
            return response.body()
        }
        return null
    }

    suspend fun getPokemonSpecies(id: Int): PokemonSpeciesDTO? {
        val response = apiService.getPokemonSpecies(id)
        if (response.isSuccessful) {
            return response.body()
        }
        return null
    }

    suspend fun getPokemonList(limit: Int, offset: Int): PokemonListResponse? {
        val response = apiService.getPokemonList(limit, offset)
        if (response.isSuccessful) {
            return response.body()
        }
        return null
    }
}