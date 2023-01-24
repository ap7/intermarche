package com.intermarche.moninter.domain.account.tickets

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDateTime

@Parcelize
@Keep
data class StoreTicketResponse(
    val tickets: List<StoreTicket>,
) : Parcelable

@Parcelize
@Keep
data class StoreTicket(
    val transactionId: String,
    val pdvName: String,
    val pdvModel: String,
    val endDate: LocalDateTime,
    val priceTicket: Double,
) : Parcelable
