// NavGraph.kt
package com.example.bingwahybrid.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.bingwahybrid.data.enums.SettingKey
import com.example.bingwahybrid.data.models.SettingsViewModel
import com.example.bingwahybrid.ui.screens.HomeScreen
import com.example.bingwahybrid.ui.screens.OffersScreen
import com.example.bingwahybrid.ui.screens.OnBoardingScreen1
import com.example.bingwahybrid.ui.screens.OnBoardingScreen2
import com.example.bingwahybrid.ui.screens.RegisterScreen
import com.example.bingwahybrid.ui.screens.SetupPinScreen
import com.example.bingwahybrid.ui.screens.SimSetup

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    context: Context
) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        settingsViewModel.loadSetting(SettingKey.KEY_ONBOARDED) { onboarded ->
            if (onboarded == "true") {
                navController.navigate("home") {
                    popUpTo("onboarding-screen-1") { inclusive = true }
                }
            } else {
                navController.navigate("onboarding-screen-1")
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "onboarding-screen-1",
        modifier = modifier
    ) {
        composable("onboarding-screen-1") {
            OnBoardingScreen1(
                onNext = {
                    navController.navigate("onboarding-screen-2")
                }
            )
        }
        composable("onboarding-screen-2") {
            OnBoardingScreen2(
                onNext = {
                    navController.navigate("create-account")
                }
            )
        }
        composable("create-account") {
            RegisterScreen(
                onRegister = {
                    navController.navigate("setup-pin")
                }
            )
        }
        composable("setup-pin") {
            SetupPinScreen(
                onPinSetup = {
                    navController.navigate("setup-sim")
                }
            )
        }
        composable("setup-sim") {
            SimSetup(
                onSimSetup = {
                    navController.navigate("home")
                }
            )
        }
        composable("home") {
            HomeScreen(
                modifier = Modifier,
                navController = navController
            )
        }
        composable("offers") {
            OffersScreen(
                modifier = Modifier,
                navController = navController
            )
        }
    }
}