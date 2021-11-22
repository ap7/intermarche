package com.intermarche.moninter.domain.order

import android.os.Parcelable
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.Store.AccessMode
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime
import java.util.Currency

@Parcelize
data class OrderPlaced(
        val orderNumber: String,
        val storeName: String,
        val deliveryMethod: AccessMode,
        val status: Status,
        val creationDateTime: ZonedDateTime,
        val itemCount: Int,
        val pickupTimeSlot: TimeSlot,
        val deliveryDateTime: ZonedDateTime?,
        val paymentOption: PaymentOption,
        val store: StoreInfo?,
        val totalPayable: Double,
        val isCancelable: Boolean,
        val items: List<Item>,
        val currency: Currency,
        val invoiceUrl: String?,
        val cancellationDateTime : ZonedDateTime? = null) : Parcelable {

    @Parcelize
    data class Item(val isProductReplacementOn: Boolean,
                    val clientInstructions: String?,
                    val productId: String,
                    val imageUrl: String?,
                    val product: Product?,
                    val label: String,
                    val brand: String?,
                    val type: Product.ProductType,
                    val price: Double,
                    val firstQuantityIncrement: Int,
                    val quantityIncrement: Int,
                    val quantityIncrementCount: Int,
                    val amountPaid: Double) : Parcelable

    @Parcelize
    data class TimeSlot(val start: ZonedDateTime, val end: ZonedDateTime) : Parcelable {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || javaClass != other.javaClass) return false
            val that = other as TimeSlot
            return start.isEqual(that.start) && end.isEqual(that.end)
        }

        override fun hashCode() = 31 * start.hashCode() + end.hashCode()
    }

    @Parcelize
    data class PaymentOption(val method: PaymentOption.Method, val type: PaymentOption.Type) : Parcelable {
        enum class Type { TERMINAL, ONLINE, PICKUP, DELIVERY }
        enum class Method { CARD, CHECK, NONE }
    }

    @Parcelize
    data class StoreInfo(val storeId: String,
                         val address: String?,
                         val zipCode: String?,
                         val city: String?,
                         val region: String?,
                         val tradeName: String,
                         val model: String) : Parcelable

    enum class Status {
        PENDING_VALIDATION,
        CONFIRMED,
        IN_PREPARATION,
        READY,
        IN_DELIVERY,
        DELIVERED,
        DENIED,
        CANCELED,
        CONTACT_STORE
    }
}

fun Status.toOriginalString(): String = when (this) {
    Status.PENDING_VALIDATION -> "ATTENTE_VALIDATION"
    Status.CONFIRMED -> "VALIDEE"
    Status.IN_PREPARATION -> "EN_PREPARATION"
    Status.READY -> "PREPAREE"
    Status.IN_DELIVERY -> "EN_LIVRAISON"
    Status.DELIVERED -> "LIVREE"
    Status.DENIED -> "REFUSEE"
    Status.CANCELED -> "ANNULEE"
    Status.CONTACT_STORE -> "CONTACT_MAGASIN"
}
