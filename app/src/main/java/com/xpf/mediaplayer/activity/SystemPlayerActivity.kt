package com.xpf.mediaplayer.activity

import androidx.appcompat.app.AppCompatActivity
import android.app.PictureInPictureParams
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Vibrator
import android.util.DisplayMetrics
import android.util.Log
import android.util.Rational
import android.view.GestureDetector
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.HistoryManager
import com.xpf.mediaplayer.utils.LogUtil
import com.xpf.mediaplayer.utils.SubtitleCue
import com.xpf.mediaplayer.utils.SubtitleLoader
import com.xpf.mediaplayer.utils.Utils
import com.xpf.mediaplayer.utils.VideoResumeManager
import com.xpf.mediaplayer.view.VideoView
import com.xpf.mediaplayer.widget.AppPopup
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Created by Vance on 2016/9/28.
 * Function:系统播放器
 */
class SystemPlayerActivity : AppCompatActivity(), View.OnClickListener {
    /**
     * 记录按下这个时刻的当前音量
     */
    private var mVol = 0

    /**
     * 总距离
     */
    private var rangTouch = 0
    private var startX = 0f
    private var startY = 0f

    private var videoview: VideoView? = null
    private var uri: Uri? = null

    private var llTop: LinearLayout? = null
    private var tvName: TextView? = null
    private var ivBattery: ImageView? = null
    private var tvSystemTime: TextView? = null
    private var btnVideoVoice: Button? = null
    private var seekbarVoice: SeekBar? = null
    private var btnVideoSwitchPlayer: Button? = null
    private var llBottom: LinearLayout? = null
    private var tvCurrent: TextView? = null
    private var seekbarVideo: SeekBar? = null
    private var tvDuration: TextView? = null
    private var btnVideoExit: ImageButton? = null
    private var btnVideoPre: ImageButton? = null
    private var btnVideoStartPause: ImageButton? = null
    private var btnVideoNext: ImageButton? = null
    private var btnVideoSwitchScreen: ImageButton? = null
    private var btnVideoMore: ImageButton? = null
    private var playbackSpeed = 1.0f
    private var fillScreen = false
    private var sleepRunnable: Runnable? = null
    private var tvSubtitle: TextView? = null
    private var subtitleCues: List<SubtitleCue> = emptyList()
    private var subtitleEnabled = true
    private var subtitleDelayMs = 0
    private var subtitleName: String? = null

    private val subtitlePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            loadPickedSubtitle(uri)
        }
    }
    private var utils: Utils? = null
    private var receiver: MyBroadcastReceiver? = null
    private var ll_loading: LinearLayout? = null
    private var ll_buffer: LinearLayout? = null
    private var tv_loading_speed: TextView? = null
    private var tv_buffer_speed: TextView? = null

    /**
     * 上一次播放的位置
     */
    private var preCurrentPosition = 0

    /**
     * 视频列表数据
     */
    private var mediaItems: ArrayList<MediaItem>? = null

    /**
     * 点击视频在列表中的位置
     */
    private var position = 0

    /**
     * 定义手势识别器
     */
    private var detector: GestureDetector? = null

    /**
     * 是否全屏
     */
    private var isFullScreen = false

    /**
     * 屏幕的宽和高
     */
    private var screenWidth = 0
    private var screenHeight = 0

    /**
     * 真实视频的宽和高
     */
    private var videoWidth = 0
    private var videoHeight = 0

    /**
     * 调节声音
     */
    private var am: AudioManager? = null

    /**
     * 当前音量
     */
    private var currentVolume = 0

    /**
     * 最大音量
     */
    private var maxVolume = 0
    private var isShowMediaController = false
    private var isMute = false //是否是静音？

    /**
     * 是否网络地址
     */
    private var isNetUrl = false

    /**
     * 震动服务类
     */
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LogUtil.e("onCreate()")

        /*setContentView(R.layout.activity_systemplayer);
        videoview = (VideoView) findViewById(R.id.videoview);
        uri = getIntent().getData();//视频播放地址
        LogUtil.e("uri==" + uri);
        //设置视频播放的监听：准备好，播放出错，播放完成
        videoview.setOnPreparedListener(new MyOnPreparedListener());
        videoview.setOnErrorListener(new MyOnErrorListener());
        videoview.setOnCompletionListener(new MyOnCompletionListener());
        //设置播放地址
        videoview.setVideoURI(uri);*/
        initData()
        findViews()

        data
        setListener()
        setData()
        //
