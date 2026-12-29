package com.viperplayer.data.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class Pcm16ToFloatConverterTest {
    @Test
    fun convertsSignedPcm16ToNormalizedFloatWithoutChangingSampleOrder() {
        val input = ByteBuffer.allocateDirect(10).order(ByteOrder.nativeOrder()).apply {
            putShort(Short.MIN_VALUE)
            putShort((-16_384).toShort())
            putShort(0)
            putShort(16_384)
            putShort(Short.MAX_VALUE)
            flip()
        }
        val output = ByteBuffer.allocateDirect(20).order(ByteOrder.nativeOrder())

        convertPcm16ToFloat(input, output)
        output.flip()

        assertEquals(-1f, output.float, 0f)
        assertEquals(-0.5f, output.float, 0f)
        assertEquals(0f, output.float, 0f)
        assertEquals(0.5f, output.float, 0f)
        assertEquals(32_767f / 32_768f, output.float, 0f)
        assertEquals(0, output.remaining())
        assertEquals(0, input.remaining())
    }

    @Test
    fun rejectsPartialPcm16SampleInsteadOfProducingCorruptFloatFrames() {
        val input = ByteBuffer.allocateDirect(3).order(ByteOrder.nativeOrder()).apply {
            put(byteArrayOf(1, 2, 3))
            flip()
        }
        val output = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())

        assertThrows(IllegalArgumentException::class.java) {
            convertPcm16ToFloat(input, output)
        }
    }
}
