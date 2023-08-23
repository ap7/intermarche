package com.intermarche.moninter.domain.order

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime

@Keep
data class OrderPlacedPageResult(
    val total: Int,
    val page: Int,
    val size: Int,
    val customerId: String,
    val ordersPlaced: List<OrderPlacedV2>,
)

@Parcelize
@Keep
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
    val totalDeliveryTime: Int,
) : Parcelable

@Keep
sealed class OrderPlacedV2(open val status: OrderStatus)

@Keep
data class OrderPlacedV2MinimInfo(
    val id: String,
    override val status: OrderStatus,
) : OrderPlacedV2(status = status)

@Parcelize
@Keep
data class OrderPlacedV2Created(
    val id: String,
    override val status: OrderStatus,
    val amount: Double,
    val createdDate: ZonedDateTime,
    val seller: CartSeller,
    val shippingDetails: ShippingDetails?,
    val billingAddress: UserAddress?,
    val shippingAddress: UserAddress?,
    val itemCount: Int,
    val items: List<Item>,
    val invoices: List<Invoice>,
    val sellerRating: Int? = null,
) : OrderPlacedV2(status = status), Parcelable {
    @Parcelize
    @Keep
    data class Item(
        val id: String,
        val itemParentId: String,
        val quantity: Int,
        val initialPrice: Double,
        val price: Double,
        val label: String,
        val picture: String?,
        val brandName: String?,
        val amount: Double,
        val status: String?,
    ) : Parcelable

    @Keep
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
        INCIDENT_OPEN,
        ;

        fun toOriginalString(): String = when (this) {
            PENDING -> "ENREGISTREE"
            VALIDATED -> "CONFIRMEE"
            PREPARATION_IN_PROGRESS -> "EN_PREPARATION"
            PREPARED -> "PREPAREE"
            DELIVERY_IN_PROGRESS -> "EN_CHEMIN"
            DELIVERED -> "LIVREE"
            CANCELED -> "ANNULEE"
            CLOSED -> "TERMINE"
            REFUNDED -> "REMBOURSE"
            INCIDENT_OPEN -> "CONTACT_MAGASIN"
        }
    }

    @Parcelize
    @Keep
    data class Invoice(
        val id: String,
        val filename: String,
        val uploadDate: LocalDateTime,
    ) : Parcelable
}

@Keep
data class OrderPlacedSlot(
    val beginDate: ZonedDateTime,
    val endDate: ZonedDateTime,
)
