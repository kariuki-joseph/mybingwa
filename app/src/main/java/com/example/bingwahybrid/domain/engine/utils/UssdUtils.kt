package com.example.bingwahybrid.domain.engine.utils

class UssdUtils {
    companion object {
        private val SUCCESS_REGEX = Regex(
            "(?i)\\b(Kindly wait as we process your request|Kindly wait while we process your request|You have successfully purchased|You have transferred \\d+\\.\\d{2} KSH from your account to|You have transferred \\d+ Bonga Points to|Airtime Bal\\s*:|Tafadhali subiri tunaposhughulikia ombi lako|Message Sent|Message has been sent successfully|Umetuma shilingi \\d+\\.\\d{2}|Recommendation for \\d{10,13} submitted successfully).*"
        )

        fun isSuccessfulResponse(response: String): Boolean {
            return SUCCESS_REGEX.containsMatchIn(response)
        }

        fun isInsufficientAirtimeResponse(responseMessage: String): Boolean {
            return responseMessage.contains("do not have sufficient airtime", ignoreCase = true)
        }


        fun extractSteps(ussdCode: String): List<String> {
            val steps = mutableListOf<String>()

            val regex = """^\[\*?([^]]+)](.*)""".toRegex()  // Match first step inside [*...]
            val match = regex.matchEntire(ussdCode)

            if (match != null) {
                val grouped = match.groups[1]?.value ?: ""   // First grouped part (without [ ])
                val remaining = match.groups[2]?.value ?: "" // The rest of the USSD sequence

                steps.add("*$grouped#") // First step retains `*#`

                if (remaining.isNotEmpty()) {
                    val remainingSteps =
                        remaining.trimEnd('#').split("*").filter { it.isNotEmpty() }
                    steps.addAll(remainingSteps) // Subsequent steps are plain values
                }
            } else {
                // No grouping found, process normally
                val parts = ussdCode.trimEnd('#').split("*").filter { it.isNotEmpty() }
                if (parts.isNotEmpty()) {
                    steps.add("*${parts.first()}#") // First step retains `*#`
                    steps.addAll(parts.drop(1)) // Remaining steps as plain values
                }
            }

            return steps
        }

        fun formatFirstStep(step: String): String {
            return if (step.startsWith("*") && step.endsWith("#")) {
                step
            } else if (step.startsWith("*")) {
                "$step#"
            } else if (step.endsWith("#")) {
                "*$step"
            } else {
                "*$step#"
            }
        }

    }
}