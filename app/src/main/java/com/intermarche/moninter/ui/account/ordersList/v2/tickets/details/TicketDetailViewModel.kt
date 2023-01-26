package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketsDetailViewModelFactory(
    val useCase: TicketsUseCase,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TicketsDetailViewModel(useCase) as T
    }
}

class TicketsDetailViewModel(
    val useCase: TicketsUseCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ticketDetail = MutableStateFlow(TicketDetailUiState())
    val ticketDetail: StateFlow<TicketDetailUiState> = _ticketDetail

    val titleScreen = MutableLiveData("")

    fun getDetailTicket(ticket: StoreTicket) {
        viewModelScope.launch(backgroundDispatcher) {
            titleScreen.postValue(
                ticket.endDate.format(
                    DateFormatter.formatter.withLocale(countryLocale)
                )
            )
            _ticketDetail.update {
                it.copy(
                    storeDetails = TicketDetailStoreUiState(
                        ticket.storeLabel,
                        ticket.storeCity,
                        ticket.storeAddress,
                        ticket.storePostCode,
                        PriceFormatter.format(price = ticket.priceTicket)
                    )
                )
            }
        }
    }
}

data class TicketDetailStoreUiState(
    val storeLabel: String,
    val storeCity: String,
    val storeAddress: String,
    val storeZipcode: String,
    val amount: String
)

data class TicketDetailUiState(
    val storeDetails: TicketDetailStoreUiState? = null,
    val extraDownload: Boolean = false
)
