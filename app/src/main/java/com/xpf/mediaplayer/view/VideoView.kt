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

    /**
     * 设置播放倍速。VideoView 没有公开 MediaPlayer，这里通过反射获取。
     */
    fun setPlaybackSpeed(speed: Float) {
        try {
            val field = android.widget.VideoView::class.java.getDeclaredField("mMediaPlayer")
            field.isAccessible = true
            val mp = field.get(this) as? android.media.MediaPlayer ?: return
            mp.playbackParams = mp.playbackParams.setSpeed(speed)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
