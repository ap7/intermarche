package com.intermarche.moninter.data.network.checkout

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.ValorizationJson
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import org.threeten.bp.ZonedDateTime

@Keep
data class OnlineOrderResponseJson(
    @SerializedName("paymentType") val paymentType: String,
    @SerializedName("url") val url: String?,
)

@Keep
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

    @Keep
    data class OrderJson(
        @SerializedName("id") val id: String?,
        @SerializedName("backOfficeOrderId") val backOfficeOrderId: String?,
        @SerializedName("amount") val amount: Double?,
        @SerializedName("paidAmount") val paidAmount: Double?,
        @SerializedName("catalog") val catalog: CatalogType?,
        @SerializedName("seller") val seller: CartSellerJson,
        @SerializedName("status") val status: OrderStatusJson?,
        @SerializedName("itemsNumber") val itemsNumber: Int?,
        @SerializedName("deliveryType") val deliveryType: DeliveryType?,
        @SerializedName("totalBriAmount") val totalBriAmount: Double?,
        @SerializedName("discountCodeAmount") val discountCodeAmount: Double?,
        @SerializedName("voucherAmount") val voucherAmount: Double?,
        @SerializedName("usedLoyaltyAmount") val usedLoyaltyAmount: Double?,
        @SerializedName("leadTimeToShip") val leadTimeToShip: Int?,
        @SerializedName("deliveryTime") val deliveryTime: Int?,
        @SerializedName("totalDeliveryTime") val totalDeliveryTime: Int?,
        @SerializedName("selectedShippingType") val selectedShippingType: String?,
        @SerializedName("selectedShippingName") val selectedShippingName: String?,
        @SerializedName("selectedShippingPrice") val selectedShippingPrice: Double?,
        @SerializedName("smsInfos") val smsInfos: SmsInfosJson?,
        @SerializedName("valuations") val valuations: ValorizationJson?,
        @SerializedName("deliveryDate") val deliveryDate: ZonedDateTime?,
        @SerializedName("luckyCartUrl") val luckyCartUrl: String?,
        @SerializedName("luckyCartImage") val luckyCartImage: String?,
        @SerializedName("carrierLabel") val carrierLabel: String?,
        @SerializedName("deliveryCost") val deliveryCost: Double?,
        @SerializedName("volumeExtraCost") val volumeExtraCost: Double?,
        @SerializedName("housingExtraCost") val housingExtraCost: Double?,
        @SerializedName("shippingAddress") val shippingAddress: UserAddressJson?,
    )

    @Keep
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
        CONTACT_STORE,
    }
}

// OrderValidationJson is similar to a OrderResponseJson in offline payment situation.
@Keep
data class OrderValidationJson(
    @SerializedName("id") val id: String?,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("smsInfos") val smsInfos: SmsInfosJson?,
    @SerializedName("valuations") val valuations: ValorizationJson?,
    @SerializedName("shippingAddress") val shippingAddress: UserAddressJson?,
    @SerializedName("billingAddress") val billingAddress: UserAddressJson?,
    @SerializedName("orders") val orders: List<OfflineOrderResponseJson.OrderJson>?,
)
