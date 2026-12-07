package com.xpf.mediaplayer.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.RemoteException
import android.view.KeyEvent
import android.view.View
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.xpf.mediaplayer.IMusicPlayerService
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.fragment.AudioFragment
import com.xpf.mediaplayer.fragment.BaseFragment
import com.xpf.mediaplayer.fragment.NetAudioFragment
import com.xpf.mediaplayer.fragment.NetVideoFragment
import com.xpf.mediaplayer.fragment.VideoFragment
import com.xpf.mediaplayer.service.MusicPlayerService
import com.xpf.mediaplayer.utils.ThemeManager
import com.xpf.mediaplayer.widget.AppPopup
import com.xsir.pgyerappupdate.library.PgyerApi

/**
 * Created by Vance on 2016/9/28.
 * Function:MainActivity
 */
class MainActivity : AppCompatActivity() {
    private var rg_main: RadioGroup? = null

    /**
     * 存放各个子 Fragment 页面的集合
     */
    private var fragments: ArrayList<BaseFragment>? = null

    /**
     * 列表中对应的 Fragment 的位置
     */
    private var position = 0

    /**
     * 上一个页面的 Fragment
     */
    private var context: Fragment? = null

    /**
     * 底部迷你播放器
     */
    private var miniPlayer: View? = null
    private var tvMiniName: TextView? = null
    private var tvMiniArtist: TextView? = null
    private var btnMiniPlay: ImageButton? = null
    private var btnMiniClose: ImageButton? = null

