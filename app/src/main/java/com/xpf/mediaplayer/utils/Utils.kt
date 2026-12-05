package com.xpf.mediaplayer.utils

import android.content.Context
import android.net.TrafficStats
import java.util.Formatter
import java.util.Locale

class Utils {

    private val mFormatBuilder = StringBuilder()
    private val mFormatter = Formatter(mFormatBuilder, Locale.getDefault())
    private var lastTotalRxBytes = 0L
    private var lastTimeStamp = 0L

    /**
     * 判断是否网络Url
     */
    fun isNetUrl(isNetUrl: String?): Boolean {
        var result = false
        if (isNetUrl != null) {
            val lower = isNetUrl.lowercase()
            if (lower.startsWith("http") || lower.startsWith("rtsp") || lower.startsWith("mms")) {
                result = true
            }
        }
        return result
    }

    /**
     * 显示当前网络速度
     * 要求，每隔一秒调用一次
     */
    fun showNetSpeed(context: Context): String {
        // 转为KB
        val nowTotalRxBytes =
            if (TrafficStats.getUidRxBytes(context.applicationInfo.uid) == TrafficStats.UNSUPPORTED.toLong()) {
                0L
            } else {
                TrafficStats.getTotalRxBytes() / 1024
            }
        val nowTimeStamp = System.currentTimeMillis()
        // 毫秒转换
        val speed = (nowTotalRxBytes - lastTotalRxBytes) * 1000 / (nowTimeStamp - lastTimeStamp)
        lastTimeStamp = nowTimeStamp
        lastTotalRxBytes = nowTotalRxBytes
        return "$speed kb/s"
    }

    /**
     * 把毫秒转换成：1:20:30这里形式
     */
    fun stringForTime(timeMs: Int): String {
        val totalSeconds = timeMs / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600
        mFormatBuilder.setLength(0)
        return if (hours > 0) {
            mFormatter.format("%d:%02d:%02d", hours, minutes, seconds).toString()
        } else {
            mFormatter.format("%02d:%02d", minutes, seconds).toString()
        }
    }
}
