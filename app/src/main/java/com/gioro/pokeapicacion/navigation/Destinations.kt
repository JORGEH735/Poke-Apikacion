package com.gioro.pokeapicacion.navigation

sealed class Destinations(val route: String) {
    object SetupScreen: Destinations("setup")
    object MenuScreen: Destinations("menu")
    object ListScreen: Destinations("list")

    object DetailScreen: Destinations("detail")

    object GamesMenuScreen: Destinations("games_menu")
    object GameScreen: Destinations("game")
    object SilhouetteGameScreen: Destinations("silhouette_game")
    object AssistantScreen: Destinations("assistant")
}