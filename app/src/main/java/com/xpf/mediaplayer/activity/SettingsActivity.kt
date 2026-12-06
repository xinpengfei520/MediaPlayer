package com.xpf.mediaplayer.activity

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.utils.PlayerBackgroundManager

/**
 * 设置页：目前提供播放页背景设置。
 */
class SettingsActivity : AppCompatActivity() {

    private var gridView: GridView? = null
    private var adapter: BackgroundAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "设置"
        toolbar.setNavigationOnClickListener { finish() }

        gridView = findViewById(R.id.grid_background)
        adapter = BackgroundAdapter()
        gridView?.adapter = adapter
        gridView?.setOnItemClickListener { _, _, position, _ ->
            PlayerBackgroundManager.setIndex(this, position)
            adapter?.notifyDataSetChanged()
            Toast.makeText(
                this,
                "已切换为「${PlayerBackgroundManager.options[position].name}」背景",
                Toast.LENGTH_SHORT
            ).show()
        }

        findViewById<TextView>(R.id.tv_favorites).setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
        }
        findViewById<TextView>(R.id.tv_network_stream).setOnClickListener {
            showNetworkStreamDialog()
        }
        findViewById<TextView>(R.id.tv_privacy).setOnClickListener {
            showPrivacyDialog()
        }
        findViewById<TextView>(R.id.tv_about).setOnClickListener {
            showAboutDialog()
        }
    }

    private fun showAboutDialog() {
        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            ""
        }
        AlertDialog.Builder(this)
            .setTitle("关于 321 影音")
            .setMessage("版本：$version\n\n本地音视频播放器，支持网络串流、播放历史、后台播放和自定义播放背景。")
            .setPositiveButton("知道了", null)
            .show()
    }

    private fun showNetworkStreamDialog() {
        val input = EditText(this).apply {
            hint = "输入 http / https / rtsp 地址"
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle("打开网络串流")
            .setView(input)
            .setNegativeButton("取消", null)
            .setPositiveButton("播放") { _, _ ->
                var url = input.text.toString().trim()
                if (url.isEmpty()) {
                    Toast.makeText(this, "请输入播放地址", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (!url.startsWith("http") && !url.startsWith("rtsp")) {
                    url = "https://$url"
                }
                startPlayer(url)
            }
            .show()
    }

    private fun startPlayer(url: String) {
        val intent = Intent(this, SystemPlayerActivity::class.java)
        intent.data = Uri.parse(url)
        startActivity(intent)
    }

    private fun showPrivacyDialog() {
        AlertDialog.Builder(this)
            .setTitle("隐私政策")
            .setMessage(
                "321影音仅在本机读取您的音视频媒体信息，用于展示播放列表；" +
                        "不会上传本地媒体文件。\n\n" +
                        "在线播放、语音识别、崩溃统计等功能会访问网络；" +
                        "相关第三方服务仅在对应功能使用时初始化。\n\n" +
                        "播放历史、背景设置、续播进度均保存在本机。"
            )
            .setPositiveButton("知道了", null)
            .show()
    }

    private inner class BackgroundAdapter : BaseAdapter() {
        override fun getCount(): Int = PlayerBackgroundManager.options.size

        override fun getItem(position: Int): Any? = null

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: View.inflate(this@SettingsActivity, R.layout.item_background, null)
                .also {
                    val holder = ViewHolder()
                    holder.preview = it.findViewById(R.id.iv_preview)
                    holder.check = it.findViewById(R.id.iv_check)
                    holder.name = it.findViewById(R.id.tv_name)
                    it.tag = holder
                }
            val holder = view.tag as ViewHolder
            val option = PlayerBackgroundManager.options[position]

            holder.preview.setImageResource(option.resId)
            holder.name.text = option.name
            holder.check.visibility =
                if (PlayerBackgroundManager.getIndex(this@SettingsActivity) == position) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            return view
        }
    }

    private class ViewHolder {
        lateinit var preview: ImageView
        lateinit var check: ImageView
        lateinit var name: TextView
    }
}
