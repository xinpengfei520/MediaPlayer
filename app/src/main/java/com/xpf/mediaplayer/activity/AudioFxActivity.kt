package com.xpf.mediaplayer.activity

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.RemoteException
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import com.xpf.mediaplayer.IMusicPlayerService
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.service.MusicPlayerService
import java.util.Locale

/**
 * 均衡器页面：绑定正在播放的音乐服务，调节各频段增益。
 */
class AudioFxActivity : AppCompatActivity() {

    private var service: IMusicPlayerService? = null
    private var isBound = false

    private var swEq: SwitchCompat? = null
    private var spPreset: Spinner? = null
    private var bandsContainer: LinearLayout? = null
    private var tvHint: TextView? = null
    private var resetButton: View? = null

    private val bandSeekBars = ArrayList<SeekBar>()
    private val bandLevelLabels = ArrayList<TextView>()
    private var rangeMin = -1500
    private var rangeMax = 1500

    private var suppressSwitch = false
    private var suppressPreset = false
    private var loadRetry = 0

    private val handler = Handler(Looper.getMainLooper())

    private val conn: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = IMusicPlayerService.Stub.asInterface(binder)
            isBound = true
            loadRetry = 0
            handler.post { loadEqualizer() }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audio_fx)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.eq_title)
        toolbar.setNavigationOnClickListener { finish() }

        swEq = findViewById(R.id.sw_eq)
        spPreset = findViewById(R.id.sp_preset)
        bandsContainer = findViewById(R.id.eq_bands)
        tvHint = findViewById(R.id.tv_eq_hint)
        resetButton = findViewById(R.id.btn_eq_reset)

        swEq?.setOnCheckedChangeListener { _, checked ->
            if (suppressSwitch) return@setOnCheckedChangeListener
            try {
                service?.setEqualizerEnabled(checked)
            } catch (e: RemoteException) {
                e.printStackTrace()
            }
        }

        spPreset?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (suppressPreset || position <= 0) return
                try {
                    service?.setEqualizerPreset(position - 1)
                    refreshLevels()
                } catch (e: RemoteException) {
                    e.printStackTrace()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        resetButton?.setOnClickListener {
            try {
                service?.resetEqualizer()
                suppressPreset = true
                spPreset?.setSelection(0)
                suppressPreset = false
                refreshLevels()
            } catch (e: RemoteException) {
                e.printStackTrace()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (!isBound) {
            isBound = bindService(
                Intent(this, MusicPlayerService::class.java),
                conn,
                Context.BIND_AUTO_CREATE
            )
        }
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(conn)
            isBound = false
        }
        service = null
    }

    private fun loadEqualizer() {
        val s = service ?: return
        try {
            val count = s.equalizerBandCount
            if (count <= 0) {
                // 播放器可能还在准备中，短暂重试几次
                if (loadRetry < 5) {
                    loadRetry++
                    handler.postDelayed({ loadEqualizer() }, 600)
                    return
                }
                tvHint?.setText(
                    if (s.isPlaying) R.string.eq_unsupported else R.string.eq_unavailable
                )
                tvHint?.visibility = View.VISIBLE
                setControlsEnabled(false)
                suppressSwitch = true
                swEq?.isChecked = s.isEqualizerEnabled
                suppressSwitch = false
                return
            }
            loadRetry = 0
            tvHint?.visibility = View.GONE
            setControlsEnabled(true)

            val range = s.equalizerBandLevelRange
            rangeMin = range.getOrNull(0) ?: -1500
            rangeMax = range.getOrNull(1) ?: 1500

            suppressSwitch = true
            swEq?.isChecked = s.isEqualizerEnabled
            suppressSwitch = false

            buildBands(s, count)
            buildPresets(s)
        } catch (e: RemoteException) {
            e.printStackTrace()
        }
    }

    private fun setControlsEnabled(enabled: Boolean) {
        swEq?.isEnabled = enabled
        spPreset?.isEnabled = enabled
        resetButton?.isEnabled = enabled
        resetButton?.alpha = if (enabled) 1f else 0.4f
        bandsContainer?.alpha = if (enabled) 1f else 0.4f
    }

    private fun buildBands(s: IMusicPlayerService, count: Int) {
        val container = bandsContainer ?: return
        container.removeAllViews()
        bandSeekBars.clear()
        bandLevelLabels.clear()

        for (i in 0 until count) {
            val frequency = try {
                s.getEqualizerBandFrequency(i)
            } catch (e: RemoteException) {
                0
            }
            val level = try {
                s.getEqualizerBandLevel(i)
            } catch (e: RemoteException) {
                0
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8), 0, dp(8))
            }

            val freqView = TextView(this).apply {
                text = formatFrequency(frequency)
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@AudioFxActivity, R.color.text_secondary))
                width = dp(72)
            }

            val seek = SeekBar(this).apply {
                max = (rangeMax - rangeMin).coerceAtLeast(1)
                progress = (level - rangeMin).coerceIn(0, max)
            }

            val levelView = TextView(this).apply {
                text = formatLevel(level)
                textSize = 13f
                gravity = Gravity.END
                setTextColor(ContextCompat.getColor(this@AudioFxActivity, R.color.text_primary))
                width = dp(64)
            }

            val bandIndex = i
            seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = rangeMin + progress
                    levelView.text = formatLevel(value)
                    if (fromUser) {
                        suppressPreset = true
                        spPreset?.setSelection(0)
                        suppressPreset = false
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    try {
                        service?.setEqualizerBandLevel(bandIndex, rangeMin + (seekBar?.progress ?: 0))
                    } catch (e: RemoteException) {
                        e.printStackTrace()
                    }
                }
            })

            row.addView(freqView, LinearLayout.LayoutParams(dp(72), LinearLayout.LayoutParams.WRAP_CONTENT))
            row.addView(
                seek,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            row.addView(levelView, LinearLayout.LayoutParams(dp(64), LinearLayout.LayoutParams.WRAP_CONTENT))

            container.addView(row)
            bandSeekBars.add(seek)
            bandLevelLabels.add(levelView)
        }
    }

    private fun buildPresets(s: IMusicPlayerService) {
        val names = try {
            s.getEqualizerPresetNames().toList()
        } catch (e: RemoteException) {
            emptyList()
        }
        val items = ArrayList<String>()
        items.add(getString(R.string.eq_custom))
        items.addAll(names)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spPreset?.adapter = adapter

        val preset = try {
            s.equalizerPreset
        } catch (e: RemoteException) {
            -1
        }
        suppressPreset = true
        spPreset?.setSelection(if (preset in names.indices) preset + 1 else 0)
        suppressPreset = false
    }

    private fun refreshLevels() {
        val s = service ?: return
        for (i in bandSeekBars.indices) {
            try {
                val level = s.getEqualizerBandLevel(i)
                bandSeekBars[i].progress = (level - rangeMin).coerceIn(0, bandSeekBars[i].max)
                bandLevelLabels.getOrNull(i)?.text = formatLevel(level)
            } catch (e: RemoteException) {
                e.printStackTrace()
            }
        }
        bandSeekBars.firstOrNull()?.let {
            // 预设切换后当前预设可能变化，更新下拉框
            try {
                val preset = s.equalizerPreset
                val count = s.equalizerPresetNames.size
                suppressPreset = true
                spPreset?.setSelection(if (preset in 0 until count) preset + 1 else 0)
                suppressPreset = false
            } catch (e: RemoteException) {
                e.printStackTrace()
            }
        }
    }

    private fun formatFrequency(milliHz: Int): String {
        return if (milliHz >= 1_000_000) {
            String.format(Locale.getDefault(), "%.1f kHz", milliHz / 1_000_000f)
        } else {
            "${milliHz / 1000} Hz"
        }
    }

    private fun formatLevel(milliBel: Int): String {
        return "${milliBel / 100} dB"
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
