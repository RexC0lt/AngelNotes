package com.rexc0lt.angelnotes.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rexc0lt.angelnotes.BackupUiState
import com.rexc0lt.angelnotes.data.PrivacySettings
import com.rexc0lt.angelnotes.ui.components.EvaLabel
import com.rexc0lt.angelnotes.ui.components.EvaPanel
import com.rexc0lt.angelnotes.ui.components.StatusLight
import com.rexc0lt.angelnotes.ui.components.evaGrid
import com.rexc0lt.angelnotes.ui.theme.EvaBlack
import com.rexc0lt.angelnotes.ui.theme.EvaGreen
import com.rexc0lt.angelnotes.ui.theme.EvaGreenDim
import com.rexc0lt.angelnotes.ui.theme.EvaLine
import com.rexc0lt.angelnotes.ui.theme.EvaMuted
import com.rexc0lt.angelnotes.ui.theme.EvaOrange
import com.rexc0lt.angelnotes.ui.theme.EvaPanelRaised
import com.rexc0lt.angelnotes.ui.theme.EvaRed
import com.rexc0lt.angelnotes.ui.theme.EvaText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    privacySettings: PrivacySettings,
    canAuthenticate: Boolean,
    backupState: BackupUiState,
    onBiometricChange: (Boolean) -> Unit,
    onBlockScreenshotsChange: (Boolean) -> Unit,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
    onBack: () -> Unit,
) {
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    var privacyError by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) onExport(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) pendingImport = uri
    }

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(EvaBlack)
            .evaGrid(),
        containerColor = Color.Transparent,
        topBar = { SettingsHeader(onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EvaPanel(accentColor = EvaGreen) {
                StatusLight(label = "PRIVACY CONTROLS // プライバシー")
                Spacer(Modifier.height(8.dp))
                EvaLabel(text = "SETTINGS STAY ON THIS DEVICE // 端末内に保存")
            }

            PrivacySettingRow(
                title = "BIOMETRIC APP LOCK",
                subtitle = "Require biometric or device credential after backgrounding // 生体認証",
                checked = privacySettings.biometricEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && !canAuthenticate) {
                        privacyError = "CONFIGURE A DEVICE CREDENTIAL OR BIOMETRIC FIRST // 認証を設定してください"
                    } else {
                        privacyError = null
                        onBiometricChange(enabled)
                    }
                },
            )
            PrivacySettingRow(
                title = "BLOCK SCREENSHOTS",
                subtitle = "FLAG_SECURE also hides app content in recents // スクリーンショット禁止",
                checked = privacySettings.blockScreenshots,
                onCheckedChange = {
                    privacyError = null
                    onBlockScreenshotsChange(it)
                },
            )
            if (privacyError != null) {
                EvaPanel(accentColor = EvaRed) {
                    EvaLabel(text = privacyError!!, color = EvaRed)
                }
            }

            EvaPanel(accentColor = EvaOrange) {
                StatusLight(label = "OFFLINE BACKUP // バックアップ", color = EvaOrange)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Export the complete note library and embedded images as one ZIP file. Import replaces all current notes and images.",
                    color = EvaText,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                EvaLabel(text = "PRIVACY SETTINGS ARE NOT INCLUDED // プライバシー設定は非対象")
                Spacer(Modifier.height(6.dp))
                EvaLabel(text = "ZIP BACKUPS ARE NOT ENCRYPTED // ZIPは暗号化されません", color = EvaOrange)
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
                        exportLauncher.launch("angelnotes-backup-$timestamp.zip")
                    },
                    enabled = !backupState.isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvaGreen,
                        contentColor = EvaBlack,
                    ),
                ) {
                    Icon(Icons.Outlined.Upload, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("EXPORT ZIP // 書き出し", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        importLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
                    },
                    enabled = !backupState.isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.dp, EvaOrange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EvaOrange),
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("IMPORT ZIP // 読み込み", style = MaterialTheme.typography.labelLarge)
                }
                if (backupState.isRunning) {
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = EvaGreen,
                        trackColor = EvaPanelRaised,
                    )
                }
                if (backupState.message != null) {
                    Spacer(Modifier.height(14.dp))
                    EvaLabel(text = backupState.message, color = EvaGreen)
                }
                if (backupState.errorMessage != null) {
                    Spacer(Modifier.height(14.dp))
                    EvaLabel(text = backupState.errorMessage, color = EvaRed)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    pendingImport?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = {
                Text(
                    text = "REPLACE LIBRARY? // 置き換え",
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(
                    text = "Importing this backup permanently replaces all current notes and embedded images. Export the current library first if you need a copy.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingImport = null
                        onImport(uri)
                    },
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvaRed,
                        contentColor = EvaBlack,
                    ),
                ) {
                    Text("REPLACE", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) {
                    Text("CANCEL", color = EvaMuted, style = MaterialTheme.typography.labelLarge)
                }
            },
            containerColor = com.rexc0lt.angelnotes.ui.theme.EvaPanel,
            titleContentColor = EvaOrange,
            textContentColor = EvaText,
            shape = RoundedCornerShape(3.dp),
        )
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(EvaBlack),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back to archive",
                    tint = EvaGreen,
                )
            }
            Column(Modifier.weight(1f)) {
                EvaLabel(text = "NERV // SYSTEM SETTINGS", color = EvaGreenDim)
                Text(
                    text = "PRIVACY & BACKUP",
                    color = EvaText,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            StatusLight(label = "LOCAL ONLY")
        }
        HorizontalDivider(color = EvaLine)
    }
}

@Composable
private fun PrivacySettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    EvaPanel(accentColor = if (checked) EvaGreen else EvaLine) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                EvaLabel(text = title, color = if (checked) EvaGreen else EvaText)
                Spacer(Modifier.height(6.dp))
                EvaLabel(text = subtitle)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = EvaBlack,
                    checkedTrackColor = EvaGreen,
                    checkedBorderColor = EvaGreen,
                    uncheckedThumbColor = EvaMuted,
                    uncheckedTrackColor = EvaPanelRaised,
                    uncheckedBorderColor = EvaLine,
                ),
            )
        }
    }
}
