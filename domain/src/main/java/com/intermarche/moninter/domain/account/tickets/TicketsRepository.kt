package com.intermarche.moninter.domain.account.tickets

import com.intermarche.moninter.domain.account.tickets.detail.TicketDetailResponse
import java.io.InputStream

interface TicketsRepository {

    suspend fun getTickets(
        userId: String,
        page: Int,
        size: Int,
    ): Result<StoreTicketResponse>

    suspend fun getTicketDetail(
        userId: String,
        transactionId: String,
    ): Result<TicketDetailResponse>

    suspend fun getReceiptUrl(
        userId: String,
        transactionId: String,
    ): Result<InputStream>
}
