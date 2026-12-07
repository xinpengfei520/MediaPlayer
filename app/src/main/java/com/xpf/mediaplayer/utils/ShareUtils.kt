package com.xpf.mediaplayer.utils

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import java.util.ArrayList

/**
 * 分享本地媒体文件（通过 MediaStore content URI，避免 FileUriExposedException）。
 */
object ShareUtils {

    fun share(context: Context, items: List<MediaItem>, isVideo: Boolean) {
        val collection = if (isVideo) {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val uris = items.mapNotNull { item ->
            if (item.id <= 0) null else ContentUris.withAppendedId(collection, item.id)
        }
        if (uris.isEmpty()) {
            Toast.makeText(context, R.string.share_failed, Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE)
                    .putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList<Uri>(uris))
            }
            intent.type = if (isVideo) "video/*" else "audio/*"
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.share_title))
            )
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, R.string.share_failed, Toast.LENGTH_SHORT).show()
        }
    }
}
