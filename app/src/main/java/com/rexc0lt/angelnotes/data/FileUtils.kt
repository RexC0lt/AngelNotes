package com.rexc0lt.angelnotes.data

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

internal const val MAX_IMAGE_BYTES = 20L * 1024L * 1024L
internal const val MAX_BACKUP_BYTES = 200L * 1024L * 1024L
internal const val MAX_BACKUP_JSON_BYTES = 10L * 1024L * 1024L

internal fun copyWithLimit(input: InputStream, output: OutputStream, maximumBytes: Long): Long {
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0L
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        total += count
        if (total > maximumBytes) throw IOException("File exceeds the allowed size")
        output.write(buffer, 0, count)
    }
    return total
}

internal fun readTextWithLimit(input: InputStream, maximumBytes: Long): String {
    val output = java.io.ByteArrayOutputStream()
    copyWithLimit(input, output, maximumBytes)
    return output.toString(Charsets.UTF_8.name())
}
