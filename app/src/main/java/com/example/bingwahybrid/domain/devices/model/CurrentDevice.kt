package com.example.bingwahybrid.domain.devices.model

data class CurrentDevice(
    val isMIUI: Boolean = false,
    val isEMUI: Boolean = false,
    val isFuntouch: Boolean = false,
    val isOneUI: Boolean = false,
    val isVivo: Boolean = false,
    val isXiaomi: Boolean = false,
    val isSamsung: Boolean = false
)