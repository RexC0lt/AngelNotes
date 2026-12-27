package com.rexc0lt.angelnotes.data

import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeNotes(): Flow<List<Note>>

    suspend fun createNote(draft: NoteDraft)

    suspend fun updateNote(id: Long, draft: NoteDraft)

    suspend fun setPinned(id: Long, isPinned: Boolean)

    suspend fun deleteNote(id: Long)
}

class RoomNotesRepository(private val noteDao: NoteDao) : NotesRepository {
    override fun observeNotes(): Flow<List<Note>> = noteDao.observeNotes()

    override suspend fun createNote(draft: NoteDraft) {
        val now = System.currentTimeMillis()
        noteDao.insert(
            Note(
                title = draft.title,
                content = draft.content,
                priority = draft.priority,
                isPinned = draft.isPinned,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    override suspend fun updateNote(id: Long, draft: NoteDraft) {
        noteDao.update(
            id = id,
            title = draft.title,
            content = draft.content,
            priority = draft.priority,
            isPinned = draft.isPinned,
            updatedAt = System.currentTimeMillis(),
        )
    }

    override suspend fun setPinned(id: Long, isPinned: Boolean) {
        noteDao.setPinned(id, isPinned, System.currentTimeMillis())
    }

    override suspend fun deleteNote(id: Long) {
        noteDao.delete(id)
    }
}
