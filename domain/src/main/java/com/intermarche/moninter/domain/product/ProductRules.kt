package com.intermarche.moninter.domain.product

val Product.isAvailable: Boolean
    get() = !stockFlag || stock ?: 1 > 0
