package com.onebingwa.app.domain.offers.workflows

class DuplicateOfferTransitionRuleException(
    message: String = "This action already exists for the same offer, outcome, and target.",
) : Exception(message)
