package com.xpf.mediaplayer.view

import android.content.Context
import android.util.AttributeSet

/**
 * Created by Vance on 2016/10/1.
 * Function:自定义VideoView
 */
class VideoView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : android.widget.VideoView(context, attrs) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        //super.onMeasure(widthMeasureSpec, heightMeasureSpec);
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
