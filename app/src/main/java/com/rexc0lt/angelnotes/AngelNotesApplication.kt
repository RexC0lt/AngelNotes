package com.rexc0lt.angelnotes

import android.app.Application
import com.rexc0lt.angelnotes.data.AngelNotesDatabase
import com.rexc0lt.angelnotes.data.NotesRepository
import com.rexc0lt.angelnotes.data.RoomNotesRepository

class AngelNotesApplication : Application() {
    val notesRepository: NotesRepository by lazy {
        RoomNotesRepository(AngelNotesDatabase.getInstance(this).noteDao())
    }
}
