package com.gioro.pokeapicacion.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gioro.pokeapicacion.data.local.UserPreferences
import com.gioro.pokeapicacion.data.PokemonRepository
import com.gioro.pokeapicacion.data.local.relation.PopulatedPokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: PokemonRepository, context: Context) : ViewModel() {
    private val prefs: UserPreferences = UserPreferences(context)
    private val _team = MutableStateFlow<List<PopulatedPokemon>>(emptyList())
    val team: StateFlow<List<PopulatedPokemon>> = _team.asStateFlow()

    init {
        loadTeam()
    }

    private fun loadTeam() {
        viewModelScope.launch(Dispatchers.IO) {
            val savedIds = prefs.getTeam().mapNotNull { it.toIntOrNull() }

            if (savedIds.isNotEmpty()) {
                val teamPokemons = repository.getTeamPokemons(savedIds)
                _team.value = teamPokemons
            } else {
                _team.value = emptyList()
            }
        }
    }

    fun addPokemonToTeam(id: Int) {
        val currentIds = prefs.getTeam().toMutableSet()

        if (currentIds.size < 6) {
            currentIds.add(id.toString())
            prefs.saveTeam(currentIds)
            loadTeam()
        }
    }

    fun removePokemonFromTeam(id: Int) {
        val currentIds = prefs.getTeam().toMutableSet()

        currentIds.remove(id.toString())
        prefs.saveTeam(currentIds)
        loadTeam()
    }

    fun isTeamFull(): Boolean = prefs.getTeam().size >= 6
}

class HomeViewModelFactory(
    private val repository: PokemonRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}