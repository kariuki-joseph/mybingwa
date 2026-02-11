package com.example.bingwahybrid.domain.updates.enums

sealed class UpdateState {
    data object Loading : UpdateState()
    data object UpToDate : UpdateState()
    data class UpdateRequired(
        val apkUrl: String,
        val changelog: String,
        val isMandatory: Boolean,
        val versionCode: String,
    ) : UpdateState()
    data class Downloading(val progress: Int) : UpdateState()
    data object Installing: UpdateState()
    data class Error(val message: String) : UpdateState()
}