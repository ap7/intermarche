package com.intermarche.moninter.data.network.cart.newcart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.product.Product.LotType
import org.threeten.bp.ZonedDateTime

class SynchronizeCartResponseJson {

    data class ShoppingCartJsonV2(
            @SerializedName("id") val globalCartId: String? = null,
            @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime,
            @SerializedName("amount") val amount: Double,
            @SerializedName("animations") val animations: List<ShopAnimationJson>? = null,
            @SerializedName("valuation") val valorization: ValorizationJson? = null,
            @SerializedName("itemsNumber") val numberItems: Int,
            @SerializedName("metaData") val metaData: MetaDataJson? = null,
            @SerializedName("carts") val carts: List<CartJson>? = null) {

        data class CartJson(
                @SerializedName("id") val cartId: String? = null,
                @SerializedName("lots") val lotProductsList: List<ItemLotJson>? = null,
                @SerializedName("animations") val animations: List<ShopAnimationJson>? = null,
                @SerializedName("valuation") val valorization: ValorizationJson? = null,
                @SerializedName("items") val products: List<ItemJson>,
                @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean,
                @SerializedName("catalog") val cartType: CartType,
                @SerializedName("amount") val amount: Double,
                @SerializedName("itemsNumber") val numberItems: Int,
                @SerializedName("seller") val seller: CartSellerJson,
                @SerializedName("metaData") val metaData: MetaDataJson? = null,
                @SerializedName("delivery") val delivery: DeliveryJson? = null
        )

        data class CartSellerJson(
                @SerializedName("id") val id: String,
                @SerializedName("name") val name: String
        )

        data class ItemJson(
                @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean,
                @SerializedName("commentaire") val comment: String?,
                @SerializedName("amount") val price: Double?,
                @SerializedName("item") val product: ProductJson,
                @SerializedName("quantity") val quantity: Int)

        data class ItemLotJson(
                @SerializedName("quantity") val quantity: Int,
                @SerializedName("produitEan13") val productId: String,
                @SerializedName("typeLot") val typeLot: LotType
        )

        data class ValorizationJson(
                @SerializedName("discoutAmount") val totalDiscount: Double,
                @SerializedName("loyaltyAmount") val totalLoyaltyCardBenefit: Double,
                @SerializedName("discountStatus") val discountStatus: String?,
                @SerializedName("loyaltyStatus") val loyaltyStatus: String?,
                @SerializedName("collectors") val collectors: List<CollectorJson>)

        data class CollectorJson(
                @SerializedName("id") val collectorId: Int,
                @SerializedName("thumbnailLabel") val libelleCollector: String,
                @SerializedName("thumbnailNumber") val vignetteNumber: Int,
                @SerializedName("pictoCollector") val vignettePicto: String?)

        data class MetaDataJson(
                @SerializedName("valid") val valid: List<String>? = emptyList(),
                @SerializedName("invalid") val invalid: CheckoutConflictsJson
        )

        data class CheckoutConflictsJson(
                @SerializedName("avantage") val invalidAdvantagesProducts: List<String> = emptyList(),
                @SerializedName("unavailable") val unavailableProducts: List<String> = emptyList(),
                @SerializedName("stock") val noStockProducts: List<String> = emptyList(),
                @SerializedName("stockPartiel") val stockChanged: List<String> = emptyList())

        data class DeliveryJson(@SerializedName("catalog") val catalog: CartType?,
                                @SerializedName("timeSlots") val timeSlots: StoreDeliveryJson?,
                                @SerializedName("packages") val packages: List<PackageJson>?) {
            data class PackageJson(
                    @SerializedName("leadTimeToShip") val leadTimeToShip: String? = null,
                    @SerializedName("allowedShippingTypes") val allowedShippingTypes: List<ShippingTypeJson>?,
                    @SerializedName("items") val items: List<PackageItemJson>
            ) {
                data class ShippingTypeJson(@SerializedName("id") val id: String?,
                                            @SerializedName("name") val name: String?,
                                            @SerializedName("price") val price: Double?
                )

                data class PackageItemJson(@SerializedName("id") val id: String?,
                                           @SerializedName("catalog") val catalog: CartType?,
                                           @SerializedName("price") val price: String?,
                                           @SerializedName("amount") val amount: Double?,
                                           @SerializedName("quantity") val quantity: String?
                )
            }
        }
    }
}
