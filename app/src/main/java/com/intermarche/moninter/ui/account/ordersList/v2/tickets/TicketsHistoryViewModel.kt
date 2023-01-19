package com.intermarche.moninter.ui.account.ordersList.v2.tickets

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderDataUi
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.utils.DateFormatter.ticketsDateFormatter
import com.intermarche.moninter.utils.DateFormatter.ticketsMonthFormatter
import com.intermarche.moninter.utils.DateFormatter.ticketsTimeFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.runSuspendCatching
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await

class TicketsHistoryViewModelFactory(
    val useCase: TicketsUseCase,
    val advantagesUseCase: AccountAdvantagesUseCase,
    val locale: Locale
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TicketsHistoryViewModel(useCase, advantagesUseCase, locale) as T
    }
}

class TicketsHistoryViewModel(
    val useCase: TicketsUseCase,
    val advantagesUseCase: AccountAdvantagesUseCase,
    val locale: Locale,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ticketsHistory = MutableStateFlow(TicketsHistoryUIData())
    val ticketsHistory: StateFlow<TicketsHistoryUIData> = _ticketsHistory

    val trackingScreen = MutableLiveData(-1)

    fun getTickets() {
        viewModelScope.launch(backgroundDispatcher) {
            runSuspendCatching {
                val loyaltyStatus = advantagesUseCase.getLoyaltyStatus().await()
                if (loyaltyStatus is LoyaltyStatus.Card) {
                    val request = useCase.getTicketsOrdered()
                    if (request.isSuccess) {
                        request.getOrNull()?.let { listTickets ->
                            trackingScreen.postValue(if (listTickets.isEmpty()) 0 else 1)
                            _ticketsHistory.update {
                                it.copy(
                                    listTickets = State.Success(
                                        listTickets.map { ticket ->
                                            convertTicketToUiState(ticket)
                                        }.groupBy {
                                            it.monthSegment
                                        }
                                    ),
                                    cardStatus = loyaltyStatus
                                )
                            }
                        }
                    } else {
                        request.exceptionOrNull()?.let { error ->
                            _ticketsHistory.update { it.copy(listTickets = State.Error(error)) }
                        }
                    }
                } else {
                    _ticketsHistory.update {
                        it.copy(listTickets = State.Success(emptyMap()), cardStatus = loyaltyStatus)
                    }
                }
            }.onFailure { error ->
                _ticketsHistory.update { it.copy(listTickets = State.Error(error)) }
            }
        }
    }

    private fun convertTicketToUiState(ticket: StoreTicket): TicketDetailHistoryUIData {
        return TicketDetailHistoryUIData(
            CellOrderDataUi(
                null,
                ticket.pdvName,
                ticket.endDate.format(ticketsDateFormatter.withLocale(locale)).capitalize(),
                ticket.endDate.format(ticketsTimeFormatter.withLocale(locale)),
                null,
                0,
                PriceFormatter.format(price = ticket.priceTicket),
                false,
                ticket.pdvModel
            ),
            ticket.endDate.format(ticketsMonthFormatter.withLocale(locale)).capitalize(),
        )
    }
}

data class TicketDetailHistoryUIData(
    val uiData: CellOrderDataUi,
    val monthSegment: String
)

data class TicketsHistoryUIData(
    val listTickets: State<Map<String, List<TicketDetailHistoryUIData>>> = loading(),
    val cardStatus: LoyaltyStatus = LoyaltyStatus.None,
)
