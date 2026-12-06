package com.xpf.mediaplayer.adapter

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.Utils
import org.xutils.common.util.DensityUtil
import org.xutils.image.ImageOptions
import org.xutils.x
import java.util.ArrayList

/**
 * 播放历史列表适配器，复用在线列表的 item 布局。
 */
class HistoryAdapter(
    private val context: Context,
    private val items: ArrayList<MediaItem>
) : BaseAdapter() {

    private val utils = Utils()

    private val imageOptions: ImageOptions = ImageOptions.Builder()
        .setSize(DensityUtil.dip2px(120f), DensityUtil.dip2px(80f))
        .setRadius(DensityUtil.dip2px(5f))
        .setCrop(true)
        .setImageScaleType(ImageView.ScaleType.CENTER_CROP)
        .setLoadingDrawableId(R.drawable.video_default)
        .setFailureDrawableId(R.drawable.video_default)
        .build()

    override fun getCount(): Int {
        return items.size
    }

    override fun getItem(position: Int): Any? {
        return null
    }

    override fun getItemId(position: Int): Long {
        return 0
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: View.inflate(context, R.layout.item_net_video_fragment, null).also {
            val holder = ViewHolder()
            holder.iv_icon = it.findViewById(R.id.iv_icon)
            holder.tv_name = it.findViewById(R.id.tv_name)
            holder.tv_desc = it.findViewById(R.id.tv_desc)
            holder.tv_duration = it.findViewById(R.id.tv_duration)
            it.tag = holder
        }
        val holder = view.tag as ViewHolder
        val item = items[position]

        holder.tv_name.text = item.name
        val desc = if (item.desc.isNullOrEmpty()) item.artist else item.desc
        // 本地媒体没有艺术家信息时 MediaStore 返回 <unknown>，不展示
        holder.tv_desc.text = if (desc.isNullOrEmpty() || desc == "<unknown>") "" else desc
        holder.tv_duration.text =
            if (item.duration > 0) utils.stringForTime(item.duration.toInt()) else ""

        when {
            item.albumId > 0 -> {
                val albumUri = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"),
                    item.albumId
                )
                Glide.with(holder.iv_icon)
                    .load(albumUri)
                    .centerCrop()
                    .placeholder(R.drawable.music_default_bg)
                    .error(R.drawable.music_default_bg)
                    .into(holder.iv_icon)
            }
            item.id > 0 -> {
                val thumbnailUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    item.id
                )
                Glide.with(holder.iv_icon)
                    .load(thumbnailUri)
                    .centerCrop()
                    .placeholder(R.drawable.video_default)
                    .into(holder.iv_icon)
            }
            !item.imageUrl.isNullOrEmpty() -> {
                x.image().bind(holder.iv_icon, item.imageUrl, imageOptions)
            }
            else -> holder.iv_icon.setImageResource(R.drawable.video_default)
        }

        return view
    }

    private class ViewHolder {
        lateinit var iv_icon: ImageView
        lateinit var tv_name: TextView
        lateinit var tv_desc: TextView
        lateinit var tv_duration: TextView
    }
}
