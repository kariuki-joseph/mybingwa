package com.example.bingwahybrid.presentation.navigation

import com.example.bingwahybrid.domain.enums.TransactionStatus
import java.util.UUID

sealed class Route(val name: String, val title: String) {
    data object SplashScreen : Route("splash-screen", "Splash Screen")
    data object OnboardingScreen1 : Route("onboarding-screen-1", "Onboarding Screen")
    data object OnboardingScreen2 : Route("onboarding-screen-2", "Onboarding Screen 2")
    data object Register : Route("register", "Create Account")
    data object OtpVerification : Route("verify-otp/{email}", "Otp Verification")
    data object PinSetup : Route("setup-pin", "Setup Pin")
    data object PinLogin : Route("pin-login/{email}", "Pin Login")
    data object SimSetup : Route("sim-setup", "Sim Setup")
    data object Home : Route("home", "Home")
    data object Offers : Route("offers", "Offers") {
        fun settings(offerId: String) = "offers/settings/$offerId"
        fun details(offerId: UUID) = "offers/edit/$offerId"
        fun actions(offerId: String) = "offers/actions/$offerId"
        fun completionMessage(offerId: String) = "offers/settings/$offerId/completion-message"
    }

    data object AddSiteLinkOffer : Route("offers/new/sitelink", "Add SiteLink Offer")
    data object EditOffer : Route("offers/edit/{offerId}", "Edit Offer")
    data object Settings : Route("settings", "Settings")
    data object AutoSaveContactsSettings : Route(
        "auto-save-contacts-settings",
        "Auto-Save Contacts"
    )

    data object TransactionDetails : Route(
        "transactions/{transactionId}?hasScheduledTransactions={hasScheduledTransactions}",
        "Transaction Details"
    )

    data object MySubscription : Route("my-subscription", "My Subscription")
    data object EditProfile : Route("profile/edit", "Edit Profile")
    data object Customers : Route("customers", "My Customers") {
        fun details(customerPhone: String) = "customers/$customerPhone"
        fun edit(customerPhone: String) = "customers/$customerPhone/edit"
        fun search() = "contacts/search"
        fun newContact() = "contacts/new"
    }

    data object ContactsSearch : Route("contacts/search", "Search Contacts")
    data object NewContact : Route("contacts/new", "New Contact")

    data object CustomerDetails : Route("customers/{customerPhone}", "Customer Details")
    data object QuickDial : Route("quick-dial", "Quick Dial")
    data object AutoRenew : Route("auto-renew", "Auto Renewals")
    data object AddAutoRenew : Route("auto-renew/add", "Add Auto Renewal")
    data object SiteLink : Route("site-link", "Site Link")
    data object Login : Route("login", "Login")
    data object PayWithAirtime : Route("payment/airtime", "Pay with Airtime")
    data object Transactions : Route(
        "transactions/{status}/{duration}",
        "Transactions"
    ) {
        fun withStatus(status: TransactionStatus? = null, duration: String? = null): String {
            val statusPart = status?.name ?: "none"
            val durationPart = duration ?: "none"
            return "transactions/$statusPart/$durationPart"
        }

        fun simple(): String = "transactions"
    }

    data object AutoReply : Route("auto-reply", "Auto Reply")
    data object RescheduleTransaction :
        Route("transactions/{transactionId}/reschedule", "Reschedule Offer")

    data object EditCustomer : Route("customers/{customerPhone}/edit", "Edit Customer") {
        fun withPhone(customerPhone: String) = Customers.edit(customerPhone)
    }
    data object EditAutoReplyMessage : Route("auto-reply/{id}/edit", "Edit AutoReply")
    data object ResetPassword : Route("reset-password/{email}", "Reset Password")
    data object CreateSiteLink : Route("site-link/create", "Create SiteLink")
    data object EditSiteLink : Route("site-link/edit", "EditSiteLink")
    data object HybridConnect : Route("hybrid-connect", "Hybrid Connect")
    data object Community : Route("community", "Community")
    data object CommunityOffers : Route("community/offers", "Community Offers")
    data object QrScanner : Route("qr-scanner", "QR Scanner")
    data object CheckForUpdates : Route("updates-check", "Check For Updates")
    data object AccessibilityInfo : Route("accessibility-info", "Accessibility Service Required")
    data object BlackList : Route("blacklist", "Blacklist Customers")
    data object AuthorizedSenders : Route("authorized-senders", "Authorized Senders")

    data object RedeemCoupon : Route("redeem-coupon", "Redeem Coupon") {
        fun withFeatureCode(featureCode: String) = "redeem-coupon/$featureCode"
    }


}