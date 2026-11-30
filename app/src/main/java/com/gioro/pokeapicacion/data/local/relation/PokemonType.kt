package com.gioro.pokeapicacion.data.local.relation

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.gioro.pokeapicacion.data.local.entity.Pokemon
import com.gioro.pokeapicacion.data.local.entity.Type

@Entity(
    tableName = "pokemon_type_join",
    primaryKeys = ["pokemon_id", "type_id"],
    foreignKeys = [
        ForeignKey(
            entity = Pokemon::class,
            parentColumns = ["id"],
            childColumns = ["pokemon_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Type::class,
            parentColumns = ["id"],
            childColumns = ["type_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["pokemon_id"]),
        Index(value = ["type_id"])
    ]
)
data class PokemonType(
    @ColumnInfo(name = "pokemon_id") val pokemonId: Int,
    @ColumnInfo(name = "type_id") val typeId: Int
)