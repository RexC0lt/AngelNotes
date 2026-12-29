package com.rexc0lt.angelnotes.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException

class FileUtilsTest {
    @Test
    fun copiesContentWithinLimit() {
        val output = ByteArrayOutputStream()

        val count = copyWithLimit(
            ByteArrayInputStream("AngelNotes".toByteArray()),
            output,
            maximumBytes = 20,
        )

        assertEquals(10, count)
        assertEquals("AngelNotes", output.toString(Charsets.UTF_8.name()))
    }

    @Test(expected = IOException::class)
    fun rejectsContentAboveLimit() {
        copyWithLimit(
            ByteArrayInputStream(ByteArray(32)),
            ByteArrayOutputStream(),
            maximumBytes = 16,
        )
    }

    @Test
    fun readsUtf8TextWithinLimit() {
        val text = readTextWithLimit(
            ByteArrayInputStream("記録".toByteArray()),
            maximumBytes = 20,
        )

        assertEquals("記録", text)
    }
}
