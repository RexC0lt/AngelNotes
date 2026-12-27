package com.rexc0lt.angelnotes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Database(entities = [Note::class], version = 1, exportSchema = false)
@TypeConverters(NotePriorityConverter::class)
abstract class AngelNotesDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var instance: AngelNotesDatabase? = null

        fun getInstance(context: Context): AngelNotesDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AngelNotesDatabase::class.java,
                    "angel-notes.db",
                ).build().also { instance = it }
            }
    }
}

class NotePriorityConverter {
    @TypeConverter
    fun toPriority(value: String): NotePriority = NotePriority.valueOf(value)

    @TypeConverter
    fun fromPriority(priority: NotePriority): String = priority.name
}
