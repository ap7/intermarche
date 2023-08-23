package com.intermarche.moninter.data.network.account.orders

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.account.tickets.detail.ReceiptType
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetail
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetailResponse
import com.intermarche.moninter.utils.toLocalDate

@Keep
data class TicketDownloadResponseJson(
    @SerializedName("url") val url: String?,
)

@Keep
data class TicketDetailResponseJson(
    @SerializedName("receipt") val receipts: List<ReceiptDetailJson>?,
)

@Keep
data class ReceiptDetailJson(
    @SerializedName("receiptId") val receiptId: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("content") val content: String?,
    @SerializedName("fileName") val fileName: String?,
    @SerializedName("expirationDate") val expirationDate: String?,
    @SerializedName("amountReceipt") val creditAmount: Double?,
)

fun TicketDetailResponseJson.toDomain() = kotlin.runCatching {
    TicketDetailResponse(
        receipts?.mapNotNull { it.toDomain() } ?: emptyList(),
    )
}

fun ReceiptDetailJson.toDomain() = kotlin.runCatching {
    TicketDetail(
        receiptId!!,
        kotlin.runCatching { type?.let { ReceiptType.valueOf(it) } ?: ReceiptType.UNKNOWN }
            .getOrNull() ?: ReceiptType.UNKNOWN,
        content,
        fileName!!,
        expirationDate?.toLocalDate(),
        creditAmount,
    )
}.getOrNull()
