package com.xpf.mediaplayer.bean

/**
 * Created by Vance on 2016/10/10.
 * Function :谈话信息的Bean
 */
class ConversationInfo(
    var askerText: String? = null, // 提问者数据
    var answerText: String? = null, // 回答者数据
    var imageID: Int = 0, // 回答者的数据, 可选
    var isAsker: Boolean = false // 当前是否是提问者
) {

    override fun toString(): String {
        return "ConversationInfo [askerText=$askerText, answerText=" +
                "$answerText, imageID=$imageID, isAsker=$isAsker]"
    }
}
