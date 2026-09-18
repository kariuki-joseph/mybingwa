package com.onebingwa.app.successpatterns.application.enums

sealed interface SyncResult {
    data class Synchronized(val version: Int) : SyncResult
    data class AlreadyUpToDate(val version: Int) : SyncResult
}