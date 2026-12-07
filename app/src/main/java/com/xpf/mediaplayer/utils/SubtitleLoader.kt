package com.xpf.mediaplayer.utils

import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.Locale

/**
 * 统一加载 SRT / ASS / SSA 字幕，并处理 UTF-8 / UTF-16 / GBK 编码。
 */
object SubtitleLoader {

    fun load(file: File): List<SubtitleCue> {
        return file.inputStream().use { load(it, file.name) }
    }

    fun load(input: InputStream, name: String): List<SubtitleCue> {
        val text = decode(input.readBytes())
        val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return if (extension == "ass" || extension == "ssa") {
            AssParser.parse(text)
        } else {
            SrtParser.parse(text)
        }
    }

    private fun decode(bytes: ByteArray): String {
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()
        ) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        }
        return try {
            val decoder = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            decoder.decode(ByteBuffer.wrap(bytes)).toString()
        } catch (e: Exception) {
            runCatching { String(bytes, Charset.forName("GBK")) }
                .getOrElse { String(bytes, Charsets.ISO_8859_1) }
        }
    }
}
