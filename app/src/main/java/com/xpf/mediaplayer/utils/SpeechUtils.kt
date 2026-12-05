package com.xpf.mediaplayer.utils

import android.content.Context
import android.os.Bundle
import com.iflytek.cloud.InitListener
import com.iflytek.cloud.LexiconListener
import com.iflytek.cloud.SpeechConstant
import com.iflytek.cloud.SpeechError
import com.iflytek.cloud.SpeechRecognizer
import com.iflytek.cloud.SpeechSynthesizer
import com.iflytek.cloud.SynthesizerListener
import com.iflytek.cloud.ui.RecognizerDialog
import com.iflytek.cloud.ui.RecognizerDialogListener

class SpeechUtils private constructor(context: Context) {

    private var mIat: SpeechRecognizer? = SpeechRecognizer.createRecognizer(context, null)

    private var lexiconListener: LexiconListener? = null

    init {
        //1.创建SpeechRecognizer对象，第二个参数： 本地听写时传InitListener
        //2.设置听写参数，详见《科大讯飞MSC API手册(Android)》 SpeechConstant类
        mIat?.setParameter(SpeechConstant.DOMAIN, "iat")
        mIat?.setParameter(SpeechConstant.LANGUAGE, "zh_cn")
        mIat?.setParameter(SpeechConstant.ACCENT, "mandarin ")
    }

    fun getmIat(): SpeechRecognizer? {
        return mIat
    }

    /**
     * 把给定的文本内容读出来
     */
    fun speakText(context: Context?, text: String?) {
        //1.创建SpeechSynthesizer对象, 第二个参数：本地合成时传InitListener
        val mTts = SpeechSynthesizer.createSynthesizer(context, null)
        //2.合成参数设置，详见《科大讯飞MSC API手册(Android)》SpeechSynthesizer 类
        mTts.setParameter(SpeechConstant.VOICE_NAME, "vixl") //设置发音人
        mTts.setParameter(SpeechConstant.SPEED, "70") //设置语速
        mTts.setParameter(SpeechConstant.VOLUME, "80") //设置音量，范围0~100
        //设置合成音频保存位置（可自定义保存位置），保存在“./sdcard/iflytek.pcm”
        //保存在SD卡需要在AndroidManifest.xml添加写SD卡权限
        //如果不需要保存合成音频，注释该行代码
        mTts.setParameter(SpeechConstant.TTS_AUDIO_PATH, "./sdcard/iflytek.pcm")

        //3.开始合成
        mTts.startSpeaking(text, MySynthesizerListener())
    }

    inner class MySynthesizerListener : SynthesizerListener {

        override fun onBufferProgress(arg0: Int, arg1: Int, arg2: Int, arg3: String?) {
        }

        override fun onCompleted(arg0: SpeechError?) {
        }

        override fun onEvent(arg0: Int, arg1: Int, arg2: Int, arg3: Bundle?) {
        }

        override fun onSpeakBegin() {
        }

        override fun onSpeakPaused() {
        }

        override fun onSpeakProgress(arg0: Int, arg1: Int, arg2: Int) {
        }

        override fun onSpeakResumed() {
        }
    }

    /**
     * 弹出识别的对话框, 并开始语音识别
     */
    fun showListenVoiceDialog(context: Context, recognizerDialogListener: RecognizerDialogListener?) {
        //1.创建SpeechRecognizer对象，第二个参数：本地听写时传InitListener
        val iatDialog = RecognizerDialog(context, MyInitListener())
        //2.设置听写参数
        iatDialog.setParameter(SpeechConstant.DOMAIN, "iat") //听写匹配引擎,iat为默认值(日常用语) video(视频) poi(地图) music(音乐)
        iatDialog.setParameter(SpeechConstant.LANGUAGE, "zh_cn") //zh_cn(简体中文) en_us(美式英文)
        iatDialog.setParameter(SpeechConstant.ACCENT, "mandarin ") //方言参数 mandarin为默认值(普通话) cantonese(粤语) lmz(四川话) henanese(河南话)
        //3.设置回调接口
        iatDialog.setListener(recognizerDialogListener)
        //4.开始听写
        iatDialog.show()
    }

    inner class MyInitListener : InitListener {

        override fun onInit(arg0: Int) {
        }
    }

    companion object {

        private var instance: SpeechUtils? = null

        fun getInstance(context: Context): SpeechUtils {
            if (instance == null) {
                synchronized(SpeechUtils::class.java) {
                    if (instance == null) {
                        instance = SpeechUtils(context)
                    }
                }
            }
            return instance!!
        }
    }
}
