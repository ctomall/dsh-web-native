package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Base64
import java.util.zip.DeflaterOutputStream

class TiffCompressionTest {
    private fun tiff(
        compression: Int,
        strip: ByteArray,
        predictor: Int = 1,
        orientation: Int? = null,
        width: Int = 2,
        height: Int = 1,
        photometric: Int = 2,
        samples: Int = 3,
        colorMap: ShortArray? = null,
        extraSamples: Int? = null,
        bitDepth: Int = 8,
        sampleFormat: Int? = null,
    ): ByteArray {
        val entries = 9 + (if (predictor == 1) 0 else 1) + (if (orientation == null) 0 else 1) +
            (if (colorMap == null) 0 else 1) + (if (extraSamples == null) 0 else 1) +
            (if (sampleFormat == null) 0 else 1)
        val bitsOffset = 8 + 2 + entries * 12 + 4
        val colorMapOffset = bitsOffset + samples * 2
        val stripOffset = if (colorMap == null) bitsOffset + 8 else colorMapOffset + colorMap.size * 2
        val b = ByteBuffer.allocate(stripOffset + strip.size + 16).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()); b.put('I'.code.toByte()); b.putShort(42); b.putInt(8)
        b.position(8); b.putShort(entries.toShort())
        fun shortEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        fun longEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(4); b.putInt(1); b.putInt(value)
        }
        shortEntry(256, width); shortEntry(257, height)
        if (samples <= 2) {
            shortEntry(258, bitDepth)
        } else {
            b.putShort(258); b.putShort(3); b.putInt(samples); b.putInt(bitsOffset)
        }
        shortEntry(259, compression); shortEntry(262, photometric); longEntry(273, stripOffset)
        shortEntry(277, samples); shortEntry(278, 1); longEntry(279, strip.size)
        if (colorMap != null) {
            b.putShort(320); b.putShort(3); b.putInt(colorMap.size); b.putInt(colorMapOffset)
        }
        if (predictor != 1) shortEntry(317, predictor)
        if (orientation != null) shortEntry(274, orientation)
        if (extraSamples != null) shortEntry(338, extraSamples)
        if (sampleFormat != null) shortEntry(339, sampleFormat)
        b.putInt(0)
        b.position(bitsOffset); repeat(samples) { b.putShort(bitDepth.toShort()) }
        if (colorMap != null) {
            b.position(colorMapOffset)
            colorMap.forEach { b.putShort(it) }
        }
        b.position(stripOffset); b.put(strip)
        return b.array()
    }

    private fun tiledGray(
        width: Int,
        height: Int,
        tileWidth: Int,
        tileHeight: Int,
        pixels: IntArray,
        predictor: Int = 1,
        bitDepth: Int = 8,
    ): ByteArray {
        val across = (width + tileWidth - 1) / tileWidth
        val down = (height + tileHeight - 1) / tileHeight
        val tileCount = across * down
        val entries = 10 + (if (predictor == 1) 0 else 1)
        val offsetsAt = 8 + 2 + entries * 12 + 4
        val countsAt = offsetsAt + tileCount * 4
        val dataAt = countsAt + tileCount * 4
        val bytesPerSample = if (bitDepth == 16) 2 else 1
        val tileSize = tileWidth * tileHeight * bytesPerSample
        val b = ByteBuffer.allocate(dataAt + tileCount * tileSize).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()); b.put('I'.code.toByte()); b.putShort(42); b.putInt(8)
        b.position(8); b.putShort(entries.toShort())
        fun shortEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        shortEntry(256, width); shortEntry(257, height); shortEntry(258, bitDepth); shortEntry(259, 1)
        shortEntry(262, 1); shortEntry(277, 1)
        if (predictor != 1) shortEntry(317, predictor)
        shortEntry(322, tileWidth); shortEntry(323, tileHeight)
        b.putShort(324); b.putShort(4); b.putInt(tileCount); b.putInt(offsetsAt)
        b.putShort(325); b.putShort(4); b.putInt(tileCount); b.putInt(countsAt)
        b.putInt(0)
        b.position(offsetsAt); repeat(tileCount) { b.putInt(dataAt + it * tileSize) }
        b.position(countsAt); repeat(tileCount) { b.putInt(tileSize) }
        b.position(dataAt)
        for (ty in 0 until down) for (tx in 0 until across) {
            for (y in 0 until tileHeight) for (x in 0 until tileWidth) {
                val px = tx * tileWidth + x
                val py = ty * tileHeight + y
                val value = if (px < width && py < height) pixels[py * width + px] else 0
                val previous = if (x > 0) {
                    val prevPx = tx * tileWidth + x - 1
                    if (prevPx < width) pixels[py * width + prevPx] else 0
                } else 0
                val stored = if (predictor == 2) {
                    (value - previous) and (if (bitDepth == 16) 0xffff else 0xff)
                } else value
                if (bitDepth == 16) b.putShort(stored.toShort()) else b.put(stored.toByte())
            }
        }
        return b.array()
    }

    private fun planarRgb(
        width: Int,
        height: Int,
        rowsPerStrip: Int,
        red: IntArray,
        green: IntArray,
        blue: IntArray,
        predictor: Int = 1,
    ): ByteArray {
        val samples = 3
        val stripsPerPlane = (height + rowsPerStrip - 1) / rowsPerStrip
        val stripCount = samples * stripsPerPlane
        val entries = 10 + (if (predictor == 1) 0 else 1)
        val offsetsAt = 8 + 2 + entries * 12 + 4
        val countsAt = offsetsAt + stripCount * 4
        val bitsAt = countsAt + stripCount * 4
        val dataAt = bitsAt + 6
        val planes = listOf(red, green, blue)
        val chunks = mutableListOf<ByteArray>()
        for (sample in 0 until samples) {
            for (strip in 0 until stripsPerPlane) {
                val out = ByteArrayOutputStream()
                val yStart = strip * rowsPerStrip
                val yEnd = minOf(height, yStart + rowsPerStrip)
                for (y in yStart until yEnd) {
                    for (x in 0 until width) {
                        val value = planes[sample][y * width + x]
                        val previous = if (x > 0) planes[sample][y * width + x - 1] else 0
                        out.write(if (predictor == 2) (value - previous) and 0xff else value)
                    }
                }
                chunks.add(out.toByteArray())
            }
        }
        val b = ByteBuffer.allocate(dataAt + chunks.sumOf { it.size }).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()); b.put('I'.code.toByte()); b.putShort(42); b.putInt(8)
        b.position(8); b.putShort(entries.toShort())
        fun shortEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        shortEntry(256, width); shortEntry(257, height)
        b.putShort(258); b.putShort(3); b.putInt(samples); b.putInt(bitsAt)
        shortEntry(259, 1); shortEntry(262, 2)
        b.putShort(273); b.putShort(4); b.putInt(stripCount); b.putInt(offsetsAt)
        shortEntry(277, samples); shortEntry(278, rowsPerStrip)
        b.putShort(279); b.putShort(4); b.putInt(stripCount); b.putInt(countsAt)
        shortEntry(284, 2)
        if (predictor != 1) shortEntry(317, predictor)
        b.putInt(0)
        b.position(bitsAt); repeat(samples) { b.putShort(8) }
        b.position(offsetsAt)
        var cursor = dataAt
        for (chunk in chunks) { b.putInt(cursor); cursor += chunk.size }
        b.position(countsAt)
        for (chunk in chunks) b.putInt(chunk.size)
        b.position(dataAt)
        for (chunk in chunks) b.put(chunk)
        return b.array()
    }

    @Test
    fun decodesPlanarSeparateRgbStripsAcrossRows() {
        val red = intArrayOf(10, 20, 30, 40, 50, 60, 70, 80, 90)
        val green = intArrayOf(15, 25, 35, 45, 55, 65, 75, 85, 95)
        val blue = intArrayOf(105, 115, 125, 135, 145, 155, 165, 175, 185)
        val image = decodeTiffArgb(planarRgb(3, 3, 2, red, green, blue))
        assertNotNull(image)
        val expected = IntArray(9) { i -> (0xff shl 24) or (red[i] shl 16) or (green[i] shl 8) or blue[i] }
        assertArrayEquals(expected, image!!.pixels)
    }

    @Test
    fun decodesPlanarSeparateRgbWithPredictorResetPerStripRow() {
        val red = intArrayOf(10, 12, 15, 20, 25, 31, 44, 40, 45)
        val green = intArrayOf(100, 103, 107, 111, 116, 122, 200, 201, 203)
        val blue = intArrayOf(250, 240, 230, 220, 210, 200, 180, 170, 160)
        val image = decodeTiffArgb(planarRgb(3, 3, 2, red, green, blue, predictor = 2))
        assertNotNull(image)
        val expected = IntArray(9) { i -> (0xff shl 24) or (red[i] shl 16) or (green[i] shl 8) or blue[i] }
        assertArrayEquals(expected, image!!.pixels)
    }

    private fun planarTiledRgb(
        width: Int,
        height: Int,
        tileWidth: Int,
        tileHeight: Int,
        red: IntArray,
        green: IntArray,
        blue: IntArray,
        predictor: Int = 1,
    ): ByteArray {
        val samples = 3
        val across = (width + tileWidth - 1) / tileWidth
        val down = (height + tileHeight - 1) / tileHeight
        val tilesPerPlane = across * down
        val tileCount = samples * tilesPerPlane
        val entries = 12 + (if (predictor == 1) 0 else 1)
        val offsetsAt = 8 + 2 + entries * 12 + 4
        val countsAt = offsetsAt + tileCount * 4
        val bitsAt = countsAt + tileCount * 4
        val dataAt = bitsAt + 6
        val planes = listOf(red, green, blue)
        val tileBytes = tileWidth * tileHeight
        val chunks = mutableListOf<ByteArray>()
        for (sample in 0 until samples) {
            for (ty in 0 until down) {
                for (tx in 0 until across) {
                    val tile = ByteArray(tileBytes)
                    var at = 0
                    for (y in 0 until tileHeight) {
                        for (x in 0 until tileWidth) {
                            val px = tx * tileWidth + x
                            val py = ty * tileHeight + y
                            val value = if (px < width && py < height) planes[sample][py * width + px] else 0
                            val previous = if (x > 0 && px - 1 < width && py < height) {
                                planes[sample][py * width + px - 1]
                            } else 0
                            tile[at++] = (if (predictor == 2) (value - previous) and 0xff else value).toByte()
                        }
                    }
                    chunks.add(tile)
                }
            }
        }
        val b = ByteBuffer.allocate(dataAt + chunks.sumOf { it.size }).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()); b.put('I'.code.toByte()); b.putShort(42); b.putInt(8)
        b.position(8); b.putShort(entries.toShort())
        fun shortEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        shortEntry(256, width); shortEntry(257, height)
        b.putShort(258); b.putShort(3); b.putInt(samples); b.putInt(bitsAt)
        shortEntry(259, 1); shortEntry(262, 2); shortEntry(277, samples); shortEntry(284, 2)
        if (predictor != 1) shortEntry(317, predictor)
        shortEntry(322, tileWidth); shortEntry(323, tileHeight)
        b.putShort(324); b.putShort(4); b.putInt(tileCount); b.putInt(offsetsAt)
        b.putShort(325); b.putShort(4); b.putInt(tileCount); b.putInt(countsAt)
        b.putInt(0)
        b.position(bitsAt); repeat(samples) { b.putShort(8) }
        b.position(offsetsAt)
        var cursor = dataAt
        for (chunk in chunks) { b.putInt(cursor); cursor += chunk.size }
        b.position(countsAt)
        for (chunk in chunks) b.putInt(chunk.size)
        b.position(dataAt)
        for (chunk in chunks) b.put(chunk)
        return b.array()
    }

    @Test
    fun decodesPlanarSeparateRgbTilesWithPredictorAndEdgePadding() {
        val red = intArrayOf(10, 30, 35, 20, 45, 50, 70, 80, 90)
        val green = intArrayOf(100, 120, 125, 110, 130, 140, 150, 160, 170)
        val blue = intArrayOf(200, 180, 175, 210, 190, 185, 220, 230, 240)
        val image = decodeTiffArgb(planarTiledRgb(3, 3, 2, 2, red, green, blue, predictor = 2))
        assertNotNull(image)
        val expected = IntArray(9) { i -> (0xff shl 24) or (red[i] shl 16) or (green[i] shl 8) or blue[i] }
        assertArrayEquals(expected, image!!.pixels)
    }

    @Test
    fun decodesPackBitsStrip() {
        // literal 2 pixels = +5 then six bytes
        val image = decodeTiffArgb(tiff(32773, byteArrayOf(5, 255.toByte(), 0, 0, 0, 255.toByte(), 0)))
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertArrayEquals(intArrayOf(0xffff0000.toInt(), 0xff00ff00.toInt()), image.pixels)
    }

    @Test
    fun decodesDeflateWithHorizontalPredictor() {
        val out = ByteArrayOutputStream()
        DeflaterOutputStream(out).use { it.write(byteArrayOf(10, 20, 30, 10, 20, 30)) }
        // predictor2: second pixel = first + delta(10,20,30)
        val image = decodeTiffArgb(tiff(8, out.toByteArray(), predictor = 2))
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertArrayEquals(intArrayOf(0xff0a141e.toInt(), 0xff14283c.toInt()), image.pixels)
    }

    @Test
    fun decodesPillowLzwRgbFixture() {
        // Pillow Image.new('RGB',(4,1)) pixels: red, green, blue, yellow; compression='tiff_lzw'.
        val encoded = "SUkqABQAAACAP8AQOBQR/wKAgAAKAAABAwABAAAABAAAAAEBAwABAAAAAQAAAAIBAwADAAAAkgAAAAMBAwABAAAABQAAAAYBAwABAAAAAgAAABEBBAABAAAACAAAABUBAwABAAAAAwAAABYBAwABAAAAAQAAABcBBAABAAAACwAAABwBAwABAAAAAQAAAAAAAAAIAAgACAA="
        val image = decodeTiffArgb(Base64.getDecoder().decode(encoded))
        assertNotNull(image)
        assertEquals(4, image!!.width)
        assertEquals(1, image.height)
        assertArrayEquals(
            intArrayOf(0xffff0000.toInt(), 0xff00ff00.toInt(), 0xff0000ff.toInt(), 0xffffff00.toInt()),
            image.pixels,
        )
    }

    @Test
    fun appliesTiffOrientationSixWithSwappedDimensions() {
        // 2x2 RGB: A B / C D. Orientation 6 = rotate 90° clockwise -> C A / D B.
        val rgb = byteArrayOf(
            255.toByte(), 0, 0,  0, 255.toByte(), 0,
            0, 0, 255.toByte(),  255.toByte(), 255.toByte(), 0,
        )
        val image = decodeTiffArgb(tiff(1, rgb, orientation = 6, height = 2))
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertEquals(2, image.height)
        assertArrayEquals(
            intArrayOf(0xff0000ff.toInt(), 0xffff0000.toInt(), 0xffffff00.toInt(), 0xff00ff00.toInt()),
            image.pixels,
        )
    }

    @Test
    fun decodesPaletteColorMapIndices() {
        val colorMap = ShortArray(768)
        colorMap[0] = 0xffff.toShort() // palette[0].red
        colorMap[256 + 1] = 0xffff.toShort() // palette[1].green
        val image = decodeTiffArgb(
            tiff(1, byteArrayOf(0, 1), width = 2, photometric = 3, samples = 1, colorMap = colorMap),
        )
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertArrayEquals(intArrayOf(0xffff0000.toInt(), 0xff00ff00.toInt()), image.pixels)
    }

    @Test
    fun decodesSixteenBitPaletteColorMapIndices() {
        val colorMap = ShortArray(65_536 * 3)
        colorMap[0] = 0xffff.toShort()
        colorMap[65_536 + 1] = 0xffff.toShort()
        val image = decodeTiffArgb(
            tiff(
                1, byteArrayOf(0, 0, 1, 0), width = 2, photometric = 3, samples = 1,
                colorMap = colorMap, bitDepth = 16,
            ),
        )
        assertNotNull(image)
        assertArrayEquals(intArrayOf(0xffff0000.toInt(), 0xff00ff00.toInt()), image!!.pixels)
    }

    @Test
    fun unpremultipliesAssociatedAlphaButKeepsUnassociatedSamples() {
        // Premultiplied original (51,102,153,85) -> stored (17,34,51,85).
        val premultiplied = byteArrayOf(17, 34, 51, 85)
        val associated = decodeTiffArgb(
            tiff(1, premultiplied, width = 1, samples = 4, extraSamples = 1),
        )
        assertNotNull(associated)
        assertEquals(0x55336699, associated!!.pixels[0])
        val straight = decodeTiffArgb(
            tiff(1, premultiplied, width = 1, samples = 4, extraSamples = 2),
        )
        assertNotNull(straight)
        assertEquals(0x55112233, straight!!.pixels[0])
    }

    @Test
    fun decodesSixteenBitLittleEndianGrayscale() {
        val strip = byteArrayOf(0, 0, 255.toByte(), 255.toByte())
        val image = decodeTiffArgb(
            tiff(1, strip, width = 2, samples = 1, photometric = 1, bitDepth = 16),
        )
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertArrayEquals(intArrayOf(0xff000000.toInt(), 0xffffffff.toInt()), image.pixels)
    }

    @Test
    fun decodesDeflateSixteenBitGrayscaleWithHorizontalPredictor() {
        val out = ByteArrayOutputStream()
        DeflaterOutputStream(out).use {
            // little-endian 16-bit: first=0x0100, delta=0x0100 -> second reconstructed=0x0200
            it.write(byteArrayOf(0, 1, 0, 1))
        }
        val image = decodeTiffArgb(
            tiff(8, out.toByteArray(), predictor = 2, width = 2, samples = 1, photometric = 1, bitDepth = 16),
        )
        assertNotNull(image)
        assertArrayEquals(intArrayOf(0xff010101.toInt(), 0xff020202.toInt()), image!!.pixels)
    }

    @Test
    fun decodesSixteenBitRgbWithHorizontalPredictor() {
        val out = ByteArrayOutputStream()
        DeflaterOutputStream(out).use {
            // little-endian RGB16: pixel1=(0x0100,0x0200,0x0300), deltas=(0x0100,0x0100,0x0100)
            it.write(byteArrayOf(0, 1, 0, 2, 0, 3, 0, 1, 0, 1, 0, 1))
        }
        val image = decodeTiffArgb(
            tiff(8, out.toByteArray(), predictor = 2, width = 2, samples = 3, bitDepth = 16),
        )
        assertNotNull(image)
        assertArrayEquals(intArrayOf(0xff010203.toInt(), 0xff020304.toInt()), image!!.pixels)
    }

    @Test
    fun decodesSixteenBitRgbaSamples() {
        val strip = byteArrayOf(0, 0x33, 0, 0x66, 0, 0x99.toByte(), 0, 0x55)
        val image = decodeTiffArgb(
            tiff(1, strip, width = 1, samples = 4, bitDepth = 16),
        )
        assertNotNull(image)
        assertEquals(0x55336699, image!!.pixels[0])
    }

    @Test
    fun decodesTiledGrayscaleWithPartialRightAndBottomTiles() {
        val values = intArrayOf(10, 20, 30, 40, 50, 60)
        val image = decodeTiffArgb(tiledGray(width = 3, height = 2, tileWidth = 2, tileHeight = 1, values))
        assertNotNull(image)
        assertEquals(3, image!!.width)
        assertEquals(2, image.height)
        assertArrayEquals(
            intArrayOf(0xff0a0a0a.toInt(), 0xff141414.toInt(), 0xff1e1e1e.toInt(),
                0xff282828.toInt(), 0xff323232.toInt(), 0xff3c3c3c.toInt()),
            image.pixels,
        )
    }

    @Test
    fun decodesThirtyTwoBitFloatGrayscaleAndRgb() {
        val gray = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putFloat(0f).putFloat(1f).array()
        val grayImage = decodeTiffArgb(
            tiff(1, gray, width = 2, samples = 1, photometric = 1, bitDepth = 32, sampleFormat = 3),
        )
        assertNotNull(grayImage)
        assertArrayEquals(intArrayOf(0xff000000.toInt(), 0xffffffff.toInt()), grayImage!!.pixels)

        val rgb = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN).putFloat(1f).putFloat(0.5f).putFloat(0f).array()
        val rgbImage = decodeTiffArgb(
            tiff(1, rgb, width = 1, samples = 3, bitDepth = 32, sampleFormat = 3),
        )
        assertNotNull(rgbImage)
        assertEquals(0xffff8000.toInt(), rgbImage!!.pixels[0])
    }

    @Test
    fun decodesTiledGrayscaleWithHorizontalPredictorResetPerTileRow() {
        val values = intArrayOf(10, 20, 30, 40, 50, 60)
        val image = decodeTiffArgb(
            tiledGray(width = 3, height = 2, tileWidth = 2, tileHeight = 1, values, predictor = 2),
        )
        assertNotNull(image)
        assertArrayEquals(
            intArrayOf(0xff0a0a0a.toInt(), 0xff141414.toInt(), 0xff1e1e1e.toInt(),
                0xff282828.toInt(), 0xff323232.toInt(), 0xff3c3c3c.toInt()),
            image!!.pixels,
        )
    }

    @Test
    fun decodesSixteenBitTiledGrayscaleWithPredictor() {
        val values = intArrayOf(0x0a00, 0x1400, 0x1e00, 0x2800, 0x3200, 0x3c00)
        val image = decodeTiffArgb(
            tiledGray(width = 3, height = 2, tileWidth = 2, tileHeight = 1, values, predictor = 2, bitDepth = 16),
        )
        assertNotNull(image)
        assertArrayEquals(
            intArrayOf(0xff0a0a0a.toInt(), 0xff141414.toInt(), 0xff1e1e1e.toInt(),
                0xff282828.toInt(), 0xff323232.toInt(), 0xff3c3c3c.toInt()),
            image!!.pixels,
        )
    }

    @Test
    fun countsTiffDirectoriesWithoutDecodingLaterPages() {
        val single = tiff(1, byteArrayOf(10, 20, 30, 40, 50, 60))
        val onePage = decodeTiffArgb(single)!!
        assertEquals(1, onePage.pageCount)

        val entries = ByteBuffer.wrap(single).order(ByteOrder.LITTLE_ENDIAN).getShort(8).toInt() and 0xffff
        val nextAt = 8 + 2 + entries * 12
        val ifdBlock = 2 + entries * 12 + 4
        val secondAt = single.size
        val multipage = single.copyOf(single.size + ifdBlock)
        ByteBuffer.wrap(multipage).order(ByteOrder.LITTLE_ENDIAN).putInt(nextAt, secondAt)
        System.arraycopy(single, 8, multipage, secondAt, ifdBlock)

        val twoPages = decodeTiffArgb(multipage)!!
        assertEquals(2, twoPages.pageCount)
        assertArrayEquals(onePage.pixels, twoPages.pixels)
        assertEquals(onePage.width, twoPages.width)
        assertEquals(onePage.height, twoPages.height)
    }

    @Test
    fun stopsCountingAtCyclicOrOutOfRangeNextDirectory() {
        val single = tiff(1, byteArrayOf(10, 20, 30, 40, 50, 60))
        val entries = ByteBuffer.wrap(single).order(ByteOrder.LITTLE_ENDIAN).getShort(8).toInt() and 0xffff
        val nextAt = 8 + 2 + entries * 12

        val cyclic = single.copyOf()
        ByteBuffer.wrap(cyclic).order(ByteOrder.LITTLE_ENDIAN).putInt(nextAt, 8)
        val cyclicImage = decodeTiffArgb(cyclic)!!
        assertEquals(1, cyclicImage.pageCount)

        val outOfRange = single.copyOf()
        ByteBuffer.wrap(outOfRange).order(ByteOrder.LITTLE_ENDIAN).putInt(nextAt, Int.MAX_VALUE)
        val outOfRangeImage = decodeTiffArgb(outOfRange)!!
        assertEquals(1, outOfRangeImage.pageCount)
        assertArrayEquals(decodeTiffArgb(single)!!.pixels, outOfRangeImage.pixels)
    }

    @Test
    fun decodesRequestedTiffPageAndRejectsOutOfRangeIndex() {
        val red = tiff(1, byteArrayOf(255.toByte(), 0, 0, 255.toByte(), 0, 0))
        val white = tiff(
            1,
            byteArrayOf(255.toByte()),
            width = 1,
            height = 1,
            photometric = 1,
            samples = 1,
        )
        val merged = ByteArray(red.size + white.size)
        System.arraycopy(red, 0, merged, 0, red.size)
        System.arraycopy(white, 0, merged, red.size, white.size)
        val b = ByteBuffer.wrap(merged).order(ByteOrder.LITTLE_ENDIAN)
        val redEntries = b.getShort(8).toInt() and 0xffff
        val whiteIfd = red.size + 8
        b.putInt(8 + 2 + redEntries * 12, whiteIfd)
        val whiteEntries = b.getShort(whiteIfd).toInt() and 0xffff
        var patched = false
        for (i in 0 until whiteEntries) {
            val entry = whiteIfd + 2 + i * 12
            if ((b.getShort(entry).toInt() and 0xffff) == 273) {
                b.putInt(entry + 8, red.size + b.getInt(entry + 8))
                patched = true
            }
        }
        assertEquals(true, patched)

        val first = decodeTiffArgb(merged, 0)!!
        val second = decodeTiffArgb(merged, 1)!!
        assertEquals(2, first.pageCount)
        assertEquals(2, second.pageCount)
        assertArrayEquals(intArrayOf(0xffff0000.toInt(), 0xffff0000.toInt()), first.pixels)
        assertArrayEquals(intArrayOf(0xffffffff.toInt()), second.pixels)
        assertNull(decodeTiffArgb(merged, 2))
        val selected = decodeTiffPageOrFirst(merged, 1)!!
        assertEquals(1, selected.pageIndex)
        assertArrayEquals(second.pixels, selected.image.pixels)
        val fallback = decodeTiffPageOrFirst(merged, 2)!!
        assertEquals(0, fallback.pageIndex)
        assertArrayEquals(first.pixels, fallback.image.pixels)
        assertNull(decodeTiffPageOrFirst(merged, -1))

        var compressionEntry = -1
        for (i in 0 until whiteEntries) {
            val entry = whiteIfd + 2 + i * 12
            if ((b.getShort(entry).toInt() and 0xffff) == 259) compressionEntry = entry
        }
        assertEquals(true, compressionEntry >= 0)
        b.putShort(compressionEntry + 8, 99)
        assertNull(decodeTiffArgb(merged, 1))
        assertNull(decodeTiffPageOrFirst(merged, 1))
        assertEquals(2, decodeTiffArgb(merged)!!.pageCount)
        assertArrayEquals(first.pixels, decodeTiffPageOrFirst(merged, 0)!!.image.pixels)
    }

    @Test
    fun rejectsNegativeTiffPageIndex() {
        val image = tiff(1, byteArrayOf(10, 20, 30, 40, 50, 60))
        assertNull(decodeTiffArgb(image, -1))
        assertEquals(0xff0a141e.toInt(), decodeTiffArgb(image)!!.pixels[0])
    }

    @Test
    fun pageOrFirstHelperFallsBackForMissingRetainedPage() {
        val single = tiff(1, byteArrayOf(10, 20, 30, 40, 50, 60))
        val expected = decodeTiffArgb(single)!!
        val first = decodeTiffPageOrFirst(single, 0)!!
        assertEquals(0, first.pageIndex)
        assertArrayEquals(expected.pixels, first.image.pixels)
        val fallback = decodeTiffPageOrFirst(single, 1)!!
        assertEquals(0, fallback.pageIndex)
        assertArrayEquals(expected.pixels, fallback.image.pixels)
        assertNull(decodeTiffPageOrFirst(single, -1))
    }

    @Test
    fun countsThreePageChainAndStopsAtBackEdge() {
        val single = tiff(1, byteArrayOf(10, 20, 30, 40, 50, 60))
        val entries = ByteBuffer.wrap(single).order(ByteOrder.LITTLE_ENDIAN).getShort(8).toInt() and 0xffff
        val nextAt = 8 + 2 + entries * 12
        val ifdBlock = entries * 12 + 6
        val secondAt = single.size
        val thirdAt = secondAt + ifdBlock
        val chain = single.copyOf(thirdAt + ifdBlock)
        System.arraycopy(single, 8, chain, secondAt, ifdBlock)
        System.arraycopy(single, 8, chain, thirdAt, ifdBlock)
        val b = ByteBuffer.wrap(chain).order(ByteOrder.LITTLE_ENDIAN)
        b.putInt(nextAt, secondAt)
        b.putInt(secondAt + ifdBlock - 4, thirdAt)
        assertEquals(3, decodeTiffArgb(chain)!!.pageCount)
        assertEquals(3, decodeTiffArgb(chain, 2)!!.pageCount)

        b.putInt(thirdAt + ifdBlock - 4, secondAt)
        val cyclic = decodeTiffArgb(chain)!!
        assertEquals(3, cyclic.pageCount)
        assertArrayEquals(decodeTiffArgb(single)!!.pixels, cyclic.pixels)
    }
}
