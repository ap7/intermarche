package com.intermarche.moninter.domain.cart

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.cart.ShoppingCart.Collector
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.Product.LotType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime
import java.util.UUID

@Keep
sealed class SynchronizedItems {
    @Keep
    object Empty : SynchronizedItems()

    @Parcelize
    @Keep
    data class FilledSynchronizedItems(
        val lastSynchronizedDateTime: ZonedDateTime,
        val items: List<Item>,
        val totalLoyaltyCardBenefit: Double?,
        val totalDiscount: Double?,
        val acceptsSubstitution: Boolean,
        val amount: Double,
        val itemsCount: Int,
        val animations: List<ShopAnimation>?,
        val collectors: List<Collector> = emptyList(),
        val cartId: String? = null,
        val conflict: CheckoutConflicts? = null,
        val detailPaniers: DetailsPaniers? = null,
        val lotProductsList: List<LotProductItem>? = null,
        val carts: List<Cart>? = null,
        val isPresentAlcoholProduct: Boolean = false,
        val defaultPayments: List<Type>? = null,
    ) : SynchronizedItems(), Parcelable {
        fun hasMkp(): Boolean {
            return carts?.any { it.seller?.id != ITM_SELLER_ID } ?: false
        }

        fun getITMCart(): SynchronizedItems.Cart? {
            return carts?.firstOrNull { it.seller?.id == ITM_SELLER_ID }
        }
    }

    @Keep
    @Parcelize
    data class DetailsPaniers(
        val markertPlaceCart: CartInfo?,
        val pdvCar: CartInfo?,
    ) : Parcelable

    @Keep
    @Parcelize
    data class LotProductItem(
        val quantity: Int,
        val productId: String,
        val lotType: LotType,
    ) : Parcelable

    @Keep
    @Parcelize
    data class CartInfo(
        val montantTotalPanier: Double?,
        val nombreArticles: Int?,
        val valorisation: CartValorization?,
    ) : Parcelable

    @Keep
    @Parcelize
    data class CartValorization(
        val collectors: List<Collector>?,
        val montantTotalBRI: Double?,
        val montantTotalFID: Double?,
        val statutCalculBRI: String?,
        val statutCalculCollectors: String?,
        val statutCalculFID: String?,
    ) : Parcelable

    @Keep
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
        val seller: CartSeller,
        val conflict: CheckoutConflicts? = null,
        val delivery: Delivery? = null,
        val volume: Double,
    ) : Parcelable {
        val mkpStandardFreeDeliveryThresholdAmount: Double?
            get() = items.firstOrNull()?.product?.marketPlace?.delivery?.modes?.find {
                it.isStandard
            }?.freeDeliveryThresholdAmount
    }

    @Keep
    @Parcelize
    data class Valorization(
        val totalDiscount: Double?,
        val totalLoyaltyCardBenefit: Double?,
        val collectors: List<Collector>,
    ) : Parcelable

    @Keep
    @Parcelize
    data class CartSeller(
        val id: String,
        val name: String?,
        val amount: Double? = null,
    ) : Parcelable

    @Keep
    enum class CartType {
        PDV, MKP
    }

    @Keep
    @Parcelize
    data class Delivery(
        val catalog: CartType?,
        val timeSlots: DeliveryMethods?,
        val packages: List<Package>?,
    ) : Parcelable {
        @Parcelize
        @Keep
        data class Package(
            val id: UUID = UUID.randomUUID(),
            val leadTimeToShip: Int? = null,
            val totalDeliveryTime: Int? = null,
            val allowedShippingTypes: List<ShippingType>?,
            val pickedShippingType: ShippingType? = null,
            val items: List<PackageItem>,
        ) : Parcelable {
            @Parcelize
            @Keep
            data class ShippingType(
                val type: ShippingTypeEnum?,
                val name: String?,
                val price: Double?,
                val totalDeliveryTime: Int? = null,
            ) : Parcelable

            @Parcelize
            @Keep
            data class PackageItem(
                val id: String,
                val catalog: CartType?,
                val unitPrice: String?,
                val amount: Double?,
                val quantity: Int,
            ) : Parcelable
        }
    }
}

fun FilledSynchronizedItems.getTimeSlots() =
    carts?.firstOrNull { it.cartType == PDV }?.delivery?.timeSlots

fun FilledSynchronizedItems.getMkpDeliveries(): List<Deliveries.MkpDelivery>? {
    return carts?.filter {
        it.cartType == MKP
    }?.mapNotNull { cart ->
        cart.delivery?.packages?.let { packages ->
            Deliveries.MkpDelivery(
                cart = cart,
                packages = packages,
            )
        }
    }
}

@Keep
enum class ShippingTypeEnum(type: String) {
    // Retrait magasin (RETPDV)
    RETPDV("RETPDV"),

    // Express
    EXP("2"),

    // Au pied du domicile
    PDOM("3"),

    // Dans chambre de votre choix
    ETG("4"),

    // Standard
    STD("5"),
}
