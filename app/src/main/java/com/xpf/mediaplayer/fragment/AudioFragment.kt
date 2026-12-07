package com.xpf.mediaplayer.fragment

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Handler
import android.os.Message
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.hjq.permissions.XXPermissions
import com.hjq.permissions.permission.PermissionLists
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.AudioPlayerActivity
import com.xpf.mediaplayer.adapter.VideoAndAudioAdapter
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.FavoritesManager
import com.xpf.mediaplayer.utils.PlaylistPicker
import com.xpf.mediaplayer.utils.ShareUtils
import com.xpf.mediaplayer.utils.Utils
import com.xpf.mediaplayer.widget.AppPopup

/**
 * Created by Vance on 2016/9/28.
 * Function:
 */
class AudioFragment : BaseFragment() {
    private var listView: ListView? = null
    private var tv_nomedia: TextView? = null
    private var tvSort: TextView? = null
    private var tvFilter: TextView? = null
    private var allItems: ArrayList<MediaItem>? = null
    private var mediaItems: ArrayList<MediaItem>? = null
    private var adapter: VideoAndAudioAdapter? = null
    private val utils = Utils()
    private var sortOrder = "${MediaStore.Audio.Media.DISPLAY_NAME} ASC"
    private var selectedArtist: String? = null

    private var llSort: View? = null
    private var llSelection: View? = null
    private var tvSelectionCount: TextView? = null
    private var selectionMode = false
    private val selectedPaths = HashSet<String>()

