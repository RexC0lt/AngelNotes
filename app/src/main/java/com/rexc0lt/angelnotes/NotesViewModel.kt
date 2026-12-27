package com.rexc0lt.angelnotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rexc0lt.angelnotes.data.Note
import com.rexc0lt.angelnotes.data.NoteDraft
import com.rexc0lt.angelnotes.data.NotePriority
import com.rexc0lt.angelnotes.data.NotesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val query: String = "",
    val totalCount: Int = 0,
    val pinnedCount: Int = 0,
    val criticalCount: Int = 0,
    val isLoading: Boolean = true,
    val isEditorOpen: Boolean = false,
    val editorNote: Note? = null,
    val errorMessage: String? = null,
)

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {
    private val mutableUiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = mutableUiState.asStateFlow()

    private var allNotes: List<Note> = emptyList()

    init {
        viewModelScope.launch {
            repository.observeNotes().collect { notes ->
                allNotes = notes
                mutableUiState.update { state ->
                    state.copy(
                        notes = filterNotes(notes, state.query),
                        totalCount = notes.size,
                        pinnedCount = notes.count { it.isPinned },
                        criticalCount = notes.count { it.priority == NotePriority.CRITICAL },
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        mutableUiState.update { state ->
            state.copy(
                query = query,
                notes = filterNotes(allNotes, query),
                errorMessage = null,
            )
        }
    }

    fun openNewNote() {
        mutableUiState.update {
            it.copy(isEditorOpen = true, editorNote = null, errorMessage = null)
        }
    }

    fun openNote(note: Note) {
        mutableUiState.update {
            it.copy(isEditorOpen = true, editorNote = note, errorMessage = null)
        }
    }

    fun closeEditor() {
        mutableUiState.update {
            it.copy(isEditorOpen = false, editorNote = null, errorMessage = null)
        }
    }

    fun clearError() {
        mutableUiState.update { it.copy(errorMessage = null) }
    }

    fun saveNote(draft: NoteDraft) {
        val title = draft.title.trim()
        if (title.isEmpty()) {
            mutableUiState.update {
                it.copy(errorMessage = "DESIGNATION REQUIRED // タイトルを入力してください")
            }
            return
        }

        val normalizedDraft = draft.copy(title = title, content = draft.content.trim())
        viewModelScope.launch {
            try {
                val editingNote = mutableUiState.value.editorNote
                if (editingNote == null) {
                    repository.createNote(normalizedDraft)
                } else {
                    repository.updateNote(editingNote.id, normalizedDraft)
                }
                mutableUiState.update {
                    it.copy(isEditorOpen = false, editorNote = null, errorMessage = null)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                showStorageError()
            }
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            try {
                repository.setPinned(note.id, !note.isPinned)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                showStorageError()
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteNote(id)
                mutableUiState.update { state ->
                    if (state.editorNote?.id == id) {
                        state.copy(isEditorOpen = false, editorNote = null, errorMessage = null)
                    } else {
                        state.copy(errorMessage = null)
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                showStorageError()
            }
        }
    }

    private fun showStorageError() {
        mutableUiState.update {
            it.copy(errorMessage = "LOCAL STORE FAILURE // 記録を保存できません")
        }
    }

    private fun filterNotes(notes: List<Note>, query: String): List<Note> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) return notes
        return notes.filter { note ->
            note.title.contains(normalizedQuery, ignoreCase = true) ||
                note.content.contains(normalizedQuery, ignoreCase = true)
        }
    }
}

class NotesViewModelFactory(private val repository: NotesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(NotesViewModel::class.java))
        @Suppress("UNCHECKED_CAST")
        return NotesViewModel(repository) as T
    }
}
