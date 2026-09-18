package com.onebingwa.app.successpatterns.application.ports.inbound

interface ClassifyUssdSuccess {
    fun isSuccessful(response: String, offerCode: String?): Boolean
}
