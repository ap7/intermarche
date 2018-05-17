package com.intermarche.moninter.ui.utils

import android.content.res.ColorStateList

typealias Color = Int
fun Color.toColorStateList(): ColorStateList = ColorStateList.valueOf(this)