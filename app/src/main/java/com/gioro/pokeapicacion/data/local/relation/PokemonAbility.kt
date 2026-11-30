package com.gioro.pokeapicacion.data.local.relation

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.gioro.pokeapicacion.data.local.entity.Ability
import com.gioro.pokeapicacion.data.local.entity.Pokemon

@Entity(
    tableName = "pokemon_ability_join",
    primaryKeys = ["pokemon_id", "ability_id"],
    foreignKeys = [
        ForeignKey(
            entity = Pokemon::class,
            parentColumns = ["id"],
            childColumns = ["pokemon_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Ability::class,
            parentColumns = ["id"],
            childColumns = ["ability_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["pokemon_id"]),
        Index(value = ["ability_id"])
    ]
)
data class PokemonAbility(
    @ColumnInfo(name = "pokemon_id") val pokemonId: Int,
    @ColumnInfo(name = "ability_id") val abilityId: Int
)