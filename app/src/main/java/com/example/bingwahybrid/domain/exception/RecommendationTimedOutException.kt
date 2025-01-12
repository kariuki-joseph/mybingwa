package com.example.bingwahybrid.domain.exception

class RecommendationTimedOutException(val phoneNumber: String): Exception("Recommendation timed out for $phoneNumber")