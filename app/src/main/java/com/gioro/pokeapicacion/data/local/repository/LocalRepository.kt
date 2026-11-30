package com.gioro.pokeapicacion.data.local.repository

import android.content.Context
import com.gioro.pokeapicacion.data.local.AppDataBase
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
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class LocalRepository(appContext: Context) {
    private val db: AppDataBase = AppDataBase.Companion.getDatabase(appContext)

    fun getAllPokemons(): Flow<List<PopulatedPokemon>> = db.pokemonDao().getAll()

    suspend fun getPokemonById(id: Int) = db.pokemonDao().getById(id)

    suspend fun getPokemonsByIds(ids: List<Int>) = db.pokemonDao().getPokemonsByIds(ids)

    suspend fun insertPokemon(pokemon: Pokemon) = db.pokemonDao().insert(pokemon)

    suspend fun insertAllPokemons(pokemons: List<Pokemon>) = db.pokemonDao().insertAll(pokemons)

    suspend fun insertPokemonColors(join: List<PokemonColor>) = db.pokemonDao().insertPokemonColors(join)

    suspend fun insertPokemonTypes(join: List<PokemonType>) = db.pokemonDao().insertPokemonTypes(join)

    suspend fun insertPokemonAbilities(join: List<PokemonAbility>) = db.pokemonDao().insertPokemonAbilities(join)

    suspend fun insertAllAbilities(abilities: List<Ability>) = db.abilityDao().insertAll(abilities)

    suspend fun insertColor(color: Color) = db.colorDao().insert(color)

    suspend fun getAllTypes() = db.typeDao().getAll()

    suspend fun insertAllTypes(types: List<Type>) = db.typeDao().insertAll(types)

    suspend fun getPokemonDailyById(id: Int) = db.pokemonDailyDao().getPokemonById(id)

    suspend fun getPokemonByDate(date: LocalDate) = db.pokemonDailyDao().getPokemonByDate(date)

    suspend fun insertPokemonDaily(pokemonDaily: PokemonDaily): Long {
        return db.pokemonDailyDao().insert(pokemonDaily)
    }

    suspend fun updatePokemonDaily(pokemonDaily: PokemonDaily) = db.pokemonDailyDao().update(pokemonDaily)

    suspend fun insertDailyGuess(guess: DailyGuess) = db.pokemonDailyDao().insertGuess(guess)

    suspend fun getGuessesForDaily(dailyId: Int) = db.pokemonDailyDao().getGuessesForDaily(dailyId)

    suspend fun getPokemonByName(name: String): PopulatedPokemon? { return db.pokemonDao().getPokemonByName(name) }
}