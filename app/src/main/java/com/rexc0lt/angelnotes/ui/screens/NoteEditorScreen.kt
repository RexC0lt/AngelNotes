package com.rexc0lt.angelnotes.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rexc0lt.angelnotes.NotesUiState
import com.rexc0lt.angelnotes.data.ImageStore
import com.rexc0lt.angelnotes.data.NoteDraft
import com.rexc0lt.angelnotes.data.NotePriority
import com.rexc0lt.angelnotes.ui.components.DeleteNoteDialog
import com.rexc0lt.angelnotes.ui.components.EvaLabel
import com.rexc0lt.angelnotes.ui.components.EvaPanel
import com.rexc0lt.angelnotes.ui.components.EvaTextField
import com.rexc0lt.angelnotes.ui.components.StatusLight
import com.rexc0lt.angelnotes.ui.components.evaGrid
import com.rexc0lt.angelnotes.ui.components.priorityColor
import com.rexc0lt.angelnotes.ui.markdown.MarkdownRenderer
import com.rexc0lt.angelnotes.ui.theme.EvaBlack
import com.rexc0lt.angelnotes.ui.theme.EvaGreen
import com.rexc0lt.angelnotes.ui.theme.EvaGreenDim
import com.rexc0lt.angelnotes.ui.theme.EvaLine
import com.rexc0lt.angelnotes.ui.theme.EvaMuted
import com.rexc0lt.angelnotes.ui.theme.EvaOrange
import com.rexc0lt.angelnotes.ui.theme.EvaPanel
import com.rexc0lt.angelnotes.ui.theme.EvaPanelRaised
import com.rexc0lt.angelnotes.ui.theme.EvaRed
import com.rexc0lt.angelnotes.ui.theme.EvaText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun NoteEditorScreen(
    state: NotesUiState,
    imageStore: ImageStore,
    onBack: () -> Unit,
    onSave: (NoteDraft) -> Unit,
    onDelete: (Long) -> Unit,
    onClearError: () -> Unit,
) {
    val note = state.editorNote
    var title by remember(note?.id) { mutableStateOf(note?.title.orEmpty()) }
    var content by remember(note?.id) { mutableStateOf(note?.content.orEmpty()) }
    var priority by remember(note?.id) { mutableStateOf(note?.priority ?: NotePriority.STANDARD) }
    var isPinned by remember(note?.id) { mutableStateOf(note?.isPinned ?: false) }
    var showDeleteDialog by remember(note?.id) { mutableStateOf(false) }
    var isPreview by remember(note?.id) { mutableStateOf(false) }
    var isImportingImage by remember(note?.id) { mutableStateOf(false) }
    var imageError by remember(note?.id) { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            isImportingImage = true
            imageError = null
            coroutineScope.launch {
                try {
                    val path = imageStore.importImage(uri)
                    content = appendImageMarkdown(content, path)
                    isPreview = true
                    onClearError()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    imageError = exception.localizedMessage ?: "IMAGE IMPORT FAILED // 画像読込失敗"
                } finally {
                    isImportingImage = false
                }
            }
        }
    }

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(EvaBlack)
            .evaGrid(),
        containerColor = Color.Transparent,
        topBar = {
            EditorHeader(isNew = note == null, onBack = onBack)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            EvaPanel(accentColor = if (note == null) EvaGreen else EvaOrange) {
                StatusLight(
                    label = if (note == null) "NEW RECORD // 新規" else "RECORD LINKED // 連携",
                    color = if (note == null) EvaGreen else EvaOrange,
                )
                Spacer(Modifier.height(8.dp))
                EvaLabel(
                    text = if (note == null) {
                        "UNSAVED DATA WILL BE STORED LOCALLY ON COMMIT"
                    } else {
                        "ID ${note.id.toString().padStart(4, '0')} // LAST SYNC ${note.updatedAt}"
                    },
                )
            }

            SectionLabel("01 // DESIGNATION")
            EvaTextField(
                value = title,
                onValueChange = {
                    title = it
                    onClearError()
                },
                label = "TITLE // タイトル",
                singleLine = true,
            )

            SectionLabel("02 // THREAT LEVEL")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NotePriority.entries.forEach { option ->
                    PriorityOption(
                        priority = option,
                        selected = priority == option,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            priority = option
                            onClearError()
                        },
                    )
                }
            }

            EvaPanel(accentColor = if (isPinned) EvaOrange else EvaLine) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        EvaLabel(text = "PIN TO TOP // 固定", color = if (isPinned) EvaOrange else EvaText)
                        Spacer(Modifier.height(4.dp))
                        EvaLabel(text = "PRIORITY MARKER IN RECORD LOG")
                    }
                    Switch(
                        checked = isPinned,
                        onCheckedChange = {
                            isPinned = it
                            onClearError()
                        },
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

            Row(verticalAlignment = Alignment.CenterVertically) {
                EvaLabel(
                    text = "03 // MEMO DATA",
                    modifier = Modifier.weight(1f),
                    color = EvaGreen,
                )
                TextButton(onClick = { isPreview = false }) {
                    Text(
                        "WRITE",
                        color = if (!isPreview) EvaGreen else EvaMuted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                TextButton(onClick = { isPreview = true }) {
                    Text(
                        "PREVIEW",
                        color = if (isPreview) EvaGreen else EvaMuted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            OutlinedButton(
                onClick = { imageLauncher.launch(arrayOf("image/*")) },
                enabled = !isImportingImage,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.dp, EvaGreenDim),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EvaGreen),
            ) {
                Icon(Icons.Outlined.Image, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isImportingImage) "IMPORTING IMAGE // 読込中" else "EMBED IMAGE // 画像を追加",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            if (isPreview) {
                EvaPanel(accentColor = EvaGreen) {
                    if (content.isBlank()) {
                        EvaLabel(text = "NO CONTENT // 記録なし")
                    } else {
                        MarkdownRenderer(
                            source = content,
                            imageStore = imageStore,
                            textColor = EvaText,
                        )
                    }
                }
            } else {
                EvaTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        onClearError()
                    },
                    label = "MARKDOWN SOURCE // 記録内容",
                    minLines = 10,
                )
                EvaLabel(
                    text = "# HEADERS  •  - [ ] CHECKLISTS  •  ``` CODE  •  > QUOTES  •  **BOLD**  •  *ITALIC*",
                )
            }

            if (imageError != null) {
                EvaPanel(accentColor = EvaRed) {
                    EvaLabel(text = imageError!!, color = EvaRed)
                }
            }
            if (state.errorMessage != null) {
                EvaPanel(accentColor = EvaRed) {
                    EvaLabel(text = state.errorMessage, color = EvaRed)
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        NoteDraft(
                            title = title,
                            content = content,
                            priority = priority,
                            isPinned = isPinned,
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(3.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EvaGreen,
                    contentColor = EvaBlack,
                ),
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("COMMIT RECORD // 保存", style = MaterialTheme.typography.labelLarge)
            }

            if (note != null) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.dp, EvaRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EvaRed),
                ) {
                    Text("PURGE RECORD // 削除", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(28.dp)
                        .height(2.dp)
                        .background(EvaGreenDim),
                )
                Spacer(Modifier.width(10.dp))
                EvaLabel(text = "OFFLINE STORAGE // LOCAL ARCHIVE // A.T. FIELD STABLE")
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showDeleteDialog && note != null) {
        DeleteNoteDialog(
            noteTitle = note.title,
            onConfirm = {
                showDeleteDialog = false
                onDelete(note.id)
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

private fun appendImageMarkdown(content: String, path: String): String {
    val image = "![Embedded image]($path)"
    return if (content.isBlank()) {
        "$image\n"
    } else {
        "${content.trimEnd()}\n\n$image\n"
    }
}

@Composable
private fun EditorHeader(
    isNew: Boolean,
    onBack: () -> Unit,
) {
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
                EvaLabel(text = "NERV // RECORD EDITOR", color = EvaGreenDim)
                Text(
                    text = if (isNew) "NEW RECORD" else "EDIT RECORD",
                    color = EvaText,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            StatusLight(label = "UNSAVED", color = EvaOrange)
        }
        HorizontalDivider(color = EvaLine)
    }
}

@Composable
private fun SectionLabel(text: String) {
    EvaLabel(
        text = text,
        modifier = Modifier.padding(top = 8.dp),
        color = EvaGreen,
    )
}

@Composable
private fun PriorityOption(
    priority: NotePriority,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = priorityColor(priority)
    val shape = RoundedCornerShape(3.dp)
    Column(
        modifier = modifier
            .background(if (selected) color.copy(alpha = 0.12f) else EvaPanel, shape)
            .border(1.dp, if (selected) color else EvaLine, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .width(if (selected) 28.dp else 12.dp)
                .height(2.dp)
                .background(if (selected) color else EvaLine),
        )
        Spacer(Modifier.height(9.dp))
        EvaLabel(
            text = priorityLabelText(priority),
            color = if (selected) color else EvaMuted,
            maxLines = 1,
        )
        EvaLabel(
            text = priorityJapaneseLabel(priority),
            color = if (selected) color else EvaMuted,
        )
    }
}

private fun priorityLabelText(priority: NotePriority): String = when (priority) {
    NotePriority.STANDARD -> "ROUTINE"
    NotePriority.ELEVATED -> "ELEVATED"
    NotePriority.CRITICAL -> "CRITICAL"
}

private fun priorityJapaneseLabel(priority: NotePriority): String = when (priority) {
    NotePriority.STANDARD -> "通常"
    NotePriority.ELEVATED -> "注意"
    NotePriority.CRITICAL -> "警告"
}
