package com.xpf.mediaplayer.view

import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.AudioFxActivity
import com.xpf.mediaplayer.activity.HistoryActivity
import com.xpf.mediaplayer.activity.SearchActivity
import com.xpf.mediaplayer.activity.SettingsActivity

/**
 * Created by Vance on 2016/10/12.
 * 微信:18091383534
 * Function:标题栏
 */
class TitleBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr), View.OnClickListener {

    private var textView: TextView? = null
    private var relativeLayout: RelativeLayout? = null
    private var imageView: ImageView? = null
    private var settingsView: ImageView? = null

    /**
     * 当布局加载完成的时候调用此方法
     */
    override fun onFinishInflate() {
        super.onFinishInflate()
        relativeLayout = findViewById(R.id.rl_game)
        textView = findViewById(R.id.tv_search)
        imageView = findViewById(R.id.iv_history)
        settingsView = findViewById(R.id.iv_settings)
        // 设置点击事件
        textView?.setOnClickListener(this)
        relativeLayout?.setOnClickListener(this)
        imageView?.setOnClickListener(this)
        settingsView?.setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.tv_search -> {
                val intent = Intent(context, SearchActivity::class.java)
                context.startActivity(intent)
            }
            R.id.rl_game -> context.startActivity(Intent(context, AudioFxActivity::class.java))
            R.id.iv_history -> context.startActivity(Intent(context, HistoryActivity::class.java))
            R.id.iv_settings -> context.startActivity(Intent(context, SettingsActivity::class.java))
        }
    }
}
