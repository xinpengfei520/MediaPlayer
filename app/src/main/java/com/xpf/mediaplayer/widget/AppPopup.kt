package com.xpf.mediaplayer.widget

import android.content.Context
import android.graphics.Color
import androidx.core.content.ContextCompat
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.xpf.mediaplayer.R
import razerdp.basepopup.BasePopupWindow

/**
 * 项目统一弹窗入口，基于 BasePopup，禁止业务代码直接使用系统 AlertDialog。
 */
private class SimplePopup(context: Context) : BasePopupWindow(context)

object AppPopup {

    private val MASK_COLOR = Color.parseColor("#66000000")

    fun confirm(
        context: Context,
        title: CharSequence?,
        message: CharSequence?,
        positive: String = context.getString(R.string.common_ok),
        negative: String? = context.getString(R.string.common_cancel),
        cancelable: Boolean = true,
        onPositive: () -> Unit,
        onNegative: (() -> Unit)? = null
    ): BasePopupWindow {
        val popup = SimplePopup(context)
        popup.setContentView(R.layout.popup_app_dialog)
        popup.setPopupGravity(Gravity.CENTER)
        popup.setBackgroundColor(MASK_COLOR)
        popup.setOutSideDismiss(cancelable)
        popup.setBackPressEnable(cancelable)

        val titleView = popup.findViewById<TextView>(R.id.popup_title)
        titleView.text = title
        titleView.visibility = if (title.isNullOrEmpty()) View.GONE else View.VISIBLE

        val messageView = popup.findViewById<TextView>(R.id.popup_message)
        messageView.text = message
        messageView.visibility = if (message.isNullOrEmpty()) View.GONE else View.VISIBLE

        val negativeView = popup.findViewById<TextView>(R.id.popup_negative)
        val positiveView = popup.findViewById<TextView>(R.id.popup_positive)
        positiveView.text = positive
        positiveView.setOnClickListener {
            popup.dismiss()
            onPositive()
        }

        if (negative == null) {
            negativeView.visibility = View.GONE
            (positiveView.parent as? LinearLayout)?.getChildAt(1)?.visibility = View.GONE
        } else {
            negativeView.text = negative
            negativeView.setOnClickListener {
                popup.dismiss()
                onNegative?.invoke()
            }
        }

        popup.showPopupWindow()
        return popup
    }

    fun menu(
        context: Context,
        title: CharSequence?,
        items: List<String>,
        checkedIndex: Int = -1,
        onItem: (Int) -> Unit
    ): BasePopupWindow {
        val popup = SimplePopup(context)
        popup.setContentView(R.layout.popup_menu)
        popup.setPopupGravity(Gravity.CENTER)
        popup.setBackgroundColor(MASK_COLOR)
        popup.setOutSideDismiss(true)
        popup.setBackPressEnable(true)

        popup.findViewById<TextView>(R.id.popup_title).text = title

        val container = popup.findViewById<LinearLayout>(R.id.popup_items)
        items.forEachIndexed { index, text ->
            val row = LayoutInflater.from(context)
                .inflate(R.layout.item_popup_menu, container, false) as TextView
            row.text = if (index == checkedIndex) "✓  $text" else text
            if (index == checkedIndex) {
                row.setTextColor(ContextCompat.getColor(context, R.color.dialog_checked))
            }
            row.setOnClickListener {
                popup.dismiss()
                onItem(index)
            }
            container.addView(row)
        }

        val scroll = popup.findViewById<ScrollView>(R.id.popup_scroll)
        val height = dp(context, minOf(items.size * 48 + 8, 360))
        scroll.layoutParams = scroll.layoutParams.apply { this.height = height }

        popup.showPopupWindow()
        return popup
    }

    /**
     * 播放队列：点击跳转，上下箭头调整顺序。
     */
    fun queue(
        context: Context,
        title: CharSequence?,
        items: List<String>,
        checkedIndex: Int = -1,
        onItem: (Int) -> Unit,
        onMove: (Int, Int) -> Unit
    ): BasePopupWindow {
        val popup = SimplePopup(context)
        popup.setContentView(R.layout.popup_queue)
        popup.setPopupGravity(Gravity.CENTER)
        popup.setBackgroundColor(MASK_COLOR)
        popup.setOutSideDismiss(true)
        popup.setBackPressEnable(true)

        popup.findViewById<TextView>(R.id.popup_title).text = title

        val container = popup.findViewById<LinearLayout>(R.id.popup_items)
        items.forEachIndexed { index, text ->
            val row = LayoutInflater.from(context)
                .inflate(R.layout.item_popup_queue, container, false)
            val label = row.findViewById<TextView>(R.id.tv_queue_item)
            label.text = if (index == checkedIndex) "▶  $text" else text
            if (index == checkedIndex) {
                label.setTextColor(ContextCompat.getColor(context, R.color.dialog_checked))
            }
            label.setOnClickListener {
                popup.dismiss()
                onItem(index)
            }

            val up = row.findViewById<View>(R.id.btn_queue_up)
            val down = row.findViewById<View>(R.id.btn_queue_down)
            up.isEnabled = index > 0
            down.isEnabled = index < items.lastIndex
            up.alpha = if (up.isEnabled) 1f else 0.3f
            down.alpha = if (down.isEnabled) 1f else 0.3f
            up.setOnClickListener {
                popup.dismiss()
                onMove(index, index - 1)
            }
            down.setOnClickListener {
                popup.dismiss()
                onMove(index, index + 1)
            }
            container.addView(row)
        }

        val scroll = popup.findViewById<ScrollView>(R.id.popup_scroll)
        val height = dp(context, minOf(items.size * 48 + 8, 360))
        scroll.layoutParams = scroll.layoutParams.apply { this.height = height }

        popup.showPopupWindow()
        return popup
    }

    fun input(
        context: Context,
        title: CharSequence?,
        hint: CharSequence?,
        initial: String = "",
        positive: String = context.getString(R.string.common_ok),
        onPositive: (String) -> Unit
    ): BasePopupWindow {
        val popup = SimplePopup(context)
        popup.setContentView(R.layout.popup_input)
        popup.setPopupGravity(Gravity.CENTER)
        popup.setBackgroundColor(MASK_COLOR)
        popup.setOutSideDismiss(true)
        popup.setBackPressEnable(true)

        popup.findViewById<TextView>(R.id.popup_title).text = title
        val input = popup.findViewById<EditText>(R.id.popup_input)
        input.hint = hint
        input.setText(initial)
        input.setSelection(input.text.length)

        popup.findViewById<TextView>(R.id.popup_negative).setOnClickListener {
            popup.dismiss()
        }
        popup.findViewById<TextView>(R.id.popup_positive).apply {
            text = positive
            setOnClickListener {
                popup.dismiss()
                onPositive(input.text.toString())
            }
        }

        popup.showPopupWindow()
        return popup
    }

    private fun dp(context: Context, value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
    }
}
