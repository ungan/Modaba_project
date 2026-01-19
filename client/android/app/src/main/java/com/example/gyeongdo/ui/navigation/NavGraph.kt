package com.example.gyeongdo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gyeongdo.ui.screens.*

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            RoomListScreen(
                onCreateRoom = { navController.navigate(Screen.CreateRoom.route) },
                onRoomClick = { navController.navigate(Screen.Lobby.route) }
            )
        }
        
        composable(Screen.Friends.route) {
            FriendsScreen()
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen()
        }
        
        composable(Screen.CreateRoom.route) {
            CreateRoomScreen(
                onBack = { navController.popBackStack() },
                onCreateComplete = { navController.navigate(Screen.Lobby.route) }
            )
        }
        
        composable(Screen.Lobby.route) {
            GameLobbyScreen(
                onBack = { navController.popBackStack() },
                onGameStart = { navController.navigate(Screen.GameMap.route) }
            )
        }
        
        composable(Screen.GameMap.route) {
            GameMapScreen(
                onGameEnd = { navController.navigate(Screen.Result.route) }
            )
        }
        
        composable(Screen.WatchSync.route) {
            WatchSyncScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Result.route) {
            GameResultScreen(
                onViewReport = { navController.navigate(Screen.Report.route) },
                onBackToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Report.route) {
            MeetingReportScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
