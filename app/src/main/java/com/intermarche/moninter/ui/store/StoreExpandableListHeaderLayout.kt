package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.view.View
import android.view.animation.Animation
import android.view.animation.Transformation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class StoreExpandableListHeaderLayout(context: Context?, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val icon by bindView<ImageView>(R.id.store_expandable_list_header_icon)
    private val title by bindView<TextView>(R.id.store_expandable_list_header_title)
    private val groupIndicator by bindView<ImageView>(R.id.store_expandable_list_header_group_indicator)

    private var isExpanded: Boolean = true
        set(value) {
            field = value
            if (value) {
                groupIndicator.setImageResource(R.drawable.ic_keyboard_arrow_up)
            } else
                groupIndicator.setImageResource(R.drawable.ic_keyboard_arrow_down)
        }

    fun bind(iconResourceId: Int, titleResourceId: Int) {
        icon.setImageResource(iconResourceId)
        title.text = context.getText(titleResourceId)
    }

    fun onExpandableHeaderClick(collapsibleView: LinearLayout) {
        if (isExpanded)
//            collapsibleView.visibility = LinearLayout.GONE
        collapse(collapsibleView)
        else
//            collapsibleView.visibility = LinearLayout.VISIBLE
            expand(collapsibleView)
        isExpanded = !isExpanded
    }

    fun expand(v: View) {
        v.measure(android.widget.LinearLayout.LayoutParams.MATCH_PARENT, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT)
        val targtetHeight = v.measuredHeight

        v.layoutParams.height = 0
        v.visibility = View.VISIBLE
        val a = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
                v.layoutParams.height = if (interpolatedTime == 1f)
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                else
                    (targtetHeight * interpolatedTime).toInt()
                v.requestLayout()
            }

            override fun willChangeBounds(): Boolean {
                return true
            }
        }

        a.duration = (targtetHeight / v.context.resources.displayMetrics.density).toLong()
        v.startAnimation(a)
    }

    fun collapse(v: View) {
        val initialHeight = v.measuredHeight

        val a = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
                if (interpolatedTime == 1f) {
                    v.visibility = View.GONE
                } else {
                    v.layoutParams.height = initialHeight - (initialHeight * interpolatedTime).toInt()
                    v.requestLayout()
                }
            }

            override fun willChangeBounds(): Boolean {
                return true
            }
        }

        a.duration = (initialHeight / v.context.resources.displayMetrics.density).toLong()
        v.startAnimation(a)
    }

}