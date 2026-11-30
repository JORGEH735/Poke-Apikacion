package com.gioro.pokeapicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gioro.pokeapicacion.data.local.entity.Color
import kotlinx.coroutines.flow.Flow

@Dao
interface IColorDao {
    @Query("SELECT * FROM colors")
    suspend fun getAll(): List<Color>

    @Query("SELECT * FROM colors WHERE id = :id")
    suspend fun getById(id: Int): Color?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(color: Color)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(colors: List<Color>)

    @Update
    suspend fun update(color: Color)

    @Delete
    suspend fun delete(color: Color)

    @Query("DELETE FROM colors")
    suspend fun deleteAll()
}