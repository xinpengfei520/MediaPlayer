package com.xpf.mediaplayer.activity

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.iflytek.cloud.ErrorCode
import com.iflytek.cloud.InitListener
import com.iflytek.cloud.RecognizerResult
import com.iflytek.cloud.SpeechConstant
import com.iflytek.cloud.SpeechError
import com.iflytek.cloud.ui.RecognizerDialog
import com.iflytek.cloud.ui.RecognizerDialogListener
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.adapter.HistoryAdapter
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.JsonParser
import org.json.JSONException
import org.json.JSONObject

/**
 * 搜索页面：搜索本地视频与音乐，同时保留语音输入。
 */
class SearchActivity : Activity(), View.OnClickListener {
    private var etSearch: EditText? = null
    private var ivVoice: ImageView? = null
    private var tvSearch: TextView? = null
    private var listview: ListView? = null
    private var progressbar: ProgressBar? = null
    private var tvNodata: TextView? = null

    private var results: ArrayList<MediaItem> = ArrayList()
    private var adapter: HistoryAdapter? = null
    private var lastKeyword = ""

    private val mIatResults: HashMap<String?, String> = LinkedHashMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViews()
    }

    private fun findViews() {
        setContentView(R.layout.activity_search)
        etSearch = findViewById(R.id.et_search)
        ivVoice = findViewById(R.id.iv_voice)
        tvSearch = findViewById(R.id.tv_search)
        listview = findViewById(R.id.listview)
        progressbar = findViewById(R.id.progressbar)
        tvNodata = findViewById(R.id.tv_nodata)

        ivVoice!!.setOnClickListener(this)
        tvSearch!!.setOnClickListener(this)
        listview!!.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            if (results.isEmpty()) return@OnItemClickListener
            val intent = Intent(this, SystemPlayerActivity::class.java)
            val bundle = Bundle()
            bundle.putSerializable("medialist", results)
            intent.putExtra("position", position)
            intent.putExtras(bundle)
            startActivity(intent)
        }
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.iv_voice -> showInputDialogI()
            R.id.tv_search -> doSearch()
        }
    }

    private fun doSearch() {
        val keyword = etSearch!!.text.toString().trim()
        if (keyword.isEmpty()) {
            Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show()
            return
        }
        lastKeyword = keyword
        if (!ensurePermission()) {
            return
        }
        searchLocal(keyword)
    }

    private fun ensurePermission(): Boolean {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val missing = perms.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), REQUEST_STORAGE)
            return false
        }
        return true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_STORAGE) {
            if (grantResults.isNotEmpty() && grantResults.all {
                    it == PackageManager.PERMISSION_GRANTED
                }
            ) {
                if (lastKeyword.isNotEmpty()) {
                    searchLocal(lastKeyword)
                }
            } else {
                Toast.makeText(this, "需要读取本地媒体的权限", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchLocal(keyword: String) {
        progressbar!!.visibility = View.VISIBLE
        tvNodata!!.visibility = View.GONE

        Thread {
            val found = ArrayList<MediaItem>()
            val like = "%$keyword%"
            val resolver = contentResolver

            try {
                resolver.query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(
                        MediaStore.Video.Media._ID,
                        MediaStore.Video.Media.DISPLAY_NAME,
                        MediaStore.Video.Media.DURATION,
                        MediaStore.Video.Media.SIZE,
                        MediaStore.Video.Media.DATA
                    ),
                    "${MediaStore.Video.Media.DISPLAY_NAME} LIKE ?",
                    arrayOf(like),
                    "${MediaStore.Video.Media.DISPLAY_NAME} ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext()) {
                        val item = MediaItem()
                        item.id = cursor.getLong(0)
                        item.name = cursor.getString(1)
                        item.duration = cursor.getLong(2)
                        item.size = cursor.getLong(3)
                        item.data = cursor.getString(4)
                        found.add(item)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            try {
                resolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(
                        MediaStore.Audio.Media._ID,
                        MediaStore.Audio.Media.DISPLAY_NAME,
                        MediaStore.Audio.Media.DURATION,
                        MediaStore.Audio.Media.SIZE,
                        MediaStore.Audio.Media.ARTIST,
                        MediaStore.Audio.Media.DATA,
                        MediaStore.Audio.Media.ALBUM_ID
                    ),
                    "${MediaStore.Audio.Media.DISPLAY_NAME} LIKE ?",
                    arrayOf(like),
                    "${MediaStore.Audio.Media.DISPLAY_NAME} ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext()) {
                        val item = MediaItem()
                        item.id = cursor.getLong(0)
                        item.name = cursor.getString(1)
                        item.duration = cursor.getLong(2)
                        item.size = cursor.getLong(3)
                        item.artist = cursor.getString(4)
                        item.data = cursor.getString(5)
                        item.albumId = cursor.getLong(6)
                        found.add(item)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            runOnUiThread {
                results = found
                progressbar!!.visibility = View.GONE
                if (found.isEmpty()) {
                    adapter = null
                    listview!!.adapter = null
                    tvNodata!!.visibility = View.VISIBLE
                    tvNodata!!.text = "没有找到本地视频或音乐"
                } else {
                    tvNodata!!.visibility = View.GONE
                    adapter = HistoryAdapter(this, found)
                    listview!!.adapter = adapter
                }
            }
        }.start()
    }

    /**
     * 语音去搜索：识别结果填入搜索框
     */
    private fun showInputDialogI() {
        val mDialog = RecognizerDialog(this, MyInitListener())
        mDialog.setParameter(SpeechConstant.LANGUAGE, "zh_cn")
        mDialog.setParameter(SpeechConstant.ACCENT, "mandarin")
        mDialog.setListener(MyRecognizerDialogListener())
        mDialog.show()
    }

    internal inner class MyInitListener : InitListener {
        override fun onInit(i: Int) {
            if (i != ErrorCode.SUCCESS) {
                Toast.makeText(this@SearchActivity, "初始化出错了...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    internal inner class MyRecognizerDialogListener : RecognizerDialogListener {
        override fun onResult(results: RecognizerResult, b: Boolean) {
            val result = results.resultString
            val text = JsonParser.parseIatResult(result)

            var sn: String? = null
            try {
                val resultJson = JSONObject(results.resultString)
                sn = resultJson.optString("sn")
            } catch (e: JSONException) {
                e.printStackTrace()
            }

            mIatResults[sn] = text

            val resultBuffer = StringBuffer()
            for (key in mIatResults.keys) {
                resultBuffer.append(mIatResults[key])
            }

            var content = resultBuffer.toString()
            content = content.replace("。", "")

            etSearch!!.setText(content)
            etSearch!!.setSelection(etSearch!!.length())
            Log.e(TAG, result)
        }

        override fun onError(speechError: SpeechError) {
        }
    }

    companion object {
        private const val TAG = "SearchActivity"
        private const val REQUEST_STORAGE = 0x225
    }
}
