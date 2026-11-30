package com.gioro.pokeapicacion.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "colors")
data class Color(
    @PrimaryKey() var id: Int,
    @ColumnInfo(name = "name") var name: String,
)