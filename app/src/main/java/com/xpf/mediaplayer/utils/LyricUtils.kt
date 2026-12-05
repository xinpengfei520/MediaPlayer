package com.xpf.mediaplayer.utils

import com.xpf.mediaplayer.bean.Lyric
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader

/**
 * Created by Vance on 2016/10/10.
 * Function :解析歌词
 */
class LyricUtils {

    var isExistsLyric: Boolean = false
        private set

    var lyrics: ArrayList<Lyric>? = null
        private set

    fun readLyricFile(file: File?) {
        if (file == null || !file.exists()) {
            //歌词文件不存在
            lyrics = null
            isExistsLyric = false
        } else {
            //歌词文件存在--->解析歌词
            isExistsLyric = true
            lyrics = ArrayList<Lyric>()
            //2.读取歌词文件的每一行
            try {
                val reader = BufferedReader(InputStreamReader(FileInputStream(file), getCharset(file)))
                var line: String? = reader.readLine()
                while (line != null) {
                    parseLyric(line) //解析每一句
                    line = reader.readLine()
                }
                //全部解析完成
            } catch (e: Exception) {
                e.printStackTrace()
            }
            //3.排序
            val lyricList = lyrics!!
            lyricList.sortWith(Mysort())
            //4.计算每句歌词高亮的时间
            for (i in lyricList.indices) {
                //取出前一句
                val onelyric = lyricList[i]
                if (i + 1 < lyricList.size) {
                    val twoLyric = lyricList[i + 1]
                    onelyric.sleepTime = (twoLyric.timePoint ?: 0L) - (onelyric.timePoint ?: 0L)
                }
            }
        }
    }

    /**
     * 判断文件编码
     *
     * @param file 文件
     * @return 编码：GBK,UTF-8,UTF-16LE
     */
    fun getCharset(file: File): String {
        var charset = "GBK"
        val first3Bytes = ByteArray(3)
        try {
            var checked = false
            val bis = BufferedInputStream(FileInputStream(file))
            bis.mark(0)
            var read = bis.read(first3Bytes, 0, 3)
            if (read == -1) {
                return charset
            }
            if (first3Bytes[0] == 0xFF.toByte() && first3Bytes[1] == 0xFE.toByte()) {
                charset = "UTF-16LE"
                checked = true
            } else if (first3Bytes[0] == 0xFE.toByte() && first3Bytes[1] == 0xFF.toByte()) {
                charset = "UTF-16BE"
                checked = true
            } else if (first3Bytes[0] == 0xEF.toByte() &&
                first3Bytes[1] == 0xBB.toByte() &&
                first3Bytes[2] == 0xBF.toByte()
            ) {
                charset = "UTF-8"
                checked = true
            }
            bis.reset()
            if (!checked) {
                while (true) {
                    read = bis.read()
                    if (read == -1) {
                        break
                    }
                    if (read >= 0xF0) {
                        break
                    }
                    if (read in 0x80..0xBF) {
                        break
                    }
                    if (read in 0xC0..0xDF) {
                        read = bis.read()
                        if (read in 0x80..0xBF) {
                            continue
                        } else {
                            break
                        }
                    } else if (read in 0xE0..0xEF) {
                        read = bis.read()
                        if (read in 0x80..0xBF) {
                            read = bis.read()
                            if (read in 0x80..0xBF) {
                                charset = "UTF-8"
                                break
                            } else {
                                break
                            }
                        } else {
                            break
                        }
                    }
                }
            }
            bis.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return charset
    }

    /**
     * 解析每句歌词
     *
     * @param line : [02:04.12][03:37.32][00:59.73]我在这里欢笑
     */
    private fun parseLyric(line: String): String {
        var pos1 = line.indexOf("[") //第一次出现[的位置，0，如果没有找到返回-1
        var pos2 = line.indexOf("]") //9
        if (pos1 == 0 && pos2 != -1) { //至少有一句歌词

            val timeLong = LongArray(getCountTag(line))

            var strTime = line.substring(pos1 + 1, pos2) //02:04.12
            timeLong[0] = stringTimeToLong(strTime) //02:04.12-->long类型（毫秒）

            if (timeLong[0] == -1L) {
                return ""
            }

            var i = 1
            var content = line //[02:04.12][03:37.32][00:59.73]我在这里欢笑
            while (pos1 == 0 && pos2 != -1) {
                content = content.substring(pos2 + 1) //[03:37.32][00:59.73]我在这里欢笑-->[00:59.73]我在这里欢笑--->我在这里欢笑
                pos1 = content.indexOf("[") //0-->-1
                pos2 = content.indexOf("]") //9-->-1

                if (pos2 != -1) {
                    strTime = content.substring(pos1 + 1, pos2) //03:37.32-->00:59.73
                    timeLong[i] = stringTimeToLong(strTime) //03:37.32-->long类型（毫秒） -->00:59.73

                    if (timeLong[i] == -1L) {
                        return ""
                    }

                    i++ //2
                }
            }

            var lyric = Lyric()
            //时间戳和歌词内容关联起来
            for (j in timeLong.indices) {
                if (timeLong[j] != 0L) {
                    lyric.timePoint = timeLong[j]
                    lyric.content = content

                    //添加到集合中
                    lyrics?.add(lyric)
                    //重新创建
                    lyric = Lyric()
                }
            }

            return content
        }
        return ""
    }

    private fun getCountTag(line: String): Int {
        val left = line.split("[")
        val right = line.split("]")
        return if (left.isEmpty() && right.isEmpty()) {
            1
        } else if (left.size > right.size) {
            left.size
        } else {
            right.size
        }
    }

    private fun stringTimeToLong(strTime: String): Long {
        var result = -1L
        try {
            //1.把02:04.12安照":"切成02 和04.12
            val s1 = strTime.split(":")
            //2.把04.12安照“.”切割成04和12
            val s2 = s1[1].split(".")
            //3.转换成long并且转换成毫秒

            //分
            val min = s1[0].toLong()

            //秒
            val second = s2[0].toLong()

            //毫秒
            val mil = s2[1].toLong()

            result = min * 60 * 1000 + second * 1000 + mil * 10
        } catch (e: NumberFormatException) {
            e.printStackTrace()
        }
        return result
    }

    private class Mysort : Comparator<Lyric> {
        override fun compare(o1: Lyric, o2: Lyric): Int {
            return compareValues(o1.timePoint, o2.timePoint)
        }
    }
}
