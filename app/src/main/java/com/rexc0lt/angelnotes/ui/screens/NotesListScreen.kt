package com.rexc0lt.angelnotes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rexc0lt.angelnotes.NotesUiState
import com.rexc0lt.angelnotes.data.ImageStore
import com.rexc0lt.angelnotes.data.Note
import com.rexc0lt.angelnotes.ui.components.DeleteNoteDialog
import com.rexc0lt.angelnotes.ui.components.EvaLabel
import com.rexc0lt.angelnotes.ui.components.EvaPanel
import com.rexc0lt.angelnotes.ui.components.EvaTextField
import com.rexc0lt.angelnotes.ui.components.PriorityTag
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
import com.rexc0lt.angelnotes.ui.theme.EvaRed
import com.rexc0lt.angelnotes.ui.theme.EvaText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesListScreen(
    state: NotesUiState,
    imageStore: ImageStore,
    onQueryChange: (String) -> Unit,
    onOpenNote: (Note) -> Unit,
    onNewNote: () -> Unit,
    onTogglePin: (Note) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onOpenSettings: () -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<Note?>(null) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(EvaBlack)
            .evaGrid(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewNote,
                shape = RoundedCornerShape(3.dp),
                containerColor = EvaGreen,
                contentColor = EvaBlack,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("NEW RECORD", style = MaterialTheme.typography.labelLarge) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ArchiveHeader(onOpenSettings)
            }
            item {
                EvaTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    label = "SEARCH ARCHIVE // 検索",
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = null,
                            tint = EvaMuted,
                        )
                    },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "Clear search",
                                    tint = EvaMuted,
                                )
                            }
                        }
                    },
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCell(
                        modifier = Modifier.weight(1f),
                        value = state.totalCount,
                        label = "RECORDS // 記録",
                        color = EvaGreen,
                    )
                    StatCell(
                        modifier = Modifier.weight(1f),
                        value = state.pinnedCount,
                        label = "PINNED // 固定",
                        color = EvaOrange,
                    )
                    StatCell(
                        modifier = Modifier.weight(1f),
                        value = state.criticalCount,
                        label = "CRITICAL // 警告",
                        color = EvaRed,
                    )
                }
            }
            if (state.errorMessage != null) {
                item {
                    EvaPanel(accentColor = EvaRed) {
                        EvaLabel(text = state.errorMessage, color = EvaRed)
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "RECORD LOG",
                        modifier = Modifier.weight(1f),
                        color = EvaText,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    EvaLabel(text = "${state.notes.size} VISIBLE // 表示")
                }
            }
            if (state.isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = EvaGreen,
                        trackColor = EvaPanel,
                    )
                }
            } else if (state.notes.isEmpty()) {
                item {
                    EmptyArchive(query = state.query)
                }
            } else {
                items(items = state.notes, key = { note -> note.id }) { note ->
                    NoteCard(
                        note = note,
                        imageStore = imageStore,
                        onOpen = { onOpenNote(note) },
                        onTogglePin = { onTogglePin(note) },
                        onDelete = { pendingDelete = note },
                    )
                }
            }
        }
    }

    pendingDelete?.let { note ->
        DeleteNoteDialog(
            noteTitle = note.title,
            onConfirm = {
                onDeleteNote(note.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun ArchiveHeader(onOpenSettings: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EvaLabel(
                text = "NERV // RECORD TERMINAL",
                modifier = Modifier.weight(1f),
                color = EvaGreenDim,
            )
            StatusLight(label = "LINK ACTIVE")
            IconButton(onClick = onOpenSettings) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "Privacy and backup settings",
                    tint = EvaGreen,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "ANGEL NOTES",
            color = EvaText,
            style = MaterialTheme.typography.displaySmall,
        )
        EvaLabel(
            text = "記録端末  /  PERSONAL ARCHIVE  /  CLEARANCE 01",
            color = EvaGreen,
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = 18.dp),
            color = EvaLine,
        )
    }
}

@Composable
private fun StatCell(
    value: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(EvaPanel, RoundedCornerShape(3.dp))
            .border(1.dp, EvaLine, RoundedCornerShape(3.dp))
            .padding(vertical = 12.dp, horizontal = 10.dp),
    ) {
        Box(
            Modifier
                .width(24.dp)
                .height(2.dp)
                .background(color),
        )
        Spacer(Modifier.height(9.dp))
        Text(
            text = value.toString().padStart(2, '0'),
            color = color,
            style = MaterialTheme.typography.headlineMedium,
        )
        EvaLabel(text = label, maxLines = 2)
    }
}

@Composable
private fun EmptyArchive(query: String) {
    EvaPanel(accentColor = EvaOrange) {
        StatusLight(
            label = if (query.isBlank()) "AWAITING INPUT" else "NO MATCH",
            color = EvaOrange,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = if (query.isBlank()) "NO RECORDS FOUND" else "ARCHIVE QUERY EMPTY",
            color = EvaText,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (query.isBlank()) {
                "Initialize a new record to begin your local archive.\n新しい記録を作成してください。"
            } else {
                "No designation or memo matches the current query.\n検索条件に一致する記録がありません。"
            },
            color = EvaMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun NoteCard(
    note: Note,
    imageStore: ImageStore,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    val accent = priorityColor(note.priority)
    val formattedDate = remember(note.updatedAt) {
        SimpleDateFormat("yyyy.MM.dd // HH:mm", Locale.US).format(Date(note.updatedAt))
    }

    EvaPanel(
        modifier = Modifier.fillMaxWidth(),
        accentColor = accent,
        onClick = onOpen,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                PriorityTag(note.priority)
            }
            EvaLabel(text = formattedDate)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = note.title,
            color = EvaText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleLarge,
        )
        if (note.content.isNotBlank()) {
            Spacer(Modifier.height(7.dp))
            MarkdownRenderer(
                source = note.content,
                imageStore = imageStore,
                textColor = EvaMuted,
                maxBlocks = 5,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EvaLabel(
                text = if (note.isPinned) "PINNED // 固定" else "LOCAL // 保存済み",
                modifier = Modifier.weight(1f),
                color = if (note.isPinned) EvaOrange else EvaGreenDim,
            )
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (note.isPinned) "Unpin note" else "Pin note",
                    tint = if (note.isPinned) EvaOrange else EvaMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete note",
                    tint = EvaMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}
