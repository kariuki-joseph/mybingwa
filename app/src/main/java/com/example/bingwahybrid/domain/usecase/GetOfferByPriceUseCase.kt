package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import javax.inject.Inject

class GetOfferByPriceUseCase @Inject constructor(
    private val offerRepository: OfferRepository,
) {
    suspend operator fun invoke(price: Int): Offer? {
        return offerRepository.getOfferByPrice(price)
    }
}