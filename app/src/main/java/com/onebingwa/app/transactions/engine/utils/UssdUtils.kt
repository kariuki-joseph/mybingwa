package com.onebingwa.app.transactions.engine.utils

class UssdUtils {
    companion object {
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
