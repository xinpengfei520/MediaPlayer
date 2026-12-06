package com.xpf.mediaplayer.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.SystemPlayerActivity
import com.xpf.mediaplayer.adapter.NetVideoFragmentAdapter
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.Constants
import com.xpf.mediaplayer.utils.LogUtil
import org.json.JSONObject
import org.xutils.common.Callback.CancelledException
import org.xutils.common.Callback.CommonCallback
import org.xutils.http.RequestParams
import org.xutils.x

/**
 * Created by Vance on 2016/9/28.
 * Function: 在线音乐
 *
 * 原 Budejie 接口已超时不可用，这里改用 iTunes Search API：
 * 返回歌曲封面与 30 秒试听地址，点击条目会用系统播放器播放试听。
 */
class NetAudioFragment : BaseFragment() {
    private var listview: ListView? = null
    private var progressbar: ProgressBar? = null
    private var tv_nodata: TextView? = null

    /**
     * 数据集合
     */
    private var tracks: ArrayList<MediaItem>? = null
    private var adapter: NetVideoFragmentAdapter? = null

    override fun initView(): View? {
        val view = View.inflate(context, R.layout.net_audio_pager, null)
        listview = view.findViewById<View>(R.id.listView) as ListView
        progressbar = view.findViewById<View>(R.id.progressbar) as ProgressBar
        tv_nodata = view.findViewById<View>(R.id.tv_nodata) as TextView
        listview!!.onItemClickListener = MyOnItemClickListener()
        tv_nodata!!.setOnClickListener { loadTracks() }
        return view
    }

    override fun initData() {
        super.initData()
        loadTracks()
    }

    private fun loadTracks() {
        progressbar?.visibility = View.VISIBLE
        tv_nodata?.visibility = View.GONE

        val params = RequestParams(Constants.ONLINE_MUSIC_URL)
        x.http().get(params, object : CommonCallback<String> {
            override fun onSuccess(result: String) {
                val items = parseTracks(result)
                tracks = items
                if (items.isNotEmpty()) {
                    adapter = NetVideoFragmentAdapter(context!!, items)
                    listview!!.adapter = adapter
                    tv_nodata?.visibility = View.GONE
                } else {
                    showEmpty()
                }
            }

            override fun onError(ex: Throwable, isOnCallback: Boolean) {
                LogUtil.e("在线音乐请求失败: ${ex.message}")
                showEmpty()
            }

            override fun onCancelled(cex: CancelledException) {
                LogUtil.e("在线音乐请求取消: ${cex.message}")
            }

            override fun onFinished() {
                progressbar?.visibility = View.GONE
            }
        })
    }

    private fun showEmpty() {
        tv_nodata?.text = "暂无数据，点击重试"
        tv_nodata?.visibility = View.VISIBLE
        listview?.adapter = null
    }

    /**
     * 解析 iTunes Search API 返回的数据。
     */
    private fun parseTracks(json: String): ArrayList<MediaItem> {
        val items = ArrayList<MediaItem>()
        try {
            val results = JSONObject(json).optJSONArray("results") ?: return items
            for (i in 0 until results.length()) {
                val track = results.getJSONObject(i)
                val preview = track.optString("previewUrl")
                if (preview.isEmpty()) {
                    continue
                }
                val item = MediaItem()
                item.name = track.optString("trackName")
                item.desc = track.optString("artistName")
                item.data = preview
                // 把 100x100 的封面换成 300x300，列表里更清晰
                item.imageUrl = track.optString("artworkUrl100")
                    .replace("100x100bb", "300x300bb")
                // 适配器按秒展示时长
                item.duration = track.optLong("trackTimeMillis") / 1000
                items.add(item)
            }
        } catch (e: Exception) {
            LogUtil.e("在线音乐解析失败: ${e.message}")
        }
        return items
    }

    internal inner class MyOnItemClickListener : OnItemClickListener {
        override fun onItemClick(parent: AdapterView<*>?, view: View, position: Int, id: Long) {
            val intent = Intent(context, SystemPlayerActivity::class.java)
            val bundle = Bundle()
            bundle.putSerializable("medialist", tracks)
            intent.putExtra("position", position)
            intent.putExtras(bundle)
            context!!.startActivity(intent)
        }
    }

    companion object {
        private const val TAG = "NetAudioFragment"
    }
}
