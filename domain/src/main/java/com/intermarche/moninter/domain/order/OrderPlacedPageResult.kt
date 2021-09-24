package com.intermarche.moninter.domain.order

import android.os.Parcelable
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.ZonedDateTime

data class OrderPlacedPageResult(
        val total: Int,
        val page: Int,
        val size: Int,
        val customerId: String,
        val ordersPlaced: List<OrderPlacedV2>
)

@Parcelize
data class ShippingDetails(
        val label: String,
        val price: Double,
        val shippingTypeEnum: ShippingTypeEnum,
        val leadTimeToShipDate: String,
        val leadTimeToShip: Int?,
        val packageTrackingNumber: String?,
        var urlTracking: String?,
        val carrier: String?,
        val selectedShippingTypeName: String?,
        val totalDeliveryTime: Int
) : Parcelable

sealed class OrderPlacedV2(open val status: ORDER_STATUS)

data class OrderPlacedV2MinimInfo(
        val id: String,
        override val status: ORDER_STATUS
) : OrderPlacedV2(status = status)

@Parcelize
data class OrderPlacedV2Created(
        val id: String,
        override val status: ORDER_STATUS,
        val amount: Double,
        val createdDate: ZonedDateTime,
        val seller: CartSeller,
        val shippingDetails: ShippingDetails?,
        val billingAddress: UserAddress?,
        val shippingAddress: UserAddress?,
        val itemCount: Int,
        val items: List<Item>
) : OrderPlacedV2(status = status), Parcelable
{
    @Parcelize
    data class Item(val id: String,
                    val itemParentId: String,
                    val quantity: Int,
                    val initialPrice: Double,
                    val price: Double,
                    val label: String,
                    val picture: String?,
                    val brandName: String?,
                    val amount: Double,
                    val status: String) : Parcelable

    enum class Status {
        PENDING,
        VALIDATED,
        PREPARATION_IN_PROGRESS,
        PREPARED,
        DELIVERY_IN_PROGRESS,
        DELIVERED,
        CANCELED,
        CLOSED,
        REFUNDED,
        INCIDENT_OPEN;

        fun toOriginalString(): String = when (this) {
                OrderPlacedV2Created.Status.PENDING -> "ENREGISTREE"
                OrderPlacedV2Created.Status.VALIDATED -> "CONFIRMEE"
                OrderPlacedV2Created.Status.PREPARATION_IN_PROGRESS -> "EN_PREPARATION"
                OrderPlacedV2Created.Status.PREPARED -> "PREPAREE"
                OrderPlacedV2Created.Status.DELIVERY_IN_PROGRESS -> "EN_CHEMIN"
                OrderPlacedV2Created.Status.DELIVERED -> "LIVREE"
                OrderPlacedV2Created.Status.CANCELED -> "ANNULEE"
                OrderPlacedV2Created.Status.CLOSED -> "TERMINE"
                OrderPlacedV2Created.Status.REFUNDED -> "REMBOURSE"
                OrderPlacedV2Created.Status.INCIDENT_OPEN -> "CONTACT_MAGASIN"
        }
    }
}

data class OrderPlacedSlot(
        val beginDate: ZonedDateTime,
        val endDate: ZonedDateTime
)



data class OrderPlacedItem(
        val id: Int,
        val itemParentId: String,
        val quantity: Int,
        val price: Double,
        val label: String,
        val picture: String
)




