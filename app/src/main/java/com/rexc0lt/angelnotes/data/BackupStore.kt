package com.rexc0lt.angelnotes.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupStore(context: Context, private val imageStore: ImageStore) {
    private val applicationContext = context.applicationContext

    suspend fun exportLibrary(notes: List<Note>, uri: Uri) = withContext(Dispatchers.IO) {
        val root = JSONObject()
            .put("formatVersion", FORMAT_VERSION)
            .put("notes", JSONArray().apply {
                notes.forEach { note -> put(note.toJson()) }
            })
        val output = applicationContext.contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("Unable to open backup destination")
        output.use { destination ->
            ZipOutputStream(BufferedOutputStream(destination)).use { zip ->
                zip.putNextEntry(ZipEntry("notes.json"))
                zip.write(root.toString().toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                imageStore.directory.listFiles()?.sortedBy { it.name }?.forEach { file ->
                    if (file.isFile) {
                        zip.putNextEntry(ZipEntry("images/${file.name}"))
                        file.inputStream().use { input -> input.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }
        }
    }

    suspend fun importLibrary(
        uri: Uri,
        replaceNotes: suspend (List<Note>) -> Unit,
    ): Int = withContext(Dispatchers.IO) {
        val stagingDirectory = File(applicationContext.filesDir, "import-${UUID.randomUUID()}")
        val stagedImages = File(stagingDirectory, "images")
        if (!stagedImages.mkdirs()) throw IOException("Unable to create import staging directory")
        try {
            var jsonText: String? = null
            var totalBytes = 0L
            var entryCount = 0
            val input = applicationContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Unable to open backup")
            input.use { source ->
                ZipInputStream(BufferedInputStream(source)).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        entryCount += 1
                        if (entryCount > MAX_ZIP_ENTRIES) throw IOException("Backup contains too many files")
                        if (!entry.isDirectory) {
                            when {
                                entry.name == "notes.json" -> {
                                    if (jsonText != null) throw IOException("Backup contains duplicate notes.json")
                                    val text = readTextWithLimit(zip, MAX_BACKUP_JSON_BYTES)
                                    jsonText = text
                                    totalBytes += text.toByteArray(Charsets.UTF_8).size
                                }
                                entry.name.startsWith("images/") -> {
                                    val filename = entry.name.removePrefix("images/")
                                    if (!imageStore.isSafeFilename(filename)) {
                                        throw IOException("Backup contains an unsafe image path")
                                    }
                                    val destination = File(stagedImages, filename)
                                    if (destination.exists()) throw IOException("Backup contains duplicate images")
                                    destination.outputStream().use { output ->
                                        totalBytes += copyWithLimit(zip, output, MAX_IMAGE_BYTES)
                                    }
                                }
                            }
                        }
                        if (totalBytes > MAX_BACKUP_BYTES) throw IOException("Backup exceeds the allowed size")
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }
            val notes = parseNotes(jsonText ?: throw IOException("Backup is missing notes.json"))
            applyImport(stagingDirectory, stagedImages, notes, replaceNotes)
            notes.size
        } finally {
            stagingDirectory.deleteRecursively()
        }
    }

    private suspend fun applyImport(
        stagingDirectory: File,
        stagedImages: File,
        notes: List<Note>,
        replaceNotes: suspend (List<Note>) -> Unit,
    ) {
        val backupDirectory = File(applicationContext.filesDir, "images-backup-${UUID.randomUUID()}")
        val hadOriginalImages = imageStore.directory.exists()
        var originalMoved = false
        var stagedMoved = false
        var applied = false
        try {
            if (hadOriginalImages) {
                if (!imageStore.directory.renameTo(backupDirectory)) {
                    throw IOException("Unable to stage current images")
                }
                originalMoved = true
            }
            if (!stagedImages.renameTo(imageStore.directory)) {
                throw IOException("Unable to install imported images")
            }
            stagedMoved = true
            replaceNotes(notes)
            applied = true
        } catch (exception: Exception) {
            if (stagedMoved) imageStore.directory.deleteRecursively()
            if (originalMoved && !backupDirectory.renameTo(imageStore.directory)) {
                exception.addSuppressed(IOException("Unable to restore current images"))
            }
            throw exception
        } finally {
            stagingDirectory.deleteRecursively()
            if (applied) backupDirectory.deleteRecursively()
        }
    }

    private fun parseNotes(jsonText: String): List<Note> {
        try {
            val root = JSONObject(jsonText)
            if (root.getInt("formatVersion") != FORMAT_VERSION) {
                throw IOException("Unsupported backup version")
            }
            val array = root.getJSONArray("notes")
            if (array.length() > MAX_NOTES) throw IOException("Backup contains too many notes")
            val notes = List(array.length()) { index ->
                val item = array.getJSONObject(index)
                Note(
                    id = item.getLong("id"),
                    title = item.getString("title"),
                    content = item.optString("content"),
                    priority = NotePriority.valueOf(item.optString("priority", NotePriority.STANDARD.name)),
                    isPinned = item.optBoolean("isPinned"),
                    createdAt = item.getLong("createdAt"),
                    updatedAt = item.getLong("updatedAt"),
                )
            }
            if (notes.any { it.id <= 0L || it.title.isBlank() }) {
                throw IOException("Backup contains invalid notes")
            }
            if (notes.map { it.id }.distinct().size != notes.size) {
                throw IOException("Backup contains duplicate note IDs")
            }
            return notes
        } catch (exception: Exception) {
            if (exception is IOException) throw exception
            throw IOException("Invalid AngelNotes backup", exception)
        }
    }

    private fun Note.toJson() = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("content", content)
        .put("priority", priority.name)
        .put("isPinned", isPinned)
        .put("createdAt", createdAt)
        .put("updatedAt", updatedAt)

    private companion object {
        const val FORMAT_VERSION = 1
        const val MAX_ZIP_ENTRIES = 5000
        const val MAX_NOTES = 10000
    }
}
