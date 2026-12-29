package com.rexc0lt.angelnotes

import android.app.KeyguardManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.rexc0lt.angelnotes.data.PrivacySettingsRepository
import com.rexc0lt.angelnotes.ui.AngelNotesApp
import com.rexc0lt.angelnotes.ui.screens.AppLockScreen
import com.rexc0lt.angelnotes.ui.theme.AngelNotesTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

data class AppLockState(
    val isLoading: Boolean = true,
    val isLocked: Boolean = true,
    val isAuthenticating: Boolean = false,
    val message: String? = null,
)

class MainActivity : ComponentActivity() {
    private lateinit var privacySettings: PrivacySettingsRepository
    private val lockState = MutableStateFlow(AppLockState())
    private var settingsLoaded = false
    private var biometricEnabled = false
    private var authenticated = false
    private var promptInProgress = false
    private var authenticationMessage: String? = null
    private var cancellationSignal: CancellationSignal? = null

    private val credentialLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            completeAuthenticationSuccess()
        } else {
            completeAuthenticationFailure("AUTHENTICATION CANCELED // 認証キャンセル")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        privacySettings = (application as AngelNotesApplication).privacySettingsRepository
        enableEdgeToEdge()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                privacySettings.settings.collect { settings ->
                    val wasLoaded = settingsLoaded
                    val wasEnabled = biometricEnabled
                    biometricEnabled = settings.biometricEnabled
                    if (!settings.biometricEnabled || (wasLoaded && !wasEnabled)) {
                        authenticated = true
                    }
                    settingsLoaded = true
                    applyScreenshotProtection(settings.blockScreenshots)
                    updateLockState()
                    requestAuthenticationIfNeeded()
                }
            }
        }
        setContent {
            val state by lockState.collectAsStateWithLifecycle()
            AngelNotesTheme {
                if (state.isLoading || state.isLocked) {
                    AppLockScreen(
                        isLoading = state.isLoading,
                        isAuthenticating = state.isAuthenticating,
                        message = state.message,
                        onUnlock = ::requestAuthenticationIfNeeded,
                    )
                } else {
                    AngelNotesApp()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        requestAuthenticationIfNeeded()
    }

    override fun onStop() {
        if (!promptInProgress) {
            authenticated = false
            updateLockState()
        }
        super.onStop()
    }

    override fun onDestroy() {
        cancellationSignal?.cancel()
        cancellationSignal = null
        super.onDestroy()
    }

    private fun applyScreenshotProtection(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun requestAuthenticationIfNeeded() {
        if (!settingsLoaded) return
        if (!biometricEnabled) {
            authenticated = true
            updateLockState()
            return
        }
        if (authenticated || promptInProgress) return
        if (!privacySettings.canAuthenticate()) {
            authenticationMessage = "DEVICE CREDENTIAL NOT CONFIGURED // 端末認証を設定してください"
            updateLockState()
            return
        }
        promptInProgress = true
        authenticationMessage = null
        updateLockState()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            showFrameworkBiometricPrompt()
        } else {
            showDeviceCredentialPrompt()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    @Suppress("DEPRECATION")
    private fun showFrameworkBiometricPrompt() {
        val signal = CancellationSignal()
        cancellationSignal = signal
        val prompt = BiometricPrompt.Builder(this)
            .setTitle("Unlock AngelNotes")
            .setSubtitle("Biometric or device credential required")
            .setDescription("Authenticate to access your local note archive")
            .setDeviceCredentialAllowed(true)
            .build()
        prompt.authenticate(
            signal,
            mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    completeAuthenticationSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    completeAuthenticationFailure(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    authenticationMessage = "BIOMETRIC NOT RECOGNIZED // 再試行してください"
                    updateLockState()
                }
            },
        )
    }

    @Suppress("DEPRECATION")
    private fun showDeviceCredentialPrompt() {
        val keyguard = getSystemService(KeyguardManager::class.java)
        val intent = keyguard?.createConfirmDeviceCredentialIntent(
            "Unlock AngelNotes",
            "Verify your device credential",
        )
        if (intent == null) {
            completeAuthenticationFailure("DEVICE CREDENTIAL UNAVAILABLE // 端末認証を利用できません")
        } else {
            credentialLauncher.launch(intent)
        }
    }

    private fun completeAuthenticationSuccess() {
        promptInProgress = false
        authenticated = true
        authenticationMessage = null
        cancellationSignal = null
        updateLockState()
    }

    private fun completeAuthenticationFailure(message: String) {
        promptInProgress = false
        authenticated = false
        authenticationMessage = message
        cancellationSignal = null
        updateLockState()
    }

    private fun updateLockState() {
        lockState.value = AppLockState(
            isLoading = !settingsLoaded,
            isLocked = biometricEnabled && !authenticated,
            isAuthenticating = promptInProgress,
            message = authenticationMessage,
        )
    }
}
