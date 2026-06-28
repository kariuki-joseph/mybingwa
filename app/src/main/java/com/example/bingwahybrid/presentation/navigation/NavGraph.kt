package com.example.bingwahybrid.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.bingwahybrid.domain.features.enums.FeatureCodes
import com.example.bingwahybrid.presentation.blacklist.BlackListScreen
import com.example.bingwahybrid.presentation.offers.screens.AddOrEditOfferScreen
import com.example.bingwahybrid.presentation.offers.screens.OfferCompletionMessageScreen
import com.example.bingwahybrid.presentation.offers.screens.OfferSettingsScreen
import com.example.bingwahybrid.presentation.offers.screens.OffersScreen
import com.example.bingwahybrid.presentation.sitelink.screens.AddSiteLinkOfferScreen
import com.example.bingwahybrid.presentation.sitelink.screens.CreateSiteLinkScreen
import com.example.bingwahybrid.presentation.sitelink.screens.EditSiteLinkScreen
import com.example.bingwahybrid.presentation.sitelink.screens.SiteLinkScreen
import com.example.bingwahybrid.presentation.subscriptions.RedeemCouponScreen
import com.example.bingwahybrid.presentation.ui.screens.AccessibilityInfoScreen
import com.example.bingwahybrid.presentation.autorenewal.screens.AddAutoRenewTransactionScreen
import com.example.bingwahybrid.presentation.ui.screens.AuthorizedSendersScreen
import com.example.bingwahybrid.presentation.autorenewal.screens.AutoRenewScreen
import com.example.bingwahybrid.presentation.ui.screens.AutoReplyScreen
import com.example.bingwahybrid.presentation.updates.screens.CheckForUpdatesScreen
import com.example.bingwahybrid.presentation.ui.screens.EditAutoReplyMessageScreen
import com.example.bingwahybrid.presentation.customers.screens.ContactsSearchScreen
import com.example.bingwahybrid.presentation.customers.screens.CustomerInfoScreen
import com.example.bingwahybrid.presentation.customers.screens.EditCustomerScreen
import com.example.bingwahybrid.presentation.customers.screens.NewContactScreen
import com.example.bingwahybrid.presentation.ui.screens.EditProfileScreen
import com.example.bingwahybrid.presentation.ui.screens.HomeScreen
import com.example.bingwahybrid.presentation.qr.screens.QrScannerScreen
import com.example.bingwahybrid.presentation.hybridconnect.screens.HybridConnectScreen
import com.example.bingwahybrid.presentation.community.screens.CommunityScreen
import com.example.bingwahybrid.presentation.community.screens.CommunityOffersScreen
import com.example.bingwahybrid.presentation.offers.actions.screens.OfferActionsScreen
import com.example.bingwahybrid.presentation.ui.screens.LoginScreen
import com.example.bingwahybrid.presentation.customers.screens.MyCustomersScreen
import com.example.bingwahybrid.presentation.subscriptions.MySubscriptionScreen
import com.example.bingwahybrid.presentation.ui.screens.OnBoardingScreen1
import com.example.bingwahybrid.presentation.ui.screens.OnBoardingScreen2
import com.example.bingwahybrid.presentation.ui.screens.OtpVerificationScreen
import com.example.bingwahybrid.presentation.subscriptions.PayWithAirtimeScreen
import com.example.bingwahybrid.presentation.ui.screens.PinLoginScreen
import com.example.bingwahybrid.presentation.ui.screens.PinSetupScreen
import com.example.bingwahybrid.presentation.quickdial.screens.QuickDialScreen
import com.example.bingwahybrid.presentation.ui.screens.RegisterScreen
import com.example.bingwahybrid.presentation.transactions.screens.RescheduleTransactionScreen
import com.example.bingwahybrid.presentation.ui.screens.ResetPasswordScreen
import com.example.bingwahybrid.presentation.settings.autosave.screens.AutoSaveContactsSettingsScreen
import com.example.bingwahybrid.presentation.settings.general.screens.SettingsScreen
import com.example.bingwahybrid.presentation.ui.screens.SimSetup
import com.example.bingwahybrid.presentation.ui.screens.SplashScreen
import com.example.bingwahybrid.presentation.transactions.screens.TransactionDetailsScreen
import com.example.bingwahybrid.presentation.transactions.screens.TransactionsScreen
import com.example.bingwahybrid.presentation.settings.general.viewmodel.SettingsViewModel
import java.util.UUID

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val isNavigated = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settingsViewModel.initializeApp()
        isNavigated.value = true
    }

    // Collect the onboarding completion status
    val startRoute by settingsViewModel.initialRoute.collectAsState()

    val startDestination = if (isNavigated.value) {
        startRoute.name
    } else {
        Route.SplashScreen.name
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Route.SplashScreen.name) {
            SplashScreen()
        }
        composable(Route.OnboardingScreen1.name) {
            OnBoardingScreen1(
                onNext = {
                    navController.navigate(Route.OnboardingScreen2.name)
                },
            )
        }
        composable(Route.OnboardingScreen2.name) {
            OnBoardingScreen2(
                onPrev = {
                    navController.popBackStack()
                },
                onNext = {
                    settingsViewModel.setOnboardingCompleted()
                    navController.navigate(Route.Register.name)
                }
            )
        }
        composable(Route.Register.name) {
            RegisterScreen(navController = navController)
        }
        composable(Route.OtpVerification.name) {
            val email = it.arguments?.getString("email") ?: "user@example.com"
            OtpVerificationScreen(navController = navController, email = email)
        }
        composable(Route.PinLogin.name) {
            val email = it.arguments?.getString("email") ?: ""
            PinLoginScreen(navController = navController, email = email)
        }
        composable(Route.PinSetup.name) {
            PinSetupScreen(navController = navController)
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

        composable(Route.EditOffer.name) {
            val offerId = it.arguments?.getString("offerId")
            AddOrEditOfferScreen(
                offerId = try {
                    offerId?.let { id -> UUID.fromString(id) }
                } catch (e: IllegalArgumentException) {
                    null
                },
                navController = navController
            )
        }

        composable(Route.Offers.settings("{offerId}")) {
            val offerId = it.arguments?.getString("offerId")
            offerId?.let { id ->
                OfferSettingsScreen(
                    offerId = UUID.fromString(id),
                    navController = navController
                )
            }
        }

        composable(
            route = "offers/settings/{offerId}/completion-message",
            arguments = listOf(
                navArgument("offerId") { type = NavType.StringType },
            ),
        ) {
            val offerId = it.arguments?.getString("offerId")
            offerId?.let { id ->
                OfferCompletionMessageScreen(
                    offerId = UUID.fromString(id),
                    navController = navController,
                )
            }
        }

        composable(Route.Offers.actions("{offerId}")) {
            val offerId = it.arguments?.getString("offerId")
            offerId?.let { id ->
                OfferActionsScreen(
                    offerId = UUID.fromString(id),
                    navController = navController
                )
            }
        }

        composable(Route.AddSiteLinkOffer.name) {
            AddSiteLinkOfferScreen(
                navController = navController
            )
        }

        composable(Route.Settings.name) {
            SettingsScreen(
                navController = navController
            )
        }
        composable(Route.AutoSaveContactsSettings.name) {
            AutoSaveContactsSettingsScreen(navController = navController)
        }
        composable(Route.ContactsSearch.name) {
            ContactsSearchScreen(navController = navController)
        }
        composable(Route.NewContact.name) {
            NewContactScreen(navController = navController)
        }
        composable(Route.TransactionDetails.name) {
            val transactionId = it.arguments?.getString("transactionId")
            val hasScheduledTransactions =
                it.arguments?.getString("hasScheduledTransactions").toBoolean()

            transactionId?.let { id ->
                TransactionDetailsScreen(
                    transactionId = UUID.fromString(id),
                    navController = navController,
                    hasScheduledTransactions = hasScheduledTransactions
                )
            }
        }
        composable(
            Route.MySubscription.name, arguments = listOf(
                navArgument("featureCode") {
                    type = NavType.StringType
                    defaultValue = FeatureCodes.SUBSCRIPTION_BINGWAHYBRID
                }
            )) {
            MySubscriptionScreen(navController = navController)
        }
        composable(
            "${Route.MySubscription.name}/{featureCode}", arguments = listOf(
                navArgument("featureCode") {
                    type = NavType.StringType
                }
            )) {
            MySubscriptionScreen(navController = navController)
        }
        composable(Route.EditProfile.name) {
            EditProfileScreen(navController = navController)
        }
        composable(Route.SiteLink.name) {
            SiteLinkScreen(navController = navController)
        }
        composable(Route.Customers.name) {
            MyCustomersScreen(navController = navController)
        }
        composable(Route.QuickDial.name) {
            QuickDialScreen(navController = navController)
        }
        composable(Route.Login.name) {
            LoginScreen(navController = navController)
        }

        composable(Route.PayWithAirtime.name) {
            PayWithAirtimeScreen(navController = navController)
        }
        composable(Route.Transactions.name) {
            val statusParam = it.arguments?.getString("status")
            val durationParam = it.arguments?.getString("duration")
            TransactionsScreen(
                navController = navController,
                initialStatus = statusParam?.takeIf { it != "none" },
                initialDuration = durationParam?.takeIf { it != "none" }
            )
        }
        composable("transactions") {
            TransactionsScreen(navController = navController)
        }
        composable(Route.AutoReply.name) {
            AutoReplyScreen(navController = navController)
        }
        composable(Route.RescheduleTransaction.name) {
            val transactionId = it.arguments?.getString("transactionId")
            transactionId?.let { id ->
                RescheduleTransactionScreen(
                    navController = navController,
                    transactionId = id
                )
            }
        }
        composable(Route.CustomerDetails.name) {
            val customerPhone = it.arguments?.getString("customerPhone")
            customerPhone?.let { phone ->
                CustomerInfoScreen(
                    navController = navController,
                    customerPhone = phone
                )
            }
        }
        composable(Route.EditCustomer.name) {
            val customerPhone = it.arguments?.getString("customerPhone")
            customerPhone?.let { phone ->
                EditCustomerScreen(
                    navController = navController,
                    customerPhone = phone
                )
            }
        }
        composable(Route.EditAutoReplyMessage.name) {
            val autoReplyId = it.arguments?.getString("id")?.toLongOrNull() ?: -1L
            EditAutoReplyMessageScreen(
                navController = navController,
                autoReplyId = autoReplyId
            )
        }
        composable(Route.ResetPassword.name) {
            val email = it.arguments?.getString("email") ?: ""
            ResetPasswordScreen(
                navController = navController,
                passedEmail = email
            )
        }
        composable(Route.CreateSiteLink.name) {
            CreateSiteLinkScreen(navController = navController)
        }
        composable(Route.EditSiteLink.name) {
            EditSiteLinkScreen(navController = navController)
        }
        composable(Route.HybridConnect.name) {
            HybridConnectScreen(navController = navController)
        }
        composable(Route.Community.name) {
            CommunityScreen(navController = navController)
        }
        composable(Route.CommunityOffers.name) {
            CommunityOffersScreen(navController = navController)
        }
        composable(Route.QrScanner.name) {
            QrScannerScreen(navController = navController)
        }
        composable(Route.AutoRenew.name) {
            AutoRenewScreen(navController = navController)
        }
        composable(Route.AddAutoRenew.name) {
            AddAutoRenewTransactionScreen(navController = navController)
        }
        composable(Route.CheckForUpdates.name) {
            CheckForUpdatesScreen(navController = navController)
        }
        composable(Route.AccessibilityInfo.name) {
            AccessibilityInfoScreen(navController = navController)
        }
        composable(Route.BlackList.name) {
            BlackListScreen(navController = navController)
        }
        composable(Route.AuthorizedSenders.name) {
            AuthorizedSendersScreen(navController = navController)
        }
        composable(
            Route.RedeemCoupon.name, arguments = listOf(
                navArgument("featureCode") {
                    type = NavType.StringType
                    defaultValue = FeatureCodes.SUBSCRIPTION_BINGWAHYBRID
                }
            )
        ) {
            RedeemCouponScreen(
                navController = navController
            )
        }
        composable(
            "${Route.RedeemCoupon.name}/{featureCode}", arguments = listOf(
                navArgument("featureCode") {
                    type = NavType.StringType
                }
            )
        ) {
            RedeemCouponScreen(
                navController = navController
            )
        }
    }
}