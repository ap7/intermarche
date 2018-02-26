package com.intermarche.moninter.domain.order

import com.intermarche.moninter.domain.store.Store.AccessMode
import org.threeten.bp.ZonedDateTime
import java.util.Currency


data class OrderPlaced(
        val storeName: String,
        val deliveryMethod: AccessMode,
        val status: Status,
        val creationDateTime: ZonedDateTime,
        val itemCount: Int,
        val pickupTimeSlot: TimeSlot,
        val deliveryDateTime: ZonedDateTime?,
        val paymentOption: PaymentOption,
        val totalPayable: Double,
        val currency: Currency) {

    data class TimeSlot(val start: ZonedDateTime, val end: ZonedDateTime) {

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || javaClass != other.javaClass) return false
            val that = other as TimeSlot
            return start.isEqual(that.start) && end.isEqual(that.end)
        }

        override fun hashCode() = 31 * start.hashCode() + end.hashCode()
    }

    data class PaymentOption(val method: PaymentOption.Method, val type: PaymentOption.Type) {
        enum class Type { TERMINAL, ONLINE, PICKUP, DELIVERY }
        enum class Method { CARD, CHECK, NONE }
    }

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