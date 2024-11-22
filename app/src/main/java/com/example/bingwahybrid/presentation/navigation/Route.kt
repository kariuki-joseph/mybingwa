package com.example.bingwahybrid.presentation.navigation

sealed class Route(val name: String, val title: String) {
    data object SplashScreen : Route("splash-screen", "Splash Screen")
    data object OnboardingScreen1 : Route("onboarding-screen-1", "Onboarding Screen")
    data object OnboardingScreen2 : Route("onboarding-screen-2", "Onboarding Screen 2")
    data object CreateAccount : Route("create-account", "Create Account")
    data object OtpVerification : Route("otp-verification", "Otp Verification")
    data object PinSetup : Route("setup-pin", "Setup Pin")
    data object PinLogin: Route("pin-login", "Pin Login")
    data object SimSetup : Route("sim-setup", "Sim Setup")
    data object Home : Route("home", "Home")
    data object Offers : Route("offers", "Offers")
    data object AddOffer : Route("offers/new", "Add Offer")
    data object EditOffer : Route("offers/edit/{offerId}", "Edit Offer")
    data object Settings : Route("settings", "Settings")
    data object TransactionDetails : Route("transactions/{transactionId}", "Transaction Details")
    data object Profile : Route("profile", "Profile")
    data object MySubscription : Route("my-subscription", "My Subscription")
    data object EditProfile : Route("profile/edit", "Edit Profile")
    data object PaymentScreen : Route("payment", "Payment")
    data object Customers: Route("customers", "My Customers")
    data object QuickDial: Route("quick-dial", "Quick Dial")
}