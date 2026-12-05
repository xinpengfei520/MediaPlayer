package com.xpf.mediaplayer.bean

/**
 * Created by Vance on 2016/9/28.
 * Function : NetAudioBean
 *
 * 注意：字段名必须与 JSON 一致，Gson 通过字段名反射赋值。
 * 所有属性都带默认值，保证 Gson 可调用无参构造器。
 */
class NetAudioBean {

    var info: InfoBean? = null
    var list: List<ListBean> = emptyList()

    class InfoBean {
        var count: Int = 0
        var np: Int = 0
    }

    class ListBean {
        var status: Int = 0
        var comment: String? = null
        var cate: String? = null
        var bookmark: String? = null
        var text: String? = null
        var is_best: Int = 0
        var gif: GifBean = GifBean()
        var up: String? = null
        var share_url: String? = null
        var down: Int = 0
        var forward: Int = 0
        var u: UBean? = null
        var passtime: String? = null
        var type: String? = null
        var id: String? = null
        var video: VideoBean? = null
        var image: ImageBean = ImageBean()
        var top_comment: TopCommentBean? = null
        var tags: List<TagsBean>? = null
        var top_comments: List<TopCommentsBean>? = null

        class GifBean {
            var width: Int = 0
            var height: Int = 0
            var images: List<String> = emptyList()
            var gif_thumbnail: List<String>? = null
            var download_url: List<String>? = null
        }

        class UBean {
            var relationship: Int = 0
            var uid: String? = null
            var is_vip: Boolean = false
            var is_v: Boolean = false
            var room_url: String? = null
            var room_name: String? = null
            var room_role: String? = null
            var room_icon: String? = null
            var name: String? = null
            var header: List<String>? = null
        }

        class VideoBean {
            var playfcount: Int = 0
            var height: Int = 0
            var width: Int = 0
            var duration: Int = 0
            var playcount: Int = 0
            var video: List<String>? = null
            var download: List<String>? = null
            var thumbnail: List<String>? = null
            var thumbnail_small: List<String>? = null
        }

        class ImageBean {
            var height: Int = 0
            var width: Int = 0
            var medium: List<*>? = null
            var big: List<String> = emptyList()
            var download_url: List<String>? = null
            var small: List<*>? = null
            var thumbnail_small: List<String>? = null
        }

        class TopCommentBean {
            var voicetime: Int = 0
            var status: Int = 0
            var hate_count: Int = 0
            var cmt_type: String? = null
            var precid: Int = 0
            var content: String? = null
            var like_count: Int = 0
            var u: UBeanX? = null
            var preuid: Int = 0
            var passtime: String? = null
            var voiceuri: String? = null
            var id: Int = 0

            class UBeanX {
                var uid: String? = null
                var is_vip: Boolean = false
                var room_url: String? = null
                var sex: String? = null
                var room_name: String? = null
                var room_role: String? = null
                var room_icon: String? = null
                var name: String? = null
                var header: List<String>? = null
            }
        }

        class TagsBean {
            var post_number: Int = 0
            var image_list: String? = null
            var forum_sort: Int = 0
            var forum_status: Int = 0
            var id: Int = 0
            var info: String? = null
            var name: String? = null
            var colum_set: Int = 0
            var tail: String? = null
            var sub_number: Int = 0
            var display_level: Int = 0
        }

        class TopCommentsBean {
            var voicetime: Int = 0
            var status: Int = 0
            var hate_count: Int = 0
            var cmt_type: String? = null
            var precid: Int = 0
            var content: String? = null
            var like_count: Int = 0
            var u: UBeanXX? = null
            var preuid: Int = 0
            var passtime: String? = null
            var voiceuri: String? = null
            var id: Int = 0

            class UBeanXX {
                var uid: String? = null
                var is_vip: Boolean = false
                var room_url: String? = null
                var sex: String? = null
                var room_name: String? = null
                var room_role: String? = null
                var room_icon: String? = null
                var name: String? = null
                var header: List<String>? = null
            }
        }
    }
}
