package com.xpf.mediaplayer

import com.xpf.mediaplayer.utils.SubtitleLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.nio.charset.Charset

class SubtitleLoaderTest {

    @Test
    fun parsesAssDialogueAndStripsTags() {
        val ass = """
            [Script Info]
            Title: test
            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Dialogue: 0,0:00:01.00,0:00:03.50,Default,,0,0,0,,{\i1}Hello{\i0}, world
            Dialogue: 0,0:00:04.00,0:00:06.00,Default,,0,0,0,,Line1\NLine2
        """.trimIndent()

        val cues = SubtitleLoader.load(ByteArrayInputStream(ass.toByteArray()), "movie.ass")

        assertEquals(2, cues.size)
        assertEquals(1000L, cues[0].startMs)
        assertEquals(3500L, cues[0].endMs)
        assertEquals("Hello, world", cues[0].text)
        assertEquals("Line1\nLine2", cues[1].text)
    }

    @Test
    fun parsesGbkEncodedSrt() {
        val srt = "1\n00:00:01,000 --> 00:00:02,000\n中文字幕\n"
        val bytes = srt.toByteArray(Charset.forName("GBK"))

        val cues = SubtitleLoader.load(ByteArrayInputStream(bytes), "movie.srt")

        assertEquals(1, cues.size)
        assertEquals("中文字幕", cues[0].text)
    }

    @Test
    fun parsesUtf8Srt() {
        val srt = "1\n00:00:01,000 --> 00:00:02,000\nHello\n"
        val cues = SubtitleLoader.load(ByteArrayInputStream(srt.toByteArray()), "movie.srt")
        assertEquals(1, cues.size)
        assertTrue(cues[0].text == "Hello")
    }
}
