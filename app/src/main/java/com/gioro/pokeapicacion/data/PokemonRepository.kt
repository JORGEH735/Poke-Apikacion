package com.gioro.pokeapicacion.data

import com.gioro.pokeapicacion.data.local.VersionDescription
import com.gioro.pokeapicacion.data.local.entity.Ability
import com.gioro.pokeapicacion.data.local.entity.Color
import com.gioro.pokeapicacion.data.local.entity.DailyGuess
import com.gioro.pokeapicacion.data.local.entity.Pokemon
import com.gioro.pokeapicacion.data.local.entity.PokemonDaily
import com.gioro.pokeapicacion.data.local.entity.Type
import com.gioro.pokeapicacion.data.local.relation.PokemonAbility
import com.gioro.pokeapicacion.data.local.relation.PokemonColor
import com.gioro.pokeapicacion.data.local.relation.PokemonType
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import com.gioro.pokeapicacion.data.local.repository.LocalRepository
import com.gioro.pokeapicacion.data.remote.PokemonDetailDTO
import com.gioro.pokeapicacion.data.remote.PokemonRemoteData
import com.gioro.pokeapicacion.data.remote.PokemonSpeciesDTO
import com.gioro.pokeapicacion.data.remote.RemoteDatasource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale

class PokemonRepository(
    private val localRepository: LocalRepository,
    private val remoteDs: RemoteDatasource
) {

    fun getAllPokemon(): Flow<List<PopulatedPokemon>> = localRepository.getAllPokemons()

    suspend fun getPokemonByDate(date: LocalDate) = localRepository.getPokemonByDate(date)

    suspend fun insertPokemonDaily(pokemonDaily: PokemonDaily): Long {
        return localRepository.insertPokemonDaily(pokemonDaily)
    }

    suspend fun updatePokemonDaily(pokemonDaily: PokemonDaily) = localRepository.updatePokemonDaily(pokemonDaily)

    suspend fun fetchAndSavePokemonList(limit: Int, offset: Int) {
        withContext(Dispatchers.IO) {
            val listResponse = remoteDs.getPokemonList(limit, offset)

            val pokemonEntities = listResponse?.results?.mapNotNull { simplePokemon ->
                val id = simplePokemon.url.extractIdFromUrl()
                if (id != 0) {
                    Pokemon(
                        id = id,
                        name = simplePokemon.name,
                        height = 0,
                        weight = 0,
                        species = "Unknown",
                        habitat = "Unknown",
                        stage_evolution = 1
                    )
                } else null
            }

            if (!pokemonEntities.isNullOrEmpty()) {
                localRepository.insertAllPokemons(pokemonEntities)
            }
        }
    }

    suspend fun getPokemonDetail(id: Int): PopulatedPokemon? {
        return withContext(Dispatchers.IO) {
            val localData = localRepository.getPokemonById(id)

            if (localData != null && localData.pokemon.height != 0) {
                return@withContext localData
            } else {
                fetchFullPokemonDataAndSave(id)
                return@withContext localRepository.getPokemonById(id)
            }
        }
    }

    private suspend fun fetchFullPokemonDataAndSave(id: Int) {
        try {
            val pokemonResponse = remoteDs.getPokemonDetail(id)
            val speciesResponse = remoteDs.getPokemonSpecies(id)

            if (pokemonResponse != null && speciesResponse != null) {
                var stage = 1
                if (speciesResponse.evolvesFrom != null) {
                    stage = 2
                    val parentId = speciesResponse.evolvesFrom.url.extractIdFromUrl()
                    val parentSpecies = remoteDs.getPokemonSpecies(parentId)
                    if (parentSpecies?.evolvesFrom != null) {
                        stage = 3
                    }
                }

                val remoteData = mapResponsesToEntities(pokemonResponse, speciesResponse, stage)
                saveToDatabase(remoteData)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun saveToDatabase(data: PokemonRemoteData) {
        if (data.color != null) localRepository.insertColor(data.color)
        if (data.types.isNotEmpty()) localRepository.insertAllTypes(data.types)
        if (data.abilities.isNotEmpty()) localRepository.insertAllAbilities(data.abilities)

        localRepository.insertPokemon(data.pokemon)

        data.color?.let {
            val join = PokemonColor(pokemonId = data.pokemon.id, colorId = it.id)
            localRepository.insertPokemonColors(listOf(join))
        }

        val typeJoins = data.types.map { type ->
            PokemonType(pokemonId = data.pokemon.id, typeId = type.id)
        }
        localRepository.insertPokemonTypes(typeJoins)

        val abilityJoins = data.abilities.map { ability ->
            PokemonAbility(pokemonId = data.pokemon.id, abilityId = ability.id)
        }
        localRepository.insertPokemonAbilities(abilityJoins)
    }

    private fun mapResponsesToEntities(
        detail: PokemonDetailDTO,
        species: PokemonSpeciesDTO,
        evolutionStage: Int
    ): PokemonRemoteData {

        val colorId = species.color?.url?.extractIdFromUrl() ?: 0
        val colorEntity = if (colorId != 0) {
            Color(id = colorId, name = species.color?.name ?: "unknown")
        } else null

        val typeEntities = detail.types.map { slot ->
            val typeId = slot.type.url.extractIdFromUrl()
            Type(id = typeId, name = slot.type.name)
        }

        val abilityEntities = detail.abilities.map { slot ->
            val abilityId = slot.ability.url.extractIdFromUrl()
            Ability(
                id = abilityId,
                name = slot.ability.name,
                description = "Desc pending"
            )
        }

        val descriptionList = species.flavorTextEntries
            .filter { it.language.name == "en" }
            .map { entry ->
                val cleanText = entry.flavorText
                    .replace("\n", " ")
                    .replace("\u000c", " ")

                VersionDescription(
                    description = cleanText,
                    language = entry.language.name,
                    version = entry.version.name
                )
            }.distinctBy { it.description }

        val pokemonEntity = Pokemon(
            id = detail.id,
            name = detail.name,
            height = detail.height,
            weight = detail.weight,
            species = species.color?.name ?: "unknown",
            habitat = species.habitat?.name ?: "unknown",
            stage_evolution = evolutionStage,
            descriptions = descriptionList
        )

        return PokemonRemoteData(
            pokemon = pokemonEntity,
            color = colorEntity,
            types = typeEntities,
            abilities = abilityEntities
        )
    }

    private fun String.extractIdFromUrl(): Int {
        return this.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0
    }

    private fun formatVersionName(versionName: String): String {
        return versionName
            .replace("-", " ")
            .split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
    }

    suspend fun getTeamPokemons(ids: List<Int>): List<PopulatedPokemon> {
        return localRepository.getPokemonsByIds(ids)
    }

    suspend fun insertDailyGuess(dailyId: Int, pokemonId: Int) {
        val guess = DailyGuess(dailyId = dailyId, pokemonId = pokemonId)
        localRepository.insertDailyGuess(guess)
    }

    suspend fun getGuessesForDaily(dailyId: Int): List<DailyGuess> {
        return localRepository.getGuessesForDaily(dailyId)
    }

    suspend fun getPokemonDetailByName(name: String): PopulatedPokemon? {
        return withContext(Dispatchers.IO) {
            val localData = localRepository.getPokemonByName(name)
            if (localData != null && localData.pokemon.height != 0) {
                return@withContext localData
            } else {
                return@withContext localData
            }
        }
    }
}