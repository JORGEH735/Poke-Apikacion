package com.gioro.pokeapicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gioro.pokeapicacion.data.PokemonRepository
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SilhouetteViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _currentPokemon = MutableStateFlow<PopulatedPokemon?>(null)
    val currentPokemon: StateFlow<PopulatedPokemon?> = _currentPokemon.asStateFlow()

    private val _zoomLevel = MutableStateFlow(2.5f)
    val zoomLevel: StateFlow<Float> = _zoomLevel.asStateFlow()

    private val _isWon = MutableStateFlow(false)
    val isWon: StateFlow<Boolean> = _isWon.asStateFlow()

    private val _attempts = MutableStateFlow(0)
    val attempts: StateFlow<Int> = _attempts.asStateFlow()

    private val _allPokemonNames = MutableStateFlow<List<String>>(emptyList())
    val allPokemonNames: StateFlow<List<String>> = _allPokemonNames.asStateFlow()

    private val LIMIT_POKEDEX = 1025

    init {
        loadNewGame()
        loadAllPokemonNames()
    }

    private fun loadAllPokemonNames() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllPokemon().collect { list ->
                _allPokemonNames.value = list.map { it.pokemon.name }
            }
        }
    }

    fun loadNewGame() {
        viewModelScope.launch(Dispatchers.IO) {
            _isWon.value = false
            _zoomLevel.value = 2.5f
            _attempts.value = 0
            _currentPokemon.value = null

            var id: Int
            var pokemon: PopulatedPokemon?
            do {
                id = (1..LIMIT_POKEDEX).random()
                pokemon = repository.getPokemonDetail(id)
            } while (pokemon == null)

            _currentPokemon.value = pokemon
        }
    }

    fun checkGuess(guess: String) {
        val target = _currentPokemon.value ?: return

        if (guess.trim().equals(target.pokemon.name, ignoreCase = true)) {
            _isWon.value = true
            _zoomLevel.value = 1f
        } else {
            _attempts.value += 1
            if (_zoomLevel.value > 1.2f) {
                _zoomLevel.value -= 0.5f
            }
        }
    }
}

class SilhouetteViewModelFactory(private val repository: PokemonRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SilhouetteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SilhouetteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}