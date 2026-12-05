package com.xpf.mediaplayer.utils

import android.annotation.SuppressLint
import android.content.Context
import com.xpf.mediaplayer.service.MusicPlayerService

/**
 * Created by Vance on 2016/10/9.
 * Function:缓存工具类-共享偏好
 */
object CacheUtils {

    /**
     * 缓存文本数据
     */
    @SuppressLint("ApplySharedPref")
    fun putString(context: Context, key: String, values: String?) {
        val sp = context.getSharedPreferences("atguigu", Context.MODE_PRIVATE)
        sp.edit().putString(key, values).commit()
    }

    /**
     * 得到缓存文本信息
     */
    fun getString(context: Context, key: String): String {
        val sp = context.getSharedPreferences("atguigu", Context.MODE_PRIVATE)
        return sp.getString(key, "") ?: ""
    }

    /**
     * 保存播放模式
     */
    @SuppressLint("ApplySharedPref")
    fun savePlaymode(context: Context, key: String, value: Int) {
        val sp = context.getSharedPreferences("atguigu", Context.MODE_PRIVATE)
        sp.edit().putInt(key, value).commit()
    }

    fun getPlaymode(context: Context, key: String): Int {
        val sp = context.getSharedPreferences("atguigu", Context.MODE_PRIVATE)
        return sp.getInt(key, MusicPlayerService.REPEAT_NORMAL)
    }
}
