package com.onebingwa.app.successpatterns.application.service

import android.util.Log
import com.onebingwa.app.successpatterns.application.ports.inbound.ClassifyUssdSuccess
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigRepository
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ClassifyUssdSuccess"

@Singleton
class ClassifyUssdSuccessHandler @Inject constructor(
    private val repository: SuccessPatternConfigRepository,
) : ClassifyUssdSuccess {
    override fun isSuccessful(response: String, offerCode: String?): Boolean {
        if (response.isBlank()) return false

        val config = repository.get()
        if (config == null) {
            Log.w(TAG, "No local success patterns; treating response as unsuccessful")
            return false
        }

        val matched = config.matches(response, offerCode)
        if (matched) {
            Log.i(
                TAG,
                "USSD success via local patterns version=${config.version} offerCode=${offerCode ?: "-"}",
            )
        }
        return matched
    }
}
