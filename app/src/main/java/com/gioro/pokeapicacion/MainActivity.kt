package com.gioro.pokeapicacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.gioro.pokeapicacion.data.PokemonRepository
import com.gioro.pokeapicacion.data.local.UserPreferences
import com.gioro.pokeapicacion.data.local.repository.LocalRepository
import com.gioro.pokeapicacion.data.remote.RemoteDatasource
import com.gioro.pokeapicacion.data.remote.RetrofitClient
import com.gioro.pokeapicacion.navigation.Destinations
import com.gioro.pokeapicacion.navigation.Navigation
import com.gioro.pokeapicacion.ui.theme.PokeApiCacionTheme
import com.gioro.pokeapicacion.viewmodel.AssistantViewModel
import com.gioro.pokeapicacion.viewmodel.AssistantViewModelFactory
import com.gioro.pokeapicacion.viewmodel.HomeViewModel
import com.gioro.pokeapicacion.viewmodel.HomeViewModelFactory
import com.gioro.pokeapicacion.viewmodel.PokedleViewModel
import com.gioro.pokeapicacion.viewmodel.PokedleViewModelFactory
import com.gioro.pokeapicacion.viewmodel.PokemonViewModel
import com.gioro.pokeapicacion.viewmodel.PokemonViewModelFactory
import com.gioro.pokeapicacion.viewmodel.SilhouetteViewModel
import com.gioro.pokeapicacion.viewmodel.SilhouetteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = UserPreferences(this)
        val startScreen = if (prefs.isFirstTime()) "setup" else "menu"

        setContent {
            PokeApiCacionTheme {
                Column(
                    Modifier
                        .fillMaxSize()
                ) {
                    MainApp()
                }
            }
        }
    }

    @Composable
    fun MainApp(modifier: Modifier = Modifier) {
        val navHost = rememberNavController()
        val context = LocalContext.current
        val prefs = UserPreferences(this)
        val startScreen = if (prefs.isFirstTime()) "setup" else "menu"

        val remoteRepository = RemoteDatasource(RetrofitClient.instance)
        val localRepository = LocalRepository(context)
        val pokemonRepository = PokemonRepository(localRepository, remoteRepository)

        val pokemonVM: PokemonViewModel = viewModel(factory = PokemonViewModelFactory(pokemonRepository))
        val homeVM: HomeViewModel = viewModel(factory = HomeViewModelFactory(pokemonRepository, context))
        val pokedleVM: PokedleViewModel = viewModel(factory = PokedleViewModelFactory(pokemonRepository))
        val silhouetteVM: SilhouetteViewModel = viewModel(factory = SilhouetteViewModelFactory(pokemonRepository))
        val assistantVM: AssistantViewModel = viewModel(factory = AssistantViewModelFactory(pokemonRepository))

        Navigation(navHost, homeVM, pokemonVM, pokedleVM, silhouetteVM, assistantVM, prefs)
    }
}