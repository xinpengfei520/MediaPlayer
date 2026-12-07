package com.xpf.mediaplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 校验所有语言的 strings.xml 键集合与格式化占位符保持一致，
 * 避免翻译漏项或占位符不匹配导致运行期崩溃。
 */
class StringResourceParityTest {

    private val resDir: File = listOf(
        File("src/main/res"),
        File("app/src/main/res")
    ).firstOrNull { it.isDirectory } ?: error("找不到 res 目录")

    private val stringEntry = Regex(
        "<string\\s+name=\"([^\"]+)\"[^>]*>(.*?)</string>",
        RegexOption.DOT_MATCHES_ALL
    )
    private val placeholder = Regex("%(\\d+\\$)?[a-zA-Z]")

    private fun readStrings(dir: File): Map<String, String> {
        val file = File(dir, "strings.xml")
        val text = file.readText(Charsets.UTF_8)
        return stringEntry.findAll(text).associate { match ->
            match.groupValues[1] to match.groupValues[2]
        }
    }

    private fun placeholdersOf(value: String): List<String> {
        return placeholder.findAll(value).map { it.value }.sorted().toList()
    }

    @Test
    fun allLocalesHaveSameKeysAndPlaceholders() {
        val localeDirs = resDir.listFiles()
            .orEmpty()
            .filter { it.isDirectory && File(it, "strings.xml").isFile }
            .sortedBy { it.name }

        assertTrue("没有找到任何 strings.xml", localeDirs.isNotEmpty())

        val baseDir = File(resDir, "values")
        val base = readStrings(baseDir)
        assertTrue("默认 strings.xml 为空", base.isNotEmpty())

        for (dir in localeDirs) {
            if (dir.name == baseDir.name) continue
            val locale = readStrings(dir)

            assertEquals(
                "${dir.name} 的字符串键与默认语言不一致",
                base.keys.sorted(),
                locale.keys.sorted()
            )

            for (key in base.keys) {
                assertEquals(
                    "${dir.name} 中 $key 的格式化占位符与默认语言不一致",
                    placeholdersOf(base.getValue(key)),
                    placeholdersOf(locale.getValue(key))
                )
            }
        }
    }
}
