package com.xpf.mediaplayer.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.SearchBean

/**
 * Created by Vance on 2016/10/9.
 * Function:搜索的适配器
 */
class SearchAdapter(
    private val context: Context,
    private val mediaItems: List<SearchBean.ItemsEntity>
) : BaseAdapter() {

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
        val view = convertView ?: View.inflate(context, R.layout.item_net_video_fragment, null).also {
            val holder = ViewHolder()
            holder.iv_icon = it.findViewById(R.id.iv_icon)
            holder.tv_name = it.findViewById(R.id.tv_name)
            holder.tv_desc = it.findViewById(R.id.tv_desc)
            holder.tv_duration = it.findViewById(R.id.tv_duration)
            it.tag = holder
        }
        val viewHolder = view.tag as ViewHolder

        //根据位置得到对应的数据
        val mediaItem = mediaItems[position]
        viewHolder.tv_name.text = mediaItem.itemTitle
        //在列表中使用xUtils3请求图片
//        x.image().bind(viewHolder.iv_icon, mediaItem.getImageUrl(),imageOptions);
        //使用Picasso请求图片
//        Picasso.with(context)
//                .load(mediaItem.getImageUrl())
//                .placeholder(R.drawable.video_default)
//                .error(R.drawable.video_default)
//                .into(viewHolder.iv_icon);
        //使用Glide请求图片
        Glide.with(context)
            .load(mediaItem.itemImage?.imgUrl1)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(R.drawable.video_default)
            .error(R.drawable.video_default)
            .into(viewHolder.iv_icon)

        viewHolder.tv_desc.text = mediaItem.keywords
        viewHolder.tv_duration.text = mediaItem.datecheck

        return view
    }

    private class ViewHolder {
        lateinit var iv_icon: ImageView
        lateinit var tv_name: TextView
        lateinit var tv_desc: TextView
        lateinit var tv_duration: TextView
    }
}
