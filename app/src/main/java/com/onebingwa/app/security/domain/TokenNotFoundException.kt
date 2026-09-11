package com.onebingwa.app.security.domain

class TokenNotFoundException(
    message: String = "Session expired. Please logout then login again."
) : Exception(message)

