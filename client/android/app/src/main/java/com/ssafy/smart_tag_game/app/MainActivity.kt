package com.ssafy.smart_tag_game.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ssafy.smart_tag_game.app.navigation.NavGraph
import com.ssafy.smart_tag_game.app.navigation.Screen
import com.ssafy.smart_tag_game.ui.theme.SmartTagTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SmartTagTheme { MainApp() } }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    
    val navItems = listOf(
        Triple("홈", Icons.Default.Home, Screen.Home.route),
        Triple("맵", Icons.Default.Map, Screen.GameMap.route),
        Triple("친구", Icons.Default.People, Screen.Friends.route),
        Triple("프로필", Icons.Default.Person, Screen.Profile.route)
    )
    
    val showBottomNav = currentRoute in navItems.map { it.third }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    navItems.forEach { (label, icon, route) ->
                        NavigationBarItem(
                            icon = { Icon(icon, label) },
                            label = { Text(label) },
                            selected = currentRoute == route,
                            onClick = {
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavGraph(navController, Modifier.padding(innerPadding))
    }
}
