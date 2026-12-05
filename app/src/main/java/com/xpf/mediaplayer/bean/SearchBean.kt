package com.xpf.mediaplayer.bean

/**
 * Created by Vance on 2016/10/10.
 * Function:搜索的数据
 *
 * 注意：字段名必须与 JSON 一致，Gson 通过字段名反射赋值。
 */
class SearchBean {

    var flag: String? = null
    var pageNo: String? = null
    var pageSize: String? = null
    var wd: String? = null
    var total: String? = null
    var items: List<ItemsEntity> = emptyList()

    class ItemsEntity {
        var itemID: String? = null
        var itemTitle: String? = null
        var itemType: String? = null
        var detailUrl: String? = null
        var pubTime: String? = null
        var keywords: String? = null
        var category: String? = null
        var guid: String? = null
        var videoLength: String? = null
        var source: String? = null
        var brief: String? = null
        var photoCount: String? = null
        var sub_column_id: String? = null
        var datecheck: String? = null
        var itemImage: ItemImageEntity? = null

        class ItemImageEntity {
            var imgUrl1: String? = null
        }
    }
}
