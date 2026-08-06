package com.onebingwa.app.domain.security

class TokenNotFoundException(
    message: String = "Session expired. Please logout then login again."
) : Exception(message)

