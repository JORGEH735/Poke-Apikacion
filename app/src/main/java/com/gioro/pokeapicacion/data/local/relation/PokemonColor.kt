package com.gioro.pokeapicacion.data.local.relation

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.gioro.pokeapicacion.data.local.entity.Color
import com.gioro.pokeapicacion.data.local.entity.Pokemon

@Entity(
    tableName = "pokemon_color_join",
    primaryKeys = ["pokemon_id", "color_id"],
    foreignKeys = [
        ForeignKey(
            entity = Pokemon::class,
            parentColumns = ["id"],
            childColumns = ["pokemon_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Color::class,
            parentColumns = ["id"],
            childColumns = ["color_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["pokemon_id"]),
        Index(value = ["color_id"])
    ]
)
data class PokemonColor(
    @ColumnInfo(name = "pokemon_id") val pokemonId: Int,
    @ColumnInfo(name = "color_id") val colorId: Int
)