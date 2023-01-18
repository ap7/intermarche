package com.intermarche.moninter.domain.account.tickets

interface TicketsRepository {

    suspend fun getTickets(
        userId: String,
    ): Result<StoreTicketResponse>
}
