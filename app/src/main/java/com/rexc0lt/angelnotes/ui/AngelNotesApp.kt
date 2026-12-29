package com.rexc0lt.angelnotes.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rexc0lt.angelnotes.AngelNotesApplication
import com.rexc0lt.angelnotes.BackupViewModel
import com.rexc0lt.angelnotes.BackupViewModelFactory
import com.rexc0lt.angelnotes.NotesViewModel
import com.rexc0lt.angelnotes.NotesViewModelFactory
import com.rexc0lt.angelnotes.ui.screens.NoteEditorScreen
import com.rexc0lt.angelnotes.ui.screens.NotesListScreen
import com.rexc0lt.angelnotes.ui.screens.SettingsScreen

@Composable
fun AngelNotesApp() {
    val application = LocalContext.current.applicationContext as AngelNotesApplication
    val notesViewModel: NotesViewModel = viewModel(
        factory = NotesViewModelFactory(application.notesRepository),
    )
    val backupViewModel: BackupViewModel = viewModel(
        factory = BackupViewModelFactory(application.notesRepository, application.backupStore),
    )
    val state by notesViewModel.uiState.collectAsStateWithLifecycle()
    val backupState by backupViewModel.uiState.collectAsStateWithLifecycle()
    val privacySettings by application.privacySettingsRepository.settings.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }

    when {
        showSettings -> SettingsScreen(
            privacySettings = privacySettings,
            canAuthenticate = application.privacySettingsRepository.canAuthenticate(),
            backupState = backupState,
            onBiometricChange = application.privacySettingsRepository::setBiometricEnabled,
            onBlockScreenshotsChange = application.privacySettingsRepository::setBlockScreenshots,
            onExport = backupViewModel::exportLibrary,
            onImport = backupViewModel::importLibrary,
            onBack = { showSettings = false },
        )
        state.isEditorOpen -> NoteEditorScreen(
            state = state,
            imageStore = application.imageStore,
            onBack = notesViewModel::closeEditor,
            onSave = notesViewModel::saveNote,
            onDelete = notesViewModel::deleteNote,
            onClearError = notesViewModel::clearError,
        )
        else -> NotesListScreen(
            state = state,
            imageStore = application.imageStore,
            onQueryChange = notesViewModel::onQueryChange,
            onOpenNote = notesViewModel::openNote,
            onNewNote = notesViewModel::openNewNote,
            onTogglePin = notesViewModel::togglePin,
            onDeleteNote = notesViewModel::deleteNote,
            onOpenSettings = { showSettings = true },
        )
    }
}
