package com.gioro.pokeapicacion.data.local.dao


import com.gioro.pokeapicacion.data.local.entity.Pokemon
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import com.gioro.pokeapicacion.data.local.relation.PokemonAbility
import com.gioro.pokeapicacion.data.local.relation.PokemonColor
import com.gioro.pokeapicacion.data.local.relation.PokemonType
import kotlinx.coroutines.flow.Flow
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface IPokemonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pokemon: Pokemon)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(pokemons: List<Pokemon>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPokemonColors(join: List<PokemonColor>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPokemonTypes(join: List<PokemonType>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPokemonAbilities(join: List<PokemonAbility>)

    @Update
    suspend fun update(pokemon: Pokemon)

    @Transaction
    @Query("SELECT * FROM pokemons")
    fun getAll(): Flow<List<PopulatedPokemon>>

    @Transaction
    @Query("SELECT * FROM pokemons WHERE id = :id")
    suspend fun getById(id: Int): PopulatedPokemon?

    @Transaction
    @Query("SELECT * FROM pokemons WHERE name LIKE '%' || :search || '%'")
    fun searchPokemon(search: String): List<PopulatedPokemon>

    @Transaction
    @Query("SELECT * FROM pokemons WHERE id IN (:ids)")
    fun getPokemonsByIds(ids: List<Int>): List<PopulatedPokemon>

    @Transaction
    @Query("SELECT * FROM pokemons WHERE name = :name LIMIT 1")
    suspend fun getPokemonByName(name: String): PopulatedPokemon?
}