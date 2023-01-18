package com.intermarche.moninter.ui.account.ordersList.v2.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.utils.DateFormatter.ticketsDateFormatter
import com.intermarche.moninter.utils.DateFormatter.ticketsMonthFormatter
import com.intermarche.moninter.utils.DateFormatter.ticketsTimeFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketsHistoryViewModelFactory(
    val useCase: TicketsUseCase,
    val locale: Locale
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TicketsHistoryViewModel(useCase, locale) as T
    }
}

class TicketsHistoryViewModel(
    val useCase: TicketsUseCase,
    val locale: Locale,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ticketsHistory = MutableStateFlow(TicketsHistoryUIData())
    val ticketsHistory: StateFlow<TicketsHistoryUIData> = _ticketsHistory

    fun getTickets() {
        viewModelScope.launch(backgroundDispatcher) {
            val request = useCase.getTicketsOrdered()
            if (request.isSuccess) {
                request.getOrNull()?.let { listTickets ->
                    _ticketsHistory.update {
                        it.copy(
                            listTickets = State.Success(
                                listTickets.map { ticket ->
                                    convertTicketToUiState(ticket)
                                }.groupBy {
                                    it.monthSegment
                                }
                            )
                        )
                    }
                }
            } else {
                request.exceptionOrNull()?.let { error ->
                    _ticketsHistory.update {
                        it.copy(
                            listTickets = State.Error(error)
                        )
                    }
                }
            }
        }
    }

    private fun convertTicketToUiState(ticket: StoreTicket): TicketDetailHistoryUIData {
        return TicketDetailHistoryUIData(
            ticket.pdvName,
            ticket.endDate.format(ticketsDateFormatter.withLocale(locale)).capitalize(),
            ticket.endDate.format(ticketsTimeFormatter.withLocale(locale)),
            PriceFormatter.format(price = ticket.priceTicket),
            ticket.endDate.format(ticketsMonthFormatter.withLocale(locale)).capitalize(),
        )
    }
}

data class TicketDetailHistoryUIData(
    val pdvName: String,
    val dateFormatted: String,
    val timeFormatted: String,
    val price: String,
    val monthSegment: String,
)

data class TicketsHistoryUIData(
    val listTickets: State<Map<String, List<TicketDetailHistoryUIData>>> = loading(),
)
