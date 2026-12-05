package com.xpf.mediaplayer.adapter

import android.content.Context
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import cn.jzvd.Jzvd
import cn.jzvd.JzvdStd
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.NetAudioBean
import com.xpf.mediaplayer.utils.Utils
import org.xutils.x
import pl.droidsonroids.gif.GifImageView

/**
 * Created by Vance on 2016/10/8.
 * Function:网络音频页面的适配器
 */
class NetAudioAdapter(
    private val context: Context,
    private val lists: List<NetAudioBean.ListBean>
) : BaseAdapter() {

    private val utils = Utils()

    /**
     * 返回item布局的类型
     */
    override fun getViewTypeCount(): Int {
        return 5
    }

    override fun getItemViewType(position: Int): Int {
        val listEntity = lists[position]
        val type = listEntity.type //
        //根据位置，从列表中得到一个数据对象
        Log.e(TAG, "type===$type")
        return when (type) {
            "video" -> TYPE_VIDEO
            "image" -> TYPE_IMAGE
            "text" -> TYPE_TEXT
            "gif" -> TYPE_GIF
            else -> TYPE_AD //广播
        }
    }

    override fun getCount(): Int {
        return lists.size
    }

    override fun getItem(position: Int): Any? {
        return null
    }

    override fun getItemId(position: Int): Long {
        return 0
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val viewHolder: ViewHolder
        //得到当前item的类型
        val itemViewType = getItemViewType(position)
        val view: View
        if (convertView == null) {
            viewHolder = ViewHolder()
            view = initView(viewHolder, itemViewType)

            //-----------实例化公共部分的View
            initViewCommon(view, viewHolder, itemViewType)
            view.tag = viewHolder
        } else {
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        bindData(position, viewHolder, itemViewType)

        return view
    }

    private fun bindData(position: Int, viewHolder: ViewHolder, itemViewType: Int) {
        //根据位置得到数据
        val listEntity = lists[position]
        //绑定数据
        when (itemViewType) {
            TYPE_VIDEO -> { //视频
                bindData(viewHolder, listEntity)
                // 第一个参数是视频播放地址，第二个参数是标题，第三参数是标题
                viewHolder.jcv_videoplayer.setUp(
                    listEntity.video?.video?.get(0),
                    listEntity.video?.thumbnail?.get(0),
                    Jzvd.SCREEN_WINDOW_NORMAL
                )
                // 设置显示封面的地址
                //viewHolder.jcv_videoplayer.thumbImageView.setImage(listEntity.getVideo().getThumbnail().get(0));
                viewHolder.tv_play_nums.text = (listEntity.video?.playcount ?: 0).toString() + "次播放"
                viewHolder.tv_video_duration.text =
                    utils.stringForTime((listEntity.video?.duration ?: 0) * 1000) + ""
            }
            TYPE_IMAGE -> { //图片
                bindData(viewHolder, listEntity)
                viewHolder.iv_image_icon.setImageResource(R.drawable.bg_item)
                val image = listEntity.image
                val small = image.small
                if (small != null && small.size > 0) {
                    x.image().bind(viewHolder.iv_image_icon, small[0].toString())
                } else if (image.big.size > 0) {
                    x.image().bind(viewHolder.iv_image_icon, image.big[0])
                }
            }
            TYPE_TEXT -> //文字
                bindData(viewHolder, listEntity)
            TYPE_GIF -> { //gif
                bindData(viewHolder, listEntity)
                Log.i(TAG, "mediaItem.getGif().getImages().get(0)" + listEntity.gif.images[0])
                Glide.with(context).load(listEntity.gif.images[0])
                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                    .into(viewHolder.iv_image_gif)
            }
            TYPE_AD -> { //软件广告
            }
        }

        //设置文本
        viewHolder.tv_context.text = listEntity.text
    }

    private fun initViewCommon(convertView: View, viewHolder: ViewHolder, itemViewType: Int) {
        when (itemViewType) {
            TYPE_VIDEO, TYPE_IMAGE, TYPE_TEXT, TYPE_GIF -> {
                //加载除开广告部分的公共部分视图
                //user info
                viewHolder.iv_headpic = convertView.findViewById(R.id.iv_headpic)
                viewHolder.tv_name = convertView.findViewById(R.id.tv_name)
                viewHolder.tv_time_refresh = convertView.findViewById(R.id.tv_time_refresh)
                viewHolder.iv_right_more = convertView.findViewById(R.id.iv_right_more)
                //bottom
                viewHolder.iv_video_kind = convertView.findViewById(R.id.iv_video_kind)
                viewHolder.tv_video_kind_text = convertView.findViewById(R.id.tv_video_kind_text)
                viewHolder.tv_shenhe_ding_number = convertView.findViewById(R.id.tv_shenhe_ding_number)
                viewHolder.tv_shenhe_cai_number = convertView.findViewById(R.id.tv_shenhe_cai_number)
                viewHolder.tv_posts_number = convertView.findViewById(R.id.tv_posts_number)
                viewHolder.ll_download = convertView.findViewById(R.id.ll_download)
            }
        }

        //中间公共部分 -所有的都有
        viewHolder.tv_context = convertView.findViewById(R.id.tv_context)
    }

    private fun initView(viewHolder: ViewHolder, itemViewType: Int): View {
        //根据类型加载不同的布局
        return when (itemViewType) {
            TYPE_VIDEO -> { //视频
                val convertView = View.inflate(context, R.layout.all_video_item, null)
                //在这里实例化特有的
                viewHolder.tv_play_nums = convertView.findViewById(R.id.tv_play_nums)
                viewHolder.tv_video_duration = convertView.findViewById(R.id.tv_video_duration)
                viewHolder.iv_commant = convertView.findViewById(R.id.iv_commant)
                viewHolder.tv_commant_context = convertView.findViewById(R.id.tv_commant_context)
                viewHolder.jcv_videoplayer = convertView.findViewById(R.id.jcv_videoplayer)
                convertView
            }
            TYPE_IMAGE -> { //图片
                val convertView = View.inflate(context, R.layout.all_image_item, null)
                viewHolder.iv_image_icon = convertView.findViewById(R.id.iv_image_icon)
                convertView
            }
            TYPE_TEXT -> //文字
                View.inflate(context, R.layout.all_text_item, null)
            TYPE_GIF -> { //gif
                val convertView = View.inflate(context, R.layout.all_gif_item, null)
                viewHolder.iv_image_gif = convertView.findViewById(R.id.iv_image_gif)
                convertView
            }
            TYPE_AD -> { //软件广告
                val convertView = View.inflate(context, R.layout.all_ad_item, null)
                viewHolder.btn_install = convertView.findViewById(R.id.btn_install)
                viewHolder.iv_image_icon = convertView.findViewById(R.id.iv_image_icon)
                convertView
            }
            else -> View.inflate(context, R.layout.all_text_item, null)
        }
    }

    private fun bindData(viewHolder: ViewHolder, mediaItem: NetAudioBean.ListBean) {
        val u = mediaItem.u
        val header = u?.header
        if (header != null && header[0] != null) {
            x.image().bind(viewHolder.iv_headpic, header[0])
        }
        if (u != null && u.name != null) {
            viewHolder.tv_name.text = u.name + ""
        }

        viewHolder.tv_time_refresh.text = mediaItem.passtime

        //设置标签
        val tagsEntities = mediaItem.tags
        if (tagsEntities != null && tagsEntities.size > 0) {
            val buffer = StringBuffer()
            for (i in tagsEntities.indices) {
                buffer.append(tagsEntities[i].name + " ")
            }
            viewHolder.tv_video_kind_text.text = buffer.toString()
        }

        //设置点赞，踩,转发
        viewHolder.tv_shenhe_ding_number.text = mediaItem.up
        viewHolder.tv_shenhe_cai_number.text = mediaItem.down.toString()
        viewHolder.tv_posts_number.text = mediaItem.forward.toString()
    }

    private class ViewHolder {
        //user_info
        lateinit var iv_headpic: ImageView
        lateinit var tv_name: TextView
        lateinit var tv_time_refresh: TextView
        lateinit var iv_right_more: ImageView

        //bottom
        lateinit var iv_video_kind: ImageView
        lateinit var tv_video_kind_text: TextView
        lateinit var tv_shenhe_ding_number: TextView
        lateinit var tv_shenhe_cai_number: TextView
        lateinit var tv_posts_number: TextView
        lateinit var ll_download: LinearLayout

        //中间公共部分 -所有的都有
        lateinit var tv_context: TextView

        //Video
        lateinit var tv_play_nums: TextView
        lateinit var tv_video_duration: TextView
        lateinit var iv_commant: ImageView
        lateinit var tv_commant_context: TextView
        lateinit var jcv_videoplayer: JzvdStd

        //Image
        lateinit var iv_image_icon: ImageView

        //Gif
        lateinit var iv_image_gif: GifImageView

        //软件推广
        lateinit var btn_install: Button
    }

    companion object {
        private val TAG = NetAudioAdapter::class.java.simpleName

        /**
         * 视频
         */
        private const val TYPE_VIDEO = 0

        /**
         * 图片
         */
        private const val TYPE_IMAGE = 1

        /**
         * 文字
         */
        private const val TYPE_TEXT = 2

        /**
         * GIF图片
         */
        private const val TYPE_GIF = 3

        /**
         * 软件推广
         */
        private const val TYPE_AD = 4
    }
}
