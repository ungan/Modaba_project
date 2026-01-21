package com.ssafy.modaba.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ssafy.modaba.scene.auth.LoginScene
import com.ssafy.modaba.scene.auth.SignupScene
import com.ssafy.modaba.scene.home.HomeScene
import com.ssafy.modaba.scene.home.FriendListScene
import com.ssafy.modaba.data.NetworkModule
import com.ssafy.modaba.scene.nfc.NfcTestScene
import com.ssafy.modaba.scene.profile.ProfileScene

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(navController, Screen.Login.route, modifier) {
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
        
        composable(Screen.Home.route) {
            HomeScene(
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onNfcTestClick = { navController.navigate(Screen.NfcTest.route) }
            )
        }

        composable(Screen.Friends.route) { FriendListScene() }
        composable(Screen.NfcTest.route) {
            NfcTestScene(onBack = { navController.popBackStack() })
        }
        composable(Screen.Profile.route) {
            ProfileScene(
                onBack = { navController.popBackStack() },
                onLogout = {
                    NetworkModule.getTokenManager().clear()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

    }
}
