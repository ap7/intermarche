package com.intermarche.moninter.ui.account.ordersList.v2.tickets

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderDataUi
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderStatusType
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.utils.DateFormatter.ticketsDateFormatter
import com.intermarche.moninter.utils.DateFormatter.ticketsMonthFormatter
import com.intermarche.moninter.utils.DateFormatter.ticketsTimeFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import java.util.Locale
import kotlin.math.absoluteValue

const val TICKETS_SIZE_REQUEST = 100

class TicketsHistoryViewModelFactory(
    val useCase: TicketsUseCase,
    val advantagesUseCase: AccountAdvantagesUseCase,
    val locale: Locale,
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _ticketsHistory = MutableStateFlow(TicketsHistoryUIData())
    val ticketsHistory: StateFlow<TicketsHistoryUIData> = _ticketsHistory

    val trackingScreen = MutableLiveData(-1)

    private var currentPage = -1

    fun getTickets() {
        viewModelScope.launch(backgroundDispatcher) {
            currentPage = -1
            _ticketsHistory.update { it.copy(refreshing = true) }
            runSuspendCatching {
                val loyaltyStatus = advantagesUseCase.getLoyaltyStatus().await()
                if (loyaltyStatus is LoyaltyStatus.Card) {
                    _ticketsHistory.update {
                        it.copy(
                            cardStatus = loyaltyStatus,
                            cardNumber = loyaltyStatus.account.loyaltyCard?.cardNumber ?: "",
                        )
                    }
                    requestTickets()
                } else {
                    _ticketsHistory.update {
                        it.copy(
                            listTickets = State.Success(emptyMap()),
                            cardStatus = loyaltyStatus,
                            refreshing = false,
                        )
                    }
                }
            }.onFailure { error ->
                _ticketsHistory.update {
                    it.copy(listTickets = State.Error(error), refreshing = false)
                }
            }
        }
    }

    fun requestTickets(override: Boolean = true) {
        viewModelScope.launch(backgroundDispatcher) {
            val request = useCase.getTicketsOrdered(currentPage + 1, TICKETS_SIZE_REQUEST)
            if (request.isSuccess) {
                currentPage++
                request.getOrNull()?.let { listTickets ->
                    trackingScreen.postValue(if (listTickets.isEmpty()) 0 else 1)
                    val oldList = if (override) emptyList() else getCurrentListTickets()
                    val newList = oldList + convertsTickets(listTickets)
                    _ticketsHistory.update {
                        it.copy(
                            listTickets = State.Success(newList.groupBy { it.monthSegment }),
                            refreshing = false,
                        )
                    }
                }
            } else {
                if (currentPage == -1) {
                    request.exceptionOrNull()?.let { error ->
                        _ticketsHistory.update {
                            it.copy(listTickets = State.Error(error), refreshing = false)
                        }
                    }
                }
            }
        }
    }

    private fun getCurrentListTickets(): List<TicketDetailHistoryUIData> {
        return (_ticketsHistory.value.listTickets as? State.Success)?.let {
            it.data.map {
                it.value
            }.flatten()
        } ?: emptyList()
    }

    private fun convertsTickets(tickets: List<StoreTicket>): List<TicketDetailHistoryUIData> {
        return tickets.map { ticket ->
            val status = if (ticket.priceTicket < 0) {
                Pair(
                    CellOrderStatusType.WARNING,
                    stringRes(R.string.account_tickets_return),
                )
            } else {
                null
            }
            val optionnalDesc = if (ticket.storeCity.isBlank()) {
                stringRes(R.string.account_ticket_download_entry_click_detail)
            } else {
                null
            }
            TicketDetailHistoryUIData(
                CellOrderDataUi(
                    status,
                    ticket.storeCity,
                    ticket.endDate.format(ticketsDateFormatter.withLocale(locale)).capitalize(),
                    ticket.endDate.format(ticketsTimeFormatter.withLocale(locale)),
                    null,
                    0,
                    PriceFormatter.format(price = ticket.priceTicket.absoluteValue),
                    false,
                    ticket.storeLabel,
                    optionnalDesc = optionnalDesc,
                ),
                ticket.endDate.format(ticketsMonthFormatter.withLocale(locale)).capitalize(),
                ticket,
            )
        }
    }
}

data class TicketDetailHistoryUIData(
    val uiData: CellOrderDataUi,
    val monthSegment: String,
    val ticket: StoreTicket,
)

data class TicketsHistoryUIData(
    val listTickets: State<Map<String, List<TicketDetailHistoryUIData>>> = loading(),
    val cardStatus: LoyaltyStatus = LoyaltyStatus.None,
    val refreshing: Boolean = false,
    val cardNumber: String = "",
)
