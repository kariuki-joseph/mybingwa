package com.example.bingwahybrid.domain.usecase.portal.events

sealed class OfferEvent(eventName: String){
    data object Sync: OfferEvent("offers.sync")
}