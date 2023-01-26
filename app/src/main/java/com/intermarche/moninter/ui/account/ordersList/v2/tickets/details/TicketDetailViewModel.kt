package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.domain.account.tickets.detail.ReceiptType
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetail
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.loading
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
    val downloadUrl = MutableLiveData("")

    private var listTickets: List<TicketDetail>? = null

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
                        ticket.storePostCode
                    ),
                    amount = PriceFormatter.format(price = ticket.priceTicket)
                )
            }
            val result = useCase.getTicketDetail(ticket.transactionId)
            if (result.isSuccess) {
                result.getOrNull()?.let { tickets ->
                    listTickets = tickets
                    val linksUiState = TicketDetailLinksUiState(
                        cardReceipt = tickets.any {
                            it.type == ReceiptType.CREDIT_CARD_RECEIPT ||
                                it.type == ReceiptType.AMERICAN_EXPRESS_RECEIPT
                        },
                        creditReceipt = tickets.any {
                            it.type == ReceiptType.CREDIT_PURCHASE
                        },
                        voucherReceipt = tickets.any {
                            it.type == ReceiptType.VOUCHER
                        }
                    )
                    _ticketDetail.update {
                        it.copy(
                            linkDetails = linksUiState,
                            extraDownload = tickets.isNotEmpty(),
                            details = State.Success(tickets)
                        )
                    }
                }
            } else {
                result.exceptionOrNull()?.let { throwable ->
                    _ticketDetail.update {
                        it.copy(
                            details = State.Error(throwable)
                        )
                    }
                }
            }
        }
    }

    fun getReceiptByType(vararg type: ReceiptType) = listTickets?.firstOrNull { it.type in type }

    fun getUrlForTicket(vararg types: ReceiptType) {
        viewModelScope.launch(backgroundDispatcher) {
            getReceiptByType(*types)?.let {
                downloadUrl.postValue(it.receiptId + "/" + it.fileName)
            }
        }
    }
}

data class TicketDetailStoreUiState(
    val storeLabel: String,
    val storeCity: String,
    val storeAddress: String,
    val storeZipcode: String,
)

data class TicketDetailLinksUiState(
    val cardReceipt: Boolean = false,
    val creditReceipt: Boolean = false,
    val voucherReceipt: Boolean = false
)

data class TicketDetailUiState(
    val storeDetails: TicketDetailStoreUiState? = null,
    val amount: String? = null,
    val linkDetails: TicketDetailLinksUiState = TicketDetailLinksUiState(),
    val extraDownload: Boolean = false,
    val details: State<List<TicketDetail>> = loading()
)
