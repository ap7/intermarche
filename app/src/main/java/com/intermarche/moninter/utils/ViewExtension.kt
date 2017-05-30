package com.intermarche.moninter.utils

import android.view.View

inline fun <reified T> View.findById(resId: Int): T = findViewById(resId) as T
