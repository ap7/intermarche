package com.intermarche.moninter.ui.utils.databinding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.intermarche.moninter.utils.forEachChild

/**
 * Autobind a list of views inside a ViewGroup (like a LinearLayout, a GridView, ...)
 */
@BindingAdapter("autobind", "onItemClick", requireAll = false)
fun autobindViewModels(viewGroup: ViewGroup, contentModels: List<AutobindedViewModel>?, itemClickListener: OnItemClickListener<AutobindedViewModel>?) {
    viewGroup.apply {
        post {
            removeAllViews()
        }
        post {
            contentModels?.forEach { model ->
                val bindings = DataBindingUtil.inflate<ViewDataBinding>(
                        LayoutInflater.from(context), model.layout, this, false)
                bindings.setVariable(model.variable, model)
                itemClickListener?.let { itemClickListener ->
                    bindings.root.setOnClickListener {
                        itemClickListener.onItemClick(model)
                    }
                }
                addView(bindings.root)
            }
        }
    }
}

/**
 * Set selected the direct child with the specified [selectedChildTag],
 * and set deselected the other children.
 */
@BindingAdapter("selectedChildTag")
fun selectedChildTag(viewGroup: ViewGroup, selectedChildTag: Any?) {
    viewGroup.forEachChild {
        it.isSelected = it.tag == selectedChildTag
    }
}

@BindingAdapter("bindView")
fun setView(viewGroup: ViewGroup, view: View) {
    viewGroup.addView(view)
}
