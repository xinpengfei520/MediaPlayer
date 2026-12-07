package com.xpf.mediaplayer.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.os.LocaleListCompat
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.utils.ThemeManager
import com.xpf.mediaplayer.widget.AppPopup

/**
 * 设置页：只保留各个设置项的入口。
 */
class SettingsActivity : AppCompatActivity() {

    private data class SettingsEntry(
        val iconRes: Int,
        val title: String,
        val onClick: () -> Unit
    )

    private data class LanguageOption(val tag: String?, val label: String)

    private data class ThemeOption(val mode: String, val labelRes: Int)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.title_settings)
        toolbar.setNavigationOnClickListener { finish() }

        val container = findViewById<LinearLayout>(R.id.settings_container)
        for (entry in settingsEntries()) {
            val row = LayoutInflater.from(this)
                .inflate(R.layout.item_settings_entry, container, false)
            row.findViewById<ImageView>(R.id.iv_entry_icon).setImageResource(entry.iconRes)
            row.findViewById<TextView>(R.id.tv_entry_title).text = entry.title
            row.findViewById<View>(R.id.rl_entry).setOnClickListener { entry.onClick() }
            container.addView(row)
        }
    }

    private fun settingsEntries(): List<SettingsEntry> = listOf(
        SettingsEntry(
            R.drawable.ic_settings_background,
            getString(R.string.settings_background)
        ) {
            startActivity(Intent(this, BackgroundActivity::class.java))
        },
        SettingsEntry(
            R.drawable.ic_settings_theme,
            getString(R.string.settings_theme_current, currentThemeLabel())
        ) {
            showThemeDialog()
        },
        SettingsEntry(
            R.drawable.ic_settings_language,
            getString(R.string.settings_language_current, currentLanguageLabel())
        ) {
            showLanguageDialog()
        },
        SettingsEntry(
            R.drawable.ic_settings_favorites,
            getString(R.string.settings_favorites)
        ) {
            startActivity(Intent(this, FavoritesActivity::class.java))
        },
        SettingsEntry(
            R.drawable.ic_settings_playlist,
            getString(R.string.playlist_title)
        ) {
            startActivity(Intent(this, PlaylistActivity::class.java))
        },
        SettingsEntry(
            R.drawable.ic_settings_stream,
            getString(R.string.settings_network_stream)
        ) {
            showNetworkStreamDialog()
        },
        SettingsEntry(
            R.drawable.ic_settings_privacy,
            getString(R.string.settings_privacy)
        ) {
            showPrivacyDialog()
        },
        SettingsEntry(
            R.drawable.ic_settings_about,
            getString(R.string.settings_about)
        ) {
            showAboutDialog()
        }
    )

    private fun languageOptions(): List<LanguageOption> = listOf(
        LanguageOption(null, getString(R.string.language_system)),
        LanguageOption("zh-CN", "简体中文"),
        LanguageOption("en", "English"),
        LanguageOption("ja", "日本語"),
        LanguageOption("ko", "한국어"),
        LanguageOption("zh-HK", "繁體中文（香港）"),
        LanguageOption("zh-TW", "繁體中文（台灣）")
    )

    private fun themeOptions(): List<ThemeOption> = listOf(
        ThemeOption(ThemeManager.MODE_SYSTEM, R.string.theme_system),
        ThemeOption(ThemeManager.MODE_LIGHT, R.string.theme_light),
        ThemeOption(ThemeManager.MODE_DARK, R.string.theme_dark)
    )

    private fun currentThemeLabel(): String {
        val mode = ThemeManager.getMode(this)
        val labelRes = themeOptions().firstOrNull { it.mode == mode }?.labelRes
            ?: R.string.theme_system
        return getString(labelRes)
    }

    private fun currentLanguageLabel(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        return if (locales.isEmpty) {
            getString(R.string.language_system)
        } else {
            val tag = locales.toLanguageTags()
            languageOptions().firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.label
                ?: locales.get(0)?.displayName
                ?: getString(R.string.language_system)
        }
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
}
