package com.gioro.pokeapicacion.viewmodel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gioro.pokeapicacion.data.PokemonRepository
import com.gioro.pokeapicacion.data.local.entity.PokemonDaily
import com.gioro.pokeapicacion.data.local.model.CheckPokemon
import com.gioro.pokeapicacion.data.local.model.Pokedle
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PokedleAttempt(
    val pokemon: PopulatedPokemon,
    val check: CheckPokemon
)

@RequiresApi(Build.VERSION_CODES.O)
class PokedleViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _pokedle = MutableStateFlow<Pokedle?>(null)
    val pokedle: StateFlow<Pokedle?> = _pokedle.asStateFlow()

    private val _pokemonDaily = MutableStateFlow<PokemonDaily?>(null)

    private val _guesses = MutableStateFlow<List<PokedleAttempt>>(emptyList())
    val guesses: StateFlow<List<PokedleAttempt>> = _guesses.asStateFlow()

    private val _gameWon = MutableStateFlow(false)
    val gameWon: StateFlow<Boolean> = _gameWon.asStateFlow()

    private val LIMIT_POKEDEX = 1025

    init {
        pokemonDaily()
    }

    private suspend fun obtainId(): Int {
        return (1..LIMIT_POKEDEX).random()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun pokemonDaily() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val today = LocalDate.now()

                val existingDaily = repository.getPokemonByDate(today)

                if (existingDaily != null) {
                    val pokemon = repository.getPokemonDetail(existingDaily.pokemonId)

                    if (pokemon != null) {
                        _pokemonDaily.value = existingDaily
                        _pokedle.value = toPokedle(pokemon)
                        if (existingDaily.guessed) _gameWon.value = true
                        loadExistingGuesses(existingDaily.id, pokemon)
                    }

                } else {
                    var id = obtainId()

                    var pokemon = repository.getPokemonDetail(id)

                    if (pokemon == null) {
                        id = 1
                        pokemon = repository.getPokemonDetail(id)
                    }

                    if (pokemon == null) {
                        Log.e("Pokedle", "FATAL: No se pudo cargar ningún Pokemon para iniciar el juego.")
                        return@launch
                    }

                    val newEntry = PokemonDaily(pokemonId = id, date = today)
                    val newId = repository.insertPokemonDaily(newEntry)

                    val createdDaily = newEntry.copy(id = newId.toInt())

                    _pokemonDaily.value = createdDaily
                    _pokedle.value = toPokedle(pokemon)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun loadExistingGuesses(dailyId: Int, targetPokemon: PopulatedPokemon) {
        val savedGuesses = repository.getGuessesForDaily(dailyId)
        val attemptList = mutableListOf<PokedleAttempt>()
        val tempTarget = toPokedle(targetPokemon)

        savedGuesses.forEach { guess ->
            val p = repository.getPokemonDetail(guess.pokemonId)
            if (p != null) {
                val check = checkPokemonWithTarget(p, tempTarget)
                attemptList.add(PokedleAttempt(p, check))
            }
        }
        _guesses.value = attemptList
    }

    fun makeGuess(pokemonId: Int) {
        if (_gameWon.value) return

        viewModelScope.launch(Dispatchers.IO) {
            val pokemon = repository.getPokemonDetail(pokemonId)
            if (pokemon == null) return@launch

            val currentDaily = _pokemonDaily.value
            if (currentDaily == null) {
                pokemonDaily()
                return@launch
            }

            val dailyId = currentDaily.id

            repository.insertDailyGuess(dailyId, pokemonId)

            val checkResult = checkPokemon(pokemon)
            val attempt = PokedleAttempt(pokemon, checkResult)

            _guesses.value = listOf(attempt) + _guesses.value

            if (checkResult.name) {
                _gameWon.value = true
                guessPokemon(true)
            }
        }
    }

    fun checkPokemon(pokemon: PopulatedPokemon): CheckPokemon {
        val target = _pokedle.value ?: return CheckPokemon(false,false,false,false,false,false,0,0)
        return checkPokemonWithTarget(pokemon, target)
    }

    private fun checkPokemonWithTarget(pokemon: PopulatedPokemon, target: Pokedle): CheckPokemon {
        return CheckPokemon(
            name = pokemon.pokemon.name.equals(target.name, ignoreCase = true),
            typeOne = pokemon.types.firstOrNull()?.name == target.typeOne,
            typeTwo = pokemon.types.getOrNull(1)?.name == target.typeTwo,
            habitat = pokemon.pokemon.habitat == target.habitat,
            color = pokemon.color?.name == target.color,
            evolutionStage = pokemon.pokemon.stage_evolution == target.evolutionStage,
            height = pokemon.pokemon.height.compareTo(target.height),
            weight = pokemon.pokemon.weight.compareTo(target.weight)
        )
    }

    fun guessPokemon(guessed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val daily = _pokemonDaily.value ?: return@launch
            daily.guessed = guessed
            repository.updatePokemonDaily(daily)
        }
    }

    private fun toPokedle(pokemon: PopulatedPokemon): Pokedle {
        val desc = pokemon.pokemon.descriptions.randomOrNull()?.description
            ?: "No description available."
        val cleanDesc = desc.replace("\n", " ").replace("\u000c", " ")

        return Pokedle(
            pokemon.pokemon.id,
            pokemon.pokemon.name,
            pokemon.types.firstOrNull()?.name ?: "unknown",
            pokemon.types.getOrNull(1)?.name,
            pokemon.pokemon.habitat,
            pokemon.color?.name,
            pokemon.pokemon.stage_evolution,
            pokemon.pokemon.height,
            pokemon.pokemon.weight,
            pokemon.abilities.map { it.name },
            cleanDesc
        )
    }
}

class PokedleViewModelFactory(private val repository: PokemonRepository) : ViewModelProvider.Factory {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PokedleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PokedleViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}