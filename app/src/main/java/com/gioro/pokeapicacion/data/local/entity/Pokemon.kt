package com.gioro.pokeapicacion.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gioro.pokeapicacion.data.local.VersionDescription

@Entity(tableName = "pokemons")
data class Pokemon(
    @PrimaryKey() var id: Int,
    @ColumnInfo(name = "name") var name: String,
    @ColumnInfo(name = "height") var height: Int,
    @ColumnInfo(name = "weight") var weight: Int,
    @ColumnInfo(name = "species") var species: String,
    @ColumnInfo(name = "habitat") var habitat: String,
    @ColumnInfo(name = "stage_evolution") var stage_evolution: Int,
    @ColumnInfo(name = "descriptions") var descriptions: List<VersionDescription> = emptyList()
)