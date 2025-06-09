package com.example.bingwahybrid.domain.utils

class UssdUtils {
    companion object {
        private val SUCCESS_REGEX = Regex(
            "(?i)\\b(Kindly wait as we process your request|Kindly wait while we process your request|You have successfully purchased|You have transferred \\d+\\.\\d{2} KSH from your account to|You have transferred \\d+ Bonga Points to|Airtime Bal|Tafadhali subiri tunaposhughulikia ombi lako|Message Sent|Umetuma shilingi \\d+\\.\\d{2}|Recommendation for \\d{10,13} submitted successfully|).*"
        )

        fun isSuccessfulResponse(response: String): Boolean {
            return SUCCESS_REGEX.containsMatchIn(response)
        }

        fun isConnectionProblemResponse(responseMessage: String): Boolean {
            return responseMessage.contains(
                "Connection problem or invalid MMI Code",
                ignoreCase = true
            )
        }

        fun isInsufficientAirtimeResponse(responseMessage: String): Boolean {
            return responseMessage.contains("do not have sufficient airtime", ignoreCase = true)
        }
    }
}