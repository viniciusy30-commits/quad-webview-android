package com.replit.quadwebview

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.ScrollView

/**
 * Lets a page consume vertical gestures while it can still scroll. Once the
 * touched WebView reaches its edge, the outer list can scroll to the next row.
 */
class WebAwareScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ScrollView(context, attrs, defStyleAttr) {

    private var downY = 0f
    private var touchedWebView: WebView? = null

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            downY = event.y
            touchedWebView = findWebViewAt(
                getChildAt(0),
                event.x + scrollX,
                event.y + scrollY,
            )
        }

        val intercept = super.onInterceptTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_MOVE && intercept) {
            val direction = when {
                event.y > downY -> -1
                event.y < downY -> 1
                else -> 0
            }
            if (direction != 0 && touchedWebView?.canScrollVertically(direction) == true) {
                return false
            }
        }

        if (event.actionMasked == MotionEvent.ACTION_UP ||
            event.actionMasked == MotionEvent.ACTION_CANCEL
        ) {
            touchedWebView = null
        }
        return intercept
    }

    private fun findWebViewAt(view: View?, x: Float, y: Float): WebView? {
        if (view == null || x < 0f || y < 0f || x >= view.width || y >= view.height) {
            return null
        }
        if (view is WebView) return view
        if (view !is ViewGroup) return null

        for (index in view.childCount - 1 downTo 0) {
            val child = view.getChildAt(index)
            val childX = x + view.scrollX - child.left
            val childY = y + view.scrollY - child.top
            if (childX >= 0f && childY >= 0f &&
                childX < child.width && childY < child.height
            ) {
                findWebViewAt(child, childX, childY)?.let { return it }
            }
        }
        return null
    }
}
