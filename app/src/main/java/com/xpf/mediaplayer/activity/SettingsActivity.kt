package com.xpf.mediaplayer.activity

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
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
