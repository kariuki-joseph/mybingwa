// NavGraph.kt
package com.example.bingwahybrid.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.bingwahybrid.ui.screens.AddOfferScreen
import com.example.bingwahybrid.ui.screens.EditOfferScreen
import com.example.bingwahybrid.ui.screens.HomeScreen
import com.example.bingwahybrid.ui.screens.OffersScreen
import com.example.bingwahybrid.ui.screens.OnBoardingScreen1
import com.example.bingwahybrid.ui.screens.OnBoardingScreen2
import com.example.bingwahybrid.ui.screens.RegisterScreen
import com.example.bingwahybrid.ui.screens.SettingsScreen
import com.example.bingwahybrid.ui.screens.SetupPinScreen
import com.example.bingwahybrid.ui.screens.SimSetup
import com.example.bingwahybrid.ui.screens.TransactionDetailsScreen
import com.example.bingwahybrid.ui.viewmodel.PrefsViewModel
import java.util.UUID

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val prefsViewModel: PrefsViewModel = hiltViewModel()
    val startDestination = if (prefsViewModel.isOnboardingCompleted()) {
        "home"
    } else {
        "onboarding-screen-1"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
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
                    prefsViewModel.setOnboardingCompleted()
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
        composable("offers/new") {
            AddOfferScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable("offers/edit/{offerId}") {
            val offerId = it.arguments?.getString("offerId")
            offerId?.let { id ->
                EditOfferScreen(
                    offerId = UUID.fromString(id),
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
        composable("settings"){
            SettingsScreen(
                navController = navController
            )
        }

        composable("transactions/{transactionId}") {
            val transactionId = it.arguments?.getString("transactionId")
            transactionId?.let { id ->
                TransactionDetailsScreen(
                    transactionId = UUID.fromString(id),
                    navController = navController
                )
            }
        }
    }
}