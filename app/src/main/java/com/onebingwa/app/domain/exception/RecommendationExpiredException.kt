package com.onebingwa.app.domain.exception

class RecommendationExpiredException(val phoneNumber: String) :
    Exception("Recommendation for $phoneNumber expired")