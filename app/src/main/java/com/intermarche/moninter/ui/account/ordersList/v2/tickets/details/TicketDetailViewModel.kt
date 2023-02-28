package com.intermarche.moninter.ui.account.ordersList.v2.tickets.details

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.account.tickets.StoreTicket
import com.intermarche.moninter.domain.account.tickets.TicketsUseCase
import com.intermarche.moninter.domain.account.tickets.detail.ReceiptType
import com.intermarche.moninter.domain.account.tickets.detail.TicketDetail
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.order.local.LocalStorageDelegate
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.DateFormatter.format
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.runSuspendCatching
import kotlin.math.absoluteValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketsDetailViewModelFactory(
    val useCase: TicketsUseCase,
    val localStorageDelegate: LocalStorageDelegate,
    val tagManager: TagManager,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TicketsDetailViewModel(useCase, localStorageDelegate, tagManager) as T
    }
}

//region Still in tech status, will disappear soon once the API sanitize the input
private const val REGEX_CLEAN = "(<.*?>)"
//endregion

class TicketsDetailViewModel(
    val useCase: TicketsUseCase,
    val localStorageDelegate: LocalStorageDelegate,
    val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _ticketDetail = MutableStateFlow(TicketDetailUiState())
    val ticketDetail: StateFlow<TicketDetailUiState> = _ticketDetail

    val titleScreen = MutableLiveData(Pair(-1, ""))
    val downloadUri: MutableLiveData<Uri?> = MutableLiveData(null)
    private var lastInvoiceUri: Uri? = null

    private var listTickets: List<TicketDetail>? = null
    private var unKnownTicketNumber: Int = 0
    private var endDateTicket: String = ""

    fun getDetailTicket(ticket: StoreTicket) {
        viewModelScope.launch(backgroundDispatcher) {
            runSuspendCatching {
                endDateTicket =
                    ticket.endDate.format(DateFormatter.formatter.withLocale(countryLocale))
                val wordingId = if (ticket.priceTicket < 0)
                    R.string.account_ticket_download_title_return else
                    R.string.account_ticket_download_title
                titleScreen.postValue(Pair(wordingId, endDateTicket))
                _ticketDetail.update {
                    it.copy(
                        storeDetails = TicketDetailStoreUiState(
                            ticket.storeLabel,
                            ticket.storeCity,
                            ticket.storeAddress,
                            ticket.storePostCode
                        ),
                        amount = PriceFormatter.format(price = ticket.priceTicket.absoluteValue)
                    )
                }
            }
            val result = useCase.getTicketDetail(ticket.transactionId)
            if (result.isSuccess) {
                result.getOrNull()?.let { tickets ->
                    listTickets = tickets
                    formatTickets(tickets, ticket.priceTicket)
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

    private fun convertTicketDetailToUiState(
        detail: TicketDetail,
        multipleUnknown: Boolean = false
    ): TicketDetailReceiptUiState {
        val baseUiState = TicketDetailReceiptUiState(
            stringRes(R.string.account_ticket_download_entry_receipt), detail
        )
        return when (detail.type) {
            ReceiptType.RECEIPT_TRANSACTION -> {
                baseUiState
            }
            ReceiptType.CREDIT_CARD_RECEIPT,
            ReceiptType.AMERICAN_EXPRESS_RECEIPT -> {
                baseUiState.copy(name = stringRes(R.string.account_ticket_download_entry_card))
            }
            ReceiptType.CREDIT_PURCHASE -> {
                baseUiState.copy(
                    name = detail.creditAmount?.let {
                        stringRes(
                            R.string.account_ticket_download_entry_credit_amount,
                            PriceFormatter.format(price = it)
                        )
                    } ?: stringRes(R.string.account_ticket_download_entry_credit),
                    expiration = detail.expirationDate?.let { format(it) }, storeOnly = true
                )
            }
            ReceiptType.VOUCHER -> {
                baseUiState.copy(
                    name = detail.creditAmount?.let {
                        stringRes(
                            R.string.account_ticket_download_entry_voucher_amount,
                            PriceFormatter.format(price = it)
                        )
                    } ?: stringRes(R.string.account_ticket_download_entry_voucher),
                    expiration = detail.expirationDate?.let { format(it) }, storeOnly = true
                )
            }
            ReceiptType.UNKNOWN -> {
                unKnownTicketNumber++
                val label = if (!multipleUnknown) {
                    stringRes(R.string.account_ticket_download_entry_unknown)
                } else {
                    stringRes(
                        R.string.account_ticket_download_entry_unknown_other,
                        unKnownTicketNumber
                    )
                }
                baseUiState.copy(name = label)
            }
        }
    }

    private fun formatTickets(tickets: List<TicketDetail>, priceTicket: Double) {
        val creditDetail = tickets.firstOrNull { it.type == ReceiptType.CREDIT_PURCHASE }
        val returnType = when {
            priceTicket < 0 && creditDetail != null -> TicketDetailReturnType.CREDIT
            priceTicket < 0 && creditDetail == null -> TicketDetailReturnType.PAID
            else -> TicketDetailReturnType.NONE
        }
        val headerDetail = when (returnType) {
            TicketDetailReturnType.NONE ->
                tickets.firstOrNull { it.type == ReceiptType.RECEIPT_TRANSACTION }
            TicketDetailReturnType.CREDIT ->
                tickets.firstOrNull { it.type == ReceiptType.CREDIT_PURCHASE }
            TicketDetailReturnType.PAID -> null
        }?.let {
            convertTicketDetailToUiState(it)
        }

        val multipleUnknown = tickets.count { detail -> detail.type == ReceiptType.UNKNOWN } > 1
        val convertedTickets = tickets.mapNotNull {
            if (it.receiptId != headerDetail?.source?.receiptId) {
                convertTicketDetailToUiState(it, multipleUnknown)
            } else null
        }

        //region Will be removed in future US
        val contentTicket = tickets.firstOrNull { it.type == ReceiptType.RECEIPT_TRANSACTION }
            ?.content
        val cleanedString =
            if (FeatureFlippingConfig.isTicketContentDisplayEnabled()) contentTicket?.replace(
                Regex(REGEX_CLEAN), ""
            ) else null
        //endregion

        _ticketDetail.update {
            it.copy(
                linkDetails = convertedTickets,
                headerDetail = headerDetail,
                details = State.Success(tickets),
                content = cleanedString,
                returnType = returnType
            )
        }
    }

    fun getUrlForTicket(ticketDetail: TicketDetail) {
        viewModelScope.launch(backgroundDispatcher) {
            tagManager.tagReceiptDownload(ticketDetail.type)
            useCase.getReceiptUrl(ticketDetail).onSuccess {
                lastInvoiceUri?.let { uri ->
                    localStorageDelegate.deleteFile(uri)
                }
                val uri = localStorageDelegate.saveInvoiceFile(
                    "${endDateTicket.replace("/", "-")}_${ticketDetail.fileName}", it
                )
                lastInvoiceUri = uri
                downloadUri.postValue(uri)
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCleared() {
        super.onCleared()
        GlobalScope.launch(backgroundDispatcher) {
            lastInvoiceUri?.let {
                localStorageDelegate.deleteFile(it)
            }
        }
    }
}

enum class TicketDetailReturnType {
    NONE,
    CREDIT,
    PAID
}

data class TicketDetailStoreUiState(
    val storeLabel: String,
    val storeCity: String,
    val storeAddress: String,
    val storeZipcode: String,
)

data class TicketDetailReceiptUiState(
    val name: LabelHolder,
    val source: TicketDetail,
    val storeOnly: Boolean = false,
    val expiration: String? = null,
)

data class TicketDetailUiState(
    val storeDetails: TicketDetailStoreUiState? = null,
    val amount: String? = null,
    val linkDetails: List<TicketDetailReceiptUiState> = emptyList(),
    val details: State<List<TicketDetail>> = loading(),
    val returnType: TicketDetailReturnType = TicketDetailReturnType.NONE,
    val headerDetail: TicketDetailReceiptUiState? = null,
    val content: String? = ""
)
