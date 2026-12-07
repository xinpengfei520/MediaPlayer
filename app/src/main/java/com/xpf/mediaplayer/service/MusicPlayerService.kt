package com.xpf.mediaplayer.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.RemoteException
import android.provider.MediaStore
import androidx.annotation.Nullable
import androidx.core.content.ContextCompat
import com.xpf.mediaplayer.IMusicPlayerService
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.AudioPlayerActivity
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.AudioResumeManager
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
        override fun openAudioByPath(path: String?) {
            if (!path.isNullOrEmpty()) {
                this@MusicPlayerService.openAudioByPath(path)
            }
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
        override fun stop() {
            this@MusicPlayerService.stopPlayback()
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

        @Throws(RemoteException::class)
        override fun getQueueNames(): Array<String> {
            return mediaItems?.map { it.name ?: "" }?.toTypedArray() ?: emptyArray()
        }

        @Throws(RemoteException::class)
        override fun getQueueArtists(): Array<String> {
            return mediaItems?.map { it.artist ?: "" }?.toTypedArray() ?: emptyArray()
        }

        @Throws(RemoteException::class)
        override fun getQueueDurations(): LongArray {
            return mediaItems?.map { it.duration }?.toLongArray() ?: LongArray(0)
        }

        @Throws(RemoteException::class)
        override fun getQueuePosition(): Int {
            return position
        }

        @Throws(RemoteException::class)
        override fun setPlaybackSpeed(speed: Float) {
            this@MusicPlayerService.setPlaybackSpeed(speed)
        }

        @Throws(RemoteException::class)
        override fun getPlaybackSpeed(): Float {
            return playbackSpeed
        }

        @Throws(RemoteException::class)
        override fun moveQueueItem(from: Int, to: Int) {
            this@MusicPlayerService.moveQueueItem(from, to)
        }

        @Throws(RemoteException::class)
        override fun setSleepTimer(minutes: Int) {
            this@MusicPlayerService.setSleepTimer(minutes)
        }

        @Throws(RemoteException::class)
        override fun getEqualizerBandCount(): Int = eqBandCount

        @Throws(RemoteException::class)
        override fun getEqualizerBandLevel(band: Int): Int {
            return try {
                equalizer?.getBandLevel(band.toShort())?.toInt() ?: 0
            } catch (e: Exception) {
                0
            }
        }

        @Throws(RemoteException::class)
        override fun getEqualizerBandFrequency(band: Int): Int {
            return try {
                equalizer?.getCenterFreq(band.toShort()) ?: 0
            } catch (e: Exception) {
                0
            }
        }

        @Throws(RemoteException::class)
        override fun getEqualizerBandLevelRange(): IntArray {
            return intArrayOf(eqLevelRange[0].toInt(), eqLevelRange[1].toInt())
        }

        @Throws(RemoteException::class)
        override fun setEqualizerBandLevel(band: Int, level: Int) {
            this@MusicPlayerService.setEqualizerBandLevel(band, level)
        }

        @Throws(RemoteException::class)
        override fun setEqualizerPreset(preset: Int) {
            this@MusicPlayerService.setEqualizerPreset(preset)
        }

        @Throws(RemoteException::class)
        override fun getEqualizerPreset(): Int = eqPreset

        @Throws(RemoteException::class)
        override fun getEqualizerPresetNames(): Array<String> {
            return this@MusicPlayerService.getEqualizerPresetNames()
        }

        @Throws(RemoteException::class)
        override fun setEqualizerEnabled(enabled: Boolean) {
            this@MusicPlayerService.setEqualizerEnabled(enabled)
        }

        @Throws(RemoteException::class)
        override fun isEqualizerEnabled(): Boolean = eqEnabled

        @Throws(RemoteException::class)
        override fun resetEqualizer() {
            this@MusicPlayerService.resetEqualizer()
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

    private var mediaSession: MediaSession? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var resumeOnFocusGain = false
    private var pendingPosition = -1
    private var pendingPath: String? = null
    private var isLoading = false
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * 播放模式
     */
    private var mPlayMode = REPEAT_NORMAL //默认为正常播放模式

    private var playbackSpeed = 1.0f
    private var sleepRunnable: Runnable? = null

    private val effectPrefs by lazy {
        getSharedPreferences("audio_effects", MODE_PRIVATE)
    }
    private val statePrefs by lazy {
        getSharedPreferences("playback_state", MODE_PRIVATE)
    }
    private var equalizer: Equalizer? = null
    private var eqEnabled = true
    private var eqPreset = -1
    private var eqBandCount = 0
    private var eqLevelRange = shortArrayOf(-1500, 1500)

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
        return mediaItem?.name ?: getString(R.string.audio_unknown_song)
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

    private fun setPlaybackSpeed(speed: Float) {
        playbackSpeed = speed.coerceIn(0.5f, 2.0f)
        statePrefs.edit().putFloat(KEY_SPEED, playbackSpeed).apply()
        if (isPlaying()) {
            applyPlaybackSpeed()
        }
    }

    private fun applyPlaybackSpeed() {
        val player = mediaPlayer ?: return
        try {
            val params = player.playbackParams
            params.speed = playbackSpeed
            player.playbackParams = params
        } catch (e: Exception) {
            // PlaybackParams 需要播放器已初始化，失败时忽略，下次 start 会重试
            e.printStackTrace()
        }
    }

    private fun moveQueueItem(from: Int, to: Int) {
        val items = mediaItems ?: return
        if (from !in items.indices || to !in items.indices || from == to) return
        val current = mediaItem
        val moved = items.removeAt(from)
        items.add(to, moved)
        val newPosition = items.indexOfFirst { it.data == current?.data }
        position = if (newPosition >= 0) newPosition else 0
        saveQueueOrder(items)
    }

    private fun saveQueueOrder(items: List<MediaItem>) {
        val order = items.mapNotNull { it.data }.joinToString("\n")
        statePrefs.edit().putString(KEY_QUEUE_ORDER, order).apply()
    }

    private fun applySavedQueueOrder(items: ArrayList<MediaItem>) {
        val raw = statePrefs.getString(KEY_QUEUE_ORDER, null)
        if (raw.isNullOrEmpty()) return
        val order = raw.split('\n').filter { it.isNotEmpty() }
        if (order.isEmpty()) return

        val byPath = items.associateBy { it.data ?: "" }
        val reordered = ArrayList<MediaItem>(items.size)
        for (path in order) {
            byPath[path]?.let { reordered.add(it) }
        }
        for (item in items) {
            if (reordered.none { it === item }) {
                reordered.add(item)
            }
        }
        items.clear()
        items.addAll(reordered)
    }

    private fun saveResumePosition() {
        val player = mediaPlayer ?: return
        val path = mediaItem?.data ?: return
        val duration = player.duration
        if (duration <= 0) return
        val position = player.currentPosition
        if (position > 5000 && position < duration - 5000) {
            AudioResumeManager.save(this, path, position)
        } else if (position >= duration - 5000) {
            AudioResumeManager.clear(this, path)
        }
    }

    private fun setSleepTimer(minutes: Int) {
        sleepRunnable?.let { mainHandler.removeCallbacks(it) }
        sleepRunnable = null
        if (minutes <= 0) return
        val runnable = Runnable {
            sleepRunnable = null
            pause()
            sendBroadcast(Intent(SLEEP_TIMER).setPackage(packageName))
        }
        sleepRunnable = runnable
        mainHandler.postDelayed(runnable, minutes * 60_000L)
    }

    // ==================== 均衡器 ====================

    private fun setupEqualizer(sessionId: Int) {
        releaseEqualizer()
        if (sessionId == 0) return
        try {
            val eq = Equalizer(0, sessionId)
            equalizer = eq
            eqBandCount = eq.numberOfBands.toInt()
            eqLevelRange = eq.bandLevelRange
            eq.enabled = eqEnabled
            if (eqPreset in 0 until eq.numberOfPresets) {
                eq.usePreset(eqPreset.toShort())
            } else {
                val saved = loadEqLevels()
                for (i in 0 until eqBandCount) {
                    val level = saved.getOrNull(i) ?: 0
                    eq.setBandLevel(i.toShort(), level.toShort())
                }
            }
            saveEqLevels(eq)
        } catch (e: Exception) {
            e.printStackTrace()
            equalizer = null
            eqBandCount = 0
        }
    }

    private fun releaseEqualizer() {
        try {
            equalizer?.enabled = false
            equalizer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        equalizer = null
        eqBandCount = 0
    }

    private fun loadEqLevels(): List<Int> {
        val raw = effectPrefs.getString(KEY_EQ_LEVELS, null) ?: return emptyList()
        return raw.split(',').mapNotNull { it.toIntOrNull() }
    }

    private fun saveEqLevels(eq: Equalizer) {
        val levels = (0 until eq.numberOfBands.toInt()).map {
            eq.getBandLevel(it.toShort()).toInt()
        }
        effectPrefs.edit()
            .putString(KEY_EQ_LEVELS, levels.joinToString(","))
            .putInt(KEY_EQ_PRESET, eqPreset)
            .putBoolean(KEY_EQ_ENABLED, eqEnabled)
            .apply()
    }

    private fun setEqualizerBandLevel(band: Int, level: Int) {
        val eq = equalizer ?: return
        try {
            val range = eq.bandLevelRange
            val clamped = level.coerceIn(range[0].toInt(), range[1].toInt())
            eq.setBandLevel(band.toShort(), clamped.toShort())
            eqPreset = -1
            saveEqLevels(eq)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setEqualizerPreset(preset: Int) {
        val eq = equalizer
        if (eq == null || preset !in 0 until eq.numberOfPresets) return
        try {
            eq.usePreset(preset.toShort())
            eqPreset = preset
            saveEqLevels(eq)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getEqualizerPresetNames(): Array<String> {
        val eq = equalizer ?: return emptyArray()
        return try {
            (0 until eq.numberOfPresets)
                .map { eq.getPresetName(it.toShort()) ?: "" }
                .toTypedArray()
        } catch (e: Exception) {
            emptyArray()
        }
    }

    private fun setEqualizerEnabled(enabled: Boolean) {
        eqEnabled = enabled
        try {
            equalizer?.enabled = enabled
        } catch (e: Exception) {
            e.printStackTrace()
        }
        effectPrefs.edit().putBoolean(KEY_EQ_ENABLED, enabled).apply()
    }

    private fun resetEqualizer() {
        val eq = equalizer ?: return
        try {
            for (i in 0 until eq.numberOfBands.toInt()) {
                eq.setBandLevel(i.toShort(), 0)
            }
            eqPreset = -1
            saveEqLevels(eq)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun pause() {
        pauseMedia()
        abandonAudioFocus()
    }

    private fun pauseMedia() {
        saveResumePosition()
        mediaPlayer?.pause()
        updatePlaybackState()
        // 暂停后保留通知栏，方便直接继续播放
        manager?.notify(NOTIFICATION_ID, buildNotification(false))
    }

    /**
     * 播放音乐
     */
    private fun start() {
        if (!requestAudioFocus()) {
            return
        }
        mediaPlayer?.start()
        applyPlaybackSpeed()
        updatePlaybackState()
        // 以前台服务运行，保证后台播放不被回收，同时展示通知栏
        startForeground(NOTIFICATION_ID, buildNotification(true))
    }

    // ==================== MediaSession / 音频焦点 ====================

    private fun initMediaSession() {
        mediaSession = MediaSession(this, "MusicPlayerService").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    if (mediaItem != null) {
                        start()
                    }
                }

                override fun onPause() {
                    pause()
                }

                override fun onStop() {
                    stopPlayback()
                }

                override fun onSkipToNext() {
                    next()
                }

                override fun onSkipToPrevious() {
                    pre()
                }

                override fun onSeekTo(pos: Long) {
                    mediaPlayer?.seekTo(pos.toInt())
                    updatePlaybackState()
                }
            })
            isActive = true
        }
    }

    private fun updateMetadata() {
        val item = mediaItem ?: return
        mediaSession?.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, item.name)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, item.artist)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, getDuration().toLong())
                .build()
        )
    }

    private fun updatePlaybackState() {
        val state = when {
            isPlaying() -> PlaybackState.STATE_PLAYING
            mediaItem != null -> PlaybackState.STATE_PAUSED
            else -> PlaybackState.STATE_NONE
        }
        mediaSession?.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY
                            or PlaybackState.ACTION_PAUSE
                            or PlaybackState.ACTION_PLAY_PAUSE
                            or PlaybackState.ACTION_STOP
                            or PlaybackState.ACTION_SKIP_TO_NEXT
                            or PlaybackState.ACTION_SKIP_TO_PREVIOUS
                            or PlaybackState.ACTION_SEEK_TO
                )
                .setState(
                    state,
                    (mediaPlayer?.currentPosition ?: 0).toLong(),
                    if (isPlaying()) 1.0f else 0.0f
                )
                .build()
        )
    }

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeOnFocusGain = false
                pauseMedia()
            }

            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                resumeOnFocusGain = isPlaying()
                pauseMedia()
            }

            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                mediaPlayer?.setVolume(0.3f, 0.3f)
            }

            AudioManager.AUDIOFOCUS_GAIN -> {
                mediaPlayer?.setVolume(1f, 1f)
                if (resumeOnFocusGain) {
                    resumeOnFocusGain = false
                    start()
                }
            }
        }
    }

    private fun requestAudioFocus(): Boolean {
        val am = audioManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(audioFocusListener)
                .build()
                .also { focusRequest = it }
            am.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            am.requestAudioFocus(
                audioFocusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { am.abandonAudioFocusRequest(it) }
        } else {
            am.abandonAudioFocus(audioFocusListener)
        }
    }

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY && isPlaying()) {
                pause()
            }
        }
    }

    /**
     * 构建播放状态通知：歌曲名 + 播放/暂停 + 关闭
     */
    private fun buildNotification(playing: Boolean): Notification {
        val intent = Intent(this, AudioPlayerActivity::class.java)
        intent.putExtra("notification", true) //从状态栏进入音乐播放页面的
        intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = PendingIntent.getService(
            this, 1,
            Intent(this, MusicPlayerService::class.java).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, MusicPlayerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession?.setSessionActivity(pending)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }
        builder.setSmallIcon(R.drawable.notification_music_playing)
            .setContentTitle(getName())
            .setContentText((if (playing) getString(R.string.notification_playing) else getString(R.string.notification_paused)) + " · " + getArtist())
            .setContentIntent(pending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession?.sessionToken)
                    .setShowActionsInCompactView(0, 1)
            )
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(
                        this,
                        if (playing) android.R.drawable.ic_media_pause
                        else android.R.drawable.ic_media_play
                    ),
                    if (playing) getString(R.string.notification_pause) else getString(R.string.notification_play),
                    toggleIntent
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
                    getString(R.string.notification_close),
                    stopIntent
                ).build()
            )
        return builder.build()
    }

    /**
     * 停止播放、关闭通知并结束服务
     */
    private fun stopPlayback() {
        sleepRunnable?.let { mainHandler.removeCallbacks(it) }
        sleepRunnable = null
        saveResumePosition()
        releaseEqualizer()
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.reset()
            it.release()
        }
        mediaPlayer = null
        mediaItem = null
        position = 0
        mediaSession?.setMetadata(null)
        updatePlaybackState()
        abandonAudioFocus()
        manager?.cancel(NOTIFICATION_ID)
        stopForeground(true)
        stopSelf()
    }

    private fun openAudioByPath(path: String) {
        val items = mediaItems
        if (items == null || !loadDataComplete) {
            pendingPath = path
            getData()
            return
        }
        val index = items.indexOfFirst { it.data == path }
        if (index >= 0) {
            openAudio(index)
        }
    }

    private fun openAudio(position: Int) {
        // 切歌前保存上一首的播放进度
        if (this.position != position) {
            saveResumePosition()
        }
        this.position = position
        val items = mediaItems
        if (items != null && items.size > 0) {
            val item = items[position]
            mediaItem = item
            HistoryManager.record(this, item)

            //释放旧音效与MediaPlayer
            releaseEqualizer()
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
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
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
            // 权限可能还未授予或数据仍在加载，加载完成后自动播放
            pendingPosition = position
            getData()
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
            updateMetadata()
            // 续播：定位到上次播放的位置
            val player = mp
            val path = mediaItem?.data
            if (player != null && !path.isNullOrEmpty()) {
                val resume = AudioResumeManager.get(this@MusicPlayerService, path)
                if (resume > 5000 && resume < player.duration - 5000) {
                    player.seekTo(resume)
                }
            }
            // 开始播放
            start()
            // 绑定当前播放会话的均衡器
            setupEqualizer(mp?.audioSessionId ?: 0)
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
        eqEnabled = effectPrefs.getBoolean(KEY_EQ_ENABLED, true)
        eqPreset = effectPrefs.getInt(KEY_EQ_PRESET, -1)
        playbackSpeed = statePrefs.getFloat(KEY_SPEED, 1.0f).coerceIn(0.5f, 2.0f)
        manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createNotificationChannel()
        initMediaSession()
        ContextCompat.registerReceiver(
            this,
            noisyReceiver,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        LogUtil.e(this.toString() + "------------")
        getData()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = getString(R.string.notification_channel_desc)
            channel.setShowBadge(false)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> {
                if (isPlaying()) {
                    pause()
                } else if (mediaPlayer == null && mediaItem != null) {
                    // 播放器已被释放时重新准备当前歌曲
                    openAudio(position)
                } else {
                    start()
                }
            }
            ACTION_STOP -> stopPlayback()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        sleepRunnable?.let { mainHandler.removeCallbacks(it) }
        sleepRunnable = null
        saveResumePosition()
        releaseEqualizer()
        mediaPlayer?.let {
            it.reset()
            it.release()
        }
        mediaPlayer = null
        try {
            unregisterReceiver(noisyReceiver)
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
        mediaSession?.release()
        mediaSession = null
        abandonAudioFocus()
        manager?.cancel(NOTIFICATION_ID)
        stopForeground(true)
        super.onDestroy()
    }

    /**
     * 是否加载数据完成
     */
    fun isLoadDataComplete(): Boolean {
        return loadDataComplete
    }

    private var loadDataComplete = false

    private fun getData() {
        if (isLoading) {
            return
        }
        isLoading = true
        Thread {
            loadDataComplete = false
            val items = ArrayList<MediaItem>()
            mediaItems = items

            if (hasAudioPermission()) {
                val resolver = contentResolver
                val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                val objs = arrayOf(
                    MediaStore.Audio.Media.DISPLAY_NAME, //在sdcard时候的名称
                    MediaStore.Audio.Media.DURATION, //视频的时长，毫秒
                    MediaStore.Audio.Media.SIZE, //文件大小，单位字节
                    MediaStore.Audio.Media.ARTIST, //演唱者
                    MediaStore.Audio.Media.DATA, //在sdcard上路径
                    MediaStore.Audio.Media.ALBUM_ID //专辑封面
                )
                try {
                    val cursor = resolver.query(uri, objs, null, null, null)
                    if (cursor != null) {
                        //循环
                        while (cursor.moveToNext()) {
                            //创建了一个音频信息类
                            val item = MediaItem()
                            item.name = cursor.getString(0)
                            item.duration = cursor.getLong(1)
                            item.size = cursor.getLong(2)
                            item.artist = cursor.getString(3)
                            item.data = cursor.getString(4)
                            item.albumId = cursor.getLong(5)
                            //添加到集合中
                            items.add(item)
                        }
                        cursor.close() //关闭
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            applySavedQueueOrder(items)
            loadDataComplete = true
            isLoading = false

            // 加载完成后再补播用户之前点击的歌曲
            val pathToOpen = pendingPath
            pendingPath = null
            val pathIndex = if (pathToOpen != null) {
                items.indexOfFirst { it.data == pathToOpen }
            } else {
                -1
            }
            val pending = pendingPosition
            pendingPosition = -1
            when {
                pathIndex >= 0 -> mainHandler.post { openAudio(pathIndex) }
                pending >= 0 && items.isNotEmpty() -> mainHandler.post { openAudio(pending) }
            }
        }.start()
    }

    private fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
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
        private const val CHANNEL_ID = "music_playback"
        private const val NOTIFICATION_ID = 1
        private const val ACTION_TOGGLE = "com.xpf.mediaplayer.action.TOGGLE"
        private const val ACTION_STOP = "com.xpf.mediaplayer.action.STOP"

        /**
         * 当播放音乐成功的时候动作
         */
        const val OPEN_AUDIO = "com.xpf.mediapalyer.OPEN_AUDIO"
        const val SLEEP_TIMER = "com.xpf.mediaplayer.action.SLEEP_TIMER"

        private const val KEY_EQ_LEVELS = "eq_levels"
        private const val KEY_EQ_PRESET = "eq_preset"
        private const val KEY_EQ_ENABLED = "eq_enabled"
        private const val KEY_SPEED = "playback_speed"
        private const val KEY_QUEUE_ORDER = "queue_order"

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
