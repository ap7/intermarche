package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


@Parcelize
data class CheckoutConflicts(
        val invalidAdvantagesProducts: ArrayList<String>,
        val unavailableProducts: ArrayList<String>,
        val noStockProducts: ArrayList<String>) : Parcelable
