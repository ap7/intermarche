package com.intermarche.moninter.domain

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class AddToCartRules(
        val addToCart: Boolean,
        val isApplicable: Boolean,
        val hasSamePrice: Boolean,
        val isInStock: Boolean,
        val isAvailableInStore: Boolean
): Parcelable