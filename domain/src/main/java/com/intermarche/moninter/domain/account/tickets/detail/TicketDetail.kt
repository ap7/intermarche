package com.intermarche.moninter.domain.account.tickets.detail

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDate

@Parcelize
@Keep
data class TicketDetailResponse(
    val receipts: List<TicketDetail>,
) : Parcelable

@Parcelize
@Keep
data class TicketDetail(
    val receiptId: String,
    val type: ReceiptType,
    val content: String?,
    val fileName: String,
    val expirationDate: LocalDate?,
    val creditAmount: Double?,
) : Parcelable

@Keep
enum class ReceiptType {
    RECEIPT_TRANSACTION,
    CREDIT_PURCHASE,
    CREDIT_CARD_RECEIPT,
    AMERICAN_EXPRESS_RECEIPT,
    VOUCHER,
    UNKNOWN,
}
