package com.gioro.pokeapicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gioro.pokeapicacion.data.local.entity.Ability
import kotlinx.coroutines.flow.Flow

@Dao
interface IAbilityDao {
    @Query("SELECT * FROM abilities")
    suspend fun getAll(): List<Ability>

    @Query("SELECT * FROM abilities WHERE id = :id")
    suspend fun getById(id: Int): Ability?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(ability: Ability)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(abilities: List<Ability>)

    @Update
    suspend fun update(ability: Ability)

    @Delete
    suspend fun delete(ability: Ability)

    @Query("DELETE FROM abilities")
    suspend fun deleteAll()
}