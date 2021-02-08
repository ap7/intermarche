package com.intermarche.moninter.ui.utils.databinding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.intermarche.moninter.utils.forEachChild

/**
 * Autobind a list of views inside a ViewGroup (like a LinearLayout, a GridView, ...)
 */
@BindingAdapter("autobind")
fun autobindViewModels(viewGroup: ViewGroup, contentModels: List<AutobindedViewModel>?) {
    viewGroup.apply {
        removeAllViews()
        contentModels?.forEach { model ->
            val bindings = DataBindingUtil.inflate<ViewDataBinding>(
                    LayoutInflater.from(context), model.layout, this, false)
            bindings.setVariable(model.variable, model)
            addView(bindings.root)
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
