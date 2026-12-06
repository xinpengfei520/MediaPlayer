package com.xpf.mediaplayer.utils

import android.content.Context
import com.xpf.mediaplayer.R

/**
 * 播放页背景设置，保存在本地 SharedPreferences。
 */
object PlayerBackgroundManager {

    private const val PREF_NAME = "player_settings"
    private const val KEY_INDEX = "background_index"

    data class Option(val name: String, val resId: Int)

    val options = listOf(
        Option("原木", R.drawable.base_bg),
        Option("深夜", R.drawable.bg_player_night),
        Option("日落", R.drawable.bg_player_sunset),
        Option("森林", R.drawable.bg_player_forest),
        Option("星空", R.drawable.bg_player_starry)
    )

    fun getIndex(context: Context): Int {
        val index = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_INDEX, 0)
        return index.coerceIn(0, options.size - 1)
    }

    fun setIndex(context: Context, index: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_INDEX, index.coerceIn(0, options.size - 1))
            .apply()
    }

    fun getCurrentRes(context: Context): Int = options[getIndex(context)].resId

    fun getCurrentName(context: Context): String = options[getIndex(context)].name
}
