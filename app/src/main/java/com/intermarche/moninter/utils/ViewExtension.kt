package com.intermarche.moninter.utils

import android.view.View
import kotlin.LazyThreadSafetyMode.NONE

inline fun <reified T> View.findById(resId: Int): T = findViewById(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> = lazy(NONE) { findViewById(viewId) as T }

