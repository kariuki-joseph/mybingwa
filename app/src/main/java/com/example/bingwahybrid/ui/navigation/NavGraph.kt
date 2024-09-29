// NavGraph.kt
package com.example.bingwahybrid.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.bingwahybrid.data.AppDatabase
import com.example.bingwahybrid.data.repository.TransactionRepository
import com.example.bingwahybrid.ui.screens.HomeScreen
import com.example.bingwahybrid.ui.screens.OnBoardingScreen1
import com.example.bingwahybrid.ui.screens.OnBoardingScreen2
import com.example.bingwahybrid.ui.screens.RegisterScreen
import com.example.bingwahybrid.ui.screens.SetupPinScreen
import com.example.bingwahybrid.ui.screens.SimSetup
import com.example.bingwahybrid.ui.viewmodel.HomeViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    database: AppDatabase
) {
    val transactionDao = database.transactionDao()
    val transactionRepository = TransactionRepository(transactionDao)
    val homeViewModel = HomeViewModel(transactionRepository)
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
                 viewModel = homeViewModel
            )
        }
    }
}