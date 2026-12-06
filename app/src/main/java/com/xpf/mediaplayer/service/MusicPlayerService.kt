package com.xpf.mediaplayer.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import android.os.RemoteException
import android.provider.MediaStore
import android.widget.Toast
import androidx.annotation.Nullable
import com.xpf.mediaplayer.IMusicPlayerService
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.AudioPlayerActivity
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.CacheUtils
import com.xpf.mediaplayer.utils.HistoryManager
import com.xpf.mediaplayer.utils.LogUtil
import org.greenrobot.eventbus.EventBus
import java.io.IOException
import java.util.ArrayList

/**
 * Created by Vance on 2016/10/9.
 * Function:播放音乐的服务,里面封装音乐的逻辑
 */
class MusicPlayerService : Service() {

    private val stub: IMusicPlayerService.Stub = object : IMusicPlayerService.Stub() {
        @Throws(RemoteException::class)
        override fun basicTypes(
            anInt: Int,
            aLong: Long,
            aBoolean: Boolean,
            aFloat: Float,
            aDouble: Double,
            aString: String?
        ) {
        }

        @Throws(RemoteException::class)
        override fun openAudio(position: Int) {
            this@MusicPlayerService.openAudio(position)
        }

        @Throws(RemoteException::class)
        override fun start() {
            this@MusicPlayerService.start()
        }

        @Throws(RemoteException::class)
        override fun pause() {
            this@MusicPlayerService.pause()
        }

        @Throws(RemoteException::class)
        override fun next() {
            this@MusicPlayerService.next()
        }

        @Throws(RemoteException::class)
        override fun pre() {
            this@MusicPlayerService.pre()
        }

        @Throws(RemoteException::class)
        override fun getPlaymode(): Int {
            return this@MusicPlayerService.getPlayMode()
        }

        @Throws(RemoteException::class)
        override fun setPlaymode(playmode: Int) {
            this@MusicPlayerService.setPlayMode(playmode)
        }

        @Throws(RemoteException::class)
        override fun getCurrentPosition(): Int {
            return this@MusicPlayerService.getCurrentPosition()
        }

        @Throws(RemoteException::class)
        override fun getDuration(): Int {
            return this@MusicPlayerService.getDuration()
        }

        @Throws(RemoteException::class)
        override fun getName(): String {
            return this@MusicPlayerService.getName()
        }

        @Throws(RemoteException::class)
        override fun getArtist(): String {
            return this@MusicPlayerService.getArtist()
        }

        @Throws(RemoteException::class)
        override fun seekTo(seekto: Int) {
            this@MusicPlayerService.seekTo(seekto)
        }

        @Throws(RemoteException::class)
        override fun isPlaying(): Boolean {
            return this@MusicPlayerService.isPlaying()
        }

        @Throws(RemoteException::class)
        override fun notifyChange(action: String?) {
            this@MusicPlayerService.notifyChange(action ?: "")
        }

        @Throws(RemoteException::class)
        override fun getAudioPath(): String {
            return this@MusicPlayerService.getAudioPath()
        }

        @Throws(RemoteException::class)
        override fun getAudioSessionId(): Int {
            return this@MusicPlayerService.getAudioSessionId()
        }
    }

    private var mediaItems: ArrayList<MediaItem>? = null

    /**
     * 这个音频的信息
     */
    private var mediaItem: MediaItem? = null

    /**
     * 当前播放列表中的位置
     */
    private var position = 0

    private var mediaPlayer: MediaPlayer? = null

    private var manager: NotificationManager? = null

    /**
     * 播放模式
     */
    private var mPlayMode = REPEAT_NORMAL //默认为正常播放模式

    /**
     * 播放上一个
     */
    private fun pre() {
        setPrePosition()
        openPreByPosition()
    }

    private fun openPreByPosition() {
        when (getPlayMode()) {
            REPEAT_NORMAL -> {
                if (position >= 0) {
                    //正常范围
                    openAudio(position)
                } else {
                    //越界
                    position = 0
                }
            }
            REPEAT_SINGLE -> openAudio(position)
            REPEAT_ALL -> openAudio(position)
            else -> {
                if (position >= 0) {
                    //正常范围
                    openAudio(position)
                } else {
                    //越界
                    position = 0
                }
            }
        }
    }

