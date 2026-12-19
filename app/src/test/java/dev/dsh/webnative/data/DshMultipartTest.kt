package dev.dsh.webnative.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class DshMultipartTest {
    private fun build(boundary: String, metadata: String, bytes: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(("--$boundary\r\nContent-Disposition: form-data; name=\"bytes-0\"; filename=\"blob\"\r\nContent-Type: application/octet-stream\r\n\r\n").toByteArray())
        out.write(bytes)
        out.write(("\r\n--$boundary\r\nContent-Disposition: form-data; name=\"metadata\"\r\n\r\n").toByteArray())
        out.write(metadata.toByteArray(Charsets.UTF_8))
        out.write(("\r\n--$boundary--\r\n").toByteArray())
        return out.toByteArray()
    }

    @Test
    fun parsesMetadataAndRawBytesIncludingBinaryContent() {
        val bytes = byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x00, 0x0d, 0x0a, 0xff.toByte(), 0x7f)
        val meta = "{\"result\":{\"ok\":true,\"value\":{\"absolutePath\":\"C:\\\\a\\\\图.png\",\"eof\":true}}}"
        val body = build("----formdata-abc123", meta, bytes)
        val parsed = parseReadBytesMultipart("multipart/form-data; boundary=----formdata-abc123", body)
        assertEquals(meta, parsed?.metadataJson)
        assertArrayEquals(bytes, parsed?.bytes)
    }

    @Test
    fun toleratesQuotedBoundaryAndMissingBytes() {
        val body = ("--b0\r\nContent-Disposition: form-data; name=\"metadata\"\r\n\r\n{\"ok\":true}\r\n--b0--\r\n").toByteArray()
        val parsed = parseReadBytesMultipart("multipart/form-data; boundary=\"b0\"", body)
        assertEquals("{\"ok\":true}", parsed?.metadataJson)
        assertNull(parsed?.bytes)
        assertNull(parseReadBytesMultipart("application/json", body))
        assertNull(parseReadBytesMultipart("multipart/form-data; boundary=zzz", body))
    }

    @Test
    fun trailingCrLfIsNotPartOfBytes() {
        val bytes = "hello".toByteArray()
        val parsed = parseReadBytesMultipart("multipart/form-data; boundary=B", build("B", "{\"x\":1}", bytes))
        assertTrue(String(parsed!!.bytes!!).endsWith("hello"))
        assertEquals("hello", String(parsed.bytes!!))
    }
}
