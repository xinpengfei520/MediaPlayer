package com.xpf.mediaplayer.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.os.LocaleListCompat
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.utils.PlayerBackgroundManager
import com.xpf.mediaplayer.utils.ThemeManager
import com.xpf.mediaplayer.widget.AppPopup

/**
 * 设置页：播放页背景、语言、收藏、网络串流、隐私政策与关于。
 */
class SettingsActivity : AppCompatActivity() {

    private var gridView: GridView? = null
    private var adapter: BackgroundAdapter? = null
    private var languageRow: TextView? = null
    private var themeRow: TextView? = null

    private data class LanguageOption(val tag: String?, val label: String)

    private fun languageOptions(): List<LanguageOption> = listOf(
        LanguageOption(null, getString(R.string.language_system)),
        LanguageOption("zh-CN", "简体中文"),
        LanguageOption("en", "English"),
        LanguageOption("ja", "日本語"),
        LanguageOption("ko", "한국어"),
        LanguageOption("zh-HK", "繁體中文（香港）"),
        LanguageOption("zh-TW", "繁體中文（台灣）")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.title_settings)
        toolbar.setNavigationOnClickListener { finish() }

        gridView = findViewById(R.id.grid_background)
        adapter = BackgroundAdapter()
        gridView?.adapter = adapter
        gridView?.setOnItemClickListener { _, _, position, _ ->
            PlayerBackgroundManager.setIndex(this, position)
            adapter?.notifyDataSetChanged()
            Toast.makeText(
                this,
                getString(R.string.settings_background_changed, getString(PlayerBackgroundManager.options[position].nameRes)),
                Toast.LENGTH_SHORT
            ).show()
        }

        themeRow = findViewById(R.id.tv_theme)
        refreshThemeRow()
        themeRow?.setOnClickListener { showThemeDialog() }

        languageRow = findViewById(R.id.tv_language)
        refreshLanguageRow()
        languageRow?.setOnClickListener { showLanguageDialog() }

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

    private data class ThemeOption(val mode: String, val labelRes: Int)

    private fun themeOptions(): List<ThemeOption> = listOf(
        ThemeOption(ThemeManager.MODE_SYSTEM, R.string.theme_system),
        ThemeOption(ThemeManager.MODE_LIGHT, R.string.theme_light),
        ThemeOption(ThemeManager.MODE_DARK, R.string.theme_dark)
    )

    private fun refreshThemeRow() {
        val mode = ThemeManager.getMode(this)
        val labelRes = themeOptions().firstOrNull { it.mode == mode }?.labelRes
            ?: R.string.theme_system
        themeRow?.text = getString(R.string.settings_theme_current, getString(labelRes))
    }

    private fun showThemeDialog() {
        val options = themeOptions()
        val checked = options.indexOfFirst { it.mode == ThemeManager.getMode(this) }
        AppPopup.menu(
            this,
            getString(R.string.settings_theme),
            options.map { getString(it.labelRes) },
            checked
        ) { which ->
            ThemeManager.setMode(this, options[which].mode)
            ThemeManager.apply(this)
        }
    }

    private fun showLanguageDialog() {
        val options = languageOptions()
        val currentTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val checked = options.indexOfFirst { option ->
            if (option.tag == null) {
                AppCompatDelegate.getApplicationLocales().isEmpty
            } else {
                option.tag.equals(currentTag, ignoreCase = true)
            }
        }
        AppPopup.menu(
            this,
            getString(R.string.settings_language),
            options.map { it.label },
            checked
        ) { which ->
            AppCompatDelegate.setApplicationLocales(
                options[which].tag?.let { LocaleListCompat.forLanguageTags(it) }
                    ?: LocaleListCompat.getEmptyLocaleList()
            )
        }
    }

    private fun refreshLanguageRow() {
        val locales = AppCompatDelegate.getApplicationLocales()
        val current = if (locales.isEmpty) {
            getString(R.string.language_system)
        } else {
            val tag = locales.toLanguageTags()
            languageOptions().firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.label
                ?: locales.get(0)?.displayName
                ?: getString(R.string.language_system)
        }
        languageRow?.text = getString(R.string.settings_language_current, current)
    }

    private fun showAboutDialog() {
        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            ""
        }
        AppPopup.confirm(
            this,
            getString(R.string.settings_about),
            getString(R.string.settings_about_message, version),
            positive = getString(R.string.common_known),
            negative = null,
            onPositive = {}
        )
    }

    private fun showNetworkStreamDialog() {
        AppPopup.input(
            this,
            getString(R.string.settings_network_stream),
            getString(R.string.settings_network_hint),
            positive = getString(R.string.common_play),
            onPositive = { value ->
                var url = value.trim()
                if (url.isEmpty()) {
                    Toast.makeText(this, getString(R.string.settings_network_empty), Toast.LENGTH_SHORT).show()
                    return@input
                }
                if (!url.startsWith("http") && !url.startsWith("rtsp")) {
                    url = "https://$url"
                }
                startPlayer(url)
            }
        )
    }

    private fun startPlayer(url: String) {
        val intent = Intent(this, SystemPlayerActivity::class.java)
        intent.data = Uri.parse(url)
        startActivity(intent)
    }

    private fun showPrivacyDialog() {
        AppPopup.confirm(
            this,
            getString(R.string.privacy_title),
            getString(R.string.privacy_message_settings),
            positive = getString(R.string.common_known),
            negative = null,
            onPositive = {}
        )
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
            holder.name.text = getString(option.nameRes)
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
