package com.onebingwa.app.offers.domain.workflows

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferTransitionRule

fun supportsTopUpOption(sourceOffer: Offer?, nextOffer: Offer?): Boolean {
    if (sourceOffer == null || nextOffer == null) return false
    return nextOffer.price > sourceOffer.price
}

fun requiredTopUpAmount(paidAmount: Int, nextOffer: Offer): Int =
    (nextOffer.price - paidAmount).coerceAtLeast(0)

fun List<OfferTransitionRule>.sortedForTransitionExecution(): List<OfferTransitionRule> =
    sortedWith(compareBy({ it.priority }, { it.id }))

fun List<Pair<OfferTransitionRule, Offer>>.selectTopUpCandidate(
    sourceOffer: Offer,
): Pair<OfferTransitionRule, Offer>? =
    sortedWith(compareBy({ it.first.priority }, { it.first.id }))
        .firstOrNull { (rule, nextOffer) ->
            rule.requireTopUp && supportsTopUpOption(sourceOffer, nextOffer)
        }

fun List<Pair<OfferTransitionRule, Offer>>.withoutTopUpRules(
    sourceOffer: Offer,
): List<Pair<OfferTransitionRule, Offer>> =
    filterNot { (rule, nextOffer) ->
        rule.requireTopUp && supportsTopUpOption(sourceOffer, nextOffer)
    }
