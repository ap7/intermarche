package com.intermarche.moninter.domain.account.tickets

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetail
import com.intermarche.moninter.domain.checkout.UserNotConnectedException
import java.io.InputStream

class TicketsUseCase(
    private val repo: TicketsRepository,
    private val userProfile: UserProfile,
) {

    suspend fun hasUserReceipt(): Boolean =
        getTicketsOrdered(page = 0, size = 1).map { it.isNotEmpty() }
            .getOrDefault(defaultValue = false)

    suspend fun getTicketsOrdered(page: Int, size: Int): Result<List<StoreTicket>> {
        val accountId = userProfile.getAuthProfile()?.accountId
        return if (accountId?.isEmpty() != false) {
            Result.failure(UserNotConnectedException())
        } else {
            repo.getTickets(accountId, page, size).map {
                it.tickets.sortedByDescending { ticket ->
                    ticket.endDate
                }
            }
        }
    }

    suspend fun getTicketDetail(transactionId: String): Result<List<TicketDetail>> {
        val accountId = userProfile.getAuthProfile()?.accountId
        return if (accountId?.isEmpty() != false) {
            Result.failure(UserNotConnectedException())
        } else {
            repo.getTicketDetail(accountId, transactionId).map {
                it.receipts
            }
        }
    }

    suspend fun getReceiptUrl(ticketDetail: TicketDetail): Result<InputStream> {
        val accountId = userProfile.getAuthProfile()?.accountId
        return if (accountId?.isEmpty() != false) {
            Result.failure(UserNotConnectedException())
        } else {
            repo.getReceiptUrl(accountId, ticketDetail.receiptId)
        }
    }
}
