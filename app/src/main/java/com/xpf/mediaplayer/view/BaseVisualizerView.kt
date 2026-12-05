package com.xpf.mediaplayer.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Paint.Cap
import android.graphics.Paint.Join
import android.media.audiofx.Visualizer
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Created by Vance on 2019/02/21.
 * Function:自定义音乐播放跳动频谱View
 */
class BaseVisualizerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs), Visualizer.OnDataCaptureListener {

    private var hgap = 0
    private var vgap = 0
    private var levelStep = 0
    private var strokeWidth = 0f
    private var strokeLength = 0f

    /**
     * It is the visualizer.
     */
    protected var mVisualizer: Visualizer? = null

    /**
     * It is the paint which is used to draw to visual effect.
     */
    protected val mPaint = Paint()

    /**
     * It is the buffer of fft.
     */
    protected val mData = ByteArray(CYLINDER_NUM)

    private var mDataEn = true

    init {
        initView()
    }

    private fun initView() {
        mPaint.isAntiAlias = true
        mPaint.color = Color.GREEN
//        mPaint.color = 0xFFd60d25.toInt()
        mPaint.strokeJoin = Join.ROUND
        mPaint.strokeCap = Cap.ROUND
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)

        val w = (right - left).toFloat()
        val h = (bottom - top).toFloat()
        val xr = w / DN_W.toFloat()
        val yr = h / DN_H.toFloat()

        strokeWidth = DN_SW * yr
        strokeLength = DN_SL * xr
        hgap = ((w - strokeLength * CYLINDER_NUM) / (CYLINDER_NUM + 1)).toInt()
        vgap = (h / (MAX_LEVEL + 2)).toInt()

        mPaint.strokeWidth = strokeWidth
    }

    protected fun drawCylinder(canvas: Canvas, x: Float, value: Byte) {
        var v = value
        if (v < 0) v = 0
        for (i in 0 until v.toInt()) {
            val y = (height - i * vgap - vgap).toFloat()
            canvas.drawLine(x, y, x + strokeLength, y, mPaint)
        }
    }

    override fun onDraw(canvas: Canvas) {
        for (i in 0 until CYLINDER_NUM) {
            drawCylinder(canvas, strokeWidth / 2f + hgap + i * (hgap + strokeLength), mData[i])
        }
    }

    /**
     * It sets the visualizer of the view. DO set the viaulizer to null when exit the program.
     */
    fun setVisualizer(visualizer: Visualizer?) {
        if (visualizer != null) {
            if (!visualizer.enabled) {
                visualizer.captureSize = Visualizer.getCaptureSizeRange()[0]
            }
            levelStep = 128 / MAX_LEVEL
            visualizer.setDataCaptureListener(this, Visualizer.getMaxCaptureRate() / 2, false, true)
        } else {
            mVisualizer?.let {
                it.enabled = false
                it.release()
            }
        }
        mVisualizer = visualizer
    }

    override fun onFftDataCapture(visualizer: Visualizer?, fft: ByteArray?, samplingRate: Int) {
        val fftData = fft ?: return
        val model = ByteArray(fftData.size / 2 + 1)
        if (mDataEn) {

            model[0] = abs(fftData[1].toInt()).toByte()
            var j = 1
            var i = 2
            while (i < fftData.size) {
                model[j] = hypot(fftData[i].toDouble(), fftData[i + 1].toDouble()).toInt().toByte()
                i += 2
                j++
            }
        } else {
            for (i in 0 until CYLINDER_NUM) {
                model[i] = 0
            }
        }
        for (i in 0 until CYLINDER_NUM) {
            val a = (abs(model[CYLINDER_NUM - i].toInt()) / levelStep).toByte()

            val b = mData[i]
            if (a > b) {
                mData[i] = a
            } else {
                if (b > 0) {
                    mData[i] = (b - 1).toByte()
                }
            }
        }
        postInvalidate()
    }

    override fun onWaveFormDataCapture(visualizer: Visualizer?, waveform: ByteArray?, samplingRate: Int) {
        // Do nothing.
    }

    /**
     * It enables or disables the data processs.
     */
    fun enableDataProcess(en: Boolean) {
        mDataEn = en
    }

    companion object {
        private const val DN_W = 480
        private const val DN_H = 160
        private const val DN_SL = 14
        private const val DN_SW = 6

        /**
         * It is the max level.
         */
        private const val MAX_LEVEL = 13

        /**
         * It is the cylinder number.
         */
        private const val CYLINDER_NUM = 20
    }
}
