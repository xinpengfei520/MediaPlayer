package com.xpf.mediaplayer.adapter

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.text.format.Formatter
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.Utils
import java.util.ArrayList

/**
 * Created by Vance on 2016/10/9.
 * Function :
 */
class VideoAndAudioAdapter(
    private val context: Context,
    private val mediaItems: ArrayList<MediaItem>,
    private val isVideo: Boolean
) : BaseAdapter() {

    private val utils = Utils()

    var selectionMode = false
    var isSelected: (MediaItem) -> Boolean = { false }

    override fun getCount(): Int {
        return mediaItems.size
    }

    override fun getItem(position: Int): Any? {
        return null
    }

    override fun getItemId(position: Int): Long {
        return 0
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: View.inflate(context, R.layout.item_video_fragment, null).also {
            val holder = ViewHolder()
            holder.iv_icon = it.findViewById(R.id.iv_icon)
            holder.tv_name = it.findViewById(R.id.tv_name)
            holder.tv_duration = it.findViewById(R.id.tv_duration)
            holder.tv_size = it.findViewById(R.id.tv_size)
            holder.ivSelected = it.findViewById(R.id.iv_selected)
            //设置tag
            it.tag = holder
        }
        val viewHolder = view.tag as ViewHolder

        //根据位置得到对应的数据
        val mediaItem = mediaItems[position]
        viewHolder.tv_name.text = mediaItem.name
        //设置时间
        viewHolder.tv_duration.text = utils.stringForTime(mediaItem.duration.toInt())
        viewHolder.tv_size.text = Formatter.formatFileSize(context, mediaItem.size)
        viewHolder.ivSelected.visibility =
            if (selectionMode && isSelected(mediaItem)) View.VISIBLE else View.GONE

        if (!isVideo) {
            if (mediaItem.albumId > 0) {
                val albumUri = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"),
                    mediaItem.albumId
                )
                Glide.with(viewHolder.iv_icon)
                    .load(albumUri)
                    .centerCrop()
                    .placeholder(R.drawable.music_default_bg)
                    .error(R.drawable.music_default_bg)
                    .into(viewHolder.iv_icon)
            } else {
                viewHolder.iv_icon.setImageResource(R.drawable.music_default_bg)
            }
        }

        return view
    }

    private class ViewHolder {
        lateinit var iv_icon: ImageView
        lateinit var tv_name: TextView
        lateinit var tv_duration: TextView
        lateinit var tv_size: TextView
        lateinit var ivSelected: ImageView
    }
}
