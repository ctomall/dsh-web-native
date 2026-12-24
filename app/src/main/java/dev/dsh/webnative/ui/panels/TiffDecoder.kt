package dev.dsh.webnative.ui.panels

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.InflaterInputStream

/** A decoded, tightly packed ARGB image from a baseline TIFF. */
data class TiffImage(
    val width: Int,
    val height: Int,
    val pixels: IntArray,
    val pageCount: Int = 1,
)

/** A decoded TIFF page together with the page index that was actually displayed. */
data class TiffPageResult(val image: TiffImage, val pageIndex: Int)

/**
 * Small baseline-TIFF reader for the document preview. Supports little/big
 * endian classic TIFF, 8-bit 1/3/4 sample RGB or grayscale, chunky packs and
 * uncompressed strips. Compressed/float/CMYK/planar TIFFs stay unsupported
 * and return null for the caller's generic decode error. Multi-page classic
 * TIFFs are decoded one explicitly requested page at a time (default first).
 */
fun decodeTiffArgb(data: ByteArray, pageIndex: Int = 0): TiffImage? = try {
    parseTiff(data, pageIndex)
} catch (_: Throwable) {
    null
}

/**
 * Decodes [pageIndex], or the first page when that remembered index is now
 * beyond the directory count. A damaged page inside a still-large directory
 * chain is not silently replaced. Negative indexes return null.
 */
internal fun decodeTiffPageOrFirst(data: ByteArray, pageIndex: Int): TiffPageResult? {
    if (pageIndex < 0) return null
    decodeTiffArgb(data, pageIndex)?.let { return TiffPageResult(it, pageIndex) }
    if (pageIndex == 0) return null
    val first = decodeTiffArgb(data, 0) ?: return null
    return if (pageIndex >= first.pageCount) TiffPageResult(first, 0) else null
}

