package com.intermarche.moninter.domain

val Product.isAvailable: Boolean
    get() = !stockFlag || stock ?: 1 > 0
