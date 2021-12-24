package com.intermarche.moninter.ui.utils.databinding

import android.view.View
import androidx.core.widget.NestedScrollView
import androidx.databinding.BindingAdapter

@BindingAdapter("scrollToChild")
fun scrollToChild(view: NestedScrollView, childId: Int) {
    view.findViewById<View>(childId)?.let { child ->
        view.smoothScrollTo(child.left, child.top)
    }
}
