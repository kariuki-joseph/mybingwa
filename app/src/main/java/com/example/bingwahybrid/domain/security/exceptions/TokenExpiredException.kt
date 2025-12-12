package com.example.bingwahybrid.domain.security.exceptions

class TokenExpiredException(
    message: String = "Session expired. You might need to connect to the internet"
) : Exception(message)