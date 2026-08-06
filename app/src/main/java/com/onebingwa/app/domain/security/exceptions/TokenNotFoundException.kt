package com.onebingwa.app.domain.security.exceptions

class TokenNotFoundException(
    message: String = "Session expired. Please logout then login again."
) : Exception(message)