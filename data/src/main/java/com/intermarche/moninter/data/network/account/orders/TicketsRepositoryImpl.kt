package com.intermarche.moninter.data.network.account.orders

import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.account.tickets.StoreTicketResponse
import com.intermarche.moninter.domain.account.tickets.TicketsRepository

class TicketsRepositoryImpl(val api: TicketsApi) : TicketsRepository {

    override suspend fun getTickets(
        userId: String,
        page: Int,
        size: Int
    ): Result<StoreTicketResponse> {
        return executeSafeApiResponse {
            api.getTickets(userId, TicketsRequestJson(page, size))
        }.mapCatching {
            it.toDomain().getOrNull()!!
        }
    }
}
