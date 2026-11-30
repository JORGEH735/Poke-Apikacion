package com.gioro.pokeapicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gioro.pokeapicacion.data.local.entity.DailyGuess
import com.gioro.pokeapicacion.data.local.entity.PokemonDaily
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface IPokemonDailyDao {
    @Query("SELECT * FROM pokemon_daily")
    suspend fun getAll(): List<PokemonDaily>

    @Query("SELECT * FROM pokemon_daily WHERE id = :id")
    suspend fun getById(id: Int): PokemonDaily?

    @Query("SELECT * FROM pokemon_daily WHERE pokemon_id = :id NOT IN (SELECT pokemon_id FROM pokemon_daily)")
    suspend fun getPokemonById(id: Int): PokemonDaily?

    @Query("SELECT * FROM pokemon_daily WHERE date = :date")
    suspend fun getPokemonByDate(date: LocalDate): PokemonDaily?

    @Insert
    suspend fun insert(pokemonDaily: PokemonDaily): Long

    @Insert
    suspend fun insertAll(pokemonDailies: List<PokemonDaily>)

    @Update
    suspend fun update(pokemonDaily: PokemonDaily)

    @Delete
    suspend fun delete(pokemonDaily: PokemonDaily)

    @Query("DELETE FROM pokemon_daily")
    suspend fun deleteAll()

    @Insert
    suspend fun insertGuess(guess: DailyGuess)

    @Query("SELECT * FROM daily_guesses WHERE daily_id = :dailyId ORDER BY id DESC")
    suspend fun getGuessesForDaily(dailyId: Int): List<DailyGuess>
}