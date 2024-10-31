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
import com.example.bingwahybrid.ui.screens.EditProfileScreen
import com.example.bingwahybrid.ui.screens.HomeScreen
import com.example.bingwahybrid.ui.screens.MakePaymentScreen
import com.example.bingwahybrid.ui.screens.MySubscriptionScreen
import com.example.bingwahybrid.ui.screens.OffersScreen
import com.example.bingwahybrid.ui.screens.OnBoardingScreen1
import com.example.bingwahybrid.ui.screens.OnBoardingScreen2
import com.example.bingwahybrid.ui.screens.ProfileScreen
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
    modifier: Modifier = Modifier,
) {
    val prefsViewModel: PrefsViewModel = hiltViewModel()
    val startDestination = if (prefsViewModel.isOnboardingCompleted()) {
        Route.Home.name
    } else {
        Route.OnboardingScreen1.name
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Route.OnboardingScreen1.name) {
            OnBoardingScreen1(
                onNext = {
                    navController.navigate(Route.OnboardingScreen2.name)
                }
            )
        }
        composable(Route.OnboardingScreen2.name) {
            OnBoardingScreen2(
                onNext = {
                    prefsViewModel.setOnboardingCompleted()
                    navController.navigate(Route.CreateAccount.name)
                }
            )
        }
        composable(Route.CreateAccount.name) {
            RegisterScreen(
                onRegister = {
                    navController.navigate(Route.SetupPin.name)
                }
            )
        }
        composable(Route.SetupPin.name) {
            SetupPinScreen(
                onPinSetup = {
                    navController.navigate(Route.SimSetup.name)
                }
            )
        }
        composable(Route.SimSetup.name) {
            SimSetup(
                onSimSetup = {
                    navController.navigate(Route.Home.name)
                }
            )
        }
        composable(Route.Home.name) {
            HomeScreen(
                modifier = Modifier,
                navController = navController
            )
        }
        composable(Route.Offers.name) {
            OffersScreen(
                modifier = Modifier,
                navController = navController
            )
        }
        composable(Route.AddOffer.name) {
            AddOfferScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Route.EditOffer.name) {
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
        composable(Route.Settings.name) {
            SettingsScreen(
                navController = navController
            )
        }
        composable(Route.TransactionDetails.name) {
            val transactionId = it.arguments?.getString("transactionId")
            transactionId?.let { id ->
                TransactionDetailsScreen(
                    transactionId = UUID.fromString(id),
                    navController = navController
                )
            }
        }
        composable(Route.Profile.name) {
            ProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Route.MySubscription.name) {
            MySubscriptionScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Route.PaymentScreen.name) {
            MakePaymentScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Route.EditProfile.name) {
            EditProfileScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}