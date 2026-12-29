package com.rexc0lt.angelnotes

import android.app.Application
import com.rexc0lt.angelnotes.data.AngelNotesDatabase
import com.rexc0lt.angelnotes.data.BackupStore
import com.rexc0lt.angelnotes.data.ImageStore
import com.rexc0lt.angelnotes.data.NotesRepository
import com.rexc0lt.angelnotes.data.PrivacySettingsRepository
import com.rexc0lt.angelnotes.data.RoomNotesRepository

class AngelNotesApplication : Application() {
    val database: AngelNotesDatabase by lazy {
        AngelNotesDatabase.getInstance(this)
    }

    val notesRepository: NotesRepository by lazy {
        RoomNotesRepository(database)
    }

    val imageStore: ImageStore by lazy {
        ImageStore(this)
    }

    val privacySettingsRepository: PrivacySettingsRepository by lazy {
        PrivacySettingsRepository(this)
    }

    val backupStore: BackupStore by lazy {
        BackupStore(this, imageStore)
    }
}
