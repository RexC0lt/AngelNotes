package com.rexc0lt.angelnotes

import com.rexc0lt.angelnotes.data.Note
import com.rexc0lt.angelnotes.data.NoteDraft
import com.rexc0lt.angelnotes.data.NotePriority
import com.rexc0lt.angelnotes.data.NotesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveNoteCreatesTrimmedRecordAndClosesEditor() = runTest(dispatcher) {
        val repository = FakeNotesRepository()
        val viewModel = NotesViewModel(repository)
        advanceUntilIdle()

        viewModel.openNewNote()
        viewModel.saveNote(NoteDraft(title = "  First contact  ", content = "  Memo data  "))
        advanceUntilIdle()

        val saved = repository.notes.value.single()
        assertEquals("First contact", saved.title)
        assertEquals("Memo data", saved.content)
        assertFalse(viewModel.uiState.value.isEditorOpen)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun saveNoteRejectsBlankTitle() = runTest(dispatcher) {
        val repository = FakeNotesRepository()
        val viewModel = NotesViewModel(repository)
        advanceUntilIdle()

        viewModel.openNewNote()
        viewModel.saveNote(NoteDraft(title = "   ", content = "Memo"))
        advanceUntilIdle()

        assertTrue(repository.notes.value.isEmpty())
        assertTrue(viewModel.uiState.value.isEditorOpen)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun saveNoteUpdatesExistingRecord() = runTest(dispatcher) {
        val existing = note(id = 1, title = "Before")
        val repository = FakeNotesRepository(listOf(existing))
        val viewModel = NotesViewModel(repository)
        advanceUntilIdle()

        viewModel.openNote(existing)
        viewModel.saveNote(
            NoteDraft(
                title = "After",
                content = "Updated",
                priority = NotePriority.CRITICAL,
                isPinned = true,
            ),
        )
        advanceUntilIdle()

        val updated = repository.notes.value.single()
        assertEquals("After", updated.title)
        assertEquals("Updated", updated.content)
        assertEquals(NotePriority.CRITICAL, updated.priority)
        assertTrue(updated.isPinned)
        assertFalse(viewModel.uiState.value.isEditorOpen)
    }

    @Test
    fun queryFiltersTitlesAndContentWithoutChangingTotal() = runTest(dispatcher) {
        val repository = FakeNotesRepository(
            listOf(
                note(id = 1, title = "Alpha", content = "First"),
                note(id = 2, title = "Beta", content = "Needle in archive"),
            ),
        )
        val viewModel = NotesViewModel(repository)
        advanceUntilIdle()

        viewModel.onQueryChange("alpha")
        assertEquals(listOf(1L), viewModel.uiState.value.notes.map { it.id })

        viewModel.onQueryChange("needle")
        assertEquals(listOf(2L), viewModel.uiState.value.notes.map { it.id })
        assertEquals(2, viewModel.uiState.value.totalCount)
    }

    @Test
    fun togglePinUpdatesRecord() = runTest(dispatcher) {
        val existing = note(id = 1, title = "Pinned")
        val repository = FakeNotesRepository(listOf(existing))
        val viewModel = NotesViewModel(repository)
        advanceUntilIdle()

        viewModel.togglePin(existing)
        advanceUntilIdle()

        assertTrue(repository.notes.value.single().isPinned)
        assertEquals(1, viewModel.uiState.value.pinnedCount)
    }

    @Test
    fun deleteNoteRemovesRecordAndClosesEditor() = runTest(dispatcher) {
        val existing = note(id = 1, title = "Delete me")
        val repository = FakeNotesRepository(listOf(existing))
        val viewModel = NotesViewModel(repository)
        advanceUntilIdle()

        viewModel.openNote(existing)
        viewModel.deleteNote(existing.id)
        advanceUntilIdle()

        assertTrue(repository.notes.value.isEmpty())
        assertFalse(viewModel.uiState.value.isEditorOpen)
        assertNull(viewModel.uiState.value.editorNote)
    }

    private fun note(
        id: Long,
        title: String,
        content: String = "",
        priority: NotePriority = NotePriority.STANDARD,
        isPinned: Boolean = false,
    ) = Note(
        id = id,
        title = title,
        content = content,
        priority = priority,
        isPinned = isPinned,
        createdAt = id,
        updatedAt = id,
    )

    private class FakeNotesRepository(initialNotes: List<Note> = emptyList()) : NotesRepository {
        val notes = MutableStateFlow(initialNotes)

        override fun observeNotes(): Flow<List<Note>> = notes

        override suspend fun createNote(draft: NoteDraft) {
            val nextId = (notes.value.maxOfOrNull { it.id } ?: 0L) + 1
            notes.update { current ->
                current + Note(
                    id = nextId,
                    title = draft.title,
                    content = draft.content,
                    priority = draft.priority,
                    isPinned = draft.isPinned,
                    createdAt = nextId,
                    updatedAt = nextId,
                )
            }
        }

        override suspend fun updateNote(id: Long, draft: NoteDraft) {
            notes.update { current ->
                current.map { note ->
                    if (note.id == id) {
                        note.copy(
                            title = draft.title,
                            content = draft.content,
                            priority = draft.priority,
                            isPinned = draft.isPinned,
                            updatedAt = note.updatedAt + 1,
                        )
                    } else {
                        note
                    }
                }
            }
        }

        override suspend fun setPinned(id: Long, isPinned: Boolean) {
            notes.update { current ->
                current.map { note ->
                    if (note.id == id) note.copy(isPinned = isPinned) else note
                }
            }
        }

        override suspend fun deleteNote(id: Long) {
            notes.update { current -> current.filterNot { it.id == id } }
        }

        override suspend fun replaceAll(notes: List<Note>) {
            this.notes.value = notes
        }
    }
}
