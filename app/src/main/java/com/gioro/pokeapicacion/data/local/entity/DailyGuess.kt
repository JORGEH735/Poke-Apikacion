package com.gioro.pokeapicacion.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_guesses",
    foreignKeys = [
        ForeignKey(
            entity = PokemonDaily::class,
            parentColumns = ["id"],
            childColumns = ["daily_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["daily_id"])]
)
data class DailyGuess(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "daily_id") val dailyId: Int,
    @ColumnInfo(name = "pokemon_id") val pokemonId: Int
)