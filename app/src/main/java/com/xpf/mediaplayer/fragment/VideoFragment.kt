package com.xpf.mediaplayer.fragment

import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.provider.MediaStore
import android.text.format.Formatter
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.hjq.permissions.XXPermissions
import com.hjq.permissions.permission.PermissionLists
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.activity.SystemPlayerActivity
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.FavoritesManager
import com.xpf.mediaplayer.utils.PlaylistPicker
import com.xpf.mediaplayer.utils.ShareUtils
import com.xpf.mediaplayer.utils.Utils
import com.xpf.mediaplayer.widget.AppPopup

/**
 * Created by Vance on 2016/9/28.
 * Function :本地视频
 */
class VideoFragment : BaseFragment() {
    private var listView: ListView? = null
    private var tv_info: TextView? = null //资源没找到提示
    private var tvSort: TextView? = null
    private var tvFilter: TextView? = null
    private var allItems: ArrayList<MediaItem>? = null
    private var mediaItems: ArrayList<MediaItem>? = null
    private var adapter: MyAdapter? = null
    private var sortOrder = "${MediaStore.Video.Media.DISPLAY_NAME} ASC"
    private var selectedBucket: String? = null

    private var llSort: View? = null
    private var llSelection: View? = null
    private var tvSelectionCount: TextView? = null
    private var selectionMode = false
    private val selectedPaths = HashSet<String>()

    /**
     * 获取一个工具类对象:用于转换系统时间
     */
    private val utils = Utils()

