package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


@Parcelize
data class CheckoutConflicts(
        val invalidAdvantagesProducts: ArrayList<String> = ArrayList(),
        val unavailableProducts: ArrayList<String> = ArrayList(),
        val noStockProducts: ArrayList<String> = ArrayList(),
        val stockChanged:ArrayList<String> = ArrayList()) : Parcelable
