package com.xpf.mediaplayer.utils

import android.content.Context

/**
 * 本地音频续播进度，按音频路径保存在 SharedPreferences。
 */
object AudioResumeManager {

    private const val PREF_NAME = "audio_resume"

    fun save(context: Context, path: String?, position: Int) {
        if (path.isNullOrEmpty()) return
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(path, position)
            .apply()
    }

    fun get(context: Context, path: String?): Int {
        if (path.isNullOrEmpty()) return 0
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(path, 0)
    }

    fun clear(context: Context, path: String?) {
        if (path.isNullOrEmpty()) return
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(path)
            .apply()
    }
}