    private var service: IMusicPlayerService? = null
    private var isBound = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 沉浸式状态栏：内容延伸到系统栏下方，标题栏与底部导航栏分别处理 inset。
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = !ThemeManager.isNight(this@MainActivity)
        }

        // 标题栏的蓝色背景延伸到状态栏下方，内容仍保持在状态栏之下。
        val titleBar = findViewById<View>(R.id.title_bar)
        val titleBarBaseTop = titleBar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(titleBar) { view, insets ->
            val top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.updatePadding(top = titleBarBaseTop + top)
            insets
        }

        rg_main = findViewById<View>(R.id.rg_main) as RadioGroup
        val bottomBar = rg_main!!
        val bottomBarBaseBottom = bottomBar.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(bottomBar) { view, insets ->
            val bottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            view.updatePadding(bottom = bottomBarBaseBottom + bottom)
            insets
        }

        if (savedInstanceState != null) {
            position = savedInstanceState.getInt(KEY_TAB, 0).coerceIn(0, 3)
        }

        setupMiniPlayer()
        initFragment()

        /**
         * 设置 RadioGroup 状态改变的监听
         */
        rg_main!!.setOnCheckedChangeListener(MyOnCheckedChangeListener())
        rg_main!!.check(tabIdFor(position))

        checkPrivacyConsent()
        PgyerApi.checkUpdate(this)
    }

    internal inner class MyOnCheckedChangeListener : RadioGroup.OnCheckedChangeListener {
        override fun onCheckedChanged(group: RadioGroup, checkedId: Int) {
            when (checkedId) {
                R.id.rb_main_video -> position = 0
                R.id.rb_main_music -> position = 1
                R.id.rb_net_video -> position = 2
                R.id.rb_net_music -> position = 3
            }
            val toFragment = getFragment(position)
            switchFragment(toFragment)
        }
    }

    /**
     * 只显示目标 Fragment，隐藏容器内其他已恢复的 Fragment。
     */
    private fun switchFragment(toFragment: Fragment) {
        if (toFragment === context) return
        context = toFragment

        val transaction = supportFragmentManager.beginTransaction()

        // 隐藏所有其他 Fragment，避免 Activity 重建后多个页面叠加显示
        fragments?.forEach { fragment ->
            if (fragment !== toFragment && fragment.isAdded && !fragment.isHidden) {
                transaction.hide(fragment)
            }
        }

        // 兼容旧版本未打 tag 的 Fragment，升级后重建时清理掉
        supportFragmentManager.fragments.forEach { fragment ->
            if (fragment !== toFragment && fragment.tag == null && fragment.isAdded) {
                transaction.remove(fragment)
            }
        }

        if (!toFragment.isAdded) {
            transaction.add(R.id.fl_main_container, toFragment, fragmentTag(toFragment))
        } else {
            transaction.show(toFragment)
        }
        transaction.commit()


        /* Fragment fragment = getFragment(0);
        //1.得到FragmentManager
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        //2.开启事务
        FragmentTransaction transaction = supportFragmentManager.beginTransaction();

        //3.替换
        transaction.replace(R.id.fl_main_container,toFragment);

        //4.提交事务
        transaction.commit();*/
    }

    /**
     * 得到Fragment: 从集合中取出相应位置的fragment
     *
     * @param position
     * @return
     */
    private fun getFragment(position: Int): Fragment {
        return fragments!![position]
    }

    /**
     * 初始化Fragment
     */
    private fun initFragment() {
        fragments = ArrayList()
        fragments!!.add(getOrCreateFragment(TAG_VIDEO) { VideoFragment() })
        fragments!!.add(getOrCreateFragment(TAG_AUDIO) { AudioFragment() })
        fragments!!.add(getOrCreateFragment(TAG_NET_VIDEO) { NetVideoFragment() })
        fragments!!.add(getOrCreateFragment(TAG_NET_AUDIO) { NetAudioFragment() })
    }

    /**
     * Activity 重建时优先复用 FragmentManager 恢复的实例，避免重复添加。
     */
    private fun getOrCreateFragment(tag: String, create: () -> BaseFragment): BaseFragment {
        val existing = supportFragmentManager.findFragmentByTag(tag)
        return if (existing is BaseFragment) existing else create()
    }

    private fun fragmentTag(fragment: Fragment): String {
        return when (fragment) {
            is VideoFragment -> TAG_VIDEO
            is AudioFragment -> TAG_AUDIO
            is NetVideoFragment -> TAG_NET_VIDEO
            is NetAudioFragment -> TAG_NET_AUDIO
            else -> fragment.javaClass.name
        }
    }

    private fun tabIdFor(position: Int): Int {
        return when (position) {
            1 -> R.id.rb_main_music
            2 -> R.id.rb_net_video
            3 -> R.id.rb_net_music
            else -> R.id.rb_main_video
        }
    }

    private var isExit = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            val current = context
            if (current is BaseFragment && current.exitSelection()) {
                return true
            }
            if (0 != position) {
                //把主页选中
                position = 0
                rg_main!!.check(R.id.rb_main_video)
                return true
            } else if (!isExit) {
                isExit = true
                Toast.makeText(this@MainActivity, getString(R.string.exit_hint), Toast.LENGTH_SHORT).show()
                handler.postDelayed({ isExit = false }, 2000)

                return true
            }
        }

        return super.onKeyDown(keyCode, event)
    }

    private fun checkPrivacyConsent() {
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        if (prefs.getBoolean("privacy_agreed", false)) {
            return
        }
        AppPopup.confirm(
            this,
            getString(R.string.privacy_title),
            getString(R.string.privacy_message_main),
            positive = getString(R.string.privacy_agree),
            negative = getString(R.string.privacy_exit),
            cancelable = false,
            onPositive = {
                prefs.edit().putBoolean("privacy_agreed", true).apply()
            },
            onNegative = { finish() }
        )
    }

    // ==================== 底部迷你播放器 ====================

    private fun setupMiniPlayer() {
        miniPlayer = findViewById(R.id.rl_mini_player)
        tvMiniName = findViewById(R.id.tv_mini_name)
        tvMiniArtist = findViewById(R.id.tv_mini_artist)
        btnMiniPlay = findViewById(R.id.btn_mini_play)
        btnMiniClose = findViewById(R.id.btn_mini_close)

        // 点击整条播放器进入播放页，不重新打开歌曲
        miniPlayer?.setOnClickListener {
            startActivity(
                Intent(this, AudioPlayerActivity::class.java)
                    .putExtra("notification", true)
            )
        }

        btnMiniPlay?.setOnClickListener {
            val s = service ?: return@setOnClickListener
            try {
                if (s.isPlaying) {
                    s.pause()
                } else {
                    s.start()
                }
                updateMiniPlayer()
            } catch (e: RemoteException) {
                e.printStackTrace()
            }
        }

        btnMiniClose?.setOnClickListener {
            try {
                service?.stop()
            } catch (e: RemoteException) {
                e.printStackTrace()
            }
            miniPlayer?.visibility = View.GONE
        }
    }

    private val conn: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = IMusicPlayerService.Stub.asInterface(binder)
            handler.removeCallbacks(updateMiniPlayerRunnable)
            handler.post(updateMiniPlayerRunnable)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            miniPlayer?.visibility = View.GONE
        }
    }

    private val updateMiniPlayerRunnable = object : Runnable {
        override fun run() {
            updateMiniPlayer()
            if (isBound) {
                handler.postDelayed(this, 500)
            }
        }
    }

    private fun updateMiniPlayer() {
        val s = service ?: return
        try {
            val path = s.audioPath
            if (path.isNullOrEmpty()) {
                miniPlayer?.visibility = View.GONE
            } else {
                miniPlayer?.visibility = View.VISIBLE
                tvMiniName?.text = s.name
                val artist = s.artist
                tvMiniArtist?.text =
                    if (artist.isNullOrEmpty() || artist == "<unknown>") "" else artist
                btnMiniPlay?.setImageResource(
                    if (s.isPlaying) android.R.drawable.ic_media_pause
                    else android.R.drawable.ic_media_play
                )
            }
        } catch (e: RemoteException) {
            e.printStackTrace()
        }
    }

    override fun onBackPressed() {
        val current = context
        if (current is BaseFragment && current.exitSelection()) {
            return
        }
        super.onBackPressed()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_TAB, position)
        super.onSaveInstanceState(outState)
    }

    override fun onStart() {
        super.onStart()
        if (!isBound) {
            val intent = Intent(this, MusicPlayerService::class.java)
            isBound = bindService(intent, conn, Context.BIND_AUTO_CREATE)
            if (isBound) {
                handler.post(updateMiniPlayerRunnable)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(updateMiniPlayerRunnable)
        if (isBound) {
            unbindService(conn)
            isBound = false
        }
        service = null
    }

    companion object {
        private const val KEY_TAB = "selected_tab"
        private const val TAG_VIDEO = "tab_video"
        private const val TAG_AUDIO = "tab_audio"
        private const val TAG_NET_VIDEO = "tab_net_video"
        private const val TAG_NET_AUDIO = "tab_net_audio"
    }
}
