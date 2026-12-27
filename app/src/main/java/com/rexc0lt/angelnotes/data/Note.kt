package com.rexc0lt.angelnotes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val priority: NotePriority = NotePriority.STANDARD,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)

enum class NotePriority {
    STANDARD,
    ELEVATED,
    CRITICAL,
}

data class NoteDraft(
    val title: String,
    val content: String,
    val priority: NotePriority = NotePriority.STANDARD,
    val isPinned: Boolean = false,
)
