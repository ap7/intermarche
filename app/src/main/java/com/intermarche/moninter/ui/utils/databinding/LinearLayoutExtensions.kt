package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.databinding.DataBindingUtil
import android.databinding.ViewDataBinding
import android.support.annotation.LayoutRes
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.intermarche.moninter.BR

/**
 * Inject a list of views inside a LinearLayout.
 * Both `contentViewLayout` and `contentModels` are required for it to work :
 * @param contentViewLayout is the reference of the layout that will be inflated into the LinearLayout. It must be
 * databinding-enabled.
 * @param contentModels is the list of `ViewModel` that will be bound to the inflated layouts.
 * @param VIEWMODEL was kept generic, so no limitation is set for the implementation of the viewModel (a POJO will do)
 */
@BindingAdapter("contentViewLayout", "contentModels", requireAll = true)
fun <VIEWMODEL> setViewAndModels(linearLayout: LinearLayout, @LayoutRes contentViewLayout: Int, contentModels: List<VIEWMODEL>?) {
    linearLayout.apply {
        removeAllViews()
        contentModels?.forEach { model ->
            val bindings = DataBindingUtil.inflate<ViewDataBinding>(LayoutInflater.from(context), contentViewLayout, this, false)
            bindings.setVariable(BR.model, model)
            addView(bindings.root)
        }
    }
}


/**
 * Autobind a list of views inside a LinearLayout.
 */
@BindingAdapter("autobind")
fun autobindViewModels(linearLayout: LinearLayout, contentModels: List<AutobindedViewModel>?) {
    linearLayout.apply {
        removeAllViews()
        contentModels?.forEach { model ->
            val bindings = DataBindingUtil.inflate<ViewDataBinding>(LayoutInflater.from(context), model.layout, this, false)
            bindings.setVariable(model.variable, model)
            addView(bindings.root)
        }
    }
}
