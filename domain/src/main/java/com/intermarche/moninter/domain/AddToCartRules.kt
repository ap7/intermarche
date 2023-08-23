package com.intermarche.moninter.domain

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class AddToCartRules(
    val addToCart: Boolean,
    val isApplicable: Boolean,
    val hasSamePrice: Boolean,
    val isInStock: Boolean,
    val isAvailableInStore: Boolean,
) : Parcelable
