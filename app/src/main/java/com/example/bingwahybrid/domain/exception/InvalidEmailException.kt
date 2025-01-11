package com.example.bingwahybrid.domain.exception

class InvalidEmailException(message: String): Exception(message) {
    companion object {
        private const val TAG = "InvalidEmailException"
    }
}