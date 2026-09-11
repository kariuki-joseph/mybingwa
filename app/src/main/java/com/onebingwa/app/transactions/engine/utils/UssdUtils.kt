package com.onebingwa.app.transactions.engine.utils

import com.onebingwa.app.successpatterns.domain.port.inbound.SuccessPatternsPort
import java.util.concurrent.atomic.AtomicReference

class UssdUtils {
    companion object {
        private val SUCCESS_REGEX = Regex(
            "(?i)\\b(Kindly wait as we process your request|Kindly wait while we process your request|You have successfully purchased|You have transferred \\d+\\.\\d{2} KSH from your account to|You have transferred \\d+ Bonga Points to|Airtime Bal\\s*:|Tafadhali subiri tunaposhughulikia ombi lako|Message Sent|Message has been sent successfully|Umetuma shilingi \\d+\\.\\d{2}|Recommendation for \\d{10,13} submitted successfully).*"
        )

        private val successPatternsPort = AtomicReference<SuccessPatternsPort?>(null)

        fun bindSuccessPatternsPort(port: SuccessPatternsPort) {
            successPatternsPort.set(port)
        }

        fun defaultIsSuccessfulResponse(response: String): Boolean {
            return SUCCESS_REGEX.containsMatchIn(response)
        }

        fun isSuccessfulResponse(response: String, offerCode: String? = null): Boolean {
            return successPatternsPort.get()?.isSuccessful(response, offerCode)
                ?: defaultIsSuccessfulResponse(response)
        }

        fun isInsufficientAirtimeResponse(responseMessage: String): Boolean {
            return responseMessage.contains("do not have sufficient airtime", ignoreCase = true)
        }

        fun extractSteps(ussdCode: String): List<String> {
            val steps = mutableListOf<String>()

            val regex = """^\[\*?([^]]+)](.*)""".toRegex()
            val match = regex.matchEntire(ussdCode)

            if (match != null) {
                val grouped = match.groups[1]?.value ?: ""
                val remaining = match.groups[2]?.value ?: ""

                steps.add("*$grouped#")

                if (remaining.isNotEmpty()) {
                    val remainingSteps =
                        remaining.trimEnd('#').split("*").filter { it.isNotEmpty() }
                    steps.addAll(remainingSteps)
                }
            } else {
                val parts = ussdCode.trimEnd('#').split("*").filter { it.isNotEmpty() }
                if (parts.isNotEmpty()) {
                    steps.add("*${parts.first()}#")
                    steps.addAll(parts.drop(1))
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
