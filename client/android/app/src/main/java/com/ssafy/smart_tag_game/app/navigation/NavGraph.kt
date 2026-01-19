package com.ssafy.smart_tag_game.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ssafy.smart_tag_game.scene.auth.LoginScene
import com.ssafy.smart_tag_game.scene.auth.SignupScene
import com.ssafy.smart_tag_game.scene.home.HomeScene
import com.ssafy.smart_tag_game.scene.home.FriendListScene
import com.ssafy.smart_tag_game.scene.game.GameMapScene
import com.ssafy.smart_tag_game.scene.game.GameResultScene
import com.ssafy.smart_tag_game.scene.record.ReportScene

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(navController, Screen.Login.route, modifier) {
        // Auth Flow
        composable(Screen.Login.route) {
            LoginScene(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignupClick = { navController.navigate(Screen.Signup.route) }
            )
        }
        
        composable(Screen.Signup.route) {
            SignupScene(
                onSignupSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        // Home Flow
        composable(Screen.Home.route) {
            HomeScene(
                onCreateRoom = { navController.navigate(Screen.CreateRoom.route) },
                onRoomClick = { navController.navigate(Screen.Lobby.route) }
            )
        }
        
        composable(Screen.Friends.route) { FriendListScene() }
        composable(Screen.Profile.route) { /* ProfileScene() */ }
        
        // Game Flow
        composable(Screen.GameMap.route) {
            GameMapScene(onGameEnd = { navController.navigate(Screen.Result.route) })
        }
        
        composable(Screen.Result.route) {
            GameResultScene(
                onViewReport = { navController.navigate(Screen.Report.route) },
                onBackToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Record Flow
        composable(Screen.Report.route) {
            ReportScene(onBack = { navController.popBackStack() })
        }
    }
}
