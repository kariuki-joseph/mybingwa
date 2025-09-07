package com.example.bingwahybrid.domain.offers.usecase

import android.util.Log
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class GetOffersUseCase @Inject constructor(
    private val offerRepository: OfferRepository,
) {
    private val _offers: MutableStateFlow<List<Offer>> = MutableStateFlow(emptyList())
    val offers: StateFlow<List<Offer>> = _offers.asStateFlow()

    suspend operator fun invoke(remote: Boolean = false): StateFlow<List<Offer>> {
        if (remote) {
            val onlineOffers = offerRepository.getMyOnlineOffers()
            _offers.value = onlineOffers
            Log.d("GetOffersUseCase", "Online Offers: $onlineOffers")
            return offers
        }

        val localOffers = offerRepository.getAllOffers()
        _offers.value = localOffers
        return offers
    }
}