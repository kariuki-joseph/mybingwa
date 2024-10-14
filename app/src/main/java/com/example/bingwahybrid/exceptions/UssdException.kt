package com.example.bingwahybrid.exceptions

class UssdException(message: String) : Exception(message) {
    companion object {
        private const val TAG = "UssdException"
    }
}