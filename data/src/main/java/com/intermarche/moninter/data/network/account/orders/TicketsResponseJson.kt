package com.intermarche.moninter.data.network.account.orders

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.store.firstWord
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.StoreTicketResponse
import com.intermarche.moninter.utils.DateFormatter.ticketsFullDateFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.toLocalDateTime

@Keep
data class TicketsResponseJson(
    @SerializedName("transactions") val tickets: List<StoreTicketJson>?,
)

@Keep
data class StoreTicketJson(
    @SerializedName("transactionId") val transactionId: String?,
    @SerializedName("date") val endDate: String?,
    @SerializedName("amount") val priceTicket: Double?,
    @SerializedName("storeCode") val storeCode: String?,
    @SerializedName("storeCity") val storeCity: String?,
    @SerializedName("storeLabel") val storeLabel: String?,
    @SerializedName("storeAddress") val storeAddress: String?,
    @SerializedName("storePostCode") val storePostCode: String?,
)

fun TicketsResponseJson.toDomain() = kotlin.runCatching {
    StoreTicketResponse(
        tickets?.mapNotNull { it.toDomain() } ?: emptyList(),
    )
}

fun StoreTicketJson.toDomain() = kotlin.runCatching {
    StoreTicket(
        transactionId!!,
        storeCode ?: "",
        storeCity ?: "",
        storeLabel?.firstWord()?.lowercase()?.capitalize() ?: "",
        storeAddress ?: "",
        storePostCode ?: "",
        endDate?.toLocalDateTime(ticketsFullDateFormatter)!!,
        priceTicket!!,
    )
}.getOrNull()
