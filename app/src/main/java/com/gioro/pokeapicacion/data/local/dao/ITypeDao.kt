package com.gioro.pokeapicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gioro.pokeapicacion.data.local.entity.Type
import kotlinx.coroutines.flow.Flow

@Dao
interface ITypeDao {
    @Query("SELECT * FROM types")
    suspend fun getAll(): List<Type>

    @Query("SELECT * FROM types WHERE id = :id")
    suspend fun getById(id: Int): Type?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(type: Type)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(types: List<Type>)

    @Update
    suspend fun update(type: Type)

    @Delete
    suspend fun delete(type: Type)

    @Query("DELETE FROM types")
    suspend fun deleteAll()
}