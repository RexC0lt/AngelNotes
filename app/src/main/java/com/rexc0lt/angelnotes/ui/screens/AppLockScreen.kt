package com.rexc0lt.angelnotes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rexc0lt.angelnotes.ui.components.EvaLabel
import com.rexc0lt.angelnotes.ui.components.EvaPanel
import com.rexc0lt.angelnotes.ui.components.StatusLight
import com.rexc0lt.angelnotes.ui.components.evaGrid
import com.rexc0lt.angelnotes.ui.theme.EvaBlack
import com.rexc0lt.angelnotes.ui.theme.EvaGreen
import com.rexc0lt.angelnotes.ui.theme.EvaOrange
import com.rexc0lt.angelnotes.ui.theme.EvaText

@Composable
fun AppLockScreen(
    isLoading: Boolean,
    isAuthenticating: Boolean,
    message: String?,
    onUnlock: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EvaBlack)
            .evaGrid()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        EvaPanel(
            modifier = Modifier.fillMaxWidth(),
            accentColor = if (isLoading) EvaGreen else EvaOrange,
        ) {
            StatusLight(
                label = when {
                    isLoading -> "CHECKING PRIVACY // 確認"
                    isAuthenticating -> "AUTHENTICATING // 認証"
                    else -> "ARCHIVE LOCKED // ロック"
                },
                color = if (isLoading) EvaGreen else EvaOrange,
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "ANGEL NOTES",
                color = EvaText,
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(8.dp))
            EvaLabel(text = "BIOMETRIC / DEVICE CREDENTIAL REQUIRED // 生体認証")
            if (message != null) {
                Spacer(Modifier.height(16.dp))
                EvaLabel(text = message, color = EvaOrange)
            }
            if (!isLoading) {
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onUnlock,
                    enabled = !isAuthenticating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvaGreen,
                        contentColor = EvaBlack,
                    ),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("UNLOCK ARCHIVE // 解錠", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
