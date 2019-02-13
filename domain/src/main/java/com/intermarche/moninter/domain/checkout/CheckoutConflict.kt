package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


@Parcelize
data class CheckoutConflicts(
        val invalidAdvantagesProducts: List<String>,
        val unavailableProducts: List<String>,
        val noStockProducts: List<String>) : Parcelable
