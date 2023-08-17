package com.intermarche.moninter

import com.intermarche.moninter.utils.BuildConfig

fun isPtFlavor(): Boolean = BuildConfig.FLAVOR == "pt"
fun isFrFlavor(): Boolean = BuildConfig.FLAVOR == "fr"
