package com.intermarche.moninter.data.network.account.orders

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.StoreTicketResponse
import com.intermarche.moninter.utils.DateFormatter.mkpSellerDateFomatter
import com.intermarche.moninter.utils.toLocalDateTime

@Keep
data class TicketsResponseJson(
    @SerializedName("transactions") val tickets: List<StoreTicketJson>?
)

@Keep
data class StoreTicketJson(
    @SerializedName("storeCity") val pdvName: String?,
    @SerializedName("storeName") val pdvModel: String?,
    @SerializedName("date") val endDate: String?,
    @SerializedName("amount") val priceTicket: Double?,
)

fun TicketsResponseJson.toDomain() = kotlin.runCatching {
    StoreTicketResponse(tickets?.mapNotNull { it.toDomain() } ?: emptyList())
}

fun StoreTicketJson.toDomain() = kotlin.runCatching {
    StoreTicket(
        pdvName!!,
        pdvModel!!,
        endDate?.toLocalDateTime(mkpSellerDateFomatter)!!,
        priceTicket!!
    )
}.getOrNull()
