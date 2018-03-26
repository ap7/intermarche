package com.intermarche.moninter.ui.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Paint.Style.FILL_AND_STROKE
import android.graphics.Rect
import android.support.v4.content.ContextCompat
import android.support.v7.widget.RecyclerView
import android.support.v7.widget.RecyclerView.ViewHolder
import android.support.v7.widget.helper.ItemTouchHelper
import android.support.v7.widget.helper.ItemTouchHelper.Callback
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.R.dimen
import com.intermarche.moninter.R.drawable

/**
 * [ItemTouchHelper.Callback] that can be added to a recyclerview in order to add material swipe to dismiss features to
 * the adapter.
 * @param context the wrapping application context
 * @param isDismissable a closure to be run in order to find out if an item is dismissable (based upon adapter position)
 * @param deleteItem a closure that will be invoked when the item is swiped away from the recycler. Note : the
 * action of removing the item from the recycler is not done automatically by this callback, the action has to be
 * performed inside the [deleteItem] action.
 */
class SwipeDismissCallbacks(context: Context,
                            private val isDismissable: (Int) -> Boolean,
                            private val deleteItem: (Int) -> Unit) : Callback() {

    private val dismissDrawable = context.getDrawable(drawable.ic_trash)
    private val drawableHeight = context.resources.getDimensionPixelSize(dimen.swipe_dismiss_trash_icon_height)
    private val drawableWidth = context.resources.getDimensionPixelSize(dimen.swipe_dismiss_trash_icon_width)
    private val hMargins = context.resources.getDimensionPixelSize(dimen.swipe_dismiss_trash_icon_hmargins)
    private val materialElevation = context.resources.getDimension(dimen.value_8dp)
    private val bgRect = Rect()
    private val bgPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.background_grey)
        style = FILL_AND_STROKE
    }

    override fun getMovementFlags(recyclerView: RecyclerView, viewHolder: ViewHolder): Int {
        return if (isDismissable(viewHolder.adapterPosition)) {
            makeMovementFlags(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
        } else {
            makeMovementFlags(0, 0)
        }
    }

    override fun onMove(recyclerView: RecyclerView, viewHolder: ViewHolder, target: ViewHolder): Boolean = false // Not handled

    override fun onSwiped(viewHolder: ViewHolder, direction: Int) {
        deleteItem(viewHolder.adapterPosition)
    }

    var latestElevatedItem: View? = null // sadly designed framework

    override fun onSelectedChanged(viewHolder: ViewHolder?, actionState: Int) {
        super.onSelectedChanged(viewHolder, actionState)
        latestElevatedItem?.animate()?.translationZ(0f)?.start()
        when (actionState) {
            ItemTouchHelper.ACTION_STATE_SWIPE -> {
                latestElevatedItem = viewHolder!!.itemView
                viewHolder.itemView.animate().translationZ(materialElevation).start()
            }
            ItemTouchHelper.ACTION_STATE_IDLE -> {
                latestElevatedItem = null
            }
        }
    }

    override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
        val itemView = viewHolder.itemView
        val itemHeight = itemView.bottom - itemView.top

        // Draw the background
        itemView.getDrawingRect(bgRect)
        bgRect.offsetTo(itemView.left, itemView.top)
        c.drawRect(bgRect, bgPaint)

        // Calculate position of delete icon
        val iconTop: Int
        val iconLeft: Int
        val iconRight: Int
        val iconBottom: Int
        if (dX > 0) {
            iconTop = itemView.top + (itemHeight - drawableHeight) / 2
            iconLeft = itemView.left + hMargins
            iconRight = iconLeft + drawableWidth
            iconBottom = iconTop + drawableHeight
        } else {
            iconTop = itemView.top + (itemHeight - drawableHeight) / 2
            iconLeft = itemView.right - hMargins - drawableWidth
            iconRight = itemView.right - hMargins
            iconBottom = iconTop + drawableHeight
        }

        // Draw the delete icon
        dismissDrawable.setBounds(iconLeft, iconTop, iconRight, iconBottom)
        dismissDrawable.draw(c)

        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}