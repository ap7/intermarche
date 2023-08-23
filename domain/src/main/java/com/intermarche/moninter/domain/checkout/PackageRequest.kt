package com.intermarche.moninter.domain.checkout

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class PackageRequest(
    val id: String,
    val catalog: CartType?,
    val leadTimeToShip: Int?,
    val quantity: String?,
    val selectedShippingType: String,
    val price: Double?,
) : Parcelable