    private fun setPrePosition() {
        when (getPlayMode()) {
            REPEAT_NORMAL -> position--
            REPEAT_SINGLE -> {
                position--
                if (position < 0) {
                    position = itemCount() - 1
                }
            }
            REPEAT_ALL -> {
                position--
                if (position < 0) {
                    position = itemCount() - 1
                }
            }
            else -> position--
        }
    }

    private fun itemCount(): Int = mediaItems?.size ?: 0

    /**
     * 根据不同的播放模式播放下一个
     */
    private fun next() {
        //设置播放的位置
        setNextPosition()
        //根据位置播放对应的音频
        openNextByPosition()
    }

    private fun openNextByPosition() {
        when (getPlayMode()) {
            REPEAT_NORMAL -> {
                if (position < itemCount()) {
                    //正常范围
                    openAudio(position)
                } else {
                    //越界
                    position = itemCount() - 1
                }
            }
            REPEAT_SINGLE -> openAudio(position)
            REPEAT_ALL -> openAudio(position)
            else -> {
                if (position < itemCount()) {
                    //正常范围
                    openAudio(position)
                } else {
                    //越界
                    position = itemCount() - 1
                }
            }
        }
    }

    private fun setNextPosition() {
        when (getPlayMode()) {
            REPEAT_NORMAL -> position++
            REPEAT_SINGLE -> {
                position++
                if (position > itemCount() - 1) {
                    position = 0
                }
            }
            REPEAT_ALL -> {
                position++
                if (position > itemCount() - 1) {
                    position = 0
                }
            }
            else -> position++
        }
    }

