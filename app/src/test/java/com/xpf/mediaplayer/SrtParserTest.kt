package com.xpf.mediaplayer

import com.xpf.mediaplayer.utils.SrtParser
import org.junit.Assert.assertEquals
import org.junit.Test

class SrtParserTest {

    @Test
    fun parsesSrtBlocks() {
        val content = """
            1
            00:00:01,000 --> 00:00:03,500
            第一句字幕

            2
            00:00:04,000 --> 00:00:06,250
            第二句
            换行内容
        """.trimIndent()

        val cues = SrtParser.parse(content)

        assertEquals(2, cues.size)
        assertEquals(1000L, cues[0].startMs)
        assertEquals(3500L, cues[0].endMs)
        assertEquals("第一句字幕", cues[0].text)
        assertEquals(4000L, cues[1].startMs)
        assertEquals("第二句\n换行内容", cues[1].text)
    }

    @Test
    fun parsesTimeWithHours() {
        assertEquals(3_665_500L, SrtParser.parseTime("01:01:05,500"))
    }

    @Test
    fun invalidTimeReturnsMinusOne() {
        assertEquals(-1L, SrtParser.parseTime("bad"))
    }
}
