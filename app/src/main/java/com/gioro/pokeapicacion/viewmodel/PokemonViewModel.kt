package com.gioro.pokeapicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gioro.pokeapicacion.data.PokemonRepository
import com.gioro.pokeapicacion.data.local.entity.Type
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _pokemonList = MutableStateFlow<List<PopulatedPokemon>>(emptyList())
    val pokemonList: StateFlow<List<PopulatedPokemon>> = _pokemonList.asStateFlow()

    private val _selectedPokemon = MutableStateFlow<PopulatedPokemon?>(null)
    val selectedPokemon: StateFlow<PopulatedPokemon?> = _selectedPokemon.asStateFlow()

    private val _pokemonTypes = MutableStateFlow<List<String>>(emptyList())
    val pokemonTypes: StateFlow<List<String>> = _pokemonTypes.asStateFlow()

     private val LIMITPOKEDEX = 1025

    init {
        initData()
    }

    private fun initData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllPokemon().collect { updatedList ->
                _pokemonList.value = updatedList
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.fetchAndSavePokemonList(limit = LIMITPOKEDEX, offset = 0)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadPokemonDetail(id: Int) {
        if (_selectedPokemon.value?.pokemon?.id == id) return
        _selectedPokemon.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val detail = repository.getPokemonDetail(id)
            _selectedPokemon.value = detail
        }
    }

    fun selectPokemon(id: Int) {
        loadPokemonDetail(id)
    }
}

class PokemonViewModelFactory(
    private val repository: PokemonRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PokemonViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PokemonViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

