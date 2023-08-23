package com.intermarche.moninter.data.network.account.orders

import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.account.tickets.StoreTicketResponse
import com.intermarche.moninter.domain.account.tickets.TicketsRepository
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetailResponse
import java.io.InputStream

class TicketsRepositoryImpl(val api: TicketsApi) : TicketsRepository {

    override suspend fun getTickets(
        userId: String,
        page: Int,
        size: Int,
    ): Result<StoreTicketResponse> {
        return executeSafeApiResponse {
            api.getTickets(userId, TicketsRequestJson(page, size))
        }.mapCatching {
            it.toDomain().getOrNull()!!
        }
    }

    override suspend fun getTicketDetail(
        userId: String,
        transactionId: String,
    ): Result<TicketDetailResponse> {
        return executeSafeApiResponse {
            api.getTicketDetails(userId, transactionId)
        }.mapCatching {
            it.toDomain().getOrNull()!!
        }
    }

    override suspend fun getReceiptUrl(
        userId: String,
        transactionId: String,
    ): Result<InputStream> {
        return executeSafeApiResponse {
            api.getReceiptUrl(userId, transactionId)
        }.mapCatching {
            it.byteStream()
        }
    }
}
