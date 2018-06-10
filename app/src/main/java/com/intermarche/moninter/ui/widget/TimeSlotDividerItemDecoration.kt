/*
 * Copyright (C) 2016 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


package com.intermarche.moninter.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.util.DisplayMetrics
import android.util.Log
import android.view.View

/**
 * DividerItemDecoration is a [RecyclerView.ItemDecoration] that can be used as a divider
 * between items of a [LinearLayoutManager].
 *
 *
 * <pre>
 * mDividerItemDecoration = new DividerItemDecoration(recyclerView.getContext());
 * recyclerView.addItemDecoration(mDividerItemDecoration);
</pre> *
 */
class TimeSlotDividerItemDecoration
/**
 * Creates a divider [RecyclerView.ItemDecoration] that can be used with a
 * [LinearLayoutManager].
 *
 * @param context Current context, it will be used to access resources.
 */
(context: Context) : RecyclerView.ItemDecoration() {

    private var mDivider: Drawable? = null

    private val mBounds = Rect()

    init {
        val a = context.obtainStyledAttributes(ATTRS)
        mDivider = a.getDrawable(0)
        if (mDivider == null) {
            Log.w(TAG, "@android:attr/listDivider was not set in the theme used for this " + "TimeSlotDividerItemDecoration. Please set that attribute all call setDrawable()")
        }
        a.recycle()
    }

    /**
     * Sets the [Drawable] for this divider.
     *
     * @param drawable Drawable that should be used as a divider.
     */
    fun setDrawable(drawable: Drawable) {
        mDivider = drawable
    }

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State?) {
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
            canvas.clipRect(left, parent.paddingTop, right,
                            parent.height - parent.paddingBottom)
        } else {
            left = 0
            right = parent.width
        }

        val childCount = parent.childCount
        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            if (isViewAtIndexHeader(i + 1, parent)) {
                parent.getDecoratedBoundsWithMargins(child, mBounds)
                val bottom = mBounds.bottom + Math.round(child.translationY)
                val top = bottom - mDivider!!.intrinsicHeight
                mDivider!!.setBounds(left, top, right, bottom)
                mDivider!!.draw(canvas)
            }
        }
        canvas.restore()
    }

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView,
                                state: RecyclerView.State?) {
        if (mDivider == null) {
            outRect.set(0, 0, 0, 0)
            return
        }
        val params = view.layoutParams as GridLayoutManager.LayoutParams
        params.spanSize
        var paddingBottom = mDivider!!.intrinsicHeight
        val nextViewPosition = parent.getChildAdapterPosition(view) + 1
        /*if (!isViewHeader(view, parent) &&
                isViewAtIndexHeader(nextViewPosition, parent)) {
            paddingBottom += convertDpToPixel(view.context, 19)
        }*/
        outRect.set(0, 0, 0, paddingBottom)
    }

    private fun convertDpToPixel(context: Context, dp: Int): Int {
        val metrics = context.resources.displayMetrics
        return dp * metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT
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


    private fun isViewHeader(view: View, parent: RecyclerView): Boolean {
        val spanCount = (parent.layoutManager as GridLayoutManager).spanCount
        val params = view.layoutParams as GridLayoutManager.LayoutParams
        return params.spanSize == spanCount
    }

    companion object {

        private val TAG = "TimeSlotDividerItem"
        private val ATTRS = intArrayOf(android.R.attr.listDivider)
    }
}
