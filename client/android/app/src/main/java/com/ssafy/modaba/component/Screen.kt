package com.ssafy.modaba.component

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object Home : Screen("home")
    data object Friends : Screen("friends")
    data object Profile : Screen("profile")
    data object NfcTest : Screen("nfc_test")
    data object BleTest : Screen("ble_test")
}
