package com.onebingwa.app.engagebot.domain.model

object EngageBotDefaults {
    const val ENGAGE_MESSAGE =
        "You have already purchased a Bingwa Offer today. Please reply with an alternative Safaricom number to recommend instead"
    const val SUCCESS_RESPONSE =
        "Thank you. Recommending offer to { @first_name - }@phone instead"
    const val INVALID_INPUT_RESPONSE =
        "Invalid input. Please try again"
    const val SESSION_TIMEOUT_RESPONSE =
        "Session Auto-Closed. Thank you for using Bingwa Sokoni"
    const val TOP_UP_ENGAGE_MESSAGE =
        "Please top up Ksh.@top_up_amount to get @offer_name instead."
    const val SESSION_TIMEOUT_MINS = 10
}