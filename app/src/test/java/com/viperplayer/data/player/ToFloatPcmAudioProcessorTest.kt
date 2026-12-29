package com.viperplayer.data.player

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.StreamMetadata
import androidx.media3.exoplayer.audio.ToFloatPcmAudioProcessor
import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ToFloatPcmAudioProcessorTest {
    @Test
    fun convertsCommonPcm16DecoderOutputToFloatForViPERChain() {
        val processor = ToFloatPcmAudioProcessor()
        val configured = processor.configure(
            AudioProcessor.AudioFormat(48_000, 2, C.ENCODING_PCM_16BIT)
        )

        assertEquals(C.ENCODING_PCM_FLOAT, configured.encoding)
        processor.flush(StreamMetadata.DEFAULT)

        val input = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder()).apply {
            putShort(Short.MIN_VALUE)
            putShort((-16_384).toShort())
            putShort(16_384)
            putShort(Short.MAX_VALUE)
            flip()
        }
        processor.queueInput(input)

        val output = processor.output.order(ByteOrder.nativeOrder())
        assertEquals(-1f, output.float, 1e-6f)
        assertEquals(-0.5f, output.float, 1e-6f)
        assertEquals(0.5f, output.float, 1e-6f)
        assertEquals(32_767f / 32_768f, output.float, 1e-6f)
        assertEquals(0, output.remaining())
    }
}
