package com.gioro.pokeapicacion.navigation

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gioro.pokeapicacion.data.local.UserPreferences
import com.gioro.pokeapicacion.ui.screens.AssistantScreen
import com.gioro.pokeapicacion.ui.screens.GamesMenuScreen
import com.gioro.pokeapicacion.ui.screens.PokedexScreen
import com.gioro.pokeapicacion.ui.screens.PokedleScreen
import com.gioro.pokeapicacion.ui.screens.PokemonDetailScreen
import com.gioro.pokeapicacion.ui.screens.PokemonListScreen
import com.gioro.pokeapicacion.ui.screens.SilhouetteGameScreen
import com.gioro.pokeapicacion.ui.screens.UserProfileDetail
import com.gioro.pokeapicacion.viewmodel.AssistantViewModel
import com.gioro.pokeapicacion.viewmodel.HomeViewModel
import com.gioro.pokeapicacion.viewmodel.PokedleViewModel
import com.gioro.pokeapicacion.viewmodel.PokemonViewModel
import com.gioro.pokeapicacion.viewmodel.SilhouetteViewModel

@Composable
fun Navigation(
    navController: NavHostController,
    homeVM: HomeViewModel,
    pokemonVM: PokemonViewModel,
    pokedleVM: PokedleViewModel,
    silhouetteVM: SilhouetteViewModel,
    assistantVM: AssistantViewModel,
    prefs: UserPreferences
) {
    var isSelectionMode by remember { mutableStateOf(false) }
    var isGameSelectionMode by remember { mutableStateOf(false) }
    var themeColorInt by remember { mutableIntStateOf(prefs.getThemeColor()) }
    val themeColor = Color(themeColorInt)

    NavHost(
        navController = navController,
        startDestination = if(prefs.isFirstTime()) Destinations.SetupScreen.route else Destinations.MenuScreen.route
    ) {
        composable(route = Destinations.SetupScreen.route) {
            UserProfileDetail(onSetupComplete = { navController.navigate(Destinations.MenuScreen.route) })
        }

        composable(route = Destinations.MenuScreen.route) {
            PokedexScreen(
                themeColor = themeColor,
                onPokedexClick = {
                    isSelectionMode = false
                    navController.navigate(Destinations.ListScreen.route)
                },
                onGamesHubClick = {
                    navController.navigate(Destinations.GamesMenuScreen.route)
                },
                onAddPokemonClick = {
                    if (!homeVM.isTeamFull()) {
                        isSelectionMode = true
                        navController.navigate(Destinations.ListScreen.route)
                    }
                },
                onThemeChanged = { newColor ->
                    themeColorInt = newColor
                },
                viewModel = homeVM
            )
        }

        composable(route = Destinations.GamesMenuScreen.route) {
            GamesMenuScreen(
                onBackClick = { navController.popBackStack() },
                onPokedleClick = { navController.navigate(Destinations.GameScreen.route) },
                onSilhouetteClick = { navController.navigate(Destinations.SilhouetteGameScreen.route) },
                onAssistantClick = { navController.navigate(Destinations.AssistantScreen.route)}
            )
        }

        composable(route = Destinations.ListScreen.route) {
            PokemonListScreen(
                themeColor = themeColor,
                onBackClick = {
                    if (isGameSelectionMode) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Destinations.MenuScreen.route)
                    }
                    isSelectionMode = false
                    isGameSelectionMode = false
                },
                viewModel = pokemonVM,
                onPokemonClick = { id ->
                    if (isSelectionMode) {
                        homeVM.addPokemonToTeam(id)
                        isSelectionMode = false
                        navController.navigate(Destinations.MenuScreen.route)
                    }
                    else if (isGameSelectionMode) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            pokedleVM.makeGuess(id)
                        }
                        isGameSelectionMode = false
                        navController.popBackStack()
                    }
                    else {
                        pokemonVM.selectPokemon(id)
                        navController.navigate(Destinations.DetailScreen.route)
                    }
                }
            )
        }

        composable(route = Destinations.DetailScreen.route) {
            PokemonDetailScreen(
                viewModel = pokemonVM,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Destinations.GameScreen.route) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                PokedleScreen(
                    viewModel = pokedleVM,
                    onBackClick = { navController.popBackStack() },
                    onGuessClick = {
                        isGameSelectionMode = true
                        navController.navigate(Destinations.ListScreen.route)
                    }
                )
            }
        }

        composable(route = Destinations.SilhouetteGameScreen.route) {
            SilhouetteGameScreen(
                viewModel = silhouetteVM,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = Destinations.AssistantScreen.route) {
            AssistantScreen(
                viewModel = assistantVM,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}