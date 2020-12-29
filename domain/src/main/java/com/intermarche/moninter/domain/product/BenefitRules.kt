package com.intermarche.moninter.domain.product

val BundleDiscount.paidUnits: Int
    get() {
        if (type != BundleDiscount.Type.UNIT) throw IllegalStateException("Can only apply on unit bundle discounts")
        return bundleSize - (value ?: amount).toInt()
    }

val BundleDiscount.freeUnits: Int
    get() {
        if (type != BundleDiscount.Type.UNIT) throw IllegalStateException("Can only apply on unit bundle discounts")
        return (value ?: amount).toInt()
    }
