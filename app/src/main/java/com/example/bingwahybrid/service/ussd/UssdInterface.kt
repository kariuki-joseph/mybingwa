package com.example.bingwahybrid.service.ussd

interface UssdInterface {
    fun dialUssd(ussdCode: String)
    fun cancelUssd()
}