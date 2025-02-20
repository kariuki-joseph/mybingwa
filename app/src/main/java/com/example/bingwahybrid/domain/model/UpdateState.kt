package com.example.bingwahybrid.domain.model

sealed class UpdateState {
    data object Loading : UpdateState()
    data object UpToDate : UpdateState()
    data class UpdateRequired(
        val apkUrl: String,
        val changelog: String,
        val isMandatory: Boolean,
        val versionCode: String,
    ) : UpdateState()
    data object Downloading : UpdateState()
    data class Error(val message: String) : UpdateState()
}
