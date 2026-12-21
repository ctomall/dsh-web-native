package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TiffDecoderTest {
    @Test
    fun decodesUncompressedLittleEndianRgbStrip() {
        val b = ByteBuffer.allocate(200).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()); b.put('I'.code.toByte()); b.putShort(42); b.putInt(8)
        val entries = 9
        b.position(8); b.putShort(entries.toShort())
        val bitsOffset = 8 + 2 + entries * 12 + 4
        val pixelsOffset = bitsOffset + 8
        fun shortEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        fun longEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(4); b.putInt(1); b.putInt(value)
        }
        shortEntry(256, 2); shortEntry(257, 1)
        b.putShort(258); b.putShort(3); b.putInt(3); b.putInt(bitsOffset)
        shortEntry(259, 1); shortEntry(262, 2); longEntry(273, pixelsOffset)
        shortEntry(277, 3); shortEntry(278, 1); longEntry(279, 6)
        b.putInt(0)
        b.position(bitsOffset); b.putShort(8); b.putShort(8); b.putShort(8)
        b.position(pixelsOffset); b.put(byteArrayOf(255.toByte(), 0, 0, 0, 255.toByte(), 0))
        val image = decodeTiffArgb(b.array())
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertEquals(1, image.height)
        assertEquals(0xffff0000.toInt(), image.pixels[0])
        assertEquals(0xff00ff00.toInt(), image.pixels[1])
    }

    @Test
    fun rejectsTruncatedAndCompressedTiff() {
        assertNull(decodeTiffArgb(byteArrayOf(1, 2, 3)))
        val b = ByteBuffer.allocate(128).order(ByteOrder.BIG_ENDIAN)
        b.put('M'.code.toByte()); b.put('M'.code.toByte()); b.putShort(42); b.putInt(8)
        b.position(8); b.putShort(6)
        fun entry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        entry(256, 1); entry(257, 1); entry(258, 8); entry(259, 5); entry(262, 1); entry(277, 1)
        assertNull(decodeTiffArgb(b.array()))
    }

    @Test
    fun invertsWhiteIsZeroGrayscaleForDisplay() {
        val b = ByteBuffer.allocate(160).order(ByteOrder.LITTLE_ENDIAN)
        b.put('I'.code.toByte()); b.put('I'.code.toByte()); b.putShort(42); b.putInt(8)
        val entries = 9
        val pixelsOffset = 8 + 2 + entries * 12 + 4
        b.position(8); b.putShort(entries.toShort())
        fun shortEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(3); b.putInt(1); b.putShort(value.toShort()); b.putShort(0)
        }
        fun longEntry(tag: Int, value: Int) {
            b.putShort(tag.toShort()); b.putShort(4); b.putInt(1); b.putInt(value)
        }
        shortEntry(256, 2); shortEntry(257, 1)
        shortEntry(258, 8); shortEntry(259, 1); shortEntry(262, 0)
        longEntry(273, pixelsOffset); shortEntry(277, 1); shortEntry(278, 1); longEntry(279, 2)
        b.putInt(0)
        b.position(pixelsOffset); b.put(byteArrayOf(0, 255.toByte()))
        val image = decodeTiffArgb(b.array())
        assertNotNull(image)
        assertEquals(2, image!!.width)
        assertEquals(1, image.height)
        assertEquals(0xffffffff.toInt(), image.pixels[0])
        assertEquals(0xff000000.toInt(), image.pixels[1])
    }
}
