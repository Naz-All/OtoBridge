package dev.caraalink.aa

import android.content.Context
import dev.caraalink.diagnostics.DiagnosticLogger
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import javax.net.ssl.SSLContext
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

/** Reassembly over the real frame bytes; plain frames skip TLS, so no session is needed. */
class AaTlsChannelTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val video = AaFraming.CHANNEL_MEDIA_SINK_VIDEO
    private val mic = AaServiceDiscovery.CHANNEL_MEDIA_SOURCE_MICROPHONE

    private fun frame(channel: Int, type: Int, payload: ByteArray) =
        AaFraming.frame(channel, type, AaFraming.ENCRYPTION_PLAIN, AaFraming.MESSAGE_SPECIFIC, payload)

    private fun channelReading(vararg frames: ByteArray): AaTlsChannel {
        val context = mock(Context::class.java)
        `when`(context.getExternalFilesDir(null)).thenReturn(tmp.root)
        val wire = frames.fold(ByteArray(0)) { all, f -> all + f }
        return AaTlsChannel(
            SSLContext.getDefault().createSSLEngine(),
            DataInputStream(wire.inputStream()),
            ByteArrayOutputStream(),
            DiagnosticLogger(context, "test"),
        )
    }

    /** A MEDIA_DATA message: id 0, then bytes that must arrive whole and in order. */
    private val picture = byteArrayOf(0, 0) + ByteArray(300) { (it % 251).toByte() }
    private val ack = byteArrayOf(0x80.toByte(), 0x04, 0x08, 0x00)

    // From a real drive: zooming Maps sends pictures too big for one frame, and the microphone's acks land
    // between the pieces. Eight pictures in 35 s came out as "MEDIA_SINK_VIDEO msg#4982".
    @Test
    fun `a message on another channel does not cut a picture in two`() {
        val channel = channelReading(
            frame(video, AaFraming.FRAME_FIRST, picture.copyOfRange(0, 100)),
            frame(mic, AaFraming.FRAME_BULK, ack),
            frame(video, AaFraming.FRAME_MIDDLE, picture.copyOfRange(100, 200)),
            frame(video, AaFraming.FRAME_LAST, picture.copyOfRange(200, picture.size)),
        )

        val first = channel.receiveMessage()
        assertEquals(mic, first.channelId)
        assertArrayEquals(ack, first.payload)

        val second = channel.receiveMessage()
        assertEquals(video, second.channelId)
        assertEquals(3, second.frames)
        assertArrayEquals(picture, second.payload)
    }

    @Test
    fun `two channels can both be halfway through a message`() {
        val other = byteArrayOf(0, 1) + ByteArray(50) { 7 }
        val channel = channelReading(
            frame(video, AaFraming.FRAME_FIRST, picture.copyOfRange(0, 150)),
            frame(4, AaFraming.FRAME_FIRST, other.copyOfRange(0, 20)),
            frame(video, AaFraming.FRAME_LAST, picture.copyOfRange(150, picture.size)),
            frame(4, AaFraming.FRAME_LAST, other.copyOfRange(20, other.size)),
        )

        assertArrayEquals(picture, channel.receiveMessage().payload)
        assertArrayEquals(other, channel.receiveMessage().payload)
    }

    @Test
    fun `the end of a message whose start never came is dropped, not delivered as garbage`() {
        val channel = channelReading(
            frame(video, AaFraming.FRAME_LAST, byteArrayOf(0x13, 0x76, 1, 2)),
            frame(video, AaFraming.FRAME_BULK, picture),
        )

        assertArrayEquals(picture, channel.receiveMessage().payload)
    }
}
