package com.rexc0lt.angelnotes.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

class ImageStore(context: Context) {
    private val applicationContext = context.applicationContext
    val directory = File(applicationContext.filesDir, "images")

    fun resolve(path: String): File? {
        if (!path.startsWith("images/")) return null
        val filename = path.removePrefix("images/")
        if (!isSafeFilename(filename)) return null
        return File(directory, filename)
    }

    suspend fun importImage(uri: Uri): String = withContext(Dispatchers.IO) {
        if (!directory.exists() && !directory.mkdirs()) throw IOException("Unable to create image storage")
        val mimeType = applicationContext.contentResolver.getType(uri)
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            ?.let { ".$it" }
            .orEmpty()
        val filename = "image-${UUID.randomUUID()}$extension"
        val destination = File(directory, filename)
        try {
            val input = applicationContext.contentResolver.openInputStream(uri)
                ?: throw IOException("Unable to open selected image")
            input.use { source ->
                destination.outputStream().use { output ->
                    copyWithLimit(source, output, MAX_IMAGE_BYTES)
                }
            }
            "images/$filename"
        } catch (exception: Exception) {
            destination.delete()
            throw exception
        }
    }

    internal fun isSafeFilename(filename: String): Boolean =
        filename.isNotBlank() && filename != "." && filename != ".." &&
            !filename.contains('/') && !filename.contains('\\')
}
