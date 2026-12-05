package com.xpf.mediaplayer.utils

import android.os.Environment
import android.text.TextUtils
import android.util.Log
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Formatter
import java.util.Locale

/**
 * Created by GaryChan on 16/5/3.
 */
object LogUtil {
    var customTagPrefix = "" // 自定义Tag的前缀，可以是作者名
    var isSaveLog = false // 是否把保存日志到SD卡中
    val LOG_PATH: String = Environment.getExternalStorageDirectory().path // SD卡中的根目录

    private val formatter: DateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.SIMPLIFIED_CHINESE)

    // 容许打印日志的类型，默认是true，设置为false则不打印
    var allowD = true
    var allowE = true
    var allowI = true
    var allowV = true
    var allowW = true
    var allowWtf = true

    private fun generateTag(caller: StackTraceElement): String {
        var tag = "%s.%s(Line:%d)" // 占位符
        var callerClazzName = caller.className // 获取到类名
        callerClazzName = callerClazzName.substring(callerClazzName.lastIndexOf(".") + 1)
        tag = String.format(tag, callerClazzName, caller.methodName, caller.lineNumber) // 替换
        tag = if (TextUtils.isEmpty(customTagPrefix)) tag else "$customTagPrefix:$tag"
        return tag
    }

    /**
     * 自定义的logger
     */
    var customLogger: CustomLogger? = null

    interface CustomLogger {
        fun d(tag: String, content: String)

        fun d(tag: String, content: String, e: Throwable)

        fun e(tag: String, content: String)

        fun e(tag: String, content: String, e: Throwable)

        fun i(tag: String, content: String)

        fun i(tag: String, content: String, e: Throwable)

        fun v(tag: String, content: String)

        fun v(tag: String, content: String, e: Throwable)

        fun w(tag: String, content: String)

        fun w(tag: String, content: String, e: Throwable)

        fun w(tag: String, tr: Throwable)

        fun wtf(tag: String, content: String)

        fun wtf(tag: String, content: String, e: Throwable)

        fun wtf(tag: String, tr: Throwable)
    }

    fun d(content: String) {
        if (!allowD) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.d(tag, content)
        } else {
            Log.d(tag, content)
        }
    }

    fun d(content: String, e: Throwable) {
        if (!allowD) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.d(tag, content, e)
        } else {
            Log.d(tag, content, e)
        }
    }

    fun e(content: String) {
        if (!allowE) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.e(tag, content)
        } else {
            Log.e(tag, content)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun e(e: Throwable) {
        if (!allowE) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.e(tag, "error", e)
        } else {
            Log.e(tag, e.message, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, e.message)
        }
    }

    fun e(content: String, e: Throwable) {
        if (!allowE) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.e(tag, content, e)
        } else {
            Log.e(tag, content, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, e.message)
        }
    }

    fun i(content: String) {
        if (!allowI) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.i(tag, content)
        } else {
            Log.i(tag, content)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun i(content: String, e: Throwable) {
        if (!allowI) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.i(tag, content, e)
        } else {
            Log.i(tag, content, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun v(content: String) {
        if (!allowV) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.v(tag, content)
        } else {
            Log.v(tag, content)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun v(content: String, e: Throwable) {
        if (!allowV) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.v(tag, content, e)
        } else {
            Log.v(tag, content, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun w(content: String) {
        if (!allowW) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.w(tag, content)
        } else {
            Log.w(tag, content)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun w(content: String, e: Throwable) {
        if (!allowW) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.w(tag, content, e)
        } else {
            Log.w(tag, content, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun w(e: Throwable) {
        if (!allowW) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.w(tag, e)
        } else {
            Log.w(tag, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, e.toString())
        }
    }

    fun wtf(content: String) {
        if (!allowWtf) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.wtf(tag, content)
        } else {
            Log.wtf(tag, content)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun wtf(content: String, e: Throwable) {
        if (!allowWtf) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.wtf(tag, content, e)
        } else {
            Log.wtf(tag, content, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, content)
        }
    }

    fun wtf(e: Throwable) {
        if (!allowWtf) {
            return
        }

        val caller = getCallerStackTraceElement()
        val tag = generateTag(caller)

        val logger = customLogger
        if (logger != null) {
            logger.wtf(tag, e)
        } else {
            Log.wtf(tag, e)
        }
        if (isSaveLog) {
            point(LOG_PATH, tag, e.toString())
        }
    }

    private fun getCallerStackTraceElement(): StackTraceElement {
        return Thread.currentThread().stackTrace[4]
    }

    fun point(path: String, tag: String, msg: String?) {
        if (isSDAva()) {
            val timestamp = System.currentTimeMillis()
            val time = formatter.format(Date())
            val newPath = "$path/logs/log-$time-$timestamp.log"

            val file = File(newPath)
            if (!file.exists()) {
                createDipPath(newPath)
            }
            var out: BufferedWriter? = null
            try {
                out = BufferedWriter(OutputStreamWriter(FileOutputStream(file, true)))
                out.write("$time $tag $msg\r\n")
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                try {
                    out?.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 根据文件路径 递归创建文件
     */
    fun createDipPath(file: String) {
        val parentFile = file.substring(0, file.lastIndexOf("/"))
        val file1 = File(file)
        val parent = File(parentFile)
        if (!file1.exists()) {
            parent.mkdirs()
            try {
                file1.createNewFile()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private class ReusableFormatter {

        private val builder = StringBuilder()
        private val formatter = Formatter(builder)

        fun format(msg: String, vararg args: Any?): String {
            formatter.format(msg, *args)
            val s = builder.toString()
            builder.setLength(0)
            return s
        }
    }

    private val thread_local_formatter = object : ThreadLocal<ReusableFormatter>() {
        override fun initialValue(): ReusableFormatter {
            return ReusableFormatter()
        }
    }

    fun format(msg: String, vararg args: Any?): String {
        val formatter = thread_local_formatter.get()
        return formatter!!.format(msg, *args)
    }

    private fun isSDAva(): Boolean {
        return Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED ||
                Environment.getExternalStorageDirectory().exists()
    }
}
