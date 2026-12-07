package com.xpf.mediaplayer.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import org.xutils.common.util.DensityUtil
import org.xutils.image.ImageOptions
import org.xutils.x
import java.util.ArrayList

/**
 * Created by Vance on 2016/10/8.
 * Function:
 */
class NetVideoFragmentAdapter(
    private val context: Context,
    private val mediaItems: ArrayList<MediaItem>
) : BaseAdapter() {

    private val imageOptions: ImageOptions = ImageOptions.Builder()
        .setSize(DensityUtil.dip2px(120f), DensityUtil.dip2px(80f))
        .setRadius(DensityUtil.dip2px(5f))
        // 如果ImageView的大小不是定义为wrap_content, 不要crop.
        .setCrop(true) // 很多时候设置了合适的scaleType也不需要它.
        // 加载中或错误图片的ScaleType
        //.setPlaceholderScaleType(ImageView.ScaleType.MATRIX)
        .setImageScaleType(ImageView.ScaleType.FIT_XY)
        .setLoadingDrawableId(R.drawable.video_default)
        .setFailureDrawableId(R.drawable.video_default)
        .build()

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
        viewHolder.tv_name.text = mediaItem.name

        //方式一：在列表中使用xUtils3请求图片
        x.image().bind(viewHolder.iv_icon, mediaItem.imageUrl, imageOptions)

        //方式二：使用Picasso请求图片
                /*Picasso.with(context)
                        .load(mediaItem.getImageUrl())
                        .placeholder(R.drawable.video_default)
                        .error(R.drawable.video_default)
                        .into(viewHolder.iv_icon);*/

        //方式三：使用Glide请求图片
        /*Glide.with(context)
                .load(mediaItem.getImageUrl())
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.video_default)
                .error(R.drawable.video_default)
                .into(viewHolder.iv_icon);*/

        viewHolder.tv_desc.text = mediaItem.desc
        viewHolder.tv_duration.text = context.getString(R.string.media_seconds, mediaItem.duration.toInt())

        return view
    }

    private class ViewHolder {
        lateinit var iv_icon: ImageView
        lateinit var tv_name: TextView
        lateinit var tv_desc: TextView
        lateinit var tv_duration: TextView
    }
}
