package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.cart.ShoppingCart
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class CheckoutConflicts(
    val invalidAdvantagesProducts: List<String> = emptyList(),
    val unavailableProducts: List<String> = emptyList(),
    val noStockProducts: List<String> = emptyList(),
    val stockChanged: List<String> = emptyList(),
    val unsynchronizedItems: List<String> = emptyList(),
    val maxVolumeExceeded: Int? = null,
    val exceededQuantities: List<ShoppingCart.Item> = emptyList(),
    val servicePromoUnavailable: List<String>? = null,
) : Parcelable
