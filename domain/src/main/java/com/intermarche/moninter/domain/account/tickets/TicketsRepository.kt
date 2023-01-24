package com.intermarche.moninter.domain.account.tickets

interface TicketsRepository {

    suspend fun getTickets(
        userId: String,
        page: Int,
        size: Int
    ): Result<StoreTicketResponse>
}
