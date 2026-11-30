package com.gioro.pokeapicacion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gioro.pokeapicacion.data.local.dao.IAbilityDao
import com.gioro.pokeapicacion.data.local.dao.IColorDao
import com.gioro.pokeapicacion.data.local.dao.IPokemonDailyDao
import com.gioro.pokeapicacion.data.local.dao.IPokemonDao
import com.gioro.pokeapicacion.data.local.dao.ITypeDao
import com.gioro.pokeapicacion.data.local.entity.Ability
import com.gioro.pokeapicacion.data.local.entity.Color
import com.gioro.pokeapicacion.data.local.entity.Pokemon
import com.gioro.pokeapicacion.data.local.entity.PokemonDaily
import com.gioro.pokeapicacion.data.local.entity.Type
import com.gioro.pokeapicacion.data.local.relation.PokemonColor
import com.gioro.pokeapicacion.data.local.relation.PokemonType
import com.gioro.pokeapicacion.data.local.relation.PokemonAbility
import com.gioro.pokeapicacion.data.local.entity.DailyGuess

@Database(
    entities = [Pokemon::class, Ability::class, Type::class, Color::class, PokemonDaily::class, PokemonType::class, PokemonAbility::class, PokemonColor::class, DailyGuess::class],
    version = 4,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDataBase : RoomDatabase() {
    abstract fun pokemonDao(): IPokemonDao
    abstract fun abilityDao(): IAbilityDao
    abstract fun typeDao(): ITypeDao
    abstract fun colorDao(): IColorDao
    abstract fun pokemonDailyDao(): IPokemonDailyDao

    companion object {
        @Volatile
        private var Instance: AppDataBase? = null

        fun getDatabase(context: Context): AppDataBase {
            return Instance ?: synchronized(this) {
                Room
                    .databaseBuilder(context, AppDataBase::class.java, "pokemondb.sql")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}