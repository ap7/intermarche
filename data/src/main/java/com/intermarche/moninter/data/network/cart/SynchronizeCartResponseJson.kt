package com.intermarche.moninter.data.network.cart

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeJson
import com.intermarche.moninter.data.network.shopAnimations.ActionTypeUrlJson
import com.intermarche.moninter.data.network.shopAnimations.AnimationTypeJson
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationImageJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.product.Product.LotType
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import org.threeten.bp.ZonedDateTime

@Keep
class SynchronizeCartResponseJson {

    @Keep
    data class ShoppingCartJson(
        @SerializedName("id") val globalCartId: String? = null,
        @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime,
        @SerializedName("amount") val amount: Double,
        @SerializedName("animations") val animations: List<AnimationJson>? = null,
        @SerializedName("valuations") val valorization: ValorizationJson? = null,
        @SerializedName("itemsNumber") val numberItems: Int,
        @SerializedName("metaData") val metaData: MetaDataJson? = null,
        @SerializedName("carts") val carts: List<CartJson>? = null,
        @SerializedName("defaultPayments") val defaultPayments: List<DefaultPayment>? = null,
        @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null
    ) {

        @Keep
        data class DefaultPayment(@SerializedName("paymentType") val paymentType: String? = null)

        @Keep
        data class CartJson(
            @SerializedName("id") val cartId: String? = null,
            @SerializedName("lots") val lotProductsList: List<ItemLotJson>? = null,
            @SerializedName("animations") val animations: List<AnimationJson>? = null,
            @SerializedName("valuations") val valorization: ValorizationJson? = null,
            @SerializedName("items") val products: List<ItemJson>,
            @SerializedName("acceptSubstitution") val acceptsSubstitution: Boolean,
            @SerializedName("catalog") val cartType: CartType,
            @SerializedName("amount") val amount: Double,
            @SerializedName("itemsNumber") val numberItems: Int,
            @SerializedName("seller") val seller: CartSellerJson,
            @SerializedName("metaData") val metaData: MetaDataJson? = null,
            @SerializedName("delivery") val delivery: DeliveryJson? = null,
            @SerializedName("volume") val volume: Double
        )

        @Keep
        data class CartSellerJson(
            @SerializedName("id") val id: String,
            @SerializedName("name") val name: String
        )

        @Keep
        data class ItemJson(
            @SerializedName("acceptSubstitution") val acceptsSubstitution: Boolean,
            @SerializedName("comment") val comment: String?,
            @SerializedName("amount") val amount: Double?,
            @SerializedName("item") val product: ProductJson,
            @SerializedName("quantity") val quantity: Int,
            @SerializedName("modificationDate") val modificationDate: ZonedDateTime?
        )

        @Keep
        data class ItemLotJson(
            @SerializedName("quantity") val quantity: Int,
            @SerializedName(value = "produitEan13", alternate = ["ean"]) val productId: String,
            @SerializedName("typeLot") val typeLot: LotType
        )

        @Keep
        data class AnimationJson(
            @SerializedName("id") val id: Int,
            @SerializedName("title") val title: String?,
            @SerializedName("label") val text: String?,
            @SerializedName("footer") val footerText: String?,
            @SerializedName("order") val order: Int,
            @SerializedName("images") val images: List<ShopAnimationImageJson>,
            @SerializedName("actions") val actions: List<AnimationActionJson>?,
            @SerializedName("type") val type: AnimationTypeJson,
            @SerializedName("animations") val childAnimations: List<AnimationJson>?
        )

        @Keep
        data class AnimationActionJson(
            @SerializedName("redirectionType") val type: ActionTypeJson,
            @SerializedName("type") val typeActionUrl: ActionTypeUrlJson?,
            @SerializedName("redirectionValue") val value: String,
            @SerializedName("label") val text: String?
        )

        @Keep
        data class ValorizationJson(
            @SerializedName("discountAmount") val totalDiscount: Double?,
            @SerializedName("loyaltyAmount") val totalLoyaltyCardBenefit: Double?,
            @SerializedName("discountStatus") val discountStatus: String?,
            @SerializedName("loyaltyStatus") val loyaltyStatus: String?,
            @SerializedName("collectors") val collectors: List<CollectorJson>?
        )

        @Keep
        data class CollectorJson(
            @SerializedName("id") val collectorId: Int,
            @SerializedName("thumbnailLabel") val libelleCollector: String,
            @SerializedName("thumbnailNumber") val vignetteNumber: Int,
            @SerializedName("pictoCollector") val vignettePicto: String?
        )

        @Keep
        data class MetaDataJson(
            @SerializedName("invalid") val invalid: CheckoutConflictsJson?,
            @SerializedName("unsynchronized") val unsynchronized: CheckoutConflictsJson?
        )

        @Keep
        data class CheckoutConflictsJson(
            @SerializedName("advantages") val invalidAdvantagesProducts:
                List<InvalidCartItemJson> = emptyList(),
            @SerializedName("unavailables") val unavailableProducts:
                List<InvalidCartItemJson> = emptyList(),
            @SerializedName("stocks") val noStockProducts:
                List<InvalidCartItemJson> = emptyList(),
            @SerializedName("partialStocks") val stockChanged:
                List<InvalidCartItemJson> = emptyList(),
            @SerializedName("clientItems") val unsynchronizedClientItems:
                List<InvalidCartItemJson> = emptyList(),
            @SerializedName("volume") val volumeConflict:
                List<VolumeConflict> = emptyList(),
            @SerializedName("deliveryMethods") val deliveryMethods:
                List<InvalidDeliveryMethod> = emptyList(),
            @SerializedName("exceededQuantities") val exceededQuantities:
                List<InvalidCartItemJson> = emptyList(),
            @SerializedName("services") val services: List<ServiceConflictJson>? = null
        )

        @Keep
        data class InvalidDeliveryMethod(
            @SerializedName("items") val items: List<InvalidCartItemJson>?,
            @SerializedName("authorizedPaymentTypes") val authorizedPaymentTypes: List<String>?,
            @SerializedName("deliveryMethod") val deliveryMethod: String?
        )

        @Keep
        data class VolumeConflict(
            @SerializedName("deliveryTypeAuthorizedVolume") val deliveryTypeAuthorizedVolume:
                List<DeliveryTypeAuthorizedVolume> = emptyList()
        )

        @Keep
        data class DeliveryTypeAuthorizedVolume(
            @SerializedName("deliveryType") val deliveryType: DeliveryType?,
            @SerializedName("authorizedVolume") val authorizedVolume: Int?
        )

        @Keep
        data class ServiceConflictJson(
            @SerializedName("service") val service: String?,
            @SerializedName("catalog") val catalog: String?,
            @SerializedName("items") val items: List<String>?
        )

        @Keep
        data class InvalidCartItemJson(
            val itemId: String?,
            val images: List<String>?,
            val label: String?,
            val brand: String?,
            val conditioning: String?,
            val parentItemId: String?,
            val quantity: Int?,
            val catalog: CartType?,
            val requestedQuantity: Int?,
            val availableStock: Int?,
            val maximumAllowedQuantity: Int?
        )

        @Keep
        data class DeliveryJson(
            @SerializedName("catalog") val catalog: CartType?,
            @SerializedName("deliveryMethods") val timeSlots: StoreDeliveryJson?,
            @SerializedName("packages") val packages: List<PackageJson>?
        ) {
            @Keep
            data class PackageJson(
                @SerializedName("id") val id: String?,
                @SerializedName("leadTimeToShip") val leadTimeToShip: Int? = null,
                @SerializedName("allowedShippingTypes") val allowedShippingTypes:
                    List<ShippingTypeJson>?,
                @SerializedName("items") val items: List<PackageItemJson>
            ) {
                @Keep
                data class ShippingTypeJson(
                    @SerializedName("id") val id: String,
                    @SerializedName("name") val name: String?,
                    @SerializedName("price") val price: Double?,
                    @SerializedName("totalDeliveryTime") val totalDeliveryTime: Int? = null
                )

                @Keep
                data class PackageItemJson(
                    @SerializedName("id") val id: String,
                    @SerializedName("catalog") val catalog: CartType?,
                    @SerializedName("price") val price: String?,
                    @SerializedName("amount") val amount: Double?,
                    @SerializedName("quantity") val quantity: Int
                )
            }
        }
    }
}
