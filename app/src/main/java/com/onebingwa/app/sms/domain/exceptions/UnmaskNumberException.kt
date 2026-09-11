package com.onebingwa.app.sms.domain.exceptions

class UnmaskNumberException(
    message: String = "Customer number is masked and must be unmasked before processing",
) : Exception(message)
