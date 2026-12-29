package com.rexc0lt.angelnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<Note>>

    @Insert
    suspend fun insert(note: Note)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<Note>)

    @Query(
        "UPDATE notes SET title = :title, content = :content, priority = :priority, " +
            "isPinned = :isPinned, updatedAt = :updatedAt WHERE id = :id",
    )
    suspend fun update(
        id: Long,
        title: String,
        content: String,
        priority: NotePriority,
        isPinned: Boolean,
        updatedAt: Long,
    )

    @Query("UPDATE notes SET isPinned = :isPinned, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setPinned(id: Long, isPinned: Boolean, updatedAt: Long)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()
}
