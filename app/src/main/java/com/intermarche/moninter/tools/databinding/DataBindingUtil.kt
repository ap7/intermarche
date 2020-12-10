package com.intermarche.moninter.tools.databinding

import android.app.Activity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import android.view.View
import com.intermarche.moninter.utils.unsafeLazy


inline fun <reified T : ViewDataBinding> Activity.bind(viewId: Int) : Lazy<T> = unsafeLazy {DataBindingUtil.bind<T>(findViewById<View>(viewId)) as T}
