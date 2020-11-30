package com.intermarche.moninter.data.network.cart.newcart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationJson
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.product.Product.LotType
import org.threeten.bp.ZonedDateTime

class SynchronizeCartResponseJson {

    data class ShoppingCartJsonV2(
            @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime,
            @SerializedName("amount") val amount: Double,
            @SerializedName("animations") val animations: List<ShopAnimationJson>?,
            @SerializedName("valuation") val valorization: ValorizationJson?,
            @SerializedName("numberItems") val numberItems: Int,
            @SerializedName("metaData") val metaData: MetaDataJson? = null,
            @SerializedName("carts") val carts: List<CartJson>?) {

        data class CartJson(
                @SerializedName("id") val cartId: String?,
                @SerializedName("lots") val lotProductsList: List<ItemLotJson>? = null,
                @SerializedName("animations") val animations: List<ShopAnimationJson>?,
                @SerializedName("valuation") val valorization: ValorizationJson?,
                @SerializedName("items") val products: List<ItemJson>,
                @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean,
                @SerializedName("catalog") val cartType: CartType,
                @SerializedName("amount") val amount: Double,
                @SerializedName("numberItems") val numberItems: Int,
                @SerializedName("seller") val seller: CartSellerJson,
                @SerializedName("metaData") val metaData: MetaDataJson? = null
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
    }
}
