package com.xpf.mediaplayer.utils

import android.content.Context
import com.xpf.mediaplayer.R

/**
 * 播放页背景设置，保存在本地 SharedPreferences。
 */
object PlayerBackgroundManager {

    private const val PREF_NAME = "player_settings"
    private const val KEY_INDEX = "background_index"

    data class Option(val nameRes: Int, val resId: Int)

    val options = listOf(
        Option(R.string.bg_wood, R.drawable.base_bg),
        Option(R.string.bg_night, R.drawable.bg_player_night),
        Option(R.string.bg_sunset, R.drawable.bg_player_sunset),
        Option(R.string.bg_forest, R.drawable.bg_player_forest),
        Option(R.string.bg_starry, R.drawable.bg_player_starry)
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

    fun getCurrentName(context: Context): String {
        return context.getString(options[getIndex(context)].nameRes)
    }
}
