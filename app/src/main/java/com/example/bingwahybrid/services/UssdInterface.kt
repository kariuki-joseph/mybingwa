package com.example.bingwahybrid.services

interface UssdInterface {
    fun dialUssd(ussdCode: String)
    fun cancelUssd()
}