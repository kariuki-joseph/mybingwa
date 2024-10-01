plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
}

buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin) // Update to the latest version
        classpath(libs.hilt.android.gradle.plugin)
    }
}