    @SuppressLint("HandlerLeak")
    private val handler: Handler = object : Handler() {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            if (mediaItems != null && mediaItems!!.size > 0) {
                //有数据
                tv_nomedia!!.visibility = View.GONE
                //设置适配器
                adapter = VideoAndAudioAdapter(requireContext(), mediaItems!!, false)
                    .also { bindSelection(it) }
                listView!!.adapter = adapter
            } else {
                //没有数据
                tv_nomedia!!.visibility = View.VISIBLE
            }
        }
    }

    override fun initView(): View {
        Log.e("TAG", "本地音乐UI创建了")
        val view = View.inflate(context, R.layout.fragment_video, null)
        listView = view.findViewById<View>(R.id.listview) as ListView
        tv_nomedia = view.findViewById<View>(R.id.tv_nomedia) as TextView
        //设置点击事件
        listView!!.onItemClickListener =
            MyOnItemClickListener()
        listView!!.setOnItemLongClickListener { _, _, position, _ ->
            val item = mediaItems?.getOrNull(position) ?: return@setOnItemLongClickListener true
            if (selectionMode) {
                toggleSelection(item)
            } else {
                enterSelection(item)
            }
            true
        }
        tvSort = view.findViewById(R.id.tv_sort)
        tvSort?.setOnClickListener { showSortDialog() }
        tvFilter = view.findViewById(R.id.tv_filter)
        tvFilter?.setOnClickListener { showFilterDialog() }

        llSort = view.findViewById(R.id.ll_sort)
        llSelection = view.findViewById(R.id.ll_selection)
        tvSelectionCount = view.findViewById(R.id.tv_selection_count)
        view.findViewById<View>(R.id.iv_selection_close).setOnClickListener { exitSelection() }
        view.findViewById<View>(R.id.iv_selection_select_all).setOnClickListener { selectAll() }
        view.findViewById<View>(R.id.iv_selection_favorite).setOnClickListener { favoriteSelected() }
        view.findViewById<View>(R.id.iv_selection_share).setOnClickListener { shareSelected() }
        view.findViewById<View>(R.id.iv_selection_playlist).setOnClickListener { playlistSelected() }
        return view
    }

    private fun applyFilter() {
        val all = allItems ?: return
        mediaItems = if (selectedArtist == null) {
            ArrayList(all)
        } else {
            ArrayList(all.filter { normalizeArtist(it.artist) == selectedArtist })
        }
    }

    private fun normalizeArtist(artist: String?): String {
        return if (artist.isNullOrEmpty() || artist == "<unknown>") UNKNOWN_ARTIST else artist
    }

    private fun showFilterDialog() {
        val all = allItems
        if (all.isNullOrEmpty()) {
            Toast.makeText(context, getString(R.string.filter_empty_music), Toast.LENGTH_SHORT).show()
            return
        }
        val artists = all.map { normalizeArtist(it.artist) }.distinct().sorted()
        val options = arrayListOf(getString(R.string.filter_all))
        options.addAll(artists.map { if (it == UNKNOWN_ARTIST) getString(R.string.filter_unknown_artist) else it })
        val checked = if (selectedArtist == null) 0 else artists.indexOf(selectedArtist) + 1
        AppPopup.menu(requireContext(), getString(R.string.filter_by_artist), options, checked) { which ->
            selectedArtist = if (which == 0) null else artists[which - 1]
            tvFilter?.text = getString(R.string.filter_category, options[which])
            applyFilter()
            //适配器持有列表引用，过滤后需要重建
            adapter = VideoAndAudioAdapter(requireContext(), mediaItems ?: ArrayList(), false)
                .also { bindSelection(it) }
            listView?.adapter = adapter
            tv_nomedia?.visibility =
                if (mediaItems.isNullOrEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showSortDialog() {
        val options = arrayOf(getString(R.string.sort_name), getString(R.string.sort_duration), getString(R.string.sort_size))
        AppPopup.menu(requireContext(), getString(R.string.sort_title), options.toList()) { which ->
            sortOrder = when (which) {
                0 -> "${MediaStore.Audio.Media.DISPLAY_NAME} ASC"
                1 -> "${MediaStore.Audio.Media.DURATION} DESC"
                else -> "${MediaStore.Audio.Media.SIZE} DESC"
            }
            tvSort?.text = getString(R.string.sort_label, options[which])
            data
        }
    }

    private fun enterSelection(item: MediaItem) {
        selectionMode = true
        selectedPaths.clear()
        item.data?.let { selectedPaths.add(it) }
        updateSelectionUi()
    }

    private fun toggleSelection(item: MediaItem) {
        val path = item.data ?: return
        if (!selectedPaths.remove(path)) {
            selectedPaths.add(path)
        }
        if (selectedPaths.isEmpty()) {
            exitSelection()
        } else {
            updateSelectionUi()
        }
    }

    private fun selectAll() {
        mediaItems?.forEach { item ->
            item.data?.let { selectedPaths.add(it) }
        }
        updateSelectionUi()
    }

    private fun selectedItems(): List<MediaItem> {
        return mediaItems?.filter { it.data?.let { path -> selectedPaths.contains(path) } == true }
            .orEmpty()
    }

    private fun bindSelection(a: VideoAndAudioAdapter?) {
        a?.selectionMode = selectionMode
        a?.isSelected = { item ->
            selectionMode && item.data?.let { selectedPaths.contains(it) } == true
        }
    }

    private fun updateSelectionUi() {
        llSort?.visibility = if (selectionMode) View.GONE else View.VISIBLE
        llSelection?.visibility = if (selectionMode) View.VISIBLE else View.GONE
        tvSelectionCount?.text = getString(R.string.selection_count, selectedPaths.size)
        bindSelection(adapter)
        adapter?.notifyDataSetChanged()
    }

    override fun exitSelection(): Boolean {
        if (!selectionMode) return false
        selectionMode = false
        selectedPaths.clear()
        llSort?.visibility = View.VISIBLE
        llSelection?.visibility = View.GONE
        bindSelection(adapter)
        adapter?.notifyDataSetChanged()
        return true
    }

    private fun favoriteSelected() {
        val items = selectedItems()
        if (items.isEmpty()) return
        var added = 0
        items.forEach {
            if (FavoritesManager.add(requireContext(), it)) added++
        }
        Toast.makeText(
            requireContext(),
            if (added > 0) getString(R.string.selection_favorited, added) else getString(R.string.favorites_exists),
            Toast.LENGTH_SHORT
        ).show()
        exitSelection()
    }

    private fun shareSelected() {
        val items = selectedItems()
        if (items.isEmpty()) return
        ShareUtils.share(requireContext(), items, false)
        exitSelection()
    }

    private fun playlistSelected() {
        val items = selectedItems()
        if (items.isEmpty()) return
        PlaylistPicker.show(requireContext(), items) { message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            exitSelection()
        }
    }

    private fun showFavoriteDialog(item: MediaItem) {
        AppPopup.confirm(
            requireContext(),
            getString(R.string.favorites_add),
            getString(R.string.favorites_confirm_message, item.name ?: ""),
            positive = getString(R.string.favorites_add),
            onPositive = {
                val added = FavoritesManager.add(requireContext(), item)
                Toast.makeText(
                    context,
                    if (added) getString(R.string.favorites_added) else getString(R.string.favorites_exists),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    internal inner class MyOnItemClickListener : OnItemClickListener {
        override fun onItemClick(parent: AdapterView<*>?, view: View, position: Int, id: Long) {
            val mediaItem = mediaItems!![position]
            if (selectionMode) {
                toggleSelection(mediaItem)
                return
            }

            // Toast.makeText(context, "mediaItem=="+mediaItem, Toast.LENGTH_SHORT).show();
            //把系统的播放器调起来并且播放
            //Intent intent = new Intent();
            //intent.setDataAndType(Uri.parse(mediaItem.getData()),"video/*");
            //context.startActivity(intent);

            //调起自己的播放器
//            Intent intent = new Intent(context, SystemPlayerActivity.class);
            val intent = Intent(context, AudioPlayerActivity::class.java)

            //intent.setDataAndType(Uri.parse(mediaItem.getData()),"video/*");

            //使用Bundler传递列表数据
//            Bundle bundle = new Bundle();
//            bundle.putSerializable("medialist", mediaItems);
            intent.putExtra("position", position)
            //            intent.putExtras(bundle);
            context?.startActivity(intent)
        }
    }

    override fun initData() {
        super.initData()
        Log.e(TAG, "本地音乐数据绑定了")
        requestPermission()
    }

    fun requestPermission() {
        XXPermissions.with(this)
            .permission(PermissionLists.getReadMediaAudioPermission())
            .request { _, deniedList ->
                if (deniedList.isEmpty()) {
                    data
                } else {
                    Toast.makeText(context, getString(R.string.permission_audio), Toast.LENGTH_SHORT).show()
                }
            }
    }

    private val data: Unit
        get() {
            object : Thread() {
                override fun run() {
                    super.run()
                    val loaded = ArrayList<MediaItem>()
                    val resolver = context?.contentResolver
                    val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                    val objs = arrayOf(
                        MediaStore.Audio.Media.DISPLAY_NAME,  //在sdcard时候的名称
                        MediaStore.Audio.Media.DURATION,  //视频的时长，毫秒
                        MediaStore.Audio.Media.SIZE,  //文件大小，单位字节
                        MediaStore.Audio.Media.ARTIST,  //演唱者
                        MediaStore.Audio.Media.DATA, //在sdcard上路径
                        MediaStore.Audio.Media.ALBUM_ID //专辑封面
                    )

                    try {
                        val cursor = resolver?.query(uri, objs, null, null, sortOrder)
                        if (cursor != null) {
                            //循环
                            while (cursor.moveToNext()) {
                                val mediaItem = MediaItem()
                                mediaItem.name = cursor.getString(0)
                                mediaItem.duration = cursor.getLong(1)
                                mediaItem.size = cursor.getLong(2)
                                mediaItem.artist = cursor.getString(3)
                                mediaItem.data = cursor.getString(4)
                                mediaItem.albumId = cursor.getLong(5)
                                loaded.add(mediaItem)
                            }

                            cursor.close() //关闭
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    allItems = loaded
                    applyFilter()

                    //发消息
                    handler.sendEmptyMessage(0)
                }
            }.start()
        }

    companion object {
        private const val TAG = "AudioFragment"
        private const val UNKNOWN_ARTIST = "__unknown__"
    }
}
