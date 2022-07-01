package com.intermarche.moninter.data.network.checkout

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.store.delivery.DeliveryType

data class OnlineOrderResponseJson(
    @SerializedName("paymentType") val paymentType: String,
    @SerializedName("url") val url: String?
)

data class OfflineOrderResponseJson(
    @SerializedName("paymentType") val paymentType: String,
    @SerializedName("id") val id: String?,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("smsInfos") val smsInfos: SmsInfosJson?,
    @SerializedName("valuations") val valuations: ValorizationJson?,
    @SerializedName("shippingAddress") val shippingAddress: UserAddressJson?,
    @SerializedName("billingAddress") val billingAddress: UserAddressJson?,
    @SerializedName("orders") val orders: List<OrderJson>?,
) {

    data class OrderJson(
        @SerializedName("amount") val amount: Double?,
        @SerializedName("backOfficeOrderId") val backOfficeOrderId: String?,
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("deliveryType") val deliveryType: DeliveryType?,
        @SerializedName("discountCodeAmount") val discountCodeAmount: Double?,
        @SerializedName("id") val id: String?,
        @SerializedName("itemsNumber") val itemsNumber: Int?,
        @SerializedName("leadTimeToShip") val leadTimeToShip: Int?,
        @SerializedName("totalDeliveryTime") val totalDeliveryTime: Int?,
        @SerializedName("selectedShippingType") val selectedShippingType: String?,
        @SerializedName("selectedShippingName") val selectedShippingName: String?,
        @SerializedName("selectedShippingPrice") val selectedShippingPrice: Double?,
        @SerializedName("seller") val seller: CartSellerJson,
        @SerializedName("shippingPrice") val shippingPrice: Double?,
        @SerializedName("status") val status: OrderStatusJson?,
        @SerializedName("usedLoyaltyAmount") val usedLoyaltyAmount: Double?,
        @SerializedName("valuations") val valuations: ValorizationJson?,
        @SerializedName("voucherAmount") val voucherAmount: Double?
    )

    enum class OrderStatusJson {
        @SerializedName("INITIALIZED")
        INITIALIZED,

        @SerializedName("SENT_BO")
        SENT_BO,

        @SerializedName("SENT_BO_FAILED")
        SENT_BO_FAILED,

        @SerializedName("SENT_BO_TIMEOUT")
        SENT_BO_TIMEOUT,

        @SerializedName("PENDING")
        PENDING,

        @SerializedName("VALIDATED")
        VALIDATED,

        @SerializedName("PREPARATION_IN_PROGRESS")
        PREPARATION_IN_PROGRESS,

        @SerializedName("PREPARED")
        PREPARED,

        @SerializedName("DELIVERY_IN_PROGRESS")
        DELIVERY_IN_PROGRESS,

        @SerializedName("DELIVERED")
        DELIVERED,

        @SerializedName("REFUSED")
        REFUSED,

        @SerializedName("CANCELED")
        CANCELED,

        @SerializedName("CONTACT_STORE")
        CONTACT_STORE
    }
}

// OrderValidationJson is similar to a OrderResponseJson in offline payment situation.
data class OrderValidationJson(
    @SerializedName("id") val id: String?,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("smsInfos") val smsInfos: SmsInfosJson?,
    @SerializedName("valuations") val valuations: ValorizationJson?,
    @SerializedName("shippingAddress") val shippingAddress: UserAddressJson?,
    @SerializedName("billingAddress") val billingAddress: UserAddressJson?,
    @SerializedName("orders") val orders: List<OfflineOrderResponseJson.OrderJson>?
)
