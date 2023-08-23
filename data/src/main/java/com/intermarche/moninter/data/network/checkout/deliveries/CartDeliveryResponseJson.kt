package com.intermarche.moninter.data.network.checkout.deliveries

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.delivery.PartnerType
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

@Keep
data class CartDeliveryResponseJson(
    @SerializedName("synchronizeDateTime") val lastSynchronizedDate: ZonedDateTime,
    @SerializedName("amount") val amount: Double,
    @SerializedName("defaultPayments") val defaultPayments: List<DefaultPaymentJson>? = null,
    @SerializedName("itemsNumber") val numberItems: Int,
    @SerializedName("animations")
    val animations: List<SynchronizeCartResponseJson.ShoppingCartJson.AnimationJson>? = null,
    @SerializedName("valuations")
    val valuations: SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson? = null,
    @SerializedName("metaData") val metaData: MetaDataJson? = null,
    @SerializedName("carts") val carts: List<CartResponseJson>? = null,
) {
    @Keep
    data class DefaultPaymentJson(@SerializedName("paymentType") val paymentType: String? = null)

    @Keep
    data class CartResponseJson(
        @SerializedName("amount") val amount: Double,
        @SerializedName("itemsNumber") val numberItems: Int,
        @SerializedName("seller")
        val seller: SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson,
        @SerializedName("metaData") val metaData: MetaDataJson? = null,
        // ITM Only
        @SerializedName("lots")
        val lots: List<SynchronizeCartResponseJson.ShoppingCartJson.ItemLotJson>? = null,
        // ITM Only
        @SerializedName("animations")
        val animations: List<SynchronizeCartResponseJson.ShoppingCartJson.AnimationJson>? = null,
        // ITM Only
        @SerializedName("valuations")
        val valuations: SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson? = null,
        @SerializedName("items") val products: List<SynchronizeCartResponseJson.ShoppingCartJson.ItemJson>,

        // ITM Only
        @SerializedName("acceptSubstitution") val acceptsSubstitution: Boolean,

        // pviIncrement (?)
        // ITM Only
        @SerializedName("catalog") val catalog: CatalogType,
        // ITM Only
        @SerializedName("weight") val weight: Double,
        // ITM Only
        @SerializedName("volume") val volume: Double,
        // ITM Only
        @SerializedName("numberBins") val numberBins: Int,

        @SerializedName("delivery") val delivery: DeliveryJson? = null,
    )

    @Keep
    data class ItemJson(
        @SerializedName("id") val id: String?, // not null
        @SerializedName("itemParentId") val itemParentId: String?,
        @SerializedName("price") val price: Double?,
        @SerializedName("amount") val amount: Double?,
        @SerializedName("quantity") val quantity: Int?,
        @SerializedName("stock") val stock: Int?,
        @SerializedName("shippingPrice") val shippingPrice: Double?,
        @SerializedName("catalog") val catalog: SynchronizedItems.CartType?,
    )

    @Keep
    data class DeliveryJson(
        @SerializedName("catalog") val catalog: SynchronizedItems.CartType?,
        @SerializedName("deliveryMethods") val deliveryMethods: DeliveryMethodsJson?,
        @SerializedName("packages") val packages: List<PackageJson>?,
    )

    // DeliveryPDV
    @Keep
    data class DeliveryMethodsJson(
        @SerializedName("drive") val drive: CommonDeliveryMethodV2Json?,
        @SerializedName("drive24") val drive24: CommonDeliveryMethodV2Json?,
        @SerializedName("homeDelivery") val homeDelivery: CommonDeliveryMethodV2Json?,
        @SerializedName("storePickUp") val storePickup: CommonDeliveryMethodV2Json?,
        @SerializedName("loyaltyActivated") val loyaltyActivated: Boolean?,
        @SerializedName("discountCodeActivated") val discountCodeActivated: Boolean?,
    ) {
        @Keep
        data class CommonDeliveryMethodV2Json(
            @SerializedName("days") val days: List<CreneauxByJourV2Json>?,
            @SerializedName("maxVolumeEnabled") val maxVolumeEnabled: Boolean?,
            @SerializedName("maxVolume") val maxVolume: Double?,
            @SerializedName("deliveryType") val deliveryType: DeliveryType?, // Enum
            @SerializedName("serviceStatus") val serviceStatus: String?, // Enum
            @SerializedName("availablePaymentTypes")
            val availablePaymentTypes: List<AvailablePaymentTypeJson>?,
            @SerializedName("exceptionalPaymentTypes")
            val exceptionalPaymentTypes: List<AvailablePaymentTypeJson>?,
            @SerializedName("volumeCosts") val volumeCosts: Double?,
            @SerializedName("housingCosts") val housingCosts: Double?,
            @SerializedName("minimumOrderAmount") val minimumOrderAmount: Double?,
            @SerializedName("firstDeliveryMessage") val firstDeliveryMessage: String?,
            @SerializedName("smallCartThreshold") val smallCartThreshold: Int?,
            @SerializedName("bigCartThreshold") val bigCartThreshold: Int?,
            @SerializedName("smallCartNormalPricing") val smallCartNormalPricing: Double?,
            @SerializedName("normalCartNormalPricing") val normalCartNormalPricing: Double?,
            @SerializedName("bigCartNormalPricing") val bigCartNormalPricing: Double?,
            @SerializedName("smallCartEnhancedPricing") val smallCartEnhancedPricing: Double?,
            @SerializedName("normalCartEnhancedPricing") val normalCartEnhancedPricing: Double?,
            @SerializedName("bigCartEnhancedPricing") val bigCartEnhancedPricing: Double?,
            @SerializedName("smallCartPromoPricing") val smallCartPromoPricing: Double?,
            @SerializedName("normalCartPromoPricing") val normalCartPromoPricing: Double?,
            @SerializedName("bigCartPromoPricing") val bigCartPromoPricing: Double?,
            @SerializedName("housingExtraCostAmountEnabled") val housingExtraCostAmountEnabled: Boolean?,
            @SerializedName("housingExtraCostAmount") val housingExtraCostAmount: Double?,
            @SerializedName("floorType") val floorType: Int?,
            @SerializedName("volumeExtraCostAmountEnabled") val volumeExtraCostAmountEnabled: Boolean?,
            @SerializedName("volumeExtraCostAmount") val volumeExtraCostAmount: Double?,
            @SerializedName("providerMetaData") val providerMetaData: List<CarrierMetaData>? = null,
            @SerializedName("extraCostVolume") val extraCostVolume: Int?,
            @SerializedName("parkingMobileEnabled") val parkingMobileEnabled: Boolean?,
            @SerializedName("isMovingForThePlanet") val isMovingForThePlanet: Boolean?,
            @SerializedName("actif") val actif: Boolean?,
        )

        @Keep
        data class CreneauxByJourV2Json(
            @SerializedName("date") val date: String?,
            @SerializedName("timeSlots") val timeSlots: List<CreneauV2Json>?,
        )

        @Keep
        data class CreneauV2Json(
            @SerializedName("saleDepartments") val saleDepartments: List<DeliveryMethodJson.RayonJson>? = emptyList(),
            @SerializedName("deliveryTimeSlotStartDateTime") val deliveryTimeSlotStartDateTime: String?,
            @SerializedName("deliveryTimeSlotEndDateTime") val deliveryTimeSlotEndDateTime: String?,
            @SerializedName("deliveryTimeSlotEndDate") val deliveryTimeSlotEndDate: LocalDate?,
            @SerializedName("timeSlotId") val timeSlotId: Int,
            @SerializedName("periodType") val periodType: String?,
            @SerializedName("costs") val costs: Double?,
            @SerializedName("status") val status: String?,
            @SerializedName("costsOffered") val costsOffered: Boolean?,
            @SerializedName("minimumCosts") val minimumCosts: Double? = null,
            @SerializedName("deliveryProvider") val deliveryProvider: List<CreneauByHourCarrierDetailsJson>? = null,
        )

        @Keep
        data class CreneauByHourCarrierDetailsJson(
            @SerializedName("deliveryProviderId") val deliveryProviderId: String?,
            @SerializedName("privateData") val privateData: String?,
            @SerializedName("deliveryCost") val deliveryCost: DeliveryCostJson?,
        ) {
            @Keep
            data class DeliveryCostJson(
                @SerializedName("cost") val cost: Double?,
                @SerializedName("volumeExtraTax") val volumeExtraTax: Double?,
                @SerializedName("housingExtraTax") val housingExtraTax: Double?,
                @SerializedName("totalCost") val totalCost: Double?,
            )
        }

        @Keep
        data class AvailablePaymentTypeJson(
            @SerializedName("paymentMethod") val paymentMethod: String?,
            @SerializedName("paymentType") val paymentType: String?,
            @SerializedName("blockingOnOrderAmountEnabled") val isBlockingOrderAmount: Boolean?,
            @SerializedName("maxAmountOrder") val maxAmountOrder: Double?,
            @SerializedName("blockingOnFirstOrderAmountEnabled")
            val blockingOnFirstOrderAmountEnabled: Boolean?,
            @SerializedName("amountMaxFirstOrder") val amountMaxFirstOrder: Double?,
            @SerializedName("blockingAmountAlcoholEnabled") val blockingAmountAlcoholEnabled: Boolean?,
            @SerializedName("maxAmountAlcohol") val maxAmountAlcohol: Double?,
            @SerializedName("availableCards") val paymentCardsList: List<String>?,
            @SerializedName("exceptionalPayment") val exceptionalPayment: Boolean,
        )

        @Keep
        data class CarrierMetaData(
            @SerializedName("id") val id: String,
            @SerializedName("logoUrl") val logoUrl: String?,
            @SerializedName("desktopLabel") val desktopLabel: String?,
            @SerializedName("mobileLabel") val mobileLabel: String?,
            @SerializedName("desktopDescription") val desktopDescription: String?,
            @SerializedName("mobileDescription") val mobileDescription: String?,
            @SerializedName("providerType") val providerType: PartnerType?, // ENum ?
        )
    }

    // MKP delivery
    @Keep
    data class PackageJson(
        @SerializedName("leadTimeToShip") val leadTimeToShip: Int? = null,
        @SerializedName("allowedShippingTypes") val allowedShippingTypes: List<AllowedShippingTypeJson>?,
        @SerializedName("items") val items: List<ItemJson>?,
    ) {
        @Keep
        data class AllowedShippingTypeJson(
            @SerializedName("id") val id: String, // ENUM (!!)
            @SerializedName("name") val name: String?,
            @SerializedName("price") val price: Double?,
            @SerializedName("deliveryTime") val deliveryTime: Int?,
            @SerializedName("totalDeliveryTime") val totalDeliveryTime: Int? = null,
            @SerializedName("earliestDays") val earliestDays: Int?,
            @SerializedName("latestDays") val latestDays: Int?,
        )
    }

    @Keep
    data class MetaDataJson(
        @SerializedName("invalid") val invalid: InvalidJson?,
        @SerializedName("unsynchronized") val unsynchronized: UnsynchronizedcartJson?,
    ) {
        @Keep
        data class InvalidJson(
            @SerializedName("advantages") val advantages: List<InvalidItemJson>?,
            @SerializedName("unavailables") val unavailables: List<InvalidItemJson>?,
            @SerializedName("stocks") val stocks: List<InvalidItemJson>?,
            @SerializedName("partialStocks") val partialStocks: List<InvalidItemJson>?,
            @SerializedName("salesDepartments") val salesDepartments: List<SaleDepartmentJson>?,
            @SerializedName("volume") val volume: List<VolumeJson>?,
            @SerializedName("services") val services: List<ServiceJson>?,
            @SerializedName("deliveryMethods") val deliveryMethods: List<InvalidDeliveryMethodJson>?,
        )

        @Keep
        data class InvalidItemJson(
            @SerializedName("itemId") val itemId: String?,
            @SerializedName("parentItemId") val parentItemId: String?,
            @SerializedName("catalog") val catalog: SynchronizedItems.CartType?,
            @SerializedName("requestedQuantity") val requestedQuantity: Int?,
            @SerializedName("availableStock") val availableStock: Int?,
        )

        @Keep
        data class SaleDepartmentJson(
            @SerializedName("id") val id: String?,
            @SerializedName("name") val name: String?,
            @SerializedName("catalog") val catalog: String?, // MKP / PDV
            @SerializedName("status") val status: String?, // CLOSED / OPENED
            @SerializedName("items") val items: List<InvalidItemJson>?,
        )

        @Keep
        data class VolumeJson(
            @SerializedName("deliveryTypeAuthorizedVolume")
            val deliveryTypeAuthorizedVolume:
            List<SynchronizeCartResponseJson.ShoppingCartJson.DeliveryTypeAuthorizedVolume>?,
            @SerializedName("cartVolume") val cartVolume: Double,
            @SerializedName("catalog") val catalog: String?,
        )

        @Keep
        data class ServiceJson(
            @SerializedName("service") val service: String?,
            @SerializedName("catalog") val catalog: String?,
            @SerializedName("items") val items: List<String>?,
        )

        @Keep
        data class InvalidDeliveryMethodJson(
            @SerializedName("items") val items: List<InvalidItemJson>?,
            @SerializedName("authorizedPaymentTypes") val authorizedPaymentTypes: List<String>?,
            @SerializedName("deliveryMethod") val deliveryMethod: String?,
        )

        @Keep
        data class UnsynchronizedcartJson(
            @SerializedName("clientPrice") val clientPrice: Double,
            @SerializedName("serverPrice") val serverPrice: Double,
            @SerializedName("clientItems") val clientItems: List<UnsynchronizedItemJson>?,
            @SerializedName("serverItems") val serverItems: List<UnsynchronizedItemJson>?,
        )

        @Keep
        data class UnsynchronizedItemJson(
            @SerializedName("description") val description: String?,
            @SerializedName("itemId") val itemId: String?,
            @SerializedName("quantity") val quantity: Int,
            @SerializedName("catalog") val catalog: String?,
        )
    }
}
