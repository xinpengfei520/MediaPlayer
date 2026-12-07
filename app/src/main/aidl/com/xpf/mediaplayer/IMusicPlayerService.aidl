// IMusicPlayerService.aidl
package com.xpf.mediaplayer;

// Declare any non-default types here with import statements

interface IMusicPlayerService {

        /**
         * Demonstrates some basic types that you can use as parameters
         * and return values in AIDL.
         */
        void basicTypes(int anInt, long aLong, boolean aBoolean, float aFloat,
                double aDouble, String aString);

       /**
        * 根据位置播放对应的音频文件
        *
        * @param position
        */
       void openAudio(int position);

       /**
        * 根据路径播放对应的音频文件
        */
       void openAudioByPath(String path);

       /**
        * 播放音乐
        */
        void start();

       /**
        * 暂停音乐
        */
        void pause();

       /**
        * 停止播放并关闭通知栏
        */
        void stop();

        /**
        * 播放下一个
        */
        void next();

       /**
        * 播放上一个
        */
        void pre();

       /**
        * 得到播放模式
        *
        * @return
        */
        int getPlaymode();

       /**
        * 设置播放模式
        *
        * @param playmode
        */
        void setPlaymode(int playmode);

       /**
        * 得到当前的播放进度
        *
        * @return
        */
        int getCurrentPosition();

       /**
        * 得到音频总时长
        *
        * @return
        */
        int getDuration();

       /**
        * 得到歌曲名称
        *
        * @return
        */
        String getName();

       /**
        * 得到艺术家
        *
        * @return
        */
        String getArtist();

       /**
        * 音频的拖动
        *
        * @param position
        */
        void seekTo(int position);

       /**
        * 是否正在播放
        */
        boolean isPlaying();

       /**
        * 是否显示通知栏
        */
        void notifyChange(String action);

       /**
        * 得到歌曲播放的绝对路径
        */
        String getAudioPath();

        int getAudioSessionId();

       /**
        * 播放队列：名称
        */
       String[] getQueueNames();

       /**
        * 播放队列：艺术家
        */
       String[] getQueueArtists();

       /**
        * 播放队列：时长（毫秒）
        */
       long[] getQueueDurations();

       /**
        * 当前播放位置
        */
       int getQueuePosition();

       /**
        * 设置播放倍速（0.5x - 2.0x）
        */
       void setPlaybackSpeed(float speed);

       /**
        * 得到当前播放倍速
        */
       float getPlaybackSpeed();

       /**
        * 调整播放队列顺序
        */
       void moveQueueItem(int from, int to);

       /**
        * 设置睡眠定时，0 表示取消
        */
       void setSleepTimer(int minutes);

       /**
        * 均衡器
        */
       int getEqualizerBandCount();
       int getEqualizerBandLevel(int band);
       int getEqualizerBandFrequency(int band);
       int[] getEqualizerBandLevelRange();
       void setEqualizerBandLevel(int band, int level);
       void setEqualizerPreset(int preset);
       int getEqualizerPreset();
       String[] getEqualizerPresetNames();
       void setEqualizerEnabled(boolean enabled);
       boolean isEqualizerEnabled();
       void resetEqualizer();
}