//        //设置控制面板
//        videoview.setMediaController(new MediaController(this));
    }

    private fun setData() {
        if (mediaItems != null && mediaItems!!.size > 0) {
            //有列表数据
            val mediaItem = mediaItems!![position]
            HistoryManager.record(this, mediaItem)
            isNetUrl = utils!!.isNetUrl(mediaItem.data)
            tvName!!.text = mediaItem.name
            isNetUrl = utils!!.isNetUrl(mediaItem.data)
            videoview!!.setVideoPath(mediaItem.data)
            ll_loading!!.visibility = View.VISIBLE
        } else if (uri != null) {
            //设置播放地址
            isNetUrl = utils!!.isNetUrl(uri.toString())
            videoview!!.setVideoURI(uri)
            tvName!!.text = uri.toString()
        } else {
            Toast.makeText(this@SystemPlayerActivity, getString(R.string.player_no_data), Toast.LENGTH_SHORT)
                .show()
        }

        //设置按钮状态
        setButtonState()
    }

    private fun setButtonState() {
        if (mediaItems != null && mediaItems!!.size > 0) {
            //设置上一个和下一个可以点击
            setIsEnableButton(true)

            //如果是第0个，上一个不可点
            if (position == 0) {
                btnVideoPre!!.setBackgroundResource(R.drawable.btn_pre_gray)
                btnVideoPre!!.isEnabled = false
            }

            //如果是最后一个，下一个按钮不可以点
            if (position == mediaItems!!.size - 1) {
                btnVideoNext!!.setBackgroundResource(R.drawable.btn_next_gray)
                btnVideoNext!!.isEnabled = false
            }
        } else if (uri != null) { //只有一个播放地址
            setIsEnableButton(false)
        }
    }

    private fun setIsEnableButton(enable: Boolean) {
        if (enable) {
            btnVideoPre!!.setBackgroundResource(R.drawable.btn_video_pre_selector)
            btnVideoNext!!.setBackgroundResource(R.drawable.btn_video_next_selector)
        } else {
            btnVideoPre!!.setBackgroundResource(R.drawable.btn_pre_gray)
            btnVideoNext!!.setBackgroundResource(R.drawable.btn_next_gray)
        }

        btnVideoPre!!.isEnabled = enable
        btnVideoNext!!.isEnabled = enable
    }

    /**
     * 设置视频播放的监听
     */
    private fun setListener() {
        // 准备好，播放出错，播放完成
        videoview!!.setOnPreparedListener(MyOnPreparedListener())
        videoview!!.setOnErrorListener(MyOnErrorListener())
        videoview!!.setOnCompletionListener(MyOnCompletionListener())

        //设置视频拖动
        seekbarVideo!!.setOnSeekBarChangeListener(videoOnSeekBarChangeListener())

        //设置音量的拖动
        seekbarVoice!!.setOnSeekBarChangeListener(volumeOnSeekBarChangeListener())

        //使用系统的监听播放卡,在Android4.2.2（17）以上
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            videoview!!.setOnInfoListener(MyOnInfoListener())
        }
    }

    private val data: Unit
        get() {
            uri = intent.data //视频播放地址--文件-->null
            Log.e("TAG", "uri==$uri")
            mediaItems = intent.getSerializableExtra("medialist") as ArrayList<MediaItem>?
            position = intent.getIntExtra("position", 0)
        }

    private fun findViews() {
        setContentView(R.layout.activity_systemplayer)
        videoview = findViewById<View>(R.id.videoview) as VideoView
        llTop = findViewById<View>(R.id.ll_top) as LinearLayout
        tvName = findViewById<View>(R.id.tv_name) as TextView
        ivBattery = findViewById<View>(R.id.iv_battery) as ImageView
        tvSystemTime = findViewById<View>(R.id.tv_system_time) as TextView
        btnVideoVoice = findViewById<View>(R.id.btn_video_voice) as Button
        seekbarVoice = findViewById<View>(R.id.seekbar_voice) as SeekBar
        btnVideoSwitchPlayer = findViewById<View>(R.id.btn_video_switch_player) as Button
        llBottom = findViewById<View>(R.id.ll_bottom) as LinearLayout
        tvCurrent = findViewById<View>(R.id.tv_current) as TextView
        seekbarVideo = findViewById<View>(R.id.seekbar_video) as SeekBar
        tvDuration = findViewById<View>(R.id.tv_duration) as TextView
        btnVideoExit = findViewById<View>(R.id.btn_video_exit) as ImageButton
        btnVideoPre = findViewById<View>(R.id.btn_video_pre) as ImageButton
        btnVideoStartPause = findViewById<View>(R.id.btn_video_start_pause) as ImageButton
        btnVideoNext = findViewById<View>(R.id.btn_video_next) as ImageButton
        btnVideoSwitchScreen = findViewById<View>(R.id.btn_video_switch_screen) as ImageButton
        btnVideoMore = findViewById<View>(R.id.btn_video_more) as ImageButton
        tvSubtitle = findViewById(R.id.tv_subtitle)
        ll_loading = findViewById<View>(R.id.ll_loading) as LinearLayout
        ll_buffer = findViewById<View>(R.id.ll_buffer) as LinearLayout
        tv_loading_speed = findViewById<View>(R.id.tv_loading_speed) as TextView
        tv_buffer_speed = findViewById<View>(R.id.tv_buffer_speed) as TextView

        btnVideoVoice!!.setOnClickListener(this)
        btnVideoSwitchPlayer!!.setOnClickListener(this)
        btnVideoExit!!.setOnClickListener(this)
        btnVideoPre!!.setOnClickListener(this)
        btnVideoStartPause!!.setOnClickListener(this)
        btnVideoNext!!.setOnClickListener(this)
        btnVideoSwitchScreen!!.setOnClickListener(this)
        btnVideoMore!!.setOnClickListener(this)

        //设置最大音量
        seekbarVoice!!.max = maxVolume
        seekbarVoice!!.progress = currentVolume

        //发消息更新网络速度
        handler.sendEmptyMessage(SHOW_NET_SPEED)
    }

    private fun initData() {
        utils = Utils()
        //注册广播-电量变化的广播
        receiver = MyBroadcastReceiver()
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_BATTERY_CHANGED)
        ContextCompat.registerReceiver(
            this,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        //2.创建手势识别器
        detector = GestureDetector(this, MySimpleOnGestureListener())

        //得到屏幕的宽和高
        val outMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(outMetrics)
        screenWidth = outMetrics.widthPixels
        screenHeight = outMetrics.heightPixels

        //得到当前相关音量的信息
        am = getSystemService(AUDIO_SERVICE) as AudioManager
        currentVolume = am!!.getStreamVolume(AudioManager.STREAM_MUSIC)
        maxVolume = am!!.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            //音量变大
            currentVolume++
            updateProgress(currentVolume)
            handler.removeMessages(HIDE_MEDIACONTROLL)
            handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
            return true
        } else if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            //变量变小
            currentVolume--
            updateProgress(currentVolume)
            handler.removeMessages(HIDE_MEDIACONTROLL)
            handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onClick(v: View) {
        if (v === btnVideoVoice) {
            isMute = !isMute
            updateVolume(currentVolume)
            // Handle clicks for btnVideoVoice
        } else if (v === btnVideoSwitchPlayer) {
            // Handle clicks for btnVideoSwitchPlayer
            showSwitchPlayerDialog()
        } else if (v === btnVideoExit) {
            // Handle clicks for btnVideoExit
            finish()
        } else if (v === btnVideoPre) {
            setPlayPreVideo()
            // Handle clicks for btnVideoPre
        } else if (v === btnVideoStartPause) { //播放和暂停
            setStartAndPause() //设置播放和暂停
            // Handle clicks for btnVideoStartPause
        } else if (v === btnVideoNext) {
            setPlayNextVideo()
            // Handle clicks for btnVideoNext
        } else if (v === btnVideoSwitchScreen) {
            //切换视频模式
            setVideoMode()
            // Handle clicks for btnVideoSwichScreen
        } else if (v === btnVideoMore) {
            showMoreMenu()
        }
        handler.removeMessages(HIDE_MEDIACONTROLL)
        handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
    }

    /**
     * 显示切换播放器对话框
     */
    private fun showSwitchPlayerDialog() {
        AppPopup.confirm(
            this,
            getString(R.string.common_tip),
            getString(R.string.player_switch_system),
            onPositive = { startVitamioPlayer() }
        )
    }

    /**
     * 设置播放和暂停
     */
    private fun setStartAndPause() {
        if (videoview!!.isPlaying) {
            //暂停
            videoview!!.pause()
            //按钮状态--播放
            btnVideoStartPause!!.setImageResource(R.drawable.btn_video_start_selector)
            handler.removeMessages(SHOW_SUBTITLE)
            tvSubtitle?.visibility = View.GONE
        } else {
            //播放
            videoview!!.start()
            if (playbackSpeed != 1.0f) {
                videoview!!.setPlaybackSpeed(playbackSpeed)
            }
            handler.sendEmptyMessage(SHOW_SUBTITLE)
            //按钮-暂停
            btnVideoStartPause!!.setImageResource(R.drawable.btn_video_pause_selector)
        }
    }

    /**
     * 设置播放上一个视频
     */
    private fun setPlayPreVideo() {
        if (mediaItems != null && mediaItems!!.size > 0) {
            position--
            if (position >= 0) {
                val mediaItem = mediaItems!![position]
                HistoryManager.record(this, mediaItem)
                tvName!!.text = mediaItem.name
                isNetUrl = utils!!.isNetUrl(mediaItem.data)
                videoview!!.setVideoPath(mediaItem.data)
                ll_loading!!.visibility = View.VISIBLE

                setButtonState()
            } else {
                //列表的播放完成
                position = 0
            }
        }
    }

    /**
     * 设置播放下一个视频
     */
    private fun setPlayNextVideo() {
        if (mediaItems != null && mediaItems!!.size > 0) {
            position++
            if (position < mediaItems!!.size) {
                val mediaItem = mediaItems!![position]
                HistoryManager.record(this, mediaItem)
                isNetUrl = utils!!.isNetUrl(mediaItem.data)
                tvName!!.text = mediaItem.name
                videoview!!.setVideoPath(mediaItem.data)

                ll_loading!!.visibility = View.VISIBLE
                setButtonState()
                if (position == mediaItems!!.size - 1) {
                    Toast.makeText(
                        this@SystemPlayerActivity,
                        getString(R.string.player_last_video),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                position = mediaItems!!.size - 1
                //列表播放完成并退出
                finish()
            }
        } else if (uri != null) { //只有一个播放地址
            finish() //退出播放器
        }
    }

    private fun updateVolume(progress: Int) {
        if (isMute) {
            am!!.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
            seekbarVoice!!.progress = 0
        } else {
            am!!.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
            currentVolume = progress
            seekbarVoice!!.progress = progress
        }
    }

    private inner class MyOnPreparedListener : MediaPlayer.OnPreparedListener {
        override fun onPrepared(mp: MediaPlayer) {
            //得到视频的宽和高

            videoWidth = mp.videoWidth
            videoHeight = mp.videoHeight

            //            mp.setLooping(true);

            //续播：定位到上次观看的位置
            val resumePosition = VideoResumeManager.get(this@SystemPlayerActivity, currentPath())
            if (resumePosition > 5000 && resumePosition < videoview!!.duration - 5000) {
                videoview!!.seekTo(resumePosition)
                Toast.makeText(
                    this@SystemPlayerActivity,
                    getString(R.string.player_resumed),
                    Toast.LENGTH_SHORT
                ).show()
            }

            //开始播放
            videoview!!.start()
            if (playbackSpeed != 1.0f) {
                videoview!!.setPlaybackSpeed(playbackSpeed)
            }

            //得到视频的总时长
            val duration = videoview!!.duration
            seekbarVideo!!.max = duration

            tvDuration!!.text = utils!!.stringForTime(duration)

            //默认隐藏控制面板
            hideMediaController()
            //            mp.start();
            handler.sendEmptyMessage(PROGRESS)

            //加载同名 SRT 字幕
            loadSubtitle(currentPath())
            handler.removeMessages(SHOW_SUBTITLE)
            handler.sendEmptyMessage(SHOW_SUBTITLE)

            setVideoType(SCREEN_DEFULT)
            //隐藏视频加载效果
            ll_loading!!.visibility = View.GONE
            //            videoview.setVideoSize(50,50);//50*50像素
        }
    }

    private inner class MyOnErrorListener : MediaPlayer.OnErrorListener {
        override fun onError(mp: MediaPlayer, what: Int, extra: Int): Boolean {
//            Toast.makeText(SystemPlayerActivity.this, "播放出错了", Toast.LENGTH_SHORT).show();
            //1.播放的视频格式不支持，播放出错--使用万能播放器播放
            startVitamioPlayer()
            //2.播放过程中网络中断，播放出错--重试
            //3.播放视频文件有缺损，播放出错
            return true
        }
    }

    /**
     * 跳转到万能播放器
     */
    private fun startVitamioPlayer() {
        if (videoview != null) {
            videoview!!.stopPlayback()
        }

        //传递列表和单个视频
        //调起自己的播放器

        // 注：暂时注释掉
        val intent = Intent(this@SystemPlayerActivity, VitamioPlayerActivity::class.java)
        //intent.setDataAndType(Uri.parse(mediaItem.getData()),"video");
        //使用Bundler传递列表数据
        if (mediaItems != null && mediaItems!!.size > 0) {
            val bundle = Bundle()
            bundle.putSerializable("medialist", mediaItems)
            intent.putExtra("position", position)
            intent.putExtras(bundle)
        } else if (uri != null) {
            intent.setData(uri)
        }

        startActivity(intent)

        // 把当前页面关闭
        finish()
    }

    /**
     * 横竖屏切换时的声明周期方法
     */
    override fun onRestart() {
        super.onRestart()
        LogUtil.e("onRestart")
    }

    override fun onStart() {
        super.onStart()
        LogUtil.e("onStart")
    }

    override fun onResume() {
        super.onResume()
        if (videoview != null && videoview!!.isPlaying) {
            handler.sendEmptyMessage(SHOW_SUBTITLE)
        }
        LogUtil.e("onResume")
    }

    override fun onPause() {
        super.onPause()
        saveResumePosition()
        handler.removeMessages(SHOW_SUBTITLE)
        tvSubtitle?.visibility = View.GONE
        LogUtil.e("onPause")
    }

    private fun saveResumePosition() {
        val view = videoview ?: return
        val path = currentPath() ?: return
        val duration = view.duration
        val current = view.currentPosition
        if (current > 5000 && duration > 0 && current < duration - 5000) {
            VideoResumeManager.save(this, path, current)
        } else {
            VideoResumeManager.clear(this, path)
        }
    }

    private fun currentPath(): String? {
        val items = mediaItems
        return if (items != null && position in items.indices) {
            items[position].data
        } else {
            uri?.toString()
        }
    }

    override fun onStop() {
        super.onStop()
        LogUtil.e("onStop")
    }

    override fun onDestroy() {
        //先把子类释放

        handler.removeCallbacksAndMessages(null) //把所有的消息和回调移除
        if (receiver != null) {
            unregisterReceiver(receiver)
            receiver = null
        }

        LogUtil.e("onDestroy")

        super.onDestroy()
    }


    private val handler: Handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                SHOW_NET_SPEED -> {
                    val netSpeed = utils!!.showNetSpeed(this@SystemPlayerActivity)
                    tv_buffer_speed!!.text = netSpeed
                    tv_loading_speed!!.text = netSpeed
                    //循环发消息
                    removeMessages(SHOW_NET_SPEED)
                    sendEmptyMessageDelayed(SHOW_NET_SPEED, 1000)
                }

                PROGRESS -> {
                    //1.得到当前进度
                    val currentPosition = videoview!!.currentPosition
                    //视频进度的更新
                    seekbarVideo!!.progress = currentPosition

                    //设置时间更新
                    tvCurrent!!.text = utils!!.stringForTime(currentPosition)

                    //得到系统时间
                    val format = SimpleDateFormat("HH:mm:ss")
                    val systemTime = format.format(Date())
                    tvSystemTime?.setText(systemTime)

                    //设置视频缓存效果
                    if (isNetUrl) {
                        //网络的
                        val buffer = videoview!!.bufferPercentage //0~100

                        val totalBuffer = buffer * seekbarVideo!!.max
                        val secondaryProgress = totalBuffer / 100
                        //设置视频的缓冲
                        seekbarVideo!!.secondaryProgress = secondaryProgress
                    } else {
                        seekbarVideo!!.secondaryProgress = 0
                    }

                    //自定义监听卡
                    if (isNetUrl) {
                        if (videoview!!.isPlaying) {
                            //当前进度减掉上一次播放进度小于500就是卡
                            val buffer = currentPosition - preCurrentPosition
                            if (buffer < 500) { //视频卡了
                                ll_buffer!!.visibility = View.VISIBLE
                            } else {
                                ll_buffer!!.visibility = View.GONE
                            }
                        } else {
                            ll_buffer!!.visibility = View.GONE
                        }
                    }


                    preCurrentPosition = currentPosition

                    //循环发消息
                    removeMessages(PROGRESS)
                    sendEmptyMessageDelayed(PROGRESS, 1000)
                }

                HIDE_MEDIACONTROLL -> hideMediaController()

                SHOW_SUBTITLE -> {
                    if (videoview != null && videoview!!.isPlaying) {
                        showSubtitleAt(videoview!!.currentPosition)
                        removeMessages(SHOW_SUBTITLE)
                        sendEmptyMessageDelayed(SHOW_SUBTITLE, 250)
                    }
                }

                else -> {

                }
            }
        }
    }

    /**
     * 播放完成的监听 : 退出播放器
     */
    private inner class MyOnCompletionListener : MediaPlayer.OnCompletionListener {
        override fun onCompletion(mp: MediaPlayer) {
//            finish();//退出播放器
//            mp.seekTo(0);
//            mp.start();
            //播放完成，清除续播位置
            VideoResumeManager.clear(this@SystemPlayerActivity, currentPath())
            setPlayNextVideo()
        }
    }


    /**
     * 用于接收电量广播的接收器
     */
    private inner class MyBroadcastReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra("level", 0)
            //主线程
            //显示电量
            setBattery(level)
        }
    }

    /**
     * 设置显示电量
     *
     * @param level
     */
    private fun setBattery(level: Int) {
        if (level <= 0) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_0)
        } else if (level <= 10) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_10)
        } else if (level <= 20) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_20)
        } else if (level <= 40) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_40)
        } else if (level <= 60) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_60)
        } else if (level <= 80) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_80)
        } else if (level <= 100) {
            ivBattery!!.setImageResource(R.drawable.ic_battery_100)
        } else {
            ivBattery!!.setImageResource(R.drawable.ic_battery_100)
        }
    }

    private inner class MySimpleOnGestureListener : SimpleOnGestureListener() {
        override fun onLongPress(e: MotionEvent) {
            setStartAndPause()
            super.onLongPress(e)
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            setVideoMode()
            return super.onDoubleTap(e)
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            if (isShowMediaController) {
                //隐藏
                hideMediaController()
                //把消息移除
                handler.removeMessages(HIDE_MEDIACONTROLL)
            } else {
                //显示
                showMediaController()
                //发延迟消息
                handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
            }

            return super.onSingleTapConfirmed(e)
        }
    }

    /**
     * 显示控制面板
     */
    private fun showMediaController() {
        isShowMediaController = true
        llTop!!.visibility = View.VISIBLE
        llBottom!!.visibility = View.VISIBLE
    }

    /**
     * 隐藏控制面板
     */
    private fun hideMediaController() {
        isShowMediaController = false
        llTop!!.visibility = View.GONE
        llBottom!!.visibility = View.GONE
    }

    private fun showMoreMenu() {
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        actions.add(getString(R.string.player_speed_label, playbackSpeed.toString()) to { showSpeedDialog() })
        actions.add(getString(R.string.player_aspect_label, getString(if (fillScreen) R.string.player_aspect_fill else R.string.player_aspect_fit)) to {
            fillScreen = !fillScreen
            applyVideoSize()
        })
        actions.add(getString(R.string.player_sleep_timer) to { showSleepTimerDialog() })
        val path = currentPath()
        val localPlayback = !path.isNullOrEmpty() && utils?.isNetUrl(path) != true
        if (localPlayback) {
            actions.add(getString(R.string.player_subtitle_pick) to { pickSubtitle() })
        }
        if (subtitleCues.isNotEmpty()) {
            actions.add(getString(R.string.player_subtitle_label, getString(if (subtitleEnabled) R.string.player_subtitle_on else R.string.player_subtitle_off)) to { toggleSubtitle() })
            actions.add(getString(R.string.player_subtitle_delay_plus) to { adjustSubtitleDelay(500) })
            actions.add(getString(R.string.player_subtitle_delay_minus) to { adjustSubtitleDelay(-500) })
            actions.add(getString(R.string.player_subtitle_delay_reset) to { setSubtitleDelay(0) })
        }
        val supportsPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        if (supportsPip) {
            actions.add(getString(R.string.player_pip) to { enterPip() })
        }
        AppPopup.menu(this, getString(R.string.common_more), actions.map { it.first }) { which ->
            actions[which].second()
        }
    }

    private fun loadSubtitle(path: String?) {
        subtitleCues = emptyList()
        subtitleName = null
        subtitleDelayMs = 0
        tvSubtitle?.visibility = View.GONE
        if (path.isNullOrEmpty() || utils?.isNetUrl(path) == true) {
            return
        }
        val dot = path.lastIndexOf('.')
        val base = if (dot > 0) path.substring(0, dot) else path
        val file = listOf("$base.srt", "$base.ass", "$base.ssa")
            .map(::File)
            .firstOrNull { it.exists() } ?: return
        Thread {
            try {
                val cues = SubtitleLoader.load(file)
                if (cues.isNotEmpty()) {
                    onSubtitleLoaded(cues, file.name)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    private fun pickSubtitle() {
        try {
            subtitlePicker.launch(arrayOf("*/*"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadPickedSubtitle(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // 部分文件提供方不支持持久化授权，本次仍可读取
        }
        val name = queryDisplayName(uri) ?: uri.lastPathSegment ?: "subtitle"
        Thread {
            try {
                val cues = contentResolver.openInputStream(uri)?.use {
                    SubtitleLoader.load(it, name)
                } ?: emptyList()
                if (cues.isEmpty()) {
                    throw IllegalStateException("empty subtitle")
                }
                onSubtitleLoaded(cues, name)
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(
                        this,
                        getString(R.string.player_subtitle_load_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }.start()
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        } catch (e: Exception) {
            null
        }
    }

    private fun onSubtitleLoaded(cues: List<SubtitleCue>, name: String) {
        runOnUiThread {
            subtitleCues = cues
            subtitleName = name
            subtitleDelayMs = 0
            subtitleEnabled = true
            showSubtitleAt(videoview?.currentPosition ?: 0)
            Toast.makeText(
                this,
                getString(R.string.player_subtitle_loaded, name),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showSubtitleAt(position: Int) {
        val view = tvSubtitle ?: return
        if (!subtitleEnabled || subtitleCues.isEmpty()) {
            view.visibility = View.GONE
            return
        }
        val effectivePosition = position - subtitleDelayMs
        val cue = subtitleCues.firstOrNull {
            effectivePosition >= it.startMs && effectivePosition <= it.endMs
        }
        if (cue != null) {
            view.text = cue.text
            view.visibility = View.VISIBLE
        } else {
            view.visibility = View.GONE
        }
    }

    private fun adjustSubtitleDelay(deltaMs: Int) {
        subtitleDelayMs += deltaMs
        showSubtitleAt(videoview?.currentPosition ?: 0)
    }

    private fun setSubtitleDelay(delayMs: Int) {
        subtitleDelayMs = delayMs
        showSubtitleAt(videoview?.currentPosition ?: 0)
    }

    private fun toggleSubtitle() {
        subtitleEnabled = !subtitleEnabled
        if (!subtitleEnabled) {
            tvSubtitle?.visibility = View.GONE
        } else {
            showSubtitleAt(videoview?.currentPosition ?: 0)
        }
        Toast.makeText(
            this,
            if (subtitleEnabled) getString(R.string.player_subtitle_on_toast) else getString(R.string.player_subtitle_off_toast),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showSpeedDialog() {
        val speeds = floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val labels = arrayOf("0.5x", "0.75x", "1.0x", "1.25x", "1.5x", "2.0x")
        val initial = speeds.indexOfFirst { it == playbackSpeed }.let { if (it >= 0) it else 2 }
        AppPopup.menu(this, getString(R.string.player_speed_title), labels.toList(), initial) { which ->
            playbackSpeed = speeds[which]
            if (videoview!!.isPlaying) {
                videoview!!.setPlaybackSpeed(playbackSpeed)
            }
        }
    }

    private fun showSleepTimerDialog() {
        val options = arrayOf(getString(R.string.player_sleep_off), getString(R.string.player_sleep_15), getString(R.string.player_sleep_30), getString(R.string.player_sleep_60))
        AppPopup.menu(this, getString(R.string.player_sleep_timer), options.toList()) { which ->
            val minutes = when (which) {
                1 -> 15
                2 -> 30
                3 -> 60
                else -> 0
            }
            setSleepTimer(minutes)
        }
    }

    private fun setSleepTimer(minutes: Int) {
        sleepRunnable?.let { handler.removeCallbacks(it) }
        sleepRunnable = null
        if (minutes <= 0) {
            Toast.makeText(this, getString(R.string.player_sleep_cancelled), Toast.LENGTH_SHORT).show()
            return
        }
        val runnable = Runnable {
            videoview?.pause()
            btnVideoStartPause?.setImageResource(R.drawable.btn_video_start_selector)
            Toast.makeText(this, getString(R.string.player_sleep_paused), Toast.LENGTH_SHORT).show()
        }
        sleepRunnable = runnable
        handler.postDelayed(runnable, minutes * 60 * 1000L)
        Toast.makeText(this, getString(R.string.player_sleep_minutes, minutes), Toast.LENGTH_SHORT).show()
    }

    private fun enterPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                enterPictureInPictureMode(
                    PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(16, 9))
                        .build()
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) {
            hideMediaController()
        } else {
            showMediaController()
        }
    }

    private fun setVideoMode() {
        if (isFullScreen) {
            //默认
            setVideoType(SCREEN_DEFULT)
            //            //隐藏视频加载效果
//            ll_loading.setVisibility(View.GONE);
        } else {
            //全屏
            setVideoType(SCREEN_FULL)
        }
    }

    private fun setVideoType(videoType: Int) {
        when (videoType) {
            SCREEN_FULL -> {
                isFullScreen = true
                enterFullScreen()
                applyVideoSize()
                //按钮状态
                btnVideoSwitchScreen!!.setImageResource(R.drawable.btn_video_switch_screen_default_selector)
            }

            SCREEN_DEFULT -> {
                isFullScreen = false
                exitFullScreen()
                applyVideoSize()
                btnVideoSwitchScreen!!.setImageResource(R.drawable.btn_video_switch_screen_full_selector)
            }
        }
    }

    /**
     * 根据当前屏幕方向和是否全屏重新设置视频显示尺寸。
     */
    private fun applyVideoSize() {
        if (fillScreen) {
            videoview!!.setVideoSize(screenWidth, screenHeight)
            return
        }

        //真实视频的宽和高
        val mVideoWidth = videoWidth
        val mVideoHeight = videoHeight
        if (mVideoWidth <= 0 || mVideoHeight <= 0) {
            // 视频尺寸未知时，全屏先铺满
            if (isFullScreen) {
                videoview!!.setVideoSize(screenWidth, screenHeight)
            }
            return
        }

        //按原始宽高比缩放到当前屏幕内，避免全屏时画面被拉伸
        var width = screenWidth
        var height = screenHeight
        if (mVideoWidth * height < width * mVideoHeight) {
            width = height * mVideoWidth / mVideoHeight
        } else if (mVideoWidth * height > width * mVideoHeight) {
            height = width * mVideoHeight / mVideoWidth
        }
        videoview!!.setVideoSize(width, height)
    }

    /**
     * 进入全屏：切换到横屏并隐藏系统栏。
     */
    private fun enterFullScreen() {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
    }

    /**
     * 退出全屏：恢复竖屏和系统栏。
     */
    private fun exitFullScreen() {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // 旋转完成后刷新屏幕尺寸，并按新方向重新设置视频大小
        val outMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(outMetrics)
        screenWidth = outMetrics.widthPixels
        screenHeight = outMetrics.heightPixels
        applyVideoSize()
    }


    /**
     * 视频拖动监听的回调
     */
    private inner class videoOnSeekBarChangeListener : OnSeekBarChangeListener {
        /**
         * 当SeekBar 改变的时候回调这个方法
         *
         * @param seekBar
         * @param progress
         * @param fromUser 自动false,用户操作true
         */
        override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
            if (fromUser) { //只响应用户操作
                videoview!!.seekTo(progress)
            }
        }

        override fun onStartTrackingTouch(seekBar: SeekBar) {
            handler.removeMessages(HIDE_MEDIACONTROLL)
        }

        override fun onStopTrackingTouch(seekBar: SeekBar) {
            handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
        }
    }

    /**
     * 音量拖动监听的回调
     */
    private inner class volumeOnSeekBarChangeListener : OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
            if (fromUser) {
                updateProgress(progress)
            }
        }

        override fun onStartTrackingTouch(seekBar: SeekBar) {
            handler.removeMessages(HIDE_MEDIACONTROLL)
        }

        override fun onStopTrackingTouch(seekBar: SeekBar) {
            handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
        }
    }

    private fun updateProgress(progress: Int) {
        am!!.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
        currentVolume = progress
        seekbarVoice!!.progress = progress
        isMute = if (progress > 0) {
            false
        } else {
            true
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        super.onTouchEvent(event)
        //3.把事件传入手势识别器
        detector!!.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                //1.记录当前音量，滑动的起始位置，得到总距离，移除消息
                mVol = am!!.getStreamVolume(AudioManager.STREAM_MUSIC)
                rangTouch = min(screenHeight.toDouble(), screenWidth.toDouble()).toInt()
                startY = event.y
                startX = event.x
                handler.removeMessages(HIDE_MEDIACONTROLL)
            }

            MotionEvent.ACTION_MOVE -> {
                //2.记录endY，计算偏移量，计算改变声音，最终音量，修改声音
                val endY = event.y
                val distanceY = startY - endY

                //滑动的距离：总距离 = 改变声音 ： 最大音量
                //改变声音 = (滑动的距离/总距离)*最大音量
//                float delta = (distanceY / rangTouch) * maxVolume;

                //区分左边屏幕和右边屏幕
                if (startX < screenWidth / 2) {
                    //左边屏幕-->调节亮度
                    val FLING_MIN_DISTANCE = 0.5
                    val FLING_MIN_VELOCITY = 0.5
                    if (startY - endY > FLING_MIN_DISTANCE && abs(distanceY.toDouble()) > FLING_MIN_VELOCITY) {
                        setBrightness(20f)
                    }
                    if (startY - endY < FLING_MIN_DISTANCE
                        && abs(distanceY.toDouble()) > FLING_MIN_VELOCITY
                    ) {
                        setBrightness(-20f)
                    }
                } else {
                    //右边屏幕-->调节声音
                    //滑动总距离：总距离 = 改变声音：最大音量
                    //改变声音 = (滑动总距离/总距离)*最大音量
                    val delta = (distanceY / rangTouch) * maxVolume

                    //最终的音量 = 原来的音量 + 改变的音量
                    val volume = min(max((mVol + delta).toDouble(), 0.0), maxVolume.toDouble())
                        .toInt()
                    if (delta != 0f) {
                        updateProgress(volume)
                    }
                    //重新赋值
//                    startY = event.getY();
                }
            }

            MotionEvent.ACTION_UP -> handler.sendEmptyMessageDelayed(HIDE_MEDIACONTROLL, 5000)
        }
        //        return super.onTouchEvent(event);
        return true
    }

    /**
     * 设置屏幕亮度 lp = 0 全暗 ，lp= -1,根据系统设置， lp = 1; 最亮
     *
     * @param brightness
     */
    private fun setBrightness(brightness: Float) {
        val lp = window.attributes
        //        if (lp.screenBrightness <= 0.1) {
//            return;
//        }
        lp.screenBrightness = lp.screenBrightness + brightness / 255.0f
        if (lp.screenBrightness > 1) {
            lp.screenBrightness = 1f
            vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            val pattern = longArrayOf(10, 200) //OFF/ON/OFF/ON...
            vibrator!!.vibrate(pattern, -1)
        } else if (lp.screenBrightness < 0.2) {
            lp.screenBrightness = 0.2.toFloat()
            vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
            val pattern = longArrayOf(10, 200) //OFF/ON/OFF/ON...
            vibrator!!.vibrate(pattern, -1)
        }
        window.attributes = lp
    }

    private inner class MyOnInfoListener : MediaPlayer.OnInfoListener {
        override fun onInfo(mp: MediaPlayer, what: Int, extra: Int): Boolean {
            when (what) {
                MediaPlayer.MEDIA_INFO_BUFFERING_START -> ll_buffer!!.visibility = View.VISIBLE
                MediaPlayer.MEDIA_INFO_BUFFERING_END -> ll_buffer!!.visibility = View.GONE
            }
            return true
        }
    }

    companion object {
        /**
         * 显示网络速度
         */
        private const val SHOW_NET_SPEED = 3

        /**
         * 常量-->字幕刷新
         */
        private const val SHOW_SUBTITLE = 4

        /**
         * 常量-->视频进度更新
         */
        private const val PROGRESS = 1

        /**
         * 常量-->隐藏控制面板
         */
        private const val HIDE_MEDIACONTROLL = 2

        /**
         * 默认
         */
        private const val SCREEN_DEFULT = 1

        /**
         * 全屏
         */
        private const val SCREEN_FULL = 2
    }
}
