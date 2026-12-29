package com.rexc0lt.angelnotes.data

import android.app.KeyguardManager
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PrivacySettings(
    val biometricEnabled: Boolean = false,
    val blockScreenshots: Boolean = false,
)

class PrivacySettingsRepository(context: Context) {
    private val applicationContext = context.applicationContext
    private val preferences = applicationContext.getSharedPreferences("privacy-settings", Context.MODE_PRIVATE)
    private val mutableSettings = MutableStateFlow(readSettings())
    val settings: StateFlow<PrivacySettings> = mutableSettings.asStateFlow()

    fun setBiometricEnabled(enabled: Boolean) {
        preferences.edit().putBoolean("biometric-enabled", enabled).apply()
        mutableSettings.value = readSettings()
    }

    fun setBlockScreenshots(enabled: Boolean) {
        preferences.edit().putBoolean("block-screenshots", enabled).apply()
        mutableSettings.value = readSettings()
    }

    fun canAuthenticate(): Boolean {
        val keyguard = applicationContext.getSystemService(KeyguardManager::class.java)
        return keyguard?.isDeviceSecure == true
    }

    private fun readSettings() = PrivacySettings(
        biometricEnabled = preferences.getBoolean("biometric-enabled", false),
        blockScreenshots = preferences.getBoolean("block-screenshots", false),
    )
}
