package com.example.gyeongdo.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Friends : Screen("friends")
    data object Profile : Screen("profile")
    data object CreateRoom : Screen("create_room")
    data object Lobby : Screen("lobby")
    data object GameMap : Screen("game_map")
    data object WatchSync : Screen("watch_sync")
    data object Result : Screen("result")
    data object Report : Screen("report")
}
