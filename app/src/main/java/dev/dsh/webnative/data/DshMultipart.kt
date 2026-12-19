package dev.dsh.webnative.data

/**
 * Parsed `workspaceFiles/readBytes` multipart reply. The Host attaches the raw
 * bytes as a `bytes-0` form part and puts the RPC envelope JSON in `metadata`.
 */
data class DshMultipartReadBytes(val metadataJson: String?, val bytes: ByteArray?)

/**
 * Parse the multipart/form-data body of `workspaceFiles/readBytes`.
 *
 * The Host's boundary is ASCII; scanning the body as ISO-8859-1 keeps one
 * char per byte so index arithmetic maps straight back onto the byte array
 * (UTF-8 decoding is only done for the metadata part). Returns null when the
 * body has no recognizable parts.
 */
fun parseReadBytesMultipart(contentType: String, body: ByteArray): DshMultipartReadBytes? {
    val boundary = contentType.substringAfter("boundary=", "").trim().trim('"')
    if (boundary.isBlank()) return null
    val raw = String(body, Charsets.ISO_8859_1)
    val delimiter = "--$boundary"
    var metadata: String? = null
    var bytes: ByteArray? = null
    var pos = raw.indexOf(delimiter)
    while (pos >= 0) {
        var start = pos + delimiter.length
        if (raw.startsWith("--", start)) break
        if (raw.startsWith("\r\n", start)) start += 2
        val next = raw.indexOf("\r\n$delimiter", start)
        if (next < 0) break
        val headerEnd = raw.indexOf("\r\n\r\n", start)
        if (headerEnd in 0 until next) {
            val headers = raw.substring(start, headerEnd)
            val name = Regex("name=\"([^\"]+)\"").find(headers)?.groupValues?.get(1)
            val dataStart = headerEnd + 4
            when {
                name == "metadata" -> metadata = String(body, dataStart, next - dataStart, Charsets.UTF_8)
                name != null && name.startsWith("bytes-") -> bytes = body.copyOfRange(dataStart, next)
            }
        }
        pos = next + 2
    }
    if (metadata == null && bytes == null) return null
    return DshMultipartReadBytes(metadata, bytes)
}
