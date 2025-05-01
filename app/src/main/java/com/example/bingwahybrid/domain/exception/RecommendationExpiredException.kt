package com.example.bingwahybrid.domain.exception

class RecommendationExpiredException(val phoneNumber: String) :
    Exception("Recommendation for $phoneNumber expired")