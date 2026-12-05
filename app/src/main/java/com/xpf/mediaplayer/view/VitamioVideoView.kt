package com.xpf.mediaplayer.view

import android.content.Context
import android.util.AttributeSet

/**
 * Created by Vance on 2016/10/8.
 * Function:Custom VitamioVideoView
 */
class VitamioVideoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : io.vov.vitamio.widget.VideoView(context, attrs, defStyle) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        setMeasuredDimension(widthMeasureSpec, heightMeasureSpec)
    }

    /**
     * 设置视频的宽和高
     */
    fun setVideoSize(videoWidth: Int, videoHeight: Int) {
        val l = layoutParams
        l.width = videoWidth
        l.height = videoHeight
        layoutParams = l
    }
}