private fun parseTiff(data: ByteArray, pageIndex: Int): TiffImage {
    require(data.size >= 8) { "TIFF header too short" }
    val order = when {
        data[0].toInt() == 'I'.code && data[1].toInt() == 'I'.code -> ByteOrder.LITTLE_ENDIAN
        data[0].toInt() == 'M'.code && data[1].toInt() == 'M'.code -> ByteOrder.BIG_ENDIAN
        else -> error("not TIFF")
    }
    val buf = ByteBuffer.wrap(data).order(order)
    fun u16(offset: Int): Int = buf.getShort(offset).toInt() and 0xffff
    fun u32(offset: Int): Long = buf.getInt(offset).toLong() and 0xffffffffL
    require(u16(2) == 42) { "bad TIFF magic" }
    val firstIfd = u32(4)
    require(firstIfd in 8..(data.size - 2).toLong()) { "bad IFD offset" }
    val directories = mutableListOf<Long>()
    run {
        var offset = firstIfd
        val seen = mutableSetOf<Long>()
        while (offset in 8..(data.size - 2).toLong() && seen.add(offset) && directories.size < 1000) {
            val entries = u16(offset.toInt())
            val nextAt = offset + 2 + entries * 12L
            if (nextAt + 4 > data.size) break
            directories += offset
            val next = u32(nextAt.toInt())
            if (next == 0L) break
            offset = next
        }
    }
    require(directories.isNotEmpty()) { "empty TIFF directories" }
    val pageCount = directories.size
    val ifd = directories.getOrNull(pageIndex) ?: error("TIFF page out of range")
    val count = u16(ifd.toInt())
    require(ifd + 2 + count * 12L <= data.size) { "truncated IFD" }

    val tags = mutableMapOf<Int, LongArray>()
    for (i in 0 until count) {
        val entry = ifd.toInt() + 2 + i * 12
        val tag = u16(entry)
        if (tag !in INTERESTING_TAGS) continue
        val type = u16(entry + 2)
        val n = u32(entry + 4)
        require(n in 1..1_000_000L) { "bad tag count" }
        val unit = when (type) {
            1, 2 -> 1
            3 -> 2
            4 -> 4
            else -> { tags[tag] = longArrayOf(-1); continue }
        }
        val bytes = n * unit
        val base = if (bytes <= 4) entry + 8 else u32(entry + 8).toInt()
        require(base >= 0 && base + bytes <= data.size) { "tag outside TIFF" }
        val values = LongArray(n.toInt())
        for (j in 0 until n.toInt()) {
            val at = base + j * unit
            values[j] = when (type) {
                1 -> data[at].toLong() and 0xffL
                3 -> u16(at).toLong()
                4 -> u32(at)
                else -> 0L
            }
        }
        tags[tag] = values
    }

    val width = tags[256]?.firstOrNull()?.toInt() ?: error("missing width")
    val height = tags[257]?.firstOrNull()?.toInt() ?: error("missing height")
    require(width in 1..8192 && height in 1..8192 && width.toLong() * height <= 16_000_000L) { "bad TIFF size" }
    val compression = tags[259]?.firstOrNull()?.toInt() ?: 1
    require(compression in setOf(1, 5, 8, 32946, 32773)) { "unsupported TIFF compression" }
    val predictor = tags[317]?.firstOrNull()?.toInt() ?: 1
    require(predictor == 1 || predictor == 2) { "unsupported TIFF predictor" }
    val orientation = tags[274]?.firstOrNull()?.toInt() ?: 1
    require(orientation in 1..8) { "bad TIFF orientation" }
    val samples = tags[277]?.firstOrNull()?.toInt() ?: 1
    require(samples in 1..4) { "unsupported sample count" }
    val bits = tags[258]
    val sampleFormat = tags[339]?.firstOrNull()?.toInt() ?: 1
    require(
        bits != null && bits.size >= samples &&
            bits.all { it == bits[0] } &&
            (bits[0] == 8L || bits[0] == 16L || (bits[0] == 32L && sampleFormat == 3)),
    ) { "only 8/16-bit integer or 32-bit float TIFF is supported" }
    val bytesPerSample = (bits[0] / 8L).toInt()
    val isFloat = bytesPerSample == 4
    if (isFloat) require(predictor == 1) { "float TIFF predictor unsupported" }
    val photometric = tags[262]?.firstOrNull()?.toInt() ?: 1
    require(photometric in 0..3) { "unsupported photometric" }
    if (isFloat) require(photometric != 3) { "float palette TIFF unsupported" }
    if (photometric == 2) require(samples == 3 || samples == 4) { "RGB needs 3/4 samples" }
    if (photometric == 3) require(samples == 1) { "palette TIFF needs one sample" }
    val paletteEntries = if (bytesPerSample == 2) 65_536 else 256
    val colorMap = if (photometric == 3) {
        val map = tags[320] ?: error("palette TIFF missing ColorMap")
        require(map.size >= paletteEntries * 3) { "palette TIFF ColorMap too short" }
        map
    } else null
    val planar = tags[284]?.firstOrNull()?.toInt() ?: 1
    require(planar in 1..2) { "unsupported planar configuration" }
    val extraSamples = tags[338]?.firstOrNull()?.toInt() ?: 0
    val rowBytes = width * samples * bytesPerSample
    val total = rowBytes * height
    val raw = ByteArray(total)
    fun decodeChunk(off: Int, len: Int): ByteArray {
        require(off >= 0 && len >= 0 && off + len <= data.size) { "chunk outside TIFF" }
        return when (compression) {
            1 -> data.copyOfRange(off, off + len)
            8, 32946 -> InflaterInputStream(ByteArrayInputStream(data, off, len)).use { it.readBytes() }
            32773 -> unpackPackBits(data, off, len)
            else -> unpackTiffLzw(data, off, len)
        }
    }
    fun undoPredictor(buffer: ByteArray, blockWidth: Int, blockHeight: Int, stride: Int, channels: Int = samples) {
        if (predictor != 2) return
        if (bytesPerSample == 2) {
            val little = order == ByteOrder.LITTLE_ENDIAN
            fun readSample(at: Int): Int =
                if (little) (buffer[at].toInt() and 0xff) or ((buffer[at + 1].toInt() and 0xff) shl 8)
                else ((buffer[at].toInt() and 0xff) shl 8) or (buffer[at + 1].toInt() and 0xff)
            for (row in 0 until blockHeight) {
                val start = row * stride
                for (x in 1 until blockWidth) {
                    for (channel in 0 until channels) {
                        val at = start + (x * channels + channel) * 2
                        val value = (readSample(at) + readSample(at - channels * 2)) and 0xffff
                        if (little) {
                            buffer[at] = value.toByte()
                            buffer[at + 1] = (value ushr 8).toByte()
                        } else {
                            buffer[at] = (value ushr 8).toByte()
                            buffer[at + 1] = value.toByte()
                        }
                    }
                }
            }
        } else {
            for (row in 0 until blockHeight) {
                val start = row * stride
                for (i in channels until stride) {
                    buffer[start + i] = ((buffer[start + i].toInt() and 0xff) +
                        (buffer[start + i - channels].toInt() and 0xff)).toByte()
                }
            }
        }
    }
    val tileWidth = tags[322]?.firstOrNull()?.toInt() ?: 0
    val tileHeight = tags[323]?.firstOrNull()?.toInt() ?: 0
    val tileOffsets = tags[324]
    val tileCounts = tags[325]
    if (tileOffsets != null || tileCounts != null) {
        require(
            tileWidth in 1..8192 && tileHeight in 1..8192 &&
                tileWidth.toLong() * tileHeight <= 16_000_000L &&
                tileOffsets != null && tileCounts != null && tileOffsets.size == tileCounts.size,
        ) { "bad TIFF tile table" }
        val across = (width + tileWidth - 1) / tileWidth
        val down = (height + tileHeight - 1) / tileHeight
        val tilesPerPlane = across * down
        if (planar == 1) {
            require(tileOffsets.size >= tilesPerPlane) { "TIFF tiles incomplete" }
            val tileRowBytes = tileWidth * samples * bytesPerSample
            val tileBytes = tileRowBytes * tileHeight
            for (ty in 0 until down) {
                for (tx in 0 until across) {
                    val index = ty * across + tx
                    val tile = decodeChunk(tileOffsets[index].toInt(), tileCounts[index].toInt())
                    require(tile.size >= tileBytes) { "TIFF tile too short" }
                    undoPredictor(tile, tileWidth, tileHeight, tileRowBytes)
                    val copyWidth = minOf(tileWidth, width - tx * tileWidth)
                    val copyRows = minOf(tileHeight, height - ty * tileHeight)
                    val copyBytes = copyWidth * samples * bytesPerSample
                    for (y in 0 until copyRows) {
                        val dest = ((ty * tileHeight + y) * width + tx * tileWidth) * samples * bytesPerSample
                        tile.copyInto(raw, dest, y * tileRowBytes, y * tileRowBytes + copyBytes)
                    }
                }
            }
        } else {
            require(tileOffsets.size >= samples * tilesPerPlane) { "planar TIFF tiles incomplete" }
            val tileRowBytes = tileWidth * bytesPerSample
            val tileBytes = tileRowBytes * tileHeight
            for (sample in 0 until samples) {
                for (ty in 0 until down) {
                    for (tx in 0 until across) {
                        val index = sample * tilesPerPlane + ty * across + tx
                        val tile = decodeChunk(tileOffsets[index].toInt(), tileCounts[index].toInt())
                        require(tile.size >= tileBytes) { "planar TIFF tile too short" }
                        undoPredictor(tile, tileWidth, tileHeight, tileRowBytes, channels = 1)
                        val copyWidth = minOf(tileWidth, width - tx * tileWidth)
                        val copyRows = minOf(tileHeight, height - ty * tileHeight)
                        for (y in 0 until copyRows) {
                            val srcRow = y * tileRowBytes
                            val destRow = ((ty * tileHeight + y) * width + tx * tileWidth) * samples * bytesPerSample
                            for (x in 0 until copyWidth) {
                                val src = srcRow + x * bytesPerSample
                                val dst = destRow + x * samples * bytesPerSample + sample * bytesPerSample
                                for (byte in 0 until bytesPerSample) raw[dst + byte] = tile[src + byte]
                            }
                        }
                    }
                }
            }
        }
    } else if (planar == 2) {
        val stripOffsets = tags[273] ?: error("missing strips")
        val stripCounts = tags[279] ?: error("missing strip sizes")
        require(stripOffsets.size == stripCounts.size) { "strip table mismatch" }
        val rowsPerStrip = (tags[278]?.firstOrNull()?.toInt() ?: height).takeIf { it > 0 } ?: height
        val stripsPerPlane = (height + rowsPerStrip - 1) / rowsPerStrip
        require(stripOffsets.size >= samples * stripsPerPlane) { "planar TIFF strips incomplete" }
        val planeRowBytes = width * bytesPerSample
        for (sample in 0 until samples) {
            for (planeStrip in 0 until stripsPerPlane) {
                val index = sample * stripsPerPlane + planeStrip
                val decoded = decodeChunk(stripOffsets[index].toInt(), stripCounts[index].toInt())
                val rowStart = planeStrip * rowsPerStrip
                val rows = minOf(rowsPerStrip, height - rowStart)
                val needed = rows * planeRowBytes
                require(decoded.size >= needed) { "planar TIFF strip too short" }
                undoPredictor(decoded, width, rows, planeRowBytes, channels = 1)
                for (row in 0 until rows) {
                    for (x in 0 until width) {
                        val src = (row * width + x) * bytesPerSample
                        val dst = (((rowStart + row) * width + x) * samples + sample) * bytesPerSample
                        for (byte in 0 until bytesPerSample) raw[dst + byte] = decoded[src + byte]
                    }
                }
            }
        }
    } else {
        val stripOffsets = tags[273] ?: error("missing strips")
        val stripCounts = tags[279] ?: error("missing strip sizes")
        require(stripOffsets.size == stripCounts.size) { "strip table mismatch" }
        var copied = 0
        var strip = 0
        while (copied < total && strip < stripOffsets.size) {
            val decoded = decodeChunk(stripOffsets[strip].toInt(), stripCounts[strip].toInt())
            val take = minOf(decoded.size, total - copied)
            decoded.copyInto(raw, copied, 0, take)
            copied += take
            strip++
        }
        require(copied == total) { "TIFF strips incomplete" }
        undoPredictor(raw, width, height, rowBytes)
    }

    fun wideSample(at: Int): Int = if (order == ByteOrder.LITTLE_ENDIAN) {
        (raw[at].toInt() and 0xff) or ((raw[at + 1].toInt() and 0xff) shl 8)
    } else {
        ((raw[at].toInt() and 0xff) shl 8) or (raw[at + 1].toInt() and 0xff)
    }
    val rawView = ByteBuffer.wrap(raw).order(order)
    fun unitByte(value: Float): Int =
        if (value.isNaN()) 0 else (value.coerceIn(0f, 1f) * 255f + 0.5f).toInt().coerceIn(0, 255)
    val pixels = IntArray(width * height)
    for (i in pixels.indices) {
        val o = i * samples * bytesPerSample
        val a: Int
        var r: Int
        var g: Int
        var b: Int
        if (photometric == 2) {
            if (isFloat) {
                r = unitByte(rawView.getFloat(o))
                g = unitByte(rawView.getFloat(o + 4))
                b = unitByte(rawView.getFloat(o + 8))
                a = if (samples == 4) unitByte(rawView.getFloat(o + 12)) else 0xff
            } else if (bytesPerSample == 2) {
                r = wideSample(o) ushr 8
                g = wideSample(o + 2) ushr 8
                b = wideSample(o + 4) ushr 8
                a = if (samples == 4) wideSample(o + 6) ushr 8 else 0xff
            } else {
                r = raw[o].toInt() and 0xff
                g = raw[o + 1].toInt() and 0xff
                b = raw[o + 2].toInt() and 0xff
                a = if (samples == 4) raw[o + 3].toInt() and 0xff else 0xff
            }
        } else if (colorMap != null) {
            val index = if (bytesPerSample == 2) wideSample(o) else raw[o].toInt() and 0xff
            r = (colorMap[index].toInt() and 0xffff) ushr 8
            g = (colorMap[paletteEntries + index].toInt() and 0xffff) ushr 8
            b = (colorMap[paletteEntries * 2 + index].toInt() and 0xffff) ushr 8
            a = 0xff
        } else {
            val gray = if (isFloat) {
                val value = rawView.getFloat(o)
                unitByte(if (photometric == 0) 1f - value else value)
            } else {
                val rawGray = if (bytesPerSample == 2) wideSample(o) ushr 8 else raw[o].toInt() and 0xff
                // PhotometricInterpretation 0 = WhiteIsZero: invert it for ARGB display.
                if (photometric == 0) 255 - rawGray else rawGray
            }
            r = gray
            g = r
            b = r
            a = if (samples == 2) {
                if (isFloat) unitByte(rawView.getFloat(o + 4))
                else if (bytesPerSample == 2) wideSample(o + 2) ushr 8 else raw[o + 1].toInt() and 0xff
            } else 0xff
        }
        if (extraSamples == 1) {
            // ExtraSamples=1 means associated (premultiplied) alpha; Android ARGB is straight.
            if (a == 0) {
                r = 0
                g = 0
                b = 0
            } else if (a < 255) {
                r = ((r * 255 + a / 2) / a).coerceAtMost(255)
                g = ((g * 255 + a / 2) / a).coerceAtMost(255)
                b = ((b * 255 + a / 2) / a).coerceAtMost(255)
            }
        }
        pixels[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
    }
    if (orientation == 1) return TiffImage(width, height, pixels, pageCount)
    val rotated = orientation >= 5
    val outWidth = if (rotated) height else width
    val outHeight = if (rotated) width else height
    val out = IntArray(outWidth * outHeight)
    for (y in 0 until height) {
        for (x in 0 until width) {
            val dx: Int
            val dy: Int
            when (orientation) {
                2 -> { dx = width - 1 - x; dy = y }
                3 -> { dx = width - 1 - x; dy = height - 1 - y }
                4 -> { dx = x; dy = height - 1 - y }
                5 -> { dx = y; dy = x }
                6 -> { dx = height - 1 - y; dy = x }
                7 -> { dx = height - 1 - y; dy = width - 1 - x }
                else -> { dx = y; dy = width - 1 - x }
            }
            out[dy * outWidth + dx] = pixels[y * width + x]
        }
    }
    return TiffImage(outWidth, outHeight, out, pageCount)
}

private fun unpackPackBits(data: ByteArray, offset: Int, length: Int): ByteArray {
    val out = ByteArrayOutputStream()
    var i = offset
    val end = offset + length
    while (i < end) {
        val n = data[i++].toInt()
        if (n >= 0) {
            val count = n + 1
            require(i + count <= end) { "truncated PackBits literal" }
            out.write(data, i, count)
            i += count
        } else if (n != -128) {
            require(i < end) { "truncated PackBits run" }
            val value = data[i++].toInt() and 0xff
            repeat(1 - n) { out.write(value) }
        }
    }
    return out.toByteArray()
}

/** TIFF LZW: MSB-first 9-12 bit codes, CLEAR=256, EOI=257, early change at 511/1023/2047. */
private fun unpackTiffLzw(data: ByteArray, offset: Int, length: Int): ByteArray {
    val table = ArrayList<ByteArray>(4096)
    var codeSize = 9
    var bitPos = 0
    fun resetTable() {
        table.clear()
        for (i in 0..255) table.add(byteArrayOf(i.toByte()))
        table.add(ByteArray(0)) // CLEAR
        table.add(ByteArray(0)) // EOI
        codeSize = 9
    }
    fun readCode(): Int {
        if (bitPos + codeSize > length * 8) return -1
        var code = 0
        repeat(codeSize) {
            val b = data[offset + (bitPos ushr 3)].toInt() and 0xff
            code = (code shl 1) or ((b shr (7 - (bitPos and 7))) and 1)
            bitPos++
        }
        return code
    }
    resetTable()
    val out = ByteArrayOutputStream()
    var old: ByteArray? = null
    while (true) {
        val code = readCode()
        if (code < 0) break
        if (code == 256) {
            resetTable()
            old = null
            continue
        }
        if (code == 257) break
        val entry = when {
            code < table.size -> table[code]
            code == table.size && old != null -> old + old[0]
            else -> error("bad TIFF LZW code")
        }
        out.write(entry)
        if (old != null && table.size < 4096) table.add(old + entry[0])
        old = entry
        if (table.size == 511 || table.size == 1023 || table.size == 2047) codeSize += 1
    }
    return out.toByteArray()
}

private val INTERESTING_TAGS = setOf(
    256, 257, 258, 259, 262, 273, 274, 277, 278, 279, 284, 317, 320, 322, 323, 324, 325, 338, 339,
)
