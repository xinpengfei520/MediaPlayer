package com.xpf.mediaplayer.view

import android.content.Context
import com.xpf.mediaplayer.R
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.xpf.mediaplayer.bean.Lyric
import org.xutils.common.util.DensityUtil

/**
 * Created by Vance on 2016/10/10.
 * Function:显示歌词的类，并且显示同步的控件
 */
class ShowLyricView(context: Context, attrs: AttributeSet?) : AppCompatTextView(context, attrs) {

    /**
     * 存放每一句歌词的集合
     */
    private var lyrics: ArrayList<Lyric>? = null

    /**
     * 用于绘制高亮歌词的画笔
     */
    private val paint = Paint()

    /**
     * 用于绘制未播放歌词的白画笔
     */
    private val whitepaint = Paint()

    /**
     * 歌词布局的宽和高
     */
    private var lyricWidth = 0
    private var lyricHeight = 0

    /**
     * 歌词列表中的索引
     */
    private var index = 0

    /**
     * 每行歌词的高度
     */
    private var textHeight = 20f

    /**
     * 记录歌曲的播放进度
     */
    private var currentPosition = 0f

    /**
     * 时间戳(即在适当的时间显示对应的歌词)
     */
    private var timePoint = 0f

    /**
     * 某一句的高亮显示时间(两句歌词显示时间相减)
     */
    private var sleepTime = 0f

    init {
        initView()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        lyricWidth = w
        lyricHeight = h
    }

    /**
     * 初始化歌词视图(初始化画笔的属性)
     */
    private fun initView() {

        textHeight = DensityUtil.dip2px(20f).toFloat()
        //画笔
        paint.color = Color.GREEN
        paint.isAntiAlias = true
        paint.textSize = DensityUtil.dip2px(20f).toFloat()
        paint.textAlign = Paint.Align.CENTER //水平居中对齐

        whitepaint.color = Color.WHITE
        whitepaint.isAntiAlias = true
        whitepaint.textSize = DensityUtil.dip2px(16f).toFloat()
        whitepaint.textAlign = Paint.Align.CENTER //水平居中对齐

        //制作假设(示例)歌词
        val list = ArrayList<Lyric>()
        var lyric = Lyric()
        for (i in 0 until 1000) {
            lyric.content = "$i" + "aaaaaaaa" + i
            lyric.sleepTime = 1000L
            lyric.timePoint = 1000L * i
            list.add(lyric)
            lyric = Lyric()
        }
        lyrics = list
    }

    /**
     * 绘制当前的歌词
     */
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val lyrics = this.lyrics
        if (lyrics != null && lyrics.size > 0) {

            val push: Float
            if (sleepTime == 0f) {
                push = 0f
            } else {
                //这一句花的时间：这一句休眠时间 = 这一句要移动的距离:总距离(行高)
                //这一句要移动的距离 = (这一句花的时间/这一句休眠的时间)*总距离(行高)
                //float delta = ((currentPosition - timePoint) / sleepTime) * textHeight;

                //在屏幕上的坐标 = 总距离(行高) + 这一句要移动的距离
                push = textHeight + ((currentPosition - timePoint) / sleepTime) * textHeight
            }

            canvas.translate(0f, -push) //X轴上不移动，Y轴向上移动，即歌词从下向上滚动，所以为负

            //有歌词--> 绘制当前歌词
            val currentContent = lyrics[index].content
            canvas.drawText(currentContent ?: "", lyricWidth / 2f, lyricHeight / 2f, paint)

            //绘制前面部分
            var tempY = lyricHeight / 2f
            var i = index - 1
            while (i >= 0) {
                val preContent = lyrics[i].content
                tempY -= textHeight
                if (tempY < 0) {
                    break
                }
                canvas.drawText(preContent ?: "", lyricWidth / 2f, tempY, whitepaint)
                i++
            }

            //绘制后面部分
            tempY = lyricHeight / 2f
            for (j in index + 1 until lyrics.size) {
                val nextContent = lyrics[j].content
                tempY += textHeight
                if (tempY > lyricHeight) {
                    break
                }
                canvas.drawText(nextContent ?: "", lyricWidth / 2f, tempY, whitepaint)
            }

        } else {
            //没有歌词
            canvas.drawText(context.getString(R.string.audio_no_lyric), lyricWidth / 2f, lyricHeight / 2f, paint)
        }
    }

    /**
     * 当前歌曲的播放进度
     */
    fun setNextShowLyric(position: Int) {

        currentPosition = position.toFloat()
        //根据当前歌曲的播放进度，找到歌词列表的索引
        //重新绘制
        val lyrics = this.lyrics
        if (lyrics == null || lyrics.size == 0) {
            return
        }

        //歌词不为空
        for (i in 1 until lyrics.size) {
            if (currentPosition < (lyrics[i].timePoint ?: 0L).toFloat()) {

                val timeIndex = i - 1 //0
                if (currentPosition >= (lyrics[timeIndex].timePoint ?: 0L).toFloat()) {

                    index = timeIndex //0

                    //缓缓往上推移
                    //timePoint:时间戳
                    timePoint = (lyrics[index].timePoint ?: 0L).toFloat()
                    //sleepTime:高亮显示时间
                    sleepTime = (lyrics[index].sleepTime ?: 0L).toFloat()
                }
            } else {
                index = i
            }
        }
        invalidate() //重绘-->回调导致onDraw()方法执行
    }

    fun setLyric(lyrics: ArrayList<Lyric>?) {
        this.lyrics = lyrics
    }
}
