package com.intermarche.moninter.utils.databinding

import android.databinding.BindingAdapter
import android.databinding.DataBindingUtil
import android.databinding.ViewDataBinding
import android.support.annotation.LayoutRes
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.intermarche.moninter.BR

@BindingAdapter("contentViewLayout", "contentModels", requireAll = true)
fun <VIEWMODEL> setViewAndModels(linearLayout: LinearLayout, @LayoutRes layoutRes: Int, models: List<VIEWMODEL>?) {
    linearLayout.apply {
        removeAllViews()
        models?.forEach { model ->
            val bindings = DataBindingUtil.inflate<ViewDataBinding>(LayoutInflater.from(context), layoutRes, this, false)
            bindings.setVariable(BR.model, model)
            addView(bindings.root)
        }
    }
}