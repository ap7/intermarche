package com.intermarche.moninter.domain

val Product.isAvailable: Boolean
    get() = stock ?: 0 > 0