    /**
     * 音频的拖动
     */
    private fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
    }

    /**
     * 得到当前的播放进度
     */
    private fun getCurrentPosition(): Int {
        return mediaPlayer?.currentPosition ?: 0
    }

    /**
     * 得到音频的总时长
     */
    private fun getDuration(): Int {
        return mediaPlayer?.duration ?: 0
    }

    /**
     * 获取歌曲的名
     */
    private fun getName(): String {
        return mediaItem?.name ?: "未知歌曲"
    }

    /**
     * 是否在播放中
     */
    private fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying ?: false
    }

    /**
     * 音频播放的绝对路径
     */
    private fun getAudioPath(): String {
        return mediaItem?.data ?: ""
    }

    private fun getAudioSessionId(): Int {
        return mediaPlayer?.audioSessionId ?: 0
    }

    private fun getArtist(): String {
        return mediaItem?.artist ?: ""
    }

    private fun getPlayMode(): Int {
        return mPlayMode
    }

    /**
     * 设置播放模式
     */
    private fun setPlayMode(playMode: Int) {
        this.mPlayMode = playMode
        //保存模式
        CacheUtils.savePlaymode(this, "playMode", playMode)
    }

    private fun pause() {
        mediaPlayer?.pause()
        //隐藏通知栏
        manager?.cancel(1)
    }

    /**
     * 播放音乐
     */
    private fun start() {
        mediaPlayer?.start()
        //弹出通知栏
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        //延期的意图
        val intent = Intent(this, AudioPlayerActivity::class.java)
        intent.putExtra("notification", true) //从状态栏进入音乐播放页面的
        val pending = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(this)
            .setSmallIcon(R.drawable.notification_music_playing)
            .setContentTitle("321影音")
            .setContentText("正在播放:" + getName())
            .setContentIntent(pending)
            .build()
        notification.flags = Notification.FLAG_ONGOING_EVENT //点击的时候，不会消失
        manager?.notify(1, notification)
    }

    private fun openAudio(position: Int) {
        this.position = position
        val items = mediaItems
        if (items != null && items.size > 0) {
            val item = items[position]
            mediaItem = item
            HistoryManager.record(this, item)

            //释放MediaPlayer
            mediaPlayer?.let {
                it.reset()
                it.release()
            }
            mediaPlayer = null

            try {
                // 创建MediaPlayer,重新设置监听,重新准备
                val player = MediaPlayer()
                mediaPlayer = player
                player.setOnPreparedListener(MyOnPreparedListener())
                player.setOnCompletionListener(MyOnCompletionListener())
                player.setOnErrorListener(MyOnErrorListener())
                // 设置播放地址
                player.setDataSource(item.data)
                player.prepareAsync() //准备

                if (mPlayMode == REPEAT_SINGLE) {
                    player.isLooping = true
                } else {
                    player.isLooping = false
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        } else {
            Toast.makeText(this@MusicPlayerService, "音频还没有加载完成", Toast.LENGTH_SHORT).show()
        }
    }

    inner class MyOnCompletionListener : MediaPlayer.OnCompletionListener {
        override fun onCompletion(mp: MediaPlayer?) {
            //播放完成的时候播放下一个
//            next();
            autonext()
        }
    }

    inner class MyOnErrorListener : MediaPlayer.OnErrorListener {
        override fun onError(mp: MediaPlayer?, what: Int, extra: Int): Boolean {
            next()
            return true
        }
    }

    inner class MyOnPreparedListener : MediaPlayer.OnPreparedListener {
        override fun onPrepared(mp: MediaPlayer?) {
            // 开始播放
            start()
            // 发送事件
            EventBus.getDefault().post(mediaItem)
        }
    }

    /**
     * 根据不同的动作发广播
     */
    private fun notifyChange(action: String) {
        val intent = Intent()
        intent.action = action
        sendBroadcast(intent)
    }

    /**
     * 自动播放下一首
     */
    private fun autonext() {
        // 设置播放的位置
        setNextAutoPosition()
        // 根据位置播放对应的音频
        openNextByPosition()
    }

    private fun setNextAutoPosition() {
        when (getPlayMode()) {
            REPEAT_NORMAL -> position++
            REPEAT_SINGLE -> {
            }
            REPEAT_ALL -> {
                position++
                if (position > itemCount() - 1) {
                    position = 0
                }
            }
            else -> position++
        }
    }

    override fun onCreate() {
        super.onCreate()
        mPlayMode = CacheUtils.getPlaymode(this, "playMode")
        LogUtil.e(this.toString() + "------------")
        getData()
    }

    /**
     * 是否加载数据完成
     */
    fun isLoadDataComplete(): Boolean {
        return loadDataComplete
    }

    private var loadDataComplete = false

    private fun getData() {
        Thread {
            loadDataComplete = false
            val items = ArrayList<MediaItem>()
            mediaItems = items

            val resolver = contentResolver
            val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            val objs = arrayOf(
                MediaStore.Audio.Media.DISPLAY_NAME, //在sdcard时候的名称
                MediaStore.Audio.Media.DURATION, //视频的时长，毫秒
                MediaStore.Audio.Media.SIZE, //文件大小，单位字节
                MediaStore.Audio.Media.ARTIST, //演唱者
                MediaStore.Audio.Media.DATA //在sdcard上路径
            )
            val cursor = resolver.query(uri, objs, null, null, null)
            if (cursor != null) {

                //循环
                while (cursor.moveToNext()) {

                    //创建了一个视频信息类
                    val item = MediaItem()
                    item.name = cursor.getString(0)
                    item.duration = cursor.getLong(1)
                    item.size = cursor.getLong(2)
                    item.artist = cursor.getString(3)
                    item.data = cursor.getString(4)

                    //添加到集合中
                    items.add(item)
                }

                cursor.close() //关闭
            }

            loadDataComplete = true
            //发消息
            //handler.sendEmptyMessage(0);
        }.start()
    }

    //千万不能忘记
    @Nullable
    override fun onBind(intent: Intent?): IBinder? {
        LogUtil.e("onBind")
        return stub
    }

    override fun onUnbind(intent: Intent?): Boolean {
        LogUtil.e("onUnbind")
        return super.onUnbind(intent)
    }

    companion object {
        /**
         * 当播放音乐成功的时候动作
         */
        const val OPEN_AUDIO = "com.xpf.mediapalyer.OPEN_AUDIO"

        /**
         * 顺序播放
         */
        const val REPEAT_NORMAL = 0

        /**
         * 单曲循环
         */
        const val REPEAT_SINGLE = 1

        /**
         * 全部循环
         */
        const val REPEAT_ALL = 3
    }
}