    override fun initView(): View? {
        Log.e(TAG, "本地视频UI创建了")
        val view = View.inflate(context, R.layout.fragment_video, null)
        listView = view.findViewById<View>(R.id.listview) as ListView
        tv_info = view.findViewById<View>(R.id.tv_nomedia) as TextView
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

    override fun initData() {
        super.initData()
        Log.e(TAG, "本地视频数据绑定了")
        requestPermission()
    }

    fun requestPermission() {
        XXPermissions.with(this)
            .permission(PermissionLists.getReadMediaVideoPermission())
            .request { _, deniedList ->
                if (deniedList.isEmpty()) {
                    data
                } else {
                    Toast.makeText(context, getString(R.string.permission_video), Toast.LENGTH_SHORT).show()
                }
            }
    }

    private val data: Unit
        get() {
            object : Thread() {
                override fun run() {
                    super.run()
                    val loaded = ArrayList<MediaItem>()
                    val resolver = requireContext().contentResolver
                    val uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    val objs = arrayOf(
                        MediaStore.Video.Media._ID,
                        MediaStore.Video.Media.DISPLAY_NAME,  //在sdcard时候的名称
                        MediaStore.Video.Media.DURATION,  //视频的时长，毫秒
                        MediaStore.Video.Media.SIZE,  //文件大小，单位字节
                        MediaStore.Video.Media.DATA, //在sdcard上路径
                        MediaStore.Video.Media.BUCKET_DISPLAY_NAME //所在文件夹
                    )

                    try {
                        val cursor = resolver.query(uri, objs, null, null, sortOrder)
                        if (cursor != null) {
                            //循环
                            while (cursor.moveToNext()) {
                                //创建一个视频信息类
                                val mediaItem = MediaItem()
                                mediaItem.id = cursor.getLong(0)
                                mediaItem.name = cursor.getString(1)
                                mediaItem.duration = cursor.getLong(2)
                                mediaItem.size = cursor.getLong(3)
                                mediaItem.data = cursor.getString(4)
                                mediaItem.bucket = cursor.getString(5)
                                loaded.add(mediaItem)
                            }

                            cursor.close()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    allItems = loaded
                    applyFilter()
                    handler.sendEmptyMessage(0)
                }
            }.start()
        }

    @SuppressLint("HandlerLeak")
    private val handler: Handler = object : Handler() {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            if (mediaItems != null && mediaItems!!.size > 0) {
                //有数据
                tv_info!!.visibility = View.GONE
                //设置适配器
                adapter = MyAdapter()
                listView!!.adapter = adapter
            } else {
                //没有数据
                tv_info!!.visibility = View.VISIBLE
            }
        }
    }

    private inner class MyAdapter : BaseAdapter() {
        override fun getCount(): Int {
            return mediaItems!!.size
        }

        override fun getItem(position: Int): Any {
            return mediaItems!![position]
        }

        override fun getItemId(position: Int): Long {
            return 0
        }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            var convertView = convertView
            val viewHolder: ViewHolder
            if (convertView == null) {
                convertView = View.inflate(context, R.layout.item_video_fragment, null)
                viewHolder = ViewHolder()
                viewHolder.iv_icon = convertView.findViewById<View>(R.id.iv_icon) as ImageView
                viewHolder.tv_name = convertView.findViewById<View>(R.id.tv_name) as TextView
                viewHolder.tv_duration =
                    convertView.findViewById<View>(R.id.tv_duration) as TextView
                viewHolder.tv_size = convertView.findViewById<View>(R.id.tv_size) as TextView
                viewHolder.ivSelected = convertView.findViewById(R.id.iv_selected)

                //设置tag
                convertView.tag = viewHolder
            } else {
                viewHolder = convertView.tag as ViewHolder
            }

            //            TextView textView = new TextView(context);
//            textView.setTextSize(20);
//            textView.setText(mediaItems.get(position).toString());

            //根据位置得到对应的数据
            val mediaItem = mediaItems!![position]
            viewHolder.tv_name!!.text = mediaItem.name
            //设置时间
            viewHolder.tv_duration!!.text = utils.stringForTime(mediaItem.duration.toInt())
            //格式化文件的存储大小
            viewHolder.tv_size!!.text = Formatter.formatFileSize(context, mediaItem.size)
            val selected = selectionMode &&
                    mediaItem.data?.let { selectedPaths.contains(it) } == true
            viewHolder.ivSelected?.visibility = if (selected) View.VISIBLE else View.GONE

            //加载视频缩略图
            val thumbnailUri = ContentUris.withAppendedId(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                mediaItem.id
            )
            Glide.with(viewHolder.iv_icon!!)
                .load(thumbnailUri)
                .centerCrop()
                .placeholder(R.drawable.video_default_icon)
                .into(viewHolder.iv_icon!!)

            return convertView!!
        }
    }

    internal class ViewHolder {
        var iv_icon: ImageView? = null
        var tv_name: TextView? = null
        var tv_duration: TextView? = null
        var tv_size: TextView? = null
        var ivSelected: ImageView? = null
    }

    private fun applyFilter() {
        val all = allItems ?: return
        mediaItems = if (selectedBucket == null) {
            ArrayList(all)
        } else {
            ArrayList(all.filter { it.bucket == selectedBucket })
        }
    }

    private fun showFilterDialog() {
        val all = allItems
        if (all.isNullOrEmpty()) {
            Toast.makeText(context, getString(R.string.filter_empty_videos), Toast.LENGTH_SHORT).show()
            return
        }
        val buckets = all.mapNotNull { it.bucket }.distinct().sorted()
        val options = arrayListOf(getString(R.string.filter_all))
        options.addAll(buckets)
        val checked = if (selectedBucket == null) 0 else buckets.indexOf(selectedBucket) + 1
        AppPopup.menu(requireContext(), getString(R.string.filter_by_folder), options, checked) { which ->
            selectedBucket = if (which == 0) null else buckets[which - 1]
            tvFilter?.text = getString(R.string.filter_category, options[which])
            applyFilter()
            if (adapter == null) {
                adapter = MyAdapter()
                listView?.adapter = adapter
            } else {
                adapter?.notifyDataSetChanged()
            }
            tv_info?.visibility =
                if (mediaItems.isNullOrEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showSortDialog() {
        val options = arrayOf(getString(R.string.sort_name), getString(R.string.sort_duration), getString(R.string.sort_size))
        AppPopup.menu(requireContext(), getString(R.string.sort_title), options.toList()) { which ->
            sortOrder = when (which) {
                0 -> "${MediaStore.Video.Media.DISPLAY_NAME} ASC"
                1 -> "${MediaStore.Video.Media.DURATION} DESC"
                else -> "${MediaStore.Video.Media.SIZE} DESC"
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

    private fun updateSelectionUi() {
        llSort?.visibility = if (selectionMode) View.GONE else View.VISIBLE
        llSelection?.visibility = if (selectionMode) View.VISIBLE else View.GONE
        tvSelectionCount?.text = getString(R.string.selection_count, selectedPaths.size)
        adapter?.notifyDataSetChanged()
    }

    override fun exitSelection(): Boolean {
        if (!selectionMode) return false
        selectionMode = false
        selectedPaths.clear()
        llSort?.visibility = View.VISIBLE
        llSelection?.visibility = View.GONE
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
        ShareUtils.share(requireContext(), items, true)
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

    private inner class MyOnItemClickListener : OnItemClickListener {
        override fun onItemClick(parent: AdapterView<*>?, view: View, position: Int, id: Long) {
            val item = mediaItems?.getOrNull(position) ?: return
            if (selectionMode) {
                toggleSelection(item)
                return
            }
            //把系统的播放器调起来并且播放
//            Intent intent = new Intent();
//            intent.setDataAndType(Uri.parse(mediaItem.getData()),"video/*");
//            context.startActivity(intent);

            //调起自己的播放器
//            Intent intent = new Intent(context,SystemPlayerActivity.class);
//            intent.setDataAndType(Uri.parse(mediaItem.getData()),"video/*");
//            context.startActivity(intent);

            //3.传递视频列表
            val intent = Intent(context, SystemPlayerActivity::class.java)


            //使用Bundler传递列表数据
            val bundle = Bundle()
            bundle.putSerializable("medialist", mediaItems)
            intent.putExtras(bundle)

            //传递位置
            intent.putExtra("position", position)
            requireContext().startActivity(intent)
        }
    }

    companion object {
        private const val TAG = "VideoFragment"
    }
}
