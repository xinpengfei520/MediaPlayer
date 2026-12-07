package com.xpf.mediaplayer.utils

/**
 * 外挂 ASS / SSA 字幕解析（只取 Dialogue 文本，忽略样式）。
 */
object AssParser {

    private val timePattern = Regex("(\\d+):(\\d+):(\\d+)[.:](\\d+)")
    private val overrideTags = Regex("\\{[^}]*\\}")

    fun parse(content: String): List<SubtitleCue> {
        val lines = content.replace("\r\n", "\n").replace('\r', '\n').split("\n")
        val cues = ArrayList<SubtitleCue>()
        var inEvents = false
        var fields = listOf(
            "Layer", "Start", "End", "Style", "Name",
            "MarginL", "MarginR", "MarginV", "Effect", "Text"
        )

        for (raw in lines) {
            val line = raw.trim()
            if (line.startsWith("[")) {
                inEvents = line.equals("[Events]", ignoreCase = true)
                continue
            }
            if (!inEvents) continue

            if (line.startsWith("Format:", ignoreCase = true)) {
                fields = line.substringAfter(':').split(',').map { it.trim() }
                continue
            }
            if (!line.startsWith("Dialogue:", ignoreCase = true)) continue

            val payload = line.substringAfter(':').trim()
            val parts = payload.split(',', limit = fields.size)
            if (parts.size < fields.size) continue

            val startIndex = fields.indexOfFirst { it.equals("Start", ignoreCase = true) }
            val endIndex = fields.indexOfFirst { it.equals("End", ignoreCase = true) }
            val textIndex = fields.indexOfFirst { it.equals("Text", ignoreCase = true) }
            if (startIndex < 0 || endIndex < 0 || textIndex < 0) continue

            val start = parseTime(parts[startIndex])
            val end = parseTime(parts[endIndex])
            if (start < 0 || end <= start) continue

            val text = parts[textIndex]
                .replace(overrideTags, "")
                .replace("\\N", "\n")
                .replace("\\n", "\n")
                .replace("\\h", " ")
                .trim()
            if (text.isNotEmpty()) {
                cues.add(SubtitleCue(start, end, text))
            }
        }
        return cues.sortedBy { it.startMs }
    }

    /**
     * 解析 "0:00:01.50" 形式的时间（厘秒保留两位），失败返回 -1。
     */
    fun parseTime(raw: String?): Long {
        val match = timePattern.find(raw?.trim() ?: return -1) ?: return -1
        val (hours, minutes, seconds, fraction) = match.destructured
        val millis = when (fraction.length) {
            1 -> fraction.toLong() * 100
            2 -> fraction.toLong() * 10
            else -> fraction.padEnd(3, '0').substring(0, 3).toLong()
        }
        return ((hours.toLong() * 3600 + minutes.toLong() * 60 + seconds.toLong()) * 1000) + millis
    }
}
