package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.cart.PreOrderStatus
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ShoppingCartSummary(
    val price: Double,
    val itemCount: Int,
    val valorization: PreOrderStatus? = null,
) : Parcelable
