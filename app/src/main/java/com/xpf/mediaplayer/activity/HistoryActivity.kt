package com.xpf.mediaplayer.activity

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.adapter.HistoryAdapter
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.HistoryManager
import com.xpf.mediaplayer.widget.AppPopup

/**
 * 播放历史页面，数据保存在本地 SharedPreferences 中。
 */
class HistoryActivity : AppCompatActivity() {

    private var listView: ListView? = null
    private var tvEmpty: TextView? = null
    private var history: ArrayList<MediaItem>? = null
    private var adapter: HistoryAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.title_history)
        toolbar.setNavigationOnClickListener { finish() }

        listView = findViewById(R.id.listView)
        tvEmpty = findViewById(R.id.tv_empty)
        listView!!.onItemClickListener = MyOnItemClickListener()
        listView!!.setOnItemLongClickListener { _, _, position, _ ->
            showDeleteDialog(position)
            true
        }

        loadHistory()
    }

    override fun onResume() {
        super.onResume()
        // 从播放页返回时刷新
        loadHistory()
    }

    private fun showDeleteDialog(position: Int) {
        val items = history ?: return
        if (position < 0 || position >= items.size) return
        val item = items[position]
        AppPopup.confirm(
            this,
            getString(R.string.history_delete_title),
            getString(R.string.history_delete_message, item.name ?: ""),
            positive = getString(R.string.common_delete),
            onPositive = {
                HistoryManager.remove(this, item.data ?: item.name)
                loadHistory()
            }
        )
    }

    private fun loadHistory() {
        history = HistoryManager.getHistory(this)
        if (history.isNullOrEmpty()) {
            adapter = null
            listView?.adapter = null
            tvEmpty?.visibility = View.VISIBLE
        } else {
            adapter = HistoryAdapter(this, history!!)
            listView?.adapter = adapter
            tvEmpty?.visibility = View.GONE
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, MENU_CLEAR, 0, getString(R.string.history_clear))
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
            MENU_CLEAR -> {
                HistoryManager.clear(this)
                loadHistory()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private inner class MyOnItemClickListener : OnItemClickListener {
        override fun onItemClick(parent: AdapterView<*>?, view: View, position: Int, id: Long) {
            val items = history ?: return
            if (position < 0 || position >= items.size) return
            val intent = Intent(this@HistoryActivity, SystemPlayerActivity::class.java)
            val bundle = Bundle()
            bundle.putSerializable("medialist", arrayListOf(items[position]))
            intent.putExtra("position", 0)
            intent.putExtras(bundle)
            startActivity(intent)
        }
    }

    companion object {
        private const val MENU_CLEAR = 1
    }
}
