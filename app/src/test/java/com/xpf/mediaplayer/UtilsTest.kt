package com.xpf.mediaplayer

import com.xpf.mediaplayer.utils.Utils
import org.junit.Assert.assertEquals
import org.junit.Test

class UtilsTest {

    @Test
    fun stringForTimeFormatsMinutes() {
        assertEquals("01:05", Utils().stringForTime(65_000))
    }

    @Test
    fun stringForTimeFormatsHours() {
        assertEquals("1:01:05", Utils().stringForTime(3_665_000))
    }

    @Test
    fun stringForTimeHandlesZero() {
        assertEquals("00:00", Utils().stringForTime(0))
    }
}
