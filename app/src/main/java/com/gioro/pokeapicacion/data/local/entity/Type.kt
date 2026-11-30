package com.gioro.pokeapicacion.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "types")
data class Type(
    @PrimaryKey() var id: Int,
    @ColumnInfo(name = "name") var name: String,
)