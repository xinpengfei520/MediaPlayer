package com.xpf.mediaplayer.bean

/**
 * 语音识别结果实体。
 *
 * 注意：字段名必须与 JSON 一致，Gson 通过字段名反射赋值。
 */
class SpeechBean {

    var bg: String? = null
    var ed: String? = null
    var ls: String? = null
    var sn: String? = null
    var ws: List<WS> = emptyList()

    class WS {
        var bg: String? = null
        var cw: List<CW> = emptyList()
    }

    class CW {
        var sc: String? = null
        var w: String? = null
    }
}
