package com.rexc0lt.angelnotes.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rexc0lt.angelnotes.AngelNotesApplication
import com.rexc0lt.angelnotes.NotesViewModel
import com.rexc0lt.angelnotes.NotesViewModelFactory
import com.rexc0lt.angelnotes.ui.screens.NoteEditorScreen
import com.rexc0lt.angelnotes.ui.screens.NotesListScreen

@Composable
fun AngelNotesApp() {
    val application = LocalContext.current.applicationContext as AngelNotesApplication
    val notesViewModel: NotesViewModel = viewModel(
        factory = NotesViewModelFactory(application.notesRepository),
    )
    val state by notesViewModel.uiState.collectAsStateWithLifecycle()

    if (state.isEditorOpen) {
        NoteEditorScreen(
            state = state,
            onBack = notesViewModel::closeEditor,
            onSave = notesViewModel::saveNote,
            onDelete = notesViewModel::deleteNote,
            onClearError = notesViewModel::clearError,
        )
    } else {
        NotesListScreen(
            state = state,
            onQueryChange = notesViewModel::onQueryChange,
            onOpenNote = notesViewModel::openNote,
            onNewNote = notesViewModel::openNewNote,
            onTogglePin = notesViewModel::togglePin,
            onDeleteNote = notesViewModel::deleteNote,
        )
    }
}
