package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import javax.inject.Inject

class AddOfferUseCase @Inject constructor(
    private val offerRepository: OfferRepository
) {
    suspend operator fun invoke(offer: Offer){
        offerRepository.addOffer(offer)
    }
}