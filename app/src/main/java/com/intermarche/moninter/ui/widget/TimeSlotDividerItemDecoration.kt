package com.intermarche.moninter.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TimeSlotDividerItemDecoration(context: Context) : RecyclerView.ItemDecoration() {

    private var mDivider: Drawable? = null

    private val mBounds = Rect()

    init {
        val a = context.obtainStyledAttributes(ATTRS)
        mDivider = a.getDrawable(0)
        if (mDivider == null) {
            Log.w(
                TAG,
                "@android:attr/listDivider was not set in the theme used for this " + "TimeSlotDividerItemDecoration. Please set that attribute all call setDrawable()",
            )
        }
        a.recycle()
    }

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        if (parent.layoutManager == null || mDivider == null) {
            return
        }
        drawVertical(c, parent)
    }

    private fun drawVertical(canvas: Canvas, parent: RecyclerView) {
        canvas.save()
        val left: Int
        val right: Int

        if (parent.clipToPadding) {
            left = parent.paddingLeft
            right = parent.width - parent.paddingRight
            canvas.clipRect(
                left,
                parent.paddingTop,
                right,
                parent.height - parent.paddingBottom,
            )
        } else {
            left = 0
            right = parent.width
        }

        val childCount = parent.childCount
        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            if (isViewAtIndexHeader(i + 1, parent) || i == childCount - 1) {
                parent.getDecoratedBoundsWithMargins(child, mBounds)
                val bottom = mBounds.bottom + Math.round(child.translationY)
                val top = bottom - mDivider!!.intrinsicHeight
                mDivider!!.setBounds(left, top, right, bottom)
                mDivider!!.draw(canvas)
            }
        }
        canvas.restore()
    }

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State,
    ) {
        if (mDivider == null) {
            outRect.set(0, 0, 0, 0)
            return
        }
        val params = view.layoutParams as GridLayoutManager.LayoutParams
        params.spanSize
        outRect.set(0, 0, 0, mDivider!!.intrinsicHeight)
    }

    private fun isViewAtIndexHeader(index: Int, parent: RecyclerView): Boolean {
        val spanCount = (parent.layoutManager as GridLayoutManager).spanCount
        val spanSize = parent.getItemSpanAt(index)
        return spanSize == spanCount
    }

    private fun RecyclerView.getItemSpanAt(index: Int): Int {
        return getChildAt(index)?.let {
            val params = it.layoutParams as GridLayoutManager.LayoutParams
            params.spanSize
        } ?: 0
    }

    private fun RecyclerView.isItemAtLast(index: Int): Boolean {
        return getChildAt(index + 1) == null
    }

    companion object {

        private val TAG = "TimeSlotDividerItem"
        private val ATTRS = intArrayOf(android.R.attr.listDivider)
    }
}
