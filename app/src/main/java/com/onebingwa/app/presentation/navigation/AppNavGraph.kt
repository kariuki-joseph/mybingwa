package com.onebingwa.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.onebingwa.app.presentation.auth.LoginScreen
import com.onebingwa.app.presentation.auth.RegisterScreen
import com.onebingwa.app.presentation.auth.SplashScreen
import com.onebingwa.app.presentation.main.MainShell
import com.onebingwa.app.presentation.profile.ProfileScreen
import com.onebingwa.app.presentation.settings.AccessibilityInfoScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Route.Splash.path,
    ) {
        composable(Route.Splash.path) {
            SplashScreen(
                onNavigateHome = {
                    navController.navigate(Route.Main.path) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                    }
                },
                onNavigateLogin = {
                    navController.navigate(Route.Login.path) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                    }
                },
            )
        }
        composable(Route.Login.path) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Route.Main.path) {
                        popUpTo(Route.Login.path) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Route.Register.path)
                },
            )
        }
        composable(Route.Register.path) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Route.Login.path) {
                        popUpTo(Route.Register.path) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
            )
        }
        composable(Route.Main.path) {
            MainShell(
                onOpenProfile = {
                    navController.navigate(Route.Profile.path)
                },
                onOpenAccessibilityGuide = {
                    navController.navigate(Route.AccessibilityInfo.path)
                },
            )
        }
        composable(Route.Profile.path) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Route.Login.path) {
                        popUpTo(Route.Main.path) { inclusive = true }
                    }
                },
            )
        }
        composable(Route.AccessibilityInfo.path) {
            AccessibilityInfoScreen(
                onBack = { navController.popBackStack() },
                onEnabled = {
                    navController.popBackStack()
                },
            )
        }
    }
}
