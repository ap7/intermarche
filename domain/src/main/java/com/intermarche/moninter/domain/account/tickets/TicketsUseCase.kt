package com.intermarche.moninter.domain.account.tickets

import com.intermarche.moninter.domain.OnlinePreferences

class TicketsUseCase(
    private val repo: TicketsRepository,
    private val onlinePreferences: OnlinePreferences
) {

    suspend fun getTicketsOrdered(): Result<List<StoreTicket>> {
        val cardId = onlinePreferences.getAccount()?.loyaltyCard?.cardNumber
        return if (cardId == null) {
            Result.failure(Throwable("No loyalty card found"))
        } else {
            repo.getTickets(cardId).map {
                it.tickets.sortedByDescending { ticket ->
                    ticket.endDate
                }
            }
        }
    }
}
