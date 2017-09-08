package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.animation.Animation
import android.view.animation.Transformation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class StoreExpandableListHeaderLayout(context: Context?, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val icon by bindView<ImageView>(R.id.store_expandable_list_header_icon)
    private val title by bindView<TextView>(R.id.store_expandable_list_header_title)
    private val groupIndicator by bindView<ImageView>(R.id.store_expandable_list_header_group_indicator)
    var initialLayoutHeight = 0

//    init {
//            this.viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
//                override fun onGlobalLayout() {
//                    viewTreeObserver.removeOnGlobalLayoutListener(this)
//                }
//            })
//        }

    private var isExpanded: Boolean = false
        set(value) {
            field = value
            if (value) {
                groupIndicator.setImageResource(R.drawable.ic_keyboard_arrow_up)
            } else
                groupIndicator.setImageResource(R.drawable.ic_keyboard_arrow_down)
        }

    fun bind(iconResourceId: Int, title: String?) {
        icon.setImageResource(iconResourceId)
        if (title.isNullOrEmpty())
            return
        this.title.text = title
    }

    fun onExpandableHeaderClick(collapsibleView: LinearLayout) {
        if (isExpanded)
            collapse(collapsibleView)
        else
            expand(collapsibleView)
        isExpanded = !isExpanded
    }

    fun expand(v: View) {
        if (initialLayoutHeight < 2) initialLayoutHeight = v.height
        v.layoutParams.height = 0
        v.visibility = View.VISIBLE
        val a = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
                v.layoutParams.height = if (interpolatedTime == 1f)
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                else
                    (initialLayoutHeight * interpolatedTime).toInt()
                v.requestLayout()
            }

            override fun willChangeBounds(): Boolean {
                return true
            }
        }
        a.duration = (initialLayoutHeight / v.context.resources.displayMetrics.density).toLong()
        v.startAnimation(a)
    }

    fun collapse(v: View) {
        if (initialLayoutHeight == 0) initialLayoutHeight = v.height
        val a = object : Animation() {
            override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
                if (interpolatedTime == 1f) {
                    v.visibility = View.GONE
                } else {
                    v.layoutParams.height = initialLayoutHeight - (initialLayoutHeight * interpolatedTime).toInt()
                    v.requestLayout()
                }
            }

            override fun willChangeBounds(): Boolean {
                return true
            }
        }
        a.duration = (initialLayoutHeight / v.context.resources.displayMetrics.density).toLong()
        v.startAnimation(a)
    }

}