package com.gioro.pokeapicacion.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.gioro.pokeapicacion.data.local.entity.Ability
import com.gioro.pokeapicacion.data.local.entity.Color
import com.gioro.pokeapicacion.data.local.entity.Pokemon
import com.gioro.pokeapicacion.data.local.entity.Type


data class PopulatedPokemon(
    @Embedded val pokemon: Pokemon,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PokemonColor::class,
            parentColumn = "pokemon_id",
            entityColumn = "color_id"
        )
    )
    val color: Color?,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PokemonType::class,
            parentColumn = "pokemon_id",
            entityColumn = "type_id"
        )
    )
    val types: List<Type>,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PokemonAbility::class,
            parentColumn = "pokemon_id",
            entityColumn = "ability_id"
        )
    )
    val abilities: List<Ability>
)