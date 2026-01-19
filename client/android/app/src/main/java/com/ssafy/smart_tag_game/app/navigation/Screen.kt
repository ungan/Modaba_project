package com.ssafy.smart_tag_game.app.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object Home : Screen("home")
    data object Friends : Screen("friends")
    data object Profile : Screen("profile")
    data object CreateRoom : Screen("create_room")
    data object Lobby : Screen("lobby")
    data object GameMap : Screen("game_map")
    data object Result : Screen("result")
    data object Report : Screen("report")
}
