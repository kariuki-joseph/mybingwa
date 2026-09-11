package com.onebingwa.app.security.domain.exceptions

class TokenNotFoundException(
    message: String = "Session expired. Please logout then login again."
) : Exception(message)