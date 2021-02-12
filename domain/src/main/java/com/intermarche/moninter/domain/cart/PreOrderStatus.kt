package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import kotlinx.android.parcel.Parcelize

@Parcelize
data class PreOrderStatus(
        val totalLoyaltyBenefit: Double?,
        val totalDiscount: Double?,
        val animations: List<ShopAnimation>?,
        val collectors: List<Collector> = emptyList()) : Parcelable

