package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


@Parcelize
data class CheckoutConflicts(
        val invalidAdvantagesProducts: List<String> = emptyList(),
        val unavailableProducts: List<String> = emptyList(),
        val noStockProducts: List<String> = emptyList(),
        val stockChanged: List<String> = emptyList(),
        val unsynchronizedItems: List<String> = emptyList(),
        val maxVolumeExceeded: Int? = null) : Parcelable
