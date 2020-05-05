package com.intermarche.moninter.ui.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ItemTouchHelper.Callback
import androidx.recyclerview.widget.ItemTouchHelper.SimpleCallback
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.R.dimen

class SwipeLeftRightCallbacks(context: Context,
                              private val leftImageRes: Int,
                              private val rightImageRes: Int,
                              private val onLeftSwipe: (Int) -> Unit,
                              private val onRightSwipe: (Int) -> Unit,
                              private val swipeRefreshLayout: SwipeRefreshLayout? = null) : Callback() {
    private val iconLeft = context.getDrawable(leftImageRes)
    private val iconRight = context.getDrawable(rightImageRes)
    private val drawableHeight = context.resources.getDimensionPixelSize(dimen.swipe_dismiss_trash_icon_height)
    private val drawableWidth = context.resources.getDimensionPixelSize(dimen.swipe_dismiss_trash_icon_width)
    private val hMargins = context.resources.getDimensionPixelSize(dimen.swipe_dismiss_trash_icon_hmargins)
    private val bgRect = Rect()
    private val bgEditPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.map_pin_store)
    }
    private val bgDeletePaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.intermarche_red)
    }

    override fun onMove(recyclerView: RecyclerView, viewHolder: ViewHolder, target: ViewHolder): Boolean {
        return false
    }

    override fun onSwiped(viewHolder: ViewHolder, direction: Int) {
        when (direction) {
            ItemTouchHelper.LEFT -> onLeftSwipe(viewHolder.adapterPosition)
            ItemTouchHelper.RIGHT -> onRightSwipe(viewHolder.adapterPosition)
        }
    }

    override fun getMovementFlags(recyclerView: RecyclerView, viewHolder: ViewHolder): Int {
        return SimpleCallback.makeMovementFlags(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
    }

    override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
        if (actionState != ItemTouchHelper.ACTION_STATE_SWIPE) return

        val itemView = viewHolder.itemView
        val itemHeight = itemView.bottom - itemView.top

        // Draw the background
        itemView.getDrawingRect(bgRect)
        bgRect.offsetTo(itemView.left, itemView.top)

        // Calculate position of delete icon
        val iconTop: Int = itemView.top + (itemHeight - drawableHeight) / 2
        val iconBottom: Int = iconTop + drawableHeight
        val iconLeft: Int
        val iconRight: Int
        if (dX > 0) {
            iconLeft = itemView.left + hMargins
            iconRight = iconLeft + drawableWidth
            // Draw icon
            c.drawRect(bgRect, bgEditPaint)
            this.iconRight?.setBounds(iconLeft, iconTop, iconRight, iconBottom)
            this.iconRight?.draw(c)
        } else {
            iconLeft = itemView.right - hMargins - drawableWidth
            iconRight = itemView.right - hMargins
            // Draw icon
            c.drawRect(bgRect, bgDeletePaint)
            this.iconLeft?.setBounds(iconLeft, iconTop, iconRight, iconBottom)
            this.iconLeft?.draw(c)
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }

    override fun onSelectedChanged(viewHolder: ViewHolder?, actionState: Int) {
        super.onSelectedChanged(viewHolder, actionState);
        swipeRefreshLayout?.isEnabled = actionState != ItemTouchHelper.ACTION_STATE_SWIPE
    }
}
