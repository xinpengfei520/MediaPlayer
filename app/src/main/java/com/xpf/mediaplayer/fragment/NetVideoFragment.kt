package com.xpf.mediaplayer.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import com.cjj.MaterialRefreshLayout
import com.cjj.MaterialRefreshListener
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.SystemPlayerActivity
import com.xpf.mediaplayer.adapter.NetVideoFragmentAdapter
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.SampleVideos

/**
 * Created by Vance on 2016/9/28.
 * Function: 在线视频
 *
 * 原 Mtime 接口已返回 403，这里改用 W3C / Video.js / MDN 的公开示例视频，
 * 列表和视频都来自网络，可直接在线播放。
 */
class NetVideoFragment : BaseFragment() {
    private var listview: ListView? = null
    private var progressbar: ProgressBar? = null
    private var tv_nodata: TextView? = null
    private var adapter: NetVideoFragmentAdapter? = null

    /**
     * 视频列表
     */
    private var mediaItems: ArrayList<MediaItem>? = null
    private var refresh: MaterialRefreshLayout? = null

    override fun initView(): View? {
        val view = View.inflate(context, R.layout.fragment_netvideo, null)
        listview = view.findViewById<View>(R.id.listview) as ListView
        progressbar = view.findViewById<View>(R.id.progressbar) as ProgressBar
        tv_nodata = view.findViewById<View>(R.id.tv_nodata) as TextView
        refresh = view.findViewById<View>(R.id.refresh) as MaterialRefreshLayout
        listview!!.onItemClickListener = MyOnItemClickListener()
        tv_nodata!!.setOnClickListener { loadData() }
        //设置下拉刷新和加载更多的监听
        refresh!!.setMaterialRefreshListener(MyMaterialRefreshListener())
        return view
    }

    internal inner class MyMaterialRefreshListener : MaterialRefreshListener() {
        override fun onRefresh(materialRefreshLayout: MaterialRefreshLayout) {
            loadData()
        }

        override fun onRefreshLoadMore(materialRefreshLayout: MaterialRefreshLayout) {
            super.onRefreshLoadMore(materialRefreshLayout)
            //公开示例视频是固定列表，没有更多数据
            refresh!!.finishRefreshLoadMore()
        }
    }

    internal inner class MyOnItemClickListener : OnItemClickListener {
        override fun onItemClick(parent: AdapterView<*>?, view: View, position: Int, id: Long) {
            val intent = Intent(context, SystemPlayerActivity::class.java)
            val bundle = Bundle()
            bundle.putSerializable("medialist", mediaItems)
            intent.putExtra("position", position)
            intent.putExtras(bundle)
            requireContext().startActivity(intent)
        }
    }

    override fun initData() {
        super.initData()
        loadData()
    }

    private fun loadData() {
        progressbar?.visibility = View.VISIBLE
        tv_nodata?.visibility = View.GONE

        mediaItems = SampleVideos.list(requireContext())
        if (!mediaItems.isNullOrEmpty()) {
            adapter = NetVideoFragmentAdapter(requireContext(), mediaItems!!)
            listview!!.adapter = adapter
            tv_nodata?.visibility = View.GONE
        } else {
            tv_nodata?.text = getString(R.string.media_net_video_empty)
            tv_nodata?.visibility = View.VISIBLE
        }

        progressbar?.visibility = View.GONE
        refresh?.finishRefresh()
        refresh?.finishRefreshLoadMore()
    }
}
