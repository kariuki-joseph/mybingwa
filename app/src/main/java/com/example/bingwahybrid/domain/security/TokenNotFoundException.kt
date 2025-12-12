package com.example.bingwahybrid.domain.security

class TokenNotFoundException(
    message: String = "Session expired. Please logout then login again."
) : Exception(message)

