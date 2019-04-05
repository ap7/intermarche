package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.ZonedDateTime

sealed class SynchronizedItems {
    object Empty : SynchronizedItems()

    @Parcelize
    data class FilledSynchronizedItems(
            val lastSynchronizedDateTime: ZonedDateTime,
            val items: List<Item>,
            val totalLoyaltyCardBenefit: Double?,
            val totalDiscount: Double?,
            val acceptsSubstitution: Boolean,
            val amount: Double,
            val animations: List<ShopAnimation>?,
            val collectors: List<Collector> = emptyList()) : SynchronizedItems(),
            val invalid: CheckoutConflicts) : SynchronizedItems(), Parcelable

}