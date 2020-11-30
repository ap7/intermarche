package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.product.Product.LotType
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
            val collectors: List<Collector> = emptyList(),
            val cartId: String? = null,
            val conflict: CheckoutConflicts? = null,
            val detailPaniers: DetailsPaniers? = null,
            val lotProductsList: List<LotProductItem>? = null,
            val carts: List<Cart>? = null) : SynchronizedItems(), Parcelable

    @Parcelize
    data class DetailsPaniers(
            val markertPlaceCart: CartInfo?,
            val pdvCar: CartInfo?
    ) : Parcelable

    @Parcelize
    data class LotProductItem(
            val quantity: Int,
            val productId: String,
            val lotType: LotType
    ) : Parcelable

    @Parcelize
    data class CartInfo(
            val montantTotalPanier: Double?,
            val nombreArticles: Int?,
            val valorisation: CartValorization?
    ) : Parcelable

    @Parcelize
    data class CartValorization(
            val collectors: List<Collector>?,
            val montantTotalBRI: Double?,
            val montantTotalFID: Double?,
            val statutCalculBRI: String?,
            val statutCalculCollectors: String?,
            val statutCalculFID: String?
    ) : Parcelable

    @Parcelize
    data class Cart(
            val cartId: String?,
            val lotProductsList: List<LotProductItem>? = null,
            val animations: List<ShopAnimation>?,
            val valorization: Valorization?,
            val items: List<Item>,
            val acceptsSubstitution: Boolean,
            val cartType: CartType,
            val amount: Double,
            val numberItems: Int,
            val seller: CartSeller?,
            val conflict: CheckoutConflicts? = null
    ) : Parcelable

    @Parcelize
    data class Valorization(
            val totalDiscount: Double?,
            val totalLoyaltyCardBenefit: Double?,
            val collectors: List<Collector>) : Parcelable

    @Parcelize
    data class CartSeller(
            val id: String?,
            val name: String?
    ) : Parcelable

    enum class CartType {
        PDV, MKP
    }

}