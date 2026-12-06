package com.xpf.mediaplayer.utils

/**
 * 外挂 SRT 字幕解析。
 */
data class SubtitleCue(val startMs: Long, val endMs: Long, val text: String)

object SrtParser {

    fun parse(content: String): List<SubtitleCue> {
        val normalized = content.replace("\r\n", "\n").replace('\r', '\n')
        val cues = ArrayList<SubtitleCue>()
        for (block in normalized.split(Regex("\\n\\s*\\n"))) {
            val lines = block.trim().split("\n")
            if (lines.size < 2) continue
            val timeIndex = lines.indexOfFirst { it.contains("-->") }
            if (timeIndex < 0) continue
            val parts = lines[timeIndex].split("-->")
            val start = parseTime(parts.getOrNull(0))
            val end = parseTime(parts.getOrNull(1))
            if (start < 0 || end <= start) continue
            val text = lines.drop(timeIndex + 1).joinToString("\n").trim()
            if (text.isNotEmpty()) {
                cues.add(SubtitleCue(start, end, text))
            }
        }
        return cues.sortedBy { it.startMs }
    }

    /**
     * 解析 "00:01:02,500" 形式的时间，失败返回 -1。
     */
    fun parseTime(raw: String?): Long {
        val value = raw?.trim()?.substringBefore(' ')?.replace(',', '.') ?: return -1
        val match = Regex("(\\d+):(\\d+):(\\d+)[.,](\\d+)").find(value) ?: return -1
        val (hours, minutes, seconds, millis) = match.destructured
        val ms = millis.padEnd(3, '0').substring(0, 3).toLong()
        return ((hours.toLong() * 3600 + minutes.toLong() * 60 + seconds.toLong()) * 1000) + ms
    }
}
